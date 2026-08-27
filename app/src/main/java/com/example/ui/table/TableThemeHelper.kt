package com.example.ui.table

import androidx.compose.ui.graphics.Color

data class TableThemeColors(
    val headerBackground: Color,
    val headerTextColor: Color,
    val rowBackgroundPrimary: Color,
    val rowBackgroundAlternate: Color,
    val summaryBackground: Color,
    val summaryTextColor: Color,
    val borderColor: Color,
    val accentColor: Color
)

object TableThemeHelper {
    fun getThemeColors(themeName: String, isDark: Boolean): TableThemeColors {
        return when (themeName.uppercase()) {
            "ZEBRA" -> {
                if (isDark) {
                    TableThemeColors(
                        headerBackground = Color(0xFF1E293B),
                        headerTextColor = Color(0xFFF1F5F9),
                        rowBackgroundPrimary = Color(0xFF0F172A),
                        rowBackgroundAlternate = Color(0xFF1E293B),
                        summaryBackground = Color(0xFF334155),
                        summaryTextColor = Color(0xFF38BDF8),
                        borderColor = Color(0xFF334155),
                        accentColor = Color(0xFF38BDF8)
                    )
                } else {
                    TableThemeColors(
                        headerBackground = Color(0xFFF1F5F9),
                        headerTextColor = Color(0xFF0F172A),
                        rowBackgroundPrimary = Color(0xFFFFFFFF),
                        rowBackgroundAlternate = Color(0xFFF8FAFC),
                        summaryBackground = Color(0xFFE2E8F0),
                        summaryTextColor = Color(0xFF0284C7),
                        borderColor = Color(0xFFE2E8F0),
                        accentColor = Color(0xFF0284C7)
                    )
                }
            }
            "MINT" -> {
                if (isDark) {
                    TableThemeColors(
                        headerBackground = Color(0xFF064E3B),
                        headerTextColor = Color(0xFFECFDF5),
                        rowBackgroundPrimary = Color(0xFF062B20),
                        rowBackgroundAlternate = Color(0xFF0C382B),
                        summaryBackground = Color(0xFF065F46),
                        summaryTextColor = Color(0xFF34D399),
                        borderColor = Color(0xFF047857),
                        accentColor = Color(0xFF10B981)
                    )
                } else {
                    TableThemeColors(
                        headerBackground = Color(0xFFD1FAE5),
                        headerTextColor = Color(0xFF065F46),
                        rowBackgroundPrimary = Color(0xFFFFFFFF),
                        rowBackgroundAlternate = Color(0xFFF0FDF4),
                        summaryBackground = Color(0xFFA7F3D0),
                        summaryTextColor = Color(0xFF047857),
                        borderColor = Color(0xFFA7F3D0),
                        accentColor = Color(0xFF059669)
                    )
                }
            }
            "AZURE" -> {
                if (isDark) {
                    TableThemeColors(
                        headerBackground = Color(0xFF1E3A8A),
                        headerTextColor = Color(0xFFEFF6FF),
                        rowBackgroundPrimary = Color(0xFF0F172A),
                        rowBackgroundAlternate = Color(0xFF172554),
                        summaryBackground = Color(0xFF1E40AF),
                        summaryTextColor = Color(0xFF60A5FA),
                        borderColor = Color(0xFF1D4ED8),
                        accentColor = Color(0xFF3B82F6)
                    )
                } else {
                    TableThemeColors(
                        headerBackground = Color(0xFFDBEAFE),
                        headerTextColor = Color(0xFF1E40AF),
                        rowBackgroundPrimary = Color(0xFFFFFFFF),
                        rowBackgroundAlternate = Color(0xFFEFF6FF),
                        summaryBackground = Color(0xFFBFDBFE),
                        summaryTextColor = Color(0xFF1D4ED8),
                        borderColor = Color(0xFFBFDBFE),
                        accentColor = Color(0xFF2563EB)
                    )
                }
            }
            "CREAM" -> {
                if (isDark) {
                    TableThemeColors(
                        headerBackground = Color(0xFF451A03),
                        headerTextColor = Color(0xFFFEF3C7),
                        rowBackgroundPrimary = Color(0xFF1C1917),
                        rowBackgroundAlternate = Color(0xFF292524),
                        summaryBackground = Color(0xFF78350F),
                        summaryTextColor = Color(0xFFFBBF24),
                        borderColor = Color(0xFF57534E),
                        accentColor = Color(0xFFD97706)
                    )
                } else {
                    TableThemeColors(
                        headerBackground = Color(0xFFFEF3C7),
                        headerTextColor = Color(0xFF78350F),
                        rowBackgroundPrimary = Color(0xFFFFFBEB),
                        rowBackgroundAlternate = Color(0xFFFEF9C3),
                        summaryBackground = Color(0xFFFDE68A),
                        summaryTextColor = Color(0xFF92400E),
                        borderColor = Color(0xFFFDE68A),
                        accentColor = Color(0xFFB45309)
                    )
                }
            }
            "LAVENDER" -> {
                if (isDark) {
                    TableThemeColors(
                        headerBackground = Color(0xFF4C1D95),
                        headerTextColor = Color(0xFFFAF5FF),
                        rowBackgroundPrimary = Color(0xFF18181B),
                        rowBackgroundAlternate = Color(0xFF2E1065),
                        summaryBackground = Color(0xFF581C87),
                        summaryTextColor = Color(0xFFC084FC),
                        borderColor = Color(0xFF6B21A8),
                        accentColor = Color(0xFFA855F7)
                    )
                } else {
                    TableThemeColors(
                        headerBackground = Color(0xFFF3E8FF),
                        headerTextColor = Color(0xFF6B21A8),
                        rowBackgroundPrimary = Color(0xFFFFFFFF),
                        rowBackgroundAlternate = Color(0xFFFAF5FF),
                        summaryBackground = Color(0xFFE9D5FF),
                        summaryTextColor = Color(0xFF7E22CE),
                        borderColor = Color(0xFFE9D5FF),
                        accentColor = Color(0xFF9333EA)
                    )
                }
            }
            "SUNSET" -> {
                if (isDark) {
                    TableThemeColors(
                        headerBackground = Color(0xFF7C2D12),
                        headerTextColor = Color(0xFFFFEDD5),
                        rowBackgroundPrimary = Color(0xFF18181B),
                        rowBackgroundAlternate = Color(0xFF431407),
                        summaryBackground = Color(0xFF9A3412),
                        summaryTextColor = Color(0xFFFB923C),
                        borderColor = Color(0xFFC2410C),
                        accentColor = Color(0xFFF97316)
                    )
                } else {
                    TableThemeColors(
                        headerBackground = Color(0xFFFFEDD5),
                        headerTextColor = Color(0xFF9A3412),
                        rowBackgroundPrimary = Color(0xFFFFFFFF),
                        rowBackgroundAlternate = Color(0xFFFFF7ED),
                        summaryBackground = Color(0xFFFED7AA),
                        summaryTextColor = Color(0xFFC2410C),
                        borderColor = Color(0xFFFED7AA),
                        accentColor = Color(0xFFEA580C)
                    )
                }
            }
            "SLATE" -> {
                if (isDark) {
                    TableThemeColors(
                        headerBackground = Color(0xFF1E293B),
                        headerTextColor = Color(0xFFF8FAFC),
                        rowBackgroundPrimary = Color(0xFF0F172A),
                        rowBackgroundAlternate = Color(0xFF1E293B),
                        summaryBackground = Color(0xFF334155),
                        summaryTextColor = Color(0xFF94A3B8),
                        borderColor = Color(0xFF334155),
                        accentColor = Color(0xFF94A3B8)
                    )
                } else {
                    TableThemeColors(
                        headerBackground = Color(0xFF334155),
                        headerTextColor = Color(0xFFFFFFFF),
                        rowBackgroundPrimary = Color(0xFFFFFFFF),
                        rowBackgroundAlternate = Color(0xFFF1F5F9),
                        summaryBackground = Color(0xFF475569),
                        summaryTextColor = Color(0xFFFFFFFF),
                        borderColor = Color(0xFFCBD5E1),
                        accentColor = Color(0xFF475569)
                    )
                }
            }
            "HIGH_CONTRAST" -> {
                if (isDark) {
                    TableThemeColors(
                        headerBackground = Color(0xFF000000),
                        headerTextColor = Color(0xFFFFFFFF),
                        rowBackgroundPrimary = Color(0xFF000000),
                        rowBackgroundAlternate = Color(0xFF171717),
                        summaryBackground = Color(0xFF262626),
                        summaryTextColor = Color(0xFFFFFFFF),
                        borderColor = Color(0xFF737373),
                        accentColor = Color(0xFFFFFFFF)
                    )
                } else {
                    TableThemeColors(
                        headerBackground = Color(0xFF000000),
                        headerTextColor = Color(0xFFFFFFFF),
                        rowBackgroundPrimary = Color(0xFFFFFFFF),
                        rowBackgroundAlternate = Color(0xFFF5F5F5),
                        summaryBackground = Color(0xFF000000),
                        summaryTextColor = Color(0xFFFFFFFF),
                        borderColor = Color(0xFF000000),
                        accentColor = Color(0xFF000000)
                    )
                }
            }
            else -> { // DEFAULT
                if (isDark) {
                    TableThemeColors(
                        headerBackground = Color(0xFF1E293B),
                        headerTextColor = Color(0xFFF8FAFC),
                        rowBackgroundPrimary = Color(0xFF0F172A),
                        rowBackgroundAlternate = Color(0xFF0F172A),
                        summaryBackground = Color(0xFF1E293B),
                        summaryTextColor = Color(0xFF38BDF8),
                        borderColor = Color(0xFF334155),
                        accentColor = Color(0xFF38BDF8)
                    )
                } else {
                    TableThemeColors(
                        headerBackground = Color(0xFFF8FAFC),
                        headerTextColor = Color(0xFF1E293B),
                        rowBackgroundPrimary = Color(0xFFFFFFFF),
                        rowBackgroundAlternate = Color(0xFFFFFFFF),
                        summaryBackground = Color(0xFFF1F5F9),
                        summaryTextColor = Color(0xFF0284C7),
                        borderColor = Color(0xFFE2E8F0),
                        accentColor = Color(0xFF0284C7)
                    )
                }
            }
        }
    }
}
