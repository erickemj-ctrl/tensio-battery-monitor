// TENSIO Battery Monitor — MainActivity (home «Inicio»)
//
// Pantalla principal según el mockup de la línea de diseño TENSIO:
// cabecera con símbolo, pill de estado, gauge circular con porcentaje
// real, ETA honesta (estimación con ritmo observado), tarjetas de
// temperatura/voltaje, próximo aviso, sesión actual y barra de5
// pestañas.
//
// Todo el dato proviene de Android (ACTION_BATTERY_CHANGED) y de
// preferencias locales; sin red, sin cuentas, sin telemetría.
package com.emjapps.tensio

import android.Manifest
import android.app.Activity
import android.app.ActivityManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.os.BatteryManager
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.core.content.ContextCompat
import java.util.Locale

class MainActivity : Activity() {

    // Estado real más reciente (lo aporta el broadcast del sistema)
    private var lastPercent = -1
    private var lastPlugged = 0
    private var lastChargingState: Boolean? = null
    private var lastStatus = BatteryManager.BATTERY_STATUS_UNKNOWN
    private var lastTempTenths = -1

    private lateinit var ringGauge: RingGaugeView
    private lateinit var gaugeBolt: ImageView
    private lateinit var tvGaugeLabel: TextView
    private lateinit var tvGaugePercent: TextView
    private lateinit var pillDot: View
    private lateinit var pillText: TextView
    private lateinit var tvSource: TextView
    private lateinit var tvEta: TextView
    private lateinit var tvEtaHint: TextView
    private lateinit var tvTempValue: TextView
    private lateinit var tvVoltageValue: TextView
    private lateinit var tvNextAlert: TextView
    private lateinit var cardSession: View
    private lateinit var tvSessionLabel: TextView
    private lateinit var tvSessionValue: TextView
    private lateinit var tvPermWarning: TextView
    private lateinit var btnPerm: TextView
    // Variante «Batería» del home
    private lateinit var variantRing: View
    private lateinit var variantBattery: View
    private lateinit var capsuleGauge: CapsuleGaugeView
    private lateinit var circleGauge: FluidCircleView
    private lateinit var heroOverlay: View
    private lateinit var pillDotB: View
    private lateinit var pillTextB: TextView
    private lateinit var heroPercent: TextView
    private lateinit var sourceConnectedB: TextView
    private lateinit var batteryViewB: BatteryView
    private lateinit var batteryPercentB: TextView
    private lateinit var tempValueB: TextView
    private lateinit var currentValueB: TextView
    private lateinit var voltageValueB: TextView
    private lateinit var sourceValueB: TextView
    private lateinit var sourceSubB: TextView
    private lateinit var etaCardB: View
    private lateinit var etaLabelB: TextView
    private lateinit var etaValueB: TextView

    private val handler = Handler(Looper.getMainLooper())
    // La ETA y la sesión se expresan en minutos: basta refrescar cada30 s
    private val ticker = object : Runnable {
        override fun run() {
            refreshDynamic()
            handler.postDelayed(this, TICK_MS)
        }
    }

