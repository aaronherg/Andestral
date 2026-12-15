package com.gooservis.andestral.shared

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.media.MediaPlayer
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.os.StatFs
import android.util.Base64
import android.util.Log
import androidx.annotation.RequiresApi
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import coil3.ImageLoader
import coil3.compose.AsyncImage
import coil3.gif.AnimatedImageDecoder
import coil3.gif.GifDecoder
import coil3.request.CachePolicy
import coil3.request.ImageRequest
import coil3.request.crossfade
import kotlinx.datetime.LocalDateTime
import java.io.ByteArrayOutputStream
import androidx.core.graphics.scale
import androidx.core.net.toUri
import android.provider.Settings
import androidx.room.TypeConverter

actual fun logDebug(message: String) {
    Log.d("Informacion: ", message)
}

actual fun getPlataforma(): String {
    return "ANDROID"
}

private lateinit var appContext: Context
fun initSound(context: Any) {
    appContext = (context as Context).applicationContext
}

actual fun playSound(fileName: String) {
    if (!::appContext.isInitialized) return

    val resId = appContext.resources.getIdentifier(
        fileName,
        "raw",
        appContext.packageName
    )

    if (resId == 0) return

    MediaPlayer.create(appContext, resId)?.apply {
        setOnCompletionListener { release() }
        start()
    }
}

actual object DateUtils {

    @RequiresApi(Build.VERSION_CODES.O)
    actual fun now(): kotlinx.datetime.LocalDateTime {
        val now = java.time.LocalDateTime.now()
        return kotlinx.datetime.LocalDateTime(
            now.year, now.monthValue, now.dayOfMonth,
            now.hour, now.minute, now.second, now.nano
        )
    }

    @RequiresApi(Build.VERSION_CODES.O)
    actual fun parse(date: String?): kotlinx.datetime.LocalDateTime {
        return try {
            val parsed = java.time.LocalDateTime.parse(date ?: "")
            kotlinx.datetime.LocalDateTime(
                parsed.year, parsed.monthValue, parsed.dayOfMonth,
                parsed.hour, parsed.minute, parsed.second, parsed.nano
            )
        } catch (_: Exception) {
            now()
        }
    }
}

@Composable
actual fun GifImage(
    modifier: Modifier,
    url: String?,
    drawable: String?,
    scaleMode: ContentScale
) {
    val context = LocalContext.current
    val imageLoader = getGifImageLoader(context)

    when {
        url != null -> {
            AsyncImage(
                model = ImageRequest.Builder(context)
                    .data(url)
                    .crossfade(true)
                    .build(),
                contentDescription = null,
                contentScale = scaleMode,
                modifier = modifier,
                imageLoader = imageLoader
            )
        }
        drawable != null -> {
            val resId = context.resources.getIdentifier(drawable, "drawable", context.packageName)
            if (resId != 0) {
                AsyncImage(
                    model = ImageRequest.Builder(context)
                        .data(resId)
                        .crossfade(true)
                        .build(),
                    contentDescription = null,
                    contentScale = scaleMode,
                    modifier = modifier,
                    imageLoader = imageLoader
                )
            }
        }
    }
}

@Composable
actual fun ImagenUrl(
    modifier: Modifier,
    url: String?,
    scaleMode: ContentScale
) {
    val context = LocalContext.current

    AsyncImage(
        model = ImageRequest.Builder(context)
            .data(url)
            .memoryCachePolicy(CachePolicy.DISABLED)
            .diskCachePolicy(CachePolicy.DISABLED)
            .networkCachePolicy(CachePolicy.ENABLED)
            .crossfade(true)
            .build(),
        contentDescription = null,
        contentScale = scaleMode,
        modifier = modifier
    )
}

fun getGifImageLoader(context: Context) = ImageLoader.Builder(context)
    .components {
        if (android.os.Build.VERSION.SDK_INT >= 28) {
            add(AnimatedImageDecoder.Factory())
        } else {
            add(GifDecoder.Factory())
        }
    }
    .build()

