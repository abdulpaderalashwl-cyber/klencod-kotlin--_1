package com.wealthacademy.app.data
import android.content.Context
import android.content.SharedPreferences
import android.util.Base64
import androidx.compose.runtime.*
import java.io.*
import kotlin.math.pow
import kotlin.random.Random

data class Prop(val cid: Int, val buy: Double, val rented: Boolean = false, val improved: Boolean = false) : Serializable { companion object { private const val serialVersionUID = 1L } }
data class Shop(val type: Int, val stock: Int, val price: Double, val unitCost: Double, val lastProfit: Double = 0.0) : Serializable { companion object { private const val serialVersionUID = 1L } }
data class OwnCar(val name: String, val year: Int, val km: Int, val cond: Int, val buy: Double, val ref: Double) : Serializable { companion object { private const val serialVersionUID = 1L } }
data class Listing(val id: Int, val name: String, val ref: Double, val year: Int, val km: Int, val cond: Int, val ask: Double, val fair: Double) : Serializable { companion object { private const val serialVersionUID = 1L } }
data class Tx(val month: Int, val kind: String, val label: String, val amount: Double) : Serializable { companion object { private const val serialVersionUID = 1L } }
data class GameData(
    val cash: Double = 5000.0, val debt: Double = 0.0, val month: Int = 0,
    val props: List<Prop> = emptyList(), val shops: List<Shop> = emptyList(), val cars: List<OwnCar> = emptyList(),
    val hold: Map<Int, Int> = emptyMap(), val prices: List<Double> = emptyList(), val prev: List<Double> = emptyList(),
    val reIdx: Double = 1.0, val carIdx: Double = 1.0, val demand: Double = 1.0, val cost: Double = 1.0, val comp: Double = 1.0,
    val listings: List<Listing> = emptyList(), val tx: List<Tx> = emptyList(), val worth: List<Double> = listOf(5000.0), val event: String = ""
) : Serializable { companion object { private const val serialVersionUID = 1L } }

data class PropC(val name: String, val loc: String, val area: Int, val base: Double, val rent: Double, val maint: Double)
data class ShopC(val name: String, val unit: Double, val ref: Double, val demand: Int)
data class CarC(val name: String, val ref: Double)
data class Co(val name: String, val beta: Double, val start: Double)
data class Ev(val t: String, val st: Double, val re: Double, val car: Double, val dm: Double, val co: Double, val cp: Double)

