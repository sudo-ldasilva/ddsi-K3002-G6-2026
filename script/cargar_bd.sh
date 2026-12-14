#!/bin/bash

if [[ -z $DOCKER_COMPOSE_FILE ]]; then
    echo "Hay que especificar la variable DOCKER_COMPOSE_FILE"
    exit 1
fi

docker compose -f $DOCKER_COMPOSE_FILE down donaciones incentivos
cd datos_de_prueba

cd donaciones
PGPASSWORD="Clave123*" psql postgresql://localhost:5432/ postgres -v ON_ERROR_STOP=1 -f ddsi-donaciones.sql
cd ..

cd incentivos
PGPASSWORD="Clave123*" psql postgresql://localhost:5433/ postgres -v ON_ERROR_STOP=1 -f ddsi-incentivos.sql
cd ..

cd notificaciones
MONGODB_URI="mongodb://localhost:27017" node importar_datos.js
cd ..

cd logistica
MONGODB_URI="mongodb://localhost:27018" node importar_datos.js
cd ..

cd ..
docker compose -f $DOCKER_COMPOSE_FILE up -d
