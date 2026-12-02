package com.example.ui.components

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.util.Base64
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Draw
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import java.io.ByteArrayOutputStream

data class SignatureStroke(
    val points: List<Offset>,
)

class SignaturePadState {
    internal val strokes = mutableStateListOf<SignatureStroke>()
    internal var currentStrokePoints by mutableStateOf<List<Offset>>(emptyList())
    internal var canvasSize by mutableStateOf(IntSize(480, 180))
    var inkColorArgb by mutableStateOf(android.graphics.Color.rgb(12, 48, 74))

    val hasSignature: Boolean
        get() = strokes.isNotEmpty() || currentStrokePoints.size >= 2

    val strokeVersion: Int
        get() = strokes.size * 1000 + currentStrokePoints.size

    fun clear() {
        strokes.clear()
        currentStrokePoints = emptyList()
    }

    fun renderBitmap(outWidth: Int = 480, outHeight: Int = 180): Bitmap? {
        val allStrokes = buildList {
            addAll(strokes)
            if (currentStrokePoints.size >= 2) add(SignatureStroke(currentStrokePoints))
        }
        if (allStrokes.isEmpty()) return null

        val srcW = canvasSize.width.coerceAtLeast(1).toFloat()
        val srcH = canvasSize.height.coerceAtLeast(1).toFloat()
        val scaleX = outWidth.toFloat() / srcW
        val scaleY = outHeight.toFloat() / srcH

        val bitmap = Bitmap.createBitmap(outWidth, outHeight, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        canvas.drawColor(android.graphics.Color.WHITE)

        val paint = Paint().apply {
            color = inkColorArgb
            style = Paint.Style.STROKE
            strokeWidth = 5.5f
            strokeCap = Paint.Cap.ROUND
            strokeJoin = Paint.Join.ROUND
            isAntiAlias = true
        }

        allStrokes.forEach { stroke ->
            if (stroke.points.size >= 2) {
                val path = Path()
                path.moveTo(stroke.points[0].x * scaleX, stroke.points[0].y * scaleY)
                for (i in 1 until stroke.points.size) {
                    val prev = stroke.points[i - 1]
                    val curr = stroke.points[i]
                    val midX = (prev.x + curr.x) * 0.5f * scaleX
                    val midY = (prev.y + curr.y) * 0.5f * scaleY
                    path.quadTo(prev.x * scaleX, prev.y * scaleY, midX, midY)
                }
                val last = stroke.points.last()
                path.lineTo(last.x * scaleX, last.y * scaleY)
                canvas.drawPath(path, paint)
            }
        }
        return bitmap
    }

    fun exportPngBase64(): String {
        val bitmap = renderBitmap() ?: return ""
        val baos = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.PNG, 92, baos)
        bitmap.recycle()
        return Base64.encodeToString(baos.toByteArray(), Base64.NO_WRAP)
    }
}

@Composable
fun rememberSignaturePadState(): SignaturePadState {
    return remember { SignaturePadState() }
}

@Composable
fun SignaturePadCanvas(
    state: SignaturePadState,
    title: String,
    hint: String,
    clearLabel: String,
    modifier: Modifier = Modifier,
    canvasTag: String = "physician_signature_canvas",
    inkColor: Color = Color(0xFF0C304A),
) {
    state.inkColorArgb = inkColor.toArgb()
    val borderColor = MaterialTheme.colorScheme.outline

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Icon(
                    imageVector = Icons.Filled.Draw,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
            TextButton(
                onClick = { state.clear() },
                enabled = state.hasSignature,
                modifier = Modifier.testTag("clear_signature_pad_button"),
            ) {
                Icon(imageVector = Icons.Filled.Clear, contentDescription = null)
                Text(clearLabel)
            }
        }

        Surface(
            shape = RoundedCornerShape(16.dp),
            color = Color.White,
            border = BorderStroke(1.5.dp, borderColor.copy(alpha = 0.7f)),
            modifier = Modifier
                .fillMaxWidth()
                .height(160.dp)
                .clip(RoundedCornerShape(16.dp)),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .onSizeChanged { state.canvasSize = it }
                    .pointerInput(Unit) {
                        detectDragGestures(
                            onDragStart = { startOffset ->
                                state.currentStrokePoints = listOf(startOffset)
                            },
                            onDrag = { change, _ ->
                                change.consume()
                                state.currentStrokePoints = state.currentStrokePoints + change.position
                            },
                            onDragEnd = {
                                if (state.currentStrokePoints.size >= 2) {
                                    state.strokes.add(SignatureStroke(state.currentStrokePoints))
                                }
                                state.currentStrokePoints = emptyList()
                            },
                            onDragCancel = {
                                state.currentStrokePoints = emptyList()
                            },
                        )
                    }
                    .testTag(canvasTag),
            ) {
                if (!state.hasSignature) {
                    Text(
                        text = hint,
                        style = MaterialTheme.typography.bodySmall,
                        color = inkColor.copy(alpha = 0.65f),
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(horizontal = 16.dp),
                    )
                }

                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Transparent),
                ) {
                    val guideY = size.height * 0.76f
                    drawLine(
                        color = Color(0xFF94A3B8).copy(alpha = 0.45f),
                        start = Offset(24f, guideY),
                        end = Offset(size.width - 24f, guideY),
                        strokeWidth = 2f,
                    )

                    val drawPointsList: (List<Offset>) -> Unit = { pts ->
                        if (pts.size >= 2) {
                            val composePath = androidx.compose.ui.graphics.Path().apply {
                                moveTo(pts[0].x, pts[0].y)
                                for (i in 1 until pts.size) {
                                    val prev = pts[i - 1]
                                    val curr = pts[i]
                                    quadraticTo(
                                        prev.x,
                                        prev.y,
                                        (prev.x + curr.x) * 0.5f,
                                        (prev.y + curr.y) * 0.5f,
                                    )
                                }
                                lineTo(pts.last().x, pts.last().y)
                            }
                            drawPath(
                                path = composePath,
                                color = inkColor,
                                style = Stroke(
                                    width = 6f,
                                    cap = StrokeCap.Round,
                                    join = StrokeJoin.Round,
                                ),
                            )
                        }
                    }

                    state.strokes.forEach { drawPointsList(it.points) }
                    drawPointsList(state.currentStrokePoints)
                }
            }
        }
    }
}
