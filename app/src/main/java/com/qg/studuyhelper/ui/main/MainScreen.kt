package com.qg.studuyhelper.ui.main

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.qg.studuyhelper.ui.notes.NotesScreen
import com.qg.studuyhelper.ui.plans.StudyPlansScreen
import com.qg.studuyhelper.ui.weather.WeatherScreen
import kotlinx.coroutines.launch

/**
 * 主界面（包含三个Tab页面，支持滑动切换）
 */
@OptIn(ExperimentalFoundationApi::class)//开启实验性API，用于使用 HorizontalPager
@Composable
fun MainScreen(
    onLogout: () -> Unit,
    onNoteClick: (Int) -> Unit = {},
    onPlanClick: (Int) -> Unit = {},
    initialPage: Int = 0//初始页面索引
) {
    val pagerState = rememberPagerState(pageCount = { 3 }, initialPage = initialPage)
    val coroutineScope = rememberCoroutineScope()
    
    val tabs = listOf(
        TabItem("天气", Icons.Default.WbSunny),
        TabItem("心得", Icons.Default.EditNote),
        TabItem("规划", Icons.Default.DateRange)
    )
    
    Scaffold(
        bottomBar = {
            NavigationBar(
                containerColor = Color.White,
                contentColor = Color(0xFF2196F3)
            ) {
                tabs.forEachIndexed { index, tab ->
                    NavigationBarItem(
                        icon = { Icon(tab.icon, contentDescription = tab.title) },
                        label = { Text(tab.title) },
                        selected = pagerState.currentPage == index,
                        onClick = {
                            // 点击导航栏时平滑滚动到对应页面
                            coroutineScope.launch {
                                pagerState.animateScrollToPage(index)
                            }
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Color(0xFF2196F3),
                            selectedTextColor = Color(0xFF2196F3),
                            unselectedIconColor = Color.Gray,
                            unselectedTextColor = Color.Gray,
                            indicatorColor = Color(0xFFE3F2FD)
                        )
                    )
                }
            }
        }
    ) { paddingValues ->
        // 使用 HorizontalPager 实现滑动切换
       //这是实验性API，建议在生产环境中使用时谨慎
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.padding(paddingValues)
        ) { page ->
            when (page) {
                0 -> WeatherScreen()
                1 -> NotesScreen(onNoteClick = onNoteClick)
                2 -> StudyPlansScreen(onPlanClick = onPlanClick)
            }
        }
    }
}

data class TabItem(val title: String, val icon: ImageVector)
