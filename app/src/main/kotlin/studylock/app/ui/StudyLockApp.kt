package studylock.app.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import java.util.UUID
import studylock.app.AppContainer
import studylock.app.AppUiState
import studylock.app.AppViewModel
import studylock.app.AppViewModelFactory
import studylock.app.ui.screens.academics.AcademicsScreen
import studylock.app.ui.screens.academics.ModuleDetailScreen
import studylock.app.ui.screens.documents.DocumentReaderScreen
import studylock.app.ui.screens.documents.DocumentsScreen
import studylock.app.ui.screens.exams.ExamsScreen
import studylock.app.ui.screens.onboarding.FirstRunPermissionsScreen
import studylock.app.ui.screens.onboarding.OnboardingScreen
import studylock.app.ui.screens.progress.ProgressScreen
import studylock.app.ui.screens.session.SessionScreen
import studylock.app.ui.screens.session.SessionSummaryScreen
import studylock.app.ui.screens.settings.SettingsScreen
import studylock.app.ui.screens.today.TodayScreen
import studylock.app.ui.theme.Spacing
import androidx.compose.ui.res.colorResource
import studylock.app.R

private data class TopLevelTab(
    val route: String,
    val label: String,
    val icon: Int
)

private val topLevelTabs = listOf(
    TopLevelTab(Routes.TODAY, "Today", R.drawable.ic_tab_today),
    TopLevelTab(Routes.ACADEMICS, "Academics", R.drawable.ic_tab_academics),
    TopLevelTab(Routes.EXAMS, "Exams", R.drawable.ic_tab_exams),
    TopLevelTab(Routes.PROGRESS, "Progress", R.drawable.ic_tab_progress),
    TopLevelTab(Routes.SETTINGS, "Settings", R.drawable.ic_tab_settings)
)

