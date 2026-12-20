package com.wealthacademy.app.ui
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.wealthacademy.app.data.*

private val Green = Color(0xFF3DDC84); private val Red = Color(0xFFFF6B6B)

@Composable fun NextMonthBar() {
    GoldCard {
        Text("الشهر ${Game.d.month} • صافي الثروة ${Store.money(Game.netWorth())}", fontWeight = FontWeight.Bold)
        if (Game.d.event.isNotEmpty()) Text("📰 ${Game.d.event}")
        if (Game.d.cash < 0) Text("⚠️ رصيدك النقدي سالب", color = MaterialTheme.colorScheme.error)
        Button({ Game.nextMonth() }, Modifier.fillMaxWidth()) { Text("⏭ الشهر التالي") }
    }
}

@Composable fun WalletScreen() {
    val d = Game.d; val nw = Game.netWorth(); val growth = (nw / 5000.0 - 1) * 100; val pl = nw - 5000.0
    var yearly by remember { mutableStateOf(false) }; var msg by remember { mutableStateOf("") }
    var label by remember { mutableStateOf("") }; var amt by remember { mutableStateOf("") }; var inc by remember { mutableStateOf(true) }
    val series = if (yearly) d.worth.filterIndexed { i, _ -> i % 12 == 0 || i == d.worth.lastIndex } else d.worth
    val ms = (maxOf(1, d.month - 5)..d.month).filter { it >= 1 }
    Page {
        GoldCard {
            Text("إجمالي رأس المال الافتراضي", style = MaterialTheme.typography.bodySmall)
            Text(Store.money(nw), style = MaterialTheme.typography.headlineMedium, color = accent(), fontWeight = FontWeight.Bold)
            BtnRow { FilterChip(!yearly, { yearly = false }, label = { Text("شهري") }); FilterChip(yearly, { yearly = true }, label = { Text("سنوي") }) }
            LineChart(series, Gold)
            Text("وحدة الزمن في المحاكاة هي الشهر، والعرض اليومي والأسبوعي غير متاح.", style = MaterialTheme.typography.bodySmall)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            GoldCard(Modifier.weight(1f)) { Stat("إجمالي الدخل", Store.money(Game.income()), Green) }
            GoldCard(Modifier.weight(1f)) { Stat("إجمالي المصروفات", Store.money(Game.expenses()), Red) }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            GoldCard(Modifier.weight(1f)) { Stat("صافي الأرباح والخسائر", Store.money(pl), if (pl >= 0) Green else Red) }
            GoldCard(Modifier.weight(1f)) { Stat("الأموال المتاحة", Store.money(d.cash)) }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            GoldCard(Modifier.weight(1f)) { Stat("الأصول والممتلكات", Store.money(Game.assets())) }
            GoldCard(Modifier.weight(1f)) { Stat("الاستثمارات (أسهم)", Store.money(Game.stocksValue())) }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            GoldCard(Modifier.weight(1f)) { Stat("الديون والالتزامات", Store.money(d.debt), if (d.debt > 0) Red else Color.Unspecified) }
            GoldCard(Modifier.weight(1f)) { Stat("معدل نمو الثروة", "${"%+.1f".format(growth)}%") }
        }
        GoldCard {
            H("الدخل مقابل المصروفات (آخر 6 أشهر)")
            if (ms.isEmpty()) Text("اضغط «الشهر التالي» من تبويب الاستثمار لتبدأ.") else {
                BarChart(ms.map { m -> d.tx.filter { it.month == m && it.amount > 0 && it.kind != "trade" }.sumOf { it.amount } },
                    ms.map { m -> -d.tx.filter { it.month == m && it.amount < 0 && it.kind != "trade" }.sumOf { it.amount } })
                Text("الأخضر: الدخل • الأحمر: المصروفات", style = MaterialTheme.typography.bodySmall)
            }
        }
        GoldCard {
            H("قرض تعليمي (فائدة 1% شهرياً، حتى 5,000)")
            Err(msg)
            BtnRow { Button({ msg = Game.borrow() ?: "" }) { Text("اقتراض 1,000") }; OutlinedButton({ msg = Game.repay() ?: "" }) { Text("سداد 1,000") } }
        }
        GoldCard {
            H("إضافة عملية مالية")
            OutlinedTextField(label, { label = it }, label = { Text("الوصف") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            NumField("المبلغ", amt) { amt = it }
            BtnRow { FilterChip(inc, { inc = true }, label = { Text("دخل") }); FilterChip(!inc, { inc = false }, label = { Text("مصروف") }) }
            Button({
                val a = amt.toDoubleOrNull()
                if (a == null || a <= 0) msg = "أدخل مبلغاً صحيحاً" else { Game.addManual(label.trim(), if (inc) a else -a); label = ""; amt = ""; msg = "" }
            }) { Text("إضافة") }
        }
        GoldCard {
            H("كشف الحساب")
            if (d.tx.isEmpty()) Text("لا توجد عمليات بعد.")
            d.tx.withIndex().reversed().take(20).forEach { (i, t) ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("ش${t.month} • ${t.label}", Modifier.weight(1f), style = MaterialTheme.typography.bodySmall)
                    Text(Store.money(t.amount), color = if (t.amount >= 0) Green else Red, style = MaterialTheme.typography.bodySmall)
                    if (t.kind == "manual") TextButton({ Game.deleteTx(i) }) { Text("حذف") }
                }
            }
        }
    }
}

@Composable fun InvestScreen(go: (String) -> Unit) {
    val items = listOf("🏠 العقارات والأراضي" to "realestate", "🏪 المشاريع والمتاجر" to "shops", "🚗 تجارة السيارات" to "cars", "📈 سوق الأسهم" to "market", "🤖 المدرب المالي" to "coach")
    Page {
        NextMonthBar()
        items.forEach { (t, r) -> GoldCard(onClick = { go(r) }) { Text(t, fontWeight = FontWeight.Bold) } }
        Text("المحاكاة تعليمية بأموال وأسعار افتراضية، والأحداث عشوائية ومبسطة، ولا تضمن نتائج حقيقية.", style = MaterialTheme.typography.bodySmall)
    }
}

@Composable fun RealEstateScreen() {
    var msg by remember { mutableStateOf("") }; val d = Game.d
    Page {
        NextMonthBar(); Err(msg)
        H("عقاراتك")
        if (d.props.isEmpty()) Text("لا تملك عقارات بعد.")
        d.props.forEachIndexed { i, p ->
            val c = Cat.props[p.cid]
            GoldCard {
                Text("${c.name} • ${c.loc} • ${c.area}م²", fontWeight = FontWeight.Bold)
                Text("سعر الشراء: ${Store.money(p.buy)} • القيمة السوقية: ${Store.money(Game.reValue(p))}")
                if (c.rent > 0) Text("الإيجار المتوقع: ${Store.money(Game.rentOf(p))} شهرياً • الصيانة: ${Store.money(c.maint)} • ${if (p.rented) "مؤجَّر" else "غير مؤجَّر"}")
                else Text("الصيانة: ${Store.money(c.maint)} شهرياً (الأرض لا تدر إيجاراً)")
                BtnRow {
                    if (c.rent > 0) OutlinedButton({ Game.toggleRent(i) }) { Text(if (p.rented) "إيقاف التأجير" else "تأجير") }
                    if (!p.improved) OutlinedButton({ msg = Game.improve(i) ?: "" }) { Text("تطوير (${Store.money(c.base * 0.1)})") }
                    Button({ msg = Game.sellProp(i) ?: "" }) { Text("بيع") }
                }
            }
        }
        H("سوق العقارات")
        Cat.props.forEachIndexed { cid, c ->
            val price = c.base * d.reIdx; val rent = c.rent * (0.5 + 0.5 * d.reIdx)
            GoldCard {
                Text("${c.name} • ${c.loc} • ${c.area}م²", fontWeight = FontWeight.Bold)
                Text("السعر: ${Store.money(price)}")
                if (c.rent > 0) Text("الإيجار المتوقع: ${Store.money(rent)} • العائد السنوي الصافي: ${"%.1f".format((rent * 12 - c.maint * 12) / price * 100)}%")
                else Text("بلا إيجار • الصيانة ${Store.money(c.maint)} شهرياً • الربح من ارتفاع السعر فقط")
                Button({ msg = Game.buyProp(cid) ?: "" }) { Text("شراء") }
            }
        }
    }
}

@Composable fun ShopsScreen() {
    var msg by remember { mutableStateOf("") }; val d = Game.d
    Page {
        NextMonthBar(); Err(msg)
        H("متاجرك")
        if (d.shops.isEmpty()) Text("لا تملك متاجر بعد.")
        d.shops.forEachIndexed { i, s ->
            val c = Cat.shops[s.type]
            GoldCard {
                Text(c.name, fontWeight = FontWeight.Bold)
                Text("المخزون: ${s.stock} • سعر البيع: ${Store.money(s.price)} • تكلفة الوحدة: ${Store.money(s.unitCost)}")
                Text("الطلب المتوقع الشهر القادم: ${Game.demandOf(s, d.demand, d.comp)} وحدة • ربح الشهر الماضي: ${Store.money(s.lastProfit)}")
                BtnRow {
                    Button({ msg = Game.restock(i) ?: "" }) { Text("شراء ${Game.batch(s.type)} وحدة") }
                    OutlinedButton({ Game.scalePrice(i, 1.1) }) { Text("السعر +10%") }
                    OutlinedButton({ Game.scalePrice(i, 0.9) }) { Text("السعر −10%") }
                    TextButton({ Game.closeShop(i) }) { Text("إغلاق") }
                }
            }
        }
        H("افتتاح متجر جديد (1,200 + 160 شهرياً)")
        Cat.shops.forEachIndexed { t, c ->
            GoldCard {
                Text(c.name, fontWeight = FontWeight.Bold)
                Text("تكلفة الوحدة التقريبية: ${Store.money(c.unit * d.cost)} • السعر المرجعي: ${Store.money(c.ref)}")
                Button({ msg = Game.openShop(t) ?: "" }) { Text("افتتاح") }
            }
        }
        Text("الأرباح تتأثر بالتسعير والطلب والمنافسة وتكلفة البضائع.", style = MaterialTheme.typography.bodySmall)
    }
}

@Composable fun CarsScreen() {
    var msg by remember { mutableStateOf("") }; val d = Game.d
    Page {
        NextMonthBar(); Err(msg)
        H("سياراتك")
        if (d.cars.isEmpty()) Text("لا تملك سيارات بعد.")
        d.cars.forEachIndexed { i, c ->
            GoldCard {
                Text("${c.name} ${c.year}", fontWeight = FontWeight.Bold)
                Text("العداد: ${c.km} كم • الحالة: ${c.cond}% • سعر الشراء: ${Store.money(c.buy)} • القيمة الآن: ${Store.money(Game.carFair(c))}")
                BtnRow {
                    OutlinedButton({ msg = Game.repair(i) ?: "" }) { Text("إصلاح (${Store.money(Game.repairCost(c))})") }
                    Button({ Game.sellCar(i) }) { Text("بيع") }
                }
            }
        }
        H("سوق السيارات هذا الشهر")
        d.listings.forEach { l ->
            val diff = (l.ask / l.fair - 1) * 100
            GoldCard {
                Text("${l.name} ${l.year}", fontWeight = FontWeight.Bold)
                Text("العداد: ${l.km} كم • الحالة: ${l.cond}%")
                Text("السعر المطلوب: ${Store.money(l.ask)} • القيمة السوقية: ${Store.money(l.fair)} (${"%+.0f".format(diff)}%)",
                    color = if (diff < 0) Green else Color.Unspecified)
                Button({ msg = Game.buyCar(l) ?: "" }) { Text("شراء") }
            }
        }
        Text("الصيانة الشهرية 15 لكل سيارة، وتنخفض حالتها تدريجياً. البيع بعمولة 3%.", style = MaterialTheme.typography.bodySmall)
    }
}

@Composable fun MarketScreen() {
    var msg by remember { mutableStateOf("") }; val d = Game.d
    Page {
        NextMonthBar(); Err(msg)
        Text("شركات وأسعار افتراضية لأغراض التعليم، وليست أسعار سوق حقيقية.", style = MaterialTheme.typography.bodySmall)
        Cat.cos.forEachIndexed { i, c ->
            val p = d.prices[i]; val ch = (p / d.prev[i] - 1) * 100; val q = d.hold[i] ?: 0
            GoldCard {
                Text(c.name, fontWeight = FontWeight.Bold)
                Text("السعر: ${Store.money(p)} • التغير الشهري: ${"%+.1f".format(ch)}% • حساسية السوق: ${c.beta}")
                Text("تملك: $q • القيمة: ${Store.money(q * p)}")
                BtnRow {
                    Button({ msg = Game.buyStock(i, 1) ?: "" }) { Text("شراء 1") }
                    Button({ msg = Game.buyStock(i, 5) ?: "" }) { Text("شراء 5") }
                    OutlinedButton({ msg = Game.sellStock(i, 1) ?: "" }) { Text("بيع 1") }
                    OutlinedButton({ msg = Game.sellStock(i, 5) ?: "" }) { Text("بيع 5") }
                }
            }
        }
        GoldCard { Text("قيمة محفظة الأسهم: ${Store.money(Game.stocksValue())}", fontWeight = FontWeight.Bold) }
    }
}

@Composable private fun Skill(label: String, pct: Int) {
    val p = pct.coerceIn(0, 100)
    Text("$label: $p%"); LinearProgressIndicator(progress = { p / 100f }, Modifier.fillMaxWidth())
}

@Composable fun ReportsScreen() {
    val d = Game.d; val nw = Game.netWorth(); var yearly by remember { mutableStateOf(false) }
    val series = if (yearly) d.worth.filterIndexed { i, _ -> i % 12 == 0 || i == d.worth.lastIndex } else d.worth
    val parts = listOf("نقد" to maxOf(0.0, d.cash), "عقارات" to Game.propsValue(), "سيارات" to Game.carsValue(), "متاجر" to Game.shopsValue(), "أسهم" to Game.stocksValue())
    val tot = maxOf(parts.sumOf { it.second }, 1.0)
    val classes = listOf(d.props.isNotEmpty(), d.cars.isNotEmpty(), d.shops.isNotEmpty(), d.hold.values.any { it > 0 }).count { it }
    Page {
        GoldCard {
            H("تطور الثروة")
            BtnRow { FilterChip(!yearly, { yearly = false }, label = { Text("شهري") }); FilterChip(yearly, { yearly = true }, label = { Text("سنوي") }) }
            LineChart(series, Gold)
        }
        GoldCard {
            H("توزيع الثروة")
            parts.forEach { (k, v) -> Text("$k: ${Store.money(v)} (${"%.0f".format(v / tot * 100)}%)") }
            if (d.debt > 0) Text("ديون: −${Store.money(d.debt)}")
        }
        GoldCard {
            H("مؤشرات تقدمك")
            Skill("المعرفة المالية", Store.done.size * 100 / Content.totalLessons)
            Skill("نتائج الاختبارات", Store.accuracy())
            Skill("نجاح الاستثمارات الافتراضية", (nw / 5000.0 * 50).toInt())
            Skill("إدارة المشاريع", if (d.shops.isEmpty()) 0 else d.shops.count { it.lastProfit > 0 } * 100 / d.shops.size)
            Skill("تحليل المخاطر والتنويع", classes * 25)
            Skill("الالتزام بالعادات", Store.liveStreak() * 14)
        }
    }
}

@Composable fun CoachScreen() {
    Page {
        GoldCard { H("المدرب المالي"); Text("تحليل تعليمي لقراراتك داخل المحاكاة بناءً على أدائك الحالي.") }
        Game.coach(Store.accuracy(), Store.attempts).forEach { GoldCard { Text("💡 $it") } }
        Text("هذه نصائح تعليمية داخل المحاكاة وليست توصية استثمارية.", style = MaterialTheme.typography.bodySmall)
    }
}
