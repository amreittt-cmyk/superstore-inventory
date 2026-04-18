import fs from "fs";
import path from "path";
import crypto from "crypto";
import pg from "pg";
import { newDb } from "pg-mem";
import { fileURLToPath } from "url";
import { env } from "../config/env.js";

const __filename = fileURLToPath(import.meta.url);
const __dirname = path.dirname(__filename);

function createPostgresPool() {
  const { Pool } = pg;

  return new Pool({
    connectionString: env.databaseUrl,
    ssl: env.isProduction ? { rejectUnauthorized: false } : false
  });
}

function createMemoryPool() {
  const db = newDb({ autoCreateForeignKeyIndices: true });
  db.public.registerFunction({
    name: "gen_random_uuid",
    returns: "text",
    implementation: () => crypto.randomUUID()
  });

  const schemaPath = path.resolve(__dirname, "../../database/memory-schema.sql");
  const schemaSql = fs.readFileSync(schemaPath, "utf8");
  db.public.none(schemaSql);

  const adapter = db.adapters.createPg();
  return new adapter.Pool();
}

export const pool = env.dbClient === "postgres" ? createPostgresPool() : createMemoryPool();