object Cat {
    val props = listOf(
        PropC("أرض زراعية", "حي النخيل", 500, 1800.0, 0.0, 3.0), PropC("أرض سكنية", "حي الندى", 300, 2600.0, 0.0, 4.0),
        PropC("شقة صغيرة", "وسط المدينة", 60, 4200.0, 30.0, 8.0), PropC("محل تجاري", "الشارع التجاري", 40, 6000.0, 48.0, 10.0),
        PropC("شقة عائلية", "حي الياسمين", 110, 7500.0, 52.0, 14.0), PropC("منزل مستقل", "حي الروضة", 180, 14000.0, 95.0, 25.0))
    val shops = listOf(
        ShopC("متجر منظفات", 2.0, 3.2, 300), ShopC("متجر مواد غذائية", 1.5, 2.0, 600), ShopC("متجر ملابس", 8.0, 15.0, 70),
        ShopC("متجر إلكترونيات", 40.0, 52.0, 25), ShopC("متجر أدوات منزلية", 5.0, 8.5, 90), ShopC("متجر قطع غيار", 12.0, 20.0, 45))
    val cars = listOf(CarC("تويوتا كورولا", 5200.0), CarC("هيونداي إلنترا", 4600.0), CarC("نيسان صني", 3200.0), CarC("كيا سيراتو", 4400.0),
        CarC("هوندا سيفيك", 5600.0), CarC("فورد فوكس", 3000.0), CarC("شيفروليه أوبترا", 2800.0), CarC("ميتسوبيشي لانسر", 3400.0),
        CarC("مازدا 3", 4800.0), CarC("سوزوكي سويفت", 3100.0))
    val cos = listOf(Co("شركة التقنية التعليمية", 1.4, 50.0), Co("شركة الأغذية التعليمية", 0.6, 30.0), Co("شركة الطاقة التعليمية", 1.0, 40.0),
        Co("البنك التعليمي", 0.8, 25.0), Co("شركة العقارات التعليمية", 1.1, 35.0))
    val events = listOf(
        Ev("ازدهار اقتصادي: زاد الإنفاق وارتفعت الأسواق", 0.05, 0.03, 0.02, 0.08, 0.01, 0.0),
        Ev("رفع أسعار الفائدة: تراجع الأسهم والعقارات", -0.04, -0.03, -0.02, -0.03, 0.0, 0.0),
        Ev("أزمة سلاسل توريد: ارتفعت تكلفة البضائع", -0.01, 0.0, 0.03, -0.02, 0.10, 0.0),
        Ev("منافس جديد افتتح قرب متاجرك", 0.0, 0.0, 0.0, 0.0, 0.0, 0.10),
        Ev("موسم تسوق: زاد الطلب على البضائع", 0.01, 0.0, 0.0, 0.12, 0.0, 0.0),
        Ev("ركود اقتصادي: انخفض الطلب والأسعار", -0.07, -0.04, -0.04, -0.10, -0.02, 0.0),
        Ev("طلب قوي على السكن: ارتفعت أسعار العقارات", 0.0, 0.05, 0.0, 0.0, 0.0, 0.0),
        Ev("انخفاض أسعار الشحن: تراجعت تكلفة البضائع", 0.01, 0.0, 0.0, 0.0, -0.06, 0.0),
        Ev("هدوء في السوق: لا أحداث مؤثرة", 0.0, 0.0, 0.0, 0.0, 0.0, 0.0),
        Ev("هدوء في السوق: لا أحداث مؤثرة", 0.0, 0.0, 0.0, 0.0, 0.0, 0.0))
}

object Game {
    private lateinit var sp: SharedPreferences
    var d by mutableStateOf(GameData())

    fun init(c: Context) { sp = c.getSharedPreferences("wa_game", Context.MODE_PRIVATE); d = load() ?: fresh() }
    private fun fresh(): GameData { val p = Cat.cos.map { it.start }; return GameData(prices = p, prev = p, listings = gen(0, 1.0)) }
    private fun load(): GameData? {
        val s = sp.getString("g", null) ?: return null
        return try { ObjectInputStream(ByteArrayInputStream(Base64.decode(s, Base64.DEFAULT))).use { it.readObject() as GameData } } catch (e: Exception) { null }
    }
    fun save() {
        val b = ByteArrayOutputStream(); ObjectOutputStream(b).use { it.writeObject(d) }
        sp.edit().putString("g", Base64.encodeToString(b.toByteArray(), Base64.DEFAULT)).apply()
    }
    fun reset() { d = fresh(); save() }
    private fun upd(f: (GameData) -> GameData) { d = f(d); save() }
    private fun GameData.addTx(kind: String, label: String, amt: Double) = copy(tx = (tx + Tx(month, kind, label, amt)).takeLast(400))

    // ---- valuation ----
    fun reValue(p: Prop) = Cat.props[p.cid].base * d.reIdx * (if (p.improved) 1.12 else 1.0)
    fun rentOf(p: Prop) = Cat.props[p.cid].rent * (0.5 + 0.5 * d.reIdx) * (if (p.improved) 1.1 else 1.0)
    fun fair(ref: Double, year: Int, cond: Int, idx: Double) = ref * (0.4 + 0.6 * cond / 100.0) * maxOf(0.4, 1 - (2026 - year) * 0.03) * idx
    fun carFair(c: OwnCar) = fair(c.ref, c.year, c.cond, d.carIdx)
    fun propsValue() = d.props.sumOf { reValue(it) }
    fun carsValue() = d.cars.sumOf { carFair(it) }
    fun shopsValue() = d.shops.sumOf { 800.0 + it.stock * it.unitCost }
    fun stocksValue() = d.hold.entries.sumOf { it.value * d.prices[it.key] }
    fun assets() = propsValue() + carsValue() + shopsValue()
    fun netWorth() = d.cash + assets() + stocksValue() - d.debt
    fun income() = d.tx.filter { it.amount > 0 && it.kind != "trade" }.sumOf { it.amount }
    fun expenses() = -d.tx.filter { it.amount < 0 && it.kind != "trade" }.sumOf { it.amount }
    fun demandOf(s: Shop, dm: Double, cp: Double): Int { val c = Cat.shops[s.type]; return (c.demand * dm / cp * (c.ref / s.price).pow(1.5)).toInt() }
    fun batch(t: Int) = (Cat.shops[t].demand * 0.6).toInt()

