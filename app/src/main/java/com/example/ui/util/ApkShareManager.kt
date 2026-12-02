package com.example.ui.util

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import androidx.core.content.FileProvider
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.BufferedInputStream
import java.io.BufferedOutputStream
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.Inet4Address
import java.net.NetworkInterface
import java.net.ServerSocket
import java.net.Socket
import java.net.URL
import java.security.MessageDigest
import java.util.Locale

data class ApkInspectionInfo(
    val sourcePath: String,
    val fileName: String,
    val sizeBytes: Long,
    val sizeMbFormatted: String,
    val sha256Hex: String,
    val versionName: String,
)

data class RemoteUrlVerificationResult(
    val isReachable: Boolean,
    val httpCode: Int = 0,
    val contentLengthBytes: Long = -1L,
    val contentType: String = "",
    val sizeFormatted: String = "",
    val errorMessage: String = "",
)

object ApkShareManager {
    const val EXPORT_APK_FILENAME = "NCCC-NasrCity.apk"
    private const val APK_MIME_TYPE = "application/vnd.android.package-archive"

    suspend fun inspectInstalledApk(context: Context): ApkInspectionInfo? = withContext(Dispatchers.IO) {
        val appInfo = context.applicationInfo
        val sourcePath = appInfo.sourceDir ?: return@withContext null
        val sourceFile = File(sourcePath)
        if (!sourceFile.exists() || !sourceFile.canRead()) return@withContext null

        val digest = MessageDigest.getInstance("SHA-256")
        val buffer = ByteArray(16 * 1024)
        var totalBytes = 0L
        FileInputStream(sourceFile).use { input ->
            while (true) {
                val read = input.read(buffer)
                if (read <= 0) break
                digest.update(buffer, 0, read)
                totalBytes += read
            }
        }
        val shaHex = digest.digest().joinToString("") { "%02x".format(it) }
        val mb = totalBytes / (1024.0 * 1024.0)
        val versionName = runCatching {
            val pkgInfo = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                context.packageManager.getPackageInfo(
                    context.packageName,
                    PackageManager.PackageInfoFlags.of(0),
                )
            } else {
                @Suppress("DEPRECATION")
                context.packageManager.getPackageInfo(context.packageName, 0)
            }
            pkgInfo.versionName ?: "1.0"
        }.getOrDefault("1.0")

