package com.melkpro.app.core.session

import com.melkpro.app.core.database.UserEntity
import com.melkpro.app.domain.permission.RbacPolicy
import com.melkpro.app.domain.permission.RoleCode
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Local, offline session identity. Every repository reads agencyId/userId from here,
 * so data is always partitioned by the agency the signed-in user belongs to.
 */
@Singleton
class ActiveSession @Inject constructor() {

    var agencyId: String = ""
        private set
    var agencyName: String = ""
        private set
    var userId: String = ""
        private set
    var userName: String = ""
        private set
    var roleCode: String = RoleCode.OWNER.name
        private set

    val isAuthenticated: Boolean get() = userId.isNotEmpty()

    val role: RoleCode get() = RoleCode.from(roleCode)

    fun signIn(user: UserEntity, agencyName: String) {
        agencyId = user.agencyId
        userId = user.id
        userName = user.fullName
        roleCode = user.roleCode
        this.agencyName = agencyName
    }

    fun signOut() {
        agencyId = ""
        userId = ""
        userName = ""
        agencyName = ""
        roleCode = RoleCode.OWNER.name
    }

    fun can(permission: String): Boolean = RbacPolicy.can(role, permission)
}
