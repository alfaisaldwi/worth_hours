package com.elumi.worthhours.feature.history.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.elumi.worthhours.core.common.Fmt
import com.elumi.worthhours.core.designsystem.Accent
import com.elumi.worthhours.core.designsystem.Bg
import com.elumi.worthhours.core.designsystem.Green
import com.elumi.worthhours.core.designsystem.Hr
import com.elumi.worthhours.core.designsystem.Ink
import com.elumi.worthhours.core.designsystem.ListRow
import com.elumi.worthhours.core.designsystem.Ty
import com.elumi.worthhours.feature.history.domain.model.Item
import com.elumi.worthhours.feature.history.domain.model.Status

private fun statusText(s: Status) = when (s) { Status.SKIPPED -> "Tidak jadi"; Status.BOUGHT -> "Dibeli"; Status.WAITING -> "Menunggu" }
private fun statusColor(s: Status): Color = when (s) { Status.SKIPPED -> Green; Status.BOUGHT -> Ink; Status.WAITING -> Accent }

@Composable
private fun ItemRows(items: List<Item>, onWaiting: (Item) -> Unit) {
    if (items.isEmpty()) Text("Belum ada catatan. Mulai dari tab Hitung.", style = Ty.small, modifier = Modifier.padding(top = 12.dp))
    items.forEach {
        ListRow(
            it.name, "${Fmt.rupiah(it.price, false)} · ${Fmt.hours(it.hours)} kerja",
            statusText(it.status), statusColor(it.status),
            onClick = if (it.status == Status.WAITING) ({ onWaiting(it) }) else null,
        )
    }
}

@Composable
private fun ResolveDialog(item: Item?, onDismiss: () -> Unit, onResolve: (String, Status) -> Unit) {
    if (item == null) return
    AlertDialog(
        onDismissRequest = onDismiss, containerColor = Bg,
        title = { Text("Masih mau beli ${item.name}?", style = Ty.bodyBold) },
        text = { Text("${Fmt.rupiah(item.price)} · ${Fmt.hours(item.hours)} kerja", style = Ty.small) },
        confirmButton = { TextButton(onClick = { onResolve(item.id, Status.BOUGHT); onDismiss() }) { Text("Beli", style = Ty.label) } },
        dismissButton = { TextButton(onClick = { onResolve(item.id, Status.SKIPPED); onDismiss() }) { Text("Tidak jadi", style = Ty.label) } },
    )
}

@Composable
fun SavingsScreen(state: HistoryUiState, onResolve: (String, Status) -> Unit) {
    var resolving by remember { mutableStateOf<Item?>(null) }
    Column(
        Modifier.fillMaxSize().statusBarsPadding().verticalScroll(rememberScrollState())
            .padding(start = 24.dp, end = 24.dp, top = 32.dp, bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(22.dp),
    ) {
        Column {
            Text("HEMAT · ${Fmt.monthName().uppercase()}", style = Ty.kicker)
            Spacer(Modifier.height(8.dp))
            Text(Fmt.rupiahShort(state.savedAmount), style = Ty.big)
            Spacer(Modifier.height(6.dp))
            Text("tidak jadi dibelanjakan · setara ${Fmt.hours(state.savedHours)} kerja", style = Ty.small)
        }
        Column {
            Text("CATATAN TERAKHIR", style = Ty.kicker)
            Spacer(Modifier.height(6.dp))
            Hr()
            ItemRows(state.items.take(5)) { resolving = it }
        }
    }
    ResolveDialog(resolving, { resolving = null }, onResolve)
}

@Composable
fun HistoryScreen(state: HistoryUiState, onResolve: (String, Status) -> Unit) {
    var resolving by remember { mutableStateOf<Item?>(null) }
    Column(
        Modifier.fillMaxSize().statusBarsPadding().verticalScroll(rememberScrollState())
            .padding(start = 24.dp, end = 24.dp, top = 32.dp, bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(22.dp),
    ) {
        Column {
            Text("RIWAYAT · ${state.profileName.uppercase()}", style = Ty.kicker)
            Spacer(Modifier.height(8.dp))
            Text("Semua catatan", style = Ty.h1)
        }
        Column {
            Hr()
            ItemRows(state.items) { resolving = it }
        }
    }
    ResolveDialog(resolving, { resolving = null }, onResolve)
}