private val topLevelRoutes = topLevelTabs.map { it.route }.toSet()

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudyLockApp(container: AppContainer) {
    val factory = remember(container) { AppViewModelFactory(container) }
    val viewModel: AppViewModel = viewModel(factory = factory)
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(state.message) {
        val message = state.message ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(message)
        viewModel.clearMessage()
    }

    LifecycleResumeEffect(Unit) {
        viewModel.refresh()
        onPauseOrDispose { }
    }

    when {
        state.isLoading -> LoadingScreen()
        !state.permissionsPrompted -> FirstRunPermissionsScreen(
            enforcement = container.enforcement,
            onContinue = viewModel::finishPermissionsPrompt
        )
        !state.onboardingCompleted && state.semester == null -> OnboardingScreen(
            existingSemester = state.semester,
            initialAvailableDays = state.initialAvailableDays(),
            busy = state.busy,
            onFinish = { year, label, modules, days, reminderMinutes ->
                viewModel.finishOnboarding(year, label, modules, days, reminderMinutes)
            },
            onSkip = viewModel::skipOnboarding
        )
        else -> MainScaffold(
            state = state,
            viewModel = viewModel,
            snackbarHostState = snackbarHostState,
            photoStore = container.profilePhotoStore,
            documentStore = container.documentStore
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MainScaffold(
    state: AppUiState,
    viewModel: AppViewModel,
    snackbarHostState: SnackbarHostState,
    photoStore: studylock.app.profile.ProfilePhotoStore,
    documentStore: studylock.app.documents.DocumentStore
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    val navigateToTab: (String) -> Unit = { route ->
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    val navigateToToday: () -> Unit = {
        viewModel.dismissSummary()
        navController.navigate(Routes.TODAY) {
            popUpTo(Routes.TODAY) { inclusive = true }
            launchSingleTop = true
        }
    }

    val showBottomBar = currentRoute in topLevelRoutes

    Scaffold(
        topBar = {},
        bottomBar = {
            if (showBottomBar) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = Spacing.lg, vertical = Spacing.md),
                    contentAlignment = Alignment.BottomCenter
                ) {
                    Surface(
                        shape = CircleShape,
                        color = colorResource(R.color.sl_color_nav),
                        shadowElevation = 16.dp,
                        modifier = Modifier.fillMaxWidth().height(72.dp)
                    ) {
                        BoxWithConstraints(
                            modifier = Modifier.fillMaxWidth(),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            // Every tab owns an equal slot, so the raised pill
                            // and its icon always share the same centre.
                            val slot = (maxWidth - 16.dp) / topLevelTabs.size
                            val activeIndex = topLevelTabs.indexOfFirst { it.route == currentRoute }
                                .coerceAtLeast(0)
                            val indicatorX by animateDpAsState(
                                targetValue = 8.dp + slot * activeIndex + slot / 2 - 32.dp,
                                animationSpec = spring(
                                    dampingRatio = Spring.DampingRatioMediumBouncy,
                                    stiffness = Spring.StiffnessMedium
                                ),
                                label = "navIndicator"
                            )
                            // Soft halo lifts the active tab off the dark bar.
                            Box(
                                modifier = Modifier
                                    .offset(x = indicatorX, y = (-18).dp)
                                    .size(78.dp)
                                    .clip(CircleShape)
                                    .background(
                                        colorResource(R.color.sl_color_accent_light)
                                            .copy(alpha = 0.22f)
                                    )
                            )
                            Surface(
                                modifier = Modifier
                                    .offset(x = indicatorX, y = (-18).dp)
                                    .size(64.dp),
                                shape = CircleShape,
                                color = colorResource(R.color.sl_color_accent_light),
                                shadowElevation = 10.dp
                            ) {}
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                topLevelTabs.forEach { tab ->
                                    val selected = currentRoute == tab.route
                                    val iconColor by animateColorAsState(
                                        targetValue = if (selected) {
                                            colorResource(R.color.sl_color_on_mint)
                                        } else {
                                            colorResource(R.color.sl_color_nav_inactive)
                                        },
                                        label = "navIconColor"
                                    )
                                    val iconSize by animateDpAsState(
                                        targetValue = if (selected) 24.dp else 21.dp,
                                        label = "navIconSize"
                                    )
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(56.dp)
                                            .clip(CircleShape)
                                            .clickable { navigateToTab(tab.route) },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            painter = painterResource(tab.icon),
                                            contentDescription = tab.label,
                                            tint = iconColor,
                                            modifier = Modifier
                                                .size(iconSize)
                                                .offset(y = if (selected) (-18).dp else 0.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Routes.TODAY,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Routes.TODAY) {
                TodayScreen(
                    state = state,
                    onStartSession = {
                        viewModel.startSession()
                        navController.navigate(Routes.SESSION)
                    },
                    onResumeSession = { navController.navigate(Routes.SESSION) },
                    onOpenSetup = { navController.navigate(Routes.ONBOARDING) },
                    onOpenAcademics = { navigateToTab(Routes.ACADEMICS) },
                    onOpenSettings = { navigateToTab(Routes.SETTINGS) },
                    onOpenSummary = { navController.navigate(Routes.SUMMARY) },
                    clockTick = viewModel.clockTick,
                    photoStore = photoStore
                )
            }

            composable(Routes.ACADEMICS) {
                AcademicsScreen(
                    state = state,
                    onAddModule = viewModel::addModule,
                    onOpenModule = { id ->
                        navController.navigate(Routes.moduleDetail(id.toString()))
                    },
                    onOpenSetup = { navController.navigate(Routes.ONBOARDING) },
                    onConfirmMatch = viewModel::confirmTopicMatch,
                    onRenameModule = viewModel::renameModule,
                    onRemoveModule = viewModel::removeModule,
                    onEditSemester = viewModel::editSemester
                )
            }

            composable(
                route = Routes.MODULE_DETAIL,
                arguments = listOf(navArgument("moduleId") { type = NavType.StringType })
            ) { entry ->
                val id = entry.arguments?.getString("moduleId")
                    ?.let { runCatching { UUID.fromString(it) }.getOrNull() }
                if (id == null) {
                    MissingRouteScreen()
                } else {
                    ModuleDetailScreen(
                        state = state,
                        moduleId = id,
                        onBack = { navController.popBackStack() },
                        onAddTopic = { title -> viewModel.addTopic(id, title) },
                        onImportOutline = { text -> viewModel.importOutline(id, text) },
                        onRenameTopic = viewModel::renameTopic,
                        onRemoveTopic = viewModel::removeTopic,
                        onAddTopicDocument = { topicId, uri ->
                            viewModel.importDocument(uri, topicId.toString())
                        },
                        onOpenTopicDocument = { documentId ->
                            navController.navigate(Routes.documentReader(documentId))
                        }
                    )
                }
            }

            composable(Routes.EXAMS) {
                ExamsScreen(
                    state = state,
                    onAddExam = viewModel::addExam,
                    onOpenAcademics = { navigateToTab(Routes.ACADEMICS) },
                    onDeleteExam = viewModel::deleteExam
                )
            }

            composable(Routes.PROGRESS) {
                ProgressScreen(
                    state = state,
                    onOpenSummary = { session ->
                        viewModel.openSummary(session.id)
                        navController.navigate(Routes.SUMMARY) { launchSingleTop = true }
                    }
                )
            }

            composable(Routes.SETTINGS) {
                SettingsScreen(
                    state = state,
                    onSetAvailabilityDay = viewModel::setAvailabilityDay,
                    onCreateBackup = viewModel::createBackup,
                    onRestoreBackup = viewModel::restoreBackup,
                    onOpenSetup = { navController.navigate(Routes.ONBOARDING) },
                    onOpenUsageAccess = viewModel::openUsageAccessSettings,
                    onOpenNotificationPolicy = viewModel::openNotificationPolicySettings,
                    onAcknowledgeInterruption = viewModel::acknowledgeEnforcementInterruption,
                    onSetThemePreference = viewModel::setThemePreference,
                    onSetReminderEnabled = viewModel::setReminderEnabled,
                    onSetReminderStartMinutes = viewModel::setReminderStartMinutes,
                    onSetPlanningMode = viewModel::setPlanningMode,
                    onSetRedesignChoice = viewModel::setRedesignChoice,
                    onSetProfileName = viewModel::setProfileName,
                    onPickProfilePhoto = viewModel::setProfilePhoto,
                    onClearProfilePhoto = viewModel::clearProfilePhoto,
                    onOpenDocuments = { navController.navigate(Routes.DOCUMENTS) },
                    photoStore = photoStore
                )
            }

            composable(Routes.DOCUMENTS) {
                DocumentsScreen(
                    state = state,
                    onBack = { navController.popBackStack() },
                    onImport = viewModel::importDocument,
                    onOpen = { id -> navController.navigate(Routes.documentReader(id)) },
                    onDelete = viewModel::deleteDocument
                )
            }

            composable(
                route = Routes.DOCUMENT_READER,
                arguments = listOf(navArgument("documentId") { type = NavType.StringType })
            ) { entry ->
                val documentId = entry.arguments?.getString("documentId").orEmpty()
                DocumentReaderScreen(
                    documentId = documentId,
                    state = state,
                    store = documentStore,
                    onBack = { navController.popBackStack() },
                    onPositionChanged = viewModel::saveDocumentPosition
                )
            }

            composable(Routes.SESSION) {
                SessionScreen(
                    state = state,
                    onClose = { navController.popBackStack() },
                    onPause = viewModel::pauseSession,
                    onResume = viewModel::resumeSession,
                    onLostFocus = { viewModel.pauseSession("lost_focus") },
                    onEndEarly = viewModel::endSessionEarly,
                    onOpenSummary = {
                        navController.navigate(Routes.SUMMARY) { launchSingleTop = true }
                    },
                    clockTick = viewModel.clockTick
                )
            }

            composable(Routes.SUMMARY) {
                BackHandler { navigateToToday() }
                SessionSummaryScreen(
                    state = state,
                    onSetLearningEvidence = viewModel::setLearningEvidence,
                    onRecordAssessment = { correct, total ->
                        state.lastSummary?.topicId?.let { topicId ->
                            viewModel.recordAssessment(topicId, correct, total)
                        }
                    },
                    onDone = navigateToToday
                )
            }

            composable(Routes.ONBOARDING) {
                OnboardingScreen(
                    existingSemester = state.semester,
                    initialAvailableDays = state.initialAvailableDays(),
                    busy = state.busy,
                    onFinish = { year, label, modules, days, reminderMinutes ->
                        viewModel.finishOnboarding(year, label, modules, days, reminderMinutes)
                        navController.navigate(Routes.TODAY) {
                            popUpTo(Routes.ONBOARDING) { inclusive = true }
                            launchSingleTop = true
                        }
                    },
                    onSkip = {
                        viewModel.skipOnboarding()
                        navController.navigate(Routes.TODAY) {
                            popUpTo(Routes.ONBOARDING) { inclusive = true }
                            launchSingleTop = true
                        }
                    },
                    onCancel = { navController.popBackStack() }
                )
            }
        }
    }
}

@Composable
private fun LoadingScreen() {
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
        }
    }
}

@Composable
private fun MissingRouteScreen() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(Spacing.lg),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "This item is no longer available.",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

private fun AppUiState.initialAvailableDays(): Set<Int> {
    val days = availability.filter { it.available }.map { it.dayOfWeek }.toSet()
    return days.ifEmpty { (1..5).toSet() }
}
