#!/usr/bin/env bash
set -e

if [ "$(id -u)" -ne 0 ]; then
    echo "Lancer avec sudo : sudo ./installer.sh"
    exit 1
fi

SOURCE="$(cd "$(dirname "$0")" && pwd)"
CIBLE=/var/www/patient-public

a2enmod -q php8.5

# Virtual host
cp "$SOURCE/apache/patient-public.conf" /etc/apache2/sites-available/patient-public.conf
a2ensite -q patient-public

# Fichiers de la page
mkdir -p "$CIBLE"
rsync -a --delete --exclude apache --exclude installer.sh "$SOURCE/" "$CIBLE/"

apache2ctl configtest
systemctl restart apache2

echo "Page publique installée sur Apache"