    // ---- real estate ----
    fun buyProp(cid: Int): String? {
        val c = Cat.props[cid]; val price = c.base * d.reIdx
        if (price > d.cash) return "الرصيد غير كافٍ"
        upd { it.copy(cash = it.cash - price, props = it.props + Prop(cid, price)).addTx("trade", "شراء ${c.name}", -price) }; return null
    }
    fun sellProp(i: Int): String? {
        val p = d.props[i]; val v = reValue(p) * 0.98
        upd { it.copy(cash = it.cash + v, props = it.props.filterIndexed { k, _ -> k != i }).addTx("trade", "بيع ${Cat.props[p.cid].name}", v) }; return null
    }
    fun toggleRent(i: Int) = upd { it.copy(props = it.props.mapIndexed { k, p -> if (k == i) p.copy(rented = !p.rented) else p }) }
    fun improve(i: Int): String? {
        val p = d.props[i]; val c = Cat.props[p.cid]; val cost = c.base * 0.10
        if (p.improved) return "العقار مُطوَّر بالفعل"
        if (cost > d.cash) return "الرصيد غير كافٍ"
        upd { it.copy(cash = it.cash - cost, props = it.props.mapIndexed { k, x -> if (k == i) x.copy(improved = true) else x }).addTx("expense", "تطوير ${c.name}", -cost) }; return null
    }

    // ---- shops ----
    fun openShop(t: Int): String? {
        if (1200.0 > d.cash) return "الرصيد غير كافٍ"
        val c = Cat.shops[t]
        upd { it.copy(cash = it.cash - 1200.0, shops = it.shops + Shop(t, 0, c.ref, c.unit * it.cost)).addTx("trade", "افتتاح ${c.name}", -1200.0) }; return null
    }
    fun restock(i: Int): String? {
        val s = d.shops[i]; val c = Cat.shops[s.type]; val unit = c.unit * d.cost; val n = batch(s.type); val cost = n * unit
        if (cost > d.cash) return "الرصيد غير كافٍ لشراء الدفعة"
        val ns = s.stock + n; val avg = (s.stock * s.unitCost + n * unit) / ns
        upd { it.copy(cash = it.cash - cost, shops = it.shops.mapIndexed { k, x -> if (k == i) x.copy(stock = ns, unitCost = avg) else x }).addTx("expense", "بضاعة ${c.name}", -cost) }; return null
    }
    fun scalePrice(i: Int, f: Double) = upd { it.copy(shops = it.shops.mapIndexed { k, x ->
        if (k == i) { val r = Cat.shops[x.type].ref; x.copy(price = (x.price * f).coerceIn(r * 0.5, r * 2.0)) } else x }) }
    fun closeShop(i: Int) {
        val s = d.shops[i]; val v = 600.0 + s.stock * s.unitCost * 0.7
        upd { it.copy(cash = it.cash + v, shops = it.shops.filterIndexed { k, _ -> k != i }).addTx("trade", "إغلاق ${Cat.shops[s.type].name}", v) }
    }

