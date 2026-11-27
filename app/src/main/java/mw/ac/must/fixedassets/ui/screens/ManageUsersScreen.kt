package mw.ac.must.fixedassets.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import mw.ac.must.fixedassets.data.StaffAccount
import mw.ac.must.fixedassets.ui.components.AppTopBar
import mw.ac.must.fixedassets.ui.components.OutlineActionButton
import mw.ac.must.fixedassets.ui.components.PrimaryButton
import mw.ac.must.fixedassets.ui.components.SystemBarIcons
import mw.ac.must.fixedassets.ui.icons.AppIcons
import mw.ac.must.fixedassets.ui.theme.AppColors

/** Admin only: everyone who can sign in to the app, with "Add user" pinned at the bottom. */
@Composable
fun ManageUsersScreen(
    accounts: List<StaffAccount>,
    currentStaffId: String?,
    loading: Boolean,
    error: String?,
    onRetry: () -> Unit,
    onBack: () -> Unit,
    onAdd: () -> Unit,
    onOpen: (staffId: String) -> Unit,
) {
    SystemBarIcons(darkIcons = true)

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
            AppTopBar(title = "Manage users", onBack = onBack)
            HorizontalDivider(thickness = 1.dp, color = AppColors.Border)
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 24.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (accounts.isEmpty()) {
                item {
                    Column(
                        Modifier
                            .fillMaxWidth()
                            .padding(top = 48.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        when {
                            loading -> {
                                CircularProgressIndicator(color = AppColors.PrimaryText)
                                Spacer(Modifier.height(16.dp))
                                Text("Loading users…", color = AppColors.InkSecondary, fontSize = 16.sp)
                            }
                            error != null -> {
                                Text(error, color = AppColors.Ink, fontSize = 16.sp, textAlign = TextAlign.Center)
                                Spacer(Modifier.height(16.dp))
                                OutlineActionButton(text = "Try again", onClick = onRetry)
                            }
                            else -> Text("No users yet.", color = AppColors.InkSecondary, fontSize = 16.sp)
                        }
                    }
                }
                return@LazyColumn
            }
            if (error != null) {
                item {
                    Text(
                        error,
                        color = AppColors.Danger,
                        fontSize = 14.sp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(onClickLabel = "Try again", onClick = onRetry)
                            .padding(start = 4.dp, bottom = 4.dp),
                    )
                }
            }
            item {
                Text(
                    "${accounts.size} ${if (accounts.size == 1) "person" else "people"} can sign in",
                    color = AppColors.InkSecondary,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier
                        .padding(start = 4.dp, bottom = 4.dp)
                        .semantics { heading() },
                )
            }
            items(accounts, key = { it.staffId }) { account ->
                UserRow(
                    account = account,
                    isYou = account.staffId.equals(currentStaffId, ignoreCase = true),
                    onClick = { onOpen(account.staffId) },
                )
            }
        }

        Column(
            Modifier
                .fillMaxWidth()
                .background(Color.White),
        ) {
            HorizontalDivider(thickness = 1.dp, color = AppColors.Border)
            PrimaryButton(
                text = "Add user",
                onClick = onAdd,
                leadingIcon = AppIcons.UserPlus,
                modifier = Modifier
                    .navigationBarsPadding()
                    .padding(20.dp),
            )
        }
    }
}

@Composable
private fun UserRow(account: StaffAccount, isYou: Boolean, onClick: () -> Unit) {
    val shape = RoundedCornerShape(16.dp)
    val user = account.user
    Row(
        Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(Color.White)
            .border(1.dp, AppColors.Border, shape)
            .clickable(onClickLabel = "Edit ${user.name}", onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(if (account.active) AppColors.PrimarySoft else AppColors.Canvas),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                user.initials,
                color = if (account.active) AppColors.PrimaryText else AppColors.InkMuted,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
            )
        }
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(
                if (isYou) "${user.name} (you)" else user.name,
                color = if (account.active) AppColors.Ink else AppColors.InkMuted,
                fontSize = 17.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(2.dp))
            Text(account.staffId, color = AppColors.InkSecondary, fontSize = 15.sp)
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (user.isAdmin) {
                    Pill("Admin", AppColors.PrimarySoft, AppColors.PrimaryText)
                } else {
                    Pill("Staff", AppColors.Canvas, AppColors.InkSecondary)
                }
                if (!account.active) Pill("Turned off", AppColors.DangerSoft, AppColors.Danger)
            }
        }
        Icon(AppIcons.ChevronRight, contentDescription = null, tint = AppColors.InkSecondary, modifier = Modifier.size(22.dp))
    }
}

@Composable
private fun Pill(text: String, background: Color, content: Color) {
    Text(
        text,
        color = content,
        fontSize = 13.sp,
        fontWeight = FontWeight.Medium,
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(background)
            .padding(horizontal = 10.dp, vertical = 3.dp),
    )
}
