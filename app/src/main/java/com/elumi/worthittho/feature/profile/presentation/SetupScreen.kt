package com.elumi.worthittho.feature.profile.presentation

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
import androidx.compose.ui.unit.dp
import com.elumi.worthittho.core.common.Fmt
import com.elumi.worthittho.core.designsystem.Chip
import com.elumi.worthittho.core.designsystem.Hr
import com.elumi.worthittho.core.designsystem.Muted
import com.elumi.worthittho.core.designsystem.MoneyField
import com.elumi.worthittho.core.designsystem.PrimaryButton
import com.elumi.worthittho.core.designsystem.Ty
import com.elumi.worthittho.core.designsystem.UnderlineText
import com.elumi.worthittho.feature.calculator.domain.WorkCostCalculator
import com.elumi.worthittho.feature.profile.domain.model.Profile

private val DAY_NAMES = listOf("Sen", "Sel", "Rab", "Kam", "Jum", "Sab", "Min")
private val WEEK5 = setOf(1, 2, 3, 4, 5)
private val WEEK6 = setOf(1, 2, 3, 4, 5, 6)

@Composable
fun SetupScreen(initial: Profile?, askName: Boolean, onSave: (Profile) -> Unit, onCancel: (() -> Unit)?, newId: () -> String) {
    var name by rememberSaveable { mutableStateOf(initial?.name ?: "Kerja Utama") }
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
                Text(if (askName) "PROFIL" else "SETUP", style = Ty.kicker)
                Spacer(Modifier.height(8.dp))
                Text(if (askName) "Data kerja profil ini." else "Isi data kerjamu, sekali saja.", style = Ty.h1)
                Spacer(Modifier.height(8.dp))
                Text("Tersimpan hanya di HP kamu.", style = Ty.small)
            }
            if (askName) {
                Column {
                    Text("Nama profil", style = Ty.label)
                    UnderlineText(name, { name = it }, "Kerja Utama", "Nama profil")
                }
            }
            Column {
                Text("Gaji sebulan (bersih)", style = Ty.label)
                MoneyField(salary, { salary = it }, "Gaji sebulan")
            }
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Hari kerja", style = Ty.label)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Chip("Senin–Jumat", selected = !custom && days == WEEK5) { days = WEEK5; custom = false }
                    Chip("Senin–Sabtu", selected = !custom && days == WEEK6) { days = WEEK6; custom = false }
                    Chip("Pilih sendiri", selected = custom) { custom = true }
                }
                if (custom) {
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        DAY_NAMES.forEachIndexed { i, label ->
                            val n = i + 1
                            Chip(label, Modifier.weight(1f), selected = n in days, compact = true) {
                                days = if (n in days) days - n else days + n
                            }
                        }
                    }
                }
            }
            Column {
                Text("Jam kerja sehari", style = Ty.label)
                Spacer(Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Chip("−", Modifier.width(48.dp), compact = true) { hours = (hours - 0.5).coerceAtLeast(1.0) }
                    Text(Fmt.hoursPerDay(hours), style = Ty.input, modifier = Modifier.padding(horizontal = 18.dp))
                    Chip("+", Modifier.width(48.dp), compact = true) { hours = (hours + 0.5).coerceAtMost(24.0) }
                }
            }
            Hr()
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Bottom) {
                Text("1 jam kerjamu bernilai", style = Ty.small)
                Text(if (valid) Fmt.rupiah(WorkCostCalculator.hourlyRate(draft).toLong()) else "—", style = Ty.value)
            }
        }
        Spacer(Modifier.height(12.dp))
        PrimaryButton("Simpan dan mulai", Modifier.fillMaxWidth(), enabled = valid) {
            onSave(draft.copy(id = initial?.id ?: newId(), name = name.trim().ifBlank { "Kerja Utama" }))
        }
        if (onCancel != null) {
            TextButton(onClick = onCancel, modifier = Modifier.fillMaxWidth()) {
                Text("Batal", style = Ty.label.copy(color = Muted))
            }
        }
    }
}
