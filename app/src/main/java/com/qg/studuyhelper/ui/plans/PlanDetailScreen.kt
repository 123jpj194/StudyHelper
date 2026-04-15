package com.qg.studuyhelper.ui.plans

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Edit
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
import kotlinx.coroutines.delay
import com.qg.studuyhelper.data.model.StudyPlan
import com.qg.studuyhelper.utils.DateUtils
import com.qg.studuyhelper.viewmodel.StudyPlanViewModel
import java.util.Calendar
/**
 * 学习规划详情页面
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlanDetailScreen(
    planId: Int,
    onBack: () -> Unit,
    viewModel: StudyPlanViewModel = viewModel()
) {
    val context = LocalContext.current
    var plan by remember { mutableStateOf<StudyPlan?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    var showEditDialog by remember { mutableStateOf(false) }
    
    // ✅ 拦截系统返回按钮/手势，调用 onBack 回调
    BackHandler(enabled = true) {
        onBack()
    }
    
    // 加载规划
    LaunchedEffect(planId) {
        plan = viewModel.getPlanById(planId)
        isLoading = false
    }
    
    if (isLoading) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator()
        }
        return
    }
    
    if (plan == null) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Text("规划不存在")
        }
        return
    }
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF5F5F5))
    ) {
        // 顶部栏
        TopAppBar(
            title = { Text("规划详情") },
            navigationIcon = {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = "返回"
                    )
                }
            },
            actions = {
                IconButton(onClick = { showEditDialog = true }) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "编辑"
                    )
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = Color.White
            )
        )
        
        // 规划内容
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White),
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
                            text = plan!!.title,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF212121),
                            modifier = Modifier.weight(1f)
                        )
                        
                        // 完成状态切换
                        FilterChip(
                            selected = plan!!.isCompleted,
                            onClick = {
                                val updatedPlan = plan!!.copy(isCompleted = !plan!!.isCompleted)
                                viewModel.updatePlan(updatedPlan) { success ->
                                    if (success) {
                                        plan = updatedPlan
                                    }
                                }
                            },
                            label = { Text(if (plan!!.isCompleted) "已完成" else "标记完成") }
                        )
                    }
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    Divider()
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    // 时间信息
                    InfoRow("开始时间", DateUtils.formatDateTime(plan!!.startTime, "yyyy-MM-dd HH:mm"))
                    InfoRow("持续时间", "${plan!!.duration}分钟")
                    
                    val endCalendar = Calendar.getInstance().apply {
                        timeInMillis = plan!!.startTime
                        add(Calendar.MINUTE, plan!!.duration)
                    }
                    InfoRow("结束时间", DateUtils.formatDateTime(endCalendar.timeInMillis, "yyyy-MM-dd HH:mm"))
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    Divider()
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    // 规划详情
                    Text(
                        text = "学习规划详情",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF212121)
                    )
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    Text(
                        text = plan!!.content,
                        fontSize = 16.sp,
                        color = Color(0xFF424242),
                        lineHeight = 24.sp
                    )
                    
                    Spacer(modifier = Modifier.height(24.dp))
                    
                    Divider()
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    Text(
                        text = "创建时间：${DateUtils.formatDateTime(plan!!.createdAt, "yyyy-MM-dd HH:mm")}",
                        fontSize = 12.sp,
                        color = Color.Gray
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // 删除按钮
            Button(
                onClick = {
                    viewModel.deletePlan(plan!!) { success ->
                        if (success) {
                            Toast.makeText(context, "删除成功", Toast.LENGTH_SHORT).show()
                            onBack()
                        } else {
                            Toast.makeText(context, "删除失败", Toast.LENGTH_SHORT).show()
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.Red
                )
            ) {
                Text("删除规划")
            }
        }
    }
    
    // 编辑对话框（简化版，实际应该使用完整的编辑表单）
    if (showEditDialog) {
        EditPlanDialog(
            plan = plan!!,
            onDismiss = { showEditDialog = false },
            onSave = { title, content, startTime, duration ->
                val updatedPlan = plan!!.copy(
                    title = title,
                    content = content,
                    startTime = startTime,
                    duration = duration
                )
                viewModel.updatePlan(updatedPlan) { success ->
                    if (success) {
                        Toast.makeText(context, "更新成功", Toast.LENGTH_SHORT).show()
                        showEditDialog = false
                        plan = updatedPlan
                    } else {
                        Toast.makeText(context, "更新失败", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        )
    }
}

@Composable
fun InfoRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            fontSize = 14.sp,
            color = Color.Gray
        )
        Text(
            text = value,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            color = Color(0xFF424242)
        )
    }
}

@Composable
fun EditPlanDialog(
    plan: StudyPlan,
    onDismiss: () -> Unit,
    onSave: (String, String, Long, Int) -> Unit
) {
    var title by remember { mutableStateOf(plan.title) }
    var content by remember { mutableStateOf(plan.content) }
    var duration by remember { mutableStateOf(plan.duration.toString()) }
    
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("编辑规划") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState())
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("技能名称") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                
                Spacer(modifier = Modifier.height(8.dp))
                
                OutlinedTextField(
                    value = content,
                    onValueChange = { content = it },
                    label = { Text("学习规划详情") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(150.dp),
                    maxLines = 8
                )
                
                Spacer(modifier = Modifier.height(8.dp))
                
                OutlinedTextField(
                    value = duration,
                    onValueChange = { duration = it },
                    label = { Text("持续时间（分钟）") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.isBlank()) {
                        return@Button
                    }
                    val durationInt = duration.toIntOrNull() ?: plan.duration
                    onSave(title, content, plan.startTime, durationInt)
                }
            ) {
                Text("保存")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("取消")
            }
        }
    )
}
