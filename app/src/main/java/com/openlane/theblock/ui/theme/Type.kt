package com.openlane.theblock.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.openlane.theblock.R

val Poppins = FontFamily(
    Font(R.font.poppins_medium, FontWeight.Medium),
    Font(R.font.poppins_semibold, FontWeight.SemiBold),
    Font(R.font.poppins_bold, FontWeight.Bold),
)

val SchibstedGrotesk = FontFamily(
    Font(R.font.schibsted_grotesk_regular, FontWeight.Normal),
    Font(R.font.schibsted_grotesk_medium, FontWeight.Medium),
    Font(R.font.schibsted_grotesk_semibold, FontWeight.SemiBold),
)

private fun poppins(weight: FontWeight, size: Int, lineHeight: Int) =
    TextStyle(fontFamily = Poppins, fontWeight = weight, fontSize = size.sp, lineHeight = lineHeight.sp)

private fun schibsted(weight: FontWeight, size: Int, lineHeight: Int) =
    TextStyle(fontFamily = SchibstedGrotesk, fontWeight = weight, fontSize = size.sp, lineHeight = lineHeight.sp)

val Typography = Typography(
    displaySmall = poppins(FontWeight.Bold, 44, 52).copy(letterSpacing = (-0.5).sp),
    headlineSmall = poppins(FontWeight.SemiBold, 22, 30),
    titleLarge = poppins(FontWeight.SemiBold, 20, 28),
    titleMedium = poppins(FontWeight.SemiBold, 18, 24),
    titleSmall = poppins(FontWeight.SemiBold, 16, 22),
    labelLarge = poppins(FontWeight.SemiBold, 16, 24),
    bodyLarge = schibsted(FontWeight.Normal, 16, 24),
    bodyMedium = schibsted(FontWeight.Normal, 14, 20),
    bodySmall = schibsted(FontWeight.Normal, 13, 18),
    labelMedium = schibsted(FontWeight.Medium, 14, 20),
    labelSmall = schibsted(FontWeight.Medium, 12, 16),
)

val DetailTitleStyle = poppins(FontWeight.SemiBold, 26, 32)
val CompactLabelStyle = poppins(FontWeight.SemiBold, 13, 24)
val CardTitleStyle = schibsted(FontWeight.Normal, 15, 24)
