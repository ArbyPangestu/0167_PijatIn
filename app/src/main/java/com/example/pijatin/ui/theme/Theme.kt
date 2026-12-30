package com.example.pijatin.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

// Warna tema mode terang
private val LightColorScheme = lightColorScheme(
    primary = Teal,
    onPrimary = Color.White,
    primaryContainer = TealMuda,
    onPrimaryContainer = TealGelap,
    secondary = Cokelat,
    onSecondary = Color.White,
    secondaryContainer = CokelatMuda,
    onSecondaryContainer = CokelatGelap,
    tertiary = Emas,
    onTertiary = Color.Black,
    background = LatarTerang,
    onBackground = TeksTerang,
    surface = LatarTerang,
    onSurface = TeksTerang,
    surfaceContainerHighest = KartuTerang,
    error = Merah,
    errorContainer = MerahMuda,
    onErrorContainer = MerahGelap
)

// Warna tema mode gelap
private val DarkColorScheme = darkColorScheme(
    primary = TealTerang,
    onPrimary = TealGelap,
    primaryContainer = TealMalam,
    onPrimaryContainer = TealMuda,
    secondary = CokelatTerang,
    onSecondary = CokelatGelap,
    secondaryContainer = CokelatMalam,
    onSecondaryContainer = CokelatMuda,
    tertiary = EmasTerang,
    onTertiary = Color.Black,
    background = LatarGelap,
    onBackground = TeksGelap,
    surface = LatarGelap,
    onSurface = TeksGelap,
    surfaceContainerHighest = KartuGelap,
    error = MerahTerang,
    errorContainer = MerahMalam,
    onErrorContainer = MerahMuda
)

@Composable
fun PijatInTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Dimatikan agar warna aplikasi tidak diganti warna wallpaper (Android 12+)
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }

        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
