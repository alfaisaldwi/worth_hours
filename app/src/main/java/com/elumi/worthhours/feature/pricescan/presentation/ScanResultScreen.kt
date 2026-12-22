package com.elumi.worthhours.feature.pricescan.presentation

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.elumi.worthhours.R
import com.elumi.worthhours.core.common.Fmt
import com.elumi.worthhours.core.designsystem.Chip
import com.elumi.worthhours.core.designsystem.Hr
import com.elumi.worthhours.core.designsystem.ListRow
import com.elumi.worthhours.core.designsystem.Muted
import com.elumi.worthhours.core.designsystem.OutlineButton
import com.elumi.worthhours.core.designsystem.PrimaryButton
import com.elumi.worthhours.core.designsystem.Ty

@Composable
private fun localizedScanNote(note: String): String = when {
    note == "cicilan per bulan" -> stringResource(R.string.scan_note_installment)
    note == "harga sebelum diskon" -> stringResource(R.string.scan_note_original)
    note == "Harga setelah diskon, terbaca dari foto." -> stringResource(R.string.scan_note_after_discount)
    note == "Terbaca dari foto." -> stringResource(R.string.scan_note_from_photo)
    note == "harga lain di foto" -> stringResource(R.string.scan_note_other)
    note.startsWith("Dihitung dari diskon ") -> {
        val percent = Regex("""\d+""").find(note)?.value?.toIntOrNull()
        if (percent != null) stringResource(R.string.scan_note_computed, percent) else note
    }
    else -> note
}

@Composable
fun ScanResultScreen(state: ScanUi, onUse: (Long) -> Unit, onReject: () -> Unit, onDismiss: () -> Unit) {
    BackHandler(onBack = onDismiss)
    Column(
        Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding()
            .padding(start = 24.dp, end = 24.dp, top = 32.dp, bottom = 20.dp),
        verticalArrangement = Arrangement.spacedBy(22.dp),
    ) {
        Column {
            Text(stringResource(R.string.scan_heading), style = Ty.kicker)
            Spacer(Modifier.height(8.dp))
            val title = when {
                state is ScanUi.Loading -> stringResource(R.string.scan_loading)
                state is ScanUi.Done && state.main != null -> stringResource(R.string.scan_confirm_price)
                state is ScanUi.Done && state.others.isNotEmpty() -> stringResource(R.string.scan_pick_price)
                else -> stringResource(R.string.scan_no_price)
            }
            Text(title, style = Ty.h1)
        }
        if (state is ScanUi.Done) {
            val main = state.main
            if (main != null) {
                Column {
                    Text(Fmt.rupiah(main.amount, space = false), style = Ty.price)
                    Spacer(Modifier.height(6.dp))
                    Text(localizedScanNote(main.note), style = Ty.small)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    PrimaryButton(stringResource(R.string.scan_yes), Modifier.weight(1f)) { onUse(main.amount) }
                    OutlineButton(stringResource(R.string.scan_no), Modifier.weight(1f), onClick = onReject)
                }
            } else if (state.others.isEmpty()) {
                Text(stringResource(R.string.scan_retry_hint), style = Ty.small)
            }
            if (state.others.isNotEmpty()) {
                Column {
                    Text(stringResource(if (main != null) R.string.scan_other_options else R.string.scan_photo_options), style = Ty.label)
                    Spacer(Modifier.height(6.dp))
                    Hr()
                    state.others.forEach { c ->
                        ListRow(Fmt.rupiah(c.amount, space = false), localizedScanNote(c.note), stringResource(R.string.choose), Muted) { onUse(c.amount) }
                    }
                }
            }
        }
        Spacer(Modifier.weight(1f))
        Chip(stringResource(R.string.scan_type_manually), Modifier.align(Alignment.CenterHorizontally), onClick = onDismiss)
    }
}
