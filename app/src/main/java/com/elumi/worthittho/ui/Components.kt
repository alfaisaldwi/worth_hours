package com.elumi.worthittho.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import com.elumi.worthittho.domain.Fmt

@Composable
fun PrimaryButton(text: String, modifier: Modifier = Modifier, enabled: Boolean = true, onClick: () -> Unit) =
    Button(
        onClick = onClick, modifier = modifier.height(56.dp), enabled = enabled,
        shape = RoundedCornerShape(28.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = Ink, contentColor = Color.White,
            disabledContainerColor = ChipLine, disabledContentColor = Muted,
        ),
    ) { Text(text, style = Ty.button) }

@Composable
fun OutlineButton(text: String, modifier: Modifier = Modifier, enabled: Boolean = true, onClick: () -> Unit) =
    OutlinedButton(
        onClick = onClick, modifier = modifier.height(56.dp), enabled = enabled,
        shape = RoundedCornerShape(28.dp), border = BorderStroke(1.dp, if (enabled) Ink else ChipLine),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = Ink, disabledContentColor = Muted),
    ) { Text(text, style = Ty.button.copy(color = if (enabled) Ink else Muted)) }

@Composable
fun Chip(text: String, modifier: Modifier = Modifier, selected: Boolean = false, compact: Boolean = false, onClick: () -> Unit) {
    val shape = RoundedCornerShape(22.dp)
    Box(
        modifier
            .heightIn(min = 44.dp)
            .clip22(shape)
            .background(if (selected) Ink else Color.Transparent)
            .border(1.dp, if (selected) Ink else ChipLine, shape)
            .clickable(onClick = onClick)
            .padding(horizontal = if (compact) 0.dp else 16.dp),
        contentAlignment = Alignment.Center,
    ) { Text(text, style = Ty.chip.copy(color = if (selected) Color.White else Ink)) }
}

private fun Modifier.clip22(shape: RoundedCornerShape) = this.then(Modifier.clip(shape))

@Composable
fun UnderlineText(
    value: String, onChange: (String) -> Unit, placeholder: String, label: String,
    modifier: Modifier = Modifier, keyboard: KeyboardOptions = KeyboardOptions.Default,
    style: androidx.compose.ui.text.TextStyle = Ty.input,
) {
    BasicTextField(
        value = value, onValueChange = onChange, singleLine = true, keyboardOptions = keyboard,
        textStyle = style, cursorBrush = SolidColor(Ink),
        modifier = modifier.fillMaxWidth().semantics { contentDescription = label },
        decorationBox = { inner ->
            Column {
                Box(Modifier.padding(top = 6.dp, bottom = 10.dp)) {
                    if (value.isEmpty()) Text(placeholder, style = style.copy(color = ChipLine))
                    inner()
                }
                HorizontalDivider(thickness = 1.5.dp, color = Ink)
            }
        },
    )
}

/** Kolom rupiah: pemisah ribuan otomatis, kursor selalu di akhir. */
@Composable
fun MoneyField(value: Long, onChange: (Long) -> Unit, label: String, modifier: Modifier = Modifier) {
    fun fmt(v: Long) = if (v == 0L) "" else Fmt.rupiah(v)
    var tf by remember { mutableStateOf(TextFieldValue(fmt(value), TextRange(fmt(value).length))) }
    LaunchedEffect(value) {
        if (tf.text.filter(Char::isDigit).toLongOrNull() ?: 0L != value) {
            tf = TextFieldValue(fmt(value), TextRange(fmt(value).length))
        }
    }
    BasicTextField(
        value = tf,
        onValueChange = { n ->
            val d = n.text.filter(Char::isDigit).take(12).toLongOrNull() ?: 0L
            val f = fmt(d)
            tf = TextFieldValue(f, TextRange(f.length))
            onChange(d)
        },
        singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        textStyle = Ty.input, cursorBrush = SolidColor(Ink),
        modifier = modifier.fillMaxWidth().semantics { contentDescription = label },
        decorationBox = { inner ->
            Column {
                Box(Modifier.padding(top = 6.dp, bottom = 10.dp)) {
                    if (tf.text.isEmpty()) Text("Rp 0", style = Ty.input.copy(color = ChipLine))
                    inner()
                }
                HorizontalDivider(thickness = 1.5.dp, color = Ink)
            }
        },
    )
}

@Composable
fun Hr() = HorizontalDivider(color = Line)

@Composable
fun ListRow(title: String, sub: String, trailing: String, trailingColor: Color, onClick: (() -> Unit)? = null) {
    Column {
        Row(
            Modifier.fillMaxWidth()
                .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
                .heightIn(min = 64.dp).padding(vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text(title, style = Ty.bodyBold)
                Text(sub, style = Ty.small)
            }
            Text(trailing, style = Ty.label.copy(color = trailingColor))
        }
        Hr()
    }
}

@Composable
fun BottomNav(selected: Int, onSelect: (Int) -> Unit) {
    val tabs = listOf("Hitung", "Riwayat", "Hemat", "Atur")
    Column(Modifier.background(Bg)) {
        Hr()
        Row(
            Modifier.fillMaxWidth().navigationBarsPadding().padding(vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceAround,
        ) {
            tabs.forEachIndexed { i, t ->
                Column(
                    Modifier.clickable { onSelect(i) }.heightIn(min = 48.dp).padding(horizontal = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center,
                ) {
                    Text(t, style = if (i == selected) Ty.navOn else Ty.nav)
                    Spacer(Modifier.height(4.dp))
                    Box(Modifier.height(2.dp).width(24.dp).background(if (i == selected) Accent else Color.Transparent))
                }
            }
        }
    }
}
