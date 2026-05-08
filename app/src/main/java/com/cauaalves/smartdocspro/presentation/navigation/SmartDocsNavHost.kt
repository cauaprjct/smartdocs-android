package com.cauaalves.smartdocspro.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.cauaalves.smartdocspro.presentation.detail.DocumentDetailScreen
import com.cauaalves.smartdocspro.presentation.home.HomeScreen
import com.cauaalves.smartdocspro.presentation.scan.ScanPreviewScreen
import com.cauaalves.smartdocspro.presentation.scan.ScanResultScreen
import com.cauaalves.smartdocspro.presentation.scan.ScanScreen

object Routes {
    const val HOME = "home"
    const val DOCUMENT_DETAIL = "document/{documentId}"
    fun documentDetail(documentId: String) = "document/$documentId"
    const val SCAN = "scan"
    const val SCAN_PREVIEW = "scan_preview"
    const val SCAN_RESULT = "scan_result"
}

@Composable
fun SmartDocsNavHost(
    navController: NavHostController = rememberNavController()
) {
    NavHost(navController = navController, startDestination = Routes.HOME) {
        composable(Routes.HOME) {
            HomeScreen(
                onDocumentClick = { documentId ->
                    navController.navigate(Routes.documentDetail(documentId))
                },
                onScanClick = {
                    navController.navigate(Routes.SCAN)
                }
            )
        }
        composable(
            Routes.DOCUMENT_DETAIL,
            arguments = listOf(navArgument("documentId") { type = NavType.StringType })
        ) { backStackEntry ->
            val documentId = backStackEntry.arguments?.getString("documentId") ?: ""
            DocumentDetailScreen(
                documentId = documentId,
                onBackClick = { navController.popBackStack() }
            )
        }
        composable(Routes.SCAN) {
            ScanScreen(
                onTypeSelected = { navController.navigate(Routes.SCAN_PREVIEW) },
                onBackClick = { navController.popBackStack() }
            )
        }
        composable(Routes.SCAN_PREVIEW) {
            ScanPreviewScreen(
                onConfirm = { navController.navigate(Routes.SCAN_RESULT) },
                onBackClick = { navController.popBackStack() }
            )
        }
        composable(Routes.SCAN_RESULT) {
            ScanResultScreen(
                onSave = {
                    navController.navigate(Routes.HOME) {
                        popUpTo(Routes.HOME) { inclusive = true }
                    }
                },
                onBackClick = { navController.popBackStack() }
            )
        }
    }
}
