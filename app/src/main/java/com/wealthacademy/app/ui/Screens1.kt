package com.wealthacademy.app.ui
import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.wealthacademy.app.R
import com.wealthacademy.app.Reminder
import com.wealthacademy.app.data.*
import java.util.Calendar

fun tabIcon(r: String): ImageVector = when (r) {
    "home" -> Icons.Default.Home; "learn" -> Icons.Default.School; "invest" -> Icons.Default.ShowChart
    "wallet" -> Icons.Default.AccountBalanceWallet; else -> Icons.Default.Person
}

@Composable fun WelcomeScreen() {
    var n by remember { mutableStateOf("") }
    Page {
        Image(painterResource(R.drawable.logo), null, Modifier.size(180.dp).align(Alignment.CenterHorizontally).clip(RoundedCornerShape(28.dp)))
        Text("تعلّم الاستثمار: بناء الثروة يبدأ من المعرفة", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Text("ستبدأ برأس مال افتراضي قدره 5,000 دولار تتعلم به وتجرّب دون خسارة أموال حقيقية. التطبيق تعليمي وليس توصية استثمارية، ويعمل على جهازك دون إنترنت.")
        OutlinedTextField(n, { n = it }, label = { Text("اسمك") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        Button({ if (n.isNotBlank()) { Store.name = n.trim(); Store.save() } }, Modifier.fillMaxWidth()) { Text("ابدأ التعلم") }
    }
}

@Composable fun HomeScreen(go: (String) -> Unit) {
    val nw = Game.netWorth(); val growth = (nw / 5000.0 - 1) * 100; val d = Game.d
    val next = Content.levels.flatMap { lv -> lv.lessons.map { lv.level to it } }.firstOrNull { it.second.id !in Store.done && Store.unlocked(it.first) }
    val inv = Content.investors[Calendar.getInstance().get(Calendar.DAY_OF_YEAR) % Content.investors.size]
    val menu = listOf("📊 لوحة التحكم المالية" to "wallet", "📚 التعلم اليومي" to "learn", "🎮 المحاكاة الاستثمارية" to "invest",
        "🏠 العقارات والأراضي" to "realestate", "🏪 المشاريع والمتاجر" to "shops", "🚗 تجارة السيارات" to "cars", "📈 سوق الاستثمار" to "market",
        "💡 نصائح المستثمرين" to "investors", "✅ العادات اليومية" to "habits", "🏆 الإنجازات والتحديات" to "achievements", "🧾 التقارير والإحصائيات" to "reports")
    Page {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Image(painterResource(R.drawable.logo), null, Modifier.size(56.dp).clip(RoundedCornerShape(12.dp)))
            Column {
                Text("مرحباً ${Store.name} 👋", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text("المستوى ${Store.level()} • ${Store.xp} XP • 🔥 ${Store.liveStreak()} يوم")
            }
        }
        GoldCard {
            Text("إجمالي رأس المال الافتراضي", style = MaterialTheme.typography.bodySmall)
            Text(Store.money(nw), style = MaterialTheme.typography.headlineMedium, color = accent(), fontWeight = FontWeight.Bold)
            Text("نمو الثروة: ${"%+.1f".format(growth)}%")
            LineChart(d.worth, Gold)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            GoldCard(Modifier.weight(1f)) { Stat("الأموال المتاحة", Store.money(d.cash)) }
            GoldCard(Modifier.weight(1f)) { Stat("الشهر في المحاكاة", "${d.month}") }
        }
        GoldCard {
            if (next != null) { H("أكمل رحلتك"); Text("الدرس التالي: ${next.second.title}"); Button({ go("learn") }) { Text("ابدأ") } }
            else Text("🎉 أكملت كل الدروس المتاحة")
        }
        GoldCard { H("نصيحة اليوم من ${inv.name}"); Text(inv.idea); Text(inv.lessons) }
        H("القائمة الرئيسية")
        menu.chunked(2).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                row.forEach { (t, r) -> GoldCard(Modifier.weight(1f), onClick = { go(r) }) { Text(t, fontWeight = FontWeight.Bold) } }
                if (row.size == 1) Spacer(Modifier.weight(1f))
            }
        }
        Text("المحتوى تعليمي وليس توصية استثمارية، ولا يوجد وعد بأرباح.", style = MaterialTheme.typography.bodySmall)
    }
}

@Composable fun LessonScreen(l: Lesson, back: () -> Unit) {
    var sel by remember { mutableStateOf(-1) }
    Page {
        H(l.title); Text(l.body)
        GoldCard { Text("مثال واقعي", fontWeight = FontWeight.Bold); Text(l.example) }
        H(l.quiz.q)
        l.quiz.options.forEachIndexed { i, o ->
            OutlinedButton({ if (sel < 0) { sel = i; val ok = i == l.quiz.answer; Store.answered(ok); if (ok) Store.complete(l.id) } }, Modifier.fillMaxWidth()) { Text(o) }
        }
        if (sel >= 0) {
            val ok = sel == l.quiz.answer
            Text(if (ok) "✅ إجابة صحيحة (+15 XP عند أول نجاح)" else "❌ إجابة خاطئة"); Text(l.quiz.why)
            if (!ok) Button({ sel = -1 }) { Text("إعادة الاختبار") }
        }
        GoldCard { Text("🎯 التحدي العملي", fontWeight = FontWeight.Bold); Text(l.challenge) }
        TextButton(onClick = back) { Text("رجوع") }
    }
}

@Composable fun LearnScreen(go: (String) -> Unit) {
    var open by remember { mutableStateOf<Lesson?>(null) }
    val cur = open
    if (cur != null) { LessonScreen(cur) { open = null }; return }
    Page {
        GoldCard {
            Text("🔥 سلسلة ${Store.liveStreak()} يوم • ⭐ ${Store.xp} XP • المستوى ${Store.level()}")
            LinearProgressIndicator(progress = { Store.done.size.toFloat() / Content.totalLessons }, Modifier.fillMaxWidth())
            Text("${Store.done.size} من ${Content.totalLessons} دروس")
        }
        Content.levels.forEach { lv ->
            val ok = Store.unlocked(lv.level)
            GoldCard {
                H("المستوى ${lv.level}: ${lv.title} ${if (ok) "" else "🔒"}")
                if (!ok) Text("أكمل دروس المستوى السابق لفتحه")
                lv.lessons.forEach { ls ->
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Text(ls.title, Modifier.weight(1f))
                        if (ls.id in Store.done) TextButton({ open = ls }) { Text("✔ مراجعة") } else Button({ open = ls }, enabled = ok) { Text("ابدأ") }
                    }
                }
            }
        }
        GoldCard(onClick = { go("calc") }) { Text("🧮 حاسبات الثروة", fontWeight = FontWeight.Bold) }
        GoldCard(onClick = { go("glossary") }) { Text("📖 قاموس المصطلحات", fontWeight = FontWeight.Bold) }
    }
}

