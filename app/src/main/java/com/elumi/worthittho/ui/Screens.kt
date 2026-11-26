package com.elumi.worthittho.ui

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import com.elumi.worthittho.AppViewModel
import com.elumi.worthittho.ScanUi
import com.elumi.worthittho.data.Item
import com.elumi.worthittho.data.Profile
import com.elumi.worthittho.data.Status
import com.elumi.worthittho.domain.Calc
import com.elumi.worthittho.domain.Fmt
import kotlinx.coroutines.launch
import java.io.File

private val DAY_NAMES = listOf("Sen", "Sel", "Rab", "Kam", "Jum", "Sab", "Min")
private val WEEK5 = setOf(1, 2, 3, 4, 5)
private val WEEK6 = setOf(1, 2, 3, 4, 5, 6)

private fun hoursLabel(h: Double) = if (h % 1.0 == 0.0) "${h.toInt()} jam" else "${h.toString().replace('.', ',')} jam"

/* ---------------------------------------------------------------- 22. ISI DATA */
@Composable
fun SetupScreen(initial: Profile?, askName: Boolean, onSave: (Profile) -> Unit, onCancel: (() -> Unit)?, newId: () -> String) {
    var name by rememberSaveable { mutableStateOf(initial?.name ?: "Kerja Utama") }
    var salary by rememberSaveable { mutableStateOf(initial?.salary ?: 0L) }
    var hours by rememberSaveable { mutableStateOf(initial?.hoursPerDay ?: 8.0) }
    var days by remember { mutableStateOf(initial?.workDays ?: WEEK5) }
    var custom by remember { mutableStateOf(initial?.workDays?.let { it != WEEK5 && it != WEEK6 } ?: false) }

    val draft = Profile(initial?.id ?: "", name, salary, days, hours, true)
    val valid = salary > 0 && days.isNotEmpty()

    Column(Modifier.fillMaxSize().statusBarsPadding().imePadding().padding(start = 24.dp, end = 24.dp, top = 32.dp, bottom = 20.dp)) {
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(22.dp)) {
            Column {
                Text(if (askName) "PROFIL" else "SETUP", style = Ty.kicker)
                Spacer(Modifier.height(8.dp))
                Text(if (initial == null && !askName) "Isi data kerjamu, sekali saja." else "Data kerja profil ini.", style = Ty.h1)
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
                        DAY_NAMES.forEachIndexed { i, d ->
                            val n = i + 1
                            Chip(d, Modifier.weight(1f), selected = n in days, compact = true) {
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
                    Text(hoursLabel(hours), style = Ty.input, modifier = Modifier.padding(horizontal = 18.dp))
                    Chip("+", Modifier.width(48.dp), compact = true) { hours = (hours + 0.5).coerceAtMost(24.0) }
                }
            }
            Hr()
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Bottom) {
                Text("1 jam kerjamu bernilai", style = Ty.small)
                Text(if (valid) Fmt.rupiah(Calc.hourlyRate(draft).toLong()) else "—", style = Ty.value)
            }
        }
        Spacer(Modifier.height(12.dp))
        PrimaryButton("Simpan dan mulai", Modifier.fillMaxWidth(), enabled = valid) {
            onSave(draft.copy(id = initial?.id ?: newId(), name = name.trim().ifBlank { "Kerja Utama" }))
        }
        if (onCancel != null) {
            TextButton(onClick = onCancel, modifier = Modifier.fillMaxWidth()) { Text("Batal", style = Ty.label.copy(color = Muted)) }
        }
    }
}

