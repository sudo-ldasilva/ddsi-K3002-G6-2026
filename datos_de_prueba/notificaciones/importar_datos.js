const fs = require("fs");
const path = require("path");
const { MongoClient } = require("mongodb");
const { EJSON } = require("bson");

const DATABASE_NAME = "ddsi-notificaciones";

const MONGO_URI =
    process.env.MONGODB_URI || "mongodb://localhost:27017";

const RESET = process.argv.includes("--reset");

const COLLECTION_NAME = "notificaciones";
const FILE_NAME = "ddsi-notificaciones.notificaciones.json";

async function importarDatos() {
    const client = new MongoClient(MONGO_URI);

    try {
        await client.connect();

        console.log("Conectado a MongoDB.");

        const db = client.db(DATABASE_NAME);

        console.log(`Eliminando base de datos ${DATABASE_NAME} si existe...`);
        await db.dropDatabase();

        console.log(`Base de datos ${DATABASE_NAME} eliminada (si existía).`);

        // Crear la colección si no existe.
        const exists = await db
            .listCollections({ name: COLLECTION_NAME })
            .hasNext();

        if (!exists) {
            await db.createCollection(COLLECTION_NAME);
            console.log(`Colección creada: ${COLLECTION_NAME}`);
        }

        // Leer el archivo JSON.
        const filePath = path.join(__dirname, FILE_NAME);

        if (!fs.existsSync(filePath)) {
            throw new Error(`Archivo no encontrado: ${filePath}`);
        }

        const content = fs.readFileSync(filePath, "utf8");

        const documents = EJSON.parse(content, {
            relaxed: false
        });

        if (!Array.isArray(documents)) {
            throw new Error("El archivo JSON debe contener un array.");
        }

        if (documents.length === 0) {
            console.log("No hay notificaciones para importar.");
        } else {
            const result = await db
                .collection(COLLECTION_NAME)
                .insertMany(documents);

            console.log(
                `${result.insertedCount} notificaciones importadas.`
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
