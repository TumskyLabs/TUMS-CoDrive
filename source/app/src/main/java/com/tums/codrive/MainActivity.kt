package com.tums.codrive

import android.content.ClipboardManager
import android.content.Context
import android.graphics.Bitmap
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.google.zxing.BarcodeFormat
import com.google.zxing.qrcode.QRCodeWriter
import java.net.Inet4Address
import java.net.NetworkInterface
import java.net.ServerSocket
import java.net.Socket
import java.util.Collections
import java.util.UUID
import java.util.concurrent.atomic.AtomicBoolean

private val Navy = Color(0xFF0B2545)
private val Blue = Color(0xFF2563EB)
private val Electric = Color(0xFF0EA5FF)
private val Pale = Color(0xFFF3F6FB)
private val Ink = Color(0xFF14233A)
private val Muted = Color(0xFF61748D)
private val Green = Color(0xFF16A34A)
private val Red = Color(0xFFDC2626)

class MainActivity : ComponentActivity() {
    private var gateway: LocalHttpServer? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            CoDriveTheme {
                DriverApp(
                    onStart = { token ->
                        val ip = findLocalIpv4()
                        if (ip == null) null else try {
                            val page = assets.open("passenger/index.html").use { it.readBytes() }
                            val server = LocalHttpServer(8765, token, page)
                            server.start()
                            gateway = server
                            "http://$ip:8765/?token=$token"
                        } catch (_: Exception) { null }
                    },
                    onStop = {
                        gateway?.stop()
                        gateway = null
                    },
                    onCopy = { link ->
                        val cm = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        cm.setPrimaryClip(android.content.ClipData.newPlainText("TUMS CoDrive pairing link", link))
                        Toast.makeText(this, "Pairing link copied", Toast.LENGTH_SHORT).show()
                    }
                )
            }
        }
    }

    override fun onDestroy() {
        gateway?.stop()
        super.onDestroy()
    }
}

@Composable
private fun CoDriveTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = lightColorScheme(primary = Blue, secondary = Navy, background = Pale, surface = Color.White, onSurface = Ink),
        content = content
    )
}

private enum class DriverTab { HOME, HISTORY, DEVICES, SETTINGS }

@Composable
private fun DriverApp(
    onStart: (String) -> String?,
    onStop: () -> Unit,
    onCopy: (String) -> Unit
) {
    var tab by remember { mutableStateOf(DriverTab.HOME) }
    var running by remember { mutableStateOf(false) }
    var link by remember { mutableStateOf("") }
    var musicAllowed by remember { mutableStateOf(true) }
    var navigationAllowed by remember { mutableStateOf(true) }
    var volumeAllowed by remember { mutableStateOf(true) }
    var startFailed by remember { mutableStateOf(false) }
    var hotspotSsid by remember { mutableStateOf("Lenovo D2 Pro") }

    Scaffold(
        containerColor = Pale,
        bottomBar = {
            NavigationBar(containerColor = Navy, contentColor = Color.White) {
                val items = listOf(
                    Triple(DriverTab.HOME, "Home", Icons.Default.Home),
                    Triple(DriverTab.HISTORY, "History", Icons.Default.History),
                    Triple(DriverTab.DEVICES, "Devices", Icons.Default.Link)
                )
                items.forEach { (item, label, icon) ->
                    NavigationBarItem(
                        selected = tab == item,
                        onClick = { tab = item },
                        icon = { Icon(icon, null) },
                        label = { Text(label) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Color.White,
                            selectedTextColor = Color.White,
                            unselectedIconColor = Color(0xFFB9CBE0),
                            unselectedTextColor = Color(0xFFB9CBE0),
                            indicatorColor = Blue
                        )
                    )
                }
            }
        }
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            DriverHeader(onSettings = { tab = DriverTab.SETTINGS })
            when (tab) {
                DriverTab.HOME -> HomeContent(
                    running, link, musicAllowed, { musicAllowed = it },
                    navigationAllowed, { navigationAllowed = it },
                    volumeAllowed, { volumeAllowed = it },
                    onStart = {
                        val token = UUID.randomUUID().toString().replace("-", "").take(20)
                        val url = onStart(token)
                        startFailed = url == null
                        if (url != null) { link = url; running = true }
                        url != null
                    },
                    onStop = { onStop(); running = false; link = "" },
                    startFailed = startFailed,
                    onCopy = onCopy
                )
                DriverTab.HISTORY -> PlaceholderScreen("Session History", "Recent passenger sessions will appear here in a future update.", Icons.Default.History)
                DriverTab.DEVICES -> PlaceholderScreen("Connected Devices", "Manage trusted passenger devices in a future update.", Icons.Default.Devices)
                DriverTab.SETTINGS -> SettingsContent(hotspotSsid, { hotspotSsid = it })
            }
        }
    }
}

