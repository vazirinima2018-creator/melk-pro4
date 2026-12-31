package com.melkpro.app.feature.management

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.melkpro.app.core.common.PersianUtils
import com.melkpro.app.core.database.*
import com.melkpro.app.core.design.*
import com.melkpro.app.feature.deals.PickerField

@Composable
fun TasksScreen(tasks: List<TaskEntity>, customers: List<CustomerEntity>, properties: List<PropertyEntity>, onBack: () -> Unit, onSave: (TaskEntity) -> Unit, onSetStatus: (TaskEntity, String) -> Unit, onDelete: (TaskEntity) -> Unit) {
    var showAdd by remember { mutableStateOf(false) }
    var edit by remember { mutableStateOf<TaskEntity?>(null) }
    var filter by remember { mutableStateOf("ظ‡ظ…ظ‡") }
    val filtered = tasks.filter { filter == "ظ‡ظ…ظ‡" || it.status == filter || it.type == filter }
    val overdue = tasks.count { it.status != "ط§ظ†ط¬ط§ظ…â€Œط´ط¯ظ‡" && it.dueAt > 0 && it.dueAt < System.currentTimeMillis() }
    Column(Modifier.fillMaxSize().background(MelkProColors.Background).padding(16.dp)) {
        ScreenTop("ظ¾غŒع¯غŒط±غŒâ€Œظ‡ط§ ظˆ ظˆط¸ط§غŒظپ", "${PersianUtils.toPersianDigits(overdue.toString())} ظ…ظˆط±ط¯ ط¹ظ‚ط¨â€Œط§ظپطھط§ط¯ظ‡", onBack) { edit = null; showAdd = true }
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("ظ‡ظ…ظ‡","ط¯ط± ط§ظ†طھط¸ط§ط±","ط§ظ†ط¬ط§ظ…â€Œط´ط¯ظ‡","ظ¾غŒع¯غŒط±غŒ","طھظ…ط§ط³","ط¨ط§ط²ط¯غŒط¯").forEach { s -> FilterChip(selected = filter==s, onClick={filter=s}, label={Text(s, fontSize=11.sp)}) }
        }
        Spacer(Modifier.height(10.dp))
        if (filtered.isEmpty()) EmptyState(Icons.Rounded.CheckCircle, "ظ…ظˆط±ط¯غŒ ط«ط¨طھ ظ†ط´ط¯ظ‡", "ظ¾غŒع¯غŒط±غŒ طھظ…ط§ط³طŒ ظ…ط°ط§ع©ط±ظ‡طŒ ظ…ط¯ط§ط±ع© غŒط§ ظ¾ط±ط¯ط§ط®طھ ط±ط§ ط«ط¨طھ ع©ظ†غŒط¯")
        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(filtered, key={it.id}) { t ->
                val isOverdue = t.status != "ط§ظ†ط¬ط§ظ…â€Œط´ط¯ظ‡" && t.dueAt > 0 && t.dueAt < System.currentTimeMillis()
                MelkCard(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(t.title, fontWeight = FontWeight.Bold, color = MelkProColors.TextPrimary)
                                Text("${t.type} â€¢ ظ…ط³ط¦ظˆظ„: ${t.assignedTo.ifBlank { "â€”" }}", fontSize = 11.sp, color = MelkProColors.TextSecondary)
                                Text("ط³ط±ط±ط³غŒط¯: ${PersianUtils.formatJalaliDateTime(t.dueAt)}", fontSize = 11.sp, color = if (isOverdue) MelkProColors.HeartRed else MelkProColors.PrimaryGreen)
                            }
                            StatusBadge(if (isOverdue && t.status != "ط§ظ†ط¬ط§ظ…â€Œط´ط¯ظ‡") "ط¹ظ‚ط¨â€Œط§ظپطھط§ط¯ظ‡" else t.status)
                        }
                        if (t.notes.isNotBlank()) Text(t.notes, fontSize = 11.sp, color = MelkProColors.TextSecondary)
                        Row {
                            TextButton(onClick={ onSetStatus(t, if (t.status=="ط§ظ†ط¬ط§ظ…â€Œط´ط¯ظ‡") "ط¯ط± ط§ظ†طھط¸ط§ط±" else "ط§ظ†ط¬ط§ظ…â€Œط´ط¯ظ‡") }) { Text(if (t.status=="ط§ظ†ط¬ط§ظ…â€Œط´ط¯ظ‡") "ط¨ط§ط²ع¯ط´طھ" else "ط§ظ†ط¬ط§ظ… ط´ط¯") }
                            TextButton(onClick={ edit=t; showAdd=true }) { Text("ظˆغŒط±ط§غŒط´") }
                            TextButton(onClick={ onDelete(t) }) { Text("ط­ط°ظپ", color = MelkProColors.HeartRed) }
                        }
                    }
                }
            }
            item { Spacer(Modifier.height(20.dp)) }
        }
    }
    if (showAdd) TaskEditor(edit, customers, properties, onDismiss={showAdd=false}) { onSave(it); showAdd=false }
}

@Composable private fun TaskEditor(initial: TaskEntity?, customers: List<CustomerEntity>, properties: List<PropertyEntity>, onDismiss: () -> Unit, onSave: (TaskEntity) -> Unit) {
    var title by remember { mutableStateOf(initial?.title.orEmpty()) }
    var type by remember { mutableStateOf(initial?.type ?: "ظ¾غŒع¯غŒط±غŒ") }
    var assignee by remember { mutableStateOf(initial?.assignedTo.orEmpty()) }
    var due by remember { mutableStateOf(if ((initial?.dueAt ?: 0L) > 0) PersianUtils.formatJalaliDate(initial!!.dueAt) else PersianUtils.formatJalaliDate(System.currentTimeMillis()+86_400_000L)) }
    var notes by remember { mutableStateOf(initial?.notes.orEmpty()) }
    val now = System.currentTimeMillis()
    AlertDialog(onDismissRequest=onDismiss, confirmButton={ TextButton(onClick={
        val p = due.split("/").mapNotNull { PersianUtils.toEnglishDigits(it).trim().toIntOrNull() }
        val dueAt = if (p.size==3) PersianUtils.jalaliToMillis(p[0],p[1],p[2]) + 10*3600_000L else now+86_400_000L
        onSave((initial ?: TaskEntity(agencyId="agency-local-1", createdAt=now, createdBy="owner-local-1")).copy(
            title=title.trim().ifBlank { type }, type=type, assignedTo=assignee.trim(), dueAt=dueAt, notes=notes.trim(), updatedAt=now))
    }){Text("ط°ط®غŒط±ظ‡")} }, dismissButton={ TextButton(onClick=onDismiss){Text("ط§ظ†طµط±ط§ظپ")} }, title={Text(if(initial==null)"ط«ط¨طھ ظ¾غŒع¯غŒط±غŒ/ظˆط¸غŒظپظ‡" else "ظˆغŒط±ط§غŒط´")},
        text={ Column(verticalArrangement=Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(title,{title=it}, label={Text("ط¹ظ†ظˆط§ظ†")}, singleLine=true)
            PickerField("ظ†ظˆط¹", listOf("ظ¾غŒع¯غŒط±غŒ","طھظ…ط§ط³","ط¨ط§ط²ط¯غŒط¯","ظ…ط°ط§ع©ط±ظ‡","ظ…ط¯ط§ط±ع©","ظ‚ط±ط§ط±ط¯ط§ط¯","ظ¾ط±ط¯ط§ط®طھ","طھظ…ط¯غŒط¯ ط§ط¬ط§ط±ظ‡").map{it to it}, type){type=it}
            OutlinedTextField(assignee,{assignee=it}, label={Text("ظ…ط³ط¦ظˆظ„")}, singleLine=true)
            OutlinedTextField(due,{due=it}, label={Text("طھط§ط±غŒط® ط³ط±ط±ط³غŒط¯ ط´ظ…ط³غŒ (1405/01/15)")}, singleLine=true)
            OutlinedTextField(notes,{notes=it}, label={Text("غŒط§ط¯ط¯ط§ط´طھ")})
        } })
}

