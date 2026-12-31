package com.dudlatitat.nextchapter.ui.settings

import android.content.Context
import android.graphics.BitmapFactory
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.border
import com.dudlatitat.nextchapter.ui.components.GlassCard
import com.dudlatitat.nextchapter.ui.components.pressClick
import com.dudlatitat.nextchapter.ui.theme.MonoStyle
import com.dudlatitat.nextchapter.ui.theme.Radius
import com.dudlatitat.nextchapter.ui.theme.Space
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Place
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.dudlatitat.nextchapter.data.MapMath
import com.dudlatitat.nextchapter.data.Spot
import com.dudlatitat.nextchapter.notify.PlaceWatch
import com.dudlatitat.nextchapter.ui.theme.Night
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withContext
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import kotlin.math.floor
import kotlin.math.pow

/**
 * Set or edit Work / Home: search an address (or paste coordinates), then drag the map so the
 * pin sits on the exact spot (where you park), and save. The map is OpenStreetMap's tiles, drawn
 * by the app itself (no map library); search is OpenStreetMap's Nominatim. Both only go online
 * while this screen is open; noticing arrivals stays offline.
 */
@Composable
fun SpotPicker(title: String, initial: Spot?, onSave: (Spot) -> Unit, onClose: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var lat by remember { mutableDoubleStateOf(initial?.lat ?: 34.0522) }
    var lon by remember { mutableDoubleStateOf(initial?.lon ?: -118.2437) }
    var zoom by remember { mutableIntStateOf(if (initial != null) 17 else 11) }
    var label by remember { mutableStateOf(initial?.label ?: "") }
    var radius by remember { mutableIntStateOf(initial?.radius ?: com.dudlatitat.nextchapter.data.Places.DEFAULT_RADIUS) }
    var query by remember { mutableStateOf("") }
    val results = remember { mutableStateListOf<MapMath.Place>() }
    var searching by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf<String?>(null) }
    var locating by remember { mutableStateOf(false) }

    fun search() {
        val q = query.trim()
        if (q.isEmpty()) return
        MapMath.parseCoords(q)?.let { lat = it.lat; lon = it.lon; zoom = 17; label = ""; results.clear(); message = null; return }
        searching = true; message = null
        scope.launch {
            val found = withContext(Dispatchers.IO) { Nominatim.search(q) }
            searching = false
            results.clear()
            if (found == null) message = "Couldn't search right now (no internet?). You can still drag the map or paste coordinates."
            else if (found.isEmpty()) message = "Nothing found. Try adding the city, or paste coordinates."
            else if (found.size == 1) { lat = found[0].spot.lat; lon = found[0].spot.lon; zoom = 17; label = found[0].name }
            else results.addAll(found)
        }
    }

    Dialog(
        onDismissRequest = onClose,
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false),
    ) {
        BackHandler(onBack = onClose)
        Column(
            Modifier
                .fillMaxSize()
                .background(Night.ground1)
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
                .padding(horizontal = com.dudlatitat.nextchapter.ui.components.screenGutter())
                .padding(top = Space.xs, bottom = Space.m),
            verticalArrangement = Arrangement.spacedBy(Space.s),
        ) {
            com.dudlatitat.nextchapter.ui.components.SubHeader(title, onBack = onClose, handleBack = false)
            OutlinedTextField(
                query, { query = it.take(120) }, modifier = Modifier.fillMaxWidth(), singleLine = true,
                shape = RoundedCornerShape(Radius.md),
                label = { Text("Address, place or coordinates") },
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { search() }),
                trailingIcon = { TextButton(onClick = { search() }, enabled = !searching) { Text(if (searching) "…" else "Search", color = Night.coral) } },
            )
            message?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = Night.coral) }
            if (results.isNotEmpty()) GlassCard {
                results.take(4).forEach { p ->
                    Text(
                        "📍 ${p.name}", style = MaterialTheme.typography.bodyMedium, color = Night.ink,
                        modifier = Modifier.fillMaxWidth().clickable { lat = p.spot.lat; lon = p.spot.lon; zoom = 17; label = p.name; results.clear() }.padding(vertical = 8.dp),
                    )
                }
            }
            Box(
                Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(Radius.xl))
                    .border(1.dp, Night.outline.copy(alpha = 0.6f), RoundedCornerShape(Radius.xl)),
            ) {
                TileMap(lat, lon, zoom, radius, onMove = { a, b -> lat = a; lon = b }, onZoom = { zoom = it.coerceIn(MapMath.MIN_ZOOM, MapMath.MAX_ZOOM) })
                // Drawn location pin centered over the map.
                Icon(Icons.Rounded.LocationOn, "Selected spot", tint = Night.coral, modifier = Modifier.align(Alignment.Center).padding(bottom = 32.dp).size(42.dp))
                Column(Modifier.align(Alignment.TopEnd).padding(Space.s), verticalArrangement = Arrangement.spacedBy(Space.s)) {
                    MapIconButton(Icons.Rounded.Add, "Zoom in") { zoom = (zoom + 1).coerceAtMost(MapMath.MAX_ZOOM) }
                    IconButton(
                        onClick = { zoom = (zoom - 1).coerceAtLeast(MapMath.MIN_ZOOM) },
                        modifier = Modifier.size(46.dp).clip(CircleShape).background(Night.card.copy(alpha = 0.94f)).border(1.dp, Night.outline, CircleShape),
                    ) { Text("−", color = Night.ink, fontSize = 22.sp) }
                    MapIconButton(Icons.Rounded.Place, if (locating) "Locating" else "My location") {
                        locating = true
                        PlaceWatch.currentSpot(context) { s ->
                            locating = false
                            if (s != null) { lat = s.lat; lon = s.lon; zoom = 17; label = "" } else message = "Couldn't find you. Is Location on?"
                        }
                    }
                }
                Text(
                    "© OpenStreetMap contributors", fontSize = 11.sp, color = Color(0xFF222222),
                    modifier = Modifier.align(Alignment.BottomEnd).background(Color(0xDDFFFFFF)).padding(horizontal = 6.dp, vertical = 2.dp),
                )
            }

            // Sculpted bottom control deck safely padded above gesture bar
            GlassCard {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            if (label.isNotBlank()) label else "%.5f, %.5f".format(java.util.Locale.US, lat, lon),
                            style = MaterialTheme.typography.titleSmall,
                            color = Night.ink,
                            maxLines = 1,
                        )
                        Text("Drag map so pin sits where you park", style = MaterialTheme.typography.bodySmall, color = Night.muted)
                    }
                    Text(MapMath.radiusLabel(radius), style = MonoStyle.copy(fontSize = 12.sp), color = Night.coral)
                }
                Spacer(Modifier.height(Space.s))
                // Crisp radius preset pills (no clunky clipping slider)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(Space.xs)) {
                    listOf(50, 150, 300, 500).forEach { r ->
                        val active = radius == r
                        Box(
                            Modifier
                                .weight(1f)
                                .clip(CircleShape)
                                .background(if (active) Night.coral else Night.cardHigh)
                                .border(1.dp, if (active) Night.coral else Night.outline, CircleShape)
                                .pressClick { radius = r }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text("${r}m", style = MonoStyle.copy(fontSize = 12.sp), color = if (active) Color.White else Night.ink)
                        }
                    }
                }
                Spacer(Modifier.height(Space.m))
                com.dudlatitat.nextchapter.ui.components.PrimaryButton(
                    "Save spot",
                    onClick = { onSave(Spot(lat, MapMath.wrapLon(lon), label, radius)); onClose() },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

@Composable
private fun MapIconButton(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, onClick: () -> Unit) {
    IconButton(
        onClick = onClick,
        modifier = Modifier.size(46.dp).clip(CircleShape).background(Night.card.copy(alpha = 0.94f)).border(1.dp, Night.outline, CircleShape),
    ) { Icon(icon, label, tint = Night.ink) }
}

/** OpenStreetMap tiles around (lat, lon) at [zoom]; drag to pan, pinch to change zoom. */
@Composable
private fun TileMap(lat: Double, lon: Double, zoom: Int, radius: Int, onMove: (Double, Double) -> Unit, onZoom: (Int) -> Unit) {
    val context = LocalContext.current
    val tilePx = with(LocalDensity.current) { 128.dp.toPx() }
    val tiles = remember { mutableStateMapOf<String, ImageBitmap>() }
    var size by remember { mutableStateOf(IntSize.Zero) }
    val cx = MapMath.tileX(lon, zoom)
    val cy = MapMath.tileY(lat, zoom)
    val n = 2.0.pow(zoom).toInt()

    // Which tiles are on screen right now.
    val needed = remember(cx, cy, zoom, size, tilePx) {
        if (size == IntSize.Zero) emptyList() else {
            val x0 = floor(cx - size.width / 2.0 / tilePx).toInt(); val x1 = floor(cx + size.width / 2.0 / tilePx).toInt()
            val y0 = floor(cy - size.height / 2.0 / tilePx).toInt(); val y1 = floor(cy + size.height / 2.0 / tilePx).toInt()
            buildList { for (x in x0..x1) for (y in y0..y1) if (y in 0 until n) add(Triple(x, y, zoom)) }
        }
    }
    LaunchedEffect(needed) {
        needed.forEach { (x, y, z) ->
            val key = "$z/${Math.floorMod(x, n)}/$y"
            if (key !in tiles) launch { TileLoader.load(context, key)?.let { tiles[key] = it } }
        }
    }

    var pinch by remember { mutableDoubleStateOf(1.0) }
    // The gesture keeps running across recompositions, so it reads the latest center through these.
    val curLat by androidx.compose.runtime.rememberUpdatedState(lat)
    val curLon by androidx.compose.runtime.rememberUpdatedState(lon)
    Canvas(
        Modifier.fillMaxSize().background(Color(0xFFDDE3EA))
            .onSizeChanged { size = it }
            .pointerInput(zoom, tilePx) {
                detectTransformGestures { _, pan, zoomChange, _ ->
                    // Pan: the map follows your finger, so the center moves the other way.
                    val nx = MapMath.tileX(curLon, zoom) - pan.x / tilePx
                    val ny = (MapMath.tileY(curLat, zoom) - pan.y / tilePx).coerceIn(0.0, n.toDouble())
                    onMove(MapMath.lat(ny, zoom), MapMath.wrapLon(MapMath.lon(nx, zoom)))
                    pinch *= zoomChange
                    if (pinch > 1.6) { pinch = 1.0; onZoom(zoom + 1) } else if (pinch < 0.6) { pinch = 1.0; onZoom(zoom - 1) }
                }
            },
    ) {
        needed.forEach { (x, y, z) ->
            val img = tiles["$z/${Math.floorMod(x, n)}/$y"] ?: return@forEach
            val left = ((x - cx) * tilePx + this.size.width / 2).toInt()
            val top = ((y - cy) * tilePx + this.size.height / 2).toInt()
            drawImage(img, dstOffset = IntOffset(left, top), dstSize = IntSize(tilePx.toInt() + 1, tilePx.toInt() + 1))
        }
        // The arrival zone around the pin (the pin sits at the center).
        val r = (MapMath.metersToTiles(radius.toDouble(), lat, zoom) * tilePx).toFloat()
        drawCircle(Night.sun.copy(alpha = 0.18f), radius = r, center = this.center)
        drawCircle(Night.sun, radius = r, center = this.center, style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2.dp.toPx()))
    }
}

