# TENSIO Battery Monitor — Tu energía bajo control

[![Web](https://img.shields.io/badge/Web-TENSIO%20Oficial-e79b77?style=flat-square)](https://erickemj-ctrl.github.io/tensio-battery-monitor/)
[![Descargar APK](https://img.shields.io/badge/Descargar-APK%20v2.3-ff6b00?style=flat-square)](https://github.com/erickemj-ctrl/tensio-battery-monitor/releases/latest)
[![Descargas](https://img.shields.io/github/downloads/erickemj-ctrl/tensio-battery-monitor/total?style=flat-square&label=Descargas&color=42d66b)](https://github.com/erickemj-ctrl/tensio-battery-monitor/releases)
[![Ko-fi](https://img.shields.io/badge/Ko--fi-Support%20Us-29b6d8?style=flat-square)](https://ko-fi.com/emjapps)
[![Tests](https://img.shields.io/badge/Tests-38%20en%20verde-42d66b?style=flat-square)](docs/informes)
[![License](https://img.shields.io/badge/License-Apache%202.0-282d30?style=flat-square)](LICENSE)

**Web oficial:** https://erickemj-ctrl.github.io/tensio-battery-monitor/ · **Feedback:** https://t.me/+aqNAxPRv4L0wZWIx · **Apoya:** https://ko-fi.com/emjapps

App premium de batería para Android + Wear OS: alertas inteligentes, widgets, voces asistentes y un lenguaje visual impecable — **sin cuentas, sin rastreo, sin servidores** (los datos viajan solo entre tu móvil y tu reloj).

## 📱 App móvil
- **Alertas inteligentes** con popup a pantalla completa, 4 modos de visualización (incl. «solo con la pantalla apagada») y **animación de carga estilo Xiaomi** con **10 estilos animados** (Fluido · Anillo · Aurora · Batería · Metal · Neón · Obsidiana · Hidro · Prisma · Eclipse)
- **Voces asistentes** Sarah/James en ES/EN (63 frases reales del TENSIO_VOICE_KIT) + **4 estilos de sonido** (Clásico/Alerta/Futurista/Suave) y vibración diferenciada por evento
- 9 widgets, historial con datos reales, ETA honesta («—» sin dato), estadísticas locales
- **Instalador del reloj sin PC** (ADB embebido por red local) — APK de solo **11,9 MB**

## ⌚ Wear OS (36 esferas en 6 colecciones)
- **Reserve** · **Atelier** · **Real Dark** · **Fusion** — 24 esferas al píxel
- **Real Fluid** (animadas): Aqua Vault, Blackwater, Mercury, Vortex, Prism, Tidal — cámara de fluido con nivel real, cáusticas, burbujas y barrido de carga
- **Mechanical Series** (animadas): Turbine, Piston, Gyro, Gearflow, Reactor, Helix — mecanismos de relojería industrial en movimiento (30 fps)
- **Smart Alerts**: 6 avisos diseñados a medida (Umbral · Crítica · Temperatura · Completa · Conectado · Desconectada) con hápticos por evento
- Modo AOD, alertas nativas con vibración, datos por Data Layer local (Bluetooth/Wi-Fi)

## 🌐 Web
Galería completa (36 esferas + 10 animaciones), reproductor de voces Sarah/James, guía de instalación con consejo de red y descargas con SHA-256.

## 📦 Descarga
| Dispositivo | Archivo | Tamaño |
|---|---|---|
| 📱 Android 8.0+ | [TENSIO-v2.3.apk](https://github.com/erickemj-ctrl/tensio-battery-monitor/releases/latest) | 11,9 MB |
| ⌚ Wear OS 3+ | [TENSIO-Wear-v2.3.apk](https://github.com/erickemj-ctrl/tensio-battery-monitor/releases/latest) | 4,2 MB |

APK firmados con SHA-256 publicado. La app del reloj también se instala desde la app móvil con «Instalar en el reloj ⌚» (sin PC).

## 🛠️ Desarrollo
- Kotlin + Canvas propio (watch faces y animaciones), sin dependencias de red
- Tests unitarios en verde (38) · herramientas QA de render (alertas y esferas)
- Firma de release local (`keystore/`, fuera de git) · builds `sideload` (web/GitHub) y `play` (futuro bundle)
