#!/bin/bash
set -e

cd /var/www/chat
docker compose pull
docker compose up -d