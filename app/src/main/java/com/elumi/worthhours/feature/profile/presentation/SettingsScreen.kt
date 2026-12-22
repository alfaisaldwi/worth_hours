package com.elumi.worthhours.feature.profile.presentation

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.elumi.worthhours.R
import com.elumi.worthhours.core.common.AppLanguage
import com.elumi.worthhours.core.common.Fmt
import com.elumi.worthhours.core.common.displayProfileName
import com.elumi.worthhours.core.designsystem.Bg
import com.elumi.worthhours.core.designsystem.Chip
import com.elumi.worthhours.core.designsystem.ChipLine
import com.elumi.worthhours.core.designsystem.Green
import com.elumi.worthhours.core.designsystem.Hr
import com.elumi.worthhours.core.designsystem.Ink
import com.elumi.worthhours.core.designsystem.Line
import com.elumi.worthhours.core.designsystem.ListRow
import com.elumi.worthhours.core.designsystem.Muted
import com.elumi.worthhours.core.designsystem.Ty
import com.elumi.worthhours.core.designsystem.WorthDialog
import com.elumi.worthhours.feature.profile.domain.model.Profile

@Composable
fun SettingsScreen(
    profiles: List<Profile>,
    onUse: (String) -> Unit,
    onEdit: (Profile?) -> Unit,
    darkMode: Boolean,
    onDarkModeChange: (Boolean) -> Unit,
    languageCode: String,
    onLanguageChange: (String) -> Unit,
) {
    var showAbout by remember { mutableStateOf(false) }
    var showLanguagePicker by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val version = remember(context) {
        runCatching { context.packageManager.getPackageInfo(context.packageName, 0).versionName }
            .getOrNull().orEmpty()
    }
    val defaultProfileName = stringResource(R.string.default_profile_name)
    val languageSummary = when (languageCode) {
        AppLanguage.INDONESIAN -> stringResource(R.string.language_indonesian)
        AppLanguage.ENGLISH -> stringResource(R.string.language_english)
        else -> stringResource(R.string.language_system)
    }

    Column(
        Modifier.fillMaxSize().statusBarsPadding().verticalScroll(rememberScrollState())
            .padding(start = 24.dp, end = 24.dp, top = 32.dp, bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(22.dp),
    ) {
        Column {
            Text(stringResource(R.string.settings_heading), style = Ty.kicker)
            Spacer(Modifier.height(8.dp))
            Text(stringResource(R.string.work_profiles), style = Ty.h1)
        }
        Column {
            Hr()
            profiles.forEach { p ->
                ListRow(
                    displayProfileName(p.name, defaultProfileName),
                    stringResource(R.string.profile_summary, Fmt.rupiah(p.salary), p.workDays.size, Fmt.hoursPerDay(p.hoursPerDay)),
                    stringResource(if (p.active) R.string.active else R.string.use), if (p.active) Green else Muted,
                ) { onUse(p.id) }
                Text(stringResource(R.string.change), style = Ty.small, modifier = Modifier.clickable { onEdit(p) }.padding(vertical = 10.dp))
            }
        }
        Chip(stringResource(R.string.add_profile)) { onEdit(null) }
        Column {
            Text(stringResource(R.string.appearance_heading), style = Ty.kicker)
            Spacer(Modifier.height(8.dp))
            Hr()
            Row(
                Modifier.fillMaxWidth()
                    .toggleable(value = darkMode, role = Role.Switch, onValueChange = onDarkModeChange)
                    .padding(vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f)) {
                    Text(stringResource(R.string.dark_mode), style = Ty.bodyBold)
                    Text(stringResource(R.string.dark_mode_hint), style = Ty.small)
                }
                Switch(
                    checked = darkMode,
                    onCheckedChange = null,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Bg,
                        checkedTrackColor = Ink,
                        uncheckedThumbColor = Muted,
                        uncheckedTrackColor = Line,
                        uncheckedBorderColor = ChipLine,
                    ),
                )
            }
            Hr()
            ListRow(stringResource(R.string.app_language), languageSummary, stringResource(R.string.change), Muted) {
                showLanguagePicker = true
            }
        }
        Column {
            Text(stringResource(R.string.about_heading), style = Ty.kicker)
            Spacer(Modifier.height(8.dp))
            Hr()
            ListRow(
                stringResource(R.string.about_app),
                "Worth Hours" + if (version.isBlank()) "" else " · ${stringResource(R.string.version, version)}",
                stringResource(R.string.view), Muted,
            ) {
                showAbout = true
            }
        }
        Text(stringResource(R.string.data_on_device), style = Ty.small)
    }

    if (showLanguagePicker) {
        WorthDialog(
            title = stringResource(R.string.app_language),
            onDismiss = { showLanguagePicker = false },
            primaryText = stringResource(R.string.close),
            onPrimary = { showLanguagePicker = false },
        ) {
            Column {
                listOf(
                    AppLanguage.SYSTEM to stringResource(R.string.language_system),
                    AppLanguage.INDONESIAN to stringResource(R.string.language_indonesian),
                    AppLanguage.ENGLISH to stringResource(R.string.language_english),
                ).forEach { (code, label) ->
                    Row(
                        Modifier.fillMaxWidth().clickable {
                            showLanguagePicker = false
                            onLanguageChange(code)
                        }.padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        RadioButton(
                            selected = languageCode == code,
                            onClick = null,
                        )
                        Text(label, style = Ty.body, modifier = Modifier.padding(start = 12.dp))
                    }
                }
            }
        }
    }

    if (showAbout) {
        WorthDialog(
            title = stringResource(R.string.about_title),
            onDismiss = { showAbout = false },
            primaryText = stringResource(R.string.close),
            onPrimary = { showAbout = false },
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(stringResource(R.string.about_description), style = Ty.body)
                Text(stringResource(R.string.about_storage), style = Ty.small)
                if (version.isNotBlank()) Text(stringResource(R.string.version, version), style = Ty.small)
                Text(stringResource(R.string.made_by), style = Ty.small)
            }
        }
    }
}
