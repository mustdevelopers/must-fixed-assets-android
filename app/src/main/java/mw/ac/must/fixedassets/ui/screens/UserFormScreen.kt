package mw.ac.must.fixedassets.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.Role as SemanticsRole
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import mw.ac.must.fixedassets.data.Role
import mw.ac.must.fixedassets.data.UserDraft
import mw.ac.must.fixedassets.ui.Formats
import mw.ac.must.fixedassets.ui.components.AppTextField
import mw.ac.must.fixedassets.ui.components.AppTopBar
import mw.ac.must.fixedassets.ui.components.LabeledField
import mw.ac.must.fixedassets.ui.components.PrimaryButton
import mw.ac.must.fixedassets.ui.components.SystemBarIcons
import mw.ac.must.fixedassets.ui.icons.AppIcons
import mw.ac.must.fixedassets.ui.theme.AppColors

/**
 * Admin only: create a login for someone, or change an existing one
 * (name, role, new password, whether they can sign in).
 */
@Composable
fun UserFormScreen(
    draft: UserDraft,
    isEditingSelf: Boolean,
    onBack: () -> Unit,
    onSave: () -> Unit,
    saving: Boolean = false,
) {
    SystemBarIcons(darkIcons = true)
    val show = draft.showErrors
    val focusManager = LocalFocusManager.current
    var showPassword by remember { mutableStateOf(false) }
    val editing = draft.editing

    Column(
        Modifier
            .fillMaxSize()
            .background(AppColors.Canvas)
            .imePadding(),
    ) {
        Column(
            Modifier
                .background(Color.White)
                .statusBarsPadding(),
        ) {
            AppTopBar(title = if (draft.isNew) "Add user" else "Edit user", onBack = { if (!saving) onBack() })
            HorizontalDivider(thickness = 1.dp, color = AppColors.Border)
        }

        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(start = 20.dp, end = 20.dp, bottom = 24.dp),
        ) {
            SectionTitle("Login details")
            Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
                LabeledField(label = "Full name", required = true, error = draft.nameError.takeIf { show }) {
                    AppTextField(
                        value = draft.name,
                        onValueChange = { draft.name = it.take(100) },
                        placeholder = "e.g. Chikondi Banda",
                        isError = show && draft.nameError != null,
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.Words,
                            imeAction = ImeAction.Next,
                        ),
                        keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) }),
                    )
                }

                if (draft.isNew) {
                    LabeledField(label = "Staff ID", required = true, error = draft.staffIdError.takeIf { show }) {
                        AppTextField(
                            value = draft.staffId,
                            // Don't change the case while typing: rewriting the text mid-composition
                            // makes some keyboards drop letters. It's upper-cased when saved.
                            onValueChange = { draft.staffId = it.take(32) },
                            placeholder = "e.g. MUST003",
                            mono = true,
                            isError = show && draft.staffIdError != null,
                            keyboardOptions = KeyboardOptions(
                                capitalization = KeyboardCapitalization.Characters,
                                keyboardType = KeyboardType.Ascii,
                                imeAction = ImeAction.Next,
                            ),
                            keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) }),
                        )
                    }
                } else {
                    LabeledField(label = "Staff ID") {
                        Text(draft.staffId, color = AppColors.Ink, fontSize = 16.sp)
                        Text(
                            "The staff ID is the login name, so it can’t be changed.",
                            color = AppColors.InkMuted,
                            fontSize = 14.sp,
                            modifier = Modifier.padding(top = 4.dp),
                        )
                    }
                }

                LabeledField(
                    label = if (draft.isNew) "Password" else "New password",
                    required = draft.isNew,
                    error = draft.passwordError.takeIf { show },
                ) {
                    AppTextField(
                        value = draft.password,
                        onValueChange = { draft.password = it.take(UserDraft.MAX_PASSWORD) },
                        placeholder = if (draft.isNew) "At least ${UserDraft.MIN_PASSWORD} characters" else "Leave blank to keep the current one",
                        isError = show && draft.passwordError != null,
                        visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
                        trailing = {
                            IconButton(onClick = { showPassword = !showPassword }) {
                                Icon(
                                    if (showPassword) AppIcons.EyeOff else AppIcons.Eye,
                                    contentDescription = if (showPassword) "Hide password" else "Show password",
                                    tint = AppColors.InkSecondary,
                                    modifier = Modifier.size(22.dp),
                                )
                            }
                        },
                    )
                    if (!(show && draft.passwordError != null)) {
                        Text(
                            "Give this password to the person so they can sign in.",
                            color = AppColors.InkMuted,
                            fontSize = 14.sp,
                            modifier = Modifier.padding(top = 6.dp),
                        )
                    }
                }
            }

            SectionTitle("Role")
            Column(
                Modifier.selectableGroup(),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Role.entries.forEach { role ->
                    RoleOption(
                        role = role,
                        selected = draft.role == role,
                        enabled = !isEditingSelf,
                        onSelect = { draft.role = role },
                    )
                }
            }
            if (isEditingSelf) Note("You can’t change your own role. Ask another admin.")

            if (!draft.isNew) {
                SectionTitle("Access")
                AccessToggle(
                    active = draft.active,
                    enabled = !isEditingSelf,
                    onChange = { draft.active = it },
                )
                if (isEditingSelf) Note("You can’t turn off your own account.")
                if (editing?.createdOn != null) {
                    Note(
                        buildString {
                            append("Created ${Formats.date(editing.createdOn)}")
                            if (!editing.createdBy.isNullOrBlank()) append(" by ${editing.createdBy}")
                            append(".")
                        },
                    )
                }
            }
        }

        Column(
            Modifier
                .fillMaxWidth()
                .background(Color.White),
        ) {
            HorizontalDivider(thickness = 1.dp, color = AppColors.Border)
            PrimaryButton(
                text = if (draft.isNew) "Create account" else "Save changes",
                onClick = {
                    focusManager.clearFocus()
                    onSave()
                },
                leadingIcon = if (draft.isNew) AppIcons.UserPlus else null,
                loading = saving,
                modifier = Modifier
                    .navigationBarsPadding()
                    .padding(20.dp),
            )
        }
    }
}