/** Downloads OpenStreetMap tiles politely (2 at a time, a clear app name) and keeps them for a week. */
private object TileLoader {
    private val gate = Semaphore(2)
    private const val WEEK_MS = 7L * 24 * 3600 * 1000
    private const val MAX_TILE_BYTES = 1024 * 1024
    private const val MAX_CACHED_TILES = 300

    suspend fun load(context: Context, key: String): ImageBitmap? = withContext(Dispatchers.IO) {
        val dir = File(context.cacheDir, "tiles")
        val file = File(dir, key.replace('/', '_') + ".png")
        try {
            if (file.exists() && System.currentTimeMillis() - file.lastModified() < WEEK_MS) {
                return@withContext BitmapFactory.decodeFile(file.path)?.asImageBitmap()
            }
            gate.withPermit {
                val c = URL("https://tile.openstreetmap.org/$key.png").openConnection() as HttpURLConnection
                val bytes = try {
                    c.setRequestProperty("User-Agent", Nominatim.USER_AGENT)
                    c.connectTimeout = 8000; c.readTimeout = 8000
                    c.inputStream.use { stream ->
                        val out = java.io.ByteArrayOutputStream()
                        val buf = ByteArray(8192)
                        var total = 0
                        while (true) {
                            val n = stream.read(buf); if (n < 0) break
                            total += n; if (total > MAX_TILE_BYTES) return@withPermit null
                            out.write(buf, 0, n)
                        }
                        out.toByteArray()
                    }
                } finally {
                    c.disconnect()
                }
                dir.mkdirs(); file.writeBytes(bytes)
                dir.listFiles()?.takeIf { it.size > MAX_CACHED_TILES }?.sortedBy { it.lastModified() }?.take(50)?.forEach { it.delete() }
                BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.asImageBitmap()
            }
        } catch (_: Exception) { null }
    }
}

/** OpenStreetMap's address search: one request per tap of Search (their rules: at most 1 a second). */
internal object Nominatim {
    const val USER_AGENT = "NextChapter/1.x (private Android app; github.com/DudLatitat/next-chapter)"

    /** Up to 5 places, an empty list if nothing matched, or null if the search couldn't run. */
    fun search(q: String): List<MapMath.Place>? = try {
        val url = "https://nominatim.openstreetmap.org/search?format=jsonv2&limit=5&q=" + URLEncoder.encode(q, "UTF-8")
        val c = URL(url).openConnection() as HttpURLConnection
        try {
            c.setRequestProperty("User-Agent", USER_AGENT)
            c.setRequestProperty("Accept-Language", "en")
            c.connectTimeout = 8000; c.readTimeout = 8000
            MapMath.parseSearch(c.inputStream.bufferedReader().use { it.readText() })
        } finally {
            c.disconnect()
        }
    } catch (_: Exception) { null }
}
