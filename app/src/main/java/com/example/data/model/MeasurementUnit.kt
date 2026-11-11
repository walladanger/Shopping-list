package com.example.data.model

enum class MeasurementUnit(
    val label: String,
    val pluralLabel: String,
    val defaultWeightInOz: Double,
    val isWeightOrVolume: Boolean
) {
    OZ("oz", "oz", 1.0, true),
    LB("lb", "lbs", 16.0, true),
    PIECES("piece", "pieces", 4.0, false),
    GALLON("gallon", "gallons", 128.0, true),
    CAN("can", "cans", 15.0, true),
    LOAF("loaf", "loaves", 20.0, true),
    BOTTLE("bottle", "bottles", 16.0, true),
    BOX("box", "boxes", 16.0, true),
    HEAD("head", "heads", 16.0, false),
    DOZEN("dozen", "dozen", 24.0, false),
    BUNCH("bunch", "bunches", 8.0, false),
    PKG("pkg", "pkgs", 16.0, true);

    companion object {
        fun fromString(unit: String?): MeasurementUnit {
            if (unit == null) return PIECES
            val clean = unit.trim().lowercase()
            return entries.find {
                it.label.equals(clean, ignoreCase = true) ||
                it.pluralLabel.equals(clean, ignoreCase = true) ||
                it.name.equals(clean, ignoreCase = true)
            } ?: when {
                clean.startsWith("lb") -> LB
                clean.startsWith("oz") -> OZ
                clean.startsWith("gal") -> GALLON
                clean.startsWith("can") -> CAN
                clean.startsWith("loaf") || clean.startsWith("loav") -> LOAF
                clean.startsWith("box") -> BOX
                clean.startsWith("doz") -> DOZEN
                clean.startsWith("head") -> HEAD
                clean.startsWith("bunch") -> BUNCH
                clean.startsWith("pkg") || clean.startsWith("pack") -> PKG
                else -> PIECES
            }
        }
    }
}
