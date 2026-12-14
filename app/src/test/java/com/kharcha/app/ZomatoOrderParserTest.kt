package com.kharcha.app

import org.junit.Assert.*
import org.junit.Test

class ZomatoOrderParserTest {
    private val receipt = "Order details\nOrder ID\n#123456789\nGrand total\n₹253.48\nPaid\n₹133\nPaid via UPI QR"

    @Test fun discountUsesPaidAmount() {
        val order = ZomatoOrderParser.read(receipt)!!
        assertEquals("123456789", order.id)
        assertEquals(13300L, order.paid)
        assertTrue(order.upi)
        assertFalse(order.placed)
    }
    @Test fun confirmedPayable() {
        val order = ZomatoOrderParser.read("Order confirmed\n#123456789\nTo pay\n₹133.48")!!
        assertEquals(13348L, order.paid)
        assertTrue(order.placed)
    }
    @Test fun waitForPrice() {
        assertNull(ZomatoOrderParser.read("Order placed\n#123456789\n1 x Tomato pizza\n₹150")!!.paid)
    }
    @Test fun rejectMenuCheckoutHistoryAndMultipleIds() {
        for (text in listOf("Menu\nTomato pizza\n₹133", "Place order\n" + receipt,
            receipt + "\n#987654321", "Yesterday\n" + receipt, "Order cancelled\n" + receipt))
            assertNull(ZomatoOrderParser.read(text))
    }
}
