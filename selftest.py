"""
Autotest del programa empaquetado (se corre con `EtiquetasML.exe --selftest`).

Sirve para verificar, sin impresora ni archivo real, que el ejecutable generado
por PyInstaller trae todo lo necesario: parseo del ZPL, generación de comandos
TSPL y ESC/POS (python-escpos necesita sus archivos de datos), y que la ventana
de Tkinter abre. Devuelve 0 si todo anda y 1 si algo falla.
"""

from __future__ import annotations

import sys
import traceback

SAMPLE_ZPL = (
    "^XA^CI28\n^LH0,0\n"
    "^FO65,18^BY2,,0^BCN,54,N,N^FDPEUJ17806^FS\n"
    "^FO145,80^A0N,20,25^FH^FDPEUJ17806^FS\n"
    "^FO22,115^A0N,18,18^FB370,2,0,L^FH^FDDeck Box B_C3_A1sico^FS\n"
    "^FO22,150^A0N,18,18^FB370,1,0,L^FH^FD^FS\n"
    "^FO21,150^A0N,18,18^FB370,1,0,L^FH^FD^FS\n"
    "^FO22,170^A0N,18,18^FH^FDSKU: abc123\n^FS\n"
    "^XZ\n"
)


def _check(cond: bool, msg: str, log: list[str]) -> None:
    log.append(("OK    " if cond else "FALLA ") + msg)
    if not cond:
        raise AssertionError(msg)


def run_selftest(log_path: str | None = None) -> int:
    log: list[str] = []
    code = 0
    try:
        from zpl_parser import group_labels, parse_zpl_text
        from printer_backend import render_batch_to_dummy_bytes, render_batch_to_dummy_bytes_tspl

        labels = parse_zpl_text(SAMPLE_ZPL)
        _check(len(labels) == 1, "el parser encuentra la etiqueta de ejemplo", log)
        _check(labels[0].description == "Deck Box Básico", "decodifica acentos (_C3_A1 -> á)", log)
        _check(labels[0].sku == "abc123", "extrae el SKU", log)
        groups = group_labels(labels)

        tspl = render_batch_to_dummy_bytes_tspl(
            groups, ancho_mm=50, alto_mm=25, columns=2, col_gap_mm=3
        )
        _check(b"SIZE 103 mm,25 mm" in tspl and b'BARCODE' in tspl, "genera TSPL con 2 columnas", log)

        escpos = render_batch_to_dummy_bytes(groups, ancho_mm=50, alto_mm=25)
        _check(b"\x1dk" in escpos, "genera ESC/POS con codigo de barras (python-escpos + sus datos)", log)

        import app

        root = app.App()
        root.update_idletasks()
        _check(root.winfo_reqheight() > 0, "la ventana de Tkinter abre", log)
        root.destroy()
    except Exception:
        code = 1
        log.append("EXCEPCION:\n" + traceback.format_exc())

    log.append("RESULTADO: " + ("TODO OK" if code == 0 else "FALLO"))
    text = "\n".join(log) + "\n"
    if log_path:
        with open(log_path, "w", encoding="utf-8") as f:
            f.write(text)
    try:
        sys.stdout.write(text)
    except Exception:
        pass
    return code
