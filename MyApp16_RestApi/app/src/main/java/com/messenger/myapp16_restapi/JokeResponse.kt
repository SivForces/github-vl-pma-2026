package com.messenger.myapp16_restapi

data class JokeResponse(
    val error: Boolean,
    val category: String,
    val setup: String,
    val delivery: String
)