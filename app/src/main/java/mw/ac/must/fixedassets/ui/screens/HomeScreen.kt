package mw.ac.must.fixedassets.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import mw.ac.must.fixedassets.data.Asset
import mw.ac.must.fixedassets.data.StaffUser
import mw.ac.must.fixedassets.ui.components.StatRow
import mw.ac.must.fixedassets.ui.components.SystemBarIcons
import mw.ac.must.fixedassets.ui.icons.AppIcons
import mw.ac.must.fixedassets.ui.theme.AppColors

@Composable
fun HomeScreen(
    user: StaffUser?,
    assets: List<Asset>,
    onAudit: () -> Unit,
    onRegister: () -> Unit,
    onSignOut: () -> Unit,
) {
    SystemBarIcons(darkIcons = true)
    val lastRegistered = assets.maxByOrNull { it.registeredOn }

    Column(
        Modifier
            .fillMaxSize()
            .background(AppColors.Canvas)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 24.dp),
    ) {
        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
        ) {
            Spacer(Modifier.height(24.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(AppColors.PrimarySoft),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        user?.initials.orEmpty(),
                        color = AppColors.Primary,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
                Spacer(Modifier.weight(1f))
                Row(
                    Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable(onClick = onSignOut)
                        .padding(horizontal = 8.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(AppIcons.LogOut, contentDescription = null, tint = AppColors.InkSecondary, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Sign out", color = AppColors.InkSecondary, fontSize = 16.sp)
                }
            }

            Spacer(Modifier.height(32.dp))
            Text(
                "Hi ${user?.firstName ?: "there"}, what are you doing today?",
                color = AppColors.Ink,
                fontSize = 28.sp,
                lineHeight = 34.sp,
                fontWeight = FontWeight.Bold,
            )
            Spacer(Modifier.height(32.dp))

            ActionCard(
                filled = true,
                icon = AppIcons.ScanBarcode,
                title = "Audit",
                subtitle = "Scan a tag to look up and verify an asset",
                onClick = onAudit,
            )
            Spacer(Modifier.height(16.dp))
            ActionCard(
                filled = false,
                icon = AppIcons.SquarePlus,
                title = "Register",
                subtitle = "Record a new asset and attach its barcode tag",
                onClick = onRegister,
            )
            Spacer(Modifier.height(24.dp))
        }

        HorizontalDivider(thickness = 1.dp, color = AppColors.Border)
        Spacer(Modifier.height(16.dp))
        StatRow(label = "Assets on the register", value = assets.size.toString())
        Spacer(Modifier.height(8.dp))
        StatRow(label = "Last registered", value = lastRegistered?.name ?: "—")
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun ActionCard(
    filled: Boolean,
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
) {
    val shape = RoundedCornerShape(20.dp)
    val titleColor = if (filled) Color.White else AppColors.Ink
    val subtitleColor = if (filled) Color.White.copy(alpha = 0.85f) else AppColors.InkSecondary
    Column(
        Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(if (filled) AppColors.Primary else Color.White)
            .then(if (filled) Modifier else Modifier.border(1.dp, AppColors.Border, shape))
            .clickable(onClick = onClick)
            .padding(24.dp),
    ) {
        Icon(icon, contentDescription = null, tint = if (filled) Color.White else AppColors.Primary, modifier = Modifier.size(32.dp))
        Spacer(Modifier.height(44.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                title,
                color = titleColor,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f),
            )
            Icon(
                AppIcons.ChevronRight,
                contentDescription = null,
                tint = if (filled) Color.White.copy(alpha = 0.85f) else AppColors.InkSecondary,
                modifier = Modifier.size(24.dp),
            )
        }
        Spacer(Modifier.height(6.dp))
        Text(subtitle, color = subtitleColor, fontSize = 16.sp, lineHeight = 22.sp)
    }
}