@Composable
fun DocumentsScreen(documents: List<DocumentEntity>, onBack: () -> Unit, onSave: (DocumentEntity) -> Unit, onToggleLock: (DocumentEntity) -> Unit, onDelete: (DocumentEntity) -> Unit) {
    var showAdd by remember { mutableStateOf(false) }
    var edit by remember { mutableStateOf<DocumentEntity?>(null) }
    Column(Modifier.fillMaxSize().background(MelkProColors.Background).padding(16.dp)) {
        ScreenTop("ط§ط³ظ†ط§ط¯ ظˆ ظ…ط¯ط§ط±ع©", "${PersianUtils.toPersianDigits(documents.size.toString())} ط³ظ†ط¯", onBack) { edit=null; showAdd=true }
        Spacer(Modifier.height(10.dp))
        if (documents.isEmpty()) EmptyState(Icons.Rounded.Description, "ط³ظ†ط¯غŒ ط«ط¨طھ ظ†ط´ط¯ظ‡", "ط³ظ†ط¯طŒ ظ‚ط±ط§ط±ط¯ط§ط¯طŒ ظ…ط¯ط±ع© ظ…ط§ظ„ع©غŒطھ غŒط§ ظپط§غŒظ„ PDF ط±ط§ ط«ط¨طھ ع©ظ†غŒط¯")
        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(documents, key={it.id}) { d ->
                MelkCard(Modifier.fillMaxWidth()) {
                    Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(if (d.isLocked) Icons.Rounded.Lock else Icons.Rounded.Description, null, tint = MelkProColors.PrimaryGreen)
                        Spacer(Modifier.width(10.dp))
                        Column(Modifier.weight(1f)) {
                            Text(d.title, fontWeight = FontWeight.Bold, color = MelkProColors.TextPrimary)
                            Text("${d.category} â€¢ ${d.entityType} â€¢ ظ†ط³ط®ظ‡ ${PersianUtils.toPersianDigits(d.version.toString())}", fontSize = 11.sp, color = MelkProColors.TextSecondary)
                            if (d.localPath.isNotBlank()) Text(d.localPath, fontSize = 10.sp, color = MelkProColors.TextSecondary, maxLines = 1)
                        }
                    }
                    Row(Modifier.padding(horizontal = 8.dp)) {
                        TextButton(onClick={ onToggleLock(d) }) { Text(if (d.isLocked) "ط¨ط§ط² ع©ط±ط¯ظ† ظ‚ظپظ„" else "ظ‚ظپظ„") }
                        TextButton(onClick={ edit=d; showAdd=true }) { Text("ظˆغŒط±ط§غŒط´") }
                        TextButton(onClick={ onDelete(d) }, enabled = !d.isLocked) { Text("ط­ط°ظپ", color = if (d.isLocked) MelkProColors.TextSecondary else MelkProColors.HeartRed) }
                    }
                }
            }
            item { Spacer(Modifier.height(20.dp)) }
        }
    }
    if (showAdd) DocumentEditor(edit, onDismiss={showAdd=false}) { onSave(it); showAdd=false }
}

@Composable private fun DocumentEditor(initial: DocumentEntity?, onDismiss: () -> Unit, onSave: (DocumentEntity) -> Unit) {
    var title by remember { mutableStateOf(initial?.title.orEmpty()) }
    var category by remember { mutableStateOf(initial?.category ?: "ط³ظ†ط¯ ظ…ط§ظ„ع©غŒطھ") }
    var entityType by remember { mutableStateOf(initial?.entityType ?: "ظ…ظ„ع©") }
    var path by remember { mutableStateOf(initial?.localPath.orEmpty()) }
    var notes by remember { mutableStateOf(initial?.notes.orEmpty()) }
    val now = System.currentTimeMillis()
    AlertDialog(onDismissRequest=onDismiss, confirmButton={ TextButton(onClick={
        onSave((initial ?: DocumentEntity(agencyId="agency-local-1", createdAt=now, createdBy="owner-local-1")).copy(
            title=title.trim().ifBlank { "ط³ظ†ط¯ ط¬ط¯غŒط¯" }, category=category, entityType=entityType, localPath=path.trim(), notes=notes.trim(), updatedAt=now, version=(initial?.version?:0)+1))
    }){Text("ط°ط®غŒط±ظ‡")} }, dismissButton={ TextButton(onClick=onDismiss){Text("ط§ظ†طµط±ط§ظپ")} }, title={Text("ط«ط¨طھ ط³ظ†ط¯/ظ…ط¯ط±ع©")},
        text={ Column(verticalArrangement=Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(title,{title=it}, label={Text("ط¹ظ†ظˆط§ظ† ط³ظ†ط¯")})
            PickerField("ط¯ط³طھظ‡", listOf("ط³ظ†ط¯ ظ…ط§ظ„ع©غŒطھ","ظ‚ط±ط§ط±ط¯ط§ط¯","ظ…ط¯ط±ع© ظ‡ظˆغŒطھغŒ","ظˆع©ط§ظ„طھظ†ط§ظ…ظ‡","ع†ع©","ط±ط³غŒط¯","طھطµظˆغŒط±","PDF","ط³ط§غŒط±").map{it to it}, category){category=it}
            PickerField("ظ…ط±ط¨ظˆط· ط¨ظ‡", listOf("ظ…ظ„ع©","ظ…ط´طھط±غŒ","ظ…ط¹ط§ظ…ظ„ظ‡","ط¨ظ†ع¯ط§ظ‡").map{it to it}, entityType){entityType=it}
            OutlinedTextField(path,{path=it}, label={Text("ظ…ط³غŒط± ظپط§غŒظ„/غŒط§ط¯ط¯ط§ط´طھ ظ…ط­ظ„ ظ†ع¯ظ‡ط¯ط§ط±غŒ")})
            OutlinedTextField(notes,{notes=it}, label={Text("طھظˆط¶غŒط­ط§طھ")})
        } })
}

