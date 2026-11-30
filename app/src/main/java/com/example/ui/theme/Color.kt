package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// High Density Theme - Botanical Warm Palette
val HdPrimaryLight = Color(0xFF386B1F)
val HdOnPrimaryLight = Color(0xFFFFFFFF)
val HdPrimaryContainerLight = Color(0xFFDDE6D3)
val HdOnPrimaryContainerLight = Color(0xFF0C2000)

val HdSecondaryLight = Color(0xFF43493E)
val HdOnSecondaryLight = Color(0xFFFFFFFF)
val HdSecondaryContainerLight = Color(0xFFE2E3D8)
val HdOnSecondaryContainerLight = Color(0xFF1A1C18)

val HdTertiaryLight = Color(0xFF55624C)
val HdOnTertiaryLight = Color(0xFFFFFFFF)
val HdTertiaryContainerLight = Color(0xFFE7E3D1)
val HdOnTertiaryContainerLight = Color(0xFF1F241A)

val HdBackgroundLight = Color(0xFFFDFDF6)
val HdSurfaceLight = Color(0xFFFFFFFF)
val HdSurfaceContainerLight = Color(0xFFF1F1E7)
val HdSurfaceContainerHighLight = Color(0xFFE2E3D8)
val HdSurfaceContainerHighestLight = Color(0xFFDDE6D3)
val HdOnSurfaceLight = Color(0xFF1A1C18)
val HdOnSurfaceVariantLight = Color(0xFF43493E)
val HdOutlineLight = Color(0xFFE2E3D8)
val HdOutlineVariantLight = Color(0xFFF0F1E8)

// Dark Palette for High Density Theme
val HdPrimaryDark = Color(0xFF9DD67D)
val HdOnPrimaryDark = Color(0xFF133800)
val HdPrimaryContainerDark = Color(0xFF225108)
val HdOnPrimaryContainerDark = Color(0xFFB8F397)

val HdSecondaryDark = Color(0xFFC6CCC0)
val HdOnSecondaryDark = Color(0xFF2C332A)
val HdSecondaryContainerDark = Color(0xFF424A3F)
val HdOnSecondaryContainerDark = Color(0xFFE2E8DC)

val HdTertiaryDark = Color(0xFFBACDB0)
val HdOnTertiaryDark = Color(0xFF25341F)
val HdTertiaryContainerDark = Color(0xFF3B4A34)
val HdOnTertiaryContainerDark = Color(0xFFD6E9CC)

val HdBackgroundDark = Color(0xFF111410)
val HdSurfaceDark = Color(0xFF1A1C18)
val HdSurfaceContainerDark = Color(0xFF222620)
val HdSurfaceContainerHighDark = Color(0xFF2C302A)
val HdSurfaceContainerHighestDark = Color(0xFF363B34)
val HdOnSurfaceDark = Color(0xFFE2E3DC)
val HdOnSurfaceVariantDark = Color(0xFFC2C8BC)
val HdOutlineDark = Color(0xFF43493E)
val HdOutlineVariantDark = Color(0xFF2D332A)

// High Density specific metric cards
val MetricMealsBg = Color(0xFFDDE6D3)
val MetricSymptomsBg = Color(0xFFE7E3D1)
val MetricIntensityBg = Color(0xFFF2E0D8)

// The card backgrounds above are fixed light tints. Their foregrounds must be
// fixed as well: theme tokens such as onSurface/onSurfaceVariant turn nearly
// white in dark mode and become unreadable on these light tints (WCAG contrast
// around 1.3:1). These pairs reach >7:1 in both themes.
val MetricCardContent = Color(0xFF1A1C18)
val MetricCardLabel = Color(0xFF43493E)

// Symptom intensity indicators
val SymptomMild = Color(0xFF386B1F)
val SymptomModerate = Color(0xFFB86A1D)
val SymptomSevere = Color(0xFFBA1A1A)
