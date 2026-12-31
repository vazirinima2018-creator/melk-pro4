package com.melkpro.app.feature.tools

import android.content.ContentValues
import android.content.Context
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import java.io.File
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.melkpro.app.core.database.*
import com.melkpro.app.core.session.ActiveSession
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject

@HiltViewModel
class BackupViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val propertyDao: PropertyDao,
    private val customerDao: CustomerDao,
    private val requirementDao: CustomerRequirementDao,
    private val transactionDao: TransactionDao,
    private val reminderDao: ReminderDao,
    private val visitDao: VisitDao,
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
    private val propertyExtraDao: PropertyExtraDao,
    private val customerExtraDao: CustomerExtraDao,
    private val session: ActiveSession
) : ViewModel() {

    suspend fun exportBackup(): String = withContext(Dispatchers.IO) {
        val agency = session.agencyId
        val props = propertyDao.observeProperties(agency).first()
        val customers = customerDao.observeCustomers(agency).first()
        val requirements = requirementDao.observeRequirements(agency).first()
        val transactions = transactionDao.observeTransactions(agency).first()
        val reminders = reminderDao.observeReminders(agency).first()
        val visits = visitDao.observeVisits(agency).first()
        val deals = dealDao.observeDeals(agency).first()
        val finance = financeDao.observeRecords(agency).first()
        val tasks = taskDao.observeTasks(agency).first()
        val contacts = contactDao.observeContacts(agency).first()
        val documents = documentDao.observeDocuments(agency).first()
        val activities = activityDao.observeActivity(agency).first()
        val goals = goalDao.observeGoals(agency).first()
        val teams = teamDao.observeTeams(agency).first()
        val checklists = checklistDao.observeChecklists(agency).first()
        val searches = savedSearchDao.observeSearches(agency).first()
        val propExtras = propertyExtraDao.observeAll().first()
        val custExtras = customerExtraDao.observeAll().first()

        fun String.j() = esc(this)
        val json = buildString {
            append("{\n")
            append("\"app\":\"MELK PRO\",\"version\":\"1.0.4\",\"year\":\"1405\",")
            append("\"exportedAt\":").append(System.currentTimeMillis()).append(",\n")
            append("\"properties\":").append(props.toJsonArray { p ->
                "{\"id\":\"${p.id.j()}\",\"title\":\"${p.title.j()}\",\"priceToman\":${p.priceToman},\"depositToman\":${p.depositToman},\"rentToman\":${p.rentToman},\"areaSqm\":${p.areaSqm},\"bedrooms\":${p.bedrooms},\"bathrooms\":${p.bathrooms},\"type\":\"${p.propertyType.j()}\",\"deal\":\"${p.dealType.j()}\",\"district\":\"${p.district.j()}\",\"address\":\"${p.address.j()}\",\"status\":\"${p.status.j()}\",\"consultant\":\"${p.consultantName.j()}\",\"phone\":\"${p.consultantPhone.j()}\",\"createdAt\":${p.createdAt},\"updatedAt\":${p.updatedAt}}"
            }).append(",\n")
            append("\"customers\":").append(customers.toJsonArray { c ->
                "{\"id\":\"${c.id.j()}\",\"name\":\"${c.fullName.j()}\",\"phone\":\"${c.phone.j()}\",\"budgetMaxToman\":${c.budgetMaxToman},\"type\":\"${c.customerType.j()}\",\"stage\":\"${c.stage.j()}\",\"notes\":\"${c.notes.j()}\",\"createdAt\":${c.createdAt}}"
            }).append(",\n")
            append("\"requirements\":").append(requirements.toJsonArray { r ->
                "{\"customerId\":\"${r.customerId.j()}\",\"dealType\":\"${r.dealType.j()}\",\"propertyType\":\"${r.propertyType.j()}\",\"district\":\"${r.preferredDistrict.j()}\",\"minAreaSqm\":${r.minAreaSqm},\"minBedrooms\":${r.minBedrooms},\"maxPriceToman\":${r.maxPriceToman}}"
            }).append(",\n")
            append("\"deals\":").append(deals.toJsonArray { d ->
                "{\"id\":\"${d.id.j()}\",\"propertyId\":\"${d.propertyId.j()}\",\"customerId\":\"${d.customerId.j()}\",\"buyer\":\"${d.buyerName.j()}\",\"seller\":\"${d.sellerName.j()}\",\"amountToman\":${d.amountToman},\"commissionToman\":${d.commissionToman},\"stage\":\"${d.stage.j()}\",\"status\":\"${d.status.j()}\",\"notes\":\"${d.notes.j()}\",\"createdAt\":${d.createdAt}}"
            }).append(",\n")
            append("\"finance\":").append(finance.toJsonArray { f ->
                "{\"id\":\"${f.id.j()}\",\"title\":\"${f.title.j()}\",\"direction\":\"${f.direction.j()}\",\"category\":\"${f.category.j()}\",\"amountToman\":${f.amountToman},\"method\":\"${f.method.j()}\",\"status\":\"${f.status.j()}\",\"party\":\"${f.partyName.j()}\",\"dueAt\":${f.dueAt},\"paidAt\":${f.paidAt},\"notes\":\"${f.notes.j()}\"}"
            }).append(",\n")
            append("\"tasks\":").append(tasks.toJsonArray { t ->
                "{\"id\":\"${t.id.j()}\",\"title\":\"${t.title.j()}\",\"type\":\"${t.type.j()}\",\"status\":\"${t.status.j()}\",\"dueAt\":${t.dueAt},\"assignedTo\":\"${t.assignedTo.j()}\",\"notes\":\"${t.notes.j()}\"}"
            }).append(",\n")
            append("\"contacts\":").append(contacts.toJsonArray { c ->
                "{\"id\":\"${c.id.j()}\",\"propertyId\":\"${c.propertyId.j()}\",\"customerId\":\"${c.customerId.j()}\",\"type\":\"${c.contactType.j()}\",\"summary\":\"${c.summary.j()}\",\"nextAction\":\"${c.nextAction.j()}\",\"contactAt\":${c.contactAt}}"
            }).append(",\n")
            append("\"documents\":").append(documents.toJsonArray { d ->
                "{\"id\":\"${d.id.j()}\",\"title\":\"${d.title.j()}\",\"category\":\"${d.category.j()}\",\"entityType\":\"${d.entityType.j()}\",\"entityId\":\"${d.entityId.j()}\",\"path\":\"${d.localPath.j()}\",\"version\":${d.version},\"locked\":${d.isLocked}}"
            }).append(",\n")
            append("\"visits\":").append(visits.toJsonArray { v ->
                "{\"propertyId\":\"${v.propertyId.j()}\",\"customerId\":\"${v.customerId.j()}\",\"scheduledAt\":${v.scheduledAt},\"status\":\"${v.status.j()}\",\"notes\":\"${v.notes.j()}\"}"
            }).append(",\n")
            append("\"reminders\":").append(reminders.toJsonArray { r ->
                "{\"title\":\"${r.title.j()}\",\"remindAt\":${r.remindAt},\"isCompleted\":${r.isCompleted}}"
            }).append(",\n")
            append("\"transactions_legacy\":").append(transactions.toJsonArray { t ->
                "{\"title\":\"${t.title.j()}\",\"type\":\"${t.type.j()}\",\"amountToman\":${t.amountToman},\"occurredAt\":${t.occurredAt}}"
            }).append(",\n")
            append("\"goals\":").append(goals.toJsonArray { g -> "{\"title\":\"${g.title.j()}\",\"period\":\"${g.period.j()}\",\"target\":${g.targetAmountToman},\"achieved\":${g.achievedAmountToman}}" }).append(",\n")
            append("\"teams\":").append(teams.toJsonArray { t -> "{\"name\":\"${t.name.j()}\",\"branch\":\"${t.branch.j()}\",\"members\":\"${t.memberNames.j()}\"}" }).append(",\n")
            append("\"checklists\":").append(checklists.toJsonArray { c -> "{\"name\":\"${c.name.j()}\",\"category\":\"${c.category.j()}\",\"item\":\"${c.item.j()}\",\"done\":${c.isDone}}" }).append(",\n")
            append("\"savedSearches\":").append(searches.toJsonArray { s -> "{\"label\":\"${s.label.j()}\",\"query\":\"${s.query.j()}\",\"entityType\":\"${s.entityType.j()}\"}" }).append(",\n")
            append("\"propertyExtras\":").append(propExtras.toJsonArray { e -> "{\"propertyId\":\"${e.propertyId.j()}\",\"ownerName\":\"${e.ownerName.j()}\",\"ownerPhone\":\"${e.ownerPhone.j()}\",\"notes\":\"${e.internalNotes.j()}\"}" }).append(",\n")
            append("\"customerExtras\":").append(custExtras.toJsonArray { e -> "{\"customerId\":\"${e.customerId.j()}\",\"nationalCode\":\"${e.nationalCode.j()}\",\"priority\":\"${e.priority.j()}\",\"tags\":\"${e.tags.j()}\"}" }).append(",\n")
            append("\"activities\":").append(activities.take(500).toJsonArray { a -> "{\"actor\":\"${a.actor.j()}\",\"action\":\"${a.action.j()}\",\"entityType\":\"${a.entityType.j()}\",\"entityId\":\"${a.entityId.j()}\",\"detail\":\"${a.detail.j()}\",\"createdAt\":${a.createdAt}}" }).append("\n")
            append("}")
        }

        val stamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
        val fileName = "melkpro-backup-$stamp.json"
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val values = ContentValues().apply {
                put(MediaStore.Downloads.DISPLAY_NAME, fileName)
                put(MediaStore.Downloads.MIME_TYPE, "application/json")
                put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
                put(MediaStore.Downloads.IS_PENDING, 1)
            }
            val uri = context.contentResolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
                ?: throw IllegalStateException("ایجاد فایل پشتیبان ممکن نشد")
            context.contentResolver.openOutputStream(uri)?.use { out ->
                out.write(json.toByteArray(Charsets.UTF_8))
            } ?: throw IllegalStateException("نوشتن فایل پشتیبان ممکن نشد")
            val done = ContentValues().apply { put(MediaStore.Downloads.IS_PENDING, 0) }
            context.contentResolver.update(uri, done, null, null)
        } else {
            @Suppress("DEPRECATION")
            val dir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
            if (!dir.exists() && !dir.mkdirs()) throw IllegalStateException("پوشه Downloads در دسترس نیست")
            File(dir, fileName).writeText(json, Charsets.UTF_8)
        }
        "فایل پشتیبان کامل در Downloads ذخیره شد: $fileName"
    }

    private fun esc(s: String): String = s.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", " ")

    private fun <T> List<T>.toJsonArray(mapper: (T) -> String): String =
        if (isEmpty()) "[]" else joinToString(",", "[", "]") { mapper(it) }
}