@Composable
fun ReportsScreen(properties: List<PropertyEntity>, customers: List<CustomerEntity>, deals: List<DealEntity>, finance: List<FinanceRecordEntity>, tasks: List<TaskEntity>, contacts: List<ContactEntity>, onBack: () -> Unit) {
    val now = System.currentTimeMillis()
    val monthStart = now - 30L*86_400_000L
    val newCustomers = customers.count { it.createdAt >= monthStart }
    val activeDeals = deals.count { it.stage !in listOf("ظ…ط®طھظˆظ…ظ‡","ظ„ط؛ظˆ") }
    val wonDeals = deals.count { it.stage == "ظ…ط®طھظˆظ…ظ‡" }
    val lostDeals = deals.count { it.stage == "ظ„ط؛ظˆ" || it.failureReason.isNotBlank() }
    val income = finance.filter { it.direction=="ط¯ط±ط¢ظ…ط¯" }.sumOf { it.amountToman }
    val expense = finance.filter { it.direction=="ظ‡ط²غŒظ†ظ‡" }.sumOf { it.amountToman }
    val overdueTasks = tasks.count { it.status!="ط§ظ†ط¬ط§ظ…â€Œط´ط¯ظ‡" && it.dueAt in 1 until now }
    val dueChecks = finance.count { it.category=="ع†ع©" && it.status!="ظ¾ط±ط¯ط§ط®طھâ€Œط´ط¯ظ‡" }
    val noFollowup = customers.count { c -> contacts.none { it.customerId == c.id } }

    Column(Modifier.fillMaxSize().background(MelkProColors.Background).padding(16.dp).verticalScroll(rememberScrollState())) {
        ScreenTop("ع¯ط²ط§ط±ط´â€Œظ‡ط§غŒ ظ…ط¯غŒط±غŒطھغŒ", "ط®ظ„ط§طµظ‡ ط¹ظ…ظ„ع©ط±ط¯ ط¨ظ†ع¯ط§ظ‡", onBack)
        Spacer(Modifier.height(12.dp))
        ReportCard("ط¹ظ…ظ„ع©ط±ط¯ ظپط§غŒظ„غŒظ†ع¯", listOf(
            "ع©ظ„ ظپط§غŒظ„â€Œظ‡ط§غŒ ظ…ظ„ع©غŒ" to PersianUtils.toPersianDigits(properties.size.toString()),
            "ظپط§غŒظ„â€Œظ‡ط§غŒ ظپط¹ط§ظ„" to PersianUtils.toPersianDigits(properties.count { it.status=="ACTIVE" }.toString()),
            "ظپط§غŒظ„â€Œظ‡ط§غŒ ظپط±ظˆط´" to PersianUtils.toPersianDigits(properties.count { it.dealType=="ظپط±ظˆط´" }.toString()),
            "ظپط§غŒظ„â€Œظ‡ط§غŒ ط§ط¬ط§ط±ظ‡" to PersianUtils.toPersianDigits(properties.count { it.dealType=="ط§ط¬ط§ط±ظ‡" }.toString())
        ))
        ReportCard("ظ…ط´طھط±غŒط§ظ† ظˆ ظ¾غŒع¯غŒط±غŒ", listOf(
            "ع©ظ„ ظ…ط´طھط±غŒط§ظ†" to PersianUtils.toPersianDigits(customers.size.toString()),
            "ظ…ط´طھط±غŒط§ظ† ط¬ط¯غŒط¯ غ³غ° ط±ظˆط²" to PersianUtils.toPersianDigits(newCustomers.toString()),
            "ظ…ط´طھط±غŒط§ظ† ط¨ط¯ظˆظ† ظ¾غŒع¯غŒط±غŒ" to PersianUtils.toPersianDigits(noFollowup.toString()),
            "ظ¾غŒع¯غŒط±غŒ ط¹ظ‚ط¨â€Œط§ظپطھط§ط¯ظ‡" to PersianUtils.toPersianDigits(overdueTasks.toString())
        ))
        ReportCard("ظ…ط¹ط§ظ…ظ„ط§طھ", listOf(
            "ظ…ط¹ط§ظ…ظ„ط§طھ ط¬ط§ط±غŒ" to PersianUtils.toPersianDigits(activeDeals.toString()),
            "ظ…ط¹ط§ظ…ظ„ط§طھ ظ…ظˆظپظ‚" to PersianUtils.toPersianDigits(wonDeals.toString()),
            "ظ…ط¹ط§ظ…ظ„ط§طھ ظ†ط§ظ…ظˆظپظ‚/ظ„ط؛ظˆ" to PersianUtils.toPersianDigits(lostDeals.toString()),
            "ع©ظ„ ظ¾ط±ظˆظ†ط¯ظ‡â€Œظ‡ط§" to PersianUtils.toPersianDigits(deals.size.toString())
        ))
        ReportCard("ظ…ط§ظ„غŒ", listOf(
            "ط¯ط±ط¢ظ…ط¯" to PersianUtils.formatToman(income),
            "ظ‡ط²غŒظ†ظ‡" to PersianUtils.formatToman(expense),
            "ط³ظˆط¯/ظ…ط§ظ†ط¯ظ‡" to PersianUtils.formatToman(income-expense),
            "ع†ع©â€Œظ‡ط§غŒ طھط³ظˆغŒظ‡â€Œظ†ط´ط¯ظ‡" to PersianUtils.toPersianDigits(dueChecks.toString())
        ))
        Spacer(Modifier.height(24.dp))
    }
}

@Composable private fun ReportCard(title: String, rows: List<Pair<String,String>>) {
    MelkCard(Modifier.fillMaxWidth().padding(bottom = 10.dp)) {
        Column(Modifier.padding(14.dp)) {
            Text(title, fontWeight = FontWeight.Bold, color = MelkProColors.PrimaryGreen)
            Spacer(Modifier.height(8.dp))
            rows.forEach { (k,v) ->
                Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(k, fontSize = 12.sp, color = MelkProColors.TextSecondary)
                    Text(v, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = MelkProColors.TextPrimary)
                }
            }
        }
    }
}

