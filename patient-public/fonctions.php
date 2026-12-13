<?php

function e($texte)
{
    return htmlspecialchars((string) $texte, ENT_QUOTES, 'UTF-8');
}

function lireIdPatient($uri)
{
    $chemin = parse_url($uri, PHP_URL_PATH);
    if (preg_match('#^/patient/(\d+)$#', $chemin, $m)) {
        return $m[1];
    }
    return null;
}

function chargerPatient($config, $id)
{
    $url = str_replace('{id}', $id, $config['api']['patient_url']);
    $contexte = stream_context_create(['http' => ['ignore_errors' => true, 'timeout' => 5]]);
    $json = @file_get_contents($url, false, $contexte);

    if ($json === false) {
        return false;
    }
    $patient = json_decode($json, true);
    return isset($patient['id']) ? $patient : null;
}

function infosPatient($patient)
{
    $sexes = ['M' => 'Masculin', 'F' => 'Féminin'];
    $infos = [
        'Date de naissance' => isset($patient['dateNaissance']) ? date('d/m/Y', strtotime($patient['dateNaissance'])) : null,
        'Sexe'              => $sexes[$patient['sexe'] ?? ''] ?? null,
        'Groupe sanguin'    => $patient['groupeSanguin'] ?? null,
        'Téléphone'         => $patient['telephone'] ?? null,
        'Email'             => $patient['email'] ?? null,
        'Adresse'           => $patient['adresse'] ?? null,
    ];
    return array_filter($infos);
}

function preparerPage($config, $uri)
{
    $id = lireIdPatient($uri);
    if ($id === null) {
        http_response_code(404);
        return [null, [], "Page introuvable. Scannez le QR code d'un patient."];
    }

    $patient = chargerPatient($config, $id);
    if ($patient === false) {
        http_response_code(503);
        return [null, [], 'Service indisponible, réessayez plus tard.'];
    }
    if ($patient === null) {
        http_response_code(404);
        return [null, [], "Ce patient n'existe pas."];
    }

    return [$patient, infosPatient($patient), null];
}
