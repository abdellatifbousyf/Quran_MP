package com.example.quran_mp


import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import coil.compose.AsyncImage
import coil.request.ImageRequest
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.ui.layout.ContentScale
import com.example.quran_mp.ui.theme.Quran_MPTheme

// ==================== النشاط الرئيسي ====================
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            QuranApp()
        }
    }
}

// ==================== التطبيق الرئيسي ====================
@Composable
fun QuranApp() {
    val navController = rememberNavController()
    NavHost(
        navController = navController,
        startDestination = "home"
    ) {
        composable("home") {
            HomeScreen(navController = navController,
                onMenuClick = { navController.navigate("menu") })
        }
        composable("menu") { MenuScreen(navController) }
        composable("pages") { PagesScreen(navController) }
        composable("search") { SearchScreen(navController) }
        composable("duaKhatm") { DuaKhatmScreen(navController) }
        composable("juz") { JuzScreen(navController) }
        composable("quranicDuas") { QuranicDuasScreen(navController) }
        composable("quranReader") { QuranReaderScreen(navController) }
        composable("pageDetail/{pageNumber}") { backStackEntry ->
            val pageNumber = backStackEntry.arguments?.getString("pageNumber")?.toInt() ?: 1
            PageDetailScreen(navController, pageNumber)
        }
    }
}

// ==================== شاشة قراءة القرآن ====================
@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun QuranReaderScreen(navController: NavHostController) {
    var currentPage by remember { mutableStateOf(1) }
    val totalPages = 604
    val pagerState = rememberPagerState(pageCount = { totalPages })
    val coroutineScope = rememberCoroutineScope()
    var showPageIndicator by remember { mutableStateOf(true) }

    LaunchedEffect(pagerState.currentPage) {
        currentPage = pagerState.currentPage + 1
        showPageIndicator = true
        coroutineScope.launch {
            delay(3000)
            showPageIndicator = false
        }
    }

    val tapScope = rememberCoroutineScope()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("المصحف الشريف", fontSize = 18.sp, color = Color.White) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "رجوع", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF2E7D32))
            )
        },
        bottomBar = {
            QuranNavigationBar(
                currentPage = currentPage,
                totalPages = totalPages,
                pagerState = pagerState
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .background(Color(0xFFF5F1E6))
                .clickable {
                    showPageIndicator = true
                    tapScope.launch {
                        delay(3000)
                        showPageIndicator = false
                    }
                }
        ) {
            HorizontalPager(
                state = pagerState,
                contentPadding = PaddingValues(0.dp),
                pageSpacing = 0.dp,
                verticalAlignment = Alignment.CenterVertically,
                reverseLayout = true
            ) { page ->
                QuranPageView(pageNumber = page + 1)
            }

            // Page number indicator with auto-hide
            AnimatedVisibility(
                visible = showPageIndicator,
                enter = fadeIn(animationSpec = tween(300)) + slideInVertically(initialOffsetY = { -20 }),
                exit = fadeOut(animationSpec = tween(300)) + slideOutVertically(targetOffsetY = { -20 })
            ) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 8.dp)
                        .background(Color.Black.copy(alpha = 0.6f), shape = RoundedCornerShape(16.dp))
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = "صفحة $currentPage من $totalPages",
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Hizb indicator - FIXED: Box handles alignment, not Card
            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(16.dp)
            ) {
                HizbIndicator(pageNumber = currentPage)
            }
        }
    }
}

// ==================== مؤشر الحزب والربع ====================
@Composable
fun HizbIndicator(pageNumber: Int) {
    val hizbInfo = getHizbInfo(pageNumber)
    var showIndicator by remember(pageNumber) { mutableStateOf(true) }

    // Reset and auto-hide quickly (0.5 seconds)
    LaunchedEffect(pageNumber) {
        showIndicator = true
        delay(500)
        showIndicator = false
    }

    AnimatedVisibility(
        visible = showIndicator,
        enter = fadeIn(animationSpec = tween(400)) + slideInHorizontally(initialOffsetX = { 50 }),
        exit = fadeOut(animationSpec = tween(400)) + slideOutHorizontally(targetOffsetX = { 50 })
    ) {
        Card(
            modifier = Modifier.width(120.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF2E7D32)),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = hizbInfo.hizbNumber,
                    color = Color(0xFFD4AF37),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = hizbInfo.quarterText,
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

data class HizbInfo(val hizbNumber: String, val quarterText: String)

@Composable
fun getHizbInfo(pageNumber: Int): HizbInfo {
    val totalHalfHizbs = 60
    val pagesPerHalfHizb = 604f / totalHalfHizbs
    val currentHalfHizb = ((pageNumber - 1) / pagesPerHalfHizb).toInt() + 1
    val hizbNumber = (currentHalfHizb + 1) / 2
    val positionInHalfHizb = ((pageNumber - 1) % pagesPerHalfHizb) / pagesPerHalfHizb * 4
    val quarter = when {
        positionInHalfHizb < 1 -> "الربع الأول"
        positionInHalfHizb < 2 -> "الربع الثاني"
        positionInHalfHizb < 3 -> "الربع الثالث"
        else -> "الربع الرابع"
    }
    return HizbInfo("الحزب $hizbNumber", quarter)
}

// ==================== عرض صفحة المصحف ====================
@Composable
fun QuranPageView(pageNumber: Int, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val imageResId = remember(pageNumber) {
        context.resources.getIdentifier("page_$pageNumber", "drawable", context.packageName)
    }

    Card(
        modifier = modifier.fillMaxSize(),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent)
    ) {
        if (imageResId != 0) {
            AsyncImage(
                model = ImageRequest.Builder(context).data(imageResId).crossfade(true).build(),
                contentDescription = "Quran Page $pageNumber",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.FillBounds
            )
        } else {
            Box(modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.Book,
                        contentDescription = null,
                        modifier = Modifier.size(100.dp),
                        tint = Color(0xFF2E7D32))

                    Spacer(modifier = Modifier.height(16.dp))
                    Text(text = "صفحة $pageNumber",
                        fontSize = 24.sp, fontWeight = FontWeight.Bold,
                        color = Color(0xFF2E7D32))
                }
            }
        }
    }
}

