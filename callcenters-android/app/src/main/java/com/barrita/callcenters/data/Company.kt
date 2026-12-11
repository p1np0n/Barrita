package com.barrita.callcenters.data

import kotlinx.serialization.Serializable

@Serializable
data class Company(
    val id: String,
    val name: String,
    val category: String,
    /** "publica" o "privada" */
    val type: String = "privada",
    val phone: String,
    val phoneAlt: String? = null,
    val whatsapp: String? = null,
    val email: String? = null,
    val website: String? = null,
    val hours: String? = null,
    val notes: String? = null,
)
