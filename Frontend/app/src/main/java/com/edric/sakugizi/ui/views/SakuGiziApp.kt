package com.edric.sakugizi.ui.views

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.edric.sakugizi.navigation.ActivityTdeeDestination
import com.edric.sakugizi.navigation.AddFridgeItemDestination
import com.edric.sakugizi.navigation.AuthDestination
import com.edric.sakugizi.navigation.BodyBmrDestination
import com.edric.sakugizi.navigation.BudgetSettingsDestination
import com.edric.sakugizi.navigation.CalculatorDestination
import com.edric.sakugizi.navigation.EditAccountDestination
import com.edric.sakugizi.navigation.FridgeDestination
import com.edric.sakugizi.navigation.GoalTargetDestination
import com.edric.sakugizi.navigation.HomeDestination
import com.edric.sakugizi.navigation.NutritionResultDestination
import com.edric.sakugizi.navigation.OnboardingDestination
import com.edric.sakugizi.navigation.PlannerDestination
import com.edric.sakugizi.navigation.PlannerSetupDestination
import com.edric.sakugizi.navigation.ProfileHubDestination
import com.edric.sakugizi.navigation.SakuGiziNavHost
import com.edric.sakugizi.navigation.SplashDestination
import com.edric.sakugizi.ui.components.MainTab
import com.edric.sakugizi.ui.components.SakuBottomNavBar
import com.edric.sakugizi.ui.components.SakuNoticeBanner
import com.edric.sakugizi.ui.components.SakuTopAppBar
import com.edric.sakugizi.ui.components.SakuUiCatalog
import com.edric.sakugizi.ui.components.UiFoodEntry
import com.edric.sakugizi.ui.components.UiNutritionItem
import com.edric.sakugizi.ui.components.UiPendingAction
import com.edric.sakugizi.ui.components.UiPlannedMeal
import com.edric.sakugizi.ui.components.UiUserProfile
import com.edric.sakugizi.ui.theme.SakuCanvasBg
import com.edric.sakugizi.ui.theme.SakuGiziTheme