/* ---------------------------------------------------------------- 23. HITUNG */
@Composable
fun HomeScreen(vm: AppViewModel, profile: Profile, snack: SnackbarHostState) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    val profiles by vm.profiles.collectAsStateWithLifecycleCompat()
    var picker by remember { mutableStateOf(false) }
    var pending by rememberSaveable { mutableStateOf<Uri?>(null) }
    val camera = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { ok ->
        if (ok) pending?.let(vm::onPhoto)
    }
    fun openCamera() {
        val dir = File(ctx.cacheDir, "scans").apply { mkdirs() }
        val uri = FileProvider.getUriForFile(ctx, "${ctx.packageName}.files", File.createTempFile("scan", ".jpg", dir))
        pending = uri; camera.launch(uri)
    }

    val hours = if (vm.price > 0) Calc.hoursFor(vm.price, profile) else 0.0
    fun done(status: Status, msg: String) { vm.record(status); scope.launch { snack.showSnackbar(msg) } }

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
            MoneyField(vm.price, { vm.price = it }, "Harga barang")
            Spacer(Modifier.height(8.dp))
            UnderlineText(
                vm.itemName, { vm.itemName = it }, "Nama barang (opsional)", "Nama barang",
                style = Ty.body, keyboard = androidx.compose.foundation.text.KeyboardOptions(keyboardType = KeyboardType.Text),
            )
            Spacer(Modifier.height(12.dp))
            Chip("📷 Foto label harga") { openCamera() }
        }
        Hr()
        Column {
            Text("02 · HASIL", style = Ty.kicker)
            Spacer(Modifier.height(8.dp))
            if (vm.price > 0) {
                Text("Kamu perlu kerja sekitar", style = Ty.small)
                Text(Fmt.hours(hours), style = Ty.hero)
                Text(
                    "atau ${Fmt.days(Calc.daysFor(hours, profile))} · ${Fmt.percent(Calc.percentOfSalary(vm.price, profile))} dari gaji sebulan",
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
                PrimaryButton("Beli", Modifier.weight(1f), vm.price > 0) { done(Status.BOUGHT, "Dicatat: dibeli.") }
                OutlineButton("Tidak jadi", Modifier.weight(1f), vm.price > 0) {
                    done(Status.SKIPPED, "Hebat! ${Fmt.rupiah(vm.price)} berhasil kamu tahan.")
                }
            }
            TextButton(
                onClick = { done(Status.WAITING, "Disimpan. Pikirkan lagi besok.") }, enabled = vm.price > 0,
                modifier = Modifier.fillMaxWidth(),
            ) { Text("Pikir dulu 24 jam", style = Ty.label.copy(color = Muted, textDecoration = TextDecoration.Underline)) }
        }
    }

    if (picker) {
        AlertDialog(
            onDismissRequest = { picker = false }, containerColor = Bg,
            title = { Text("Pilih profil", style = Ty.bodyBold) },
            text = {
                Column {
                    profiles.forEach { p ->
                        Text(
                            p.name + if (p.id == profile.id) "  ✓" else "", style = Ty.body,
                            modifier = Modifier.fillMaxWidth().clickable { vm.setActive(p.id); picker = false }.padding(vertical = 14.dp),
                        )
                    }
                }
            },
            confirmButton = { TextButton(onClick = { picker = false }) { Text("Tutup", style = Ty.label) } },
        )
    }
}

/* ---------------------------------------------------------------- 24. HASIL FOTO */
@Composable
fun ScanResultScreen(vm: AppViewModel, state: ScanUi, onManual: () -> Unit) {
    BackHandler { vm.scan = null }
    Column(
        Modifier.fillMaxSize().statusBarsPadding().padding(start = 24.dp, end = 24.dp, top = 32.dp, bottom = 20.dp),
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
                    PrimaryButton("Ya, benar", Modifier.weight(1f)) { vm.pickPrice(main.amount) }
                    OutlineButton("Bukan", Modifier.weight(1f)) { vm.rejectMain() }
                }
            } else if (state.others.isEmpty()) {
                Text("Coba foto lagi dengan label lebih dekat dan terang, atau ketik sendiri.", style = Ty.small)
            }
            if (state.others.isNotEmpty()) {
                Column {
                    Text(if (main != null) "Kalau bukan, pilih yang lain" else "Pilihan dari foto", style = Ty.bodyBold.copy(fontSize = Ty.label.fontSize))
                    Spacer(Modifier.height(6.dp))
                    Hr()
                    state.others.forEach { c ->
                        ListRow(Fmt.rupiah(c.amount, space = false), c.note, "Pilih", Muted) { vm.pickPrice(c.amount) }
                    }
                }
            }
        }
        Spacer(Modifier.weight(1f))
        Chip("Ketik sendiri", Modifier.align(Alignment.CenterHorizontally)) { onManual() }
    }
}

/* ---------------------------------------------------------------- 25. HEMAT, RIWAYAT, ATUR */
private fun statusText(s: Status) = when (s) { Status.SKIPPED -> "Tidak jadi"; Status.BOUGHT -> "Dibeli"; Status.WAITING -> "Menunggu" }
private fun statusColor(s: Status) = when (s) { Status.SKIPPED -> Green; Status.BOUGHT -> Ink; Status.WAITING -> Accent }

@Composable
private fun ItemRows(items: List<Item>, onWaiting: (Item) -> Unit) {
    if (items.isEmpty()) Text("Belum ada catatan. Mulai dari tab Hitung.", style = Ty.small, modifier = Modifier.padding(top = 12.dp))
    items.forEach {
        ListRow(it.name, "${Fmt.rupiah(it.price, false)} · ${Fmt.hours(it.hours)} kerja", statusText(it.status), statusColor(it.status),
            onClick = if (it.status == Status.WAITING) ({ onWaiting(it) }) else null)
    }
}

