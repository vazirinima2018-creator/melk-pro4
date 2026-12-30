package com.melkpro.app.feature.transactions

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.melkpro.app.core.database.TransactionDao
import com.melkpro.app.core.database.TransactionEntity
import com.melkpro.app.core.session.ActiveSession
import com.melkpro.app.core.session.SeedStore
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class TransactionViewModel @Inject constructor(
    private val dao: TransactionDao,
    private val session: ActiveSession,
    seedStore: SeedStore
) : ViewModel() {

    val transactions: StateFlow<List<TransactionEntity>> = dao.observeTransactions(session.agencyId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    init {
        seedStore.seedOnce("transactions") {
            viewModelScope.launch {
                if (dao.countActive(session.agencyId) == 0) {
                    val now = System.currentTimeMillis()
                    dao.upsertAll(
                        listOf(
                            TransactionEntity(
                                agencyId = session.agencyId, title = "کمیسیون فروش آپارتمان نیاوران",
                                type = "درآمد", amountToman = 970_000_000L,
                                occurredAt = now - 86_400_000L,
                                createdAt = now, updatedAt = now, createdBy = session.userId
                            ),
                            TransactionEntity(
                                agencyId = session.agencyId, title = "هزینه تبلیغات و عکاسی",
                                type = "هزینه", amountToman = 18_500_000L,
                                occurredAt = now - 172_800_000L,
                                createdAt = now, updatedAt = now, createdBy = session.userId
                            )
                        )
                    )
                }
            }
        }
    }

    fun addTransaction(title: String, type: String, amountToman: Long) {
        val now = System.currentTimeMillis()
        viewModelScope.launch {
            dao.upsert(
                TransactionEntity(
                    agencyId = session.agencyId,
                    title = title.trim(),
                    type = type,
                    amountToman = amountToman,
                    occurredAt = now,
                    createdAt = now,
                    updatedAt = now,
                    createdBy = session.userId
                )
            )
        }
    }

    fun softDelete(transaction: TransactionEntity) {
        viewModelScope.launch {
            dao.softDelete(transaction.id, session.agencyId, System.currentTimeMillis())
        }
    }
}
