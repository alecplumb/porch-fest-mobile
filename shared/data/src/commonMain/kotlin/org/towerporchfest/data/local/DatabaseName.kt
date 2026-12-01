package org.towerporchfest.data.local

/**
 * File name of the SQLite cache on both platforms. The database is a cache of the server, so
 * there are no migrations: when the schema changes, change this name. The app then starts with
 * an empty database and the next sync refills it. (v2: sponsors table.)
 */
const val DATABASE_NAME = "porchfest-v2.db"
