package com.edric.sakugizi.navigation

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import com.edric.sakugizi.ui.components.AuthMode
import com.edric.sakugizi.ui.components.UiFoodEntry
import com.edric.sakugizi.ui.components.UiNutritionItem
import com.edric.sakugizi.ui.components.UiPlannedMeal
import com.edric.sakugizi.ui.components.UiStockItem
import com.edric.sakugizi.ui.components.UiUserProfile
import com.edric.sakugizi.ui.views.ActivityTdeeView
import com.edric.sakugizi.ui.views.AddFridgeItemView
import com.edric.sakugizi.ui.views.AuthView
import com.edric.sakugizi.ui.views.BodyBmrView
import com.edric.sakugizi.ui.views.BudgetSettingsView
import com.edric.sakugizi.ui.views.CalculatorView
import com.edric.sakugizi.ui.views.EditAccountView
import com.edric.sakugizi.ui.views.FridgeView
import com.edric.sakugizi.ui.views.GoalTargetView
import com.edric.sakugizi.ui.views.HomeTrackerView
import com.edric.sakugizi.ui.views.NutritionResultView
import com.edric.sakugizi.ui.views.OnboardingView
import com.edric.sakugizi.ui.views.PlannerSetupView
import com.edric.sakugizi.ui.views.PlannerView
import com.edric.sakugizi.ui.views.ProfileHubView
import com.edric.sakugizi.ui.views.SplashView

