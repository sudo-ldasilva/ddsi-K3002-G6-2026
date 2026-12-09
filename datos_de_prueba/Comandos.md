# Comandos para importar datos en la BD

## Importar donaciones

```bash
cd donaciones
psql postgresql://localhost:5432/ddsi-donaciones postgres -v ON_ERROR_STOP=1 -f ddsi-donaciones.sql
```

## Importar incentivos

```bash
cd incentivos
psql postgresql://localhost:5432/ddsi-incentivos postgres -v ON_ERROR_STOP=1 -f ddsi-incentivos.sql
```

## Importar logística

```bash
cd logistica
npm install
MONGODB_URI="mongodb://localhost:27018" node importar_datos.js
```

## Importar notificaciones

```bash
cd notificaciones
npm install
MONGODB_URI="mongodb://localhost:27017" node importar_datos.js
```
