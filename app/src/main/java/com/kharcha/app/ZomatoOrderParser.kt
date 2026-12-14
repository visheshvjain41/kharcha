package com.kharcha.app

internal data class OrderObservation(val id: String, val placed: Boolean, val paid: Long?, val upi: Boolean)

internal object ZomatoOrderParser {
    private val id = Regex("""(?im)^\s*order\s*(?:id|number|no\.?)?\s*[:#]?\s*#?(\d{4,20})\s*$""")
    private val hash = Regex("""(?m)^\s*#(\d{4,20})\s*$""")
    private val placed = Regex("""(?im)^\s*(?:order (?:confirmed|placed)|your order (?:is confirmed|has been placed)|preparing your order)[!. ]*$""")
    private val paid = Regex("""(?im)^\s*(?:amount paid|paid|total paid)\s*[:\-]?\s*(?:₹|rs\.?|inr)?\s*(\d[\d,]*(?:\.\d{1,2})?)\s*$""")
    private val payable = Regex(paid.pattern.replace("amount paid|paid|total paid", "total payable|amount payable|to pay"))
    fun read(text: String): OrderObservation? {
        if (Regex("""(?i)\b(cancelled|canceled|refunded|yesterday|order history|place order|proceed to pay)\b""").containsMatchIn(text)) return null
        val ids = (id.findAll(text) + hash.findAll(text)).map { it.groupValues[1] }.distinct().toList()
        val order = ids.singleOrNull() ?: return null
        val live = placed.containsMatchIn(text)
        val details = text.lineSequence().any { it.trim().equals("Order details", true) }
        if (!live && !details) return null
        val amountLabel = if (live && !paid.containsMatchIn(text)) payable else paid
        val amounts = amountLabel.findAll(text).mapNotNull {
            it.groupValues[1].replace(",", "").toBigDecimalOrNull()?.movePointRight(2)
                ?.takeIf { n -> n.signum() > 0 && n.precision() <= 14 }?.longValueExact()
        }.distinct().toList()
        return OrderObservation(order, live, amounts.singleOrNull(), text.contains("paid via UPI", true))
    }
}

