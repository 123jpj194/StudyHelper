package com.qg.studuyhelper.ui.auth

import android.content.Context
import android.content.SharedPreferences
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import com.qg.studuyhelper.viewmodel.UserViewModel

/**
 * 登录页面
 */
@Composable//标记函数为可组合函数，用于构建 UI
fun LoginScreen(
    onLoginSuccess: () -> Unit,//登录成功回调
    onNavigateToRegister: () -> Unit,//注册页面回调
    viewModel: UserViewModel = viewModel()//用户视图模型
) {
    val context = LocalContext.current
    var username by remember { mutableStateOf("") }//用户名状态（委托remember保持状态）
    var password by remember { mutableStateOf("") }//密码状态
    var rememberPassword by remember { mutableStateOf(false) }//记住密码状态
    val sharedPreferences = context.getSharedPreferences("login_prefs", Context.MODE_PRIVATE)
    //创建SharedPreferences，用于存储登录信息
    
    // 读取保存的账号密码
    LaunchedEffect(Unit) {
        val savedUsername = sharedPreferences.getString("username", "")
        val savedPassword = sharedPreferences.getString("password", "")
        if (!savedUsername.isNullOrEmpty() && !savedPassword.isNullOrEmpty()) {
            username = savedUsername
            password = savedPassword
            rememberPassword = true
        }
    }
    
    // 观察登录结果
    viewModel.loginResult.observeAsState().value?.let { result ->
        when (result) {
            is UserViewModel.LoginResult.Success -> {
                // 保存账号密码
                if (rememberPassword) {
                    sharedPreferences.edit().apply {
                        putString("username", username)
                        putString("password", password)
                        apply()
                    }
                } else {
                    sharedPreferences.edit().clear().apply()
                }
                
                Toast.makeText(context, "登录成功", Toast.LENGTH_SHORT).show()
                onLoginSuccess()
            }
            is UserViewModel.LoginResult.Error -> {
                Toast.makeText(context, result.message, Toast.LENGTH_SHORT).show()
            }
            is UserViewModel.LoginResult.Loading -> {
                // 显示加载中
            }
        }
    }
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF5F5F5))
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // 标题
        Text(
            text = "学习助手",
            fontSize = 32.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF2196F3),
            modifier = Modifier.padding(bottom = 8.dp)
        )
        
        Text(
            text = "让学习更高效",
            fontSize = 16.sp,
            color = Color.Gray,
            modifier = Modifier.padding(bottom = 48.dp)
        )
        
        // 用户名输入框
        OutlinedTextField(
            value = username,
            onValueChange = { username = it },
            label = { Text("用户名") },
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            shape = RoundedCornerShape(8.dp),
            singleLine = true
        )
        
        // 密码输入框
        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("密码") },
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp),
            shape = RoundedCornerShape(8.dp),
            visualTransformation = PasswordVisualTransformation(),
            singleLine = true
        )
        
        // 记住密码
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 24.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = rememberPassword,
                onCheckedChange = { rememberPassword = it }
            )
            Text(
                text = "记住密码",
                fontSize = 14.sp,
                color = Color.Gray
            )
        }
        
        // 登录按钮
        Button(
            onClick = {
                if (username.isBlank()) {
                    Toast.makeText(context, "用户名不能为空", Toast.LENGTH_SHORT).show()
                    return@Button
                }
                if (password.isBlank()) {
                    Toast.makeText(context, "密码不能为空", Toast.LENGTH_SHORT).show()
                    return@Button
                }
                viewModel.login(username, password)
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            shape = RoundedCornerShape(8.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF2196F3)
            )
        ) {
            Text(
                text = "登录",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // 注册链接
        Text(
            text = "还没有账号？立即注册",
            fontSize = 14.sp,
            color = Color(0xFF2196F3),
            modifier = Modifier.clickable { onNavigateToRegister() }
        )
    }
}
