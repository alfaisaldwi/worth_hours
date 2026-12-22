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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.elumi.worthhours.R
import com.elumi.worthhours.core.common.Fmt
import com.elumi.worthhours.core.common.displayItemName
import com.elumi.worthhours.core.common.displayProfileName
import com.elumi.worthhours.core.designsystem.Accent
import com.elumi.worthhours.core.designsystem.Green
import com.elumi.worthhours.core.designsystem.Hr
import com.elumi.worthhours.core.designsystem.Ink
import com.elumi.worthhours.core.designsystem.ListRow
import com.elumi.worthhours.core.designsystem.Ty
import com.elumi.worthhours.core.designsystem.WorthDialog
import com.elumi.worthhours.feature.history.domain.model.Item
import com.elumi.worthhours.feature.history.domain.model.Status

@Composable
private fun statusText(s: Status) = when (s) {
    Status.SKIPPED -> stringResource(R.string.not_buy)
    Status.BOUGHT -> stringResource(R.string.status_bought)
    Status.WAITING -> stringResource(R.string.status_waiting)
}
@Composable
private fun statusColor(s: Status): Color = when (s) { Status.SKIPPED -> Green; Status.BOUGHT -> Ink; Status.WAITING -> Accent }

@Composable
private fun ItemRows(items: List<Item>, onWaiting: (Item) -> Unit) {
    if (items.isEmpty()) Text(stringResource(R.string.empty_history), style = Ty.small, modifier = Modifier.padding(top = 12.dp))
    val unnamed = stringResource(R.string.unnamed_item)
    items.forEach {
        ListRow(
            displayItemName(it.name, unnamed),
            stringResource(R.string.item_work_summary, Fmt.rupiah(it.price, false), Fmt.hours(it.hours)),
            statusText(it.status), statusColor(it.status),
            onClick = if (it.status == Status.WAITING) ({ onWaiting(it) }) else null,
        )
    }
}

@Composable
private fun ResolveDialog(item: Item?, onDismiss: () -> Unit, onResolve: (String, Status) -> Unit) {
    if (item == null) return
    WorthDialog(
        title = stringResource(R.string.resolve_title, displayItemName(item.name, stringResource(R.string.unnamed_item))),
        onDismiss = onDismiss,
        primaryText = stringResource(R.string.buy),
        onPrimary = { onResolve(item.id, Status.BOUGHT); onDismiss() },
        secondaryText = stringResource(R.string.not_buy),
        onSecondary = { onResolve(item.id, Status.SKIPPED); onDismiss() },
    ) {
        Text(stringResource(R.string.item_work_summary, Fmt.rupiah(item.price), Fmt.hours(item.hours)), style = Ty.small)
    }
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
            Text(stringResource(R.string.savings_month, Fmt.monthName().uppercase()), style = Ty.kicker)
            Spacer(Modifier.height(8.dp))
            Text(Fmt.rupiahShort(state.savedAmount), style = Ty.big)
            Spacer(Modifier.height(6.dp))
            Text(stringResource(R.string.savings_summary, Fmt.hours(state.savedHours)), style = Ty.small)
        }
        Column {
            Text(stringResource(R.string.latest_records), style = Ty.kicker)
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
            Text(stringResource(R.string.history_profile, displayProfileName(state.profileName, stringResource(R.string.default_profile_name)).uppercase()), style = Ty.kicker)
            Spacer(Modifier.height(8.dp))
            Text(stringResource(R.string.all_records), style = Ty.h1)
        }
        Column {
            Hr()
            ItemRows(state.items) { resolving = it }
        }
    }
    ResolveDialog(resolving, { resolving = null }, onResolve)
}
