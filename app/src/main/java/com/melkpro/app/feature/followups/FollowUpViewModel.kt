package com.melkpro.app.feature.followups

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.melkpro.app.core.database.FollowUpDao
import com.melkpro.app.core.database.FollowUpEntity
import com.melkpro.app.core.session.ActiveSession
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class FollowUpViewModel @Inject constructor(
    private val dao: FollowUpDao,
    private val session: ActiveSession
) : ViewModel() {

    val followUps: StateFlow<List<FollowUpEntity>> = dao.observeFollowUps(session.agencyId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun addFollowUp(customerId: String, dueAt: Long, notes: String = "") {
        val now = System.currentTimeMillis()
        viewModelScope.launch {
            dao.upsert(
                FollowUpEntity(
                    agencyId = session.agencyId,
                    customerId = customerId,
                    dueAt = dueAt,
                    status = "PENDING",
                    notes = notes.trim(),
                    createdAt = now,
                    updatedAt = now,
                    createdBy = session.userId
                )
            )
        }
    }

    fun setStatus(followUp: FollowUpEntity, status: String) {
        viewModelScope.launch {
            dao.setStatus(followUp.id, session.agencyId, status, System.currentTimeMillis())
        }
    }

    fun softDelete(followUp: FollowUpEntity) {
        viewModelScope.launch {
            dao.softDelete(followUp.id, session.agencyId, System.currentTimeMillis())
        }
    }
}
