package com.n3t.mobile.utils

/** Mo ta vai tro cua SecureData trong module hien tai. */
interface SecureData {
    /** Xu ly nghiep vu cua ham encode. */
    fun encode(data: String): String
    /** Xu ly nghiep vu cua ham decode. */
    fun decode(encodedData: String): String
}

/** Mo ta vai tro cua GofaSecureUtils trong module hien tai. */
class GofaSecureUtils(
    private val shiftStep: Int,
) : SecureData {
    /** Xu ly nghiep vu cua ham encode. */
    override fun encode(data: String): String {
        val encodedData = StringBuilder()
        data.forEach {
            encodedData.append(shiftChar(it, shiftStep))
        }
        val newData = encodedData.toString()
        return reverseData(newData)
    }

    /** Xu ly nghiep vu cua ham decode. */
    override fun decode(encodedData: String): String {
        val newData = reverseData(encodedData)
        val decodedData = StringBuilder()
        newData.forEach {
            decodedData.append(shiftChar(it, -shiftStep))
        }
        return decodedData.toString()
    }

    /** Xu ly nghiep vu cua ham shiftChar. */
    private fun shiftChar(char: Char, step: Int): Char {
        val alphabet = reverseData(getAlphabet())
        val index = alphabet.indexOf(char)
        if (index == -1) {
            return char
        }
        var newIndex = (index + step) % alphabet.length
        if (newIndex < 0) {
            newIndex += alphabet.length
        }
        return alphabet[newIndex]
    }

    /** Xu ly nghiep vu cua ham reverseData. */
    private fun reverseData(value: String): String {
        return value.reversed()
    }

    /** Xu ly nghiep vu cua ham getAlphabet. */
    private fun getAlphabet(): String {
        val alphabet = StringBuilder()
        for (i in 97..122) {
            alphabet.append(i.toChar())
        }

        alphabet.append("/.-_:(),;+*!?=")

        for (i in 48..57) {
            alphabet.append(i.toChar())
        }

        for (i in 65..90) {
            alphabet.append(i.toChar())
        }

        return alphabet.toString()
    }

    /** Xu ly nghiep vu cua ham toString. */
    override fun toString(): String {
        return ""
    }
}

