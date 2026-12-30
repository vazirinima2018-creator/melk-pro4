package com.melkpro.app.feature.customers

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.melkpro.app.core.database.CustomerDao
import com.melkpro.app.core.database.CustomerEntity
import com.melkpro.app.core.database.CustomerRequirementDao
import com.melkpro.app.core.database.CustomerRequirementEntity
import com.melkpro.app.core.session.ActiveSession
import com.melkpro.app.core.session.SeedStore
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CustomerViewModel @Inject constructor(
    private val customerDao: CustomerDao,
    private val requirementDao: CustomerRequirementDao,
    private val session: ActiveSession,
    seedStore: SeedStore
) : ViewModel() {

    val customers: StateFlow<List<CustomerEntity>> = customerDao.observeCustomers(session.agencyId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val requirements: StateFlow<List<CustomerRequirementEntity>> = requirementDao.observeRequirements(session.agencyId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    init {
        seedStore.seedOnce("customers") {
            viewModelScope.launch {
                if (customerDao.countActive(session.agencyId) == 0) {
                    val now = System.currentTimeMillis()
                    val seed = listOf(
                        Triple(
                            CustomerEntity(
                                agencyId = session.agencyId, fullName = "علی رضایی", phone = "0912-345-6789",
                                customerType = "خریدار", budgetMaxToman = 55_000_000_000L,
                                notes = "به دنبال آپارتمان دوخوابه در شمال تهران",
                                createdAt = now - 1_000L, updatedAt = now - 1_000L, createdBy = session.userId
                            ),
                            CustomerRequirementEntity(
                                agencyId = session.agencyId, customerId = "seed-1", dealType = "فروش",
                                propertyType = "آپارتمان", preferredDistrict = "نیاوران",
                                minAreaSqm = 90, minBedrooms = 2, maxPriceToman = 55_000_000_000L,
                                createdAt = now - 1_000L, updatedAt = now - 1_000L, createdBy = session.userId
                            ),
                            "seed-1"
                        ),
                        Triple(
                            CustomerEntity(
                                agencyId = session.agencyId, fullName = "فاطمه کاظمی", phone = "0935-111-2233",
                                customerType = "خریدار", budgetMaxToman = 140_000_000_000L,
                                notes = "ویلای مسکونی با حیاط، ترجیحاً لواسان",
                                createdAt = now - 2_000L, updatedAt = now - 2_000L, createdBy = session.userId
                            ),
                            CustomerRequirementEntity(
                                agencyId = session.agencyId, customerId = "seed-2", dealType = "فروش",
                                propertyType = "ویلا", preferredDistrict = "لواسان",
                                minAreaSqm = 200, minBedrooms = 3, maxPriceToman = 140_000_000_000L,
                                createdAt = now - 2_000L, updatedAt = now - 2_000L, createdBy = session.userId
                            ),
                            "seed-2"
                        ),
                        Triple(
                            CustomerEntity(
                                agencyId = session.agencyId, fullName = "شرکت نورپردازان", phone = "021-8877-6655",
                                customerType = "مستأجر", budgetMaxToman = 500_000_000L,
                                notes = "دفتر اداری نزدیک مترو",
                                createdAt = now - 3_000L, updatedAt = now - 3_000L, createdBy = session.userId
                            ),
                            CustomerRequirementEntity(
                                agencyId = session.agencyId, customerId = "seed-3", dealType = "اجاره",
                                propertyType = "اداری", preferredDistrict = "ولیعصر",
                                minAreaSqm = 60, minBedrooms = 0, maxPriceToman = 500_000_000L,
                                createdAt = now - 3_000L, updatedAt = now - 3_000L, createdBy = session.userId
                            ),
                            "seed-3"
                        )
                    )
                    seed.forEach { (customer, requirement, fixedId) ->
                        customerDao.upsert(customer.copy(id = fixedId))
                        requirementDao.upsert(requirement.copy(customerId = fixedId))
                    }
                }
            }
        }
    }

    fun addCustomer(input: AddCustomerInput) {
        val now = System.currentTimeMillis()
        viewModelScope.launch {
            val customerId = java.util.UUID.randomUUID().toString()
            customerDao.upsert(
                CustomerEntity(
                    id = customerId,
                    agencyId = session.agencyId,
                    fullName = input.fullName.trim(),
                    phone = input.phone.trim(),
                    customerType = input.customerType,
                    budgetMaxToman = input.budgetMaxToman,
                    notes = input.notes.trim(),
                    stage = "NEW",
                    createdAt = now,
                    updatedAt = now,
                    createdBy = session.userId
                )
            )
            requirementDao.upsert(
                CustomerRequirementEntity(
                    agencyId = session.agencyId,
                    customerId = customerId,
                    dealType = input.dealType,
                    propertyType = input.propertyType,
                    preferredDistrict = input.preferredDistrict.trim(),
                    minAreaSqm = input.minAreaSqm,
                    minBedrooms = input.minBedrooms,
                    maxPriceToman = input.budgetMaxToman,
                    createdAt = now,
                    updatedAt = now,
                    createdBy = session.userId
                )
            )
        }
    }

    fun setStage(customer: CustomerEntity, stage: String) {
        viewModelScope.launch {
            customerDao.setStage(customer.id, session.agencyId, stage, System.currentTimeMillis())
        }
    }

    fun softDelete(customer: CustomerEntity) {
        viewModelScope.launch {
            customerDao.softDelete(customer.id, session.agencyId, System.currentTimeMillis())
        }
    }
}

data class AddCustomerInput(
    val fullName: String,
    val phone: String = "",
    val customerType: String = "خریدار",
    val budgetMaxToman: Long = 0L,
    val notes: String = "",
    val dealType: String = "فروش",
    val propertyType: String = "آپارتمان",
    val preferredDistrict: String = "",
    val minAreaSqm: Int = 0,
    val minBedrooms: Int = 0
)