// ==================== شريط التنقل ====================
@Composable
fun QuranNavigationBar(
    currentPage: Int,
    totalPages: Int,
    pagerState: androidx.compose.foundation.pager.PagerState
) {
    val coroutineScope = rememberCoroutineScope()
    var pageInput by remember { mutableStateOf(currentPage.toString()) }

    Card(
        modifier = Modifier.fillMaxWidth().padding(8.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF2E7D32))
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            FilledTonalButton(
                onClick = {
                    if (currentPage > 1) {
                        coroutineScope.launch {
                            pagerState.animateScrollToPage(currentPage - 2)
                        }
                    }
                },
                enabled = currentPage > 1,
                modifier = Modifier.weight(1f)
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "السابق",
                    modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("السابق")
            }
            Spacer(modifier = Modifier.width(8.dp))
            OutlinedTextField(
                value = pageInput,
                onValueChange = { newValue ->
                    pageInput = newValue
                    newValue.toIntOrNull()?.let { pageNum ->
                        if (pageNum in 1..totalPages) {
                            coroutineScope.launch {
                                pagerState.animateScrollToPage(pageNum - 1)
                            }
                        }
                    }
                },
                modifier = Modifier.weight(1.5f).height(50.dp),
                textStyle = LocalTextStyle.current.copy(
                    textAlign = TextAlign.Center,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                ),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color(0xFFD4AF37),
                    unfocusedBorderColor = Color.White
                ),
                singleLine = true
            )
            Spacer(modifier = Modifier.width(8.dp))
            FilledTonalButton(
                onClick = {
                    if (currentPage < totalPages) {
                        coroutineScope.launch {
                            pagerState.animateScrollToPage(currentPage)
                        }
                    }
                },
                enabled = currentPage < totalPages,
                modifier = Modifier.weight(1f)
            ) {
                Text("التالي")
                Spacer(modifier = Modifier.width(4.dp))
                Icon(Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = "التالي",
                    modifier = Modifier.size(20.dp))
            }
        }
    }
}

// ==================== صفحة تفاصيل الصفحة ====================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PageDetailScreen(navController: NavHostController, pageNumber: Int) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("صفحة $pageNumber",
                    fontSize = 18.sp,
                    color = Color.White) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "رجوع",
                            tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF2E7D32))
            )
        }
    ) { padding ->
        QuranPageView(
            pageNumber = pageNumber,
            modifier = Modifier.padding(padding)
        )
    }
}

// ==================== الصفحة الرئيسية ====================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(navController: NavHostController, onMenuClick: () -> Unit) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("المصحف الشريف",
                    fontSize = 18.sp) },
                navigationIcon = {
                    IconButton(onClick = onMenuClick) {
                        Icon(Icons.Default.Menu,
                            contentDescription = "القائمة")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF37CC3F))
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier.padding(padding)
                .fillMaxSize().padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(Icons.Default.MenuBook,
                contentDescription = null,
                modifier = Modifier.size(100.dp),
                tint = Color(0xFF2E7D32))
            Spacer(modifier = Modifier.height(16.dp))
            Text(text = "مرحباً بك في المصحف الإلكتروني",
                fontSize = 20.sp, fontWeight = FontWeight.Bold,
                color = Color(0xFF0F3D2E))
            Spacer(modifier = Modifier.height(24.dp))
            Button(
                onClick = { navController.navigate("quranReader") },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32))
            ) {
                Text("ابدأ القراءة", fontSize = 18.sp)
            }
        }
    }
}