@Composable fun MeScreen(go: (String) -> Unit) {
    val links = listOf("💡 نصائح المستثمرين" to "investors", "✅ العادات اليومية" to "habits", "🏆 الإنجازات والتحديات" to "achievements",
        "🧾 التقارير والإحصائيات" to "reports", "🤖 المدرب المالي" to "coach", "⚙️ الإعدادات والإشعارات" to "settings")
    Page {
        GoldCard {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Box(Modifier.size(56.dp).clip(CircleShape).background(Gold), contentAlignment = Alignment.Center) {
                    Text(Store.name.take(1), color = Navy, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                }
                Column { Text(Store.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold); Text("المستوى ${Store.level()} • 🔥 ${Store.liveStreak()} يوم") }
            }
            LinearProgressIndicator(progress = { (Store.xp % 100) / 100f }, Modifier.fillMaxWidth())
            Text("${Store.xp} XP • دقة الإجابات: ${Store.accuracy()}%")
        }
        links.forEach { (t, r) -> GoldCard(onClick = { go(r) }) { Text(t, fontWeight = FontWeight.Bold) } }
    }
}

@Composable fun InvestorsScreen() {
    var open by remember { mutableStateOf(-1) }
    val tip = Content.investors[Calendar.getInstance().get(Calendar.DAY_OF_YEAR) % Content.investors.size]
    Page {
        GoldCard { H("نصيحة اليوم"); Text("${tip.idea} (ملخص لفكرة ${tip.name})"); Text("درس تطبيقي: ${tip.lessons}") }
        Content.investors.forEachIndexed { i, v ->
            GoldCard(onClick = { open = if (open == i) -1 else i }) {
                H(v.name); Text(v.bio)
                if (open == i) {
                    Text("البداية: ${v.start}"); Text("كيف كوّن ثروته: ${v.wealth}"); Text("أهم قراراته: ${v.decisions}")
                    Text("أخطاؤه: ${v.mistakes}"); Text("استراتيجيته: ${v.strategy}"); Text("فكرته الشهيرة: ${v.idea}"); Text("الدرس لك: ${v.lessons}")
                }
            }
        }
        Text("ملخصات تعليمية عامة بصياغة مبسطة، وليست توصية استثمارية. راجع المصادر الأصلية للتفاصيل.", style = MaterialTheme.typography.bodySmall)
    }
}

