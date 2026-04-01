package com.example.sentycare

data class Patient(
    val nombre: String,
    val apellido: String,
    val genero: String,
    val noDoc: String,
    val fechaNacimiento: String,
    val rh: String,
    val numeroCama: String,
    val diagnostico: String
)