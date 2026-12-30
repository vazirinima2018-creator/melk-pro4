package com.melkpro.app.feature.tools

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.melkpro.app.core.database.ReminderDao
import com.melkpro.app.core.database.ReminderEntity
import com.melkpro.app.core.database.VisitDao
import com.melkpro.app.core.database.VisitEntity
import com.melkpro.app.core.session.ActiveSession
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CalendarViewModel @Inject constructor(
    private val visitDao: VisitDao,
    private val reminderDao: ReminderDao,
    private val session: ActiveSession
) : ViewModel() {

    val visits: StateFlow<List<VisitEntity>> = visitDao.observeVisits(session.agencyId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val reminders: StateFlow<List<ReminderEntity>> = reminderDao.observeReminders(session.agencyId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun addVisit(propertyId: String, scheduledAt: Long, notes: String = "") {
        val now = System.currentTimeMillis()
        viewModelScope.launch {
            visitDao.upsert(
                VisitEntity(
                    agencyId = session.agencyId,
                    propertyId = propertyId,
                    customerId = "walk-in",
                    consultantId = session.userId,
                    scheduledAt = scheduledAt,
                    notes = notes,
                    createdAt = now,
                    updatedAt = now,
                    createdBy = session.userId
                )
            )
            reminderDao.upsert(
                ReminderEntity(
                    agencyId = session.agencyId,
                    userId = session.userId,
                    title = if (notes.isBlank()) "بازدید از ملک" else "بازدید: $notes",
                    remindAt = scheduledAt,
                    createdAt = now,
                    updatedAt = now,
                    createdBy = session.userId
                )
            )
        }
    }

    fun addReminder(title: String, remindAt: Long) {
        val now = System.currentTimeMillis()
        viewModelScope.launch {
            reminderDao.upsert(
                ReminderEntity(
                    agencyId = session.agencyId,
                    userId = session.userId,
                    title = title.trim(),
                    remindAt = remindAt,
                    createdAt = now,
                    updatedAt = now,
                    createdBy = session.userId
                )
            )
        }
    }

    fun setReminderCompleted(reminder: ReminderEntity, completed: Boolean) {
        viewModelScope.launch {
            reminderDao.setCompleted(reminder.id, session.agencyId, completed, System.currentTimeMillis())
        }
    }

    fun deleteReminder(reminder: ReminderEntity) {
        viewModelScope.launch {
            reminderDao.softDelete(reminder.id, session.agencyId, System.currentTimeMillis())
        }
    }
}
