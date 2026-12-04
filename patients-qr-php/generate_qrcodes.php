<?php

declare(strict_types=1);

require __DIR__ . '/vendor/autoload.php';
require_once __DIR__ . '/qr_utils.php';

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

function syncOnce(array $cfg): void
{
    $apiUrl = trim((string) ($cfg['api']['patients_url'] ?? ''));
    $timeout = (int) ($cfg['api']['timeout_seconds'] ?? 10);
    if ($apiUrl === '') {
        throw new InvalidArgumentException("api.patients_url manquant dans config.ini");
    }

    $options = createQrOptions($cfg);
    $patients = fetchPatients($apiUrl, $timeout);
    $created = 0;
    $skipped = 0;

    foreach ($patients as $patient) {
        if (!is_array($patient) || !isset($patient['id'])) {
            continue;
        }

        $id = (string) $patient['id'];
        $targetPath = buildQrPath($cfg, $id);

        if (is_file($targetPath)) {
            $skipped++;
            continue;
        }

        $qrUrl = buildQrUrl($cfg, $id);
        generateJpgQrCode($qrUrl, $targetPath, $options);
        echo "[CREATED] patient={$id} -> {$targetPath} ({$qrUrl})" . PHP_EOL;
        $created++;
    }

    echo "[SYNC] terminée : {$created} créé(s), {$skipped} déjà présent(s)" . PHP_EOL;
}

try {
    $cfg = loadConfig(resolveConfigPath($argv));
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