@Composable
fun StaffScreen(users: List<UserEntity>, teams: List<TeamEntity>, goals: List<GoalEntity>, onBack: () -> Unit, onSaveUser: (UserEntity) -> Unit, onToggleActive: (UserEntity) -> Unit, onSaveTeam: (TeamEntity) -> Unit, onSaveGoal: (GoalEntity) -> Unit) {
    var showUser by remember { mutableStateOf(false) }
    var showTeam by remember { mutableStateOf(false) }
    var showGoal by remember { mutableStateOf(false) }
    val now = System.currentTimeMillis()
    Column(Modifier.fillMaxSize().background(MelkProColors.Background).padding(16.dp).verticalScroll(rememberScrollState())) {
        ScreenTop("ظ…ط´ط§ظˆط±ط§ظ†طŒ ظ†ظ‚ط´â€Œظ‡ط§ ظˆ طھغŒظ…", "${PersianUtils.toPersianDigits(users.size.toString())} ع©ط§ط±ط¨ط±", onBack)
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick={showUser=true}, colors = ButtonDefaults.buttonColors(containerColor = MelkProColors.PrimaryGreen)) { Text("ع©ط§ط±ط¨ط± ط¬ط¯غŒط¯") }
            OutlinedButton(onClick={showTeam=true}) { Text("طھغŒظ…/ط´ط¹ط¨ظ‡") }
            OutlinedButton(onClick={showGoal=true}) { Text("ظ‡ط¯ظپ") }
        }
        Spacer(Modifier.height(12.dp))
        SectionHeader("ع©ط§ط±ط¨ط±ط§ظ† ظˆ ظ†ظ‚ط´â€Œظ‡ط§")
        users.forEach { u ->
            MelkCard(Modifier.fillMaxWidth().padding(bottom = 8.dp)) {
                Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(u.fullName, fontWeight = FontWeight.Bold, color = MelkProColors.TextPrimary)
                        Text("${u.roleCode} â€¢ ${u.phone}", fontSize = 11.sp, color = MelkProColors.TextSecondary)
                        Text(if (u.isActive) "ظپط¹ط§ظ„" else "ط؛غŒط±ظپط¹ط§ظ„", fontSize = 11.sp, color = if (u.isActive) MelkProColors.Success else MelkProColors.HeartRed)
                    }
                    TextButton(onClick={ onToggleActive(u) }) { Text(if (u.isActive) "ط؛غŒط±ظپط¹ط§ظ„" else "ظپط¹ط§ظ„") }
                }
            }
        }
        Spacer(Modifier.height(10.dp))
        SectionHeader("طھغŒظ…â€Œظ‡ط§ ظˆ ط´ط¹ط¨")
        teams.forEach { t ->
            MelkCard(Modifier.fillMaxWidth().padding(bottom = 8.dp)) { Column(Modifier.padding(14.dp)) {
                Text(t.name, fontWeight = FontWeight.Bold, color = MelkProColors.TextPrimary)
                Text("ط´ط¹ط¨ظ‡: ${t.branch}", fontSize = 11.sp, color = MelkProColors.TextSecondary)
                Text("ط§ط¹ط¶ط§: ${t.memberNames}", fontSize = 11.sp, color = MelkProColors.TextSecondary)
            } }
        }
        Spacer(Modifier.height(10.dp))
        SectionHeader("ط§ظ‡ط¯ط§ظپ ظپط±ظˆط´")
        goals.forEach { g ->
            MelkCard(Modifier.fillMaxWidth().padding(bottom = 8.dp)) { Column(Modifier.padding(14.dp)) {
                Text("${g.title} (${g.period})", fontWeight = FontWeight.Bold, color = MelkProColors.TextPrimary)
                Text("ظ‡ط¯ظپ: ${PersianUtils.formatToman(g.targetAmountToman)} â€¢ ظ…ط­ظ‚ظ‚â€Œط´ط¯ظ‡: ${PersianUtils.formatToman(g.achievedAmountToman)}", fontSize = 11.sp, color = MelkProColors.TextSecondary)
            } }
        }
        Spacer(Modifier.height(24.dp))
    }

    if (showUser) {
        var name by remember { mutableStateOf("") }; var phone by remember { mutableStateOf("") }; var username by remember { mutableStateOf("") }; var role by remember { mutableStateOf("CONSULTANT") }
        AlertDialog(onDismissRequest={showUser=false}, confirmButton={ TextButton(onClick={
            val n=now; onSaveUser(UserEntity(agencyId="agency-local-1", roleId=role, roleCode=role, fullName=name.trim().ifBlank{"ع©ط§ط±ط¨ط± ط¬ط¯غŒط¯"}, phone=phone.trim(), username=username.trim().ifBlank{name.trim()}, passwordHash="", passwordSalt="", createdAt=n, updatedAt=n, createdBy="owner-local-1")); showUser=false
        }){Text("ط°ط®غŒط±ظ‡")} }, dismissButton={TextButton(onClick={showUser=false}){Text("ط§ظ†طµط±ط§ظپ")}}, title={Text("ع©ط§ط±ط¨ط± ط¬ط¯غŒط¯")}, text={ Column(verticalArrangement=Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(name,{name=it}, label={Text("ظ†ط§ظ…")})
            OutlinedTextField(phone,{phone=it}, label={Text("ظ…ظˆط¨ط§غŒظ„")})
            OutlinedTextField(username,{username=it}, label={Text("ظ†ط§ظ… ع©ط§ط±ط¨ط±غŒ")})
            PickerField("ظ†ظ‚ط´", listOf("OWNER" to "ظ…ط§ظ„ع©", "MANAGER" to "ظ…ط¯غŒط±", "CONSULTANT" to "ظ…ط´ط§ظˆط±", "ACCOUNTANT" to "ط­ط³ط§ط¨ط¯ط§ط±", "SECRETARY" to "ظ…ظ†ط´غŒ"), role){role=it}
        }})
    }
    if (showTeam) {
        var name by remember { mutableStateOf("") }; var branch by remember { mutableStateOf("ط´ط¹ط¨ظ‡ ط§طµظ„غŒ") }; var members by remember { mutableStateOf("") }
        AlertDialog(onDismissRequest={showTeam=false}, confirmButton={ TextButton(onClick={ onSaveTeam(TeamEntity(agencyId="agency-local-1", name=name.trim().ifBlank{"طھغŒظ… ط¬ط¯غŒط¯"}, branch=branch.trim(), memberNames=members.trim(), createdAt=now)); showTeam=false }){Text("ط°ط®غŒط±ظ‡")} }, dismissButton={TextButton(onClick={showTeam=false}){Text("ط§ظ†طµط±ط§ظپ")}}, title={Text("طھغŒظ…/ط´ط¹ط¨ظ‡ ط¬ط¯غŒط¯")}, text={ Column(verticalArrangement=Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(name,{name=it}, label={Text("ظ†ط§ظ… طھغŒظ…")}); OutlinedTextField(branch,{branch=it}, label={Text("ط´ط¹ط¨ظ‡")}); OutlinedTextField(members,{members=it}, label={Text("ط§ط¹ط¶ط§ (ط¨ط§ ظˆغŒط±ع¯ظˆظ„)")})
        }})
    }
    if (showGoal) {
        var title by remember { mutableStateOf("ظ‡ط¯ظپ ظپط±ظˆط´ ظ…ط§ظ‡ط§ظ†ظ‡") }; var target by remember { mutableStateOf("") }; var achieved by remember { mutableStateOf("") }
        AlertDialog(onDismissRequest={showGoal=false}, confirmButton={ TextButton(onClick={ onSaveGoal(GoalEntity(agencyId="agency-local-1", userId="owner-local-1", period="ظ…ط§ظ‡ط§ظ†ظ‡", title=title.trim(), targetAmountToman=PersianUtils.parseMoney(target), achievedAmountToman=PersianUtils.parseMoney(achieved), createdAt=now)); showGoal=false }){Text("ط°ط®غŒط±ظ‡")} }, dismissButton={TextButton(onClick={showGoal=false}){Text("ط§ظ†طµط±ط§ظپ")}}, title={Text("ظ‡ط¯ظپ ط¬ط¯غŒط¯")}, text={ Column(verticalArrangement=Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(title,{title=it}, label={Text("ط¹ظ†ظˆط§ظ† ظ‡ط¯ظپ")}); OutlinedTextField(target,{target=it}, label={Text("ظ…ط¨ظ„ط؛ ظ‡ط¯ظپ (طھظˆظ…ط§ظ†)")}); OutlinedTextField(achieved,{achieved=it}, label={Text("ظ…ط­ظ‚ظ‚â€Œط´ط¯ظ‡ (طھظˆظ…ط§ظ†)")})
        }})
    }
}