actual fun convertirBase64AImageBitmap(base64String: String): ImageBitmap? {
    return try {
        val cleanBase64 = base64String.substringAfter("base64,", base64String).trim()
        val decodedBytes = Base64.decode(cleanBase64, Base64.DEFAULT)
        val bitmap = BitmapFactory.decodeByteArray(decodedBytes, 0, decodedBytes.size)
        bitmap?.asImageBitmap()
    } catch (e: Exception) {
        e.printStackTrace()
        null
    }
}

actual fun convertirImagenABase64(imagen: Any): String {
    return try {
        val bytes = imagen as? ByteArray ?: return ""
        val bitmapOriginal = BitmapFactory.decodeByteArray(bytes, 0, bytes.size) ?: return ""
        val maxDimension = 800
        val ratio = minOf(maxDimension.toFloat() / bitmapOriginal.width, maxDimension.toFloat() / bitmapOriginal.height)
        val bitmap = if (ratio < 1f) bitmapOriginal.scale((bitmapOriginal.width * ratio).toInt(), (bitmapOriginal.height * ratio).toInt()) else bitmapOriginal
        val outputStream = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.JPEG, 50, outputStream)
        val base64 = Base64.encodeToString(outputStream.toByteArray(), Base64.NO_WRAP)
        "data:image/jpeg;base64,$base64"
    } catch (e: Exception) {
        e.printStackTrace()
        ""
    }
}

actual fun abrirNavegador(url: String) {
    if (url.isBlank()) return
    val intent = Intent(Intent.ACTION_VIEW, url.toUri())
    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    ActivityProvider.currentActivity?.startActivity(intent)
}

@RequiresApi(Build.VERSION_CODES.N_MR1)
actual fun getDevice(): String =
    Settings.Global.getString(
        ActivityProvider.currentActivity?.contentResolver,
        Settings.Global.DEVICE_NAME
    ) ?: Build.MODEL

actual fun getModelo(): String = "${Build.MANUFACTURER} ${Build.MODEL}"
actual fun getVersionSO(): String = "Android ${Build.VERSION.RELEASE}"

actual fun getInstalacion(): String {
    val context = if (::appContext.isInitialized) appContext else ActivityProvider.currentActivity?.applicationContext
    val androidId = context?.contentResolver?.let { resolver ->
        Settings.Secure.getString(resolver, Settings.Secure.ANDROID_ID)
    }
    return androidId?.takeIf { it.isNotBlank() } ?: Build.ID
}

actual fun getMemoriaCache(): String {
    val stat = StatFs(Environment.getDataDirectory().path)
    val bytesUsed = (stat.totalBytes - stat.availableBytes)
    val mb = bytesUsed / (1024 * 1024)
    return "$mb MB"
}

actual fun getVersionApp(): String {
    if (!::appContext.isInitialized) return "0.0.0"
    return try {
        val packageInfo = appContext.packageManager.getPackageInfo(appContext.packageName, 0)
        packageInfo.versionName ?: "0.0.0"
    } catch (e: Exception) {
        "0.0.0"
    }
}

actual fun getNameApp(): String {
    if (!::appContext.isInitialized) return "Andestral"
    return try {
        val appInfo = appContext.packageManager.getApplicationInfo(appContext.packageName, 0)
        appContext.packageManager.getApplicationLabel(appInfo).toString()
    } catch (e: Exception) {
        "Andestral"
    }
}

actual fun getPackage(): String {
    if (!::appContext.isInitialized) return "unknown.package"
    return appContext.packageName
}

actual class DateConverters {
    @TypeConverter
    actual fun fromLocalDateTime(value: LocalDateTime?): String? = value?.toString()

    @TypeConverter
    actual fun toLocalDateTime(value: String?): LocalDateTime? {
        return try {
            value?.let { LocalDateTime.parse(it) }
        } catch (e: Exception) {
            null
        }
    }
}
