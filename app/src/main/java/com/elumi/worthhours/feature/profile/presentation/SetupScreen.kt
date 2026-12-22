package com.elumi.worthhours.feature.profile.presentation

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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.elumi.worthhours.R
import com.elumi.worthhours.core.common.Fmt
import com.elumi.worthhours.core.common.displayProfileName
import com.elumi.worthhours.core.designsystem.Chip
import com.elumi.worthhours.core.designsystem.Hr
import com.elumi.worthhours.core.designsystem.Muted
import com.elumi.worthhours.core.designsystem.MoneyField
import com.elumi.worthhours.core.designsystem.PrimaryButton
import com.elumi.worthhours.core.designsystem.Ty
import com.elumi.worthhours.core.designsystem.UnderlineText
import com.elumi.worthhours.feature.calculator.domain.WorkCostCalculator
import com.elumi.worthhours.feature.profile.domain.model.Profile

private val WEEK5 = setOf(1, 2, 3, 4, 5)
private val WEEK6 = setOf(1, 2, 3, 4, 5, 6)

@Composable
fun SetupScreen(initial: Profile?, askName: Boolean, onSave: (Profile) -> Unit, onCancel: (() -> Unit)?, newId: () -> String) {
    val defaultProfileName = stringResource(R.string.default_profile_name)
    val dayNames = listOf(
        stringResource(R.string.day_mon), stringResource(R.string.day_tue), stringResource(R.string.day_wed),
        stringResource(R.string.day_thu), stringResource(R.string.day_fri), stringResource(R.string.day_sat),
        stringResource(R.string.day_sun),
    )
    var name by rememberSaveable {
        mutableStateOf(initial?.name?.let { displayProfileName(it, defaultProfileName) } ?: defaultProfileName)
    }
    var salary by rememberSaveable { mutableStateOf(initial?.salary ?: 0L) }
    var hours by rememberSaveable { mutableStateOf(initial?.hoursPerDay ?: 8.0) }
    var days by remember { mutableStateOf(initial?.workDays ?: WEEK5) }
    var custom by remember { mutableStateOf(initial?.workDays?.let { it != WEEK5 && it != WEEK6 } ?: false) }

    val draft = Profile(initial?.id ?: "", name, salary, days, hours, initial?.active ?: true)
    val valid = salary > 0 && days.isNotEmpty()

    Column(
        Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().imePadding()
            .padding(start = 24.dp, end = 24.dp, top = 32.dp, bottom = 20.dp),
    ) {
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(22.dp)) {
            Column {
                Text(stringResource(if (askName) R.string.profile_heading else R.string.setup_heading), style = Ty.kicker)
                Spacer(Modifier.height(8.dp))
                Text(stringResource(if (askName) R.string.profile_title else R.string.setup_title), style = Ty.h1)
                Spacer(Modifier.height(8.dp))
                Text(stringResource(R.string.local_only), style = Ty.small)
            }
            if (askName) {
                Column {
                    Text(stringResource(R.string.profile_name), style = Ty.label)
                    UnderlineText(name, { name = it }, defaultProfileName, stringResource(R.string.profile_name))
                }
            }
            Column {
                Text(stringResource(R.string.monthly_net_salary), style = Ty.label)
                MoneyField(salary, { salary = it }, stringResource(R.string.monthly_salary))
            }
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(stringResource(R.string.work_days), style = Ty.label)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Chip(stringResource(R.string.monday_friday), selected = !custom && days == WEEK5) { days = WEEK5; custom = false }
                    Chip(stringResource(R.string.monday_saturday), selected = !custom && days == WEEK6) { days = WEEK6; custom = false }
                    Chip(stringResource(R.string.choose_days), selected = custom) { custom = true }
                }
                if (custom) {
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        dayNames.forEachIndexed { i, label ->
                            val n = i + 1
                            Chip(label, Modifier.weight(1f), selected = n in days, compact = true) {
                                days = if (n in days) days - n else days + n
                            }
                        }
                    }
                }
            }
            Column {
                Text(stringResource(R.string.hours_per_day), style = Ty.label)
                Spacer(Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Chip("−", Modifier.width(48.dp), compact = true) { hours = (hours - 0.5).coerceAtLeast(1.0) }
                    Text(Fmt.hoursPerDay(hours), style = Ty.input, modifier = Modifier.padding(horizontal = 18.dp))
                    Chip("+", Modifier.width(48.dp), compact = true) { hours = (hours + 0.5).coerceAtMost(24.0) }
                }
            }
            Hr()
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Bottom) {
                Text(stringResource(R.string.hourly_worth), style = Ty.small)
                Text(if (valid) Fmt.rupiah(WorkCostCalculator.hourlyRate(draft).toLong()) else "—", style = Ty.value)
            }
        }
        Spacer(Modifier.height(12.dp))
        PrimaryButton(stringResource(R.string.save_and_start), Modifier.fillMaxWidth(), enabled = valid) {
            onSave(draft.copy(id = initial?.id ?: newId(), name = name.trim().ifBlank { defaultProfileName }))
        }
        if (onCancel != null) {
            TextButton(onClick = onCancel, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.cancel), style = Ty.label.copy(color = Muted))
            }
        }
    }
}
