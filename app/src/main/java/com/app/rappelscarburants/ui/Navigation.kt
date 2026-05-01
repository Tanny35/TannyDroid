package com.app.rappelscarburants.ui

sealed class Screen(val route: String) {
    object Onboarding : Screen("onboarding")
    object Dashboard  : Screen("dashboard")
    object Rappels    : Screen("rappels")
    object AddTask    : Screen("add_task?taskId={taskId}") {
        fun createRoute(taskId: Long? = null) = if (taskId != null) "add_task?taskId=$taskId" else "add_task"
    }
    object TaskDetail : Screen("task_detail/{taskId}") {
        fun createRoute(taskId: Long) = "task_detail/$taskId"
    }
    object Carburants : Screen("carburants")
    object Badges     : Screen("badges")
}
