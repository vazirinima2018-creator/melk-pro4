package com.melkpro.app.feature.more

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.melkpro.app.core.database.ReminderDao
import com.melkpro.app.core.database.ReminderEntity
import com.melkpro.app.core.session.ActiveSession
import com.melkpro.app.core.session.SeedStore
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ReminderViewModel @Inject constructor(
    private val dao: ReminderDao,
    private val session: ActiveSession,
    seedStore: SeedStore
) : ViewModel() {

    val reminders: StateFlow<List<ReminderEntity>> = dao.observeReminders(session.agencyId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    init {
        seedStore.seedOnce("reminders") {
            viewModelScope.launch {
                if (dao.countActive(session.agencyId) == 0) {
                    val now = System.currentTimeMillis()
                    dao.upsertAll(
                        listOf(
                            ReminderEntity(
                                agencyId = session.agencyId, userId = session.userId,
                                title = "پیگیری مشتری آقای رضایی", remindAt = now + 86_400_000L,
                                createdAt = now, updatedAt = now, createdBy = session.userId
                            ),
                            ReminderEntity(
                                agencyId = session.agencyId, userId = session.userId,
                                title = "بازدید از ویلای لواسان", remindAt = now + 172_800_000L,
                                createdAt = now, updatedAt = now, createdBy = session.userId
                            )
                        )
                    )
                }
            }
        }
    }

    fun addReminder(title: String, remindAt: Long) {
        val now = System.currentTimeMillis()
        viewModelScope.launch {
            dao.upsert(
                ReminderEntity(
                    agencyId = session.agencyId, userId = session.userId,
                    title = title.trim(), remindAt = remindAt,
                    createdAt = now, updatedAt = now, createdBy = session.userId
                )
            )
        }
    }

    fun setCompleted(reminder: ReminderEntity, completed: Boolean) {
        viewModelScope.launch {
            dao.setCompleted(reminder.id, session.agencyId, completed, System.currentTimeMillis())
        }
    }

    fun softDelete(reminder: ReminderEntity) {
        viewModelScope.launch {
            dao.softDelete(reminder.id, session.agencyId, System.currentTimeMillis())
        }
    }
}
