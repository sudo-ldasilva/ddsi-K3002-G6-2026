#!/bin/bash

alias ddsi_dona="(sleep 8 && PGPASSWORD='Clave123*' psql -U postgres -d ddsi-donaciones -f ../script/donaciones_ubicaciones.sql) & (set -a && source .env && set +a && mvn spring-boot:run)"
alias ddsi_ince="(sleep 8 && PGPASSWORD='Clave123*' psql -U postgres -d ddsi-incentivos -f ../script/incentivos_categorias.sql) & (set -a && source .env && set +a && mvn spring-boot:run)"
alias ddsi_logi="set -a && source .env && set +a && mvn spring-boot:run"
alias ddsi_noti="set -a && source .env && set +a && mvn spring-boot:run"
