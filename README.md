# Etiquetas ML → Impresora térmica (no Zebra)

App de escritorio para tomar el archivo `.txt` con ZPL que exporta Mercado
Libre (etiquetas de producto/SKU) e imprimirlo en una impresora térmica común
(no Zebra) conectada por USB, sin necesidad de que la impresora entienda ZPL.

**Importante:** este `.txt` (`Envio75713913Etiquetasdeproductos.txt`) trae las
**etiquetas de producto** (código de barras interno + nombre + SKU) que
Mercado Libre genera para identificar cada artículo dentro del paquete — no
es la **etiqueta de envío** (la guía que pega el correo/agencia, con el QR y
los datos del comprador). Son dos PDFs/ZPL distintos que ML genera por
separado. Esta app está armada para el archivo de etiquetas de producto que
subiste; si más adelante también necesitás imprimir la etiqueta de envío en
la térmica, avisame — el enfoque cambia un poco porque esa etiqueta lleva un
código QR y un layout más denso.

## Qué hace

1. Lee el `.txt` y extrae de cada etiqueta: código de barras, descripción del
   producto y SKU (decodificando los acentos que Mercado Libre manda
   escapados en hexadecimal, ej. `Espa_C3_B1ol` → `Español`).
2. Agrupa las etiquetas repetidas y te muestra cuántas copias hay que
   imprimir de cada producto.
3. Genera el código de barras de forma **nativa en la impresora** (comando
   ESC/POS `GS k`, formato Code128) en vez de convertir una imagen — queda
   más nítido y se lee mejor con el lector del correo.
4. Imprime por USB, ya sea:
   - usando la impresora tal cual quedó instalada en Windows (recomendado,
     no requiere tocar drivers), o
   - hablándole directo al dispositivo USB (Linux/Mac, o Windows con Zadig).

## Instalación

