package com.melkpro.app.domain.matching

import com.melkpro.app.core.database.CustomerEntity
import com.melkpro.app.core.database.CustomerRequirementEntity
import com.melkpro.app.core.database.PropertyEntity
import kotlin.math.abs
import kotlin.math.roundToInt

data class MatchResult(
    val property: PropertyEntity,
    val score: Int,
    val reasons: List<String>,
    val mismatches: List<String>
)

object MatchEngine {
    fun score(property: PropertyEntity, req: CustomerRequirementEntity?): MatchResult {
        if (req == null) {
            return MatchResult(property, 50, listOf("معیار ثبت نشده؛ نمایش عمومی"), emptyList())
        }
        var score = 0
        val reasons = mutableListOf<String>()
        val mismatches = mutableListOf<String>()

        if (req.dealType.isBlank() || req.dealType == property.dealType) {
            score += 20; reasons += "نوع معامله هماهنگ است"
        } else mismatches += "نوع معامله متفاوت"

        if (req.propertyType.isBlank() || req.propertyType == property.propertyType) {
            score += 20; reasons += "نوع ملک هماهنگ است"
        } else mismatches += "نوع ملک متفاوت"

        if (req.preferredDistrict.isBlank() || property.district.contains(req.preferredDistrict, true) ||
            req.preferredDistrict.contains(property.district, true)
        ) {
            score += 15; reasons += "منطقه مناسب"
        } else mismatches += "منطقه متفاوت"

        if (req.minAreaSqm <= 0 || property.areaSqm >= req.minAreaSqm) {
            score += 15; reasons += "متراژ کافی"
        } else mismatches += "متراژ کمتر از نیاز"

        if (req.minBedrooms <= 0 || property.bedrooms >= req.minBedrooms) {
            score += 10; reasons += "تعداد خواب مناسب"
        } else mismatches += "تعداد خواب کمتر"

        val budget = req.maxPriceToman
        val price = if (property.dealType == "اجاره") property.rentToman else property.priceToman
        if (budget <= 0L || price <= 0L || price <= budget) {
            score += 20; reasons += "بودجه/قیمت هماهنگ"
        } else {
            val over = ((price - budget).toDouble() / budget.toDouble()) * 100.0
            val penalty = over.roundToInt().coerceIn(1, 20)
            score += (20 - penalty).coerceAtLeast(0)
            mismatches += "قیمت ${over.roundToInt()}٪ بالاتر از بودجه"
        }

        return MatchResult(property, score.coerceIn(0, 100), reasons, mismatches)
    }

    fun bestForCustomer(
        properties: List<PropertyEntity>,
        requirement: CustomerRequirementEntity?,
        limit: Int = 20
    ): List<MatchResult> = properties
        .filter { it.status != "ARCHIVED" }
        .map { score(it, requirement) }
        .sortedByDescending { it.score }
        .take(limit)

    fun bestCustomersForProperty(
        property: PropertyEntity,
        customers: List<CustomerEntity>,
        requirements: List<CustomerRequirementEntity>,
        limit: Int = 20
    ): List<Pair<CustomerEntity, MatchResult>> {
        val reqByCustomer = requirements.associateBy { it.customerId }
        return customers.map { c -> c to score(property, reqByCustomer[c.id]) }
            .sortedByDescending { it.second.score }
            .take(limit)
    }
}
