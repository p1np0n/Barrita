# Call Centers (Android)

App Android (Kotlin + Jetpack Compose) con datos de contacto de call centers de empresas.

- Búsqueda por empresa/rubro, filtro por categoría, tipo (públicas/privadas) y favoritos.
- Detalle con botones: llamar (abre el marcador), WhatsApp, email, web y compartir.
- Funciona 100% sin internet: los datos viajan dentro del APK, en `app/src/main/assets/companies.json`.

## Cómo abrirla
1. Abrir la carpeta `callcenters-android` en Android Studio (Koala o superior). Genera el Gradle wrapper solo.
2. Ejecutar en un emulador o dispositivo (minSdk 24).

## Datos
Incluye 34 contactos de Chile (10 empresas privadas y 24 organismos públicos: bancos, telefonía, luz, emergencias, salud y trámites) cargados en dic 2026,
marcados como `publica` o `privada` en el campo `type`. Cada uno indica en `notes` si el dato es oficial o
de fuente secundaria: verificalos con los sitios oficiales y agregá/corregí lo que haga falta. Campos: `id`, `name`, `category`, `type`, `phones`, `whatsapps`, `channels`,
`email`, `website`, `hours`, `notes` (detalle de la estructura al final).

## Próximos pasos posibles
Backend (Supabase/Firebase) para actualizar datos sin publicar la app, reportar números
incorrectos, historial de llamadas, modo oscuro propio, íconos/logos por empresa.

### Estructura de contacto
- `phones`: `{label, number, from}` con `from` = `fijo` | `celular` | `extranjero` | `todos`.
- `whatsapps`: `{number, label, kind, bot}` con `kind` = `business` | `personal` | `desconocido` y
  `bot` = `true` (asistente virtual) | `false` (persona) | omitido (sin confirmar). El número va con
  código de país y sin `+` (ej. `56912345678`) para armar el link `wa.me`.
- `channels`: `{type, label, url}` con `type` = `web` | `chat` | `app` | `social` | `video` | `form`.

Hoy el tipo de cuenta y bot/persona de los WhatsApp figuran como *sin confirmar*: solo se puede saber
escribiéndoles (una cuenta Business suele mostrar insignia de verificación y descripción del negocio).
