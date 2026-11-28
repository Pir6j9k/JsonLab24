package com.example.jsonlab24

// Информация о кинозале
data class Hall(
    val number: Int,
    val seats: Int
)

// Информация о сеансе кинотеатра
data class Session(
    val id: Int,
    val film: String,
    val ticketPrice: Int,
    val is3d: Boolean,
    val hall: Hall,
    val times: List<String>? = null
)

// Корневой объект JSON
data class SessionResponse(
    val sessions: List<Session>,
    val total: Int
)