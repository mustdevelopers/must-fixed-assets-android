package mw.ac.must.fixedassets.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import mw.ac.must.fixedassets.data.Asset
import mw.ac.must.fixedassets.ui.Formats
import mw.ac.must.fixedassets.ui.components.AppTopBar
import mw.ac.must.fixedassets.ui.components.DetailRow
import mw.ac.must.fixedassets.ui.components.DetailSection
import mw.ac.must.fixedassets.ui.components.OutlineActionButton
import mw.ac.must.fixedassets.ui.components.PrimaryButton
import mw.ac.must.fixedassets.ui.components.StatusChip
import mw.ac.must.fixedassets.ui.components.SystemBarIcons
import mw.ac.must.fixedassets.ui.icons.AppIcons
import mw.ac.must.fixedassets.ui.theme.AppColors
import mw.ac.must.fixedassets.ui.theme.MonoFamily
import java.time.LocalDate

@Composable
fun AssetFoundScreen(
    asset: Asset,
    onBack: () -> Unit,
    onHome: () -> Unit,
    onConfirmPresent: () -> Unit,
    saving: Boolean = false,
) {
    SystemBarIcons(darkIcons = true)
    val lastAudited = asset.lastAuditedOn
    val auditedToday = lastAudited == LocalDate.now()

    Column(
        Modifier
            .fillMaxSize()
            .background(AppColors.Canvas),
    ) {
        Column(
            Modifier
                .background(Color.White)
                .statusBarsPadding(),
        ) {
            AppTopBar(title = "Asset found", onBack = onBack) {
                IconButton(onClick = onHome) {
                    Icon(AppIcons.House, contentDescription = "Home", tint = AppColors.InkSecondary, modifier = Modifier.size(24.dp))
                }
            }
            HorizontalDivider(thickness = 1.dp, color = AppColors.Border)
        }

        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 20.dp),
        ) {
            // Summary card
            Column(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color.White)
                    .padding(20.dp),
            ) {
                Text(asset.tag, color = AppColors.PrimaryText, fontSize = 15.sp, fontFamily = MonoFamily)
                Spacer(Modifier.height(4.dp))
                Text(asset.name, color = AppColors.Ink, fontSize = 26.sp, lineHeight = 32.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(4.dp))
                Text(asset.categoryLine, color = AppColors.InkSecondary, fontSize = 16.sp)
                Spacer(Modifier.height(16.dp))
                Row {
                    Icon(
                        AppIcons.MapPin,
                        contentDescription = "Location",
                        tint = AppColors.InkSecondary,
                        modifier = Modifier
                            .padding(top = 1.dp)
                            .size(20.dp),
                    )
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(asset.roomLine, color = AppColors.Ink, fontSize = 16.sp)
                        Text(asset.site, color = AppColors.InkSecondary, fontSize = 16.sp)
                    }
                }
                Spacer(Modifier.height(16.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    StatusChip(text = asset.condition, background = AppColors.PrimarySoft, content = AppColors.PrimaryText)
                    when {
                        lastAudited == null ->
                            StatusChip(text = "Never audited", background = AppColors.WarningSoft, content = AppColors.Warning)
                        auditedToday ->
                            StatusChip(text = "Audited today", background = AppColors.PrimarySoft, content = AppColors.PrimaryText)
                        else ->
                            StatusChip(text = "Audited ${Formats.date(lastAudited)}", background = AppColors.Canvas, content = AppColors.InkSecondary)
                    }
                }
            }

            Spacer(Modifier.height(24.dp))
            DetailSection(
                title = "Ownership",
                rows = listOf(
                    DetailRow("Department", asset.department),
                    DetailRow("Custodian", asset.custodian.ifBlank { "—" }),
                ),
            )
            Spacer(Modifier.height(24.dp))
            DetailSection(
                title = "Identification",
                rows = listOf(
                    DetailRow("Serial number", asset.serialNumber.ifBlank { "—" }, mono = true),
                    DetailRow("Asset tag", asset.tag, mono = true),
                ),
            )
            if (asset.purchaseDate != null || asset.cost != null) {
                Spacer(Modifier.height(24.dp))
                DetailSection(
                    title = "Financial",
                    rows = listOf(
                        DetailRow("Purchase date", asset.purchaseDate?.let { Formats.date(it) } ?: "—"),
                        DetailRow("Cost", asset.cost?.let { Formats.money(it) } ?: "—"),
                    ),
                )
            }
            Spacer(Modifier.height(24.dp))
            DetailSection(
                title = "Record",
                rows = listOf(
                    DetailRow("Registered", Formats.date(asset.registeredOn)),
                    DetailRow("Registered by", asset.registeredBy),
                ),
            )
        }

        Column(
            Modifier
                .fillMaxWidth()
                .background(Color.White),
        ) {
            HorizontalDivider(thickness = 1.dp, color = AppColors.Border)
            Column(
                Modifier
                    .navigationBarsPadding()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                PrimaryButton(
                    text = if (auditedToday) "Audit recorded" else "Confirm asset is present",
                    onClick = onConfirmPresent,
                    enabled = !auditedToday,
                    leadingIcon = AppIcons.CircleCheck,
                    loading = saving,
                )
                OutlineActionButton(
                    text = "Scan another asset",
                    onClick = onBack,
                    leadingIcon = AppIcons.ScanBarcode,
                )
            }
        }
    }
}
