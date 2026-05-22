package com.example.navigation

sealed class Screen(val route: String) {
    object Login : Screen("login")
    object Register : Screen("register")
    object Dashboard : Screen("dashboard")
    object AddEditJob : Screen("add_edit_job?jobId={jobId}") {
        fun createRoute(jobId: String?): String {
            return if (jobId != null) "add_edit_job?jobId=$jobId" else "add_edit_job?jobId="
        }
    }
    object JobDetail : Screen("job_detail/{jobId}") {
        fun createRoute(jobId: String): String {
            return "job_detail/$jobId"
        }
    }
    object TodoList : Screen("todo_list")
    object Gallery : Screen("gallery")
    object Report : Screen("report")
    object PdfPreview : Screen("pdf_preview")
    object Profile : Screen("profile")
}