// ==================== القائمة الرئيسية ====================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MenuScreen(navController: NavController) {
    val context = LocalContext.current
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF0F3D2E),
                        Color(0xFF1B5E20),
                        Color(0xFF2E7D32)
                    )
                )
            )
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("الفهرس", color = Color.White, fontSize = 22.sp) },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
                )
            },
            containerColor = Color.Transparent
        ) { padding ->
            Column(modifier = Modifier.padding(padding).padding(16.dp)) {
                MenuItem(title = "قراءة المصحف", icon = Icons.Default.MenuBook, onClick = { navController.navigate("quranReader") })

                MenuItem(title = "الصفحات", icon = Icons.Default.List, onClick = { navController.navigate("pages") })

                MenuItem(title = "بحث", icon = Icons.Default.Search, onClick = { navController.navigate("search") })

                MenuItem(title = "دعاء ختم القرآن", icon = Icons.Default.AutoStories, onClick = { navController.navigate("duaKhatm") })

                MenuItem(title = "الأجزاء", icon = Icons.Default.Book, onClick = { navController.navigate("juz") })

                MenuItem(title = "أدعية القرآن الكريم", icon = Icons.Default.Info, onClick = { navController.navigate("quranicDuas") })

                MenuItem(title = "مشاركة التطبيق", icon = Icons.Default.Share, onClick = {
                    val sendIntent = Intent().apply {
                        action = Intent.ACTION_SEND
                        putExtra(Intent.EXTRA_TEXT, "حمّل تطبيق القرآن الكريم الآن!")
                        type = "text/plain"
                    }
                    val shareIntent = Intent.createChooser(sendIntent, "شارك التطبيق عبر")
                    context.startActivity(shareIntent)
                })
            }
        }
    }
}

@Composable
fun MenuItem(title: String, icon: androidx.compose.ui.graphics.vector.ImageVector, onClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp).clickable(onClick = onClick),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(imageVector = icon, contentDescription = null, tint = Color(0xFFD4AF37), modifier = Modifier.size(28.dp))

        Spacer(modifier = Modifier.width(16.dp))
        Text(text = title, color = Color.White, fontSize = 18.sp)
    }
}

// ==================== شاشة الصفحات ====================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PagesScreen(navController: NavHostController) {
    val pages = remember { generateQuranPages() }
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("صفحات القرآن", fontSize = 20.sp) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "رجوع")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF2E7D32))
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.padding(padding).fillMaxSize().background(Color(0xFFF5F1E6)).padding(8.dp)
        ) {
            items(pages) { page ->
                QuranPageCard(page) { navController.navigate("pageDetail/${page.pageNumber}") }
            }
        }
    }
}

@Composable
fun QuranPageCard(page: QuranPage, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp).clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFEDE6D6)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Box(modifier = Modifier.width(40.dp).background(Color(0xFF0F3D2E), shape = MaterialTheme.shapes.small), contentAlignment = Alignment.Center) {
                Text(text = page.pageNumber.toString(), fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
            }
            Icon(
                imageVector = if (page.iconType == "kaaba") Icons.Default.Place else Icons.Default.Home,
                contentDescription = null,
                modifier = Modifier.size(32.dp),
                tint = if (page.iconType == "kaaba") Color(0xFF1B5E20) else Color(0xFF4CAF50)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Column(modifier = Modifier.weight(2f), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(text = "آياتها", fontSize = 12.sp, color = Color.Gray)
                Text(text = page.ayahCount.toString(), fontSize = 14.sp, fontWeight = FontWeight.Bold)
            }
            Text(text = page.surahName, fontSize = 18.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(2f), textAlign = TextAlign.Center)
        }
    }
}

// ==================== بيانات الصفحات ====================
data class QuranPage(val pageNumber: Int, val surahName: String, val ayahCount: Int, val iconType: String)

fun generateQuranPages(): List<QuranPage> {
    return allSurahsData.map { surah ->
        QuranPage(
            pageNumber = surah.pageNumber,
            surahName = surah.name,
            ayahCount = surah.ayahCount,
            iconType = if (surah.isMakki) "kaaba" else "mosque"
        )
    }
}

// ==================== بيانات السور الكاملة ====================
data class SurahData(val number: Int, val name: String, val ayahCount: Int, val pageNumber: Int, val isMakki: Boolean)

