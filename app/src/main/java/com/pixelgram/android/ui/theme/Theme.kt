package com.pixelgram.android.ui.theme

import androidx.compose.ui.graphics.toArgb
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import com.pixelgram.android.settings.AppearanceSettings
import com.pixelgram.android.settings.ThemeMode
import com.pixelgram.android.settings.UiStyle
import top.yukonga.miuix.kmp.theme.ColorSchemeMode
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.theme.ThemeController

private val chatSchemes = android.util.LruCache<Pair<Int, Boolean>, ColorScheme>(48)

internal fun chatScheme(seed: Int, dark: Boolean): ColorScheme {
    val key = seed to dark
    return chatSchemes.get(key) ?: com.pixelgram.android.feature.player.schemeFromSeed(seed, dark).also {
        chatSchemes.put(key, it)
    }
}

@Composable
internal fun systemScheme(dark: Boolean): ColorScheme {
    val context = LocalContext.current
    val configuration = androidx.compose.ui.platform.LocalConfiguration.current
    return remember(context, configuration, dark) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (dark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        } else if (dark) PixelDarkScheme else PixelLightScheme
    }
}

/** Map Miuix's Monet scheme onto the Material 3 scheme that all existing screens read. */
@Composable
private fun miuixMaterialScheme(base: ColorScheme): ColorScheme {
    val m = MiuixTheme.colorScheme
    return base.copy(
        primary = m.primary,
        onPrimary = m.onPrimary,
        background = m.surface,
        onBackground = m.onSurface,
        surface = m.surface,
        onSurface = m.onSurface,
        surfaceContainer = m.surface,
        surfaceContainerHigh = m.surface,
        onSurfaceVariant = m.onSurfaceVariantSummary,
        outline = m.onSurfaceVariantSummary.copy(alpha = 0.45f),
        surfaceTint = m.primary,
    )
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun PixelTheme(settings: AppearanceSettings, content: @Composable () -> Unit) {
    val dark = when (settings.themeMode) {
        ThemeMode.System -> isSystemInDarkTheme()
        ThemeMode.Light -> false
        ThemeMode.Dark -> true
    }
    val context = LocalContext.current
    val seed = when {
        settings.wallpaperColors -> settings.wallpaperSeed
        dark && settings.telegramTheme.isNotEmpty() -> settings.telegramDarkSeed
        else -> settings.themeSeed
    }
    val scheme = when {
        settings.monochrome -> if (dark) MonochromeDarkScheme else MonochromeLightScheme
        settings.dynamicColor -> systemScheme(dark)
        seed != 0 -> remember(seed, dark) { chatScheme(seed, dark) }
        dark -> PixelDarkScheme
        else -> PixelLightScheme
    }
    val typography = remember(settings.appFont, settings.emojiStyle, settings.fontStamp) { pixelTypography(AppFonts.family(context, settings.appFont, settings.emojiStyle)) }

    val body = @Composable {
        val effective = if (settings.uiStyle == UiStyle.MIUIX) miuixMaterialScheme(scheme) else scheme
        androidx.compose.runtime.SideEffect {
            com.pixelgram.android.notify.NotificationAccent.save(context, effective.primary.toArgb(), effective.onPrimary.toArgb())
        }
        MaterialExpressiveTheme(
            colorScheme = effective,
            typography = typography,
            motionScheme = MotionScheme.expressive(),
        ) {
            CompositionLocalProvider(
                LocalAvatarShape provides animatedAvatarShape(settings.avatarShape, settings.avatarCorner),
                LocalAvatarKindShapes provides AvatarKinds.associateWith { kind ->
                    androidx.compose.runtime.key(kind) { animatedAvatarShape(settings.kindShapes[kind.name] ?: settings.avatarShape, settings.avatarCorner) }
                },
                LocalDarkTheme provides dark,
                com.pixelgram.android.feature.chat.LocalImportedTheme provides remember(settings.importedTheme, dark) {
                    com.pixelgram.android.settings.ImportedTheme.decode(settings.importedTheme)?.takeIf { it.dark == dark }
                },
                LocalAppearance provides settings,
                LocalUiStyle provides settings.uiStyle,
                content = content,
            )
        }
    }

    if (settings.uiStyle == UiStyle.MIUIX) {
        val controller = remember(settings.dynamicColor, settings.themeSeed, settings.themeMode, dark) {
            val mode = if (settings.dynamicColor) ColorSchemeMode.MonetSystem
                else if (dark) ColorSchemeMode.MonetDark else ColorSchemeMode.MonetLight
            val key: Color? = if (settings.dynamicColor || settings.themeSeed == 0) null else Color(settings.themeSeed)
            ThemeController(
                colorSchemeMode = mode,
                keyColor = key,
                isDark = if (settings.themeMode == ThemeMode.System) null else dark,
            )
        }
        MiuixTheme(controller = controller, content = body)
    } else {
        body()
    }
}

val AvatarKinds = listOf(com.pixelgram.android.td.ChatKind.Private, com.pixelgram.android.td.ChatKind.Bot, com.pixelgram.android.td.ChatKind.Group, com.pixelgram.android.td.ChatKind.Forum, com.pixelgram.android.td.ChatKind.Channel)

@Composable
internal fun animatedAvatarShape(shape: AvatarShape, corner: Int): androidx.compose.ui.graphics.Shape = rememberMorphingShape(shape, corner)