    // ---- cars ----
    private fun gen(m: Int, idx: Double): List<Listing> {
        val r = Random(m * 977 + 13)
        return (0 until 6).map { id ->
            val c = Cat.cars[r.nextInt(Cat.cars.size)]; val year = 2008 + r.nextInt(16); val cond = 30 + r.nextInt(66); val km = 20000 + r.nextInt(230000)
            val f = fair(c.ref, year, cond, idx); Listing(id, c.name, c.ref, year, km, cond, f * (0.8 + r.nextDouble() * 0.35), f)
        }
    }
    fun buyCar(l: Listing): String? {
        if (l.ask > d.cash) return "الرصيد غير كافٍ"
        upd { it.copy(cash = it.cash - l.ask, cars = it.cars + OwnCar(l.name, l.year, l.km, l.cond, l.ask, l.ref), listings = it.listings.filter { x -> x.id != l.id })
            .addTx("trade", "شراء ${l.name}", -l.ask) }; return null
    }
    fun repairCost(c: OwnCar) = (minOf(100, c.cond + 30) - c.cond) * c.ref * 0.003
    fun repair(i: Int): String? {
        val c = d.cars[i]; val cost = repairCost(c)
        if (c.cond >= 100) return "السيارة بحالة ممتازة"
        if (cost > d.cash) return "الرصيد غير كافٍ"
        upd { it.copy(cash = it.cash - cost, cars = it.cars.mapIndexed { k, x -> if (k == i) x.copy(cond = minOf(100, x.cond + 30)) else x }).addTx("expense", "إصلاح ${c.name}", -cost) }; return null
    }
    fun sellCar(i: Int) {
        val c = d.cars[i]; val v = carFair(c) * 0.97
        upd { it.copy(cash = it.cash + v, cars = it.cars.filterIndexed { k, _ -> k != i }).addTx("trade", "بيع ${c.name}", v) }
    }

    // ---- stocks ----
    fun buyStock(i: Int, q: Int): String? {
        val cost = d.prices[i] * q
        if (cost > d.cash) return "الرصيد غير كافٍ"
        upd { it.copy(cash = it.cash - cost, hold = it.hold + (i to ((it.hold[i] ?: 0) + q))).addTx("trade", "شراء $q من ${Cat.cos[i].name}", -cost) }; return null
    }
    fun sellStock(i: Int, q: Int): String? {
        val h = d.hold[i] ?: 0
        if (h < q) return "لا تملك كمية كافية"
        val v = d.prices[i] * q
        upd { it.copy(cash = it.cash + v, hold = it.hold + (i to (h - q))).addTx("trade", "بيع $q من ${Cat.cos[i].name}", v) }; return null
    }

    // ---- money ----
    fun borrow(): String? {
        if (d.debt + 1000 > 5000) return "تجاوزت حد الاقتراض (5,000)"
        upd { it.copy(cash = it.cash + 1000.0, debt = it.debt + 1000.0).addTx("trade", "قرض تعليمي", 1000.0) }; return null
    }
    fun repay(): String? {
        val a = minOf(1000.0, d.debt)
        if (a <= 0.0) return "لا توجد ديون"
        if (a > d.cash) return "الرصيد غير كافٍ"
        upd { it.copy(cash = it.cash - a, debt = it.debt - a).addTx("trade", "سداد قرض", -a) }; return null
    }
    fun addManual(label: String, amt: Double) = upd { it.copy(cash = it.cash + amt).addTx("manual", label.ifBlank { if (amt >= 0) "دخل" else "مصروف" }, amt) }
    fun deleteTx(i: Int) {
        val t = d.tx[i]; if (t.kind != "manual") return
        upd { it.copy(cash = it.cash - t.amount, tx = it.tx.filterIndexed { k, _ -> k != i }) }
    }

