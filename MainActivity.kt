package com.assem.services

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Navy = Color(0xFF123B70)
private val Blue = Color(0xFF2479C9)
private val Pale = Color(0xFFF2F6FC)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { AssemApp() }
    }
}

@Composable
fun AssemApp() {
    var page by remember { mutableStateOf("home") }
    var selectedService by remember { mutableStateOf("شحن رصيد") }

    MaterialTheme(
        colorScheme = lightColorScheme(primary = Navy, secondary = Blue, background = Pale)
    ) {
        Scaffold(
            bottomBar = {
                NavigationBar(containerColor = Color.White) {
                    NavigationBarItem(selected = page == "home", onClick = { page = "home" },
                        icon = { Icon(Icons.Default.Home, null) }, label = { Text("الرئيسية") })
                    NavigationBarItem(selected = page == "orders", onClick = { page = "orders" },
                        icon = { Icon(Icons.Default.ReceiptLong, null) }, label = { Text("طلباتي") })
                    NavigationBarItem(selected = page == "admin", onClick = { page = "admin" },
                        icon = { Icon(Icons.Default.Settings, null) }, label = { Text("الإدارة") })
                    NavigationBarItem(selected = page == "account", onClick = { page = "account" },
                        icon = { Icon(Icons.Default.Person, null) }, label = { Text("حسابي") })
                }
            }
        ) { padding ->
            when (page) {
                "home" -> HomeScreen(padding) { service -> selectedService = service; page = "service" }
                "service" -> ServiceScreen(selectedService, padding) { page = "home" }
                "orders" -> InfoScreen("طلباتي", "ستظهر هنا طلبات الشحن والفواتير وحجوزات القطارات بعد ربط قاعدة البيانات.", padding)
                "admin" -> AdminScreen(padding)
                else -> AccountScreen(padding)
            }
        }
    }
}

@Composable
fun Header(title: String, subtitle: String) {
    Column(Modifier.fillMaxWidth().background(Navy).padding(22.dp)) {
        Text("عاصم الشندويلي", color = Color.White, fontSize = 23.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(12.dp))
        Text(title, color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Text(subtitle, color = Color(0xFFDCEAFF), fontSize = 13.sp)
    }
}

@Composable
fun HomeScreen(padding: PaddingValues, onSelect: (String) -> Unit) {
    val services = listOf(
        Triple("شحن رصيد", Icons.Default.PhoneAndroid, "كل الشبكات"),
        Triple("باقات الإنترنت", Icons.Default.Wifi, "باقات وتجديد"),
        Triple("دفع الفواتير", Icons.Default.Receipt, "موبايل وأرضي"),
        Triple("حجز القطارات", Icons.Default.Train, "استعلام وطلب حجز"),
        Triple("كهرباء ومياه", Icons.Default.Bolt, "فواتير المرافق"),
        Triple("خدمات أخرى", Icons.Default.GridView, "خدمات إضافية")
    )
    Column(Modifier.padding(padding).fillMaxSize().background(Pale).verticalScroll(rememberScrollState())) {
        Header("كل خدماتك في مكان واحد", "شحن • فواتير • إنترنت • قطارات")
        Text("اختار الخدمة", Modifier.padding(start = 16.dp, top = 18.dp, bottom = 8.dp),
            fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Navy)
        services.chunked(2).forEach { row ->
            Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                row.forEach { item ->
                    Card(
                        modifier = Modifier.weight(1f).padding(vertical = 6.dp).clickable { onSelect(item.first) },
                        shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = Color.White)
                    ) {
                        Column(Modifier.fillMaxWidth().padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(item.second, null, tint = Blue, modifier = Modifier.size(34.dp))
                            Spacer(Modifier.height(8.dp))
                            Text(item.first, fontWeight = FontWeight.Bold, color = Navy)
                            Text(item.third, fontSize = 11.sp, color = Color.Gray)
                        }
                    }
                }
                if (row.size == 1) Spacer(Modifier.weight(1f))
            }
        }
        Card(Modifier.fillMaxWidth().padding(14.dp), colors = CardDefaults.cardColors(containerColor = Color(0xFFE5EFFB))) {
            Column(Modifier.padding(16.dp)) {
                Text("خدمة العملاء", fontWeight = FontWeight.Bold, color = Navy)
                Text("تابع طلبك وتواصل مع فريق عاصم الشندويلي.")
            }
        }
    }
}

