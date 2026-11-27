package mw.ac.must.fixedassets.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import mw.ac.must.fixedassets.R
import mw.ac.must.fixedassets.ui.components.AppTextField
import mw.ac.must.fixedassets.ui.components.FieldError
import mw.ac.must.fixedassets.ui.components.LabeledField
import mw.ac.must.fixedassets.ui.components.PrimaryButton
import mw.ac.must.fixedassets.ui.components.SystemBarIcons
import mw.ac.must.fixedassets.ui.icons.AppIcons
import mw.ac.must.fixedassets.ui.theme.AppColors

@Composable
fun SignInScreen(
    error: String?,
    busy: Boolean,
    onSignIn: (staffId: String, password: String) -> Unit,
    onEdit: () -> Unit = {},
) {
    SystemBarIcons(darkIcons = true)
    var staffId by rememberSaveable { mutableStateOf("") }
    // Not rememberSaveable: the password must never be written into Android's saved screen state.
    var password by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }
    var attempted by remember { mutableStateOf(false) }
    val failed = error != null
    val focusManager = LocalFocusManager.current

    fun submit() {
        if (busy) return
        attempted = true
        if (staffId.isBlank() || password.isBlank()) return
        focusManager.clearFocus()
        onSignIn(staffId, password)
    }

    Column(
        Modifier
            .fillMaxSize()
            .background(Color.White)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
            .padding(horizontal = 24.dp),
    ) {
        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
        ) {
            Spacer(Modifier.height(40.dp))
            Image(
                painter = painterResource(R.drawable.must_crest),
                contentDescription = "Malawi University of Science and Technology crest",
                contentScale = ContentScale.Fit,
                modifier = Modifier.size(72.dp),
            )
            Spacer(Modifier.height(28.dp))
            Text(
                "Fixed Asset Register",
                color = AppColors.Ink,
                fontSize = 28.sp,
                lineHeight = 34.sp,
                fontWeight = FontWeight.Bold,
            )
            Spacer(Modifier.height(8.dp))
            Text(
                "Sign in with your staff ID to audit or register assets.",
                color = AppColors.InkSecondary,
                fontSize = 16.sp,
                lineHeight = 22.sp,
            )
            Spacer(Modifier.height(40.dp))

            LabeledField(
                label = "Staff ID",
                error = if (attempted && staffId.isBlank()) "Enter your staff ID" else null,
            ) {
                AppTextField(
                    value = staffId,
                    onValueChange = {
                        staffId = it.take(32)
                        onEdit()
                    },
                    isError = (attempted && staffId.isBlank()) || failed,
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Characters,
                        keyboardType = KeyboardType.Ascii,
                        imeAction = ImeAction.Next,
                    ),
                    keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) }),
                )
            }
            Spacer(Modifier.height(16.dp))
            LabeledField(
                label = "Password",
                error = if (attempted && password.isBlank()) "Enter your password" else null,
            ) {
                AppTextField(
                    value = password,
                    onValueChange = {
                        password = it.take(128)
                        onEdit()
                    },
                    isError = (attempted && password.isBlank()) || failed,
                    visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = { submit() }),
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
            }
            if (failed) {
                Spacer(Modifier.height(4.dp))
                FieldError(error)
            }
            Spacer(Modifier.height(24.dp))
        }

        // Top padding keeps a gap above the button when the keyboard pushes it up under the fields.
        PrimaryButton(text = "Sign in", onClick = { submit() }, loading = busy, modifier = Modifier.padding(top = 12.dp))
        Text(
            "Trouble signing in? Contact the asset office.",
            color = AppColors.InkSecondary,
            fontSize = 14.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp, bottom = 24.dp),
        )
    }
}
