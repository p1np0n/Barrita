# Call Centers (Android)

App Android (Kotlin + Jetpack Compose) con datos de contacto de call centers de empresas.

- Búsqueda por empresa/rubro, filtro por categoría y favoritos.
- Detalle con botones: llamar (abre el marcador), WhatsApp, email, web y compartir.
- Funciona sin conexión: los datos están en `app/src/main/assets/companies.json`.

## Cómo abrirla
1. Abrir la carpeta `callcenters-android` en Android Studio (Koala o superior). Genera el Gradle wrapper solo.
2. Ejecutar en un emulador o dispositivo (minSdk 24).

## Datos
Las 3 empresas incluidas son **de prueba** (dominios `.invalid`). Reemplazalas por datos reales
verificados en los sitios oficiales. Campos: `id`, `name`, `category`, `phone`, `phoneAlt`,
`whatsapp` (con código de país, ej. `5491122334455`), `email`, `website`, `hours`, `notes`.

## Próximos pasos posibles
Backend (Supabase/Firebase) para actualizar datos sin publicar la app, reportar números
incorrectos, historial de llamadas, modo oscuro propio, íconos/logos por empresa.
