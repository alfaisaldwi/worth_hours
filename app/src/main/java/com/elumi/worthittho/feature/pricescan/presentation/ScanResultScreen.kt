package com.elumi.worthittho.feature.pricescan.presentation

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
import androidx.compose.ui.unit.dp
import com.elumi.worthittho.core.common.Fmt
import com.elumi.worthittho.core.designsystem.Chip
import com.elumi.worthittho.core.designsystem.Hr
import com.elumi.worthittho.core.designsystem.ListRow
import com.elumi.worthittho.core.designsystem.Muted
import com.elumi.worthittho.core.designsystem.OutlineButton
import com.elumi.worthittho.core.designsystem.PrimaryButton
import com.elumi.worthittho.core.designsystem.Ty

@Composable
fun ScanResultScreen(state: ScanUi, onUse: (Long) -> Unit, onReject: () -> Unit, onDismiss: () -> Unit) {
    BackHandler(onBack = onDismiss)
    Column(
        Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding()
            .padding(start = 24.dp, end = 24.dp, top = 32.dp, bottom = 20.dp),
        verticalArrangement = Arrangement.spacedBy(22.dp),
    ) {
        Column {
            Text("HASIL FOTO", style = Ty.kicker)
            Spacer(Modifier.height(8.dp))
            val title = when {
                state is ScanUi.Loading -> "Membaca foto…"
                state is ScanUi.Done && state.main != null -> "Apakah ini harga yang harus dibayar?"
                state is ScanUi.Done && state.others.isNotEmpty() -> "Pilih harga yang benar."
                else -> "Harga belum terbaca."
            }
            Text(title, style = Ty.h1)
        }
        if (state is ScanUi.Done) {
            val main = state.main
            if (main != null) {
                Column {
                    Text(Fmt.rupiah(main.amount, space = false), style = Ty.price)
                    Spacer(Modifier.height(6.dp))
                    Text(main.note, style = Ty.small)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    PrimaryButton("Ya, benar", Modifier.weight(1f)) { onUse(main.amount) }
                    OutlineButton("Bukan", Modifier.weight(1f), onClick = onReject)
                }
            } else if (state.others.isEmpty()) {
                Text("Coba foto lagi dengan label lebih dekat dan terang, atau ketik sendiri.", style = Ty.small)
            }
            if (state.others.isNotEmpty()) {
                Column {
                    Text(if (main != null) "Kalau bukan, pilih yang lain" else "Pilihan dari foto", style = Ty.label)
                    Spacer(Modifier.height(6.dp))
                    Hr()
                    state.others.forEach { c ->
                        ListRow(Fmt.rupiah(c.amount, space = false), c.note, "Pilih", Muted) { onUse(c.amount) }
                    }
                }
            }
        }
        Spacer(Modifier.weight(1f))
        Chip("Ketik sendiri", Modifier.align(Alignment.CenterHorizontally), onClick = onDismiss)
    }
}
