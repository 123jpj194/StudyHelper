package com.qg.studuyhelper.ui.plans

import android.widget.Toast
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.qg.studuyhelper.data.model.StudyPlan
import com.qg.studuyhelper.utils.DateUtils
import com.qg.studuyhelper.viewmodel.StudyPlanViewModel
import java.text.SimpleDateFormat
import java.util.*
import java.util.Calendar

/**
 * 学习规划列表页面
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudyPlansScreen(
    onPlanClick: (Int) -> Unit,
    viewModel: StudyPlanViewModel = viewModel()
) {
    val context = LocalContext.current
    
    // 筛选状态
    var filterType by remember { mutableStateOf("全部") } // 全部、未完成、已完成
    var dateFilterType by remember { mutableStateOf("全部") } // 全部、按天、按月
    var selectedDate by remember { mutableStateOf<Long?>(null) }
    var showDatePicker by remember { mutableStateOf(false) }
    var datePickerMode by remember { mutableStateOf("day") } // day 或 month
    
    // 根据筛选条件获取数据
    val plans by when {
        dateFilterType == "按天" && selectedDate != null -> {
            val calendar = Calendar.getInstance().apply { timeInMillis = selectedDate!! }
            val startOfDay = calendar.apply {
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }.timeInMillis
            val endOfDay = calendar.apply {
                add(Calendar.DAY_OF_MONTH, 1)
            }.timeInMillis
            viewModel.getPlansByDay(startOfDay, endOfDay).collectAsState(initial = emptyList())
        }
        dateFilterType == "按月" && selectedDate != null -> {
            val calendar = Calendar.getInstance().apply { timeInMillis = selectedDate!! }
            val startOfMonth = calendar.apply {
                set(Calendar.DAY_OF_MONTH, 1)
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }.timeInMillis
            val endOfMonth = calendar.apply {
                add(Calendar.MONTH, 1)
            }.timeInMillis
            viewModel.getPlansByMonth(startOfMonth, endOfMonth).collectAsState(initial = emptyList())
        }
        else -> viewModel.allPlans.collectAsState(initial = emptyList())
    }
    
    var selectedPlans by remember { mutableStateOf(setOf<Int>()) }
    var showAddDialog by remember { mutableStateOf(false) }
    
    val filteredPlans = when (filterType) {
        "未完成" -> plans.filter { !it.isCompleted }
        "已完成" -> plans.filter { it.isCompleted }
        else -> plans
    }
    
    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFF5F5F5))
        ) {
            // 顶部栏
            TopAppBar(
                title = {
                    Text(
                        text = "技能规划",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF2196F3)
                    )
                },
                actions = {
                    if (selectedPlans.isNotEmpty()) {
                        IconButton(onClick = {
                            viewModel.deletePlansByIds(selectedPlans.toList()) { success ->
                                if (success) {
                                    Toast.makeText(context, "删除成功", Toast.LENGTH_SHORT).show()
                                    selectedPlans = emptySet()
                                } else {
                                    Toast.makeText(context, "删除失败", Toast.LENGTH_SHORT).show()
                                }
                            }
                        }) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "删除",
                                tint = Color.Red
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.White
                )
            )
            
            // 筛选器
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                // 日期筛选
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("全部", "按天", "按月").forEach { type ->
                        FilterChip(
                            selected = dateFilterType == type,
                            onClick = {
                                dateFilterType = type
                                if (type != "全部") {
                                    datePickerMode = if (type == "按天") "day" else "month"
                                    showDatePicker = true
                                } else {
                                    selectedDate = null
                                }
                            },
                            label = { Text(type) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = Color(0xFF2196F3)
                            )
                        )
                    }
                    
                    // 显示当前选择的日期
                    if (selectedDate != null) {
                        val dateFormat = if (datePickerMode == "day") "yyyy-MM-dd" else "yyyy-MM"
                        Text(
                            text = DateUtils.formatDateTime(selectedDate!!, dateFormat),
                            fontSize = 14.sp,
                            color = Color(0xFF2196F3),
                            modifier = Modifier.padding(start = 8.dp)
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(8.dp))
                
                // 状态筛选
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("全部", "未完成", "已完成").forEach { type ->
                        FilterChip(
                            selected = filterType == type,
                            onClick = { filterType = type },
                            label = { Text(type) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = Color(0xFF2196F3)
                            )
                        )
                    }
                }
            }
            
            // 规划列表
            if (filteredPlans.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "暂无规划，点击右下角添加",
                        fontSize = 16.sp,
                        color = Color.Gray
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(filteredPlans) { plan ->
                        PlanItem(
                            plan = plan,
                            isSelected = selectedPlans.contains(plan.id),
                            onClick = {
                                if (selectedPlans.isNotEmpty()) {
                                    selectedPlans = if (selectedPlans.contains(plan.id)) {
                                        selectedPlans - plan.id
                                    } else {
                                        selectedPlans + plan.id
                                    }
                                } else {
                                    onPlanClick(plan.id)
                                }
                            },
                            onLongClick = {
                                selectedPlans = setOf(plan.id)
                            }
                        )
                    }
                }
            }
        }
        
        // 添加按钮
        FloatingActionButton(
            onClick = { showAddDialog = true },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp),
            containerColor = Color(0xFF2196F3)
        ) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = "添加规划",
                tint = Color.White
            )
        }
    }
    
    // 添加规划对话框
    if (showAddDialog) {
        AddPlanDialog(
            onDismiss = { showAddDialog = false },
            onSave = { title, content, startTime, duration ->
                val plan = StudyPlan(
                    title = title,
                    content = content,
                    startTime = startTime,
                    duration = duration
                )
                viewModel.insertPlan(plan) { success ->
                    if (success) {
                        Toast.makeText(context, "添加成功", Toast.LENGTH_SHORT).show()
                        showAddDialog = false
                    } else {
                        Toast.makeText(context, "添加失败", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        )
    }
    
    // 日期选择对话框
    if (showDatePicker) {
        DatePickerDialog(
            initialDate = selectedDate ?: System.currentTimeMillis(),
            mode = datePickerMode,
            onDismiss = { showDatePicker = false },
            onDateSelected = { date ->
                selectedDate = date
                showDatePicker = false
            }
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun PlanItem(
    plan: StudyPlan,
    isSelected: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit
) {
    // 计算计划状态
    val currentTime = System.currentTimeMillis()
    val endTime = Calendar.getInstance().apply {
        timeInMillis = plan.startTime
        add(Calendar.MINUTE, plan.duration)
    }.timeInMillis
    
    val statusText: String
    val statusColor: Color
    
    if (plan.isCompleted) {
        statusText = "✅ 已完成"
        statusColor = Color(0xFF4CAF50)
    } else if (currentTime < plan.startTime) {
        statusText = "⏰ 未开始"
        statusColor = Color(0xFFFF9800)
    } else if (currentTime >= endTime) {
        statusText = "⚠️ 已超时"
        statusColor = Color.Red
    } else {
        statusText = "🔥 进行中"
        statusColor = Color(0xFF2196F3)
    }
    
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick
            ),
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) Color(0xFFBBDEFB) else Color.White
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = plan.title,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF212121),
                    modifier = Modifier.weight(1f)
                )
                
                // 完成状态标签
                Surface(
                    color = statusColor,
                    shape = RoundedCornerShape(4.dp)
                ) {
                    Text(
                        text = statusText,
                        fontSize = 12.sp,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Text(
                text = "开始时间：${DateUtils.formatDateTime(plan.startTime, "yyyy-MM-dd HH:mm")}",
                fontSize = 14.sp,
                color = Color.Gray
            )
            
            Text(
                text = "持续时间：${plan.duration}分钟",
                fontSize = 14.sp,
                color = Color.Gray
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Text(
                text = plan.content.take(100) + if (plan.content.length > 100) "..." else "",
                fontSize = 14.sp,
                color = Color(0xFF757575),
                maxLines = 3
            )
        }
    }
}

/**
 * 日期选择对话框
 */