Necesitás [Python 3.9 o superior](https://www.python.org/downloads/)
instalado (en Windows, al instalar tildá la opción "Add python.exe to PATH").

```bash
cd ml-barcode-app
pip install -r requirements.txt
```

Esto instala `python-escpos` (la librería que arma los comandos ESC/POS) y,
en Windows, `pywin32` (para hablar con la cola de impresión de Windows).

## Uso

```bash
python app.py
```

1. **Abrir ZPL (.txt)…** → elegí el archivo que exporta Mercado Libre.
2. Revisá la tabla: código, SKU, cantidad y descripción de cada producto.
   Si la cantidad no coincide con lo que necesitás imprimir, hacé doble clic
   sobre el número para corregirlo.
3. En **Impresora**:
   - **Ancho del rollo**: 58 o 80 mm (el ancho físico del papel que usa tu
     impresora — medilo si no lo sabés seguro).
   - **Conexión**: en Windows, dejá "Impresora de Windows" y elegí el nombre
     que aparece en el desplegable (es el mismo nombre que ves en
     *Configuración → Impresoras y escáneres*). Si tu impresora todavía no
     aparece ahí, instalala primero con el driver del fabricante (o el
     genérico "Generic / Text Only" de Windows) — una vez que imprime un
     ticket de prueba desde Windows, ya va a andar acá también.
4. **Probar conexión** para confirmar que la app puede abrir la impresora
   antes de gastar papel.
5. **Imprimir todo** (o seleccioná filas puntuales y **Imprimir
   seleccionadas**).

   **Reimprimir solo 1 o 2 etiquetas** (por ejemplo, una que salió borrosa):
   seleccioná la fila, elegí en **"Copias de las seleccionadas"** el número
   que querés (1, 2, 3... o escribí otro) y tocá **Imprimir seleccionadas**.
   Con "Según la tabla" imprime la cantidad completa de la fila. La cantidad
   de la tabla no se modifica, así que después podés seguir con el lote.
   Con 2 columnas, si pedís 1 sola copia sale en la columna izquierda y la
   derecha queda en blanco.

### Probar sin tener la impresora a mano

Elegí la conexión **"Prueba: guardar en archivo .bin"**. La app arma todo el
trabajo de impresión (códigos de barra + texto) y lo guarda en un archivo en
vez de mandarlo a una impresora, para que puedas revisar que el parseo del
ZPL da lo esperado antes de conectar el hardware.

## Si tu impresora se conecta por USB "crudo" (sin driver de Windows)

Algunas impresoras térmicas baratas no traen driver de Windows y solo se
pueden hablar directo por USB. Para eso:

- **Windows**: instalá [Zadig](https://zadig.akeo.ie/), abrí Options →
  List All Devices, seleccioná tu impresora en el desplegable y reemplazá su
  driver por `libusb-win32` (botón "Replace Driver" / "Install Driver").
  Zadig te muestra ahí mismo el **Vendor ID (VID)** y **Product ID (PID)**
  del dispositivo, en formato `0x04B8` — copialos tal cual. Después, en la
  app, elegí conexión **"USB directo"** y completá esos dos valores. Ojo:
  esto saca la impresora de la cola de impresión normal de Windows — no vas
  a poder imprimir tickets desde otros programas (ni usar el backend
  "Impresora de Windows") mientras tenga ese driver instalado; si querés
  volver atrás, desinstalá el driver desde el Administrador de dispositivos
  y Windows vuelve a instalar el driver original.
- **Linux**: normalmente aparece sola como `/dev/usb/lp0`. Elegí conexión
  **"Dispositivo Linux"** y esa ruta (puede que necesites agregarte al grupo
  `lp`: `sudo usermod -aG lp $USER`, y reiniciar sesión).

## Instalar en Windows (sin Python)

La forma más simple: bajá el instalador de la sección
[Releases](https://github.com/p1np0n/Barrita/releases) del repo:

- **`EtiquetasML-Setup-x.y.z.exe`**: instalador. Doble clic, "Siguiente", y queda
  con acceso directo en el menú Inicio (y en el escritorio si lo tildás) y su
  desinstalador en "Aplicaciones". Se instala solo para tu usuario, sin pedir
  permisos de administrador.
- **`EtiquetasML.exe`**: versión portable, un solo archivo que corre sin instalar.

Windows puede mostrar el aviso azul de SmartScreen ("Windows protegió su PC")
porque el programa no está firmado digitalmente (la firma cuesta plata y no la
tenemos). Tocá **"Más información" → "Ejecutar de todas formas"**. El código
fuente completo está en este repo, y el instalador lo compila GitHub
automáticamente (ver `.github/workflows/build-windows.yml`), no una persona.

El instalador **no** incluye drivers: si tu impresora necesita el modo "USB
directo", seguí usando Zadig como se explica arriba.

### Cómo se publica una versión nueva (para quien mantiene el repo)

```bash
git tag v1.0.0
git push origin v1.0.0
```

GitHub compila el `.exe` y el instalador en un servidor Windows, **los prueba**
(abre el `.exe`, instala, ejecuta la app instalada y desinstala) y recién ahí los
adjunta al Release. En cada push y pull request corre lo mismo sin publicar, y
los archivos quedan descargables unos días en la pestaña Actions.

### Armar el .exe a mano (opcional)

Hay que hacerlo en Windows (PyInstaller genera el ejecutable para el sistema
donde corre):

```bash
pip install -r requirements.txt pyinstaller
pyinstaller --onefile --windowed --name EtiquetasML --collect-data escpos ^
  --hidden-import=win32print --hidden-import=win32timezone ^
  --hidden-import=usb.backend.libusb1 --hidden-import=usb.backend.libusb0 ^
  app.py
```

(el `^` es el salto de línea de `cmd`; en PowerShell usá `` ` ``, o escribilo todo
en una sola línea). El resultado queda en `dist\EtiquetasML.exe`.

**`--collect-data escpos` es obligatorio**: `python-escpos` lee un archivo de datos
(`capabilities.json`) y sin ese flag el `.exe` se rompe al abrir una impresora.

Para comprobar que quedó bien armado:

```bash
dist\EtiquetasML.exe --selftest=resultado.txt
```

Crea `resultado.txt` con el detalle de cada chequeo y termina con "TODO OK" si
anda. Si falla, el mismo archivo trae el error exacto. (Si el `.exe` se cierra
sin avisar, sacale `--windowed` una vez para ver el error en consola.)

Para armar también el instalador a mano: instalá
[Inno Setup 6](https://jrsoftware.org/isdl.php) y corré
`ISCC /DMyAppVersion=1.0.0 installer\EtiquetasML.iss` (queda en `dist\`).

## Estructura del proyecto

```
zpl_parser.py        # extrae código de barras / descripción / SKU del ZPL
label_render.py       # arma el texto de la etiqueta en ESC/POS (wrap de la descripción)
tspl_backend.py        # genera comandos TSPL (impresoras de etiquetas genéricas/TSC)
printer_backend.py      # conexión con la impresora (python-escpos / TSPL crudo)
app.py                   # interfaz gráfica (Tkinter)
selftest.py               # autotest del programa empaquetado (--selftest)
installer/EtiquetasML.iss  # script del instalador de Windows (Inno Setup)
.github/workflows/build-windows.yml  # compila y prueba el .exe y el instalador
```

## Licencia

MIT -- ver [LICENSE](LICENSE). Usalo, modificalo y compartilo libremente.