    // ---- time ----
    fun nextMonth() {
        val s = d; val m = s.month + 1; val rnd = Random(m * 104729 + 17); val ev = Cat.events[rnd.nextInt(Cat.events.size)]
        var tx = s.tx; var cash = s.cash
        val reIdx = (s.reIdx * (1 + 0.003 + ev.re + (rnd.nextDouble() - 0.5) * 0.01)).coerceIn(0.5, 2.0)
        val carIdx = (s.carIdx * (1 - 0.002 + ev.car + (rnd.nextDouble() - 0.5) * 0.01)).coerceIn(0.5, 1.6)
        val demand = (s.demand + (1 - s.demand) * 0.3 + ev.dm).coerceIn(0.5, 1.6)
        val cost = (s.cost + (1 - s.cost) * 0.3 + ev.co).coerceIn(0.7, 1.6)
        val comp = (s.comp + (1 - s.comp) * 0.2 + ev.cp).coerceIn(0.8, 1.6)
        val prices = s.prices.mapIndexed { i, p -> (p * (1 + 0.007 + Cat.cos[i].beta * ev.st + (rnd.nextDouble() - 0.5) * 0.08)).coerceAtLeast(1.0) }
        for (p in s.props) {
            val c = Cat.props[p.cid]
            if (p.rented && c.rent > 0 && rnd.nextDouble() >= 0.1) {
                val r = c.rent * (0.5 + 0.5 * reIdx) * (if (p.improved) 1.1 else 1.0)
                cash += r; tx = tx + Tx(m, "income", "إيجار ${c.name}", r)
            }
            cash -= c.maint; tx = tx + Tx(m, "expense", "صيانة ${c.name}", -c.maint)
        }
        val shops = s.shops.map { sh ->
            val c = Cat.shops[sh.type]; val sold = minOf(sh.stock, demandOf(sh, demand, comp)); val rev = sold * sh.price
            cash += rev - 160.0
            if (rev > 0) tx = tx + Tx(m, "income", "مبيعات ${c.name}", rev)
            tx = tx + Tx(m, "expense", "إيجار ومصاريف ${c.name}", -160.0)
            sh.copy(stock = sh.stock - sold, lastProfit = rev - sold * sh.unitCost - 160.0)
        }
        val cars = s.cars.map { c ->
            cash -= 15.0; tx = tx + Tx(m, "expense", "تأمين وصيانة ${c.name}", -15.0)
            c.copy(cond = maxOf(5, c.cond - 1), km = c.km + 1000)
        }
        val n = s.copy(cash = cash, debt = s.debt * 1.01, month = m, prices = prices, prev = s.prices, reIdx = reIdx, carIdx = carIdx, demand = demand,
            cost = cost, comp = comp, shops = shops, cars = cars, listings = gen(m, carIdx), tx = tx.takeLast(400), event = ev.t)
        d = n; d = n.copy(worth = n.worth + netWorth()); save()
    }

    // ---- coach (educational, rule-based) ----
    fun coach(accuracy: Int, attempts: Int): List<String> {
        val t = mutableListOf<String>(); val nw = netWorth()
        if (d.cash < 0) t += "رصيدك النقدي سالب. سدّد التزاماتك أو بِع أصلاً، وتجنب الاقتراض لتغطية المصاريف الجارية."
        if (nw > 0 && d.cash / nw > 0.7 && d.month >= 2) t += "أكثر من 70% من ثروتك نقد. النقد الراكد يفقد قوته الشرائية مع التضخم، فادرس توزيع جزء منه على أصول مناسبة."
        if (nw > 0) {
            val parts = mapOf("العقارات" to propsValue(), "السيارات" to carsValue(), "المتاجر" to shopsValue(), "الأسهم" to stocksValue())
            parts.forEach { (k, v) -> if (v / nw > 0.6) t += "أكثر من 60% من ثروتك في $k. التركيز العالي يرفع المخاطرة، فكّر في التنويع." }
        }
        d.shops.forEach { if (it.lastProfit < 0) t += "${Cat.shops[it.type].name} خسر الشهر الماضي. راجع السعر والمخزون والمنافسة." }
        d.cars.forEach { if (carFair(it) < it.buy * 0.9) t += "قيمة ${it.name} أقل من سعر شرائها بأكثر من 10%. راجع الحالة والصيانة قبل البيع." }
        if (d.debt > 0) t += "عليك دين بفائدة 1% شهرياً. سداده مبكراً يوفر عليك تكلفة التمويل."
        if (d.props.isEmpty() && d.shops.isEmpty() && d.cars.isEmpty() && d.hold.values.sum() == 0 && d.month >= 1) t += "لم تستثمر بعد. ابدأ بصفقة صغيرة بعد إكمال درس، وراقب أثرها."
        if (attempts >= 5 && accuracy < 60) t += "نسبة إجاباتك الصحيحة منخفضة. أعد الدروس قبل المخاطرة بقرارات أكبر."
        if (t.isEmpty()) t += "أداؤك متوازن حتى الآن. استمر وتوسع تدريجياً وراجع قراراتك بعد كل حدث في السوق."
        return t
    }
}