val allSurahsData = listOf(
    SurahData(1, "الفاتحة", 7, 1, false),
    SurahData(2, "البقرة", 286, 2, false),
    SurahData(3, "آل عمران", 200, 50, false),
    SurahData(4, "النساء", 176, 77, false),
    SurahData(5, "المائدة", 120, 106, false),
    SurahData(6, "الأنعام", 165, 128, true),
    SurahData(7, "الأعراف", 206, 151, true),
    SurahData(8, "الأنفال", 75, 177, false),
    SurahData(9, "التوبة", 129, 187, false),
    SurahData(10, "يونس", 109, 208, true),
    SurahData(11, "هود", 123, 221, true),
    SurahData(12, "يوسف", 111, 235, true),
    SurahData(13, "الرعد", 43, 249, false),
    SurahData(14, "إبراهيم", 52, 255, true),
    SurahData(15, "الحجر", 99, 262, true),
    SurahData(16, "النحل", 128, 267, true),
    SurahData(17, "الإسراء", 111, 282, true),
    SurahData(18, "الكهف", 110, 293, true),
    SurahData(19, "مريم", 98, 305, true),
    SurahData(20, "طه", 135, 312, true),
    SurahData(21, "الأنبياء", 112, 322, true),
    SurahData(22, "الحج", 78, 332, false),
    SurahData(23, "المؤمنون", 118, 342, true),
    SurahData(24, "النور", 64, 350, false),
    SurahData(25, "الفرقان", 77, 359, true),
    SurahData(26, "الشعراء", 227, 367, true),
    SurahData(27, "النمل", 93, 377, true),
    SurahData(28, "القصص", 88, 385, true),
    SurahData(29, "العنكبوت", 69, 396, true),
    SurahData(30, "الروم", 60, 404, true),
    SurahData(31, "لقمان", 34, 411, true),
    SurahData(32, "السجدة", 30, 415, true),
    SurahData(33, "الأحزاب", 73, 418, false),
    SurahData(34, "سبأ", 54, 428, true),
    SurahData(35, "فاطر", 45, 437, true),
    SurahData(36, "يس", 83, 440, true),
    SurahData(37, "الصافات", 182, 446, true),
    SurahData(38, "ص", 88, 453, true),
    SurahData(39, "الزمر", 75, 458, true),
    SurahData(40, "غافر", 85, 467, true),
    SurahData(41, "فصلت", 54, 477, true),
    SurahData(42, "الشورى", 53, 483, true),
    SurahData(43, "الزخرف", 89, 489, true),
    SurahData(44, "الدخان", 59, 496, true),
    SurahData(45, "الجاثية", 37, 499, true),
    SurahData(46, "الأحقاف", 35, 502, true),
    SurahData(47, "محمد", 38, 507, false),
    SurahData(48, "الفتح", 29, 511, false),
    SurahData(49, "الحجرات", 18, 515, false),
    SurahData(50, "ق", 45, 518, true),
    SurahData(51, "الذاريات", 60, 520, true),
    SurahData(52, "الطور", 49, 523, true),
    SurahData(53, "النجم", 62, 526, true),
    SurahData(54, "القمر", 55, 528, true),
    SurahData(55, "الرحمن", 78, 531, false),
    SurahData(56, "الواقعة", 96, 534, true),
    SurahData(57, "الحديد", 29, 537, false),
    SurahData(58, "المجادلة", 22, 542, false),
    SurahData(59, "الحشر", 24, 545, false),
    SurahData(60, "الممتحنة", 13, 549, false),
    SurahData(61, "الصف", 14, 551, false),
    SurahData(62, "الجمعة", 11, 553, false),
    SurahData(63, "المنافقون", 11, 554, false),
    SurahData(64, "التغابن", 18, 556, false),
    SurahData(65, "الطلاق", 12, 558, false),
    SurahData(66, "التحريم", 12, 560, false),
    SurahData(67, "الملك", 30, 562, true),
    SurahData(68, "القلم", 52, 564, true),
    SurahData(69, "الحاقة", 52, 566, true),
    SurahData(70, "المعارج", 44, 568, true),
    SurahData(71, "نوح", 28, 570, true),
    SurahData(72, "الجن", 28, 572, true),
    SurahData(73, "المزمل", 20, 574, true),
    SurahData(74, "المدثر", 56, 575, true),
    SurahData(75, "القيامة", 40, 577, true),
    SurahData(76, "الإنسان", 31, 578, false),
    SurahData(77, "المرسلات", 50, 580, true),
    SurahData(78, "النبأ", 40, 582, true),
    SurahData(79, "النازعات", 46, 583, true),
    SurahData(80, "عبس", 42, 585, true),
    SurahData(81, "التكوير", 29, 586, true),
    SurahData(82, "الانفطار", 19, 587, true),
    SurahData(83, "المطففين", 36, 587, true),
    SurahData(84, "الانشقاق", 25, 589, true),
    SurahData(85, "البروج", 22, 590, true),
    SurahData(86, "الطارق", 17, 591, true),
    SurahData(87, "الأعلى", 19, 591, true),
    SurahData(88, "الغاشية", 26, 592, true),
    SurahData(89, "الفجر", 30, 593, true),
    SurahData(90, "البلد", 20, 594, true),
    SurahData(91, "الشمس", 15, 595, true),
    SurahData(92, "الليل", 21, 595, true),
    SurahData(93, "الضحى", 11, 596, true),
    SurahData(94, "الشرح", 8, 596, true),
    SurahData(95, "التين", 8, 597, true),
    SurahData(96, "العلق", 19, 597, true),
    SurahData(97, "القدر", 5, 598, true),
    SurahData(98, "البينة", 8, 598, false),
    SurahData(99, "الزلزلة", 8, 599, false),
    SurahData(100, "العاديات", 11, 599, true),
    SurahData(101, "القارعة", 11, 600, true),
    SurahData(102, "التكاثر", 8, 600, true),
    SurahData(103, "العصر", 3, 601, true),
    SurahData(104, "الهمزة", 9, 601, true),
    SurahData(105, "الفيل", 5, 601, true),
    SurahData(106, "قريش", 4, 602, true),
    SurahData(107, "الماعون", 7, 602, true),
    SurahData(108, "الكوثر", 3, 602, true),
    SurahData(109, "الكافرون", 6, 603, true),
    SurahData(110, "النصر", 3, 603, false),
    SurahData(111, "المسد", 5, 603, true),
    SurahData(112, "الإخلاص", 4, 604, true),
    SurahData(113, "الفلق", 5, 604, true),
    SurahData(114, "الناس", 6, 604, true)
)