@Composable
fun GlobalSearchScreen(queryInit: String, properties: List<PropertyEntity>, customers: List<CustomerEntity>, deals: List<DealEntity>, documents: List<DocumentEntity>, onBack: () -> Unit, onOpenProperty: (PropertyEntity) -> Unit, onOpenCustomer: (CustomerEntity) -> Unit) {
    var query by remember { mutableStateOf(queryInit) }
    val q = PersianUtils.normalize(query)
    val p = if (q.isBlank()) emptyList() else properties.filter { listOf(it.title,it.district,it.address,it.propertyType,it.dealType,it.consultantName,it.id).any { s -> PersianUtils.normalize(s).contains(q) } || PersianUtils.normalize(PersianUtils.toPersianDigits(it.priceToman.toString())).contains(q) }.take(20)
    val c = if (q.isBlank()) emptyList() else customers.filter { listOf(it.fullName,it.phone,it.customerType,it.notes,it.stage).any { s -> PersianUtils.normalize(s).contains(q) } }.take(20)
    val d = if (q.isBlank()) emptyList() else deals.filter { listOf(it.buyerName,it.sellerName,it.stage,it.notes,it.paymentTerms).any { s -> PersianUtils.normalize(s).contains(q) } }.take(20)
    val docs = if (q.isBlank()) emptyList() else documents.filter { listOf(it.title,it.category,it.entityType,it.notes).any { s -> PersianUtils.normalize(s).contains(q) } }.take(20)

    Column(Modifier.fillMaxSize().background(MelkProColors.Background).padding(16.dp)) {
        ScreenTop("ط¬ط³طھâ€Œظˆط¬ظˆغŒ ط³ط±ط§ط³ط±غŒ", "ط§ظ…ظ„ط§ع©طŒ ظ…ط´طھط±غŒط§ظ†طŒ ظ…ط¹ط§ظ…ظ„ط§طھطŒ ط§ط³ظ†ط§ط¯", onBack)
        Spacer(Modifier.height(10.dp))
        OutlinedTextField(query, {query=it}, modifier=Modifier.fillMaxWidth(), placeholder={Text("ظ†ط§ظ…طŒ ط´ظ…ط§ط±ظ‡طŒ ظ…ط­ظ„ظ‡طŒ ظ…ط¨ظ„ط؛طŒ ع©ط¯طŒ غŒط§ط¯ط¯ط§ط´طھ...")}, leadingIcon={Icon(Icons.Rounded.Search,null)}, singleLine=true, shape = RoundedCornerShape(16.dp))
        Spacer(Modifier.height(10.dp))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            if (q.isNotBlank() && p.isEmpty() && c.isEmpty() && d.isEmpty() && docs.isEmpty()) item { EmptyState(Icons.Rounded.Search, "ظ†طھغŒط¬ظ‡â€Œط§غŒ ظ¾غŒط¯ط§ ظ†ط´ط¯", "ط¹ط¨ط§ط±طھ ط¯غŒع¯ط±غŒ ط§ظ…طھط­ط§ظ† ع©ظ†غŒط¯") }
            if (p.isNotEmpty()) item { SectionHeader("ط§ظ…ظ„ط§ع© (${PersianUtils.toPersianDigits(p.size.toString())})") }
            items(p, key={"p_${it.id}"}) { prop -> MelkCard(Modifier.fillMaxWidth().clickable{onOpenProperty(prop)}) { Row(Modifier.padding(12.dp), verticalAlignment=Alignment.CenterVertically){ Column(Modifier.weight(1f)){ Text(prop.title, fontWeight=FontWeight.Bold, color=MelkProColors.TextPrimary); Text("${prop.district} â€¢ ${PersianUtils.formatToman(prop.priceToman)}", fontSize=11.sp, color=MelkProColors.TextSecondary)}; Icon(Icons.Rounded.ChevronLeft,null,tint=MelkProColors.TextSecondary)} } }
            if (c.isNotEmpty()) item { SectionHeader("ظ…ط´طھط±غŒط§ظ† (${PersianUtils.toPersianDigits(c.size.toString())})") }
            items(c, key={"c_${it.id}"}) { cust -> MelkCard(Modifier.fillMaxWidth().clickable{onOpenCustomer(cust)}) { Row(Modifier.padding(12.dp), verticalAlignment=Alignment.CenterVertically){ Column(Modifier.weight(1f)){ Text(cust.fullName, fontWeight=FontWeight.Bold, color=MelkProColors.TextPrimary); Text("${cust.phone} â€¢ ${cust.customerType}", fontSize=11.sp, color=MelkProColors.TextSecondary)}; Icon(Icons.Rounded.ChevronLeft,null,tint=MelkProColors.TextSecondary)} } }
            if (d.isNotEmpty()) item { SectionHeader("ظ…ط¹ط§ظ…ظ„ط§طھ (${PersianUtils.toPersianDigits(d.size.toString())})") }
            items(d, key={"d_${it.id}"}) { deal -> MelkCard(Modifier.fillMaxWidth()) { Column(Modifier.padding(12.dp)){ Text("ظ…ط¹ط§ظ…ظ„ظ‡: ${deal.buyerName.ifBlank{"â€”"}} / ${deal.sellerName.ifBlank{"â€”"}}", fontWeight=FontWeight.Bold, color=MelkProColors.TextPrimary); Text("${deal.stage} â€¢ ${PersianUtils.formatToman(deal.amountToman)}", fontSize=11.sp, color=MelkProColors.TextSecondary)} } }
            if (docs.isNotEmpty()) item { SectionHeader("ط§ط³ظ†ط§ط¯ (${PersianUtils.toPersianDigits(docs.size.toString())})") }
            items(docs, key={"doc_${it.id}"}) { doc -> MelkCard(Modifier.fillMaxWidth()) { Column(Modifier.padding(12.dp)){ Text(doc.title, fontWeight=FontWeight.Bold, color=MelkProColors.TextPrimary); Text("${doc.category} â€¢ ${doc.entityType}", fontSize=11.sp, color=MelkProColors.TextSecondary)} } }
            item { Spacer(Modifier.height(24.dp)) }
        }
    }
}

@Composable
fun ToolsHubScreen(onBack: () -> Unit, onOpenCommission: () -> Unit, onOpenCompare: () -> Unit, onOpenCalendar: () -> Unit, onOpenBackup: () -> Unit, onOpenConverters: () -> Unit, onOpenChecklists: () -> Unit) {
    Column(Modifier.fillMaxSize().background(MelkProColors.Background).padding(16.dp).verticalScroll(rememberScrollState())) {
        ScreenTop("ط§ط¨ط²ط§ط±ظ‡ط§غŒ طھط®طµطµغŒ ط§ظ…ظ„ط§ع©", "ظ…ط§ط´غŒظ†â€Œط­ط³ط§ط¨â€Œظ‡ط§طŒ ظپط±ظ…â€Œظ‡ط§ ظˆ ع†ع©â€Œظ„غŒط³طھ", onBack)
        Spacer(Modifier.height(12.dp))
        ToolMenuRow(Icons.Rounded.Calculate, "ظ…ط§ط´غŒظ†â€Œط­ط³ط§ط¨ ع©ظ…غŒط³غŒظˆظ† غ±غ´غ°غµ", "ط®ط±غŒط¯/ظپط±ظˆط´طŒ ط±ظ‡ظ†â€Œظˆط§ط¬ط§ط±ظ‡طŒ طھظ…ط¯غŒط¯ + ظ…ط§ظ„غŒط§طھ", onOpenCommission)
        ToolMenuRow(Icons.Rounded.SwapHoriz, "طھط¨ط¯غŒظ„ ظˆ ظ…ط­ط§ط³ط¨ظ‡â€Œع¯ط± ط§ظ…ظ„ط§ع©", "ط±ظ‡ظ†/ط§ط¬ط§ط±ظ‡طŒ ظ‚غŒظ…طھ ظ‡ط± ظ…طھط±طŒ ط³ظ‡ظ…طŒ ط§ظ‚ط³ط§ط·طŒ طھط®ظپغŒظپ", onOpenConverters)
        ToolMenuRow(Icons.Rounded.CompareArrows, "ظ…ظ‚ط§غŒط³ظ‡ ط§ظ…ظ„ط§ع©", "ظ…ظ‚ط§غŒط³ظ‡ طھط§ غ³ ظ…ظ„ع©", onOpenCompare)
        ToolMenuRow(Icons.Rounded.CalendarMonth, "طھظ‚ظˆغŒظ… ظˆ غŒط§ط¯ط¢ظˆط±", "ط¨ط§ط²ط¯غŒط¯طŒ ط³ط±ط±ط³غŒط¯طŒ ظ¾غŒع¯غŒط±غŒ", onOpenCalendar)
        ToolMenuRow(Icons.Rounded.Checklist, "ظپط±ظ…â€Œظ‡ط§ ظˆ ع†ع©â€Œظ„غŒط³طھâ€Œظ‡ط§", "ط¨ط§ط²ط¯غŒط¯طŒ ظ†غŒط§ط²ط³ظ†ط¬غŒطŒ طھط­ظˆغŒظ„طŒ طھظˆط§ظپظ‚ ط§ظˆظ„غŒظ‡", onOpenChecklists)
        ToolMenuRow(Icons.Rounded.Backup, "ظ¾ط´طھغŒط¨ط§ظ†â€Œع¯غŒط±غŒ/ط¨ط§ط²غŒط§ط¨غŒ", "ط®ط±ظˆط¬غŒ JSON ع©ط§ظ…ظ„ ظ…ط­ظ„غŒ", onOpenBackup)
        Spacer(Modifier.height(24.dp))
    }
}

