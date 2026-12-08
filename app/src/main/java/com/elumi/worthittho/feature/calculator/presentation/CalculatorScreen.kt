package com.elumi.worthittho.feature.calculator.presentation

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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.elumi.worthittho.core.common.Fmt
import com.elumi.worthittho.core.designsystem.Bg
import com.elumi.worthittho.core.designsystem.Chip
import com.elumi.worthittho.core.designsystem.ChipLine
import com.elumi.worthittho.core.designsystem.Hr
import com.elumi.worthittho.core.designsystem.Muted
import com.elumi.worthittho.core.designsystem.MoneyField
import com.elumi.worthittho.core.designsystem.OutlineButton
import com.elumi.worthittho.core.designsystem.PrimaryButton
import com.elumi.worthittho.core.designsystem.Ty
import com.elumi.worthittho.core.designsystem.UnderlineText
import com.elumi.worthittho.feature.calculator.domain.WorkCostCalculator
import com.elumi.worthittho.feature.history.domain.model.Status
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
    Column(
        Modifier.fillMaxSize().statusBarsPadding().imePadding().verticalScroll(rememberScrollState())
            .padding(start = 24.dp, end = 24.dp, top = 32.dp, bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(22.dp),
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(profile.name, style = Ty.small)
            Text("Ubah", style = Ty.small, modifier = Modifier.clickable { picker = true }.padding(vertical = 4.dp))
        }
        Text("Mau beli apa hari ini?", style = Ty.h1)

        Column {
            Text("01 · HARGA", style = Ty.kicker)
            Spacer(Modifier.height(6.dp))
            MoneyField(state.price, onPrice, "Harga barang")
            Spacer(Modifier.height(8.dp))
            UnderlineText(
                state.itemName, onName, "Nama barang (opsional)", "Nama barang",
                style = Ty.body, keyboard = KeyboardOptions(keyboardType = KeyboardType.Text),
            )
            Spacer(Modifier.height(12.dp))
            Chip("🖼️ Pilih foto label harga") { openGallery() }
        }
        Hr()
        Column {
            Text("02 · HASIL", style = Ty.kicker)
            Spacer(Modifier.height(8.dp))
            if (state.price > 0) {
                Text("Kamu perlu kerja sekitar", style = Ty.small)
                Text(Fmt.hours(hours), style = Ty.hero)
                Text(
                    "atau ${Fmt.days(WorkCostCalculator.daysFor(hours, profile))} · " +
                        "${Fmt.percent(WorkCostCalculator.percentOfSalary(state.price, profile))} dari gaji sebulan",
                    style = Ty.small,
                )
            } else {
                Text("—", style = Ty.hero.copy(color = ChipLine))
                Text("Ketik harga barang di atas.", style = Ty.small)
            }
        }
        Column {
            Text("03 · KEPUTUSAN", style = Ty.kicker)
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                PrimaryButton("Beli", Modifier.weight(1f), state.price > 0) { decide(Status.BOUGHT, "Dicatat: dibeli.") }
                OutlineButton("Tidak jadi", Modifier.weight(1f), state.price > 0) {
                    decide(Status.SKIPPED, "Hebat! ${Fmt.rupiah(state.price)} berhasil kamu tahan.")
                }
            }
            TextButton(
                onClick = { decide(Status.WAITING, "Disimpan. Pikirkan lagi besok.") },
                enabled = state.price > 0, modifier = Modifier.fillMaxWidth(),
            ) { Text("Pikir dulu 24 jam", style = Ty.label.copy(color = Muted, textDecoration = TextDecoration.Underline)) }
        }
    }

    if (picker) {
        AlertDialog(
            onDismissRequest = { picker = false }, containerColor = Bg,
            title = { Text("Pilih profil", style = Ty.bodyBold) },
            text = {
                Column {
                    state.profiles.forEach { p ->
                        Text(
                            p.name + if (p.id == profile.id) "  ✓" else "", style = Ty.body,
                            modifier = Modifier.fillMaxWidth()
                                .clickable { onSelectProfile(p.id); picker = false }.padding(vertical = 14.dp),
                        )
                    }
                }
            },
            confirmButton = { TextButton(onClick = { picker = false }) { Text("Tutup", style = Ty.label) } },
        )
    }
}
