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
- 10 widgets (incl. Panel Fluido), historial con datos reales, ETA honesta («—» sin dato), estadísticas locales
- **Fondos AMOLED**: 16 fondos de negro puro (8 conceptos de 1440×3200 — Noir, Blackwater, Eclipse, Obsidian, Auric, Pulse, Sapphire y Monogram — × ediciones vectorial y Studio) aplicables desde la app — inicio, pantalla de bloqueo o ambas
- **Instalador del reloj sin PC** (ADB embebido por red local): **un solo toque** con IP recordada, pareo + instalación + permisos de alerta automáticos — APK de solo **11,9 MB**

## ⌚ Wear OS (54 esferas en 9 colecciones)
- **Premium** · **Reserve** · **Atelier** · **Fusion** · **Real Dark** — 30 esferas al píxel
- **Real Fluid** (animadas): Aqua Vault, Blackwater, Mercury, Vortex, Prism, Tidal — cámara de fluido con nivel real, cáusticas, burbujas y barrido de carga
- **Mechanical Series** (animadas): Turbine, Piston, Gyro, Gearflow, Reactor, Helix — mecanismos de relojería industrial en movimiento (30 fps)
- **Kinetic Signature** (animadas): Eclipse, Ferro, Ripple, Iris, Flux, Gravity
- **TENSIO Finest** (animadas): Sovereign, Noir, Sapphire, Platine, Opaline, Grand Reserve
- **Smart Alerts** (6 avisos: Umbral · Crítica · Temperatura · Completa · Conectado · Desconectada) y **Signature Alerts** (8 diseños premium: Cargando · Objetivo alcanzado · Crítica · Temperatura · Interrumpida · Desconectado · Reloj bajo · Carga completa) — eliges el paquete desde el móvil
- **La pantalla se enciende sola al alertar** (full-screen intent, como un despertador) + eventos de batería baja del reloj (20 %/10 %) y «última lectura» si el móvil se desconecta
- Modo AOD, hápticos por evento, datos por Data Layer local (Bluetooth/Wi-Fi)

## 🌐 Web
Galería completa (54 esferas + 10 animaciones), reproductor de voces Sarah/James, guía de instalación con consejo de red y descargas con SHA-256.

## 📦 Descarga
| Dispositivo | Archivo | Tamaño |
|---|---|---|
| 📱 Android 8.0+ | [TENSIO-v2.3.apk](https://github.com/erickemj-ctrl/tensio-battery-monitor/releases/latest) | 11,9 MB |
| ⌚ Wear OS 3+ | [TENSIO-Wear-v2.3.apk](https://github.com/erickemj-ctrl/tensio-battery-monitor/releases/latest) | 4,2 MB |

APK firmados con SHA-256 publicado. La app del reloj también se instala desde la app móvil con «Parear e instalar en el reloj ⌚» (sin PC, con IP recordada y permisos automáticos).

## 🛠️ Desarrollo
- Kotlin + Canvas propio (watch faces y animaciones), sin dependencias de red
- Tests unitarios en verde (38) · herramientas QA de render (alertas y esferas)
- Firma de release local (`keystore/`, fuera de git) · builds `sideload` (web/GitHub) y `play` (futuro bundle)
