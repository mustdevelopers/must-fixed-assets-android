package mw.ac.must.fixedassets.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import mw.ac.must.fixedassets.R
import mw.ac.must.fixedassets.ui.components.LogoTile
import mw.ac.must.fixedassets.ui.components.PrimaryButton
import mw.ac.must.fixedassets.ui.components.SystemBarIcons
import mw.ac.must.fixedassets.ui.icons.AppIcons
import mw.ac.must.fixedassets.ui.theme.AppColors

@Composable
fun WelcomeScreen(onGetStarted: () -> Unit) {
    SystemBarIcons(darkIcons = true)
    Column(
        Modifier
            .fillMaxSize()
            .background(Color.White),
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .weight(1f),
        ) {
            Image(
                painter = painterResource(R.drawable.welcome_hero),
                contentDescription = "A staff member scanning the barcode tag on an office printer",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
            Row(
                Modifier
                    .statusBarsPadding()
                    .padding(start = 28.dp, top = 24.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                LogoTile(size = 32.dp, iconSize = 18.dp, corner = 8.dp)
                Spacer(Modifier.width(8.dp))
                Text(
                    "Fixed Asset Register",
                    color = AppColors.Ink,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }

        Column(
            Modifier
                .fillMaxWidth()
                .padding(start = 24.dp, end = 24.dp, top = 28.dp),
        ) {
            Text(
                "Every asset, accounted for.",
                color = AppColors.Ink,
                fontSize = 32.sp,
                lineHeight = 36.sp,
                fontWeight = FontWeight.ExtraBold,
            )
            Spacer(Modifier.height(16.dp))
            Text(
                "Audit and register fixed assets for MUST by scanning their barcode tags.",
                color = AppColors.InkSecondary,
                fontSize = 16.sp,
                lineHeight = 22.sp,
            )
            Spacer(Modifier.height(28.dp))
            FeatureRow(AppIcons.ScanBarcode, "Audit", "scan a tag to pull up the asset and confirm it’s there.")
            Spacer(Modifier.height(16.dp))
            FeatureRow(AppIcons.SquarePlus, "Register", "record a new asset and link it to its barcode.")
        }

        Spacer(Modifier.height(32.dp))
        PrimaryButton(
            text = "Sign in to get started",
            onClick = onGetStarted,
            modifier = Modifier
                .navigationBarsPadding()
                .padding(start = 24.dp, end = 24.dp, bottom = 24.dp),
        )
    }
}

@Composable
private fun FeatureRow(icon: ImageVector, title: String, description: String) {
    Row {
        Icon(
            icon,
            contentDescription = null,
            tint = AppColors.Primary,
            modifier = Modifier
                .padding(top = 1.dp)
                .size(20.dp),
        )
        Spacer(Modifier.width(14.dp))
        Text(
            buildAnnotatedString {
                withStyle(SpanStyle(color = AppColors.Ink, fontWeight = FontWeight.SemiBold)) { append(title) }
                append(" — ")
                append(description)
            },
            color = AppColors.InkSecondary,
            fontSize = 16.sp,
            lineHeight = 22.sp,
        )
    }
}