@Composable private fun ToolMenuRow(icon: androidx.compose.ui.graphics.vector.ImageVector, title: String, subtitle: String, onClick: () -> Unit) {
    MelkCard(Modifier.fillMaxWidth().padding(bottom=10.dp), onClick=onClick) {
        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(42.dp).clip(RoundedCornerShape(12.dp)).background(MelkProColors.PrimaryLight), contentAlignment = Alignment.Center) {
                Icon(icon, null, tint = MelkProColors.PrimaryGreen)
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) { Text(title, fontWeight = FontWeight.Bold, color = MelkProColors.TextPrimary); Text(subtitle, fontSize = 11.sp, color = MelkProColors.TextSecondary) }
            Icon(Icons.Rounded.ChevronLeft, null, tint = MelkProColors.TextSecondary)
        }
    }
}

@Composable
fun ConvertersScreen(onBack: () -> Unit) {
    var price by remember { mutableStateOf("") }
    var area by remember { mutableStateOf("") }
    var total by remember { mutableStateOf("") }
    var sharePercent by remember { mutableStateOf("") }
    var discountPercent by remember { mutableStateOf("") }
    var rahn by remember { mutableStateOf("") }
    var rent by remember { mutableStateOf("") }
    var loan by remember { mutableStateOf("") }
    var months by remember { mutableStateOf("12") }
    var rate by remember { mutableStateOf("23") }
    val priceV = PersianUtils.parseMoney(price)
    val areaV = PersianUtils.parseNumber(area)
    val totalV = PersianUtils.parseMoney(total)
    val rahnV = PersianUtils.parseMoney(rahn)
    val rentV = PersianUtils.parseMoney(rent)
    val perMeter = if (areaV > 0 && totalV > 0) totalV / areaV else 0L
    val totalFromMeter = if (areaV > 0 && priceV > 0) priceV * areaV else 0L
    val share = ((totalV * (PersianUtils.parseNumber(sharePercent).coerceIn(0,100))) / 100L)
    val discount = ((totalV * (PersianUtils.parseNumber(discountPercent).coerceIn(0,100))) / 100L)
    val rentFromRahn = (rahnV / 1_000_000L) * 30_000L // طھظ‚ط±غŒط¨غŒ ط±ط§غŒط¬ ط¨ط§ط²ط§ط±
    val rahnFromRent = if (rentV > 0) (rentV / 30_000L) * 1_000_000L else 0L
    val loanV = PersianUtils.parseMoney(loan)
    val m = PersianUtils.parseNumber(months).coerceAtLeast(1)
    val r = PersianUtils.parseNumber(rate).coerceAtLeast(0)
    val monthly = if (loanV > 0) ((loanV + (loanV * r / 100L)) / m) else 0L

    Column(Modifier.fillMaxSize().background(MelkProColors.Background).padding(16.dp).verticalScroll(rememberScrollState())) {
        ScreenTop("طھط¨ط¯غŒظ„ ظˆ ظ…ط­ط§ط³ط¨ظ‡â€Œع¯ط± ط§ظ…ظ„ط§ع©", "ظ…ط­ط§ط³ط¨ط§طھ ط³ط±غŒط¹ ط¢ظپظ„ط§غŒظ†", onBack)
        Spacer(Modifier.height(12.dp))
        CalcCard("ظ‚غŒظ…طھ ظ‡ط± ظ…طھط± / ط§ط±ط²ط´ ع©ظ„") {
            OutlinedTextField(total,{total=it}, label={Text("ظ‚غŒظ…طھ ع©ظ„ (طھظˆظ…ط§ظ†)")}, modifier=Modifier.fillMaxWidth())
            OutlinedTextField(area,{area=it}, label={Text("ظ…طھط±ط§عک (ظ…طھط±)")}, modifier=Modifier.fillMaxWidth())
            OutlinedTextField(price,{price=it}, label={Text("ظ‚غŒظ…طھ ظ‡ط± ظ…طھط± (طھظˆظ…ط§ظ†)")}, modifier=Modifier.fillMaxWidth())
            ResultLine("ظ‚غŒظ…طھ ظ‡ط± ظ…طھط±", PersianUtils.formatToman(perMeter))
            ResultLine("ط§ط±ط²ط´ ع©ظ„ ط§ط² ظ‚غŒظ…طھ ظ‡ط± ظ…طھط±", PersianUtils.formatToman(totalFromMeter))
        }
        CalcCard("طھط¨ط¯غŒظ„ ط±ظ‡ظ† ظˆ ط§ط¬ط§ط±ظ‡ (طھظ‚ط±غŒط¨غŒ)") {
            OutlinedTextField(rahn,{rahn=it}, label={Text("ظ…ط¨ظ„ط؛ ط±ظ‡ظ† (طھظˆظ…ط§ظ†)")}, modifier=Modifier.fillMaxWidth())
            OutlinedTextField(rent,{rent=it}, label={Text("ط§ط¬ط§ط±ظ‡ ظ…ط§ظ‡ط§ظ†ظ‡ (طھظˆظ…ط§ظ†)")}, modifier=Modifier.fillMaxWidth())
            ResultLine("ط§ط¬ط§ط±ظ‡ طھظ‚ط±غŒط¨غŒ ظ…ط¹ط§ط¯ظ„ ط±ظ‡ظ†", PersianUtils.formatToman(rentFromRahn))
            ResultLine("ط±ظ‡ظ† طھظ‚ط±غŒط¨غŒ ظ…ط¹ط§ط¯ظ„ ط§ط¬ط§ط±ظ‡", PersianUtils.formatToman(rahnFromRent))
            Text("ظپط±ظ…ظˆظ„ طھظ‚ط±غŒط¨غŒ: ظ‡ط± غ± ظ…غŒظ„غŒظˆظ† طھظˆظ…ط§ظ† ط±ظ‡ظ† â‰ˆ غ³غ° ظ‡ط²ط§ط± طھظˆظ…ط§ظ† ط§ط¬ط§ط±ظ‡ (ظ‚ط§ط¨ظ„ طھظ†ط¸غŒظ… ط°ظ‡ظ†غŒ)", fontSize=10.sp, color=MelkProColors.TextSecondary)
        }
        CalcCard("ط³ظ‡ظ…طŒ طھط®ظپغŒظپ ظˆ ط§ظ‚ط³ط§ط·") {
            OutlinedTextField(sharePercent,{sharePercent=it}, label={Text("ط¯ط±طµط¯ ط³ظ‡ظ… ط´ط±غŒع©")}, modifier=Modifier.fillMaxWidth())
            OutlinedTextField(discountPercent,{discountPercent=it}, label={Text("ط¯ط±طµط¯ طھط®ظپغŒظپ")}, modifier=Modifier.fillMaxWidth())
            OutlinedTextField(loan,{loan=it}, label={Text("ظ…ط¨ظ„ط؛/ظ…ط§ظ†ط¯ظ‡ ط§ظ‚ط³ط§ط· (طھظˆظ…ط§ظ†)")}, modifier=Modifier.fillMaxWidth())
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(months,{months=it}, label={Text("طھط¹ط¯ط§ط¯ ظ…ط§ظ‡")}, modifier=Modifier.weight(1f))
                OutlinedTextField(rate,{rate=it}, label={Text("ظ†ط±ط® ط³ط§ظ„ط§ظ†ظ‡ ظھ")}, modifier=Modifier.weight(1f))
            }
            ResultLine("ط³ظ‡ظ… ط´ط±غŒع©", PersianUtils.formatToman(share))
            ResultLine("ظ…ط¨ظ„ط؛ طھط®ظپغŒظپ", PersianUtils.formatToman(discount))
            ResultLine("ظ‚ط³ط· طھظ‚ط±غŒط¨غŒ ظ…ط§ظ‡ط§ظ†ظ‡", PersianUtils.formatToman(monthly))
        }
        Spacer(Modifier.height(24.dp))
    }
}

