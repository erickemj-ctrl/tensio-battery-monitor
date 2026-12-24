# Privacidad — TENSIO Battery Monitor

**Última revisión:** 2026-12-23 (F1/F2)

## Texto para el usuario

> TENSIO Battery Monitor consulta el estado de batería que Android proporciona al
> teléfono para mostrar información y generar las alertas que configures.
> Tus preferencias y, si activas el historial, tus registros permanecen en
> este dispositivo. La aplicación no necesita una cuenta ni conexión a
> Internet.

## Permisos

**La app no solicita permisos de red ni de datos.** Permisos declarados
(todos de tipo normal, sin diálogo salvo `POST_NOTIFICATIONS`):

| Permiso | Presente | Motivo |
|---|---|---|
| `INTERNET` | ❌ No | El MVP funciona totalmente sin conexión. |
| `POST_NOTIFICATIONS` | ⚠️ F2 (runtime en Android 13+) | Para mostrar alertas. En Android 12 y anteriores se concede en la instalación. Sin él, la app funciona pero no puede mostrar avisos. |
| `RECEIVE_BOOT_COMPLETED` | ✅ F2 (normal) | Reiniciar el servicio de vigilancia tras un reinicio, para que las alertas sigan funcionando. |
| `FOREGROUND_SERVICE_SPECIAL_USE` | ✅ F2 (normal) | Tipo del servicio en primer plano que mantiene el receiver de batería vivo con la app cerrada (aprobado por el usuario). |
| Ubicación, contactos, SMS, llamadas, archivos, accesibilidad | ❌ No | Ninguna función los necesita. |

Comprobación: `aapt dump permissions` muestra `POST_NOTIFICATIONS`,
`RECEIVE_BOOT_COMPLETED`, `FOREGROUND_SERVICE_SPECIAL_USE` y el permiso
interno `DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION` (generado por
androidx). No hay permisos de ubicación, red ni especiales. La app no
declara `INTERNET`.
Paquete: `com.emjapps.tensio`.

## Canales de notificación (F2)

La app crea seis canales que el usuario puede configurar o desactivar
desde Ajustes de Android: Tope de carga, Batería baja, Carga completa,
Conexión y desconexión, Temperatura y **Vigilancia de batería** (la
notificación permanente del servicio). Si el usuario desactiva las
notificaciones de la app, el motor no intenta notificar.

## Servicio en primer plano (F2)

`BatteryMonitorService` mantiene un receiver de batería en vivo para que
las alertas funcionen con la pantalla apagada y la app cerrada: Android 8+
no entrega `ACTION_BATTERY_CHANGED` a receivers declarados en el
manifiesto, y un receiver en código muere con el proceso. Muestra una
**notificación permanente de baja prioridad** —«TENSIO Battery Monitor · Vigilando
el estado de la batería para emitir alertas»— sin sonido ni cabezal. No
hace polling: solo reacciona a eventos del sistema. **No se transmite
ningún dato**: el servicio solo lee el estado local de batería.

## Datos

- No se recopilan ni transmiten datos.
- No hay SDK de publicidad, analítica, atribución ni crash reporting
  remoto.
- No hay cuentas ni backend.
- El historial local (si se aprueba en F4) se guardará en el espacio
  privado de la app y dispondrá de control de borrado.
- La temperatura mostrada es la lectura del sensor de batería que
  Android informa al sistema; no se usa para diagnósticos.

## Cambios futuros

Cualquier función que requiera red o un permiso adicional será opt-in,
estará justificada y requerirá aprobación explícita del usuario antes de
implementarse. Este documento se actualizará en ese momento.
