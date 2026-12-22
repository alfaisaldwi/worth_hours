package com.elumi.worthhours.feature.calculator.presentation

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.elumi.worthhours.R
import com.elumi.worthhours.core.common.Fmt
import com.elumi.worthhours.core.common.displayProfileName
import com.elumi.worthhours.core.designsystem.Chip
import com.elumi.worthhours.core.designsystem.ChipLine
import com.elumi.worthhours.core.designsystem.Hr
import com.elumi.worthhours.core.designsystem.Muted
import com.elumi.worthhours.core.designsystem.MoneyField
import com.elumi.worthhours.core.designsystem.OutlineButton
import com.elumi.worthhours.core.designsystem.PrimaryButton
import com.elumi.worthhours.core.designsystem.Ty
import com.elumi.worthhours.core.designsystem.UnderlineText
import com.elumi.worthhours.core.designsystem.WorthDialog
import com.elumi.worthhours.feature.calculator.domain.WorkCostCalculator
import com.elumi.worthhours.feature.history.domain.model.Status
import kotlinx.coroutines.launch

@Composable
fun CalculatorScreen(
    state: CalculatorUiState,
    snack: SnackbarHostState,
    onPrice: (Long) -> Unit,
    onName: (String) -> Unit,
    onDecision: (Status) -> Unit,
    onPhoto: (Uri) -> Unit,
    onSelectProfile: (String) -> Unit,
) {
    val profile = state.profile ?: return
    val scope = rememberCoroutineScope()
    var picker by remember { mutableStateOf(false) }
    var confirmPurchase by remember { mutableStateOf(false) }
    val gallery = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) onPhoto(uri)
    }
    fun openGallery() {
        gallery.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
    }
    fun decide(status: Status, message: String) {
        onDecision(status)
        scope.launch { snack.showSnackbar(message) }
    }

    val hours = if (state.price > 0) WorkCostCalculator.hoursFor(state.price, profile) else 0.0
    val defaultProfileName = stringResource(R.string.default_profile_name)
    val skippedMessage = stringResource(R.string.skipped_snackbar, Fmt.rupiah(state.price))
    val savedMessage = stringResource(R.string.saved_tomorrow)
    val boughtMessage = stringResource(R.string.recorded_bought)
    Column(
        Modifier.fillMaxSize().statusBarsPadding().imePadding().verticalScroll(rememberScrollState())
            .padding(start = 24.dp, end = 24.dp, top = 32.dp, bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(22.dp),
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(displayProfileName(profile.name, defaultProfileName), style = Ty.small)
            Text(stringResource(R.string.change), style = Ty.small, modifier = Modifier.clickable { picker = true }.padding(vertical = 4.dp))
        }
        Text(stringResource(R.string.calc_title), style = Ty.h1)

        Column {
            Text(stringResource(R.string.calc_section_price), style = Ty.kicker)
            Spacer(Modifier.height(6.dp))
            MoneyField(state.price, onPrice, stringResource(R.string.price_label))
            Spacer(Modifier.height(8.dp))
            UnderlineText(
                state.itemName, onName, stringResource(R.string.item_name_optional), stringResource(R.string.item_name_label),
                style = Ty.body, keyboard = KeyboardOptions(keyboardType = KeyboardType.Text),
            )
            Spacer(Modifier.height(12.dp))
            Chip(stringResource(R.string.choose_price_photo)) { openGallery() }
        }
        Hr()
        Column {
            Text(stringResource(R.string.calc_section_result), style = Ty.kicker)
            Spacer(Modifier.height(8.dp))
            if (state.price > 0) {
                Text(stringResource(R.string.work_time_intro), style = Ty.small)
                Text(Fmt.hours(hours), style = Ty.hero)
                Text(
                    stringResource(
                        R.string.result_summary,
                        Fmt.days(WorkCostCalculator.daysFor(hours, profile)),
                        Fmt.percent(WorkCostCalculator.percentOfSalary(state.price, profile)),
                    ),
                    style = Ty.small,
                )
            } else {
                Text("—", style = Ty.hero.copy(color = ChipLine))
                Text(stringResource(R.string.enter_price), style = Ty.small)
            }
        }
        Column {
            Text(stringResource(R.string.calc_section_decision), style = Ty.kicker)
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                PrimaryButton(stringResource(R.string.buy), Modifier.weight(1f), state.price > 0) { confirmPurchase = true }
                OutlineButton(stringResource(R.string.not_buy), Modifier.weight(1f), state.price > 0) {
                    decide(Status.SKIPPED, skippedMessage)
                }
            }
            TextButton(
                onClick = { decide(Status.WAITING, savedMessage) },
                enabled = state.price > 0, modifier = Modifier.fillMaxWidth(),
            ) { Text(stringResource(R.string.think_24_hours), style = Ty.label.copy(color = Muted, textDecoration = TextDecoration.Underline)) }
        }
    }

    if (picker) {
        WorthDialog(
            title = stringResource(R.string.select_profile),
            onDismiss = { picker = false },
            primaryText = stringResource(R.string.close),
            onPrimary = { picker = false },
        ) {
            Column(Modifier.heightIn(max = 320.dp).verticalScroll(rememberScrollState())) {
                state.profiles.forEach { p ->
                    Row(
                        Modifier.fillMaxWidth()
                            .clickable { onSelectProfile(p.id); picker = false }
                            .padding(vertical = 14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(displayProfileName(p.name, defaultProfileName), style = if (p.id == profile.id) Ty.bodyBold else Ty.body)
                        if (p.id == profile.id) Text("✓", style = Ty.bodyBold)
                    }
                    Hr()
                }
            }
        }
    }
    if (confirmPurchase) {
        val questions = listOf(
            stringResource(R.string.question_need),
            stringResource(R.string.question_same),
            stringResource(R.string.question_next_week),
            stringResource(R.string.question_often),
            stringResource(R.string.question_other_goals),
        )
        val first = ((state.price % questions.size).toInt()).coerceAtLeast(0)
        WorthDialog(
            title = stringResource(R.string.before_buy),
            onDismiss = { confirmPurchase = false },
            primaryText = stringResource(R.string.buy_anyway),
            onPrimary = { confirmPurchase = false; decide(Status.BOUGHT, boughtMessage) },
            secondaryText = stringResource(R.string.think_first),
            onSecondary = { confirmPurchase = false; decide(Status.WAITING, savedMessage) },
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(stringResource(R.string.equivalent_work_time, Fmt.hours(hours)), style = Ty.bodyBold)
                Text(questions[first], style = Ty.body)
                Text(questions[(first + 1) % questions.size], style = Ty.body)
            }
        }
    }
}
