package com.elumi.worthittho.feature.profile.presentation

import androidx.compose.foundation.clickable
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.elumi.worthittho.core.common.Fmt
import com.elumi.worthittho.core.designsystem.Chip
import com.elumi.worthittho.core.designsystem.Green
import com.elumi.worthittho.core.designsystem.Hr
import com.elumi.worthittho.core.designsystem.ListRow
import com.elumi.worthittho.core.designsystem.Muted
import com.elumi.worthittho.core.designsystem.Ty
import com.elumi.worthittho.feature.profile.domain.model.Profile

@Composable
fun SettingsScreen(profiles: List<Profile>, onUse: (String) -> Unit, onEdit: (Profile?) -> Unit) {
    Column(
        Modifier.fillMaxSize().statusBarsPadding().verticalScroll(rememberScrollState())
            .padding(start = 24.dp, end = 24.dp, top = 32.dp, bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(22.dp),
    ) {
        Column {
            Text("ATUR", style = Ty.kicker)
            Spacer(Modifier.height(8.dp))
            Text("Profil kerja", style = Ty.h1)
        }
        Column {
            Hr()
            profiles.forEach { p ->
                ListRow(
                    p.name, "${Fmt.rupiah(p.salary)} · ${p.workDays.size} hari · ${Fmt.hoursPerDay(p.hoursPerDay)}/hari",
                    if (p.active) "Aktif" else "Pakai", if (p.active) Green else Muted,
                ) { onUse(p.id) }
                Text("Ubah", style = Ty.small, modifier = Modifier.clickable { onEdit(p) }.padding(vertical = 10.dp))
            }
        }
        Chip("+ Tambah profil") { onEdit(null) }
        Text("Semua data, termasuk gaji, hanya disimpan di HP ini. Tanpa akun, tanpa internet.", style = Ty.small)
    }
}
