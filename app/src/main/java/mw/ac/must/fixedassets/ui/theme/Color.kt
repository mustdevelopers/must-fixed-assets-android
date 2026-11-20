package mw.ac.must.fixedassets.ui.theme

import androidx.compose.ui.graphics.Color

/**
 * Malawi University of Science and Technology brand colours, taken from must.ac.mw
 * (the site's `mustBlue`, `btn-primary` green, `mustRed` and `textGrayOne`) and the crest.
 * Use these exact values; every other colour below is derived from them.
 */
object MustBrand {
    val Green = Color(0xFF55B166)
    val Navy = Color(0xFF10274A)
    val Red = Color(0xFFE62E2D)
    val Gray = Color(0xFFC1C1C1)

    /** Page background on must.ac.mw (`backgroundOne`). */
    val OffWhite = Color(0xFFF6F6F5)
}

object AppColors {
    // MUST green: buttons, the Audit card, focus rings, success.
    val Primary = MustBrand.Green

    /** Text and icons on a green fill. MUST navy keeps them readable (white on this green is too faint). */
    val OnPrimary = MustBrand.Navy
    val PrimaryDisabled = Color(0xFFB5DCBD)

    /** Deeper MUST green for green text and icons on white or light backgrounds. */
    val PrimaryText = Color(0xFF2E7D3E)
    val PrimarySoft = Color(0xFFE6F4E9)

    // MUST navy text, as used for headings on must.ac.mw.
    val Ink = MustBrand.Navy
    val InkSecondary = Color(0xFF4A5568)
    val InkMuted = Color(0xFF64748B)
    val Placeholder = Color(0xFF9CA3AF)

    val Border = MustBrand.Gray
    val Canvas = MustBrand.OffWhite
    val Surface = Color(0xFFFFFFFF)

    val WarningSoft = Color(0xFFFDF1E1)
    val Warning = Color(0xFFBD6724)

    /** Deeper MUST red for error text (the brand red is too light for small text). */
    val Danger = Color(0xFFC81E1E)
    val DangerSoft = Color(0xFFFDECEC)

    // Scanner (dark) screens: MUST navy family, as in the must.ac.mw header and footer.
    val ScannerBg = Color(0xFF0F172A)
    val ScannerChip = Color(0xFF1C2B4A)
    val ScannerBorder = Color(0xFF2D3E51)
    val ScannerDivider = Color(0xFF1E293B)
    val ScannerText = Color(0xFFE2E8F0)
    val ScannerMuted = Color(0xFF94A3B8)
    val ScanLine = MustBrand.Red
    val TagLight = MustBrand.Gray
    val ErrorFrame = MustBrand.Red
    val SuccessFrame = MustBrand.Green
    val TorchOn = Color(0xFFFACC15)
}
