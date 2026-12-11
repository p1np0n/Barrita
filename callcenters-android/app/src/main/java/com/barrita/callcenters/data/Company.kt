package com.barrita.callcenters.data

import kotlinx.serialization.Serializable

@Serializable
data class Phone(val label: String, val number: String)

@Serializable
data class Company(
    val id: String,
    val name: String,
    val category: String,
    /** "publica" o "privada" */
    val type: String = "privada",
    /** Uno o más call centers; el primero es el principal. */
    val phones: List<Phone>,
    val whatsapp: String? = null,
    val email: String? = null,
    val website: String? = null,
    val hours: String? = null,
    val notes: String? = null,
) {
    val primaryPhone: String get() = phones.first().number
}
