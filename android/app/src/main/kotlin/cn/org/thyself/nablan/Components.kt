package cn.org.thyself.nablan

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Locale

private val Sharp = RoundedCornerShape(0.dp)

private val stampFormatter: DateTimeFormatter =
    DateTimeFormatter.ofLocalizedDateTime(FormatStyle.MEDIUM, FormatStyle.SHORT).withLocale(Locale.CHINA)

fun Long.nablanStamp(): String =
    Instant.ofEpochMilli(this).atZone(ZoneId.systemDefault()).format(stampFormatter)

@Composable
fun SectionTitle(kicker: String, title: String, detail: String?) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(kicker, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 1.6.sp, color = PaperMuted)
        Text(title, fontFamily = FontFamily.Serif, fontSize = 40.sp, color = PaperInk, lineHeight = 44.sp)
        if (!detail.isNullOrBlank()) {
            Text(detail, fontSize = 15.sp, color = PaperMuted, lineHeight = 22.sp)
        }
    }
}

@Composable
fun StatusLine(text: String) {
    Text(
        text,
        modifier = Modifier.border(1.dp, PaperInk).padding(horizontal = 8.dp, vertical = 4.dp),
        fontSize = 12.sp,
        fontWeight = FontWeight.Medium,
        letterSpacing = 0.4.sp,
        color = PaperInk,
    )
}

@Composable
fun PaperCard(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier
            .fillMaxWidth()
            .background(PaperCard)
            .border(1.dp, PaperLine)
            .padding(18.dp),
        content = content,
    )
}

@Composable
fun FillButton(text: String, enabled: Boolean = true, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        enabled = enabled,
        shape = Sharp,
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = PaperIntro,
            contentColor = Color.White,
            disabledContainerColor = Color(0xFF8A8A8A),
            disabledContentColor = Color.White,
        ),
        modifier = Modifier.heightIn(min = 40.dp),
    ) {
        Text(text, fontSize = 14.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
fun LineButton(text: String, enabled: Boolean = true, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        enabled = enabled,
        shape = Sharp,
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = Color.White,
            contentColor = PaperInk,
            disabledContainerColor = PaperSheet,
            disabledContentColor = PaperMuted,
        ),
        modifier = Modifier.heightIn(min = 40.dp).border(1.dp, Color(0xFFC7C7C7)),
    ) {
        Text(text, fontSize = 14.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
fun PaperField(
    label: String,
    value: String,
    secure: Boolean = false,
    keyboard: KeyboardType = KeyboardType.Text,
    onValueChange: (String) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.widthIn(max = 420.dp).fillMaxWidth()) {
        Text(label, fontSize = 13.sp, color = PaperMuted)
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = true,
            visualTransformation = if (secure) PasswordVisualTransformation() else VisualTransformation.None,
            keyboardOptions = KeyboardOptions(keyboardType = if (secure) KeyboardType.Password else keyboard),
            shape = Sharp,
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = PaperInk,
                unfocusedTextColor = PaperInk,
                focusedBorderColor = PaperInk,
                unfocusedBorderColor = Color(0xFFC8C8C8),
                focusedContainerColor = PaperQuiet,
                unfocusedContainerColor = PaperQuiet,
                cursorColor = PaperInk,
            ),
        )
    }
}

@Composable
fun Segmented(options: List<Pair<String, Boolean>>, selected: Boolean, onSelect: (Boolean) -> Unit) {
    Row(modifier = Modifier.widthIn(max = 280.dp).fillMaxWidth()) {
        options.forEach { (label, value) ->
            val on = selected == value
            Text(
                label,
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 36.dp)
                    .background(if (on) PaperIntro else Color.White)
                    .border(1.dp, if (on) PaperIntro else PaperLine)
                    .clickable { onSelect(value) }
                    .padding(vertical = 8.dp),
                color = if (on) Color.White else PaperInk,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            )
        }
    }
}

@Composable
fun Notice(text: String) {
    Text(text, fontSize = 14.sp, color = PaperInk, modifier = Modifier.widthIn(max = 560.dp))
}

@Composable
fun SpacerGap() {
    Spacer(Modifier.padding(top = 4.dp))
}
