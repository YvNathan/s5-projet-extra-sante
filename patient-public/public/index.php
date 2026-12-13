<?php
require __DIR__ . '/../fonctions.php';

$config = parse_ini_file(__DIR__ . '/../config.ini', true);
[$patient, $infos, $erreur] = preparerPage($config, $_SERVER['REQUEST_URI']);
?>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Fiche patient</title>
    <link rel="stylesheet" href="/style.css">
</head>
<body>
<main>
<?php if ($patient): ?>
    <h1><?= e($patient['prenom'] . ' ' . $patient['nom']) ?></h1>
    <img src="<?= e($patient['qrCodeUrl']) ?>" alt="QR code" width="120" onerror="this.remove()">
    <table>
        <?php foreach ($infos as $libelle => $valeur): ?>
            <tr><th><?= e($libelle) ?></th><td><?= e($valeur) ?></td></tr>
        <?php endforeach; ?>
    </table>
<?php else: ?>
    <p><?= e($erreur) ?></p>
<?php endif; ?>
</main>
</body>
</html>
