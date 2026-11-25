package mw.ac.must.fixedassets.ui.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.unit.dp

/**
 * Line icons in the style used by the design (24 x 24 grid, 2px round strokes).
 * Built from SVG path data so the app needs no extra icon library.
 */
private fun lineIcon(name: String, vararg paths: String): ImageVector {
    val builder = ImageVector.Builder(
        name = name,
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    )
    paths.forEach { d ->
        builder.addPath(
            pathData = addPathNodes(d),
            fill = null,
            stroke = SolidColor(Color.Black),
            strokeLineWidth = 2f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
        )
    }
    return builder.build()
}

object AppIcons {
    val ChevronLeft: ImageVector by lazy { lineIcon("ChevronLeft", "M15 18l-6-6l6-6") }
    val ChevronRight: ImageVector by lazy { lineIcon("ChevronRight", "M9 18l6-6l-6-6") }
    val ChevronDown: ImageVector by lazy { lineIcon("ChevronDown", "M6 9l6 6l6-6") }
    val ArrowRight: ImageVector by lazy { lineIcon("ArrowRight", "M5 12h14", "M12 5l7 7l-7 7") }

    val LogOut: ImageVector by lazy {
        lineIcon(
            "LogOut",
            "M9 21H5a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h4",
            "M16 17l5-5l-5-5",
            "M21 12H9",
        )
    }

    val Users: ImageVector by lazy {
        lineIcon(
            "Users",
            "M16 21v-2a4 4 0 0 0-4-4H6a4 4 0 0 0-4 4v2",
            "M5 7a4 4 0 1 0 8 0a4 4 0 1 0-8 0",
            "M22 21v-2a4 4 0 0 0-3-3.87",
            "M16 3.13a4 4 0 0 1 0 7.75",
        )
    }

    val UserPlus: ImageVector by lazy {
        lineIcon(
            "UserPlus",
            "M16 21v-2a4 4 0 0 0-4-4H6a4 4 0 0 0-4 4v2",
            "M5 7a4 4 0 1 0 8 0a4 4 0 1 0-8 0",
            "M19 8v6",
            "M22 11h-6",
        )
    }

    val Zap: ImageVector by lazy { lineIcon("Zap", "M13 2L3 14h9l-1 8l10-12h-9l1-8z") }

    val House: ImageVector by lazy {
        lineIcon(
            "House",
            "M3 9l9-7l9 7v11a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2z",
            "M9 22V12h6v10",
        )
    }

    val MapPin: ImageVector by lazy {
        lineIcon(
            "MapPin",
            "M20 10c0 6-8 12-8 12s-8-6-8-12a8 8 0 0 1 16 0z",
            "M15 10a3 3 0 1 1-6 0a3 3 0 1 1 6 0z",
        )
    }

    val CircleCheck: ImageVector by lazy {
        lineIcon(
            "CircleCheck",
            "M22 12a10 10 0 1 1-20 0a10 10 0 1 1 20 0z",
            "M9 12l2 2l4-4",
        )
    }

    val ScanBarcode: ImageVector by lazy {
        lineIcon(
            "ScanBarcode",
            "M3 7V5a2 2 0 0 1 2-2h2",
            "M17 3h2a2 2 0 0 1 2 2v2",
            "M21 17v2a2 2 0 0 1-2 2h-2",
            "M7 21H5a2 2 0 0 1-2-2v-2",
            "M8 7v10",
            "M12 7v10",
            "M17 7v10",
        )
    }

    val SquarePlus: ImageVector by lazy {
        lineIcon(
            "SquarePlus",
            "M5 3h14a2 2 0 0 1 2 2v14a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2z",
            "M8 12h8",
            "M12 8v8",
        )
    }

    val Eye: ImageVector by lazy {
        lineIcon(
            "Eye",
            "M2 12s3-7 10-7s10 7 10 7s-3 7-10 7s-10-7-10-7z",
            "M15 12a3 3 0 1 1-6 0a3 3 0 1 1 6 0z",
        )
    }

    val EyeOff: ImageVector by lazy {
        lineIcon(
            "EyeOff",
            "M9.88 9.88a3 3 0 1 0 4.24 4.24",
            "M10.73 5.08A10.43 10.43 0 0 1 12 5c7 0 10 7 10 7a13.16 13.16 0 0 1-1.67 2.68",
            "M6.61 6.61A13.53 13.53 0 0 0 2 12s3 7 10 7a9.74 9.74 0 0 0 5.39-1.61",
            "M2 2l20 20",
        )
    }

    val Keyboard: ImageVector by lazy {
        lineIcon(
            "Keyboard",
            "M4 4h16a2 2 0 0 1 2 2v12a2 2 0 0 1-2 2H4a2 2 0 0 1-2-2V6a2 2 0 0 1 2-2z",
            "M6 8h.01", "M10 8h.01", "M14 8h.01", "M18 8h.01",
            "M8 12h.01", "M12 12h.01", "M16 12h.01",
            "M7 16h10",
        )
    }

    val SearchX: ImageVector by lazy {
        lineIcon(
            "SearchX",
            "M19 11a8 8 0 1 1-16 0a8 8 0 1 1 16 0z",
            "M21 21l-4.3-4.3",
            "M13.5 8.5l-5 5",
            "M8.5 8.5l5 5",
        )
    }

    val Barcode: ImageVector by lazy {
        lineIcon("Barcode", "M3 5v14", "M8 5v14", "M12 5v14", "M17 5v14", "M21 5v14")
    }

    val Calendar: ImageVector by lazy {
        lineIcon(
            "Calendar",
            "M8 2v4",
            "M16 2v4",
            "M5 4h14a2 2 0 0 1 2 2v14a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2V6a2 2 0 0 1 2-2z",
            "M3 10h18",
        )
    }

    /** The app mark: three stacked boxes. */
    val Boxes: ImageVector by lazy {
        lineIcon(
            "Boxes",
            "M2.97 12.92A2 2 0 0 0 2 14.63v3.24a2 2 0 0 0 .97 1.71l3 1.8a2 2 0 0 0 2.06 0L12 19v-5.5l-5-3l-4.03 2.42z",
            "M7 16.5l-4.74-2.85",
            "M7 16.5l5-3",
            "M7 16.5v5.17",
            "M12 13.5V19l3.97 2.38a2 2 0 0 0 2.06 0l3-1.8a2 2 0 0 0 .97-1.71v-3.24a2 2 0 0 0-.97-1.71L17 10.5l-5 3z",
            "M17 16.5l-5-3",
            "M17 16.5l4.74-2.85",
            "M17 16.5v5.17",
            "M7.97 4.42A2 2 0 0 0 7 6.13v4.37l5 3l5-3V6.13a2 2 0 0 0-.97-1.71l-3-1.8a2 2 0 0 0-2.06 0l-3 1.8z",
            "M12 8L7.26 5.15",
            "M12 8l4.74-2.85",
            "M12 13.5V8",
        )
    }
}
