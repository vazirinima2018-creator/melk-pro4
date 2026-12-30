package com.melkpro.app.feature.tools

import android.content.ContentValues
import android.content.Context
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import java.io.File
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.melkpro.app.core.database.CustomerDao
import com.melkpro.app.core.database.CustomerRequirementDao
import com.melkpro.app.core.database.PropertyDao
import com.melkpro.app.core.database.ReminderDao
import com.melkpro.app.core.database.TransactionDao
import com.melkpro.app.core.database.VisitDao
import com.melkpro.app.core.session.ActiveSession
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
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
    private val session: ActiveSession
) : ViewModel() {

    suspend fun exportBackup(): String = withContext(Dispatchers.IO) {
        val agency = session.agencyId
        val props = propertyDao.observeProperties(agency)
            .let { flow -> kotlinx.coroutines.flow.first(flow) }
        val customers = kotlinx.coroutines.flow.first(customerDao.observeCustomers(agency))
        val requirements = kotlinx.coroutines.flow.first(requirementDao.observeRequirements(agency))
        val transactions = kotlinx.coroutines.flow.first(transactionDao.observeTransactions(agency))
        val reminders = kotlinx.coroutines.flow.first(reminderDao.observeReminders(agency))
        val visits = kotlinx.coroutines.flow.first(visitDao.observeVisits(agency))

        val json = buildString {
            append("{\n")
            append("\"app\":\"MELK PRO\",\"version\":\"1.0.3\",\"year\":\"1405\",")
            append("\"exportedAt\":").append(System.currentTimeMillis()).append(",\n")
            append("\"properties\":").append(props.toJsonArray { p ->
                """{"id":"${esc(p.id)}","title":"${esc(p.title)}","priceToman":${p.priceToman},"areaSqm":${p.areaSqm},"type":"${esc(p.propertyType)}","deal":"${esc(p.dealType)}","district":"${esc(p.district)}"}"""
            }).append(",\n")
            append("\"customers\":").append(customers.toJsonArray { c ->
                """{"id":"${esc(c.id)}","name":"${esc(c.fullName)}","phone":"${esc(c.phone)}","budgetMaxToman":${c.budgetMaxToman},"stage":"${esc(c.stage)}"}"""
            }).append(",\n")
            append("\"requirements\":").append(requirements.toJsonArray { r ->
                """{"customerId":"${esc(r.customerId)}","propertyType":"${esc(r.propertyType)}","maxPriceToman":${r.maxPriceToman}}"""
            }).append(",\n")
            append("\"transactions\":").append(transactions.toJsonArray { t ->
                """{"title":"${esc(t.title)}","type":"${esc(t.type)}","amountToman":${t.amountToman},"occurredAt":${t.occurredAt}}"""
            }).append(",\n")
            append("\"reminders\":").append(reminders.toJsonArray { r ->
                """{"title":"${esc(r.title)}","remindAt":${r.remindAt},"isCompleted":${r.isCompleted}}"""
            }).append(",\n")
            append("\"visits\":").append(visits.toJsonArray { v ->
                """{"propertyId":"${esc(v.propertyId)}","scheduledAt":${v.scheduledAt},"status":"${esc(v.status)}"}"""
            }).append("\n}")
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
                ?: throw IllegalStateException("امکان ایجاد فایل پشتیبان فراهم نشد")
            context.contentResolver.openOutputStream(uri)?.use { out ->
                out.write(json.toByteArray(Charsets.UTF_8))
            } ?: throw IllegalStateException("امکان نوشتن فایل پشتیبان فراهم نشد")
            val done = ContentValues().apply { put(MediaStore.Downloads.IS_PENDING, 0) }
            context.contentResolver.update(uri, done, null, null)
        } else {
            @Suppress("DEPRECATION")
            val dir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
            if (!dir.exists() && !dir.mkdirs()) throw IllegalStateException("پوشه Downloads در دسترس نیست")
            File(dir, fileName).writeText(json, Charsets.UTF_8)
        }
        "پشتیبان در پوشه Downloads با نام $fileName ذخیره شد"
    }

    private fun esc(s: String): String = s.replace("\\", "\\\\").replace("\"", "\\\"")

    private fun <T> List<T>.toJsonArray(mapper: (T) -> String): String =
        if (isEmpty()) "[]" else joinToString(",", "[", "]") { mapper(it) }
}
