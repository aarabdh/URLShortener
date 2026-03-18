package org.aarabdh.urlshortener.util

import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test

class Base62EncodeTest {
    @Test
    fun encodeNumber() {
        assertEquals("oa1Hhg9zc1U", Base62Encode.encodeNumber(1L))
        assertEquals("SdjwhYYWT89", Base62Encode.encodeNumber(16442L))
    }
}