@Composable
private fun DriverHeader(onSettings: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().background(Navy).padding(horizontal = 18.dp, vertical = 15.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.size(48.dp).background(Blue, RoundedCornerShape(15.dp)), contentAlignment = Alignment.Center) {
            Icon(Icons.Default.DirectionsCar, null, tint = Color.White, modifier = Modifier.size(30.dp))
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text("TUMS CoDrive", color = Color.White, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleLarge)
            Text("Driver App", color = Color(0xFFB9CBE0), style = MaterialTheme.typography.bodySmall)
        }
        IconButton(onClick = onSettings) { Icon(Icons.Default.Settings, "Settings", tint = Color.White) }
    }
}

@Composable
private fun HomeContent(
    running: Boolean, link: String,
    music: Boolean, onMusic: (Boolean) -> Unit,
    navigation: Boolean, onNavigation: (Boolean) -> Unit,
    volume: Boolean, onVolume: (Boolean) -> Unit,
    onStart: () -> Boolean, onStop: () -> Unit,
    startFailed: Boolean, onCopy: (String) -> Unit
) {
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 14.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(11.dp)
    ) {
        Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
            Column(Modifier.fillMaxWidth().padding(top = 13.dp, start = 15.dp, end = 15.dp, bottom = 14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(11.dp).background(if (running) Green else Color(0xFF22C55E), CircleShape))
                    Spacer(Modifier.width(8.dp))
                    Text(if (running) "Ready for Passenger" else "Ready to Connect", color = Navy, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                }
                Text(if (running) "Local gateway is running" else "No passenger connected", color = Muted, style = MaterialTheme.typography.bodySmall)
                Spacer(Modifier.height(10.dp))
                if (running && link.isNotBlank()) {
                    QrCode(link, Modifier.size(190.dp))
                    Text("Scan this QR code with the passenger phone", color = Ink, style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.Center)
                    Text("Join $hotspotNameExample first, then open the link", color = Muted, style = MaterialTheme.typography.labelSmall, textAlign = TextAlign.Center)
                    OutlinedButton(onClick = { onCopy(link) }) { Icon(Icons.Default.ContentCopy, null); Spacer(Modifier.width(6.dp)); Text("Copy pairing link") }
                } else {
                    Box(Modifier.size(190.dp).background(Pale, RoundedCornerShape(16.dp)), contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.QrCode2, null, tint = Blue, modifier = Modifier.size(92.dp))
                    }
                    Text("Start a session to generate your QR code", color = Muted, style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.Center)
                }
                if (startFailed) {
                    Text("Could not start the session. Check car Wi-Fi and try again.", color = Red, textAlign = TextAlign.Center)
                }
                Spacer(Modifier.height(8.dp))
                Button(
                    onClick = { if (running) onStop() else onStart() },
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    shape = RoundedCornerShape(15.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Blue)
                ) {
                    Icon(if (running) Icons.Default.StopCircle else Icons.Default.QrCodeScanner, null)
                    Spacer(Modifier.width(8.dp))
                    Text(if (running) "End Session" else "Start Session", fontWeight = FontWeight.Bold)
                }
            }
        }
        Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
            Column(Modifier.padding(horizontal = 16.dp, vertical = 12.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Groups, null, tint = Navy)
                    Spacer(Modifier.width(8.dp))
                    Text("Passenger Permissions", color = Navy, fontWeight = FontWeight.Bold)
                }
                PermissionRow("Music Control", Icons.Default.MusicNote, music, onMusic)
                PermissionRow("Navigation Control", Icons.Default.Navigation, navigation, onNavigation)
                PermissionRow("Volume Control", Icons.Default.VolumeUp, volume, onVolume)
            }
        }
        Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
            Row(Modifier.fillMaxWidth().padding(13.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Android, null, tint = Blue, modifier = Modifier.size(31.dp))
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text("Android Auto Status", color = Navy, fontWeight = FontWeight.Bold)
                    Text("Verify wireless connection in ZLINK", color = Muted, style = MaterialTheme.typography.bodySmall)
                }
                Icon(Icons.Default.Info, null, tint = Blue, modifier = Modifier.size(28.dp))
            }
        }
        Text("V1.1 preview: permission switches are visual settings only. Live passenger approval and command enforcement are not connected yet.", color = Muted, style = MaterialTheme.typography.labelSmall, textAlign = TextAlign.Center)
    }
}

private val hotspotNameExample = "Lenovo D2 Pro Wi-Fi"

