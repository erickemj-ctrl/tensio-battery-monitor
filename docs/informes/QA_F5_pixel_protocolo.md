# QA F5 — Protocolo para Google Pixel (pendiente de conectar)

Ejecutar la misma batería de pruebas que en la Xiaomi. Diferencias
esperadas en Pixel (Android estándar): el `BootReceiver` debe arrancar
el servicio **sin abrir la app** (sin restricciones de autoarranque).

## Checklist

| # | Prueba | Cómo | Esperado |
|---|---|---|---|
| 1 | Instalación limpia | `adb install -r` | Sin errores |
| 2 | Splash + sonido de inicio | Abrir la app | Splash animado + jingle |
| 3 | Recorrido de pantallas | Todas las pestañas + detalles | 0 crashes |
| 4 | Servicio en primer plano | `dumpsys activity services com.emjapps.tensio` | `isForeground=true` |
| 5 | **Reinicio** | `adb reboot` → NO abrir la app | Servicio vivo solo ✅ (prueba clave) |
| 6 | Alertas en vivo | Simular niveles con `dumpsys battery set level` | Una alerta por cruce + notificación |
| 7 | Voz al conectar | `dumpsys battery set ac 1` | Saludo elegido suena |
| 8 | Notificaciones | Aparecen al cruce; permiso en Android 13+ | Diálogo de permiso correcto |
| 9 | Widgets | Añadir desde el launcher (con preview visible) | Preview + resize + datos reales |
| 10 | Atajos del icono | Long-press en el icono | Temperatura · Timeline · Widgets |
| 11 | Accesibilidad | TalkBack por las pantallas principales | Etiquetas legibles |
| 12 | Consumo | Ajustes → Batería → uso de TENSIO | Servicio < 2 % en 4 h |
| 13 | ES/EN | Cambiar idioma en Ajustes | Toda la UI cambia |
| 14 | Rotación/pequeñas pantallas | Diferente tamaño (4a, 8 Pro…) | Sin solapes |

## Comandos útiles
```powershell
$adb = "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe"
& $adb devices -l                      # confirmar Pixel conectado
& $adb reboot; & $adb wait-for-device  # prueba 5
& $adb shell "dumpsys battery set level 79"; Start-Sleep 3
& $adb shell "dumpsys battery set level 81"   # cruce 80 %
& $adb shell "dumpsys battery reset"          # SIEMPRE al terminar
```

## Registro de resultados
Rellenar la columna «Esperado» con ✅/❌ y notas al ejecutar.