@Composable private fun CalcCard(title: String, content: @Composable ColumnScope.() -> Unit) {
    MelkCard(Modifier.fillMaxWidth().padding(bottom=10.dp)) { Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) { Text(title, fontWeight=FontWeight.Bold, color=MelkProColors.PrimaryGreen); content() } }
}
@Composable private fun ResultLine(label: String, value: String) { Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) { Text(label, fontSize=12.sp, color=MelkProColors.TextSecondary); Text(value, fontSize=12.sp, fontWeight=FontWeight.Bold, color=MelkProColors.TextPrimary) } }

@Composable
fun ChecklistsScreen(onBack: () -> Unit) {
    val templates = mapOf(
        "ظپط±ظ… ظ†غŒط§ط²ط³ظ†ط¬غŒ ظ…ط´طھط±غŒ" to listOf("ظ†ظˆط¹ ظ…ط¹ط§ظ…ظ„ظ‡ ظ…ط´ط®طµ ط´ط¯","ط¨ظˆط¯ط¬ظ‡/ظ…ط¨ظ„ط؛ ط±ظ‡ظ† ظˆ ط§ط¬ط§ط±ظ‡ ظ…ط´ط®طµ ط´ط¯","ظ…ظ†ط·ظ‚ظ‡ ظ…ظˆط±ط¯ظ†ط¸ط± ظ…ط´ط®طµ ط´ط¯","ظ…طھط±ط§عک ظˆ طھط¹ط¯ط§ط¯ ط®ظˆط§ط¨ ظ…ط´ط®طµ ط´ط¯","ط²ظ…ط§ظ† ظ…ط¹ط§ظ…ظ„ظ‡ ظ…ط´ط®طµ ط´ط¯","ط´ط±ط§غŒط· ظ¾ط±ط¯ط§ط®طھ ظ…ط´ط®طµ ط´ط¯"),
        "ظپط±ظ… ط«ط¨طھ ط¨ط§ط²ط¯غŒط¯" to listOf("ظ‡ظˆغŒطھ ظ…ط´طھط±غŒ طھط£غŒغŒط¯ ط´ط¯","ظ…ظ„ع© ظˆ ط¢ط¯ط±ط³ طھط£غŒغŒط¯ ط´ط¯","ط²ظ…ط§ظ† ط¨ط§ط²ط¯غŒط¯ ط«ط¨طھ ط´ط¯","ظ†ط¸ط± ظ…ط´طھط±غŒ ط«ط¨طھ ط´ط¯","ظ†طھغŒط¬ظ‡ ط¨ط§ط²ط¯غŒط¯ ظ…ط´ط®طµ ط´ط¯","ظ¾غŒع¯غŒط±غŒ ط¨ط¹ط¯غŒ طھط¹غŒغŒظ† ط´ط¯"),
        "ع†ع©â€Œظ„غŒط³طھ طھط­ظˆغŒظ„ ظ…ظ„ع©" to listOf("ع©ظ†طھظˆط±ظ‡ط§ ظ‚ط±ط§ط¦طھ ط´ط¯","ع©ظ„غŒط¯ظ‡ط§ طھط­ظˆغŒظ„ ط´ط¯","ط¢ط³غŒط¨â€Œط¯غŒط¯ع¯غŒâ€Œظ‡ط§ ط«ط¨طھ ط´ط¯","ظ…ط¯ط§ط±ع© طھط­ظˆغŒظ„ ط´ط¯","طھط³ظˆغŒظ‡ ط§ظ†ط¬ط§ظ… ط´ط¯","طµظˆط±طھâ€Œط¬ظ„ط³ظ‡ ط§ظ…ط¶ط§ ط´ط¯"),
        "ظپط±ظ… ط¯ط±غŒط§ظپطھ ظپط§غŒظ„ ط§ط² ظ…ط§ظ„ع©" to listOf("ظ…ط´ط®طµط§طھ ظ…ط§ظ„ع© ط¯ط±غŒط§ظپطھ ط´ط¯","ط³ظ†ط¯/ظˆع©ط§ظ„طھ ط¨ط±ط±ط³غŒ ط´ط¯","ط¢ط¯ط±ط³ ظˆ ظ…ط´ط®طµط§طھ ظ…ظ„ع© ط«ط¨طھ ط´ط¯","ظ‚غŒظ…طھ ظˆ ط´ط±ط§غŒط· ظ…ط´ط®طµ ط´ط¯","ط¹ع©ط³â€Œظ‡ط§ ط¯ط±غŒط§ظپطھ ط´ط¯","ظ…ط¬ظˆط² ط§ظ†طھط´ط§ط± ع¯ط±ظپطھظ‡ ط´ط¯"),
        "ظپط±ظ… طھظˆط§ظپظ‚ ط§ظˆظ„غŒظ‡" to listOf("ظ…ط´ط®طµط§طھ ط·ط±ظپغŒظ† ط«ط¨طھ ط´ط¯","ظ…ط¨ظ„ط؛ ظˆ ط¨غŒط¹ط§ظ†ظ‡ ظ…ط´ط®طµ ط´ط¯","ط²ظ…ط§ظ† ظ‚ط±ط§ط±ط¯ط§ط¯ ظ…ط´ط®طµ ط´ط¯","ط´ط±ط§غŒط· ظپط³ط® ظ…ط´ط®طµ ط´ط¯","ظ…ط¯ط§ط±ع© ظ„ط§ط²ظ… ط§ط¹ظ„ط§ظ… ط´ط¯","ط§ظ…ط¶ط§غŒ طھظˆط§ظپظ‚ ط§ظˆظ„غŒظ‡ ط§ظ†ط¬ط§ظ… ط´ط¯")
    )
    var selected by remember { mutableStateOf(templates.keys.first()) }
    val state = remember { mutableStateMapOf<String, Boolean>() }
    Column(Modifier.fillMaxSize().background(MelkProColors.Background).padding(16.dp).verticalScroll(rememberScrollState())) {
        ScreenTop("ظپط±ظ…â€Œظ‡ط§ ظˆ ع†ع©â€Œظ„غŒط³طھâ€Œظ‡ط§", "ظ‚ط§ظ„ط¨â€Œظ‡ط§غŒ ط¢ظ…ط§ط¯ظ‡ ط¢ظپظ„ط§غŒظ†", onBack)
        Spacer(Modifier.height(10.dp))
        templates.keys.forEach { name -> FilterChip(selected = selected==name, onClick={selected=name}, label={Text(name)}, modifier = Modifier.padding(bottom=6.dp)) }
        Spacer(Modifier.height(8.dp))
        MelkCard(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(14.dp)) {
                Text(selected, fontWeight=FontWeight.Bold, color=MelkProColors.PrimaryGreen)
                Spacer(Modifier.height(8.dp))
                templates[selected].orEmpty().forEachIndexed { idx, item ->
                    val key = "$selected-$idx"
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = state[key] == true, onCheckedChange = { state[key] = it })
                        Text(item, fontSize = 13.sp, color = MelkProColors.TextPrimary)
                    }
                }
            }
        }
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
fun SettingsScreen(agencyName: String, agencyPhone: String, agencyAddress: String, managerName: String, onSave: (String,String,String,String) -> Unit, onBack: () -> Unit) {
    var name by remember { mutableStateOf(agencyName) }
    var phone by remember { mutableStateOf(agencyPhone) }
    var address by remember { mutableStateOf(agencyAddress) }
    var manager by remember { mutableStateOf(managerName) }
    Column(Modifier.fillMaxSize().background(MelkProColors.Background).padding(16.dp).verticalScroll(rememberScrollState())) {
        ScreenTop("طھظ†ط¸غŒظ…ط§طھ ط¨ظ†ع¯ط§ظ‡", "ط§ط·ظ„ط§ط¹ط§طھ ظ†ظ…ط§غŒط´ ظˆ ظ¾ط±ظˆظپط§غŒظ„", onBack)
        Spacer(Modifier.height(12.dp))
        MelkCard(Modifier.fillMaxWidth()) { Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(name,{name=it}, label={Text("ظ†ط§ظ… ط¨ظ†ع¯ط§ظ‡")}, modifier=Modifier.fillMaxWidth())
            OutlinedTextField(manager,{manager=it}, label={Text("ظ†ط§ظ… ظ…ط¯غŒط±")}, modifier=Modifier.fillMaxWidth())
            OutlinedTextField(phone,{phone=it}, label={Text("طھظ„ظپظ† ط¨ظ†ع¯ط§ظ‡")}, modifier=Modifier.fillMaxWidth())
            OutlinedTextField(address,{address=it}, label={Text("ط¢ط¯ط±ط³")}, modifier=Modifier.fillMaxWidth())
            Button(onClick={ onSave(name.trim(), phone.trim(), address.trim(), manager.trim()) }, colors = ButtonDefaults.buttonColors(containerColor = MelkProColors.PrimaryGreen)) { Text("ط°ط®غŒط±ظ‡ طھظ†ط¸غŒظ…ط§طھ", color = MelkProColors.OnPrimary) }
        } }
        Spacer(Modifier.height(12.dp))
        MelkCard(Modifier.fillMaxWidth()) { Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("ط§ظ…ظ†غŒطھ ظˆ ط­ط±غŒظ… ط®طµظˆطµغŒ (ط¢ظپظ„ط§غŒظ†)", fontWeight = FontWeight.Bold, color = MelkProColors.PrimaryGreen)
            Text("â€¢ ط¯ط§ط¯ظ‡â€Œظ‡ط§ ظپظ‚ط· ط±ظˆغŒ ظ‡ظ…غŒظ† ط¯ط³طھع¯ط§ظ‡ ط°ط®غŒط±ظ‡ ظ…غŒâ€Œط´ظˆط¯.", fontSize = 12.sp, color = MelkProColors.TextSecondary)
            Text("â€¢ ظ‚ظپظ„ PIN ط§ط² طھط¨ آ«ط¨غŒط´طھط±آ» ظپط¹ط§ظ„ ظ…غŒâ€Œط´ظˆط¯.", fontSize = 12.sp, color = MelkProColors.TextSecondary)
            Text("â€¢ ظ¾ط´طھغŒط¨ط§ظ†â€Œع¯غŒط±غŒ JSON ط¯ط± ظ¾ظˆط´ظ‡ Downloads ط°ط®غŒط±ظ‡ ظ…غŒâ€Œط´ظˆط¯.", fontSize = 12.sp, color = MelkProColors.TextSecondary)
            Text("â€¢ ط¨ط±ط§غŒ ظ†ط³ط®ظ‡â€Œظ‡ط§غŒ ط¨ط¹ط¯غŒ: ط±ظ…ط²ظ†ع¯ط§ط±غŒ ع©ط§ظ…ظ„ ظپط§غŒظ„ ظ¾ط´طھغŒط¨ط§ظ† ظˆ ظˆط±ظˆط¯ ع†ظ†ط¯ع©ط§ط±ط¨ط±ظ‡ ع©ط§ظ…ظ„.", fontSize = 12.sp, color = MelkProColors.TextSecondary)
        } }
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
fun ScreenTop(title: String, subtitle: String? = null, onBack: () -> Unit, trailing: (@Composable () -> Unit)? = null) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = onBack, modifier = Modifier.size(44.dp).clip(CircleShape).background(MelkProColors.Surface)) {
            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "ط¨ط§ط²ع¯ط´طھ", tint = MelkProColors.TextPrimary)
        }
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Text(title, fontSize = 18.sp, fontWeight = FontWeight.Black, color = MelkProColors.TextPrimary)
            if (subtitle != null) Text(subtitle, fontSize = 12.sp, color = MelkProColors.TextSecondary)
        }
        if (trailing != null) {
            IconButton(onClick = { /* handled by caller via lambda hack not needed */ }, modifier = Modifier.size(0.dp)) {}
        }
    }
}