@Composable
private fun ResolveDialog(item: Item?, onDismiss: () -> Unit, onPick: (Item, Status) -> Unit) {
    if (item == null) return
    AlertDialog(
        onDismissRequest = onDismiss, containerColor = Bg,
        title = { Text("Masih mau beli ${item.name}?", style = Ty.bodyBold) },
        text = { Text("${Fmt.rupiah(item.price)} · ${Fmt.hours(item.hours)} kerja", style = Ty.small) },
        confirmButton = { TextButton(onClick = { onPick(item, Status.BOUGHT); onDismiss() }) { Text("Beli", style = Ty.label) } },
        dismissButton = { TextButton(onClick = { onPick(item, Status.SKIPPED); onDismiss() }) { Text("Tidak jadi", style = Ty.label) } },
    )
}

@Composable
fun SavingsScreen(vm: AppViewModel, profile: Profile) {
    val all by vm.items.collectAsStateWithLifecycleCompat()
    val mine = all.filter { it.profileId == profile.id }
    val saved = mine.filter { it.status == Status.SKIPPED && Fmt.isThisMonth(it.createdAt) }
    var resolving by remember { mutableStateOf<Item?>(null) }
    Column(
        Modifier.fillMaxSize().statusBarsPadding().verticalScroll(rememberScrollState())
            .padding(start = 24.dp, end = 24.dp, top = 32.dp, bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(22.dp),
    ) {
        Column {
            Text("HEMAT · ${Fmt.monthName().uppercase()}", style = Ty.kicker)
            Spacer(Modifier.height(8.dp))
            val total = saved.sumOf { it.price }
            Text(if (total >= 1_000_000) "Rp${"%.1f".format(java.util.Locale("id", "ID"), total / 1_000_000.0).removeSuffix(",0")} juta" else Fmt.rupiah(total, false), style = Ty.big)
            Spacer(Modifier.height(6.dp))
            Text("tidak jadi dibelanjakan · setara ${Fmt.hours(saved.sumOf { it.hours })} kerja", style = Ty.small)
        }
        Column {
            Text("CATATAN TERAKHIR", style = Ty.kicker)
            Spacer(Modifier.height(6.dp)); Hr()
            ItemRows(mine.take(5)) { resolving = it }
        }
    }
    ResolveDialog(resolving, { resolving = null }) { i, s -> vm.resolve(i.id, s) }
}

@Composable
fun HistoryScreen(vm: AppViewModel, profile: Profile) {
    val all by vm.items.collectAsStateWithLifecycleCompat()
    var resolving by remember { mutableStateOf<Item?>(null) }
    Column(
        Modifier.fillMaxSize().statusBarsPadding().verticalScroll(rememberScrollState())
            .padding(start = 24.dp, end = 24.dp, top = 32.dp, bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(22.dp),
    ) {
        Column {
            Text("RIWAYAT · ${profile.name.uppercase()}", style = Ty.kicker)
            Spacer(Modifier.height(8.dp)); Text("Semua catatan", style = Ty.h1)
        }
        Column { Hr(); ItemRows(all.filter { it.profileId == profile.id }) { resolving = it } }
    }
    ResolveDialog(resolving, { resolving = null }) { i, s -> vm.resolve(i.id, s) }
}

@Composable
fun SettingsScreen(vm: AppViewModel, onEdit: (Profile?) -> Unit) {
    val profiles by vm.profiles.collectAsStateWithLifecycleCompat()
    Column(
        Modifier.fillMaxSize().statusBarsPadding().verticalScroll(rememberScrollState())
            .padding(start = 24.dp, end = 24.dp, top = 32.dp, bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(22.dp),
    ) {
        Column { Text("ATUR", style = Ty.kicker); Spacer(Modifier.height(8.dp)); Text("Profil kerja", style = Ty.h1) }
        Column {
            Hr()
            profiles.forEach { p ->
                ListRow(p.name, "${Fmt.rupiah(p.salary)} · ${p.workDays.size} hari · ${hoursLabel(p.hoursPerDay)}/hari",
                    if (p.active) "Aktif" else "Pakai", if (p.active) Green else Muted) { vm.setActive(p.id) }
                Text("Ubah", style = Ty.small, modifier = Modifier.clickable { onEdit(p) }.padding(bottom = 10.dp, top = 0.dp))
            }
        }
        Chip("+ Tambah profil") { onEdit(null) }
        Text("Semua data, termasuk gaji, hanya disimpan di HP ini. Tanpa akun, tanpa internet.", style = Ty.small)
    }
}
