package com.wealthacademy.app.ui
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp

@Composable fun Page(content: @Composable ColumnScope.() -> Unit) =
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp), content = content)

@Composable fun GoldCard(modifier: Modifier = Modifier, onClick: (() -> Unit)? = null, content: @Composable ColumnScope.() -> Unit) {
    val shape = RoundedCornerShape(16.dp)
    val colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    val border = BorderStroke(1.dp, Gold.copy(alpha = 0.45f))
    if (onClick != null) Card(onClick = onClick, modifier = modifier.fillMaxWidth(), shape = shape, colors = colors, border = border) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp), content = content)
    } else Card(modifier = modifier.fillMaxWidth(), shape = shape, colors = colors, border = border) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp), content = content)
    }
}

@Composable fun H(t: String) = Text(t, color = accent(), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
@Composable fun Stat(label: String, value: String, color: Color = Color.Unspecified) {
    Text(label, style = MaterialTheme.typography.bodySmall)
    Text(value, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = color)
}
@Composable fun Err(m: String) { if (m.isNotEmpty()) Text(m, color = MaterialTheme.colorScheme.error) }
@Composable fun BtnRow(content: @Composable RowScope.() -> Unit) =
    Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp), content = content)

@Composable fun NumField(label: String, v: String, set: (String) -> Unit) =
    OutlinedTextField(v, set, label = { Text(label) }, singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.fillMaxWidth())

@Composable fun LineChart(values: List<Double>, color: Color) {
    Canvas(Modifier.fillMaxWidth().height(110.dp)) {
        if (values.size < 2) return@Canvas
        val mn = values.min(); val mx = values.max(); val rng = if (mx - mn > 0) mx - mn else 1.0
        val path = Path()
        values.forEachIndexed { i, v ->
            val x = size.width * i / (values.size - 1)
            val y = (size.height.toDouble() * (1 - (v - mn) / rng)).toFloat()
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        drawPath(path, color, style = Stroke(width = 5f))
    }
}

@Composable fun BarChart(a: List<Double>, b: List<Double>) {
    Canvas(Modifier.fillMaxWidth().height(110.dp)) {
        val n = a.size; if (n == 0) return@Canvas
        val mx = maxOf(a.max(), b.max(), 1.0); val w = size.width / n
        for (i in 0 until n) {
            val h1 = size.height * (a[i] / mx).toFloat(); val h2 = size.height * (b[i] / mx).toFloat()
            drawRect(Color(0xFF3DDC84), Offset(i * w + w * 0.1f, size.height - h1), Size(w * 0.38f, h1))
            drawRect(Color(0xFFFF6B6B), Offset(i * w + w * 0.52f, size.height - h2), Size(w * 0.38f, h2))
        }
    }
}
