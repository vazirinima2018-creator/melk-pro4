package com.melkpro.app.core.session

import javax.inject.Inject
import javax.inject.Singleton

/**
 * Offline-first local session identity.
 * Replaced by real authentication + agency selection in a later milestone.
 */
@Singleton
class ActiveSession @Inject constructor() {
    val agencyId: String = "agency-local-1"
    val userId: String = "owner-local-1"
    val userName: String = "مدیر ملک پرو"
}
