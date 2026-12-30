package com.melkpro.app.feature.properties

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.melkpro.app.core.database.PropertyDao
import com.melkpro.app.core.database.PropertyEntity
import com.melkpro.app.core.session.ActiveSession
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PropertyViewModel @Inject constructor(
    private val dao: PropertyDao,
    private val session: ActiveSession
) : ViewModel() {

    val properties: StateFlow<List<PropertyEntity>> = dao.observeProperties(session.agencyId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    init {
        viewModelScope.launch {
            if (dao.countActive(session.agencyId) == 0) {
                dao.upsertAll(sampleProperties(System.currentTimeMillis()))
            }
        }
    }

    fun toggleFavorite(property: PropertyEntity) {
        viewModelScope.launch {
            dao.setFavorite(property.id, session.agencyId, !property.isFavorite, System.currentTimeMillis())
        }
    }

    fun softDelete(property: PropertyEntity) {
        viewModelScope.launch {
            dao.softDelete(property.id, session.agencyId, System.currentTimeMillis())
        }
    }

    fun addProperty(input: NewPropertyInput) {
        val now = System.currentTimeMillis()
        viewModelScope.launch {
            dao.upsert(
                PropertyEntity(
                    agencyId = session.agencyId,
                    title = input.title.trim(),
                    description = input.description.trim(),
                    propertyType = input.propertyType,
                    dealType = input.dealType,
                    priceToman = input.priceToman,
                    areaSqm = input.areaSqm,
                    bedrooms = input.bedrooms,
                    bathrooms = input.bathrooms,
                    district = input.district.trim(),
                    address = input.address.trim(),
                    consultantId = session.userId,
                    consultantName = input.consultantName.trim().ifBlank { session.userName },
                    consultantPhone = input.consultantPhone.trim(),
                    createdAt = now,
                    updatedAt = now,
                    createdBy = session.userId
                )
            )
        }
    }

    private fun sampleProperties(now: Long): List<PropertyEntity> = listOf(
        PropertyEntity(
            agencyId = session.agencyId,
            title = "آپارتمان دوخوابه در نیاوران",
            description = "نورگیر جنوبی، پارکینگ، آسانسور و بالکن جادار، تحویل فوری",
            propertyType = "آپارتمان",
            dealType = "فروش",
            priceToman = 48_500_000_000L,
            areaSqm = 118,
            bedrooms = 2,
            bathrooms = 2,
            district = "نیاوران",
            address = "تهران، نیاوران، خیابان پاسداران",
            consultantId = session.userId,
            consultantName = session.userName,
            consultantPhone = "021-00000000",
            createdAt = now - 1_000L,
            updatedAt = now - 1_000L,
            createdBy = session.userId
        ),
        PropertyEntity(
            agencyId = session.agencyId,
            title = "ویلای مسکونی با حیاط در لواسان",
            description = "دو طبقه، حیاط جنوبی، استخر سرپوشیده و گاراژ دو ماشین",
            propertyType = "ویلا",
            dealType = "فروش",
            priceToman = 126_000_000_000L,
            areaSqm = 340,
            bedrooms = 4,
            bathrooms = 3,
            district = "لواسان",
            address = "لواسان، نارانان",
            consultantId = session.userId,
            consultantName = session.userName,
            consultantPhone = "021-00000000",
            createdAt = now - 2_000L,
            updatedAt = now - 2_000L,
            createdBy = session.userId
        ),
        PropertyEntity(
            agencyId = session.agencyId,
            title = "دفتر اداری بازسازی‌شده در خیابان ولیعصر",
            description = "مناسب دفاتر حرفه‌ای، نور مناسب، دسترسی به مترو و پارکینگ",
            propertyType = "اداری",
            dealType = "اجاره",
            priceToman = 350_000_000L,
            depositToman = 700_000_000L,
            rentToman = 350_000_000L,
            areaSqm = 95,
            bedrooms = 0,
            bathrooms = 1,
            district = "ولیعصر",
            address = "تهران، خیابان ولیعصر",
            consultantId = session.userId,
            consultantName = session.userName,
            consultantPhone = "021-00000000",
            createdAt = now - 3_000L,
            updatedAt = now - 3_000L,
            createdBy = session.userId
        )
    )
}

data class NewPropertyInput(
    val title: String,
    val description: String = "",
    val propertyType: String = "آپارتمان",
    val dealType: String = "فروش",
    val priceToman: Long = 0L,
    val areaSqm: Int = 0,
    val bedrooms: Int = 0,
    val bathrooms: Int = 0,
    val district: String = "",
    val address: String = "",
    val consultantName: String = "",
    val consultantPhone: String = ""
)
