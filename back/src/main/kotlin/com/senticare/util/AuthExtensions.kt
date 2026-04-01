package com.senticare.util


import org.springframework.security.core.Authentication

fun Authentication.uid(): String {
    return when (val p = this.principal) {
        is org.springframework.security.core.userdetails.UserDetails -> p.username
        is String -> p
        else -> throw RuntimeException("Usuario no autenticado")
    }
}