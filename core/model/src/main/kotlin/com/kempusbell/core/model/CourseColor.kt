package com.kempusbell.core.model

/**
 * Course accent colours, stored by name so the palette can be retuned for light/dark/glass
 * themes without a database migration. ARGB values are the light-theme defaults.
 */
enum class CourseColor(val argb: Long) {
    Blue(0xFF3B82F6),
    Violet(0xFF8B5CF6),
    Pink(0xFFEC4899),
    Red(0xFFEF4444),
    Orange(0xFFF97316),
    Amber(0xFFF59E0B),
    Green(0xFF22C55E),
    Teal(0xFF14B8A6),
    Cyan(0xFF06B6D4),
    Slate(0xFF64748B),
}