// ==================== شاشة البحث ====================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchScreen(navController: NavHostController) {
    var searchQuery by remember { mutableStateOf("") }
    val allSurahs = allSurahsData
    val filteredSurahs = remember(searchQuery) {
        if (searchQuery.isEmpty()) allSurahs
        else allSurahs.filter { it.name.contains(searchQuery, ignoreCase = true) || it.number.toString().contains(searchQuery) }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("البحث في القرآن", fontSize = 18.sp, color = Color.White) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "رجوع", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF2E7D32))
            )
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize().background(Color(0xFFF5F1E6))) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                placeholder = { Text("ابحث باسم السورة أو رقمها...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                trailingIcon = { if (searchQuery.isNotEmpty()) IconButton(onClick = { searchQuery = "" }) { Icon(Icons.Default.Clear, contentDescription = "مسح") } },
                shape = MaterialTheme.shapes.medium,
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Color(0xFF2E7D32), unfocusedBorderColor = Color.Gray)
            )
            LazyColumn(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (filteredSurahs.isEmpty()) {
                    item {
                        Box(modifier = Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(Icons.Default.SearchOff, contentDescription = null, modifier = Modifier.size(64.dp), tint = Color.Gray)
                                Spacer(modifier = Modifier.height(16.dp))
                                Text(text = "لا توجد نتائج للبحث", fontSize = 16.sp, color = Color.Gray)
                            }
                        }
                    }
                } else {
                    items(filteredSurahs) { surah ->
                        SearchSurahCard(surah) { navController.navigate("pageDetail/${surah.pageNumber}") }
                    }
                }
            }
        }
    }
}

@Composable
fun SearchSurahCard(surah: SurahData, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Box(modifier = Modifier.size(40.dp).background(Color(0xFF2E7D32), shape = MaterialTheme.shapes.small), contentAlignment = Alignment.Center) {
                Text(text = surah.number.toString(), color = Color.White, fontWeight = FontWeight.Bold)
            }
            Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(text = surah.name, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0F3D2E))
                Text(text = "${surah.ayahCount} آية - صفحة ${surah.pageNumber}", fontSize = 12.sp, color = Color.Gray)
            }
            Icon(
                imageVector = if (surah.isMakki) Icons.Default.Place else Icons.Default.Home,
                contentDescription = if (surah.isMakki) "مكية" else "مدنية",
                tint = if (surah.isMakki) Color(0xFF1B5E20) else Color(0xFF4CAF50),
                modifier = Modifier.size(24.dp)
            )
        }
    }
}

