// TENSIO Wear — infraestructura común de las 6 esferas «Reserve Edition»
// Paleta, mapa semántico, monograma TT y datos compartidos del móvil
// (Data Layer local, sin Internet). Geometría de referencia: lienzo 450×450.
package com.emjapps.tensio.wear

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Rect
import android.graphics.Typeface
import android.os.BatteryManager
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

/** Datos compartidos: una sola conexión al Data Layer para todas las esferas. */
object FaceData {

    val phone: PhoneBatteryRepository.PhoneBattery?
        get() = repository?.latest

    /** Momento del último dato del móvil recibido (0 = nunca). */
    @Volatile
    var lastPhoneDataMs: Long = 0L

    /** El dato del móvil caduca a los 5 min (como el evento STALE). */
    const val STALE_MS = 5 * 60 * 1000L

    /** true si el dato del móvil está caducado (reloj desconectado). */
    fun phoneStale(): Boolean {
        val t = lastPhoneDataMs
        return t == 0L || System.currentTimeMillis() - t > STALE_MS
    }

    /** Carga solo con dato vivo: si está caducado, nunca «cargando». */
    fun phoneCharging(): Boolean = phone?.charging == true && !phoneStale()

    /** Paquete de notificaciones elegido en el móvil. */
    val alertStyle: String
        get() = phone?.alertStyle ?: "classic"

    private var repository: PhoneBatteryRepository? = null
    private val callbacks = mutableSetOf<() -> Unit>()

    @Synchronized
    fun attach(context: Context, onUpdated: () -> Unit) {
        FaceStyle.initTypeface(context)
        callbacks.add(onUpdated)
        if (repository == null) {
            repository = PhoneBatteryRepository(context.applicationContext) {
                val list: List<() -> Unit>
                synchronized(this) { list = callbacks.toList() }
                list.forEach { it() }
            }.also { it.start() }
        }
    }

    @Synchronized
    fun detach(onUpdated: () -> Unit) {
        callbacks.remove(onUpdated)
    }

    fun refresh() {
        // phone se lee siempre desde el repositorio (getter)
    }

    fun watchBattery(context: Context): Int = try {
        val bm = context.getSystemService(BatteryManager::class.java)
        bm?.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY) ?: -1
    } catch (e: Exception) {
        -1
    }

    fun watchValue(context: Context): String {
        val v = watchBattery(context)
        return if (v in 0..100) "$v%" else "—"
    }

    fun phoneValue(): Pair<String, Int> {
        val p = phone
        val level = p?.level ?: -1
        return if (level in 0..100) "$level%" to level else "—" to -1
    }

    fun tempValue(): String {
        val t = phone?.tempTenths ?: -1
        return if (t in -1000..2000 && t != -1) String.format(Locale.US, "%.1f°C", t / 10f) else "—"
    }
}

/** Identidad visual común (kit TENSIO). */
object FaceStyle {

    /** Manrope del kit (OFL). Si no carga, sans del sistema. */
    private var kitType: Typeface? = null

    fun initTypeface(context: Context) {
        if (kitType == null) {
            kitType = runCatching {
                Typeface.createFromAsset(context.assets, "fonts/Manrope.ttf")
            }.getOrNull()
        }
    }

    val TYPE: Typeface
        get() = kitType ?: Typeface.create("sans-serif", Typeface.NORMAL)

    val BLACK = Color.BLACK
    val TRACK = Color.rgb(0x28, 0x2D, 0x30)
    val PANEL = Color.rgb(0x12, 0x16, 0x1A)
    val PANEL2 = Color.rgb(0x19, 0x1D, 0x20)
    val WHITE = Color.WHITE
    val MUTED = Color.rgb(0x9A, 0xA3, 0xAA)
    val CHAMPAGNE = Color.rgb(0xF2, 0xCA, 0x81)
    val CORAL = Color.rgb(0xFF, 0x5C, 0x68)
    val AMBER = Color.rgb(0xFF, 0xB5, 0x47)
    val ORANGE = Color.rgb(0xFF, 0x6B, 0x00)
    val CYAN = Color.rgb(0x29, 0xB6, 0xD8)
    val UMBRAL = Color.rgb(0x85, 0xD9, 0x9A)
    val GREEN = Color.rgb(0x42, 0xD6, 0x6B)

