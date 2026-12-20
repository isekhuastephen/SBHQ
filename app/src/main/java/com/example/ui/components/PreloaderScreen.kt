package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.IceMist
import com.example.ui.theme.MidnightVoid
import com.example.ui.theme.OswaldFontFamily
import com.example.ui.theme.OutfitFontFamily
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RoyalBlueDeep
import com.example.ui.theme.SkyGlow
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun ScreenbukaPreloader(
    onFinished: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Choreographed entrance animations
    val textAlpha = remember { Animatable(0f) }
    val textOffsetY = remember { Animatable(24f) }
    val movieBoxDrop = remember { Animatable(-120f) }
    val movieBoxAlpha = remember { Animatable(0f) }
    val tvDrop = remember { Animatable(-140f) }
    val tvAlpha = remember { Animatable(0f) }
    val iconsScale = remember { Animatable(0.75f) }
    val loadingProgress = remember { Animatable(0f) }
    val exitAlpha = remember { Animatable(1f) }
    val exitScale = remember { Animatable(1f) }

    val ambientTransition = rememberInfiniteTransition(label = "preloader_ambient")
    val beamShift by ambientTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "beam_shift"
    )
    val tvGlow by ambientTransition.animateFloat(
        initialValue = 0.55f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "tv_glow"
    )

    LaunchedEffect(Unit) {
        // 1. Reveal "SCREENBUKA MOVIE HQ" wordmark cleanly
        launch {
            textAlpha.animateTo(1f, tween(520, easing = FastOutSlowInEasing))
        }
        launch {
            textOffsetY.animateTo(0f, tween(560, easing = FastOutSlowInEasing))
        }
        // 2. Loading progress sweep begins immediately
        launch {
            loadingProgress.animateTo(1f, tween(2200, easing = FastOutSlowInEasing))
        }
        // 3. Movie Box swoops down onto the SCREENBUKA text
        delay(360)
        launch {
            movieBoxAlpha.animateTo(1f, tween(240))
            movieBoxDrop.animateTo(
                targetValue = 0f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMediumLow
                )
            )
        }
        // 4. TV lands right beside the Movie Box on the SCREENBUKA text
        delay(170)
        launch {
            tvAlpha.animateTo(1f, tween(240))
            tvDrop.animateTo(
                targetValue = 0f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMediumLow
                )
            )
        }
        launch {
            iconsScale.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioLowBouncy,
                    stiffness = Spring.StiffnessLow
                )
            )
        }
        // 5. Hold briefly so the completed crest shines, then zoom-fade into Home
        delay(1850)
        launch {
            exitScale.animateTo(1.06f, tween(340, easing = FastOutSlowInEasing))
        }
        exitAlpha.animateTo(0f, tween(340, easing = FastOutSlowInEasing))
        onFinished()
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .alpha(exitAlpha.value)
            .scale(exitScale.value)
            .background(MidnightVoid)
            .testTag("screenbuka_preloader"),
        contentAlignment = Alignment.Center
    ) {
        // Subtle blue cinema backdrop
        Image(
            painter = painterResource(id = R.drawable.img_blue_cinema_backdrop_1797749662099),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .alpha(0.32f)
        )

        // Dynamic radial Blue + White + Green spotlight aurora
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(
                        ElectricBlue.copy(alpha = 0.42f),
                        RoyalBlueDeep.copy(alpha = 0.14f),
                        Color.Transparent
                    ),
                    center = Offset(w * (0.28f + beamShift * 0.12f), h * 0.34f),
                    radius = w * 0.9f
                )
            )
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(
                        EmeraldGreen.copy(alpha = 0.34f),
                        Color.Transparent
                    ),
                    center = Offset(w * (0.76f - beamShift * 0.1f), h * 0.52f),
                    radius = w * 0.78f
                )
            )
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        MidnightVoid.copy(alpha = 0.45f),
                        Color.Transparent,
                        MidnightVoid.copy(alpha = 0.92f)
                    )
                )
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Animated Movie Box + TV crest landing directly ON top of the SCREENBUKA text
            Box(
                modifier = Modifier
                    .height(108.dp)
                    .scale(iconsScale.value),
                contentAlignment = Alignment.BottomCenter
            ) {
                // Soft glowing floor reflection under both icons
                Box(
                    modifier = Modifier
                        .width(196.dp)
                        .height(18.dp)
                        .offset(y = 6.dp)
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    Color.Transparent,
                                    ElectricBlue.copy(alpha = 0.55f),
                                    PureWhite.copy(alpha = 0.45f),
                                    EmeraldGreen.copy(alpha = 0.55f),
                                    Color.Transparent
                                )
                            ),
                            shape = CircleShape
                        )
                )

                Row(
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Animated Movie Box (Clapperboard + Film Box)
                    MovieBoxGraphic(
                        modifier = Modifier
                            .size(84.dp)
                            .alpha(movieBoxAlpha.value)
                            .offset(y = movieBoxDrop.value.dp)
                    )
                    // Animated Smart TV with live emerald pulse screen
                    TvGraphic(
                        glowAlpha = tvGlow,
                        modifier = Modifier
                            .size(92.dp)
                            .alpha(tvAlpha.value)
                            .offset(y = tvDrop.value.dp)
                    )
                }
            }

            // Razor-sharp glowing horizon line connecting the icons to the text
            Box(
                modifier = Modifier
                    .width(230.dp)
                    .height(3.dp)
                    .clip(CircleShape)
                    .alpha(textAlpha.value)
                    .background(
                        Brush.horizontalGradient(
                            listOf(ElectricBlue, PureWhite, EmeraldBright)
                        )
                    )
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Primary Title: SCREENBUKA
            Column(
                modifier = Modifier
                    .alpha(textAlpha.value)
                    .offset(y = textOffsetY.value.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "SCREENBUKA",
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontFamily = OswaldFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 44.sp,
                        letterSpacing = 4.sp,
                        brush = Brush.horizontalGradient(
                            listOf(PureWhite, SkyGlow, PureWhite)
                        )
                    ),
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .width(22.dp)
                            .height(2.dp)
                            .background(ElectricBlue, CircleShape)
                    )
                    Text(
                        text = "MOVIE HQ",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontFamily = OutfitFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            letterSpacing = 6.sp
                        ),
                        color = EmeraldBright
                    )
                    Box(
                        modifier = Modifier
                            .width(22.dp)
                            .height(2.dp)
                            .background(EmeraldGreen, CircleShape)
                    )
                }
            }

            Spacer(modifier = Modifier.height(44.dp))

            // Sleek Gradient Loading Bar
            Box(
                modifier = Modifier
                    .width(190.dp)
                    .height(5.dp)
                    .clip(CircleShape)
                    .background(PureWhite.copy(alpha = 0.14f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(loadingProgress.value.coerceIn(0.06f, 1f))
                        .height(5.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.horizontalGradient(
                                listOf(ElectricBlue, PureWhite, EmeraldGreen)
                            )
                        )
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "Loading latest premieres…",
                style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 0.8.sp),
                color = IceMist.copy(alpha = 0.85f),
                modifier = Modifier.alpha(textAlpha.value)
            )
        }
    }
}