        ApkInspectionInfo(
            sourcePath = sourcePath,
            fileName = EXPORT_APK_FILENAME,
            sizeBytes = totalBytes,
            sizeMbFormatted = String.format(Locale.US, "%.2f MB", mb),
            sha256Hex = shaHex,
            versionName = versionName,
        )
    }

    suspend fun exportRealApkToCache(context: Context): File? = withContext(Dispatchers.IO) {
        val sourcePath = context.applicationInfo.sourceDir ?: return@withContext null
        val sourceFile = File(sourcePath)
        if (!sourceFile.exists() || !sourceFile.canRead()) return@withContext null

        val exportDir = File(context.cacheDir, "apk").apply { mkdirs() }
        val outFile = File(exportDir, EXPORT_APK_FILENAME)
        if (!outFile.exists() || outFile.length() != sourceFile.length()) {
            FileInputStream(sourceFile).use { input ->
                FileOutputStream(outFile).use { output ->
                    input.copyTo(output, bufferSize = 32 * 1024)
                }
            }
        }
        outFile
    }

    suspend fun createShareApkIntent(context: Context, chooserTitle: String): Intent? {
        val apkFile = exportRealApkToCache(context) ?: return null
        val authority = "${context.packageName}.fileprovider"
        val contentUri = FileProvider.getUriForFile(context, authority, apkFile)
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = APK_MIME_TYPE
            putExtra(Intent.EXTRA_STREAM, contentUri)
            putExtra(Intent.EXTRA_SUBJECT, "Oncology Center in Nasr City (N.C.C.C) APK")
            putExtra(
                Intent.EXTRA_TEXT,
                "Oncology Center in Nasr City (N.C.C.C) — Signed Android APK ($EXPORT_APK_FILENAME)",
            )
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        return Intent.createChooser(shareIntent, chooserTitle)
    }

    suspend fun writeApkToUri(context: Context, destinationUri: Uri): Boolean = withContext(Dispatchers.IO) {
        val sourcePath = context.applicationInfo.sourceDir ?: return@withContext false
        val sourceFile = File(sourcePath)
        if (!sourceFile.exists() || !sourceFile.canRead()) return@withContext false
        runCatching {
            context.contentResolver.openOutputStream(destinationUri)?.use { output ->
                FileInputStream(sourceFile).use { input ->
                    input.copyTo(output, bufferSize = 32 * 1024)
                }
            } ?: return@runCatching false
            true
        }.getOrDefault(false)
    }

    fun resolveDeviceIpv4Address(): String? {
        return runCatching {
            val interfaces = NetworkInterface.getNetworkInterfaces() ?: return@runCatching null
            val candidates = mutableListOf<Pair<Int, String>>()
            for (iface in interfaces) {
                if (!iface.isUp || iface.isLoopback) continue
                val name = iface.name.lowercase(Locale.US)
                val priority = when {
                    name.startsWith("wlan") -> 0
                    name.startsWith("eth") -> 1
                    name.startsWith("ap") -> 2
                    else -> 3
                }
                for (addr in iface.inetAddresses) {
                    if (addr is Inet4Address && !addr.isLoopbackAddress && !addr.isLinkLocalAddress) {
                        addr.hostAddress?.let { ip -> candidates.add(priority to ip) }
                    }
                }
            }
            candidates.minByOrNull { it.first }?.second
        }.getOrNull()
    }

    suspend fun verifyRemoteDownloadUrl(
        rawUrl: String,
        requireHttps: Boolean = true,
    ): RemoteUrlVerificationResult = withContext(Dispatchers.IO) {
        val trimmed = rawUrl.trim()
        if (trimmed.isBlank()) {
            return@withContext RemoteUrlVerificationResult(
                isReachable = false,
                errorMessage = "Empty URL",
            )
        }
        if (requireHttps && !trimmed.startsWith("https://", ignoreCase = true)) {
            return@withContext RemoteUrlVerificationResult(
                isReachable = false,
                errorMessage = "HTTPS required",
            )
        }
        fun probe(method: String, withRange: Boolean): RemoteUrlVerificationResult {
            val conn = (URL(trimmed).openConnection() as HttpURLConnection).apply {
                requestMethod = method
                instanceFollowRedirects = true
                connectTimeout = 6_000
                readTimeout = 6_000
                if (withRange) setRequestProperty("Range", "bytes=0-0")
            }
            return try {
                val code = conn.responseCode
                val contentType = conn.contentType.orEmpty()
                val contentLength = conn.contentLengthLong
                val mbText = if (contentLength > 0L) {
                    String.format(Locale.US, "%.2f MB", contentLength / (1024.0 * 1024.0))
                } else {
                    contentType.ifBlank { "OK" }
                }
                val ok = code in 200..299
                RemoteUrlVerificationResult(
                    isReachable = ok,
                    httpCode = code,
                    contentLengthBytes = contentLength,
                    contentType = contentType,
                    sizeFormatted = mbText,
                    errorMessage = if (ok) "" else (conn.responseMessage ?: "HTTP $code"),
                )
            } finally {
                conn.disconnect()
            }
        }

        return@withContext runCatching {
            val headRes = probe("HEAD", withRange = false)
            if (headRes.httpCode == 405 || headRes.httpCode == 501) {
                probe("GET", withRange = true)
            } else {
                headRes
            }
        }.getOrElse { err ->
            RemoteUrlVerificationResult(
                isReachable = false,
                httpCode = 0,
                errorMessage = err.localizedMessage ?: "Connection failed",
            )
        }
    }
}

class LocalApkHttpServer {
    private var serverSocket: ServerSocket? = null
    private var acceptJob: Job? = null

    val isRunning: Boolean
        get() = serverSocket != null && serverSocket?.isClosed == false