@Composable
private fun SectionTitle(title: String) {
    Text(
        title,
        color = AppColors.Ink,
        fontSize = 20.sp,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier.padding(top = 24.dp, bottom = 16.dp),
    )
}

@Composable
private fun Note(text: String) {
    Text(
        text,
        color = AppColors.InkMuted,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        modifier = Modifier.padding(top = 8.dp, start = 4.dp),
    )
}

@Composable
private fun RoleOption(role: Role, selected: Boolean, enabled: Boolean, onSelect: () -> Unit) {
    val shape = RoundedCornerShape(12.dp)
    Row(
        Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(if (selected) AppColors.PrimarySoft else Color.White)
            .border(if (selected) 1.5.dp else 1.dp, if (selected) AppColors.PrimaryText else AppColors.Border, shape)
            .selectable(selected = selected, enabled = enabled, role = SemanticsRole.RadioButton, onClick = onSelect)
            .padding(horizontal = 8.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RadioButton(
            selected = selected,
            onClick = null,
            enabled = enabled,
            colors = RadioButtonDefaults.colors(selectedColor = AppColors.PrimaryText),
            modifier = Modifier.padding(horizontal = 8.dp),
        )
        Column(Modifier.weight(1f)) {
            Text(role.label, color = AppColors.Ink, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(2.dp))
            Text(role.description, color = AppColors.InkSecondary, fontSize = 14.sp, lineHeight = 19.sp)
        }
    }
}

@Composable
private fun AccessToggle(active: Boolean, enabled: Boolean, onChange: (Boolean) -> Unit) {
    val shape = RoundedCornerShape(12.dp)
    Row(
        Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(Color.White)
            .border(1.dp, AppColors.Border, shape)
            .toggleable(value = active, enabled = enabled, role = SemanticsRole.Switch, onValueChange = onChange)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text("Can sign in", color = AppColors.Ink, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(2.dp))
            Text(
                if (active) "This person can use the app." else "Turned off: this person can’t sign in.",
                color = if (active) AppColors.InkSecondary else AppColors.Danger,
                fontSize = 14.sp,
            )
        }
        Spacer(Modifier.width(12.dp))
        Switch(
            checked = active,
            onCheckedChange = null,
            enabled = enabled,
            colors = SwitchDefaults.colors(
                checkedTrackColor = AppColors.Primary,
                checkedThumbColor = Color.White,
            ),
        )
    }
}
