<?php

declare(strict_types=1);

require __DIR__ . '/vendor/autoload.php';
require_once __DIR__ . '/qr_utils.php';

use PhpAmqpLib\Connection\AMQPStreamConnection;
use PhpAmqpLib\Message\AMQPMessage;

$cfg = loadConfig(resolveConfigPath($argv));
$queue = trim((string) ($cfg['rabbitmq']['queue'] ?? 'patient.qrcode'));
$qrOptions = createQrOptions($cfg);

$connection = new AMQPStreamConnection(
    (string) ($cfg['rabbitmq']['host'] ?? 'localhost'),
    (int) ($cfg['rabbitmq']['port'] ?? 5672),
    (string) ($cfg['rabbitmq']['username'] ?? 'admin'),
    (string) ($cfg['rabbitmq']['password'] ?? 'admin'),
    (string) ($cfg['rabbitmq']['vhost'] ?? '/')
);

$channel = $connection->channel();
$channel->queue_declare($queue, false, true, false, false);
$channel->basic_qos(0, 1, false);

echo "[WORKER] En écoute sur la file '{$queue}' (Ctrl+C pour arrêter)..." . PHP_EOL;

$callback = function (AMQPMessage $msg) use ($cfg, $qrOptions): void {
    try {
        $data = json_decode($msg->getBody(), true, 512, JSON_THROW_ON_ERROR);
    } catch (Throwable $e) {
        fwrite(STDERR, "[ERROR] Message JSON invalide ignoré : {$msg->getBody()}" . PHP_EOL);
        $msg->nack(false);
        return;
    }

    $event = $data['event'] ?? '';
    $patientId = isset($data['patientId']) ? (string) $data['patientId'] : '';

    if ($patientId === '') {
        fwrite(STDERR, "[ERROR] patientId manquant dans le message" . PHP_EOL);
        $msg->nack(false);
        return;
    }

    try {
        $targetPath = buildQrPath($cfg, $patientId);

        if ($event === 'PATIENT_CREATED') {
            if (is_file($targetPath)) {
                echo "[SKIP] patient={$patientId} (déjà présent)" . PHP_EOL;
            } else {
                $qrUrl = buildQrUrl($cfg, $patientId);
                generateJpgQrCode($qrUrl, $targetPath, $qrOptions);
                echo "[CREATED] patient={$patientId} -> {$targetPath} ({$qrUrl})" . PHP_EOL;
            }
        } elseif ($event === 'PATIENT_DELETED') {
            if (is_file($targetPath)) {
                unlink($targetPath);
                echo "[DELETED] patient={$patientId} -> {$targetPath}" . PHP_EOL;
            }
        } else {
            echo "[IGNORED] Événement inconnu : {$event}" . PHP_EOL;
        }

        $msg->ack();
    } catch (Throwable $e) {
        fwrite(STDERR, "[ERROR] Traitement échoué pour patient={$patientId} : {$e->getMessage()}" . PHP_EOL);
        $msg->nack(true);
    }
};

$channel->basic_consume($queue, '', false, false, false, false, $callback);

try {
    while ($channel->is_consuming()) {
        $channel->wait();
    }
} finally {
    $channel->close();
    $connection->close();
}