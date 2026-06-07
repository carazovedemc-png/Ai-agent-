package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import coil.compose.AsyncImage
import coil.request.ImageRequest
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun ScallopedCircleBackground(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val centerX = size.width / 2
        val centerY = size.height / 2
        val radius = size.minDimension / 2 * 0.9f
        val points = 12
        val path = Path()

        for (i in 0 until points) {
            val angle = i * (360f / points)
            val nextAngle = (i + 1) * (360f / points)
            val rad = Math.toRadians(angle.toDouble())
            val nextRad = Math.toRadians(nextAngle.toDouble())

            val x = centerX + radius * cos(rad).toFloat()
            val y = centerY + radius * sin(rad).toFloat()
            val p2X = centerX + radius * cos(nextRad).toFloat()
            val p2Y = centerY + radius * sin(nextRad).toFloat()
            
            if (i == 0) {
                path.moveTo(x, y)
            }
            
            val cX = centerX + (radius * 1.2f) * cos((rad + nextRad) / 2).toFloat()
            val cY = centerY + (radius * 1.2f) * sin((rad + nextRad) / 2).toFloat()
            
            path.quadraticBezierTo(cX, cY, p2X, p2Y)
        }
        path.close()

        drawPath(
            path = path,
            brush = Brush.linearGradient(
                colors = listOf(Color(0xFF6292D5), Color(0xFF2A4B7C)),
                start = Offset(0f, 0f),
                end = Offset(size.width, size.height)
            )
        )
    }
}

@Composable
fun GradientSphere(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val radius = size.minDimension / 2
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFF8DB6EC), Color(0xFF355A8A)),
                center = Offset(size.width * 0.3f, size.height * 0.3f),
                radius = radius * 1.2f
            ),
            radius = radius,
            center = center
        )
    }
}

@Composable
fun AbstractBackground(modifier: Modifier = Modifier, customBackgroundUri: String? = null) {
    Box(modifier = modifier.fillMaxSize()) {
        if (customBackgroundUri != null) {
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(customBackgroundUri)
                    .crossfade(true)
                    .build(),
                contentDescription = "Custom Background",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawRect(Color(0xFF1E1F22))
            }
            ScallopedCircleBackground(
                modifier = Modifier
                    .fillMaxSize(0.6f)
            )
        }
    }
}