    private val batteryReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            if (intent.action == Intent.ACTION_BATTERY_CHANGED) render(intent)
        }
    }

    // F3: idioma propio de la app (ES/EN) sin tocar el sistema
    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(LocaleHelper.apply(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Autorreparación: al abrir la app, el servicio de alertas
        // debe estar vivo (p. ej. tras actualizar la APK o si MIUI lo
        // mató). Es idempotente si ya corre.
        BatteryMonitorService.start(this)

        ringGauge = findViewById(R.id.ring_gauge)
        gaugeBolt = findViewById(R.id.gauge_bolt)
        tvGaugeLabel = findViewById(R.id.tv_gauge_label)
        tvGaugePercent = findViewById(R.id.tv_gauge_percent)
        pillDot = findViewById(R.id.pill_dot)
        pillText = findViewById(R.id.tv_pill_text)
        tvSource = findViewById(R.id.tv_source)
        tvEta = findViewById(R.id.tv_eta)
        tvEtaHint = findViewById(R.id.tv_eta_hint)
        tvTempValue = findViewById(R.id.tv_temp_value)
        tvVoltageValue = findViewById(R.id.tv_voltage_value)
        tvNextAlert = findViewById(R.id.tv_next_alert)
        cardSession = findViewById(R.id.card_session)
        tvSessionLabel = findViewById(R.id.tv_session_label)
        tvSessionValue = findViewById(R.id.tv_session_value)
        tvPermWarning = findViewById(R.id.tv_perm_warning)
        btnPerm = findViewById(R.id.btn_perm)

        // Variante «Batería»
        variantRing = findViewById(R.id.variant_ring)
        variantBattery = findViewById(R.id.variant_battery)
        capsuleGauge = findViewById(R.id.capsule_gauge)
        circleGauge = findViewById(R.id.circle_gauge)
        heroOverlay = findViewById(R.id.hero_overlay)
        pillDotB = findViewById(R.id.pill_dot_b)
        pillTextB = findViewById(R.id.tv_pill_text_b)
        heroPercent = findViewById(R.id.tv_hero_percent)
        sourceConnectedB = findViewById(R.id.tv_source_connected_b)
        batteryViewB = findViewById(R.id.battery_view)
        batteryPercentB = findViewById(R.id.tv_battery_percent_b)
        tempValueB = findViewById(R.id.tv_temp_value_b)
        currentValueB = findViewById(R.id.tv_current_value_b)
        voltageValueB = findViewById(R.id.tv_voltage_value_b)
        sourceValueB = findViewById(R.id.tv_source_value_b)
        sourceSubB = findViewById(R.id.tv_source_sub_b)
        etaCardB = findViewById(R.id.eta_card_b)
        etaLabelB = findViewById(R.id.tv_eta_label_b)
        etaValueB = findViewById(R.id.tv_eta_value_b)
        applyHomeStyle()
        // ‹ de la variante Batería: vuelve a la variante Anillo
        findViewById<View>(R.id.btn_back_variant).setOnClickListener {
            Prefs.get(this).edit().putString(Prefs.HOME_STYLE, "ring").apply()
            applyHomeStyle()
        }

        // F2: canales + servicio en primer plano (alertas con la app cerrada)
        NotificationHelper.ensureChannels(this)
        BatteryMonitorService.start(this)

        // F3: permiso de notificaciones (solo Android 13+)
        if (Build.VERSION.SDK_INT >= 33 &&
            checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED
        ) {
            requestPermissions(
                arrayOf(Manifest.permission.POST_NOTIFICATIONS),
                REQ_POST_NOTIFICATIONS
            )
        }
        btnPerm.setOnClickListener { onPermissionClick() }

        // Cabecera: ajustes
        findViewById<View>(R.id.btn_header_settings).setOnClickListener {
            startActivity(Intent(this, SettingsActivity::class.java))
        }

        // Próximo aviso → pestaña Alertas
        findViewById<View>(R.id.card_next_alert).setOnClickListener {
            startActivity(Intent(this, AlertsActivity::class.java))
        }
        // «Ver detalle» → Historial (ya existe)
        findViewById<View>(R.id.btn_session_detail).setOnClickListener {
            startActivity(Intent(this, HistoryActivity::class.java))
        }
        // Batería (ambas variantes) → Charging Screen
        // (RingGaugeView consume los toques: el click va en la vista)
        ringGauge.setOnClickListener {
            startActivity(Intent(this, ChargingActivity::class.java))
        }
        findViewById<View>(R.id.hero_ring).setOnClickListener {
            startActivity(Intent(this, ChargingActivity::class.java))
        }
        findViewById<View>(R.id.battery_view).setOnClickListener {
            startActivity(Intent(this, ChargingActivity::class.java))
        }
        // Campanas de la escala de alertas → pestaña Alertas
        ringGauge.onBellClick = { startActivity(Intent(this, AlertsActivity::class.java)) }
        batteryViewB.onBellClick = { startActivity(Intent(this, AlertsActivity::class.java)) }
        // Tarjetas de temperatura → pantalla Temperatura
        findViewById<View>(R.id.card_temp).setOnClickListener {
            startActivity(Intent(this, TemperatureActivity::class.java))
        }
        findViewById<View>(R.id.card_temp_b).setOnClickListener {
            startActivity(Intent(this, TemperatureActivity::class.java))
        }

        BottomNav.bind(this, R.id.nav_home)
    }

    override fun onStart() {
        super.onStart()
        // Registro en vivo del estado + valor inicial (sticky)
        val sticky = ContextCompat.registerReceiver(
            this, batteryReceiver,
            IntentFilter(Intent.ACTION_BATTERY_CHANGED),
            ContextCompat.RECEIVER_NOT_EXPORTED
        )
        sticky?.let { render(it) }
        handler.postDelayed(ticker, TICK_MS)
    }

    override fun onStop() {
        super.onStop()
        unregisterReceiver(batteryReceiver)
        handler.removeCallbacks(ticker)
    }

    override fun onResume() {
        super.onResume()
        // Idioma propio: si cambió en ajustes, recrear (sin bucle)
        if (LocaleHelper.code(this) != resources.configuration.locales[0].language) {
            recreate()
            return
        }
        refreshPermissionUi()
        applyHomeStyle()
        applyWidgetStyles()
        refreshDynamic()
    }

    /** Estilos animados del anillo y la batería (Configuración). */
    private fun applyWidgetStyles() {
        val p = Prefs.get(this)
        val ringStyle = p.getString(Prefs.RING_STYLE, "classic") ?: "classic"
        ringGauge.setStyle(ringStyle)
        batteryViewB.setStyle(p.getString(Prefs.BATTERY_STYLE, "classic") ?: "classic")

        // Con fluido en el anillo, el rayo y la etiqueta necesitan
        // contraste sobre el líquido: blancos con sombra sutil
        if (ringStyle == "fluid") {
            gaugeBolt.imageTintList =
                android.content.res.ColorStateList.valueOf(android.graphics.Color.WHITE)
            tvGaugeLabel.setTextColor(android.graphics.Color.WHITE)
            tvGaugeLabel.setShadowLayer(8f, 0f, 2f, 0xB0000000.toInt())
        } else {
            gaugeBolt.imageTintList =
                android.content.res.ColorStateList.valueOf(getColor(R.color.battery_fill_secondary))
            tvGaugeLabel.setTextColor(getColor(R.color.battery_text_muted))
            tvGaugeLabel.setShadowLayer(0f, 0f, 0f, 0)
        }
    }

    // ---------- Estado de batería → pantalla ----------

    private fun render(intent: Intent) {
        val level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
        val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, -1)
        val percent = if (level >= 0 && scale > 0) (level * 100) / scale else -1

        lastPercent = percent
        lastStatus = intent.getIntExtra(
            BatteryManager.EXTRA_STATUS, BatteryManager.BATTERY_STATUS_UNKNOWN
        )
        lastPlugged = intent.getIntExtra(BatteryManager.EXTRA_PLUGGED, 0)
        lastTempTenths = intent.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, -1)

        // Sesión/ETA: mismo registro idempotente que el servicio (si el
        // servicio ya lo hizo, esta llamada no hace nada) — así la
        // tarjeta de sesión aparece desde el primer render.
        SessionTracker.onBattery(
            this,
            BatterySnapshot(percent, lastStatus, lastPlugged, lastTempTenths)
        )

        val charging = lastPlugged != 0
        val full = lastStatus == BatteryManager.BATTERY_STATUS_FULL || percent == 100

        // Gauge circular con el nivel real (color semántico por estado)
        ringGauge.setLevel(percent, charging, full)
        capsuleGauge.setLevel(percent, charging, full)
        circleGauge.setLevel(percent, charging, full)
        tvGaugePercent.text = if (percent >= 0) "$percent%" else "—"
        gaugeBolt.visibility = if (charging && !full) View.VISIBLE else View.GONE
        ringGauge.contentDescription = when {
            percent < 0 -> getString(R.string.cd_battery_idle, "—")
            full -> getString(R.string.cd_battery_full, percent.toString())
            charging -> getString(R.string.cd_battery_charging, percent.toString())
            else -> getString(R.string.cd_battery_idle, percent.toString())
        }

        // Variante «Batería»: batería vertical + etiquetas del hero
        batteryViewB.setLevel(percent, charging, full)
        batteryViewB.contentDescription = ringGauge.contentDescription
        capsuleGauge.contentDescription = ringGauge.contentDescription
        circleGauge.contentDescription = ringGauge.contentDescription
        heroPercent.text = tvGaugePercent.text
        batteryPercentB.text = tvGaugePercent.text

        // Pill de estado (semántico: cian cargando, verde completa,
        // gris «Descargando» al quitar la fuente — la fuente conectada
        // es la señal fiable; el status del sistema puede mentir)
        val (pillLabel, pillColor) = when {
            full -> getString(R.string.status_full) to getColor(R.color.battery_full)
            charging -> getString(R.string.status_charging) to getColor(R.color.battery_fill_secondary)
            percent < 0 -> getString(R.string.status_unknown) to getColor(R.color.battery_text_muted)
            else -> getString(R.string.status_discharging) to getColor(R.color.battery_text_muted)
        }
        applyPill(pillDot, pillText, pillLabel, pillColor)
        applyPill(pillDotB, pillTextB, pillLabel, pillColor)

        // Animación al conectar/desconectar: pulso del pill (ambas variantes)
        if (lastChargingState != charging) {
            lastChargingState = charging
            pulsePill(pillText)
            pulsePill(pillTextB)
        }

        // Fuente de alimentación (variante Anillo + hero de Batería)
        tvSource.text = pluggedLabel(lastPlugged)
        if (lastPlugged != 0) {
            sourceConnectedB.text = getString(R.string.source_connected, shortSource(lastPlugged))
            sourceConnectedB.setTextColor(getColor(R.color.battery_fill_secondary))
        } else {
            sourceConnectedB.text = getString(R.string.source_none)
            sourceConnectedB.setTextColor(getColor(R.color.battery_text_muted))
        }

        // Tarjetas de datos (las dos variantes)
        val tempText = if (lastTempTenths > 0) {
            String.format(Locale.getDefault(), "%.1f°", lastTempTenths / 10.0)
        } else "—"
        tvTempValue.text = tempText
        tempValueB.text = tempText

        val voltageMv = intent.getIntExtra(BatteryManager.EXTRA_VOLTAGE, -1)
        val voltageText = if (voltageMv > 0) {
            String.format(Locale.getDefault(), "%.1f V", voltageMv / 1000.0)
        } else "—"
        tvVoltageValue.text = voltageText
        voltageValueB.text = voltageText

        // Variante «Batería»: fuente y corriente instantánea
        sourceValueB.text = shortSource(lastPlugged)
        sourceSubB.visibility = if (lastPlugged != 0) View.VISIBLE else View.GONE
        val microAmps = getSystemService(BatteryManager::class.java)
            ?.getLongProperty(BatteryManager.BATTERY_PROPERTY_CURRENT_NOW) ?: 0L
        currentValueB.text = if (microAmps != 0L && microAmps != Long.MIN_VALUE) {
            String.format(Locale.getDefault(), "%.1f A", Math.abs(microAmps) / 1_000_000.0)
        } else "—"

        refreshDynamic()
    }

    private fun applyPill(dot: View, text: TextView, label: String, color: Int) {
        text.text = label
        text.setTextColor(color)
        // mutate(): sin él, el tinte se comparte con TODAS las vistas
        // que usen bg_dot (p. ej. el pill se ponía verde)
        dot.background.mutate().setTint(color)
    }

    /** Pulso sutil del pill al conectar/desconectar el cargador. */
    private fun pulsePill(view: View) {
        view.animate()
            .scaleX(0.85f).scaleY(0.85f).alpha(0.5f)
            .setDuration(110)
            .withEndAction {
                view.animate()
                    .scaleX(1f).scaleY(1f).alpha(1f)
                    .setDuration(220)
                    .start()
            }
            .start()
    }

    /** ETA, próximo aviso y sesión (dependen de preferencias + estado). */
    private fun refreshDynamic() {
        val p = Prefs.get(this)

        // --- ETA honesta: solo con ritmo observable ---
        val charging = lastPlugged != 0
        val enabled: (Int) -> Boolean = { lvl ->
            p.getBoolean(Prefs.levelKey(lvl), lvl in Prefs.DEFAULT_LEVELS)
        }
        val nextLevel = SessionTracker.nextLevel(lastPercent, charging, enabled)

        // Escala de alertas en las dos variantes del home
        val enabledLevels = (10..100 step 10).filter(enabled)
        ringGauge.setAlertMarks(enabledLevels, nextLevel)
        batteryViewB.setAlertMarks(enabledLevels, nextLevel)
        val etaTarget = nextLevel ?: 100
        val etaMin = if (charging && lastPercent in 0..99) {
            SessionTracker.computeEtaMinutes(
                SessionTracker.etaSamples(this), etaTarget, System.currentTimeMillis()
            )
        } else null
        if (etaMin != null) {
            tvEta.text = getString(R.string.home_eta, etaMin, etaTarget)
            tvEta.visibility = View.VISIBLE
            tvEtaHint.visibility = View.VISIBLE
            // Tarjeta de la variante «Batería»
            etaCardB.visibility = View.VISIBLE
            etaLabelB.text = getString(R.string.eta_card_label, etaTarget)
            etaValueB.text = getString(R.string.eta_minutes, etaMin)
        } else {
            tvEta.visibility = View.GONE
            tvEtaHint.visibility = View.GONE
            etaCardB.visibility = View.GONE
        }

        // --- Próximo aviso (nivel activado más cercano en la dirección) ---
        tvNextAlert.text = nextLevel?.let { getString(R.string.next_alert_value, it) }
            ?: getString(R.string.next_alert_none)

        // --- Sesión actual (o la última cerrada) ---
        val session = SessionTracker.currentSession(this, lastPercent)
        if (session == null) {
            cardSession.visibility = View.GONE
        } else {
            cardSession.visibility = View.VISIBLE
            tvSessionLabel.setText(
                if (session.active) R.string.session_label else R.string.session_last_label
            )
            tvSessionValue.text =
                getString(R.string.session_value, session.minutes, session.points)
        }
    }

    private fun pluggedLabel(plugged: Int): String = when {
        plugged == 0 -> getString(R.string.plugged_none)
        plugged and BatteryManager.BATTERY_PLUGGED_AC != 0 -> getString(R.string.plugged_ac)
        plugged and BatteryManager.BATTERY_PLUGGED_USB != 0 -> getString(R.string.plugged_usb)
        plugged and BatteryManager.BATTERY_PLUGGED_WIRELESS != 0 -> getString(R.string.plugged_wireless)
        else -> getString(R.string.plugged_dock)
    }

    /** Nombre corto de la fuente (variante «Batería»: USB, AC…). */
    private fun shortSource(plugged: Int): String = when {
        plugged == 0 -> getString(R.string.source_none)
        plugged and BatteryManager.BATTERY_PLUGGED_AC != 0 -> getString(R.string.source_ac)
        plugged and BatteryManager.BATTERY_PLUGGED_USB != 0 -> getString(R.string.source_usb)
        plugged and BatteryManager.BATTERY_PLUGGED_WIRELESS != 0 -> getString(R.string.source_wireless)
        else -> getString(R.string.source_dock)
    }

    /** Aplica el estilo de home elegido en Ajustes (4 indicadores). */
    private fun applyHomeStyle() {
        val style = Prefs.get(this).getString(Prefs.HOME_STYLE, "ring") ?: "ring"
        val batteryStyle = style == "battery"
        variantRing.visibility = if (batteryStyle) View.GONE else View.VISIBLE
        variantBattery.visibility = if (batteryStyle) View.VISIBLE else View.GONE

        // Indicador del hero: Anillo / Cápsula / Círculo (variante no-batería)
        ringGauge.visibility = if (style == "ring") View.VISIBLE else View.GONE
        heroOverlay.visibility = if (style == "ring") View.VISIBLE else View.GONE
        capsuleGauge.visibility = if (style == "capsule") View.VISIBLE else View.GONE
        circleGauge.visibility = if (style == "circle") View.VISIBLE else View.GONE
    }

    // ---------- Permiso de notificaciones (Android 13+) ----------

    private fun refreshPermissionUi() {
        val notifNeeded = Build.VERSION.SDK_INT >= 33 &&
            checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED
        val serviceDown = !notifNeeded && !isServiceRunning()
        val overlayNeeded = !notifNeeded && !serviceDown && !Settings.canDrawOverlays(this)

        val show = notifNeeded || serviceDown || overlayNeeded
        tvPermWarning.visibility = if (show) View.VISIBLE else View.GONE
        btnPerm.visibility = if (show) View.VISIBLE else View.GONE
        when {
            notifNeeded -> {
                val asked = Prefs.get(this).getBoolean(Prefs.NOTIF_ASKED, false)
                btnPerm.setText(if (asked) R.string.perm_open_settings else R.string.perm_allow)
            }
            serviceDown -> {
                tvPermWarning.setText(R.string.service_warning)
                btnPerm.setText(R.string.service_restart)
            }
            overlayNeeded -> {
                tvPermWarning.setText(R.string.popup_permission)
                btnPerm.setText(R.string.popup_grant)
            }
        }
    }

    /** ¿Está vivo el servicio de alertas? (tras reinicio MIUI puede no). */
    private fun isServiceRunning(): Boolean {
        val am = getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        @Suppress("DEPRECATION")
        return am.getRunningServices(Int.MAX_VALUE)
            .any { it.service.className == BatteryMonitorService::class.java.name }
    }

    private fun onPermissionClick() {
        val store = PrefsStore(Prefs.get(this))
        val notifNeeded = Build.VERSION.SDK_INT >= 33 &&
            checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED
        when {
            notifNeeded -> {
                if (!store.getBool(Prefs.NOTIF_ASKED, false)) {
                    requestPermissions(
                        arrayOf(Manifest.permission.POST_NOTIFICATIONS),
                        REQ_POST_NOTIFICATIONS
                    )
                } else {
                    startActivity(
                        Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                            .putExtra(Settings.EXTRA_APP_PACKAGE, packageName)
                    )
                }
            }
            !isServiceRunning() -> {
                // Servicio detenido (p. ej. tras reinicio): reactivar
                ContextCompat.startForegroundService(
                    this, Intent(this, BatteryMonitorService::class.java)
                )
                tvPermWarning.postDelayed({ refreshPermissionUi() }, 800)
            }
            else -> {
                // Permiso de popup sobre otras apps
                startActivity(
                    Intent(
                        Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                        android.net.Uri.parse("package:$packageName")
                    )
                )
            }
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int, permissions: Array<out String>, grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == REQ_POST_NOTIFICATIONS) {
            PrefsStore(Prefs.get(this)).putBool(Prefs.NOTIF_ASKED, true)
            refreshPermissionUi()
        }
    }

    private companion object {
        const val REQ_POST_NOTIFICATIONS = 1001
        const val TICK_MS = 30_000L
    }
}
