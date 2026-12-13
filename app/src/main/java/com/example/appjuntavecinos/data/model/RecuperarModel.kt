package com.example.appjuntavecinos.data.model

import java.time.LocalDate

data class RecuperarModel(
    val email: String = "",
    val fechaNacimiento: LocalDate? = null,
    val nuevaPassword: String = "",
    val confirmarPassword: String = ""
)