// ==================== شاشة دعاء ختم القرآن ====================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DuaKhatmScreen(navController: NavHostController) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("دعاء ختم القرآن الكريم", fontSize = 18.sp, color = Color.White) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "رجوع", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF2E7D32))
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.padding(padding).fillMaxSize().background(Color(0xFFF5F1E6)).padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            item {
                Text(text = "دعاء ختم القرآن الكريم", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0F3D2E), modifier = Modifier.padding(vertical = 16.dp), textAlign = TextAlign.Center)
                Divider(color = Color(0xFFD4AF37), thickness = 2.dp, modifier = Modifier.padding(horizontal = 32.dp))
                Spacer(modifier = Modifier.height(16.dp))
            }
            item { DuaText("اللَّهُمَّ ارْحَمْنِي بِالْقُرْآنِ. وَاجْعَلْهُ لِي إِمَامًا وَنُورًا وَهُدًى وَرَحْمَةً. اللَّهُمَّ ذَكِّرْنِي مِنْهُ مَا نَسِيتُ وَعَلِّمْنِي مِنْهُ مَا جَهِلْتُ وَارْزُقْنِي تِلَاوَتَهُ آنَاءَ اللَّيْلِ وَأَطْرَافَ النَّهَارِ وَاجْعَلْهُ لِي حُجَّةً يَا رَبَّ الْعَالَمِينَ") }
            item { DuaText("اللَّهُمَّ أَصْلِحْ لِي دِينِي الَّذِي هُوَ عِصْمَةُ أَمْرِي وَأَصْلِحْ لِي دُنْيَايَ الَّتِي فِيهَا مَعَاشِي وَأَصْلِحْ لِي آخِرَتِي الَّتِي فِيهَا مَعَادِي وَاجْعَلِ الْحَيَاةَ زِيَادَةً لِي فِي كُلِّ خَيْرٍ وَاجْعَلِ الْمَوْتَ رَاحَةً لِي مِنْ كُلِّ شَرٍّ") }
            item { DuaText("اللَّهُمَّ اجْعَلْ خَيْرَ عُمْرِي آخِرَهُ وَخَيْرَ عَمَلِي خَوَاتِمَهُ وَخَيْرَ أَيَّامِي يَوْمَ أَلْقَاكَ فِيهِ. اللَّهُمَّ إِنِّي أَسْأَلُكَ عِيشَةً هَنِيَّةً وَمِيتَةً سَوِيَّةً وَمَرَدًّا غَيْرَ مُخْزٍ وَلَا فَاضِحٍ") }
            item { DuaText("اللَّهُمَّ إِنِّي أَسْأَلُكَ خَيْرَ الْمَسْأَلَةِ وَخَيْرَ الدُّعَاءِ وَخَيْرَ النَّجَاحِ وَخَيْرَ الْعِلْمِ وَخَيْرَ الْعَمَلِ وَخَيْرَ الثَّوَابِ وَخَيْرَ الْحَيَاةِ وَخَيْرَ الْمَمَاتِ وَثَبِّتْنِي وَثَقِّلْ مَوَازِينِي وَحَقِّقْ إِيمَانِي") }
            item { DuaText("وَارْفَعْ دَرَجَتِي وَتَقَبَّلْ صَلَاتِي وَاغْفِرْ خَطِيئَاتِي وَأَسْأَلُكَ الْعُلَا مِنَ الْجَنَّةِ. اللَّهُمَّ إِنِّي أَسْأَلُكَ مُوجِبَاتِ رَحْمَتِكَ وَعَزَائِمَ مَغْفِرَتِكَ وَالسَّلَامَةَ مِنْ كُلِّ إِثْمٍ وَالْغَنِيمَةَ مِنْ كُلِّ بِرٍّ وَالْفَوْزَ بِالْجَنَّةِ وَالنَّجَاةَ مِنَ النَّارِ") }
            item { DuaText("اللَّهُمَّ أَحْسِنْ عَاقِبَتَنَا فِي الْأُمُورِ كُلِّهَا وَأَجِرْنَا مِنْ خِزْيِ الدُّنْيَا وَعَذَابِ الْآخِرَةِ. اللَّهُمَّ اقْسِمْ لَنَا مِنْ خَشْيَتِكَ مَا تَحُولُ بِهِ بَيْنَنَا وَبَيْنَ مَعْصِيَتِكَ وَمِنْ طَاعَتِكَ مَا تُبَلِّغُنَا بِهِ جَنَّتَكَ") }
            item { DuaText("وَمِنَ الْيَقِينِ مَا تُهَوِّنُ بِهِ عَلَيْنَا مَصَائِبَ الدُّنْيَا وَمَتِّعْنَا بِأَسْمَاعِنَا وَأَبْصَارِنَا وَقُوَّتِنَا مَا أَحْيَيْتَنَا وَاجْعَلْهُ الْوَارِثَ مِنَّا وَاجْعَلْ ثَأْرَنَا عَلَى مَنْ ظَلَمَنَا وَانْصُرْنَا عَلَى مَنْ عَادَانَا") }
            item { DuaText("وَلَا تَجْعَلْ مُصِيبَتَنَا فِي دِينِنَا وَلَا تَجْعَلِ الدُّنْيَا أَكْبَرَ هَمِّنَا وَلَا مَبْلَغَ عِلْمِنَا وَلَا تُسَلِّطْ عَلَيْنَا مَنْ لَا يَرْحَمُنَا. اللَّهُمَّ لَا تَدَعْ لَنَا ذَنْبًا إِلَّا غَفَرْتَهُ وَلَا هَمًّا إِلَّا فَرَّجْتَهُ") }
            item { DuaText("وَلَا دَيْنًا إِلَّا قَضَيْتَهُ وَلَا حَاجَةً مِنْ حَوَائِجِ الدُّنْيَا وَالْآخِرَةِ إِلَّا قَضَيْتَهَا يَا أَرْحَمَ الرَّاحِمِينَ. رَبَّنَا آتِنَا فِي الدُّنْيَا حَسَنَةً وَفِي الْآخِرَةِ حَسَنَةً وَقِنَا عَذَابَ النَّارِ") }
            item { Text(text = "وَصَلَّى اللهُ عَلَى سَيِّدِنَا مُحَمَّدٍ وَعَلَى آلِهِ وَأَصْحَابِهِ وَسَلَّمَ تَسْلِيمًا كَثِيرًا", fontSize = 16.sp, color = Color(0xFF1B5E20), textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(16.dp), lineHeight = 28.sp) }
        }
    }
}

@Composable
fun DuaText(text: String) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        shape = MaterialTheme.shapes.medium
    ) {
        Text(text = text, fontSize = 18.sp, color = Color(0xFF1A1A1A), textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(16.dp), lineHeight = 32.sp)
    }
    Spacer(modifier = Modifier.height(4.dp))
}

// ==================== شاشة الأجزاء ====================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JuzScreen(navController: NavHostController) {
    var searchQuery by remember { mutableStateOf("") }
    val filteredJuz = remember(searchQuery) {
        if (searchQuery.isEmpty()) juzData
        else juzData.filter { it.name.contains(searchQuery, ignoreCase = true) || it.number.toString().contains(searchQuery) }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("أجزاء القرآن الكريم", fontSize = 18.sp, color = Color.White) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "رجوع", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF2E7D32))
            )
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize().background(Color(0xFFF5F1E6))) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                placeholder = { Text("ابحث برقم الجزء أو اسمه...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                trailingIcon = { if (searchQuery.isNotEmpty()) IconButton(onClick = { searchQuery = "" }) { Icon(Icons.Default.Clear, contentDescription = "مسح") } },
                shape = MaterialTheme.shapes.medium,
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Color(0xFF2E7D32), unfocusedBorderColor = Color.Gray)
            )
            LazyColumn(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                if (filteredJuz.isEmpty()) {
                    item {
                        Box(modifier = Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(Icons.Default.SearchOff, contentDescription = null, modifier = Modifier.size(64.dp), tint = Color.Gray)
                                Spacer(modifier = Modifier.height(16.dp))
                                Text(text = "لا توجد نتائج للبحث", fontSize = 16.sp, color = Color.Gray)
                            }
                        }
                    }
                } else {
                    items(filteredJuz) { juz ->
                        JuzCard(juz) { navController.navigate("pageDetail/${juz.startPage}") }
                    }
                }
            }
        }
    }
}

