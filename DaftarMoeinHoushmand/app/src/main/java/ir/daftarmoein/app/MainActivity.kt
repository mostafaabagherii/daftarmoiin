package ir.daftarmoein.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.NumberFormat
import java.util.Locale

private val Navy = Color(0xFF101A2B)
private val Panel = Color(0xFF1B2940)
private val Gold = Color(0xFFE0B85A)
private val Mint = Color(0xFF83D6A5)
private val Pink = Color(0xFFFFA6C8)
private val TextMain = Color(0xFFF4F1E8)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { DaftarApp() }
    }
}

private enum class Page { HOME, LOGIN, CREDIT, DEBIT, LEDGER, INCOMING }
private data class Entry(val date: String, val subject: String, val amount: Long, val credit: Boolean)

@Composable
private fun DaftarApp() {
    var page by remember { mutableStateOf(Page.HOME) }
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var authenticated by remember { mutableStateOf(false) }
    var balance by remember { mutableLongStateOf(0L) }
    val entries = remember { mutableStateListOf<Entry>() }

    MaterialTheme(colorScheme = darkColorScheme(
        background = Navy, surface = Panel, primary = Gold,
        onBackground = TextMain, onSurface = TextMain
    )) {
        CompositionLocalProvider(LocalLayoutDirection provides androidx.compose.ui.unit.LayoutDirection.Rtl) {
            Surface(Modifier.fillMaxSize(), color = Navy) {
                when (page) {
                    Page.HOME -> HomeScreen(
                        balance = if (authenticated) balance else null,
                        onCredit = { if (authenticated) page = Page.CREDIT else page = Page.LOGIN },
                        onDebit = { if (authenticated) page = Page.DEBIT else page = Page.LOGIN },
                        onLedger = { if (authenticated) page = Page.LEDGER else page = Page.LOGIN },
                        onIncoming = { if (authenticated) page = Page.INCOMING else page = Page.LOGIN },
                        onPower = { page = if (authenticated) Page.HOME else Page.LOGIN }
                    )
                    Page.LOGIN -> LoginScreen(
                        username, { username = it }, password, { password = it },
                        onDone = { authenticated = true; page = Page.HOME }
                    )
                    Page.CREDIT, Page.DEBIT -> EntryScreen(
                        credit = page == Page.CREDIT,
                        currentBalance = balance,
                        onBack = { page = Page.HOME },
                        onConfirm = { subject, amount ->
                            val credit = page == Page.CREDIT
                            entries.add(Entry("تاریخ دستگاه", subject, amount, credit))
                            balance += if (credit) amount else -amount
                            page = Page.HOME
                        }
                    )
                    Page.LEDGER -> LedgerScreen(entries, balance) { page = Page.HOME }
                    Page.INCOMING -> IncomingScreen { page = Page.HOME }
                }
            }
        }
    }
}

@Composable
private fun AppTitle() {
    Text("دفتر معین هوشمند", color = Gold, fontSize = 23.sp, fontWeight = FontWeight.Bold)
}

@Composable
private fun HomeScreen(
    balance: Long?, onCredit: () -> Unit, onDebit: () -> Unit,
    onLedger: () -> Unit, onIncoming: () -> Unit, onPower: () -> Unit
) {
    Column(Modifier.fillMaxSize().padding(18.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        AppTitle()
        Spacer(Modifier.height(20.dp))
        Box(
            Modifier.fillMaxWidth().height(150.dp)
                .border(2.dp, Gold, RoundedCornerShape(24.dp))
                .background(Panel, RoundedCornerShape(24.dp)),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("شمارشگر من", color = Gold, fontSize = 18.sp)
                Text(balance?.let { money(it) } ?: "— — —", color = TextMain, fontSize = 27.sp, fontWeight = FontWeight.Bold)
                Text("ریال", color = TextMain.copy(alpha = .7f), fontSize = 13.sp)
            }
        }
        Spacer(Modifier.height(28.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            DiamondButton("بستانکاری من", Modifier.weight(1f), onCredit)
            DiamondButton("بدهکاری من", Modifier.weight(1f), onDebit)
        }
        Spacer(Modifier.weight(1f))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            SmallButton("لیست حساب‌ها", Modifier.weight(1f), onLedger)
            SmallButton("ON / OFF", Modifier.weight(1f), onPower)
            SmallButton("حساب‌های ورودی", Modifier.weight(1f), onIncoming)
        }
    }
}