    /** Mapa semántico del kit. level < 0 → muted. */
    fun semantic(level: Int): Int = when {
        level < 0 -> MUTED
        level <= 10 -> CORAL
        level <= 20 -> AMBER
        level <= 60 -> ORANGE
        level <= 80 -> CYAN
        level < 100 -> UMBRAL
        else -> GREEN
    }

    /** Color del anillo/fill: verde cuando está cargando (ficha del kit). */
    fun fillColor(level: Int, charging: Boolean): Int =
        if (charging) GREEN else semantic(level)

    /** Fecha local: «24 DIC» (ES) / «DEC 24» (EN). */
    fun dateText(zdt: ZonedDateTime): String {
        val loc = Locale.getDefault()
        val fmt = DateTimeFormatter.ofPattern(if (loc.language == "es") "d MMM" else "MMM d", loc)
        return fmt.format(zdt).uppercase(loc)
    }

    /** Monograma angular «TT» del kit (variante champagne). */
    fun drawMonogram(canvas: Canvas, x: Float, y: Float, size: Float, paint: Paint) {
        paint.color = CHAMPAGNE
        val p = Path()
        // T izquierda (con corte diagonal en la barra)
        p.moveTo(x, y)
        p.lineTo(x + size * 0.55f, y)
        p.lineTo(x + size * 0.42f, y + size * 0.22f)
        p.lineTo(x + size * 0.32f, y + size * 0.22f)
        p.lineTo(x + size * 0.32f, y + size)
        p.lineTo(x + size * 0.14f, y + size)
        p.lineTo(x + size * 0.14f, y + size * 0.22f)
        p.lineTo(x, y + size * 0.22f)
        p.close()
        // T derecha, ligeramente desplazada y más corta
        p.moveTo(x + size * 0.52f, y + size * 0.10f)
        p.lineTo(x + size, y + size * 0.10f)
        p.lineTo(x + size * 0.88f, y + size * 0.31f)
        p.lineTo(x + size * 0.80f, y + size * 0.31f)
        p.lineTo(x + size * 0.80f, y + size)
        p.lineTo(x + size * 0.63f, y + size)
        p.lineTo(x + size * 0.63f, y + size * 0.31f)
        p.lineTo(x + size * 0.52f, y + size * 0.31f)
        p.close()
        canvas.drawPath(p, paint)
    }

    /** Pintura de texto estándar (centrada). */
    fun textPaint(size: Float, color: Int, tracking: Float = 0f, align: Paint.Align = Paint.Align.CENTER): Paint =
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = TYPE
            textSize = size
            this.color = color
            letterSpacing = tracking
            textAlign = align
        }

    /** Pintura de trazo. */
    fun strokePaint(width: Float, color: Int, cap: Paint.Cap = Paint.Cap.BUTT, alpha: Int = 255): Paint =
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = width
            this.color = color
            this.alpha = alpha
            strokeCap = cap
        }

    /** Pintura de relleno. */
    fun fillPaint(color: Int, alpha: Int = 255): Paint =
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL
            this.color = color
            this.alpha = alpha
        }

    /** Utilidad de escala desde el lienzo de referencia 450×450. */
    class Ctx(val canvas: Canvas, val bounds: Rect, val zdt: ZonedDateTime) {
        val s: Float = minOf(bounds.width(), bounds.height()).toFloat()
        val f: Float = s / 450f
        val cx: Float = bounds.exactCenterX()
        val cy: Float = bounds.exactCenterY()
        fun px(v: Float): Float = v * f
        /** Convierte coordenadas del lienzo 450 (centro 225) a píxeles. */
        fun X(v: Float): Float = cx + (v - 225f) * f
        fun Y(v: Float): Float = cy + (v - 225f) * f
    }
}
