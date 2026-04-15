package com.qg.studuyhelper

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.*
import com.qg.studuyhelper.ui.auth.LoginScreen
import com.qg.studuyhelper.ui.auth.RegisterScreen
import com.qg.studuyhelper.ui.main.MainScreen
import com.qg.studuyhelper.ui.theme.StuduyHelperTheme

/**
 * 主Activity - 应用入口
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        try {
            Log.d("MainActivity", "Application starting...")
            enableEdgeToEdge()
            setContent {
                StuduyHelperTheme {
                    AppNavigation()
                }
            }
            Log.d("MainActivity", "Application started successfully")
        } catch (e: Exception) {
            Log.e("MainActivity", "Error in onCreate: ${e.message}", e)
            e.printStackTrace()
            throw e
        }
    }
}

/**
 * 应用导航管理
 */
@Composable//标记函数为可组合函数，用于构建 UI
fun AppNavigation() {
    var isLoggedIn by remember { mutableStateOf(false) }
    var showRegister by remember { mutableStateOf(false) }
    
    // 详情页导航状态
    var selectedNoteId by remember { mutableStateOf<Int?>(null) }
    var selectedPlanId by remember { mutableStateOf<Int?>(null) }
    var currentTab by remember { mutableStateOf(0) }//新增记录当前Tab
    
    when {
        !isLoggedIn && !showRegister -> {
            // 登录页面
            LoginScreen(
                onLoginSuccess = { isLoggedIn = true },
                onNavigateToRegister = { showRegister = true }
            )
        }
        !isLoggedIn && showRegister -> {
            // 注册页面
            RegisterScreen(
                onNavigateToLogin = { showRegister = false }
            )
        }
        isLoggedIn -> {
            // 检查是否要显示详情页
            when {
                selectedNoteId != null -> {
                    // 笔记详情页
                    com.qg.studuyhelper.ui.notes.NoteDetailScreen(
                        noteId = selectedNoteId!!,
                        onBack = { selectedNoteId = null }
                    )
                }
                selectedPlanId != null -> {
                    // 规划详情页
                    com.qg.studuyhelper.ui.plans.PlanDetailScreen(
                        planId = selectedPlanId!!,
                        onBack = { selectedPlanId = null }
                    )
                }
                else -> {
                    // 主界面
                    MainScreen(
                        onLogout = { isLoggedIn = false },
                        onNoteClick = { noteId ->
                            currentTab=1//记录当前在心得页
                            selectedNoteId = noteId },
                        onPlanClick = { planId ->
                            currentTab=2//记录当前在规划页
                            selectedPlanId = planId },
                        initialPage = currentTab // Initial page index
                    )
                }
            }
        }
    }
}