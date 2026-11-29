<?php

declare(strict_types=1);

require __DIR__ . '/vendor/autoload.php';

use chillerlan\QRCode\Common\EccLevel;
use chillerlan\QRCode\Common\Version;
use chillerlan\QRCode\Output\QRGdImageJPEG;
use chillerlan\QRCode\QRCode;
use chillerlan\QRCode\QROptions;

function loadConfig(string $path): array
{
    if (!is_file($path)) {
        throw new RuntimeException("Fichier de configuration introuvable : {$path}");
    }

    $cfg = parse_ini_file($path, true, INI_SCANNER_TYPED);
    if ($cfg === false) {
        throw new RuntimeException("Impossible de lire la configuration : {$path}");
    }

    return $cfg;
}

function fetchPatients(string $url, int $timeout): array
{
    $ch = curl_init($url);
    curl_setopt_array($ch, [
        CURLOPT_RETURNTRANSFER => true,
        CURLOPT_TIMEOUT        => $timeout,
        CURLOPT_CONNECTTIMEOUT => $timeout,
        CURLOPT_HTTPHEADER     => ['Accept: application/json'],
    ]);

    $body = curl_exec($ch);
    if ($body === false) {
        $error = curl_error($ch);
        curl_close($ch);
        throw new RuntimeException("Erreur HTTP sur {$url} : {$error}");
    }

    $status = curl_getinfo($ch, CURLINFO_HTTP_CODE);
    curl_close($ch);

    if ($status < 200 || $status >= 300) {
        throw new RuntimeException("Statut HTTP {$status} sur {$url}");
    }

    $data = json_decode($body, true, 512, JSON_THROW_ON_ERROR);
    if (!is_array($data)) {
        throw new RuntimeException("Réponse JSON inattendue (tableau attendu)");
    }

    return $data;
}

function generateJpgQrCode(string $content, string $targetPath, QROptions $options): void
{
    $dir = dirname($targetPath);
    if (!is_dir($dir) && !mkdir($dir, 0755, true) && !is_dir($dir)) {
        throw new RuntimeException("Impossible de créer le dossier : {$dir}");
    }

    $binaryJpg = (new QRCode($options))->render($content);
    $tmpPath = $targetPath . '.tmp';

    if (file_put_contents($tmpPath, $binaryJpg) === false) {
        throw new RuntimeException("Échec d'écriture temporaire : {$tmpPath}");
    }

    if (!rename($tmpPath, $targetPath)) {
        @unlink($tmpPath);
        throw new RuntimeException("Échec du renommage atomique vers : {$targetPath}");
    }
}

function syncOnce(array $cfg): void
{
    $apiUrl = trim((string) ($cfg['api']['patients_url'] ?? ''));
    $timeout = (int) ($cfg['api']['timeout_seconds'] ?? 10);

    $baseDir = rtrim(trim((string) ($cfg['cdn']['base_dir'] ?? '')), '/');
    $qrSubdir = trim((string) ($cfg['cdn']['qr_subdir'] ?? ''), '/');
    $fileSuffix = trim((string) ($cfg['cdn']['file_suffix'] ?? ''));

    $targetBaseUrl = rtrim(trim((string) ($cfg['qrcode']['target_base_url'] ?? '')), '/');

    if ($apiUrl === '' || $baseDir === '' || $qrSubdir === '' || $fileSuffix === '' || $targetBaseUrl === '') {
        throw new InvalidArgumentException("Configuration incomplète dans config.ini");
    }

    $options = new QROptions([
        'version'         => Version::AUTO,
        'eccLevel'        => EccLevel::M,
        'outputInterface' => QRGdImageJPEG::class,
        'outputBase64'    => false,
        'scale'           => (int) ($cfg['qrcode']['scale'] ?? 10),
        'quietzoneSize'   => (int) ($cfg['qrcode']['quietzone_size'] ?? 4),
        'quality'         => (int) ($cfg['qrcode']['jpeg_quality'] ?? 95),
    ]);

    $patients = fetchPatients($apiUrl, $timeout);
    $created = 0;
    $skipped = 0;

    foreach ($patients as $patient) {
        if (!is_array($patient) || !isset($patient['id'])) {
            continue;
        }

        $id = (string) $patient['id'];
        $targetPath = "{$baseDir}/{$id}/{$qrSubdir}/{$id}{$fileSuffix}";

        if (is_file($targetPath)) {
            $skipped++;
            continue;
        }

        $qrUrl = "{$targetBaseUrl}/{$id}";
        generateJpgQrCode($qrUrl, $targetPath, $options);
        echo "[CREATED] patient={$id} -> {$targetPath} ({$qrUrl})" . PHP_EOL;
        $created++;
    }

    echo "[SYNC] terminée : {$created} créé(s), {$skipped} déjà présent(s)" . PHP_EOL;
}

$configPath = $argv[1] ?? (getenv('QR_CONFIG_PATH') ?: __DIR__ . '/config.ini');

try {
    $cfg = loadConfig($configPath);
    $interval = (int) ($cfg['worker']['poll_interval_seconds'] ?? 0);

    if ($interval <= 0) {
        syncOnce($cfg);
        exit(0);
    }

    echo "[WORKER] démarré (intervalle = {$interval}s)" . PHP_EOL;
    while (true) {
        try {
            syncOnce($cfg);
        } catch (Throwable $e) {
            fwrite(STDERR, "[ERROR] {$e->getMessage()}" . PHP_EOL);
        }
        sleep($interval);
    }
} catch (Throwable $e) {
    fwrite(STDERR, "[FATAL] {$e->getMessage()}" . PHP_EOL);
    exit(1);
}