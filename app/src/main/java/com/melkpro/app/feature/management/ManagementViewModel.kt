package com.melkpro.app.feature.management

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.melkpro.app.core.database.*
import com.melkpro.app.core.session.ActiveSession
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ManagementViewModel @Inject constructor(
    private val dealDao: DealDao,
    private val financeDao: FinanceDao,
    private val taskDao: TaskDao,
    private val contactDao: ContactDao,
    private val documentDao: DocumentDao,
    private val activityDao: ActivityDao,
    private val goalDao: GoalDao,
    private val teamDao: TeamDao,
    private val checklistDao: ChecklistDao,
    private val savedSearchDao: SavedSearchDao,
    private val userDao: UserDao,
    private val roleDao: RoleDao,
    private val agencyDao: AgencyDao,
    private val propertyExtraDao: PropertyExtraDao,
    private val customerExtraDao: CustomerExtraDao,
    private val session: ActiveSession
) : ViewModel() {
    val deals: StateFlow<List<DealEntity>> = dealDao.observeDeals(session.agencyId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val finance: StateFlow<List<FinanceRecordEntity>> = financeDao.observeRecords(session.agencyId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val tasks: StateFlow<List<TaskEntity>> = taskDao.observeTasks(session.agencyId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val contacts: StateFlow<List<ContactEntity>> = contactDao.observeContacts(session.agencyId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val documents: StateFlow<List<DocumentEntity>> = documentDao.observeDocuments(session.agencyId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val activities: StateFlow<List<ActivityEntity>> = activityDao.observeActivity(session.agencyId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val goals: StateFlow<List<GoalEntity>> = goalDao.observeGoals(session.agencyId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val teams: StateFlow<List<TeamEntity>> = teamDao.observeTeams(session.agencyId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val checklists: StateFlow<List<ChecklistEntity>> = checklistDao.observeChecklists(session.agencyId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val savedSearches: StateFlow<List<SavedSearchEntity>> = savedSearchDao.observeSearches(session.agencyId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val users: StateFlow<List<UserEntity>> = userDao.observeUsers(session.agencyId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val roles: StateFlow<List<RoleEntity>> = roleDao.observeRoles(session.agencyId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val propertyExtras: StateFlow<List<PropertyExtraEntity>> = propertyExtraDao.observeAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val customerExtras: StateFlow<List<CustomerExtraEntity>> = customerExtraDao.observeAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun log(action: String, entityType: String, entityId: String = "", detail: String = "") {
        viewModelScope.launch {
            activityDao.insert(ActivityEntity(agencyId = session.agencyId, actor = session.userName, action = action, entityType = entityType, entityId = entityId, detail = detail, createdAt = System.currentTimeMillis()))
        }
    }

    fun saveDeal(item: DealEntity) = viewModelScope.launch { dealDao.upsert(item); log("ثبت/ویرایش معامله", "deal", item.id, item.buyerName.ifBlank { item.sellerName }) }
    fun setDealStage(item: DealEntity, stage: String) = viewModelScope.launch { dealDao.setStage(item.id, session.agencyId, stage, System.currentTimeMillis()); log("تغییر مرحله معامله", "deal", item.id, stage) }
    fun deleteDeal(item: DealEntity) = viewModelScope.launch { dealDao.softDelete(item.id, session.agencyId, System.currentTimeMillis()); log("حذف معامله", "deal", item.id) }

    fun saveFinance(item: FinanceRecordEntity) = viewModelScope.launch { financeDao.upsert(item); log("ثبت مالی", "finance", item.id, item.title) }
    fun setFinanceStatus(item: FinanceRecordEntity, status: String) = viewModelScope.launch { financeDao.setStatus(item.id, session.agencyId, status, if (status == "پرداخت‌شده") System.currentTimeMillis() else 0L, System.currentTimeMillis()); log("تغییر وضعیت مالی", "finance", item.id, status) }
    fun deleteFinance(item: FinanceRecordEntity) = viewModelScope.launch { financeDao.softDelete(item.id, session.agencyId, System.currentTimeMillis()) }

    fun saveTask(item: TaskEntity) = viewModelScope.launch { taskDao.upsert(item); log("ثبت پیگیری/وظیفه", "task", item.id, item.title) }
    fun setTaskStatus(item: TaskEntity, status: String) = viewModelScope.launch { taskDao.setStatus(item.id, session.agencyId, status, System.currentTimeMillis()) }
    fun deleteTask(item: TaskEntity) = viewModelScope.launch { taskDao.softDelete(item.id, session.agencyId, System.currentTimeMillis()) }

    fun saveContact(item: ContactEntity) = viewModelScope.launch { contactDao.upsert(item); log("ثبت تماس", "contact", item.id, item.summary) }
    fun deleteContact(item: ContactEntity) = viewModelScope.launch { contactDao.softDelete(item.id, session.agencyId, System.currentTimeMillis()) }

    fun saveDocument(item: DocumentEntity) = viewModelScope.launch { documentDao.upsert(item); log("ثبت سند", "document", item.id, item.title) }
    fun toggleDocumentLock(item: DocumentEntity) = viewModelScope.launch { documentDao.setLocked(item.id, session.agencyId, !item.isLocked, System.currentTimeMillis()) }
    fun deleteDocument(item: DocumentEntity) = viewModelScope.launch { documentDao.softDelete(item.id, session.agencyId, System.currentTimeMillis()) }

    fun saveGoal(item: GoalEntity) = viewModelScope.launch { goalDao.upsert(item) }
    fun saveTeam(item: TeamEntity) = viewModelScope.launch { teamDao.upsert(item) }
    fun saveChecklist(item: ChecklistEntity) = viewModelScope.launch { checklistDao.upsert(item) }
    fun setChecklistDone(item: ChecklistEntity, done: Boolean) = viewModelScope.launch { checklistDao.setDone(item.id, session.agencyId, done) }

    fun saveSearch(label: String, query: String, entityType: String) = viewModelScope.launch {
        savedSearchDao.upsert(SavedSearchEntity(agencyId = session.agencyId, label = label, query = query, entityType = entityType, createdAt = System.currentTimeMillis()))
    }
    fun deleteSearch(item: SavedSearchEntity) = viewModelScope.launch { savedSearchDao.delete(item.id, session.agencyId) }

    fun saveUser(item: UserEntity) = viewModelScope.launch { userDao.upsert(item); log("ثبت/ویرایش کاربر", "user", item.id, item.fullName) }
    fun setUserActive(item: UserEntity, active: Boolean) = viewModelScope.launch { userDao.setActive(item.id, session.agencyId, active, System.currentTimeMillis()) }
    fun setUserRole(item: UserEntity, roleCode: String) = viewModelScope.launch { userDao.setRole(item.id, session.agencyId, roleCode, System.currentTimeMillis()) }

    fun savePropertyExtra(item: PropertyExtraEntity) = viewModelScope.launch { propertyExtraDao.upsert(item) }
    fun saveCustomerExtra(item: CustomerExtraEntity) = viewModelScope.launch { customerExtraDao.upsert(item) }
    fun ensureAgencyProfile(defaultName: String, phone: String) = viewModelScope.launch {
        if (agencyDao.getFirst() == null) {
            val now = System.currentTimeMillis()
            agencyDao.upsert(AgencyEntity(id = session.agencyId, name = defaultName, phone = phone, createdAt = now, updatedAt = now))
        }
    }
}
