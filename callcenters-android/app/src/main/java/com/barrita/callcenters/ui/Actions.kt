package com.barrita.callcenters.ui

import android.content.Context
import android.content.Intent
import android.net.Uri

private fun Context.launch(intent: Intent) {
    try { startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) } catch (_: Exception) {}
}

/** Abre el marcador con el número cargado (el usuario confirma la llamada). */
fun Context.dial(phone: String) =
    launch(Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + phone.filter { it.isDigit() || it == '+' || it == '#' || it == '*' })))

fun Context.openWhatsApp(number: String) =
    launch(Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/" + number.filter { it.isDigit() })))

fun Context.sendEmail(to: String) =
    launch(Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:$to")))

fun Context.openWeb(url: String) =
    launch(Intent(Intent.ACTION_VIEW, Uri.parse(if (url.startsWith("http")) url else "https://$url")))

fun Context.share(text: String) =
    launch(Intent.createChooser(Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"; putExtra(Intent.EXTRA_TEXT, text)
    }, null))