@Composable
private fun MovieBoxGraphic(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        // Movie Box body (deep royal blue with crisp white rim)
        val boxTop = h * 0.34f
        val boxHeight = h * 0.58f
        drawRoundRect(
            brush = Brush.verticalGradient(
                listOf(ElectricBlue, RoyalBlueDeep)
            ),
            topLeft = Offset(w * 0.08f, boxTop),
            size = Size(w * 0.84f, boxHeight),
            cornerRadius = CornerRadius(w * 0.12f, w * 0.12f)
        )
        drawRoundRect(
            color = PureWhite,
            topLeft = Offset(w * 0.08f, boxTop),
            size = Size(w * 0.84f, boxHeight),
            cornerRadius = CornerRadius(w * 0.12f, w * 0.12f),
            style = Stroke(width = w * 0.04f)
        )

        // Hinged Clapperboard lid angled slightly open above the movie box
        val lidPath = Path().apply {
            moveTo(w * 0.06f, boxTop - h * 0.04f)
            lineTo(w * 0.86f, boxTop - h * 0.24f)
            lineTo(w * 0.91f, boxTop - h * 0.08f)
            lineTo(w * 0.11f, boxTop + h * 0.10f)
            close()
        }
        drawPath(path = lidPath, color = PureWhite)
        drawPath(
            path = lidPath,
            color = MidnightVoid,
            style = Stroke(width = w * 0.03f)
        )

        // Emerald green diagonal stripes on clapper lid
        val stripe1 = Path().apply {
            moveTo(w * 0.24f, boxTop - h * 0.08f)
            lineTo(w * 0.36f, boxTop - h * 0.11f)
            lineTo(w * 0.39f, boxTop + h * 0.03f)
            lineTo(w * 0.27f, boxTop + h * 0.06f)
            close()
        }
        val stripe2 = Path().apply {
            moveTo(w * 0.50f, boxTop - h * 0.15f)
            lineTo(w * 0.62f, boxTop - h * 0.18f)
            lineTo(w * 0.65f, boxTop - h * 0.04f)
            lineTo(w * 0.53f, boxTop - h * 0.01f)
            close()
        }
        drawPath(stripe1, EmeraldGreen)
        drawPath(stripe2, EmeraldGreen)

        // Film strip holes inside the box
        for (i in 0..2) {
            val cx = w * (0.28f + i * 0.22f)
            drawRoundRect(
                color = PureWhite.copy(alpha = 0.92f),
                topLeft = Offset(cx - w * 0.06f, boxTop + boxHeight * 0.42f),
                size = Size(w * 0.12f, boxHeight * 0.18f),
                cornerRadius = CornerRadius(w * 0.03f, w * 0.03f)
            )
        }
        // Subtle green highlight bar at bottom of box
        drawRoundRect(
            color = EmeraldBright,
            topLeft = Offset(w * 0.20f, boxTop + boxHeight * 0.74f),
            size = Size(w * 0.60f, boxHeight * 0.10f),
            cornerRadius = CornerRadius(w * 0.05f, w * 0.05f)
        )
    }
}

