package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// Light Colors (Natural Tones)
val PrimaryLight = Color(0xFF6750A4)               // Natural royal mauve
val SecondaryLight = Color(0xFF041E49)             // Solid navy slate
val TertiaryLight = Color(0xFF2E7D32)              // Soft moss green
val BackgroundLight = Color(0xFFF7F2FA)            // Cream lilac background
val SurfaceLight = Color(0xFFFFFFFF)               // Pure white surface
val SurfaceVariantLight = Color(0xFFF3EDF7)        // Muted mauve active background
val OnSurfaceVariantLight = Color(0xFF49454F)      // Dark slate text
val PrimaryContainerLight = Color(0xFFEADDFF)      // Rounded active fill
val OnPrimaryContainerLight = Color(0xFF21005D)    // Accent contrast text
val SecondaryContainerLight = Color(0xFFD3E3FD)    // Soft sky blue highlight/FAB
val OnSecondaryContainerLight = Color(0xFF041E49)  // Dark sky text
val OutlineLight = Color(0xFFCAC4D0)               // Light slate border

// Dark Colors (Natural Tones Dark Slate/Forest vibe)
val PrimaryDark = Color(0xFFD0BCFF)                // Pastel M3 Lavender
val SecondaryDark = Color(0xFFA8C7FA)              // Pastel Sky-blue
val TertiaryDark = Color(0xFF81C784)               // Sage green accent
val BackgroundDark = Color(0xFF1B1A1E)             // Charcoal dark stone background
val SurfaceDark = Color(0xFF252427)                // Soft black coal surface
val SurfaceVariantDark = Color(0xFF302E32)         // Slate active border fill
val BorderDark = Color(0xFF49454F)                 // Slate division line

// System Alerts
val EncryptedMessageColor = Color(0xFF2E7D32)      // Verified secure green
val DecryptedMessageColor = Color(0xFF6750A4)      // Professional amethyst
val WarningAlertColor = Color(0xFFFFB300)

/**
 * Maps any user ID to a balanced Natural Tones (Pastel + Dark text) avatar color scheme.
 */
fun getAvatarColors(userId: String): Pair<Color, Color> {
    return when {
        userId.contains("sarah") || userId.contains("jenkins") -> Pair(Color(0xFFD1E4FF), Color(0xFF003366))
        userId.contains("david") || userId.contains("chen") -> Pair(Color(0xFFFFDAD6), Color(0xFF410002))
        userId.contains("elena") || userId.contains("rostova") -> Pair(Color(0xFFE2E2E6), Color(0xFF44474E))
        userId == "me" || userId.contains("alex") || userId.contains("mercer") -> Pair(Color(0xFFEADDFF), Color(0xFF21005D))
        else -> {
            val hash = Math.abs(userId.hashCode())
            when (hash % 3) {
                0 -> Pair(Color(0xFFD1E4FF), Color(0xFF003366))
                1 -> Pair(Color(0xFFFFDAD6), Color(0xFF410002))
                else -> Pair(Color(0xFFE2E2E6), Color(0xFF44474E))
            }
        }
    }
}


