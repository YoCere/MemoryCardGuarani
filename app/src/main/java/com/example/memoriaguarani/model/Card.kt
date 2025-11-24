package com.example.memoriaguarani.model

data class MemoryCard(
    val id: Int,
    val content: String,
    val isGuarani: Boolean,
    val matchingId: Int,
    var isFaceUp: Boolean = false,
    var isMatched: Boolean = false
)