@Composable
fun SakuGiziNavHost(
    navController: NavHostController,
    startDestination: Any = SplashDestination,
    loggedIn: Boolean,
    profile: UiUserProfile,
    meals: List<UiFoodEntry>,
    stock: List<UiStockItem>,
    plans: List<UiPlannedMeal>,
    activePlannerHorizon: String,
    activeMealSlot: String,
    calculatorResult: UiNutritionItem?,
    onSplashComplete: () -> Unit,
    onOnboardingComplete: () -> Unit,
    onAuthBack: () -> Unit,
    onAuthComplete: (name: String, username: String, isRegister: Boolean) -> Unit,
    onShowNutritionResult: (UiNutritionItem) -> Unit,
    onSaveMealRequest: (UiFoodEntry, String) -> Unit,
    onDeleteMeal: (UiFoodEntry) -> Unit,
    onAddMealForSlot: (slot: String, date: String) -> Unit,
    onUpdateProfile: (UiUserProfile) -> Unit,
    onUpdateStock: (List<UiStockItem>) -> Unit,
    onUpdatePlans: (List<UiPlannedMeal>) -> Unit,
    onPlannerHorizonChange: (String) -> Unit,
    onLogPlannedMeal: (UiFoodEntry, String, String) -> Unit,
    onSetNotice: (String) -> Unit,
    onReplayOnboarding: () -> Unit,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier,
        enterTransition = { EnterTransition.None },
        exitTransition = { ExitTransition.None },
        popEnterTransition = { EnterTransition.None },
        popExitTransition = { ExitTransition.None }
    ) {
        composable<SplashDestination> {
            SplashView(onFinished = onSplashComplete)
        }

        composable<OnboardingDestination> {
            OnboardingView(onComplete = onOnboardingComplete)
        }

        composable<AuthDestination> { entry ->
            val route = entry.toRoute<AuthDestination>()
            val mode = if (route.mode == AuthMode.Daftar.name) AuthMode.Daftar else AuthMode.Masuk
            AuthView(
                mode = mode,
                onModeChange = { nextMode ->
                    navController.navigate(AuthDestination(nextMode.name)) {
                        popUpTo<AuthDestination> { inclusive = true }
                        launchSingleTop = true
                    }
                },
                onBack = onAuthBack,
                onComplete = onAuthComplete
            )
        }

        composable<HomeDestination> {
            HomeTrackerView(
                meals = meals,
                profile = profile,
                onDeleteMeal = onDeleteMeal,
                onAddMealForSlot = onAddMealForSlot,
                onOpenBudget = { navController.navigate(BudgetSettingsDestination) },
                onOpenTarget = { navController.navigate(GoalTargetDestination) }
            )
        }

        composable<CalculatorDestination> {
            CalculatorView(
                loggedIn = loggedIn,
                onShowResult = { item ->
                    onShowNutritionResult(item)
                    navController.navigate(NutritionResultDestination)
                }
            )
        }

        composable<NutritionResultDestination> {
            calculatorResult?.let { result ->
                NutritionResultView(
                    result = result,
                    initialSlot = activeMealSlot,
                    onBack = { navController.popBackStack() },
                    onSave = onSaveMealRequest,
                    onCalculateAgain = { navController.popBackStack() }
                )
            }
        }

        composable<PlannerDestination> {
            PlannerView(
                plans = plans,
                stock = stock,
                profile = profile,
                activeHorizon = activePlannerHorizon,
                onHorizonChange = onPlannerHorizonChange,
                onOpenSetup = { navController.navigate(PlannerSetupDestination) },
                onUpdatePlans = onUpdatePlans,
                onUpdateStock = onUpdateStock,
                onLogPlannedMeal = onLogPlannedMeal
            )
        }

        composable<PlannerSetupDestination> {
            PlannerSetupView(
                stock = stock,
                profile = profile,
                initialHorizon = activePlannerHorizon,
                onBack = { navController.popBackStack() },
                onOpenTarget = { navController.navigate(GoalTargetDestination) },
                onOpenBudget = { navController.navigate(BudgetSettingsDestination) },
                onGeneratePlan = { horizon, generated ->
                    onPlannerHorizonChange(horizon)
                    onUpdatePlans(generated)
                    onSetNotice("Rencana siap! Cek porsinya dan sesuaikan dengan kebutuhanmu, ya.")
                    navController.popBackStack()
                }
            )
        }

        composable<FridgeDestination> {
            FridgeView(
                stock = stock,
                onUpdateStock = onUpdateStock,
                onOpenAdd = { navController.navigate(AddFridgeItemDestination) }
            )
        }

        composable<AddFridgeItemDestination> {
            AddFridgeItemView(
                stock = stock,
                onBack = { navController.popBackStack() },
                onSaved = { updatedStock, message ->
                    onUpdateStock(updatedStock)
                    onSetNotice(message)
                    navController.popBackStack()
                }
            )
        }

        composable<ProfileHubDestination> {
            ProfileHubView(
                profile = profile,
                onOpenBudget = { navController.navigate(BudgetSettingsDestination) },
                onOpenBody = { navController.navigate(BodyBmrDestination) },
                onOpenActivity = { navController.navigate(ActivityTdeeDestination) },
                onOpenTarget = { navController.navigate(GoalTargetDestination) },
                onOpenAccount = { navController.navigate(EditAccountDestination) },
                onReplayOnboarding = onReplayOnboarding,
                onLogout = onLogout
            )
        }

        composable<BudgetSettingsDestination> {
            BudgetSettingsView(
                profile = profile,
                onBack = { navController.popBackStack() },
                onUpdateProfile = onUpdateProfile
            )
        }

        composable<BodyBmrDestination> {
            BodyBmrView(
                profile = profile,
                onBack = { navController.popBackStack() },
                onUpdateProfile = onUpdateProfile,
                onNextActivity = { navController.navigate(ActivityTdeeDestination) }
            )
        }

        composable<ActivityTdeeDestination> {
            ActivityTdeeView(
                profile = profile,
                onBack = { navController.popBackStack() },
                onUpdateProfile = onUpdateProfile,
                onOpenBody = { navController.navigate(BodyBmrDestination) },
                onNextTarget = { navController.navigate(GoalTargetDestination) }
            )
        }

        composable<GoalTargetDestination> {
            GoalTargetView(
                profile = profile,
                onBack = { navController.popBackStack() },
                onUpdateProfile = onUpdateProfile,
                onOpenBody = { navController.navigate(BodyBmrDestination) }
            )
        }

        composable<EditAccountDestination> {
            EditAccountView(
                profile = profile,
                onBack = { navController.popBackStack() },
                onUpdateProfile = onUpdateProfile
            )
        }
    }
}
