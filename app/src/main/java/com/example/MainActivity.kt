package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.data.content.HydrationContent
import com.example.ui.AquaDailyViewModel
import com.example.ui.AquaUiState
import com.example.ui.components.AquaBottomBar
import com.example.ui.components.AquaDropletLogo
import com.example.ui.components.AquaIcons
import com.example.ui.components.AquaRoutes
import com.example.ui.screens.AchievementsScreen
import com.example.ui.screens.ArticleDetailScreen
import com.example.ui.screens.DailyChallengeScreen
import com.example.ui.screens.FaqScreen
import com.example.ui.screens.HealthQuizScreen
import com.example.ui.screens.HealthTipsScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.MyPlantScreen
import com.example.ui.screens.PlantCollectionScreen
import com.example.ui.screens.PrivacyPolicyScreen
import com.example.ui.screens.ProgressScreen
import com.example.ui.screens.QuizCompleteScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.WelcomeScreen
import com.example.ui.theme.AquaBgTop
import com.example.ui.theme.AquaCardBorder
import com.example.ui.theme.AquaDailyTheme
import com.example.ui.theme.AquaPrimary
import com.example.ui.theme.AquaSoftSurface
import com.example.ui.theme.NavyHeading
import com.example.ui.theme.SlateBody
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    private val viewModel: AquaDailyViewModel by viewModels {
        AquaDailyViewModel.factory(application as AquaDailyApplication)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AquaDailyTheme {
                val uiState by viewModel.uiState.collectAsStateWithLifecycle()
                if (!uiState.isLoaded) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(AquaBgTop),
                        contentAlignment = Alignment.Center
                    ) {
                        AquaDropletLogo(size = 104.dp)
                    }
                } else {
                    AquaDailyAppRoot(
                        uiState = uiState,
                        viewModel = viewModel
                    )
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.refreshTodayDate()
    }
}

