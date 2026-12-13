#!/bin/bash

docker compose -f docker-compose-nube.yml down donaciones incentivos
cd datos_de_prueba

cd donaciones
psql postgresql://localhost:5432/ postgres -v ON_ERROR_STOP=1 -f ddsi-donaciones.sql
cd ..

cd incentivos
psql postgresql://localhost:5433/ postgres -v ON_ERROR_STOP=1 -f ddsi-incentivos.sql
cd ..

cd ..
docker compose -f docker-compose-nube.yml up donaciones incentivos -d