// overload with add button
@Composable
fun ScreenTop(title: String, subtitle: String? = null, onBack: () -> Unit, onAdd: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = onBack, modifier = Modifier.size(44.dp).clip(CircleShape).background(MelkProColors.Surface)) {
            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "ط¨ط§ط²ع¯ط´طھ", tint = MelkProColors.TextPrimary)
        }
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Text(title, fontSize = 18.sp, fontWeight = FontWeight.Black, color = MelkProColors.TextPrimary)
            if (subtitle != null) Text(subtitle, fontSize = 12.sp, color = MelkProColors.TextSecondary)
        }
        IconButton(onClick = onAdd, modifier = Modifier.size(44.dp).clip(CircleShape).background(MelkProColors.PrimaryGreen)) {
            Icon(Icons.Rounded.Add, contentDescription = "ط§ظپط²ظˆط¯ظ†", tint = MelkProColors.OnPrimary)
        }
    }
}

@Composable fun StatusBadge(text: String) {
    val color = when {
        text.contains("ط¹ظ‚ط¨") || text.contains("ظ„ط؛ظˆ") || text.contains("ط®ط·ط§") -> MelkProColors.HeartRed
        text.contains("ط§ظ†ط¬ط§ظ…") || text.contains("ظ…ظˆظپظ‚") || text.contains("ظ¾ط±ط¯ط§ط®طھâ€Œط´ط¯ظ‡") -> MelkProColors.Success
        else -> MelkProColors.Gold
    }
    Surface(shape = RoundedCornerShape(50), color = color.copy(alpha = 0.14f)) { Text(text, modifier=Modifier.padding(horizontal=10.dp, vertical=4.dp), fontSize=10.sp, color=color, fontWeight=FontWeight.Bold) }
}



