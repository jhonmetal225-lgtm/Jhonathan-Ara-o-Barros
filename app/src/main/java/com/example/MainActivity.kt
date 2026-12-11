package com.example

import android.Manifest
import android.content.Intent
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.Church
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.VolunteerActivism
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.Book
import androidx.compose.material.icons.outlined.Church
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.VolunteerActivism
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.firebase.configureAppCheck
import com.example.model.LiturgicalColor
import com.example.notifications.DailyPracticeReminderScheduler
import com.example.ui.bible.BibleScreen
import com.example.ui.conscience.ConscienceScreen
import com.example.ui.home.ConfessionGuideScreen
import com.example.ui.home.HomeActionIds
import com.example.ui.home.HomeScreen
import com.example.ui.home.HomeViewModel
import com.example.ui.home.HomilyScreen
import com.example.ui.home.KidsBibleScreen
import com.example.ui.home.OccasionPrayersScreen
import com.example.ui.home.OneMinutePrayerScreen
import com.example.ui.home.SaintOfDayScreen
import com.example.ui.liturgy.LiturgyScreen
import com.example.ui.mass.MassScreen
import com.example.ui.novenas.NovenasScreen
import com.example.ui.prayer.DailyPrayerScreen
import com.example.ui.prayers.PrayersScreen
import com.example.ui.rosaries.RosariesScreen
import com.example.ui.theme.CormorantFontFamily
import com.example.ui.theme.VigiliaTheme

object VigiliaRoutes {
    const val TAB_HOME = "home"
    const val TAB_BIBLIA = "biblia"
    const val TAB_ORACOES = "oracoes"
    const val TAB_TERCOS = "tercos"
    const val TAB_NOVENAS = "novenas"
    const val TAB_LITURGIA = "liturgia"
    const val TAB_MISSA = "missa"

    // Sub-rotas abertas a partir dos cartões do Home
    const val DETAIL_DAILY_PRAYER = "detail_daily_prayer"
    const val DETAIL_CONSCIENCE = "detail_conscience"
    const val DETAIL_HOMILY = "detail_homily"
    const val DETAIL_SAINT = "detail_saint"
    const val DETAIL_KIDS_BIBLE = "detail_kids_bible"
    const val DETAIL_OCCASION_PRAYERS = "detail_occasion_prayers"
    const val DETAIL_ONE_MINUTE_PRAYER = "detail_one_minute_prayer"
    const val DETAIL_ONE_MINUTE_PRAYER_WITH_SLOT = "detail_one_minute_prayer?slot={slot}"
    const val DETAIL_CONFESSION_GUIDE = "detail_confession_guide"
    const val DETAIL_ROSARY = "detail_rosary/{rosaryId}"
    const val DETAIL_NOVENA = "detail_novena/{novenaId}"
}

