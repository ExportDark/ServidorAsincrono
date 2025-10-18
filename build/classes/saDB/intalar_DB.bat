@echo off
echo Creando base de datos saDB...
mysql -u root -p -e "CREATE DATABASE IF NOT EXISTS saDB;"
mysql -u root -p saDB < saDB.sql
echo Base de datos creada con éxito.
pause