@Composable
private fun PermissionRow(label: String, icon: androidx.compose.ui.graphics.vector.ImageVector, enabled: Boolean, onChange: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth().padding(vertical = 2.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, null, tint = Navy, modifier = Modifier.size(25.dp))
        Spacer(Modifier.width(15.dp))
        Text(label, color = Ink, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
        Switch(checked = enabled, onCheckedChange = onChange)
    }
}

@Composable
private fun SettingsContent(ssid: String, onSsid: (String) -> Unit) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Settings", style = MaterialTheme.typography.headlineSmall, color = Navy, fontWeight = FontWeight.Bold)
        Card(shape = RoundedCornerShape(20.dp)) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Car Wi-Fi", color = Navy, fontWeight = FontWeight.Bold)
                OutlinedTextField(value = ssid, onValueChange = onSsid, label = { Text("Hotspot name (SSID)") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                Text("The passenger must join this network before opening the local pairing link. Wi-Fi credentials are not embedded in this URL QR.", color = Muted, style = MaterialTheme.typography.bodySmall)
            }
        }
        Text("The hotspot SSID field is a local UI setting in this preview and is not yet persisted.", color = Muted, style = MaterialTheme.typography.labelSmall)
    }
}

@Composable
private fun PlaceholderScreen(title: String, description: String, icon: androidx.compose.ui.graphics.vector.ImageVector) {
    Column(Modifier.fillMaxSize().padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
        Icon(icon, null, tint = Blue, modifier = Modifier.size(54.dp))
        Spacer(Modifier.height(12.dp))
        Text(title, color = Navy, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text(description, color = Muted, textAlign = TextAlign.Center)
    }
}

@Composable
private fun QrCode(value: String, modifier: Modifier = Modifier) {
    val bitmap = remember(value) { makeQr(value) }
    if (bitmap != null) Image(bitmap.asImageBitmap(), contentDescription = "TUMS CoDrive pairing QR", modifier = modifier)
}

private fun makeQr(value: String): Bitmap? = try {
    val matrix = QRCodeWriter().encode(value, BarcodeFormat.QR_CODE, 420, 420)
    Bitmap.createBitmap(420, 420, Bitmap.Config.ARGB_8888).also { bmp ->
        for (x in 0 until 420) for (y in 0 until 420) {
            bmp.setPixel(x, y, if (matrix[x, y]) android.graphics.Color.BLACK else android.graphics.Color.WHITE)
        }
    }
} catch (_: Exception) { null }

private fun findLocalIpv4(): String? {
    return try {
        var result: String? = null
        val interfaces = Collections.list(NetworkInterface.getNetworkInterfaces())
        for (ni in interfaces) {
            if (!ni.isUp || ni.isLoopback) continue
            for (addr in Collections.list(ni.inetAddresses)) {
                if (addr is Inet4Address && !addr.isLoopbackAddress && !addr.hostAddress.orEmpty().startsWith("169.254.")) {
                    result = addr.hostAddress
                    break
                }
            }
            if (result != null) break
        }
        result
    } catch (_: Exception) { null }
}

private class LocalHttpServer(
    private val port: Int,
    private val token: String,
    private val passengerPage: ByteArray
) {
    private val active = AtomicBoolean(false)
    private var socket: ServerSocket? = null
    fun start() {
        socket = ServerSocket(port)
        active.set(true)
        Thread {
            while (active.get()) {
                try {
                    val client = socket?.accept() ?: break
                    Thread { handle(client) }.start()
                } catch (_: Exception) { if (!active.get()) break }
            }
        }.apply { name = "CoDrive-HTTP"; isDaemon = true; start() }
    }
    private fun handle(client: Socket) {
        try {
            client.soTimeout = 5000
            val reader = client.getInputStream().bufferedReader()
            val request = reader.readLine() ?: return
            while (true) { val line = reader.readLine() ?: break; if (line.isEmpty()) break }
            val path = request.split(" ").getOrNull(1) ?: "/"
            val supplied = path.substringAfter("token=", "").substringBefore("&")
            val ok = supplied == token
            val bytes = if (ok) passengerPage else """<!doctype html><html><body style="font-family:Arial;text-align:center;padding:40px"><h2>Invitation invalid or ended</h2><p>Please scan the current QR shown by the driver.</p></body></html>""".toByteArray(Charsets.UTF_8)
            val out = client.getOutputStream()
            out.write(("HTTP/1.1 ${if (ok) "200 OK" else "403 Forbidden"}\r\nContent-Type: text/html; charset=utf-8\r\nContent-Length: ${bytes.size}\r\nConnection: close\r\nCache-Control: no-store\r\n\r\n").toByteArray(Charsets.UTF_8))
            out.write(bytes); out.flush()
        } catch (_: Exception) {
        } finally { try { client.close() } catch (_: Exception) {} }
    }
    fun stop() { active.set(false); try { socket?.close() } catch (_: Exception) {}; socket = null }
}