@Composable
fun AquaDailyAppRoot(
    uiState: AquaUiState,
    viewModel: AquaDailyViewModel,
    navController: NavHostController = rememberNavController()
) {
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    val startDestination = if (uiState.settings.onboardingCompleted) {
        AquaRoutes.HOME
    } else {
        AquaRoutes.WELCOME
    }

    val topLevelTabs = setOf(
        AquaRoutes.HOME,
        AquaRoutes.PROGRESS,
        AquaRoutes.TIPS,
        AquaRoutes.SETTINGS
    )

    val navigateTab: (String) -> Unit = { route ->
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    val strings = uiState.strings

    ModalNavigationDrawer(
        drawerState = drawerState,
        gesturesEnabled = currentRoute == AquaRoutes.HOME,
        drawerContent = {
            ModalDrawerSheet(
                drawerContainerColor = Color.White,
                modifier = Modifier.width(290.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    AquaDropletLogo(size = 52.dp)
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = strings.appName,
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = NavyHeading
                    )
                    Text(
                        text = strings.tagline,
                        style = MaterialTheme.typography.bodySmall,
                        color = AquaPrimary
                    )
                }
                HorizontalDivider(color = AquaCardBorder)
                Spacer(modifier = Modifier.height(8.dp))

                val drawerItems = listOf(
                    Triple(AquaRoutes.HOME, strings.navHome, Icons.Filled.Home),
                    Triple(AquaRoutes.DAILY_CHALLENGE, "Daily Challenge", AquaIcons.Lightbulb),
                    Triple(AquaRoutes.MY_PLANT, "My Water Plant", AquaIcons.LocalFlorist),
                    Triple(AquaRoutes.PROGRESS, strings.myProgress, AquaIcons.BarChart),
                    Triple(AquaRoutes.ACHIEVEMENTS, "Achievements", AquaIcons.EmojiEvents),
                    Triple(AquaRoutes.TIPS, strings.healthTips, AquaIcons.MenuBook),
                    Triple(AquaRoutes.QUIZ, strings.healthQuiz, AquaIcons.Quiz),
                    Triple(AquaRoutes.FAQ, strings.faq, AquaIcons.HelpOutline),
                    Triple(AquaRoutes.PRIVACY, strings.privacyPolicy, AquaIcons.Shield),
                    Triple(AquaRoutes.SETTINGS, strings.settings, Icons.Filled.Settings)
                )

                drawerItems.forEach { (route, label, icon) ->
                    NavigationDrawerItem(
                        label = { Text(label, fontWeight = FontWeight.SemiBold) },
                        selected = currentRoute == route,
                        onClick = {
                            scope.launch { drawerState.close() }
                            if (route == AquaRoutes.QUIZ) {
                                viewModel.startNewQuiz()
                            }
                            if (route in topLevelTabs) {
                                navigateTab(route)
                            } else {
                                navController.navigate(route) { launchSingleTop = true }
                            }
                        },
                        icon = { Icon(imageVector = icon, contentDescription = null) },
                        colors = NavigationDrawerItemDefaults.colors(
                            selectedContainerColor = AquaSoftSurface,
                            selectedIconColor = AquaPrimary,
                            selectedTextColor = AquaPrimary,
                            unselectedIconColor = SlateBody,
                            unselectedTextColor = NavyHeading
                        ),
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 2.dp)
                    )
                }
                Spacer(modifier = Modifier.weight(1f))
                HorizontalDivider(color = AquaCardBorder)
                Text(
                    text = "Created by Jhon Mark Gonzaga",
                    style = MaterialTheme.typography.bodySmall,
                    color = SlateBody,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp)
                )
            }
        }
    ) {
        Scaffold(
            bottomBar = {
                if (currentRoute in topLevelTabs) {
                    AquaBottomBar(
                        currentRoute = currentRoute,
                        strings = strings,
                        onNavigate = navigateTab
                    )
                }
            }
        ) { innerPadding ->
            NavHost(
                navController = navController,
                startDestination = startDestination,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = if (currentRoute in topLevelTabs) innerPadding.calculateBottomPadding() else 0.dp)
            ) {
                composable(AquaRoutes.WELCOME) {
                    WelcomeScreen(
                        strings = strings,
                        onGetStarted = {
                            viewModel.completeOnboarding()
                            navController.navigate(AquaRoutes.HOME) {
                                popUpTo(AquaRoutes.WELCOME) { inclusive = true }
                                launchSingleTop = true
                            }
                        }
                    )
                }

                composable(AquaRoutes.HOME) {
                    HomeScreen(
                        uiState = uiState,
                        onOpenMenu = { scope.launch { drawerState.open() } },
                        onOpenProgress = { navigateTab(AquaRoutes.PROGRESS) },
                        onOpenDailyChallenge = {
                            navController.navigate(AquaRoutes.DAILY_CHALLENGE) { launchSingleTop = true }
                        },
                        onOpenAchievements = {
                            navController.navigate(AquaRoutes.ACHIEVEMENTS) { launchSingleTop = true }
                        },
                        onOpenPlant = { navController.navigate(AquaRoutes.MY_PLANT) { launchSingleTop = true } },
                        onOpenTips = { navigateTab(AquaRoutes.TIPS) },
                        onOpenQuiz = {
                            viewModel.startNewQuiz()
                            navController.navigate(AquaRoutes.QUIZ) { launchSingleTop = true }
                        },
                        onOpenFaq = { navController.navigate(AquaRoutes.FAQ) { launchSingleTop = true } },
                        onOpenSettings = { navigateTab(AquaRoutes.SETTINGS) },
                        onAddWater = viewModel::addWater,
                        onUpdateEntry = viewModel::updateWaterEntry,
                        onDeleteEntry = viewModel::deleteWaterEntry,
                        onUndoLast = { viewModel.undoLastWaterEntry() },
                        onCycleTip = viewModel::cycleHealthTip,
                        onUpdateGoal = viewModel::updateGoalAndServing
                    )
                }

                composable(AquaRoutes.DAILY_CHALLENGE) {
                    DailyChallengeScreen(
                        uiState = uiState,
                        onBackClick = { navController.popBackStack() },
                        onSubmitAnswer = viewModel::submitDailyChallengeAnswer,
                        onOpenAchievements = {
                            navController.navigate(AquaRoutes.ACHIEVEMENTS) { launchSingleTop = true }
                        },
                        onOpenFullQuiz = {
                            viewModel.startNewQuiz()
                            navController.navigate(AquaRoutes.QUIZ) { launchSingleTop = true }
                        }
                    )
                }

                composable(AquaRoutes.ACHIEVEMENTS) {
                    AchievementsScreen(
                        uiState = uiState,
                        onBackClick = { navController.popBackStack() }
                    )
                }

                composable(AquaRoutes.MY_PLANT) {
                    MyPlantScreen(
                        uiState = uiState,
                        onBackClick = { navController.popBackStack() },
                        onOpenCollection = {
                            navController.navigate(AquaRoutes.PLANT_COLLECTION) { launchSingleTop = true }
                        },
                        onUpdatePlantCustomization = viewModel::updatePlantCustomization,
                        onUpdateGoal = viewModel::updateGoalAndServing
                    )
                }

                composable(AquaRoutes.PLANT_COLLECTION) {
                    PlantCollectionScreen(
                        uiState = uiState,
                        onBackClick = { navController.popBackStack() },
                        onSelectVariety = viewModel::selectPlantVariety
                    )
                }

                composable(AquaRoutes.PROGRESS) {
                    ProgressScreen(
                        uiState = uiState,
                        onBackClick = { navigateTab(AquaRoutes.HOME) },
                        onOpenAchievements = {
                            navController.navigate(AquaRoutes.ACHIEVEMENTS) { launchSingleTop = true }
                        },
                        onHistoryReviewed = viewModel::markWeeklyHistoryReviewed
                    )
                }

                composable(AquaRoutes.TIPS) {
                    HealthTipsScreen(
                        title = strings.healthTips,
                        onBackClick = { navigateTab(AquaRoutes.HOME) },
                        onOpenArticle = { articleId ->
                            navController.navigate(AquaRoutes.articleRoute(articleId)) {
                                launchSingleTop = true
                            }
                        },
                        onOpenQuiz = {
                            viewModel.startNewQuiz()
                            navController.navigate(AquaRoutes.QUIZ) { launchSingleTop = true }
                        }
                    )
                }

                composable(AquaRoutes.ARTICLE) { backStack ->
                    val articleId = backStack.arguments?.getString("articleId")
                    val article = HydrationContent.articles.firstOrNull { it.id == articleId }
                        ?: HydrationContent.articles.first()
                    ArticleDetailScreen(
                        article = article,
                        onBackClick = { navController.popBackStack() }
                    )
                }

                composable(AquaRoutes.QUIZ) {
                    HealthQuizScreen(
                        title = strings.healthQuiz,
                        session = uiState.quizSession,
                        onBackClick = { navController.popBackStack() },
                        onSelectOption = viewModel::selectQuizOption,
                        onNextQuestion = {
                            viewModel.advanceQuiz(
                                onQuizFinished = {
                                    navController.navigate(AquaRoutes.QUIZ_COMPLETE) {
                                        popUpTo(AquaRoutes.QUIZ) { inclusive = true }
                                        launchSingleTop = true
                                    }
                                }
                            )
                        }
                    )
                }

                composable(AquaRoutes.QUIZ_COMPLETE) {
                    QuizCompleteScreen(
                        strings = strings,
                        session = uiState.quizSession,
                        quizHistory = uiState.quizResults,
                        onBackToHome = {
                            navController.navigate(AquaRoutes.HOME) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    inclusive = false
                                }
                                launchSingleTop = true
                            }
                        },
                        onRetakeQuiz = {
                            viewModel.startNewQuiz()
                            navController.navigate(AquaRoutes.QUIZ) {
                                popUpTo(AquaRoutes.QUIZ_COMPLETE) { inclusive = true }
                                launchSingleTop = true
                            }
                        }
                    )
                }

                composable(AquaRoutes.FAQ) {
                    FaqScreen(
                        title = strings.faq,
                        onBackClick = { navController.popBackStack() }
                    )
                }

                composable(AquaRoutes.SETTINGS) {
                    SettingsScreen(
                        uiState = uiState,
                        onBackClick = { navigateTab(AquaRoutes.HOME) },
                        onOpenPrivacyPolicy = {
                            navController.navigate(AquaRoutes.PRIVACY) { launchSingleTop = true }
                        },
                        onUpdateGoalAndServing = viewModel::updateGoalAndServing,
                        onUpdateLanguage = viewModel::updateLanguage,
                        onUpdateReminderSettings = viewModel::updateReminderSettings,
                        onSendTestNotification = viewModel::sendSampleNotification
                    )
                }

                composable(AquaRoutes.PRIVACY) {
                    PrivacyPolicyScreen(
                        onBackClick = { navController.popBackStack() }
                    )
                }
            }
        }
    }
}
