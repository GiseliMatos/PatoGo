package br.edu.utfpr.patogo.data.repository

import kotlin.random.Random

object GroupCodes {

    private const val ALPHABET = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"

    fun generate(length: Int = 6): String =
        buildString { repeat(length) { append(ALPHABET[Random.nextInt(ALPHABET.length)]) } }

    fun normalize(raw: String): String = raw.trim().uppercase()
}