# Call Centers (Android)

App Android (Kotlin + Jetpack Compose) con datos de contacto de call centers de empresas.

- Búsqueda por empresa/rubro, filtro por categoría, tipo (públicas/privadas) y favoritos.
- Detalle con botones: llamar (abre el marcador), WhatsApp, email, web y compartir.
- Funciona 100% sin internet: los datos viajan dentro del APK, en `app/src/main/assets/companies.json`.

## Cómo abrirla
1. Abrir la carpeta `callcenters-android` en Android Studio (Koala o superior). Genera el Gradle wrapper solo.
2. Ejecutar en un emulador o dispositivo (minSdk 24).

## Datos
Incluye 29 contactos de Chile (7 empresas privadas y 22 organismos públicos: emergencias, salud, trámites, bancos) cargados en dic 2026,
marcados como `publica` o `privada` en el campo `type`. Cada uno indica en `notes` si el dato es oficial o
de fuente secundaria: verificalos con los sitios oficiales y agregá/corregí lo que haga falta. Campos: `id`, `name`, `category`, `type`, `phones` (lista de `{label, number}`: uno o más call centers),
`whatsapp` (con código de país, ej. `5491122334455`), `email`, `website`, `hours`, `notes`.

## Próximos pasos posibles
Backend (Supabase/Firebase) para actualizar datos sin publicar la app, reportar números
incorrectos, historial de llamadas, modo oscuro propio, íconos/logos por empresa.
