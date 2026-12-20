package com.wealthacademy.app.ui
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import com.wealthacademy.app.data.*
import kotlin.math.pow

@Composable fun CalculatorsScreen() {
    var kind by remember { mutableStateOf(0) }
    var a by remember { mutableStateOf("5000") }; var b by remember { mutableStateOf("200") }
    var r by remember { mutableStateOf("7") }; var y by remember { mutableStateOf("10") }
    val A = a.toDoubleOrNull() ?: 0.0; val B = b.toDoubleOrNull() ?: 0.0; val R = (r.toDoubleOrNull() ?: 0.0) / 100
    val years = y.toIntOrNull() ?: 0; val n = years * 12; val rm = R / 12; val cur = Store.cur
    Page {
        BtnRow { listOf("فائدة مركبة", "تضخم", "هدف ادخار").forEachIndexed { i, s -> FilterChip(kind == i, { kind = i }, label = { Text(s) }) } }
        when (kind) {
            0 -> {
                NumField("المبلغ الابتدائي", a) { a = it }; NumField("الإيداع الشهري", b) { b = it }
                NumField("العائد السنوي المفترض %", r) { r = it }; NumField("المدة بالسنوات", y) { y = it }
                val fv = if (rm == 0.0) A + B * n else A * (1 + rm).pow(n) + B * (((1 + rm).pow(n) - 1) / rm); val inv = A + B * n
                Text("القيمة النهائية: ${Store.fmt(fv)} $cur", fontWeight = FontWeight.Bold); Text("إجمالي المودَع: ${Store.fmt(inv)} $cur"); Text("الأرباح: ${Store.fmt(fv - inv)} $cur")
                Text("الافتراضات: عائد ثابت ورسملة شهرية، دون ضرائب أو رسوم أو تضخم. العائد الحقيقي غير مضمون.")
            }
            1 -> {
                NumField("المبلغ", a) { a = it }; NumField("معدل التضخم السنوي %", r) { r = it }; NumField("المدة بالسنوات", y) { y = it }
                Text("تكلفة سلعة ثمنها اليوم ${Store.fmt(A)} ستصبح: ${Store.fmt(A * (1 + R).pow(years))} $cur")
                Text("القوة الشرائية للمبلغ نفسه بعد المدة: ${Store.fmt(A / (1 + R).pow(years))} $cur")
                Text("الافتراضات: تضخم ثابت كل سنة.")
            }
            else -> {
                NumField("المبلغ المستهدف", a) { a = it }; NumField("العائد السنوي المفترض %", r) { r = it }; NumField("المدة بالسنوات", y) { y = it }
                val m = if (n == 0) 0.0 else if (rm == 0.0) A / n else A * rm / ((1 + rm).pow(n) - 1)
                Text("الادخار الشهري المطلوب: ${Store.fmt(m)} $cur", fontWeight = FontWeight.Bold)
                Text("الافتراضات: عائد ثابت ورسملة شهرية، دون ضرائب أو رسوم أو تضخم.")
            }
        }
    }
}

@Composable fun GlossaryScreen() {
    var q by remember { mutableStateOf("") }
    val res = Content.glossary.filter { q.isBlank() || it.key.contains(q.trim()) || it.value.contains(q.trim()) }
    Page {
        Text("اكتب مصطلحاً مالياً لتجد شرحه. الشرح تعليمي وليس توصية استثمارية.")
        OutlinedTextField(q, { q = it }, label = { Text("ابحث عن مصطلح") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        if (res.isEmpty()) Text("لا توجد نتيجة. جرّب كلمة أخرى.")
        res.forEach { (k, v) -> GoldCard { H(k); Text(v) } }
    }
}