@Composable
private fun TvGraphic(
    glowAlpha: Float,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        // TV antennas
        drawLine(
            color = PureWhite,
            start = Offset(w * 0.36f, h * 0.06f),
            end = Offset(w * 0.47f, h * 0.24f),
            strokeWidth = w * 0.042f,
            cap = StrokeCap.Round
        )
        drawLine(
            color = EmeraldBright,
            start = Offset(w * 0.66f, h * 0.08f),
            end = Offset(w * 0.53f, h * 0.24f),
            strokeWidth = w * 0.042f,
            cap = StrokeCap.Round
        )
        drawCircle(
            color = EmeraldBright,
            radius = w * 0.052f,
            center = Offset(w * 0.66f, h * 0.08f)
        )
        drawCircle(
            color = ElectricBlue,
            radius = w * 0.048f,
            center = Offset(w * 0.36f, h * 0.06f)
        )

        // TV Outer Cabinet
        val bodyTop = h * 0.24f
        val bodyHeight = h * 0.58f
        drawRoundRect(
            color = PureWhite,
            topLeft = Offset(w * 0.05f, bodyTop),
            size = Size(w * 0.90f, bodyHeight),
            cornerRadius = CornerRadius(w * 0.12f, w * 0.12f)
        )
        // TV Inner Screen with animated Blue + Green glow
        val screenPad = w * 0.08f
        drawRoundRect(
            brush = Brush.linearGradient(
                listOf(
                    MidnightVoid,
                    ElectricBlue.copy(alpha = 0.72f * glowAlpha),
                    EmeraldGreen.copy(alpha = 0.58f * glowAlpha)
                )
            ),
            topLeft = Offset(w * 0.05f + screenPad, bodyTop + screenPad),
            size = Size(w * 0.90f - screenPad * 2, bodyHeight - screenPad * 2),
            cornerRadius = CornerRadius(w * 0.08f, w * 0.08f)
        )

        // Play Triangle right in the middle of the TV screen
        val playPath = Path().apply {
            val cx = w * 0.50f
            val cy = bodyTop + bodyHeight * 0.50f
            moveTo(cx - w * 0.09f, cy - h * 0.11f)
            lineTo(cx + w * 0.13f, cy)
            lineTo(cx - w * 0.09f, cy + h * 0.11f)
            close()
        }
        drawPath(playPath, color = PureWhite)

        // TV Live indicator dot
        drawCircle(
            color = EmeraldBright.copy(alpha = glowAlpha),
            radius = w * 0.036f,
            center = Offset(w * 0.80f, bodyTop + bodyHeight * 0.22f)
        )

        // Sleek TV stand legs
        drawLine(
            color = PureWhite,
            start = Offset(w * 0.30f, bodyTop + bodyHeight),
            end = Offset(w * 0.22f, h * 0.92f),
            strokeWidth = w * 0.05f,
            cap = StrokeCap.Round
        )
        drawLine(
            color = PureWhite,
            start = Offset(w * 0.70f, bodyTop + bodyHeight),
            end = Offset(w * 0.78f, h * 0.92f),
            strokeWidth = w * 0.05f,
            cap = StrokeCap.Round
        )
    }
}
