package mw.ac.must.fixedassets.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import mw.ac.must.fixedassets.data.RegisterDraft
import mw.ac.must.fixedassets.data.SampleData
import mw.ac.must.fixedassets.ui.CURRENCY
import mw.ac.must.fixedassets.ui.components.AppTextField
import mw.ac.must.fixedassets.ui.components.AppTopBar
import mw.ac.must.fixedassets.ui.components.DateField
import mw.ac.must.fixedassets.ui.components.LabeledField
import mw.ac.must.fixedassets.ui.components.PrimaryButton
import mw.ac.must.fixedassets.ui.components.SelectField
import mw.ac.must.fixedassets.ui.components.SystemBarIcons
import mw.ac.must.fixedassets.ui.icons.AppIcons
import mw.ac.must.fixedassets.ui.theme.AppColors

@Composable
fun RegisterDetailsScreen(
    draft: RegisterDraft,
    onBack: () -> Unit,
    onNext: () -> Unit,
) {
    SystemBarIcons(darkIcons = true)
    val show = draft.showErrors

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
            AppTopBar(title = "Register asset", onBack = onBack) {
                Text("Details", color = AppColors.InkSecondary, fontSize = 15.sp, modifier = Modifier.padding(end = 16.dp))
            }
            HorizontalDivider(thickness = 1.dp, color = AppColors.Border)
        }

        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(start = 20.dp, end = 20.dp, bottom = 24.dp),
        ) {
            FormSection("Asset") {
                LabeledField(label = "Asset name", required = true, error = draft.nameError.takeIf { show }) {
                    AppTextField(
                        value = draft.name,
                        onValueChange = { draft.name = it },
                        placeholder = "e.g. Executive desk, oak",
                        isError = show && draft.nameError != null,
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.Sentences,
                            imeAction = ImeAction.Next,
                        ),
                    )
                }
                LabeledField(label = "Category", required = true, error = draft.categoryError.takeIf { show }) {
                    SelectField(
                        value = draft.category,
                        options = SampleData.categories.keys.toList(),
                        onSelect = { draft.selectCategory(it) },
                        isError = show && draft.categoryError != null,
                    )
                }
                LabeledField(label = "Sub-category") {
                    SelectField(
                        value = draft.subcategory,
                        options = SampleData.categories[draft.category].orEmpty(),
                        onSelect = { draft.subcategory = it },
                        enabled = draft.category.isNotEmpty(),
                        placeholder = if (draft.category.isEmpty()) "Choose a category first" else "",
                    )
                }
                LabeledField(label = "Serial number") {
                    AppTextField(
                        value = draft.serialNumber,
                        onValueChange = { draft.serialNumber = it },
                        placeholder = "As printed on the asset",
                        mono = true,
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.Characters,
                            keyboardType = KeyboardType.Ascii,
                            imeAction = ImeAction.Next,
                        ),
                    )
                }
                LabeledField(label = "Condition") {
                    SelectField(
                        value = draft.condition,
                        options = SampleData.conditions,
                        onSelect = { draft.condition = it },
                    )
                }
            }

            FormSection("Location") {
                LabeledField(label = "Location / site", required = true, error = draft.siteError.takeIf { show }) {
                    SelectField(
                        value = draft.site,
                        options = SampleData.sites.keys.toList(),
                        onSelect = { draft.selectSite(it) },
                        isError = show && draft.siteError != null,
                    )
                }
                LabeledField(label = "Building", required = true, error = draft.buildingError.takeIf { show }) {
                    SelectField(
                        value = draft.building,
                        options = SampleData.sites[draft.site].orEmpty(),
                        onSelect = { draft.building = it },
                        enabled = draft.site.isNotEmpty(),
                        placeholder = if (draft.site.isEmpty()) "Choose a site first" else "",
                        isError = show && draft.buildingError != null,
                    )
                }
                LabeledField(label = "Floor / room") {
                    AppTextField(
                        value = draft.room,
                        onValueChange = { draft.room = it },
                        placeholder = "e.g. Floor 2 · Room 210",
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.Sentences,
                            imeAction = ImeAction.Next,
                        ),
                    )
                }
            }

            FormSection("Ownership") {
                LabeledField(label = "Department", required = true, error = draft.departmentError.takeIf { show }) {
                    SelectField(
                        value = draft.department,
                        options = SampleData.departments,
                        onSelect = { draft.department = it },
                        isError = show && draft.departmentError != null,
                    )
                }
                LabeledField(label = "Custodian") {
                    AppTextField(
                        value = draft.custodian,
                        onValueChange = { draft.custodian = it },
                        placeholder = "Person responsible",
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.Words,
                            imeAction = ImeAction.Next,
                        ),
                    )
                }
            }

            FormSection("Purchase") {
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.Top) {
                    LabeledField(
                        label = "Purchase date",
                        required = true,
                        error = draft.purchaseDateError.takeIf { show },
                        modifier = Modifier.weight(1f),
                    ) {
                        DateField(
                            value = draft.purchaseDate,
                            onChange = { draft.purchaseDate = it },
                            isError = show && draft.purchaseDateError != null,
                        )
                    }
                    LabeledField(
                        label = "Cost ($CURRENCY)",
                        required = true,
                        error = draft.costError.takeIf { show },
                        modifier = Modifier.weight(1f),
                    ) {
                        AppTextField(
                            value = draft.cost,
                            onValueChange = { value -> draft.cost = value.filter { it.isDigit() }.take(12) },
                            placeholder = "0",
                            isError = show && draft.costError != null,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done),
                        )
                    }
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
                text = "Next: scan barcode",
                onClick = {
                    draft.showErrors = true
                    if (draft.isValid) onNext()
                },
                trailingIcon = AppIcons.ArrowRight,
                modifier = Modifier
                    .navigationBarsPadding()
                    .padding(20.dp),
            )
        }
    }
}

@Composable
private fun FormSection(title: String, content: @Composable ColumnScope.() -> Unit) {
    Text(
        title,
        color = AppColors.Ink,
        fontSize = 20.sp,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier.padding(top = 24.dp, bottom = 16.dp),
    )
    Column(verticalArrangement = Arrangement.spacedBy(20.dp), content = content)
}
