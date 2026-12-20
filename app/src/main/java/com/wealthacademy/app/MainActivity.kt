package com.wealthacademy.app
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.compose.*
import com.wealthacademy.app.data.*
import com.wealthacademy.app.ui.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Store.init(applicationContext); Game.init(applicationContext)
        if (Store.notifOn) Reminder.schedule(applicationContext, Store.notifHour)
        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                WealthTheme(Store.dark) { Surface(color = MaterialTheme.colorScheme.background) { App() } }
            }
        }
    }
}

private val tabs = listOf("home" to "الرئيسية", "learn" to "التعلم", "invest" to "الاستثمار", "wallet" to "المحفظة", "me" to "حسابي")
private val titles = mapOf("home" to "تعلّم الاستثمار", "learn" to "التعلم اليومي", "invest" to "المحاكاة الاستثمارية", "wallet" to "لوحة التحكم المالية",
    "me" to "حسابي", "realestate" to "العقارات والأراضي", "shops" to "المشاريع والمتاجر", "cars" to "تجارة السيارات", "market" to "سوق الأسهم",
    "investors" to "نصائح المستثمرين", "habits" to "العادات اليومية", "achievements" to "الإنجازات والتحديات", "reports" to "التقارير والإحصائيات",
    "settings" to "الإعدادات والإشعارات", "coach" to "المدرب المالي", "calc" to "حاسبات الثروة", "glossary" to "قاموس المصطلحات")

@Composable fun TopBar(route: String?, nav: NavHostController) {
    val main = route == null || tabs.any { it.first == route }
    Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
        if (main) Image(painterResource(R.drawable.logo), null, Modifier.padding(horizontal = 6.dp).size(34.dp).clip(RoundedCornerShape(8.dp)))
        else IconButton({ nav.popBackStack() }) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "رجوع") }
        Text(titles[route] ?: "تعلّم الاستثمار", Modifier.weight(1f), color = accent(), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        IconButton({ nav.navigate("settings") { launchSingleTop = true } }) { Icon(Icons.Default.Notifications, "الإشعارات") }
        IconButton({ nav.navigate("settings") { launchSingleTop = true } }) { Icon(Icons.Default.Settings, "الإعدادات") }
    }
}

@Composable
fun App() {
    if (Store.name.isBlank()) { WelcomeScreen(); return }
    val nav = rememberNavController()
    val route = nav.currentBackStackEntryAsState().value?.destination?.route
    val go: (String) -> Unit = { nav.navigate(it) { launchSingleTop = true } }
    Scaffold(containerColor = MaterialTheme.colorScheme.background, topBar = { TopBar(route, nav) }, bottomBar = {
        NavigationBar {
            tabs.forEach { (r, label) ->
                NavigationBarItem(selected = route == r, onClick = { nav.navigate(r) { launchSingleTop = true } },
                    icon = { Icon(tabIcon(r), null) }, label = { Text(label) })
            }
        }
    }) { pad ->
        NavHost(nav, "home", Modifier.padding(pad)) {
            composable("home") { HomeScreen(go) }
            composable("learn") { LearnScreen(go) }
            composable("invest") { InvestScreen(go) }
            composable("wallet") { WalletScreen() }
            composable("me") { MeScreen(go) }
            composable("realestate") { RealEstateScreen() }
            composable("shops") { ShopsScreen() }
            composable("cars") { CarsScreen() }
            composable("market") { MarketScreen() }
            composable("investors") { InvestorsScreen() }
            composable("habits") { HabitsScreen() }
            composable("achievements") { AchievementsScreen() }
            composable("reports") { ReportsScreen() }
            composable("settings") { SettingsScreen() }
            composable("coach") { CoachScreen() }
            composable("calc") { CalculatorsScreen() }
            composable("glossary") { GlossaryScreen() }
        }
    }
}