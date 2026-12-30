package com.melkpro.app.domain.finance

import kotlin.math.roundToLong

/**
 * Official real-estate commission tariff used in Iran (1405 / 2026),
 * based on the Union of Real Estate Consultants' approved rate card:
 *  - Sale / purchase: 0.5% from each party (1% in total)
 *  - Rent + deposit: 25% of one month's rent from each party
 *  - Full deposit (رهن کامل): 0.5% of deposit from each party
 *  - Renewal (تمدید اجاره): half of rent commission (12.5% of one month's rent) from each party
 *  - Value Added Tax: 10% on each party's commission
 */
object CommissionTariff {
    const val YEAR_FA = "۱۴۰۵"
    const val VAT_RATE = 0.10

    enum class DealMode(val titleFa: String, val descriptionFa: String) {
        SALE("خرید و فروش", "۰٫۵٪ از مبلغ معامله از هر طرف"),
        RENT("رهن و اجاره", "۲۵٪ اجاره ماهانه از هر طرف"),
        FULL_RAHN("رهن کامل", "۰٫۵٪ از مبلغ رهن از هر طرف"),
        RENEWAL("تمدید اجاره", "۱۲٫۵٪ اجاره ماهانه از هر طرف")
    }

    data class Result(
        val partyBase: Long,
        val partyVat: Long,
        val partyTotal: Long,
        val totalCommission: Long,
        val totalVat: Long,
        val grandTotal: Long,
        val formulaFa: String
    )

    fun calculate(mode: DealMode, salePrice: Long, rahn: Long, monthlyRent: Long): Result {
        val (base, formula) = when (mode) {
            DealMode.SALE -> (salePrice * 0.005).roundToLong() to "۰٫۵٪ × مبلغ فروش"
            DealMode.FULL_RAHN -> (rahn * 0.005).roundToLong() to "۰٫۵٪ × مبلغ رهن"
            DealMode.RENT -> (monthlyRent * 0.25).roundToLong() to "۲۵٪ × اجاره ماهانه"
            DealMode.RENEWAL -> (monthlyRent * 0.125).roundToLong() to "۱۲٫۵٪ × اجاره ماهانه (تمدید)"
        }
        val vat = (base * VAT_RATE).roundToLong()
        val partyTotal = base + vat
        return Result(
            partyBase = base,
            partyVat = vat,
            partyTotal = partyTotal,
            totalCommission = base * 2,
            totalVat = vat * 2,
            grandTotal = partyTotal * 2,
            formulaFa = formula
        )
    }
}
