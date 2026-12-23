# Privacidad — Aurora Charge

**Última revisión:** 2026-12-23 (F1)

## Texto para el usuario

> Aurora Charge consulta el estado de batería que Android proporciona al
> teléfono para mostrar información y generar las alertas que configures.
> Tus preferencias y, si activas el historial, tus registros permanecen en
> este dispositivo. La aplicación no necesita una cuenta ni conexión a
> Internet.

## Permisos

**F1: la aplicación no solicita ningún permiso.**

| Permiso | Presente | Motivo |
|---|---|---|
| `INTERNET` | ❌ No | El MVP funciona totalmente sin conexión. |
| `POST_NOTIFICATIONS` | ❌ No (todavía) | Se solicitará en F2, solo cuando existan alertas que mostrar, y siempre explicando el motivo antes de abrir Ajustes. |
| Ubicación, contactos, SMS, llamadas, archivos, accesibilidad | ❌ No | Ninguna función los necesita. |

Comprobación: `adb shell dumpsys package com.emjapps.auroracharge` no
lista permisos instalados ni solicitados en F1.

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
