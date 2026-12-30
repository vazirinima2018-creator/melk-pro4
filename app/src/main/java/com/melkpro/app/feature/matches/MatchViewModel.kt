package com.melkpro.app.feature.matches

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.melkpro.app.core.database.CustomerRequirementDao
import com.melkpro.app.core.database.CustomerRequirementEntity
import com.melkpro.app.core.database.PropertyDao
import com.melkpro.app.core.database.PropertyEntity
import com.melkpro.app.core.database.PropertyMatchDao
import com.melkpro.app.core.database.PropertyMatchEntity
import com.melkpro.app.core.session.ActiveSession
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MatchViewModel @Inject constructor(
    private val propertyDao: PropertyDao,
    private val requirementDao: CustomerRequirementDao,
    private val matchDao: PropertyMatchDao,
    private val session: ActiveSession
) : ViewModel() {

    val matches: StateFlow<List<PropertyMatchEntity>> = matchDao.observeMatches(session.agencyId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    /** Recomputes local (offline) matches between customer requirements and properties. */
    fun computeMatches() {
        viewModelScope.launch {
            val requirements = requirementDao.observeRequirements(session.agencyId).first()
            val properties = propertyDao.observeProperties(session.agencyId).first()
            val existing = matchDao.observeMatches(session.agencyId).first()
            val now = System.currentTimeMillis()
            val result = mutableListOf<PropertyMatchEntity>()
            for (req in requirements) {
                for (prop in properties) {
                    val score = matchScore(req, prop)
                    if (score <= 0) continue
                    val already = existing.firstOrNull {
                        it.propertyId == prop.id && it.customerId == req.customerId && it.requirementId == req.id
                    }
                    val match = already ?: PropertyMatchEntity(
                        agencyId = session.agencyId,
                        propertyId = prop.id,
                        customerId = req.customerId,
                        requirementId = req.id,
                        matchScore = score,
                        status = "NEW",
                        createdAt = now,
                        updatedAt = now,
                        createdBy = session.userId
                    )
                    result.add(match.copy(matchScore = score, updatedAt = now))
                }
            }
            matchDao.upsertAll(result)
        }
    }

    private fun matchScore(req: CustomerRequirementEntity, prop: PropertyEntity): Int {
        var score = 0
        if (req.propertyType == prop.propertyType) score++
        if (req.dealType == prop.dealType) score++
        if (req.maxPriceToman > 0L && prop.priceToman <= req.maxPriceToman) score++
        if (req.minAreaSqm > 0 && prop.areaSqm >= req.minAreaSqm) score++
        if (req.minBedrooms > 0 && prop.bedrooms >= req.minBedrooms) score++
        if (req.preferredDistrict.isNotBlank() && prop.district.contains(req.preferredDistrict, ignoreCase = true)) score++
        return score
    }
}