@Composable
fun JuzCard(juz: JuzData, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        shape = MaterialTheme.shapes.medium
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Box(modifier = Modifier.size(50.dp).background(brush = Brush.radialGradient(colors = listOf(Color(0xFF2E7D32), Color(0xFF1B5E20))), shape = MaterialTheme.shapes.medium), contentAlignment = Alignment.Center) {
                    Text(text = juz.number.toString(), color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                }
                Text(text = juz.name, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0F3D2E), modifier = Modifier.weight(1f), textAlign = TextAlign.Center)
                Icon(imageVector = Icons.Default.Book, contentDescription = null, tint = Color(0xFFD4AF37), modifier = Modifier.size(28.dp))
            }
            Spacer(modifier = Modifier.height(12.dp))
            Divider(color = Color(0xFFE0E0E0), thickness = 1.dp)
            Spacer(modifier = Modifier.height(12.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                    Text(text = "يبدأ من صفحة", fontSize = 11.sp, color = Color.Gray)
                    Text(text = juz.startPage.toString(), fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color(0xFF2E7D32))
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(2f)) {
                    Text(text = "أول آية", fontSize = 11.sp, color = Color.Gray)
                    Text(text = juz.firstAyah, fontSize = 13.sp, fontWeight = FontWeight.Medium, color = Color(0xFF1B5E20), maxLines = 1)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                    Text(text = "ينتهي بصفحة", fontSize = 11.sp, color = Color.Gray)
                    Text(text = juz.endPage.toString(), fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color(0xFF2E7D32))
                }
            }
        }
    }
}

// ==================== بيانات الأجزاء ====================
data class JuzData(val number: Int, val name: String, val startPage: Int, val firstAyah: String, val endPage: Int)

val juzData = listOf(
    JuzData(1, "الجزء الأول", 1, "الم - حم", 2),
    JuzData(2, "الجزء الثاني", 22, "سَيَقُولُ", 42),
    JuzData(3, "الجزء الثالث", 42, "تِلْكَ الرُّسُلُ", 62),
    JuzData(4, "الجزء الرابع", 62, "لَن تَنَالُوا", 82),
    JuzData(5, "الجزء الخامس", 82, "وَالْمُحْصَنَاتُ", 101),
    JuzData(6, "الجزء السادس", 101, "لَا يُحِبُّ اللَّهُ", 121),
    JuzData(7, "الجزء السابع", 121, "وَإِذَا سَمِعُوا", 142),
    JuzData(8, "الجزء الثامن", 142, "وَلَوْ أَنَّنَا", 162),
    JuzData(9, "الجزء التاسع", 162, "قَالَ الْمَلَأُ", 182),
    JuzData(10, "الجزء العاشر", 182, "وَاعْلَمُوا", 201),
    JuzData(11, "الجزء الحادي عشر", 201, "يَعْتَذِرُونَ", 222),
    JuzData(12, "الجزء الثاني عشر", 222, "وَمَا مِن دَابَّةٍ", 242),
    JuzData(13, "الجزء الثالث عشر", 242, "وَمَا أُبَرِّئُ", 262),
    JuzData(14, "الجزء الرابع عشر", 262, "رُّبَمَا", 282),
    JuzData(15, "الجزء الخامس عشر", 282, "سُبْحَانَ الَّذِي", 302),
    JuzData(16, "الجزء السادس عشر", 302, "قَالَ أَلَمْ", 322),
    JuzData(17, "الجزء السابع عشر", 322, "اقْتَرَبَ لِلنَّاسِ", 342),
    JuzData(18, "الجزء الثامن عشر", 342, "قَدْ أَفْلَحَ", 362),
    JuzData(19, "الجزء التاسع عشر", 362, "وَقَالَ الَّذِينَ", 382),
    JuzData(20, "الجزء العشرون", 382, "عَمَّ يَتَسَاءَلُونَ", 402),
    JuzData(21, "الجزء الحادي والعشرون", 402, "اتْلُ مَا أُوحِيَ", 422),
    JuzData(22, "الجزء الثاني والعشرون", 422, "وَمَن يَقْنُتُ", 442),
    JuzData(23, "الجزء الثالث والعشرون", 442, "وَمَا لِيَ", 462),
    JuzData(24, "الجزء الرابع والعشرون", 462, "فَمَنْ أَظْلَمُ", 482),
    JuzData(25, "الجزء الخامس والعشرون", 482, "إِلَيْهِ يُرَدُّ", 502),
    JuzData(26, "الجزء السادس والعشرون", 502, "حم", 522),
    JuzData(27, "الجزء السابع والعشرون", 522, "قَالَ فَمَا خَطْبُكُمْ", 542),
    JuzData(28, "الجزء الثامن والعشرون", 542, "قَدْ سَمِعَ اللَّهُ", 562),
    JuzData(29, "الجزء التاسع والعشرون", 562, "تَبَارَكَ الَّذِي", 582),
    JuzData(30, "الجزء الثلاثون", 582, "عَمَّ يَتَسَاءَلُونَ", 604)
)

