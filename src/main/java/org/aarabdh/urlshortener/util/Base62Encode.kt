package org.aarabdh.urlshortener.util

object Base62Encode {
    private val CHARS = "xeMSqGjzYIWHOXNb5JmfPAo67nZTVit0cRswB31pLd2gDQ8Eu4ykrFUv9aKClh".toCharArray()
    private const val OFFSET = 123456789UL
    private const val PRIME = 11400714819323198485UL


    @JvmStatic
    fun encodeNumber(num: Long): String {
        val result = StringBuilder()
        var rem: Int
        var quot = permute(num)
        while (true) {
            rem = Math.floorMod(quot, 62)
            result.append(CHARS[rem])
            quot /= 62
            if (quot == 0L) {
                break
            }
        }
        return result.toString()
    }

    @JvmStatic
    private fun permute(number: Long): Long {
        return ((number.toULong() * PRIME) + OFFSET).toLong()
    }
}