@Composable
fun ServiceScreen(service: String, padding: PaddingValues, back: () -> Unit) {
    var phone by remember { mutableStateOf("") }
    var amount by remember { mutableStateOf("100") }
    var from by remember { mutableStateOf("القاهرة") }
    var to by remember { mutableStateOf("سوهاج") }
    var date by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }

    Column(Modifier.padding(padding).fillMaxSize().background(Pale).verticalScroll(rememberScrollState())) {
        Header(service, "أدخل بيانات الطلب")
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            if (service == "حجز القطارات") {
                OutlinedTextField(from, { from = it }, label = { Text("محطة القيام") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(to, { to = it }, label = { Text("محطة الوصول") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(date, { date = it }, label = { Text("تاريخ السفر (YYYY-MM-DD)") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(note, { note = it }, label = { Text("عدد الركاب / تفاصيل") }, modifier = Modifier.fillMaxWidth())
            } else {
                OutlinedTextField(phone, { phone = it }, label = { Text("رقم الموبايل أو الخدمة") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone), modifier = Modifier.fillMaxWidth())
                OutlinedTextField(amount, { amount = it }, label = { Text("قيمة الخدمة بالجنيه") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.fillMaxWidth())
            }
            Button(onClick = {
                message = if (service == "حجز القطارات")
                    "تم تجهيز نموذج طلبك التجريبي. الحجز الفعلي غير متاح قبل الربط الرسمي."
                else "تم تجهيز نموذج طلبك التجريبي. الدفع والشحن الفعلي غير متاحين قبل الربط الرسمي."
            }, modifier = Modifier.fillMaxWidth()) { Text("متابعة الطلب") }
            if (message.isNotBlank()) Text(message, color = Navy)
            OutlinedButton(onClick = back, modifier = Modifier.fillMaxWidth()) { Text("رجوع") }
            Text("نسخة تجريبية: لا يتم خصم أموال أو إصدار تذاكر من هذه الشاشة.", color = Color.Gray, fontSize = 12.sp)
        }
    }
}

@Composable
fun InfoScreen(title: String, body: String, padding: PaddingValues) {
    Column(Modifier.padding(padding).fillMaxSize().background(Pale)) {
        Header(title, "حسابك على التطبيق")
        Text(body, Modifier.padding(20.dp), color = Navy, fontSize = 16.sp)
    }
}

@Composable
fun AdminScreen(padding: PaddingValues) {
    Column(Modifier.padding(padding).fillMaxSize().background(Pale).verticalScroll(rememberScrollState())) {
        Header("لوحة الإدارة", "إدارة العملاء والطلبات والأرباح")
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("مؤشرات تجريبية", fontWeight = FontWeight.Bold, color = Navy)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MetricCard("العملاء", "0", Modifier.weight(1f))
                MetricCard("الطلبات", "0", Modifier.weight(1f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MetricCard("المبيعات", "0 ج.م", Modifier.weight(1f))
                MetricCard("الأرباح", "0 ج.م", Modifier.weight(1f))
            }
            Text("يلزم إضافة تسجيل دخول مدير وصلاحيات آمنة قبل تشغيل لوحة الإدارة.", color = Color.Gray, fontSize = 12.sp)
        }
    }
}

@Composable
fun MetricCard(title: String, value: String, modifier: Modifier = Modifier) {
    Card(modifier, colors = CardDefaults.cardColors(containerColor = Color.White)) {
        Column(Modifier.padding(16.dp)) {
            Text(title, color = Color.Gray)
            Text(value, color = Navy, fontWeight = FontWeight.Bold, fontSize = 22.sp)
        }
    }
}

@Composable
fun AccountScreen(padding: PaddingValues) {
    var phone by remember { mutableStateOf("") }
    var code by remember { mutableStateOf("") }
    Column(Modifier.padding(padding).fillMaxSize().background(Pale)) {
        Header("حسابي", "تسجيل الدخول برقم الموبايل")
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedTextField(phone, { phone = it }, label = { Text("رقم الموبايل") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone), modifier = Modifier.fillMaxWidth())
            OutlinedTextField(code, { code = it }, label = { Text("كود التحقق OTP (بعد الربط)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.fillMaxWidth())
            Button(onClick = {}, modifier = Modifier.fillMaxWidth()) { Text("إرسال كود التحقق") }
            Text("تسجيل الدخول الفعلي يحتاج مزود SMS وخادم تحقق آمن. لا تدخل كودًا حقيقيًا في النسخة التجريبية.",
                color = Color.Gray, fontSize = 12.sp)
        }
    }
}
