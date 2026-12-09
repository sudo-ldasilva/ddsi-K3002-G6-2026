const fs = require("fs");
const path = require("path");
const { MongoClient } = require("mongodb");
const { EJSON } = require("bson");

const DATABASE_NAME = "ddsi-logistica";
const MONGO_URI = process.env.MONGODB_URI || "mongodb://localhost:27017";

const RESET = process.argv.includes("--reset");

const DATA_DIRECTORY = path.join(__dirname, "ddsi-logistica");

const COLLECTIONS = [
    { name: "camiones", file: "ddsi-logistica.camiones.json" },
    { name: "direcciones", file: "ddsi-logistica.direcciones.json" },
    { name: "donacionIndependiente", file: "ddsi-logistica.donacionIndependiente.json" },
    { name: "entregas", file: "ddsi-logistica.entregas.json" },
    { name: "notificaciones", file: "ddsi-logistica.notificaciones.json" },
    { name: "paradas", file: "ddsi-logistica.paradas.json" },
    { name: "ruta", file: "ddsi-logistica.ruta.json" }
];

async function importarDatos() {
    const client = new MongoClient(MONGO_URI);

    try {
        await client.connect();

        console.log("Conectado a MongoDB.");

        const db = client.db(DATABASE_NAME);

        if (RESET) {
            console.log(`Eliminando base de datos ${DATABASE_NAME}...`);
            await db.dropDatabase();
        }

        // Crear las colecciones.
        for (const collection of COLLECTIONS) {
            const exists = await db
                .listCollections({ name: collection.name })
                .hasNext();

            if (!exists) {
                await db.createCollection(collection.name);
                console.log(`Colección creada: ${collection.name}`);
            }
        }

        // Importar los documentos.
        for (const collection of COLLECTIONS) {
            const filePath = path.join(
                DATA_DIRECTORY,
                collection.file
            );

            if (!fs.existsSync(filePath)) {
                throw new Error(`Archivo no encontrado: ${filePath}`);
            }

            const content = fs.readFileSync(filePath, "utf8");

            const documents = EJSON.parse(content, {
                relaxed: false
            });

            if (!Array.isArray(documents)) {
                throw new Error(
                    `${collection.file} no contiene un array JSON.`
                );
            }

            if (documents.length === 0) {
                console.log(
                    `${collection.name}: no hay documentos para importar.`
                );
                continue;
            }

            const result = await db
                .collection(collection.name)
                .insertMany(documents);

            console.log(
                `${collection.name}: ${result.insertedCount} documentos importados.`
            );
        }

        console.log("\nImportación finalizada correctamente.");

    } catch (error) {
        console.error("\nError durante la importación:");
        console.error(error);
        process.exitCode = 1;

    } finally {
        await client.close();
    }
}

importarDatos();