// ==================== شاشة أدعية القرآن ====================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuranicDuasScreen(navController: NavHostController) {
    var currentPage by remember { mutableStateOf(1) }
    val pageSize = 8
    val totalPages = (quranicDuasData.size + pageSize - 1) / pageSize
    val currentDuas = remember(currentPage) {
        val startIndex = (currentPage - 1) * pageSize
        val endIndex = minOf(startIndex + pageSize, quranicDuasData.size)
        quranicDuasData.subList(startIndex, endIndex)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("أدعية القرآن الكريم", fontSize = 18.sp, color = Color.White) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "رجوع", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF2E7D32))
            )
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize().background(Color(0xFFF5F1E6))) {
            LazyColumn(modifier = Modifier.weight(1f).fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(currentDuas) { dua -> QuranicDuaCard(dua) }
            }
            Row(modifier = Modifier
                .fillMaxWidth().padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically) {
                Button(onClick = { if (currentPage > 1) currentPage-- },
                    enabled = currentPage > 1,
                    colors = ButtonDefaults.buttonColors(containerColor = if (currentPage > 1)
                        Color(0xFF2E7D32) else Color.Gray)) { Text("السابق") }

                Text(text = "صفحة $currentPage من $totalPages",
                    fontSize = 16.sp, fontWeight = FontWeight.Bold,
                    color = Color(0xFF0F3D2E))
                Button(onClick = { if (currentPage < totalPages) currentPage++ },
                    enabled = currentPage < totalPages,
                    colors = ButtonDefaults.buttonColors(containerColor = if (currentPage < totalPages)
                        Color(0xFF2E7D32) else Color.Gray)) { Text("التالي") }
            }
        }
    }
}

@Composable
fun QuranicDuaCard(dua: QuranicDua) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable { },
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        shape = MaterialTheme.shapes.medium
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Box(modifier = Modifier.size(40.dp).background(brush = Brush.radialGradient(colors = listOf(Color(0xFF2E7D32), Color(0xFF1B5E20))), shape = MaterialTheme.shapes.small), contentAlignment = Alignment.Center) {
                    Text(text = dua.id.toString(), color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                }
                Text(text = "${dua.surahName} - آية ${dua.ayahNumber}", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.Red, textAlign = TextAlign.End)
            }
            Spacer(modifier = Modifier.height(12.dp))
            Divider(color = Color(0xFFE0E0E0), thickness = 1.dp)
            Spacer(modifier = Modifier.height(12.dp))
            Text(text = dua.arabicText, fontSize = 18.sp, textAlign = TextAlign.Center, lineHeight = 32.sp, color = Color(0xFF1A1A1A), modifier = Modifier.fillMaxWidth())
        }
    }
}

// ==================== بيانات الأدعية ====================
data class QuranicDua(val id: Int, val arabicText: String, val surahNumber: Int, val surahName: String, val ayahNumber: String, val translation: String = "", val virtue: String = "")

val quranicDuasData = listOf(
    QuranicDua(1, "رَبَّنَا تَقَبَّلْ مِنَّا ۖ إِنَّكَ أَنتَ السَّمِيعُ الْعَلِيمُ", 2, "البقرة", "127"),
    QuranicDua(2, "رَبَّنَا آتِنَا فِي الدُّنْيَا حَسَنَةً وَفِي الْآخِرَةِ حَسَنَةً وَقِنَا عَذَابَ النَّارِ", 2, "البقرة", "201"),
    QuranicDua(3, "رَبَّنَا أَفْرِغْ عَلَيْنَا صَبْرًا وَثَبِّتْ أَقْدَامَنَا وَانصُرْنَا عَلَى الْقَوْمِ الْكَافِرِينَ", 2, "البقرة", "250"),
    QuranicDua(4, "رَبَّنَا لَا تُؤَاخِذْنَا إِن نَّسِينَا أَوْ أَخْطَأْنَا", 2, "البقرة", "286"),
    QuranicDua(5, "رَبَّنَا وَلَا تُحَمِّلْنَا مَا لَا طَاقَةَ لَنَا بِهِ", 2, "البقرة", "286"),
    QuranicDua(6, "سَمِعْنَا وَأَطَعْنَا ۖ غُفْرَانَكَ رَبَّنَا وَإِلَيْكَ الْمَصِيرُ", 2, "البقرة", "285"),
    QuranicDua(7, "رَّبَّنَا لَا تُزِغْ قُلُوبَنَا بَعْدَ إِذْ هَدَيْتَنَا", 3, "آل عمران", "8"),
    QuranicDua(8, "رَبَّنَا إِنَّكَ جَامِعُ النَّاسِ لِيَوْمٍ لَّا رَيْبَ فِيهِ", 3, "آل عمران", "9"),
    QuranicDua(9, "رَبَّنَا إِنَّنَا آمَنَّا فَاغْفِرْ لَنَا ذُنُوبَنَا", 3, "آل عمران", "16"),
    QuranicDua(10, "اللَّهُمَّ مَالِكَ الْمُلْكِ تُؤْتِي الْمُلْكَ مَن تَشَاءُ", 3, "آل عمران", "26")
)
