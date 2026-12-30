package com.melkpro.app.feature.contracts

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.melkpro.app.core.database.ContractDao
import com.melkpro.app.core.database.ContractEntity
import com.melkpro.app.core.session.ActiveSession
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ContractViewModel @Inject constructor(
    private val dao: ContractDao,
    private val session: ActiveSession
) : ViewModel() {

    val contracts: StateFlow<List<ContractEntity>> = dao.observeContracts(session.agencyId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun addContract(input: NewContractInput) {
        val now = System.currentTimeMillis()
        viewModelScope.launch {
            dao.upsert(
                ContractEntity(
                    agencyId = session.agencyId,
                    contractNumber = input.contractNumber,
                    propertyId = input.propertyId,
                    customerId = input.customerId,
                    totalAmountToman = input.totalAmountToman,
                    commissionAmountToman = input.commissionAmountToman,
                    signedAt = now,
                    status = "PENDING",
                    createdAt = now,
                    updatedAt = now,
                    createdBy = session.userId
                )
            )
        }
    }

    fun setStatus(contract: ContractEntity, status: String) {
        viewModelScope.launch {
            dao.setStatus(contract.id, session.agencyId, status, System.currentTimeMillis())
        }
    }

    fun softDelete(contract: ContractEntity) {
        viewModelScope.launch {
            dao.softDelete(contract.id, session.agencyId, System.currentTimeMillis())
        }
    }
}

data class NewContractInput(
    val contractNumber: String,
    val propertyId: String,
    val customerId: String,
    val totalAmountToman: Long,
    val commissionAmountToman: Long
)
