package com.example.ui

import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.AccentLime
import com.example.ui.theme.AuroraDeepIndigo
import com.example.ui.theme.AuroraMauve
import com.example.ui.theme.AuroraPeach
import com.example.ui.theme.AuroraViolet
import com.example.ui.theme.BorderGlassBright
import com.example.ui.theme.BorderHairline
import com.example.ui.theme.CardSurfaceBottom
import com.example.ui.theme.CardSurfaceTop
import com.example.ui.theme.GlassButtonBg
import com.example.ui.theme.ObsidianBase
import com.example.ui.theme.OutfitFontFamily
import com.example.ui.theme.PlusJakartaFontFamily
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun AboutScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBase)
            .testTag("about_screen")
    ) {
        // Same Twilight Aurora background as Home, softened and subtly blurred for effortless reading
        val blurModifier = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            Modifier.blur(26.dp)
        } else {
            Modifier
        }

        Spacer(
            modifier = Modifier
                .fillMaxSize()
                .then(blurModifier)
                .drawWithCache {
                    val w = size.width
                    val h = size.height
                    val baseWash = Brush.verticalGradient(
                        colorStops = arrayOf(
                            0.0f to AuroraDeepIndigo.copy(alpha = 0.80f),
                            0.34f to AuroraDeepIndigo.copy(alpha = 0.36f),
                            0.62f to ObsidianBase,
                            1.0f to ObsidianBase
                        )
                    )
                    val violetCenter = Offset(w * 0.16f, h * 0.10f)
                    val violetRadius = w * 0.92f
                    val violetGlow = Brush.radialGradient(
                        colors = listOf(
                            AuroraViolet.copy(alpha = 0.56f),
                            AuroraMauve.copy(alpha = 0.22f),
                            Color.Transparent
                        ),
                        center = violetCenter,
                        radius = violetRadius
                    )
                    val peachCenter = Offset(w * 0.92f, h * 0.14f)
                    val peachRadius = w * 0.84f
                    val peachGlow = Brush.radialGradient(
                        colors = listOf(
                            AuroraPeach.copy(alpha = 0.58f),
                            AuroraMauve.copy(alpha = 0.28f),
                            Color.Transparent
                        ),
                        center = peachCenter,
                        radius = peachRadius
                    )
                    val mauveCenter = Offset(w * 0.50f, h * 0.30f)
                    val mauveRadius = w * 0.72f
                    val mauveGlow = Brush.radialGradient(
                        colors = listOf(
                            AuroraMauve.copy(alpha = 0.24f),
                            Color.Transparent
                        ),
                        center = mauveCenter,
                        radius = mauveRadius
                    )

                    onDrawBehind {
                        drawRect(brush = baseWash)
                        drawCircle(brush = violetGlow, radius = violetRadius, center = violetCenter)
                        drawCircle(brush = peachGlow, radius = peachRadius, center = peachCenter)
                        drawCircle(brush = mauveGlow, radius = mauveRadius, center = mauveCenter)
                    }
                }
        )

        // Subtle dark frosted readability veil
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(ObsidianBase.copy(alpha = 0.38f))
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Clean top bar with circular frosted glass back button
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 520.dp)
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("about_back_button")
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(GlassButtonBg)
                            .border(1.dp, BorderGlassBright, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = stringResource(R.string.action_back),
                            tint = TextPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.about_title),
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontFamily = OutfitFontFamily,
                        fontWeight = FontWeight.SemiBold
                    ),
                    color = TextPrimary
                )
            }

            // Focused, narrow, scrollable editorial reading column
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp, vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                val cardShape = RoundedCornerShape(28.dp)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 420.dp)
                        .clip(cardShape)
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    CardSurfaceTop.copy(alpha = 0.86f),
                                    CardSurfaceBottom.copy(alpha = 0.92f)
                                )
                            )
                        )
                        .border(1.dp, BorderGlassBright, cardShape)
                        .padding(horizontal = 24.dp, vertical = 26.dp)
                ) {
                    // App identity badge
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.vector_icon),
                            contentDescription = stringResource(R.string.app_name),
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(46.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .border(1.dp, BorderGlassBright, RoundedCornerShape(14.dp))
                        )
                        Column {
                            Text(
                                text = stringResource(R.string.app_name),
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontFamily = OutfitFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 18.sp
                                ),
                                color = TextPrimary
                            )
                            Text(
                                text = "Academic Companion",
                                style = MaterialTheme.typography.labelSmall,
                                color = AccentLime
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(22.dp))

                    // Headline
                    Text(
                        text = stringResource(R.string.about_headline),
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontFamily = OutfitFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 24.sp,
                            lineHeight = 31.sp,
                            letterSpacing = (-0.3).sp
                        ),
                        color = TextPrimary
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    val bodyStyle = MaterialTheme.typography.bodyLarge.copy(
                        fontFamily = PlusJakartaFontFamily,
                        fontSize = 14.5.sp,
                        lineHeight = 23.sp,
                        letterSpacing = 0.1.sp
                    )

                    Text(
                        text = stringResource(R.string.about_paragraph_1),
                        style = bodyStyle,
                        color = TextPrimary.copy(alpha = 0.88f)
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = stringResource(R.string.about_paragraph_2),
                        style = bodyStyle,
                        color = TextSecondary
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = stringResource(R.string.about_paragraph_3),
                        style = bodyStyle,
                        color = TextSecondary
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    // Subtle editorial hairline divider
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(1.dp)
                            .background(BorderHairline)
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    // Version, Department, Semester metadata
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        AboutMetaRow(
                            label = stringResource(R.string.about_label_version),
                            value = stringResource(R.string.about_value_version)
                        )
                        AboutMetaRow(
                            label = stringResource(R.string.about_label_department),
                            value = stringResource(R.string.about_value_department)
                        )
                        AboutMetaRow(
                            label = stringResource(R.string.about_label_semester),
                            value = stringResource(R.string.about_value_semester)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

@Composable
private fun AboutMetaRow(
    label: String,
    value: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium.copy(
                fontFamily = PlusJakartaFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.5.sp
            ),
            color = TextPrimary
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium.copy(
                fontFamily = PlusJakartaFontFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 13.5.sp
            ),
            color = TextSecondary
        )
    }
}
