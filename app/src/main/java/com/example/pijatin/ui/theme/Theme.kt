package com.example.pijatin.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import com.example.pijatin.R

// Warna tema mode terang
private val LightColorScheme = lightColorScheme(
    primary = Sage,
    onPrimary = Color.White,
    primaryContainer = SageMuda,
    onPrimaryContainer = SageGelap,
    secondary = Terakota,
    onSecondary = Color.White,
    secondaryContainer = TerakotaMuda,
    onSecondaryContainer = TerakotaGelap,
    tertiary = Pasir,
    onTertiary = Color.White,
    tertiaryContainer = PasirMuda,
    onTertiaryContainer = PasirGelap,
    background = LatarTerang,
    onBackground = TeksTerang,
    surface = LatarTerang,
    onSurface = TeksTerang,
    surfaceVariant = KartuLembut,
    onSurfaceVariant = TeksSamarTerang,
    surfaceContainerLowest = KartuTerang,
    surfaceContainerLow = KartuTerang,
    surfaceContainer = KartuLembut,
    surfaceContainerHigh = KartuLembut,
    surfaceContainerHighest = KartuTerang,
    outline = GarisTerang,
    outlineVariant = GarisTerang,
    error = Merah,
    onError = Color.White,
    errorContainer = MerahMuda,
    onErrorContainer = MerahGelap
)

// Warna tema mode gelap
private val DarkColorScheme = darkColorScheme(
    primary = SageTerang,
    onPrimary = SageGelap,
    primaryContainer = SageMalam,
    onPrimaryContainer = SageMuda,
    secondary = TerakotaTerang,
    onSecondary = TerakotaGelap,
    secondaryContainer = TerakotaMalam,
    onSecondaryContainer = TerakotaMuda,
    tertiary = PasirTerang,
    onTertiary = PasirGelap,
    tertiaryContainer = Pasir,
    onTertiaryContainer = PasirMuda,
    background = LatarGelap,
    onBackground = TeksGelap,
    surface = LatarGelap,
    onSurface = TeksGelap,
    surfaceVariant = KartuLembutGelap,
    onSurfaceVariant = TeksSamarGelap,
    surfaceContainerLowest = KartuGelap,
    surfaceContainerLow = KartuGelap,
    surfaceContainer = KartuLembutGelap,
    surfaceContainerHigh = KartuLembutGelap,
    surfaceContainerHighest = KartuGelap,
    outline = GarisGelap,
    outlineVariant = GarisGelap,
    error = MerahTerang,
    onError = MerahGelap,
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

    // Sudut membulat untuk tombol, kolom input, kartu, dan dialog (ukuran dari dimens.xml)
    val bentuk = Shapes(
        extraSmall = RoundedCornerShape(dimensionResource(R.dimen.sudut_kecil)),
        small = RoundedCornerShape(dimensionResource(R.dimen.sudut_sedang)),
        medium = RoundedCornerShape(dimensionResource(R.dimen.sudut_besar)),
        large = RoundedCornerShape(dimensionResource(R.dimen.sudut_besar)),
        extraLarge = RoundedCornerShape(dimensionResource(R.dimen.sudut_sangat_besar))
    )

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = bentuk,
        content = content
    )
}
