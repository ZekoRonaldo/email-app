package com.emailapp.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.emailapp.feature.inbox.ui.InboxScreen
import com.emailapp.feature.thread.ui.ThreadScreen
import com.emailapp.feature.compose.ui.ComposeScreen
import com.emailapp.feature.search.ui.SearchScreen
import com.emailapp.feature.cleaning.ui.CleaningScreen
import com.emailapp.feature.settings.ui.SettingsScreen
import com.emailapp.feature.account.ui.AccountScreen

@Composable
fun AppNavHost() {
    val navController = rememberNavController()
    val startDestination = "inbox"

    NavHost(navController, startDestination) {
        composable("inbox") {
            InboxScreen(
                onThreadClick = { thread ->
                    navController.navigate("thread/${thread.id}")
                },
                onComposeClick = {
                    navController.navigate("compose")
                },
                onSearchClick = {
                    navController.navigate("search")
                },
                onSettingsClick = {
                    navController.navigate("settings")
                },
                onAccountClick = { account ->
                    // Show account details
                },
                onFolderClick = { folder ->
                    // Filter by folder
                },
                onSortClick = {
                    // Show sort options
                }
            )
        }

        composable(
            route = "thread/{threadId}",
            arguments = listOf(androidx.navigation.navArgument("threadId") { type = androidx.navigation.NavType.StringType })
        ) { backStackEntry ->
            val threadId = backStackEntry.getString() ?: ""
            ThreadScreen(
                threadId = threadId,
                onBackClick = { navController.popBackStack() },
                onReplyClick = { message ->
                    navController.navigate("compose?replyTo=${message.id}")
                },
                onReplyAllClick = { message ->
                    navController.navigate("compose?replyAllTo=${message.id}")
                },
                onForwardClick = { message ->
                    navController.navigate("compose?forward=${message.id}")
                },
                onAttachmentClick = { attachment ->
                    // Handle attachment click
                }
            )
        }

        composable("compose") {
            ComposeScreen(
                onBackClick = { navController.popBackStack() },
                onSendClick = { navController.popBackStack() },
                onAttachClick = { /* Handle attachment */ },
                onScheduleClick = { /* Handle schedule */ },
                onSaveDraftClick = { /* Handle save draft */ },
                onDiscardClick = { navController.popBackStack() }
            )
        }

        composable("search") {
            SearchScreen(
                onBackClick = { navController.popBackStack() },
                onResultClick = { message ->
                    navController.navigate("thread/${message.threadId}")
                },
                onFilterClick = { /* Show filter bottom sheet */ }
            )
        }

        composable("cleaning") {
            CleaningScreen(
                onBackClick = { navController.popBackStack() },
                onGroupClick = { groupId ->
                    // Show group details
                },
                onActionClick = { groupId, action ->
                    // Handle cleaning action
                }
            )
        }

        composable("settings") {
            SettingsScreen(
                onBackClick = { navController.popBackStack() },
                onAccountClick = { account ->
                    navController.navigate("account/${account.id}")
                }
            )
        }

        composable(
            route = "account/{accountId}",
            arguments = listOf(androidx.navigation.navArgument("accountId") { type = androidx.navigation.NavType.StringType })
        ) { backStackEntry ->
            val accountId = backStackEntry.getString() ?: ""
            AccountScreen(
                accountId = accountId,
                onBackClick = { navController.popBackStack() }
            )
        }
    }
}