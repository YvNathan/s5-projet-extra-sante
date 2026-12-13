#!/usr/bin/env bash
set -e

if [ "$(id -u)" -ne 0 ]; then
    echo "Lancer avec sudo : sudo ./installer.sh"
    exit 1
fi

SOURCE="$(cd "$(dirname "$0")" && pwd)"

a2enmod -q headers

# Virtual host
cp "$SOURCE/cdn.conf" /etc/apache2/sites-available/cdn.conf
a2ensite -q cdn

apache2ctl configtest
systemctl reload apache2

echo "CDN installé sur Apache"
