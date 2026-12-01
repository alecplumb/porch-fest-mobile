package org.towerporchfest.data

import co.touchlab.kermit.Logger

/**
 * The data layer's logger. One tag for the whole app; a message starts with its subsystem
 * ("sync: …", "http: …"). Each app sets the minimum severity: debug lines in debug builds only.
 */
internal val log = Logger.withTag("PorchFest")