@Composable
fun SakuGiziApp(
    navController: NavHostController = rememberNavController(),
    startDestination: Any = SplashDestination,
    initialLoggedIn: Boolean = false,
    initialIntroDone: Boolean = false
) {
    // UI-layer prototype state (to be replaced with ViewModels / Repositories / DataStore later)
    var introDone by remember { mutableStateOf(initialIntroDone) }
    var loggedIn by remember { mutableStateOf(initialLoggedIn) }
    var profile by remember { mutableStateOf(UiUserProfile()) }
    var meals by remember { mutableStateOf(SakuUiCatalog.initialMeals) }
    var stock by remember { mutableStateOf(SakuUiCatalog.initialStock) }
    var plans by remember { mutableStateOf<List<UiPlannedMeal>>(emptyList()) }
    var activePlannerHorizon by remember { mutableStateOf("1 Hari") }
    var activeMealSlot by remember { mutableStateOf("Sarapan") }
    var activeLogDate by remember { mutableStateOf(SakuUiCatalog.todayDateKey()) }
    var calculatorResult by remember { mutableStateOf<UiNutritionItem?>(null) }
    var notice by remember { mutableStateOf("") }
    var showLoginGate by remember { mutableStateOf(false) }
    var pendingAction by remember { mutableStateOf<UiPendingAction?>(null) }

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    val isFullScreenLaunch = if (currentDestination == null) {
        startDestination == SplashDestination || startDestination == OnboardingDestination
    } else {
        currentDestination.hasRoute<SplashDestination>() ||
            currentDestination.hasRoute<OnboardingDestination>()
    }

    val selectedTab: MainTab? = when {
        currentDestination == null -> when (startDestination) {
            HomeDestination -> MainTab.Beranda
            CalculatorDestination, NutritionResultDestination -> MainTab.Hitung
            PlannerDestination, PlannerSetupDestination -> MainTab.Rencana
            FridgeDestination, AddFridgeItemDestination -> MainTab.Kulkas
            ProfileHubDestination, BudgetSettingsDestination, BodyBmrDestination,
            ActivityTdeeDestination, GoalTargetDestination, EditAccountDestination -> MainTab.Profil
            else -> null
        }
        currentDestination.hasRoute<AuthDestination>() -> null
        currentDestination.hasRoute<HomeDestination>() -> MainTab.Beranda
        currentDestination.hasRoute<CalculatorDestination>() ||
            currentDestination.hasRoute<NutritionResultDestination>() -> MainTab.Hitung
        currentDestination.hasRoute<PlannerDestination>() ||
            currentDestination.hasRoute<PlannerSetupDestination>() -> MainTab.Rencana
        currentDestination.hasRoute<FridgeDestination>() ||
            currentDestination.hasRoute<AddFridgeItemDestination>() -> MainTab.Kulkas
        currentDestination.hasRoute<ProfileHubDestination>() ||
            currentDestination.hasRoute<BudgetSettingsDestination>() ||
            currentDestination.hasRoute<BodyBmrDestination>() ||
            currentDestination.hasRoute<ActivityTdeeDestination>() ||
            currentDestination.hasRoute<GoalTargetDestination>() ||
            currentDestination.hasRoute<EditAccountDestination>() -> MainTab.Profil
        else -> null
    }

    fun navigateToRootTab(tab: MainTab) {
        val alreadyAtRoot = when (tab) {
            MainTab.Beranda -> currentDestination?.hasRoute<HomeDestination>() == true
            MainTab.Hitung -> currentDestination?.hasRoute<CalculatorDestination>() == true
            MainTab.Rencana -> currentDestination?.hasRoute<PlannerDestination>() == true
            MainTab.Kulkas -> currentDestination?.hasRoute<FridgeDestination>() == true
            MainTab.Profil -> currentDestination?.hasRoute<ProfileHubDestination>() == true
        }
        if (alreadyAtRoot) return

        val dest: Any = when (tab) {
            MainTab.Beranda -> HomeDestination
            MainTab.Hitung -> CalculatorDestination
            MainTab.Rencana -> PlannerDestination
            MainTab.Kulkas -> FridgeDestination
            MainTab.Profil -> ProfileHubDestination
        }
        navController.navigate(dest) {
            popUpTo(navController.graph.id) { inclusive = true }
            launchSingleTop = true
        }
    }

    fun handleTabClick(tab: MainTab) {
        if (!loggedIn && tab != MainTab.Hitung) {
            pendingAction = UiPendingAction.OpenTab(tab)
            showLoginGate = true
            return
        }
        notice = ""
        navigateToRootTab(tab)
    }

    fun commitMeal(food: UiFoodEntry, slot: String, customNotice: String = "Berhasil dicatat!") {
        val stamped = food.copy(
            date = activeLogDate,
            slot = slot,
            amount = "${food.amount} · ${SakuUiCatalog.currentTimeHHmm()}"
        )
        meals = meals + stamped
        notice = customNotice
        navigateToRootTab(MainTab.Beranda)
    }

    fun handleSaveMealRequest(food: UiFoodEntry, slot: String) {
        if (!loggedIn) {
            pendingAction = UiPendingAction.SaveMeal(food, slot)
            showLoginGate = true
            return
        }
        commitMeal(food, slot)
    }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .background(SakuCanvasBg),
        containerColor = SakuCanvasBg,
        topBar = {
            if (!isFullScreenLaunch) {
                SakuTopAppBar(
                    onBellClick = {
                        notice = if (notice.isNotEmpty()) {
                            ""
                        } else {
                            "Semangat! Jangan lupa makan siang dan minum air, ya."
                        }
                    }
                )
            }
        },
        bottomBar = {
            if (!isFullScreenLaunch) {
                SakuBottomNavBar(
                    selectedTab = selectedTab,
                    onSelectTab = ::handleTabClick
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(SakuCanvasBg)
                .then(if (isFullScreenLaunch) Modifier else Modifier.padding(innerPadding))
        ) {
            if (!isFullScreenLaunch && notice.isNotEmpty()) {
                SakuNoticeBanner(
                    message = notice,
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 4.dp)
                )
            }

            SakuGiziNavHost(
                navController = navController,
                startDestination = startDestination,
                loggedIn = loggedIn,
                profile = profile,
                meals = meals,
                stock = stock,
                plans = plans,
                activePlannerHorizon = activePlannerHorizon,
                activeMealSlot = activeMealSlot,
                calculatorResult = calculatorResult,
                onSplashComplete = {
                    val nextDest: Any = if (!introDone) {
                        OnboardingDestination
                    } else if (loggedIn) {
                        HomeDestination
                    } else {
                        CalculatorDestination
                    }
                    navController.navigate(nextDest) {
                        popUpTo<SplashDestination> { inclusive = true }
                    }
                },
                onOnboardingComplete = {
                    introDone = true
                    val targetDest: Any = if (loggedIn) HomeDestination else CalculatorDestination
                    navController.navigate(targetDest) {
                        popUpTo(navController.graph.id) { inclusive = true }
                    }
                },
                onAuthBack = {
                    pendingAction = null
                    if (!navController.popBackStack()) {
                        navigateToRootTab(MainTab.Hitung)
                    }
                },
                onAuthComplete = { name, username, isRegister ->
                    loggedIn = true
                    val nextName = if (isRegister) name else profile.name.ifBlank { username }
                    profile = profile.copy(
                        name = nextName,
                        username = username.ifBlank { profile.username }
                    )
                    val action = pendingAction
                    pendingAction = null
                    when (action) {
                        is UiPendingAction.SaveMeal -> {
                            commitMeal(
                                food = action.food,
                                slot = action.slot,
                                customNotice = "Halo, $nextName! Makanan berhasil dicatat ke Beranda."
                            )
                        }
                        is UiPendingAction.OpenTab -> {
                            notice = "Selamat datang, $nextName!"
                            navigateToRootTab(action.tab)
                        }
                        null -> {
                            notice = "Selamat datang, $nextName!"
                            navigateToRootTab(MainTab.Beranda)
                        }
                    }
                },
                onShowNutritionResult = { result ->
                    calculatorResult = result
                },
                onSaveMealRequest = ::handleSaveMealRequest,
                onDeleteMeal = { meal ->
                    meals = meals.filterNot { it.id == meal.id }
                },
                onAddMealForSlot = { slot, date ->
                    activeMealSlot = slot
                    activeLogDate = date
                    notice = ""
                    navigateToRootTab(MainTab.Hitung)
                },
                onUpdateProfile = { updated -> profile = updated },
                onUpdateStock = { updated -> stock = updated },
                onUpdatePlans = { updated -> plans = updated },
                onPlannerHorizonChange = { activePlannerHorizon = it },
                onLogPlannedMeal = { food, slot, date ->
                    val stamped = food.copy(
                        date = date,
                        slot = slot,
                        amount = "${food.amount} · ${SakuUiCatalog.currentTimeHHmm()}"
                    )
                    meals = meals + stamped
                    notice = "Berhasil dicatat! Lihat di Beranda pada tanggal rencana."
                },
                onSetNotice = { notice = it },
                onReplayOnboarding = {
                    notice = ""
                    navController.navigate(OnboardingDestination) {
                        launchSingleTop = true
                    }
                },
                onLogout = {
                    loggedIn = false
                    notice = "Kamu kembali ke Mode Tamu. Data lokalmu tetap tersimpan di perangkat ini."
                    navigateToRootTab(MainTab.Hitung)
                },
                modifier = Modifier.weight(1f)
            )
        }
    }

    if (showLoginGate) {
        LoginGateBottomSheet(
            onDismiss = {
                showLoginGate = false
                pendingAction = null
            },
            onSelectAuth = { authMode ->
                showLoginGate = false
                navController.navigate(AuthDestination(authMode.name)) {
                    launchSingleTop = true
                }
            }
        )
    }
}

@Preview(showBackground = true, showSystemUi = true, name = "SakuGizi App — Beranda")
@Composable
private fun SakuGiziAppHomePreview() {
    SakuGiziTheme {
        SakuGiziApp(
            startDestination = HomeDestination,
            initialLoggedIn = true,
            initialIntroDone = true
        )
    }
}

@Preview(showBackground = true, showSystemUi = true, name = "SakuGizi App — Mode Tamu")
@Composable
private fun SakuGiziAppGuestPreview() {
    SakuGiziTheme {
        SakuGiziApp(
            startDestination = CalculatorDestination,
            initialLoggedIn = false,
            initialIntroDone = true
        )
    }
}