@Composable
fun DatePickerDialog(
    initialDate: Long,
    mode: String, // "day" 或 "month"
    onDismiss: () -> Unit,
    onDateSelected: (Long) -> Unit
) {
    val calendar = Calendar.getInstance().apply { timeInMillis = initialDate }
    var year by remember { mutableStateOf(calendar.get(Calendar.YEAR)) }
    var month by remember { mutableStateOf(calendar.get(Calendar.MONTH)) }
    var day by remember { mutableStateOf(calendar.get(Calendar.DAY_OF_MONTH)) }
    
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { 
            Text(if (mode == "day") "选择日期" else "选择月份") 
        },
        text = {
            Column {
                // 年份选择
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { year-- }) {
                        Text("◀", fontSize = 20.sp)
                    }
                    Text(
                        text = "$year 年",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    IconButton(onClick = { year++ }) {
                        Text("▶", fontSize = 20.sp)
                    }
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // 月份选择
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { 
                        if (month == 0) {
                            month = 11
                            year--
                        } else {
                            month--
                        }
                    }) {
                        Text("◀", fontSize = 20.sp)
                    }
                    Text(
                        text = "${month + 1} 月",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    IconButton(onClick = { 
                        if (month == 11) {
                            month = 0
                            year++
                        } else {
                            month++
                        }
                    }) {
                        Text("▶", fontSize = 20.sp)
                    }
                }
                
                // 日期选择（仅在天模式显示）
                if (mode == "day") {
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = { 
                            val maxDay = Calendar.getInstance().apply {
                                set(year, month, 1)
                            }.getActualMaximum(Calendar.DAY_OF_MONTH)
                            if (day == 1) {
                                day = maxDay
                                if (month == 0) {
                                    month = 11
                                    year--
                                } else {
                                    month--
                                }
                            } else {
                                day--
                            }
                        }) {
                            Text("◀", fontSize = 20.sp)
                        }
                        Text(
                            text = "$day 日",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                        IconButton(onClick = { 
                            val maxDay = Calendar.getInstance().apply {
                                set(year, month, 1)
                            }.getActualMaximum(Calendar.DAY_OF_MONTH)
                            if (day == maxDay) {
                                day = 1
                                if (month == 11) {
                                    month = 0
                                    year++
                                } else {
                                    month++
                                }
                            } else {
                                day++
                            }
                        }) {
                            Text("▶", fontSize = 20.sp)
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // 显示选中的日期
                val selectedCalendar = Calendar.getInstance().apply {
                    set(year, month, if (mode == "day") day else 1)
                }
                val dateFormat = if (mode == "day") "yyyy-MM-dd" else "yyyy-MM"
                Text(
                    text = "选中：${DateUtils.formatDateTime(selectedCalendar.timeInMillis, dateFormat)}",
                    fontSize = 14.sp,
                    color = Color(0xFF2196F3),
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val selectedCalendar = Calendar.getInstance().apply {
                        set(year, month, if (mode == "day") day else 1)
                        set(Calendar.HOUR_OF_DAY, 0)
                        set(Calendar.MINUTE, 0)
                        set(Calendar.SECOND, 0)
                        set(Calendar.MILLISECOND, 0)
                    }
                    onDateSelected(selectedCalendar.timeInMillis)
                }
            ) {
                Text("确定")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("取消")
            }
        }
    )
}
