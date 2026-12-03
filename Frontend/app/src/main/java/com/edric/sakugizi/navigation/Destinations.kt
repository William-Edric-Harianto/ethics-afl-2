package com.edric.sakugizi.navigation

import kotlinx.serialization.Serializable

// Launch & Onboarding Flow (S01–S04)
@Serializable data object SplashDestination
@Serializable data object OnboardingDestination

// Authentication (S11–S12)
@Serializable data class AuthDestination(val mode: String)

// Tab Beranda — Nutrition Tracker (S13–S14)
@Serializable data object HomeDestination

// Tab Hitung — Kalkulator Gizi (S05–S09)
@Serializable data object CalculatorDestination
@Serializable data object NutritionResultDestination

// Tab Rencana — Meal Planner (S15–S17)
@Serializable data object PlannerDestination
@Serializable data object PlannerSetupDestination

// Tab Kulkas — Fridge Inventory (S18–S21)
@Serializable data object FridgeDestination
@Serializable data object AddFridgeItemDestination

// Tab Profil — Profile & Settings Hub (S22–S28)
@Serializable data object ProfileHubDestination
@Serializable data object BudgetSettingsDestination
@Serializable data object BodyBmrDestination
@Serializable data object ActivityTdeeDestination
@Serializable data object GoalTargetDestination
@Serializable data object EditAccountDestination