@Composable fun HabitsScreen() {
    var g by remember { mutableStateOf("") }
    val hs = listOf("learn" to "📚 تعلّمت درساً اليوم", "review" to "🧾 راجعت مصروفاتي", "save" to "💰 ادخرت جزءاً من دخلي")
    Page {
        GoldCard { H("سلسلة الأيام"); Text("🔥 ${Store.liveStreak()} يوم متتالٍ • ⭐ ${Store.xp} XP") }
        GoldCard {
            H("عادات اليوم (+5 XP لكل عادة)")
            hs.forEach { (k, t) -> Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(Store.habitDone(k), { Store.toggleHabit(k) }); Text(t) } }
        }
        GoldCard {
            H("أهدافي المالية")
            OutlinedTextField(g, { g = it }, label = { Text("هدف جديد") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            Button({ if (g.isNotBlank()) { Store.goals = Store.goals + g.trim().replace("|", " "); Store.save(); g = "" } }) { Text("إضافة") }
            Store.goals.forEachIndexed { i, t -> Row(verticalAlignment = Alignment.CenterVertically) {
                Text("🎯 $t", Modifier.weight(1f)); TextButton({ Store.goals = Store.goals.filterIndexed { k, _ -> k != i }; Store.save() }) { Text("حذف") } } }
        }
    }
}

@Composable fun AchievementsScreen() {
    val d = Game.d
    val list = listOf(
        "🔥 سلسلة 3 أيام" to (Store.liveStreak() >= 3), "📚 أنهيت المستوى الأول" to Store.unlocked(2),
        "🏠 اشتريت عقاراً" to d.props.isNotEmpty(), "🏪 افتتحت متجراً" to d.shops.isNotEmpty(), "🚗 اشتريت سيارة" to d.cars.isNotEmpty(),
        "📈 استثمرت في الأسهم" to d.hold.values.any { it > 0 }, "💰 ثروة افتراضية 6,000" to (Game.netWorth() >= 6000),
        "🏆 ثروة افتراضية 10,000" to (Game.netWorth() >= 10000), "🎓 أكملت كل الدروس" to (Store.done.size == Content.totalLessons))
    Page {
        GoldCard { H("المستوى ${Store.level()}"); Text("${list.count { it.second }} من ${list.size} إنجازات") }
        list.forEach { (t, ok) -> GoldCard { Text("${if (ok) "✅" else "🔒"} $t") } }
    }
}

@Composable fun SettingsScreen() {
    val ctx = LocalContext.current
    val perm = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { }
    var n by remember { mutableStateOf(Store.name) }; var confirm by remember { mutableStateOf(false) }
    Page {
        GoldCard {
            H("الملف الشخصي")
            OutlinedTextField(n, { n = it }, label = { Text("الاسم") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            Button({ if (n.isNotBlank()) { Store.name = n.trim(); Store.save() } }) { Text("حفظ الاسم") }
            Text("المستوى الحالي: ${Store.level()}")
        }
        GoldCard {
            H("العرض")
            BtnRow { listOf("$", "ر.س", "د.إ", "ج.م", "€").forEach { c -> FilterChip(Store.cur == c, { Store.cur = c; Store.save() }, label = { Text(c) }) } }
            Text("رمز العملة للعرض فقط دون تحويل الأسعار.", style = MaterialTheme.typography.bodySmall)
            Row(verticalAlignment = Alignment.CenterVertically) { Text("الوضع الليلي", Modifier.weight(1f)); Switch(Store.dark, { Store.dark = it; Store.save() }) }
        }
        GoldCard {
            H("الإشعارات")
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("تذكير يومي بالدرس", Modifier.weight(1f))
                Switch(Store.notifOn, { on ->
                    Store.notifOn = on; Store.save()
                    if (on) { if (Build.VERSION.SDK_INT >= 33) perm.launch(Manifest.permission.POST_NOTIFICATIONS); Reminder.schedule(ctx, Store.notifHour) } else Reminder.cancel(ctx)
                })
            }
            Text("وقت التذكير:")
            BtnRow { listOf(8, 12, 18, 21).forEach { h -> FilterChip(Store.notifHour == h, {
                Store.notifHour = h; Store.save(); if (Store.notifOn) Reminder.schedule(ctx, h) }, label = { Text("$h:00") }) } }
        }
        GoldCard {
            H("المحاكاة")
            if (!confirm) OutlinedButton({ confirm = true }) { Text("إعادة ضبط المحاكاة") }
            else { Text("سيُحذف كل ما في المحاكاة ويعود رصيدك 5,000. هل أنت متأكد؟")
                Button({ Game.reset(); confirm = false }) { Text("نعم، أعد الضبط") }; TextButton({ confirm = false }) { Text("إلغاء") } }
        }
        GoldCard {
            H("الخصوصية والمساعدة")
            Text("بياناتك محفوظة على جهازك فقط ولا تُرسل لأي جهة. المزامنة السحابية وحسابات الدخول غير متاحة في هذه النسخة.")
            Text("المحتوى تعليمي ولا يمثل نصيحة استثمارية. المحاكاة بأموال افتراضية وأسعار تعليمية وليست حقيقية.")
        }
    }
}
