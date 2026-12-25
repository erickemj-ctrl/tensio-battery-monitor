# TENSIO · Fichas técnicas

## Común a todas

- **Tipografía:** Sora 300/400/600 en los textos de campaña. Manrope dentro de mockups y esferas (es la fuente de esos diseños). Ambas van incrustadas en cada SVG.
- **Fondo:** #000000 (capa `fondo`)
- **Textos:** #FFFFFF, #9AA3AA y #F2CA81. La nota legal usa #5D656C.
- **Capas identificadas:** `logo`, `movil`, `popup_movil`, `reloj`, `popup_reloj`, `conexion`, `proximamente`.
- **Idiomas:** un SVG y un PNG por idioma, con los textos como `<text>` editable.
- **Quitar «Próximamente»:** borra el grupo `proximamente` cuando la app de reloj esté publicada.

## Piezas

| Pieza | Tamaño | Acentos | Titular (Sora) | Contenido |
|---|---|---|---|---|
| 1 · Ecosistema web | 1200×630 | #F2CA81, #29B6D8 | 50 px | Inicio + esfera Dial |
| 1 · Ecosistema feed | 1080×1080 | #F2CA81, #29B6D8 | 56 px | Inicio + esfera Dial |
| 1 · Ecosistema story | 1080×1920 | #F2CA81, #29B6D8 | 74 px | Inicio + esfera Dial |
| 2 · Colección | 1080×1080 | #F2CA81 | 34 px | 6 esferas Reserve + 6 Atelier |
| 3 · Alerta | 1080×1080 | #F2CA81, #29B6D8 | 50–52 px | Popup del móvil + Regent con aviso |

## Origen de los recursos

- **Móvil:** `02_home.svg` y `TENSIO_Premium_Popup.svg` del brand kit. Del primero se muestra solo el teléfono, sin el fondo ni los rótulos de la lámina.
- **Versión EN del móvil:** el kit solo trae español, así que se tradujeron las cadenas de texto. La geometría y los colores no cambian.
- **Esferas:** SVG oficiales de Reserve y Atelier, en ES y EN, escalados en proporción.
- **Caja del reloj:** tomada del mockup `01_dial.svg` de Reserve, con la esfera sustituida. Es una ilustración, no una imagen oficial de Galaxy Watch.
- **Popup del reloj:** no existe como SVG. Se recreó a partir del código del módulo `wear` (medidas, colores y textos).
- **Logos:** `logo_principal_dark.svg`, sin cambios.
