package com.barrita.callcenters.data

import kotlinx.serialization.Serializable

@Serializable
data class Phone(
    val label: String,
    val number: String,
    /** "fijo", "celular", "extranjero" o "todos" (sirve desde cualquier red) */
    val from: String = "todos",
)

@Serializable
data class WhatsApp(
    /** Con código de país y sin +, ej. 56912345678 */
    val number: String,
    val label: String,
    /** "business", "personal" o "desconocido" */
    val kind: String = "desconocido",
    /** true = bot/asistente virtual, false = atiende una persona, null = sin confirmar */
    val bot: Boolean? = null,
)

@Serializable
data class Channel(
    /** "web", "chat", "app", "social", "video", "form" */
    val type: String,
    val label: String,
    val url: String,
)

@Serializable
data class Company(
    val id: String,
    val name: String,
    val category: String,
    /** "publica" o "privada" */
    val type: String = "privada",
    /** Uno o más call centers; el primero es el principal. */
    val phones: List<Phone>,
    val whatsapps: List<WhatsApp> = emptyList(),
    val channels: List<Channel> = emptyList(),
    val email: String? = null,
    val website: String? = null,
    val hours: String? = null,
    val notes: String? = null,
) {
    val primaryPhone: String get() = phones.first().number
}
