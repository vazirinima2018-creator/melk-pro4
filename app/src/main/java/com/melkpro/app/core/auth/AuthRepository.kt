package com.melkpro.app.core.auth

import com.melkpro.app.core.database.AgencyDao
import com.melkpro.app.core.database.AgencyEntity
import com.melkpro.app.core.database.AuditLogDao
import com.melkpro.app.core.database.AuditLogEntity
import com.melkpro.app.core.database.RoleDao
import com.melkpro.app.core.database.RoleEntity
import com.melkpro.app.core.database.UserDao
import com.melkpro.app.core.database.UserEntity
import com.melkpro.app.core.security.SecurityManager
import com.melkpro.app.core.session.ActiveSession
import com.melkpro.app.core.session.AppPreferences
import com.melkpro.app.domain.permission.RoleCode
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepository @Inject constructor(
    private val userDao: UserDao,
    private val agencyDao: AgencyDao,
    private val roleDao: RoleDao,
    private val auditLogDao: AuditLogDao,
    private val security: SecurityManager,
    private val session: ActiveSession,
    private val preferences: AppPreferences
) {

    suspend fun hasAccounts(): Boolean = userDao.countAll() > 0

    suspend fun restoreSession(): Boolean {
        val id = preferences.signedInUserId
        if (id.isEmpty()) return false
        val user = userDao.findById(id) ?: return false
        if (!user.isActive) return false
        val agency = agencyDao.getFirst()
        session.signIn(user, agency?.name ?: preferences.agencyName)
        return true
    }

    /** First-run setup: creates the agency and its owner account. */
    suspend fun setupAgency(
        agencyName: String,
        managerName: String,
        phone: String,
        username: String,
        password: String
    ): String? {
        val cleanName = agencyName.trim()
        if (cleanName.length < 2) return "نام بنگاه را کامل وارد کنید"
        if (managerName.trim().length < 3) return "نام و نام خانوادگی مدیر را وارد کنید"
        if (username.trim().length < 3) return "نام کاربری باید حداقل ۳ کاراکتر باشد"
        if (password.length < 6) return "رمز عبور باید حداقل ۶ کاراکتر باشد"
        if (userDao.findByUsername(username.trim()) != null) return "این نام کاربری قبلاً ثبت شده است"

        val now = System.currentTimeMillis()
        val agency = AgencyEntity(
            name = cleanName,
            phone = phone.trim(),
            createdAt = now,
            updatedAt = now
        )
        agencyDao.upsert(agency)

        val role = RoleEntity(
            agencyId = agency.id,
            code = RoleCode.OWNER.name,
            nameFa = RoleCode.OWNER.titleFa,
            createdAt = now,
            updatedAt = now
        )
        roleDao.upsert(role)

        val salt = security.generateSalt()
        val owner = UserEntity(
            agencyId = agency.id,
            roleId = role.id,
            roleCode = RoleCode.OWNER.name,
            fullName = managerName.trim(),
            phone = phone.trim(),
            username = username.trim(),
            passwordHash = security.hashPassword(password, salt),
            passwordSalt = salt,
            createdAt = now,
            updatedAt = now,
            createdBy = "system"
        )
        userDao.upsert(owner)

        preferences.agencyName = cleanName
        preferences.agencyPhone = phone.trim()
        preferences.managerName = managerName.trim()

        session.signIn(owner, agency.name)
        preferences.signedInUserId = owner.id
        log(owner.agencyId, owner.id, "setup_agency", "agency", agency.id)
        return null
    }

    suspend fun login(username: String, password: String): String? {
        val user = userDao.findByUsername(username.trim()) ?: return "نام کاربری یا رمز عبور اشتباه است"
        if (!user.isActive) return "این حساب غیرفعال شده است"
        if (security.hashPassword(password, user.passwordSalt) != user.passwordHash) {
            return "نام کاربری یا رمز عبور اشتباه است"
        }
        val agency = agencyDao.getFirst()
        session.signIn(user, agency?.name ?: preferences.agencyName)
        preferences.signedInUserId = user.id
        log(user.agencyId, user.id, "login", "user", user.id)
        return null
    }

    suspend fun logout() {
        if (session.isAuthenticated) {
            log(session.agencyId, session.userId, "logout", "user", session.userId)
        }
        session.signOut()
        preferences.signedInUserId = ""
    }

    suspend fun createUser(
        fullName: String,
        username: String,
        phone: String,
        password: String,
        role: RoleCode
    ): String? {
        if (!session.can("employees:write")) return "شما اجازه افزودن کاربر جدید را ندارید"
        val cleanName = fullName.trim()
        if (cleanName.length < 3) return "نام و نام خانوادگی را کامل وارد کنید"
        if (username.trim().length < 3) return "نام کاربری باید حداقل ۳ کاراکتر باشد"
        if (password.length < 6) return "رمز عبور باید حداقل ۶ کاراکتر باشد"
        if (userDao.findByUsername(username.trim()) != null) return "این نام کاربری قبلاً ثبت شده است"

        val now = System.currentTimeMillis()
        val roleEntity = RoleEntity(
            agencyId = session.agencyId,
            code = role.name,
            nameFa = role.titleFa,
            createdAt = now,
            updatedAt = now
        )
        roleDao.upsert(roleEntity)

        val salt = security.generateSalt()
        val user = UserEntity(
            agencyId = session.agencyId,
            roleId = roleEntity.id,
            roleCode = role.name,
            fullName = cleanName,
            phone = phone.trim(),
            username = username.trim(),
            passwordHash = security.hashPassword(password, salt),
            passwordSalt = salt,
            createdAt = now,
            updatedAt = now,
            createdBy = session.userId
        )
        userDao.upsert(user)
        log(session.agencyId, session.userId, "create_user", "user", user.id)
        return null
    }

    private suspend fun log(agencyId: String, userId: String, action: String, entityType: String, entityId: String) {
        auditLogDao.insert(
            AuditLogEntity(
                agencyId = agencyId,
                userId = userId,
                action = action,
                entityType = entityType,
                entityId = entityId,
                createdAt = System.currentTimeMillis()
            )
        )
    }
}