    fun start(
        context: Context,
        scope: CoroutineScope,
        onStarted: (url: String) -> Unit,
        onError: (String) -> Unit,
    ) {
        stop()
        val appContext = context.applicationContext
        val sourcePath = appContext.applicationInfo.sourceDir
        if (sourcePath.isNullOrBlank()) {
            onError("APK source path unavailable")
            return
        }
        val sourceFile = File(sourcePath)
        if (!sourceFile.exists() || !sourceFile.canRead()) {
            onError("Installed APK cannot be read")
            return
        }
        val ip = ApkShareManager.resolveDeviceIpv4Address() ?: "127.0.0.1"
        acceptJob = scope.launch(Dispatchers.IO) {
            try {
                val socket = ServerSocket(0)
                serverSocket = socket
                val port = socket.localPort
                val url = "http://$ip:$port/${ApkShareManager.EXPORT_APK_FILENAME}"
                withContext(Dispatchers.Main) {
                    onStarted(url)
                }
                while (isActive && !socket.isClosed) {
                    val client = runCatching { socket.accept() }.getOrNull() ?: break
                    launch(Dispatchers.IO) {
                        serveClient(client, sourceFile)
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    onError(e.localizedMessage ?: "Failed to start local APK link")
                }
            }
        }
    }

    private fun serveClient(client: Socket, apkFile: File) {
        client.use { sock ->
            runCatching {
                sock.soTimeout = 10_000
                val reader = sock.getInputStream().bufferedReader()
                val requestLine = reader.readLine().orEmpty()
                val parts = requestLine.split(' ')
                val method = parts.getOrNull(0).orEmpty()
                val rawPath = parts.getOrNull(1).orEmpty().substringBefore('?')
                val isHead = method.equals("HEAD", ignoreCase = true)
                while (true) {
                    val line = reader.readLine() ?: break
                    if (line.isEmpty()) break
                }

                val out = BufferedOutputStream(sock.getOutputStream())
                if (rawPath == "/" || rawPath == "/index.html") {
                    val mbFormatted = String.format(Locale.US, "%.2f MB", apkFile.length() / (1024.0 * 1024.0))
                    val html = """
                        <!DOCTYPE html>
                        <html lang="en">
                        <head>
                          <meta charset="utf-8" />
                          <meta name="viewport" content="width=device-width, initial-scale=1" />
                          <title>N.C.C.C — Download ${ApkShareManager.EXPORT_APK_FILENAME}</title>
                          <style>
                            body{font-family:system-ui,-apple-system,sans-serif;background:#f4fbfa;color:#122629;margin:0;padding:24px;display:flex;justify-content:center}
                            .card{max-width:480px;width:100%;background:#fff;border-radius:20px;padding:24px;box-shadow:0 8px 28px rgba(10,117,107,.12);border:1px solid #cce7e2}
                            h1{font-size:20px;color:#0a756b;margin:0 0 8px}
                            p{font-size:14px;line-height:1.5;color:#415b60}
                            .btn{display:block;text-align:center;background:#0a756b;color:#fff;text-decoration:none;font-weight:700;padding:14px 18px;border-radius:14px;margin:18px 0}
                            .meta{font-family:monospace;font-size:12px;background:#eef7f5;padding:10px;border-radius:10px}
                          </style>
                        </head>
                        <body>
                          <div class="card">
                            <h1>Oncology Center in Nasr City (N.C.C.C)</h1>
                            <p>مركز أورام مدينة نصر — تحميل ملف التطبيق الحقيقي لأجهزة أندرويد</p>
                            <div class="meta">File: ${ApkShareManager.EXPORT_APK_FILENAME} • Size: $mbFormatted</div>
                            <a class="btn" href="/${ApkShareManager.EXPORT_APK_FILENAME}" download="${ApkShareManager.EXPORT_APK_FILENAME}">Download ${ApkShareManager.EXPORT_APK_FILENAME} ($mbFormatted)</a>
                          </div>
                        </body>
                        </html>
                    """.trimIndent().toByteArray(Charsets.UTF_8)
                    val headers = buildString {
                        append("HTTP/1.1 200 OK\r\n")
                        append("Content-Type: text/html; charset=utf-8\r\n")
                        append("Content-Length: ${html.size}\r\n")
                        append("Cache-Control: no-store\r\n")
                        append("Connection: close\r\n\r\n")
                    }
                    out.write(headers.toByteArray(Charsets.US_ASCII))
                    if (!isHead) out.write(html)
                    out.flush()
                    return@runCatching
                }

                val headers = buildString {
                    append("HTTP/1.1 200 OK\r\n")
                    append("Content-Type: application/vnd.android.package-archive\r\n")
                    append("Content-Disposition: attachment; filename=\"${ApkShareManager.EXPORT_APK_FILENAME}\"\r\n")
                    append("Content-Length: ${apkFile.length()}\r\n")
                    append("Cache-Control: no-store\r\n")
                    append("Connection: close\r\n\r\n")
                }
                out.write(headers.toByteArray(Charsets.US_ASCII))
                if (!isHead) {
                    BufferedInputStream(FileInputStream(apkFile)).use { input ->
                        val buf = ByteArray(32 * 1024)
                        while (true) {
                            val read = input.read(buf)
                            if (read <= 0) break
                            out.write(buf, 0, read)
                        }
                    }
                }
                out.flush()
            }
        }
    }

    fun stop() {
        acceptJob?.cancel()
        acceptJob = null
        runCatching { serverSocket?.close() }
        serverSocket = null
    }
}
