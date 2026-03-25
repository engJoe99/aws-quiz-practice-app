#!/usr/bin/env bash
set -euo pipefail

service mysql start

echo "Waiting for MySQL to be ready..."
for i in $(seq 1 60); do
  if mysqladmin ping --silent; then
    break
  fi
  sleep 1
done

if ! mysqladmin ping --silent; then
  echo "MySQL failed to start in time"
  exit 1
fi

mysql -uroot <<'SQL'
CREATE DATABASE IF NOT EXISTS quiz_db;
CREATE USER IF NOT EXISTS 'quiz_user'@'localhost' IDENTIFIED BY '123456';
GRANT ALL PRIVILEGES ON quiz_db.* TO 'quiz_user'@'localhost';
FLUSH PRIVILEGES;
SQL

exec java -jar /app/app.jar

