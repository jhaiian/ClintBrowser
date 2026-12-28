package com.jhaiian.clint.userscripts

internal object UserScriptVersion {

    fun isOlder(candidate: String, installed: String): Boolean =
        candidate.isNotBlank() && installed.isNotBlank() && compare(candidate, installed) < 0

    fun isNewer(candidate: String, installed: String): Boolean =
        candidate.isBlank() || installed.isBlank() || compare(candidate, installed) > 0

    fun compare(left: String, right: String): Int {
        val a = left.trim().split('.')
        val b = right.trim().split('.')
        for (i in 0 until maxOf(a.size, b.size)) {
            val result = comparePart(a.getOrElse(i) { "0" }, b.getOrElse(i) { "0" })
            if (result != 0) return result
        }
        return 0
    }

    private fun comparePart(left: String, right: String): Int {
        val leftDigits = left.takeWhile(Char::isDigit).trimStart('0')
        val rightDigits = right.takeWhile(Char::isDigit).trimStart('0')
        if (leftDigits.length != rightDigits.length) return leftDigits.length.compareTo(rightDigits.length)
        leftDigits.compareTo(rightDigits).let { if (it != 0) return it }
        val leftSuffix = left.dropWhile(Char::isDigit)
        val rightSuffix = right.dropWhile(Char::isDigit)
        return when {
            leftSuffix == rightSuffix -> 0
            leftSuffix.isEmpty() -> 1
            rightSuffix.isEmpty() -> -1
            else -> leftSuffix.compareTo(rightSuffix)
        }
    }
}
