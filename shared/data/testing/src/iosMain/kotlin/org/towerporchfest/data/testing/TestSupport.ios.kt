package org.towerporchfest.data.testing

import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.native.inMemoryDriver
import org.towerporchfest.data.local.PorchFestDatabase

actual fun createTestDriver(): SqlDriver = inMemoryDriver(PorchFestDatabase.Schema)
