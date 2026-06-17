package com.madhusiri.navigation

sealed class Screen(val route: String) {
    object Splash       : Screen("splash")
    object Login        : Screen("login")
    object Register     : Screen("register")
    object Home         : Screen("home")
    object HiveMap      : Screen("hive_map")
    object AddHive      : Screen("add_hive")
    object EditHive     : Screen("edit_hive/{hiveId}") {
        fun createRoute(hiveId: String) = "edit_hive/$hiveId"
    }
    object HiveDetail   : Screen("hive_detail/{hiveId}") {
        fun createRoute(hiveId: String) = "hive_detail/$hiveId"
    }
    object SprayAlert   : Screen("spray_alert")
    object AlertHistory : Screen("alert_history")
    object HiveHealth   : Screen("hive_health")
    object AddHealthLog : Screen("add_health_log/{hiveId}") {
        fun createRoute(hiveId: String) = "add_health_log/$hiveId"
    }
    object BeeTips      : Screen("bee_tips")
    object Profile      : Screen("profile")
}