@Composable
private fun DiamondButton(label: String, modifier: Modifier, onClick: () -> Unit) {
    Button(onClick = onClick, modifier = modifier.height(112.dp), shape = RoundedCornerShape(22.dp),
        colors = ButtonDefaults.buttonColors(containerColor = Panel)) {
        Text(label, color = Gold, textAlign = TextAlign.Center, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun SmallButton(label: String, modifier: Modifier, onClick: () -> Unit) {
    Button(onClick = onClick, modifier = modifier.height(68.dp), shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(containerColor = Panel), contentPadding = PaddingValues(4.dp)) {
        Text(label, color = TextMain, textAlign = TextAlign.Center, fontSize = 12.sp)
    }
}

@Composable
private fun LoginScreen(
    username: String, onUsername: (String) -> Unit, password: String,
    onPassword: (String) -> Unit, onDone: () -> Unit
) {
    var confirm by remember { mutableStateOf("") }
    Column(Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.Center) {
        AppTitle()
        Spacer(Modifier.height(22.dp))
        Text("برای فعال‌سازی، نام کاربری و رمز عبور تعیین کنید.", color = TextMain)
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(username, onUsername, label = { Text("نام کاربری") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(password, onPassword, label = { Text("رمز عبور") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(confirm, { confirm = it }, label = { Text("تکرار رمز عبور") }, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(18.dp))
        Button(onClick = onDone, enabled = username.isNotBlank() && password.length >= 8 && password == confirm,
            modifier = Modifier.fillMaxWidth()) { Text("ثبت و ورود") }
        Text("نسخه نمایشی: ذخیره امن حساب کاربری هنوز پیاده‌سازی نشده است.", color = Pink, fontSize = 12.sp)
    }
}

@Composable
private fun EntryScreen(
    credit: Boolean, currentBalance: Long, onBack: () -> Unit,
    onConfirm: (String, Long) -> Unit
) {
    var subject by remember { mutableStateOf("") }
    var amountText by remember { mutableStateOf("") }
    val amount = amountText.toLongOrNull() ?: 0L
    val newBalance = if (credit) currentBalance + amount else currentBalance - amount
    Column(Modifier.fillMaxSize().padding(20.dp)) {
        Text(if (credit) "ثبت بستانکاری" else "ثبت بدهکاری", color = Gold, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(18.dp))
        FieldCard("تاریخ شمسی", "تاریخ خودکار دستگاه")
        Spacer(Modifier.height(10.dp))
        OutlinedTextField(subject, { subject = it }, label = { Text(if (credit) "موضوع بستانکاری" else "موضوع بدهکاری") }, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(10.dp))
        OutlinedTextField(amountText, { amountText = it.filter(Char::isDigit) }, label = { Text("مبلغ (ریال)") }, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(10.dp))
        FieldCard("جمع موجودی", money(newBalance) + " ریال")
        Spacer(Modifier.weight(1f))
        Button(onClick = { onConfirm(subject, amount) }, enabled = subject.isNotBlank() && amount > 0,
            modifier = Modifier.fillMaxWidth().height(64.dp), colors = ButtonDefaults.buttonColors(containerColor = Mint)) {
            Text("تأیید نهایی", color = Navy, fontWeight = FontWeight.Bold)
        }
        Text("در این نمونه، تأیید با لمس معمولی است؛ تأیید سه‌ثانیه‌ای و ملودی در مرحله بعد افزوده می‌شود.", color = Pink, fontSize = 11.sp)
        TextButton(onClick = onBack) { Text("بازگشت") }
    }
}

@Composable
private fun FieldCard(title: String, value: String) {
    Column(Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(14.dp)).padding(14.dp)) {
        Text(title, color = Gold, fontWeight = FontWeight.Bold)
        Text(value, color = TextMain)
    }
}

@Composable
private fun LedgerScreen(entries: List<Entry>, balance: Long, onBack: () -> Unit) {
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text("لیست حساب‌ها", color = Gold, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Text("مانده: ${money(balance)} ریال", color = TextMain)
        Spacer(Modifier.height(12.dp))
        Row(Modifier.fillMaxWidth().background(Panel).padding(8.dp)) {
            listOf("تاریخ", "موضوع", "بدهکار", "بستانکار").forEach {
                Text(it, modifier = Modifier.weight(1f), color = Gold, fontSize = 11.sp, textAlign = TextAlign.Center)
            }
        }
        LazyColumn {
            items(entries) { e ->
                Row(Modifier.fillMaxWidth().padding(vertical = 9.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(e.date, Modifier.weight(1f), color = TextMain, fontSize = 10.sp)
                    Text(e.subject, Modifier.weight(1f), color = TextMain, fontSize = 10.sp)
                    Text(if (e.credit) "—" else money(e.amount), Modifier.weight(1f), color = TextMain, fontSize = 10.sp)
                    Text(if (e.credit) money(e.amount) else "—", Modifier.weight(1f), color = TextMain, fontSize = 10.sp)
                }
                HorizontalDivider(color = Panel)
            }
        }
        TextButton(onClick = onBack) { Text("بازگشت") }
    }
}

@Composable
private fun IncomingScreen(onBack: () -> Unit) {
    Column(Modifier.fillMaxSize().padding(20.dp)) {
        Text("حساب‌های ورودی", color = Gold, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(12.dp))
        Text("دریافت خودکار پیامک بانکی در این نسخه هنوز فعال نشده است.", color = TextMain)
        Text("پس از بررسی مجوزها و الگوی پیامک بانک‌ها، تراکنش‌های مثبت و منفی به‌صورت امن استخراج خواهند شد.", color = TextMain.copy(alpha = .75f))
        Spacer(Modifier.weight(1f))
        TextButton(onClick = onBack) { Text("بازگشت") }
    }
}

private fun money(value: Long): String =
    NumberFormat.getIntegerInstance(Locale("fa", "IR")).format(value)
