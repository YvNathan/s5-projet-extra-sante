<?php

declare(strict_types=1);

use chillerlan\QRCode\Common\EccLevel;
use chillerlan\QRCode\Common\Version;
use chillerlan\QRCode\Output\QRGdImageJPEG;
use chillerlan\QRCode\Output\QROutputInterface;
use chillerlan\QRCode\QRCode;
use chillerlan\QRCode\QROptions;

function resolveConfigPath(array $argv): string
{
    return $argv[1] ?? (getenv('QR_CONFIG_PATH') ?: __DIR__ . '/config.ini');
}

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

function createQrOptions(array $cfg): QROptions
{
    return new QROptions([
        'version'         => Version::AUTO,
        'eccLevel'        => EccLevel::M,
        'outputType'      => QROutputInterface::GDIMAGE_JPG,
        'outputInterface' => QRGdImageJPEG::class,
        'outputBase64'    => false,
        'scale'           => (int) ($cfg['qrcode']['scale'] ?? 10),
        'quietzoneSize'   => (int) ($cfg['qrcode']['quietzone_size'] ?? 4),
        'quality'         => (int) ($cfg['qrcode']['jpeg_quality'] ?? 95),
    ]);
}

function buildQrPath(array $cfg, string $id): string
{
    $baseDir = rtrim(trim((string) ($cfg['cdn']['base_dir'] ?? '')), '/');
    $qrSubdir = trim((string) ($cfg['cdn']['qr_subdir'] ?? ''), '/');
    $fileSuffix = trim((string) ($cfg['cdn']['file_suffix'] ?? ''));

    if ($baseDir === '' || $qrSubdir === '' || $fileSuffix === '') {
        throw new InvalidArgumentException("Section [cdn] incomplète dans config.ini");
    }

    return "{$baseDir}/{$id}/{$qrSubdir}/{$id}{$fileSuffix}";
}

function buildQrUrl(array $cfg, string $id): string
{
    $targetBaseUrl = rtrim(trim((string) ($cfg['qrcode']['target_base_url'] ?? '')), '/');
    if ($targetBaseUrl === '') {
        throw new InvalidArgumentException("qrcode.target_base_url manquant dans config.ini");
    }

    return "{$targetBaseUrl}/{$id}";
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