private data class VigiliaTabItem(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val vigiliaTabs = listOf(
    VigiliaTabItem(VigiliaRoutes.TAB_HOME, "Altar", Icons.Filled.Home, Icons.Outlined.Home, "nav_home"),
    VigiliaTabItem(VigiliaRoutes.TAB_BIBLIA, "Bíblia", Icons.Filled.Book, Icons.Outlined.Book, "nav_biblia"),
    VigiliaTabItem(VigiliaRoutes.TAB_ORACOES, "Orações", Icons.Filled.AutoStories, Icons.Outlined.AutoStories, "nav_oracoes"),
    VigiliaTabItem(VigiliaRoutes.TAB_TERCOS, "Terços", Icons.Filled.AutoAwesome, Icons.Outlined.AutoAwesome, "nav_tercos"),
    VigiliaTabItem(VigiliaRoutes.TAB_NOVENAS, "Novenas", Icons.Filled.VolunteerActivism, Icons.Outlined.VolunteerActivism, "nav_novenas"),
    VigiliaTabItem(VigiliaRoutes.TAB_LITURGIA, "Liturgia", Icons.Filled.MenuBook, Icons.Outlined.MenuBook, "nav_liturgia"),
    VigiliaTabItem(VigiliaRoutes.TAB_MISSA, "Folheto", Icons.Filled.Church, Icons.Outlined.Church, "nav_missa")
)

class MainActivity : ComponentActivity() {
    private val pendingRouteState = mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        configureAppCheck(this, intent)
        DailyPracticeReminderScheduler.scheduleAllDailyReminders(this)
        pendingRouteState.value = intent?.getStringExtra(DailyPracticeReminderScheduler.EXTRA_OPEN_ROUTE)
        enableEdgeToEdge()
        setContent {
            val homeViewModel: HomeViewModel = viewModel()
            val homeState by homeViewModel.uiState.collectAsStateWithLifecycle()
            val activeLiturgicalColor = homeState.dailyLiturgy?.liturgicalColor
                ?: homeState.weekCandles.firstOrNull { it.isToday }?.liturgicalColor
                ?: LiturgicalColor.GREEN

            VigiliaTheme(liturgicalColor = activeLiturgicalColor) {
                VigiliaApp(
                    homeViewModel = homeViewModel,
                    pendingRoute = pendingRouteState.value,
                    onPendingRouteConsumed = { pendingRouteState.value = null }
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        pendingRouteState.value = intent.getStringExtra(DailyPracticeReminderScheduler.EXTRA_OPEN_ROUTE)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VigiliaApp(
    homeViewModel: HomeViewModel = viewModel(),
    pendingRoute: String? = null,
    onPendingRouteConsumed: () -> Unit = {}
) {
    val context = LocalContext.current
    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            DailyPracticeReminderScheduler.scheduleAllDailyReminders(context)
        }
    }

    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            !DailyPracticeReminderScheduler.hasNotificationPermission(context)
        ) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val currentRoute = currentDestination?.route

    LaunchedEffect(pendingRoute) {
        if (!pendingRoute.isNullOrBlank()) {
            navController.navigate(pendingRoute) {
                launchSingleTop = true
            }
            onPendingRouteConsumed()
        }
    }

    val isTopLevelTab = vigiliaTabs.any { it.route == currentRoute }

    val navigateToTab: (String) -> Unit = { route ->
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 680.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            topBar = {
                CenterAlignedTopAppBar(
                    navigationIcon = {
                        if (!isTopLevelTab) {
                            IconButton(onClick = { navController.popBackStack() }) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "Voltar"
                                )
                            }
                        }
                    },
                    title = {
                        Text(
                            text = "Caminho da Graça",
                            style = MaterialTheme.typography.headlineSmall.copy(
                                fontFamily = CormorantFontFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            color = MaterialTheme.colorScheme.primary
                        )
                    },
                    colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background
                    )
                )
            },
            bottomBar = {
                if (!useRail) {
                    VigiliaSevenTabBottomBar(
                        tabs = vigiliaTabs,
                        currentRoute = currentRoute,
                        onSelectTab = navigateToTab
                    )
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        vigiliaTabs.forEach { item ->
                            val selected = currentDestination?.hierarchy?.any { it.route == item.route } == true
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateToTab(item.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = item.label
                                    )
                                },
                                label = { Text(item.label, maxLines = 1) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.primary,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer
                                ),
                                modifier = Modifier.testTag(item.testTag)
                            )
                        }
                    }
                }

                NavHost(
                    navController = navController,
                    startDestination = VigiliaRoutes.TAB_HOME,
                    modifier = Modifier.weight(1f)
                ) {
                    composable(VigiliaRoutes.TAB_HOME) {
                        HomeScreen(
                            viewModel = homeViewModel,
                            onOpenDailyPrayer = { navController.navigate(VigiliaRoutes.DETAIL_DAILY_PRAYER) },
                            onOpenRosary = { rosaryId -> navController.navigate("detail_rosary/$rosaryId") },
                            onOpenNovena = { novenaId -> navController.navigate("detail_novena/$novenaId") },
                            onOpenHomily = { navController.navigate(VigiliaRoutes.DETAIL_HOMILY) },
                            onOpenSaint = { navController.navigate(VigiliaRoutes.DETAIL_SAINT) },
                            onOpenConscience = { navController.navigate(VigiliaRoutes.DETAIL_CONSCIENCE) },
                            onOpenKidsBible = { navController.navigate(VigiliaRoutes.DETAIL_KIDS_BIBLE) },
                            onOpenOccasionPrayers = { navController.navigate(VigiliaRoutes.DETAIL_OCCASION_PRAYERS) },
                            onOpenOneMinutePrayer = { slot -> navController.navigate("detail_one_minute_prayer?slot=$slot") },
                            onOpenConfessionGuide = { navController.navigate(VigiliaRoutes.DETAIL_CONFESSION_GUIDE) }
                        )
                    }
                    composable(VigiliaRoutes.TAB_BIBLIA) {
                        BibleScreen()
                    }
                    composable(VigiliaRoutes.TAB_ORACOES) {
                        PrayersScreen()
                    }
                    composable(VigiliaRoutes.TAB_TERCOS) {
                        RosariesScreen(
                            onCompletedToday = { homeViewModel.markCompletedIfNotYet(HomeActionIds.TERCO_DIA) }
                        )
                    }
                    composable(VigiliaRoutes.TAB_NOVENAS) {
                        NovenasScreen()
                    }
                    composable(VigiliaRoutes.TAB_LITURGIA) {
                        LiturgyScreen()
                    }
                    composable(VigiliaRoutes.TAB_MISSA) {
                        MassScreen()
                    }

                    // Sub-telas abertas pelos cartões do Home
                    composable(VigiliaRoutes.DETAIL_DAILY_PRAYER) {
                        DailyPrayerScreen(
                            onCompletedToday = { homeViewModel.markCompletedIfNotYet(HomeActionIds.ORACAO_DIARIA) }
                        )
                    }
                    composable(VigiliaRoutes.DETAIL_CONSCIENCE) {
                        ConscienceScreen()
                    }
                    composable(VigiliaRoutes.DETAIL_HOMILY) {
                        HomilyScreen(
                            viewModel = homeViewModel,
                            onBack = { navController.popBackStack() }
                        )
                    }
                    composable(VigiliaRoutes.DETAIL_SAINT) {
                        SaintOfDayScreen(
                            viewModel = homeViewModel,
                            onBack = { navController.popBackStack() }
                        )
                    }
                    composable(VigiliaRoutes.DETAIL_KIDS_BIBLE) {
                        KidsBibleScreen(
                            viewModel = homeViewModel,
                            onBack = { navController.popBackStack() }
                        )
                    }
                    composable(VigiliaRoutes.DETAIL_OCCASION_PRAYERS) {
                        OccasionPrayersScreen(
                            viewModel = homeViewModel,
                            onBack = { navController.popBackStack() }
                        )
                    }
                    composable(
                        route = VigiliaRoutes.DETAIL_ONE_MINUTE_PRAYER_WITH_SLOT,
                        arguments = listOf(
                            navArgument("slot") {
                                type = NavType.IntType
                                defaultValue = 0
                            }
                        )
                    ) { entry ->
                        val slot = entry.arguments?.getInt("slot") ?: 0
                        OneMinutePrayerScreen(
                            viewModel = homeViewModel,
                            initialSlot = slot,
                            onBack = { navController.popBackStack() }
                        )
                    }
                    composable(VigiliaRoutes.DETAIL_CONFESSION_GUIDE) {
                        ConfessionGuideScreen(
                            viewModel = homeViewModel,
                            onOpenConscience = { navController.navigate(VigiliaRoutes.DETAIL_CONSCIENCE) },
                            onBack = { navController.popBackStack() }
                        )
                    }
                    composable(
                        route = VigiliaRoutes.DETAIL_ROSARY,
                        arguments = listOf(navArgument("rosaryId") { type = NavType.StringType })
                    ) { entry ->
                        val rosaryId = entry.arguments?.getString("rosaryId")
                        RosariesScreen(
                            initialRosaryId = rosaryId,
                            onCompletedToday = { homeViewModel.markCompletedIfNotYet(HomeActionIds.TERCO_DIA) }
                        )
                    }
                    composable(
                        route = VigiliaRoutes.DETAIL_NOVENA,
                        arguments = listOf(navArgument("novenaId") { type = NavType.StringType })
                    ) { entry ->
                        val novenaId = entry.arguments?.getString("novenaId")
                        NovenasScreen(initialNovenaId = novenaId)
                    }
                }
            }
        }
    }
}

@Composable
private fun VigiliaSevenTabBottomBar(
    tabs: List<VigiliaTabItem>,
    currentRoute: String?,
    onSelectTab: (String) -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 4.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.navigationBarsPadding()) {
            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp)
                    .padding(horizontal = 2.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                tabs.forEach { tab ->
                    val selected = currentRoute == tab.route ||
                        (tab.route == VigiliaRoutes.TAB_HOME && currentRoute?.startsWith("detail_") == true)

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onSelectTab(tab.route) }
                            .padding(vertical = 4.dp)
                            .testTag(tab.testTag)
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .background(
                                    if (selected) MaterialTheme.colorScheme.primaryContainer
                                    else Color.Transparent
                                )
                                .padding(horizontal = 10.dp, vertical = 3.dp)
                        ) {
                            Icon(
                                imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                contentDescription = tab.label,
                                tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Text(
                            text = tab.label,
                            fontSize = 10.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Clip
                        )
                    }
                }
            }
        }
    }
}
