package com.example.ceynest

import java.util.Date

data class Trip(
    val id: String = "",
    val location: String = "",
    val startDate: Date? = null,
    val endDate: Date? = null,
    val userId: String = "",
    val tourAbout: String = "",
    val locations: String = "",
    val remarks: String = ""
)

