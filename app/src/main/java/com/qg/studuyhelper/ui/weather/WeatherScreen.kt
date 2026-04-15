package com.qg.studuyhelper.ui.weather

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.qg.studuyhelper.data.network.CurrentWeather
import com.qg.studuyhelper.data.network.DailyForecast
import com.qg.studuyhelper.data.network.RetrofitClient
import com.qg.studuyhelper.data.network.WeatherResponse
import com.qg.studuyhelper.utils.CityCoordinates
import kotlinx.coroutines.launch

/**
 * 天气页面
 */
@Composable//标记函数为可组合函数，用于构建 UI
fun WeatherScreen() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()//是jetpack compose提供的专用协程作用域，
    // 用于在Composable函数中启动协程。它确保了在组件重新构建时，协程不会被取消，也不会泄漏资源
    
    // 检查网络连接状态
    fun isNetworkAvailable(): Boolean {
        val connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val network = connectivityManager.activeNetwork ?: return false
        val capabilities = connectivityManager.getNetworkCapabilities(network) ?: return false
        return capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }
    
    var city by remember { mutableStateOf("广州") }
    var weatherData by remember { mutableStateOf<WeatherResponse?>(null) }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    // 获取天气数据
    fun fetchWeather(cityName: String) {
        // 防止空城市名
        if (cityName.isBlank()) {
            errorMessage = "请输入城市名"
            return
        }
        
        scope.launch {
            if (!isNetworkAvailable()) {
                errorMessage = "网络连接不可用"
                Toast.makeText(context, "无网络连接", Toast.LENGTH_LONG).show()
                return@launch
            }
            
            // 获取城市坐标（使用全国城市数据库）
            val coords = CityCoordinates.getCoordinates(cityName)
            if (coords == null) {
                errorMessage = "未找到城市：$cityName，请尝试其他城市名"
                Toast.makeText(context, errorMessage, Toast.LENGTH_LONG).show()
                return@launch
            }
            
            val (lat, lon) = coords
            
            isLoading = true
            errorMessage = null
            try {
                android.util.Log.d("WeatherScreen", "开始请求天气API: city=$cityName")
                val response = RetrofitClient.weatherApi.getWeather(
                    latitude = lat,
                    longitude = lon
                )
                
                android.util.Log.d("WeatherScreen", "API响应码: ${response.code()}")
                
                if (response.isSuccessful && response.body()?.current != null) {
                    weatherData = response.body()
                    android.util.Log.d("WeatherScreen", "天气数据加载成功")
                } else {
                    val errorBody = response.errorBody()?.string()
                    android.util.Log.e("WeatherScreen", "API请求失败: $errorBody")
                    errorMessage = "请求失败：${response.code()}"
                }
            } catch (e: Exception) {
                android.util.Log.e("WeatherScreen", "网络异常: ${e.message}", e)
                errorMessage = "网络错误：${e.message}"
            } finally {
                isLoading = false
            }
        }
    }


    // 首次加载
    LaunchedEffect(Unit) {
        if (city.isNotEmpty()) {
            fetchWeather(city)
        }
    }
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFE3F2FD))
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // 标题
        Text(
            text = "天气预报",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF1976D2),
            modifier = Modifier.padding(bottom = 24.dp)
        )
        
        // 城市输入框
        OutlinedTextField(
            value = city,
            onValueChange = { city = it },
            label = { Text("输入城市名") },
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            shape = RoundedCornerShape(8.dp),
            singleLine = true
        )
        
        // 查询按钮
        Button(
            onClick = {
                if (city.isBlank()) {
                    Toast.makeText(context, "请输入城市名", Toast.LENGTH_SHORT).show()
                    return@Button
                }
                fetchWeather(city)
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
                text = if (isLoading) "查询中..." else "查询天气",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
        }
        
        Spacer(modifier = Modifier.height(24.dp))
        
        // 显示天气信息
        if (isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.padding(32.dp),
                color = Color(0xFF2196F3)
            )
        } else if (weatherData?.current != null) {
            WeatherInfoCard(weatherData!!)
            
            // 显示天气预报
            weatherData?.daily?.let { daily ->
                Spacer(modifier = Modifier.height(24.dp))
                Text(
                    text = "未来7天预报",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1976D2),
                    modifier = Modifier.padding(bottom = 12.dp)
                )
                DailyForecastCard(daily)
            }
        } else if (errorMessage != null) {
            Text(
                text = errorMessage ?: "",
                color = Color.Red,
                fontSize = 14.sp,
                modifier = Modifier.padding(16.dp)
            )
        }
    }
}

/**
 * WMO 天气代码转文字描述
 */
fun getWeatherDescription(code: Int?): String {
    return when (code) {
        0 -> "晴"
        1, 2, 3 -> "多云"
        45, 48 -> "雾"
        51, 53, 55 -> "毛毛雨"
        61, 63, 65 -> "雨"
        71, 73, 75 -> "雪"
        80, 81, 82 -> "阵雨"
        95, 96, 99 -> "雷暴"
        else -> "未知"
    }
}

/**
 * WMO 天气代码转 Emoji 图标
 */
fun getWeatherEmoji(code: Int?): String {
    return when (code) {
        0 -> "☀️"
        1, 2, 3 -> "⛅"
        45, 48 -> "🌫️"
        51, 53, 55 -> "🌧️"
        61, 63, 65 -> "🌧️"
        71, 73, 75 -> "❄️"
        80, 81, 82 -> "🌦️"
        95, 96, 99 -> "⛈️"
        else -> "🌤️"
    }
}

@Composable
fun WeatherInfoCard(weather: WeatherResponse) {
    val current = weather.current
    
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            // 城市和更新时间
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "实时天气",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1976D2)
                )
                Text(
                    text = "更新：${current?.time?.substring(0, 16) ?: ""}",
                    fontSize = 12.sp,
                    color = Color.Gray
                )
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // 天气和温度
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = getWeatherDescription(current?.weatherCode),
                    fontSize = 20.sp,
                    color = Color(0xFF424242),
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = "${current?.temperature?.toInt() ?: "--"}°C",
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF2196F3)
                )
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Divider(color = Color.LightGray)
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // 详细信息
            WeatherDetailItem("体感温度", "${current?.feelsLike?.toInt() ?: "--"}°C")
            WeatherDetailItem("湿度", "${current?.humidity ?: "--"}%")
            WeatherDetailItem("风速", "${current?.windSpeed?.toInt() ?: "--"}km/h")
        }
    }
}

@Composable
fun WeatherDetailItem(label: String, value: String) {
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

/**
 * 每日预报卡片
 */
@Composable
fun DailyForecastCard(daily: DailyForecast) {
    val times = daily.time ?: emptyList()
    val codes = daily.weatherCode ?: emptyList()
    val maxTemps = daily.tempMax ?: emptyList()
    val minTemps = daily.tempMin ?: emptyList()
    
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
    ) {
        times.forEachIndexed { index, time ->
            if (index < 7) { // 只显示7天
                DailyForecastItem(
                    date = time,
                    weatherCode = codes.getOrNull(index),
                    tempMax = maxTemps.getOrNull(index),
                    tempMin = minTemps.getOrNull(index)
                )
            }
        }
    }
}

/**
 * 单日报预报项
 */
@Composable
fun DailyForecastItem(date: String, weatherCode: Int?, tempMax: Double?, tempMin: Double?) {
    fun formatTime(time: String): String {
        return if (time.length >= 10) {
            val parts = time.substring(0, 10).split("-")
            if (parts.size == 3) "${parts[1]}-${parts[2]}"
            else time.substring(0, 10)
        } else "--"
    }
    
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // 日期
        Text(
            text = formatTime(date),
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            color = Color(0xFF424242),
            modifier = Modifier.weight(1f)
        )
        
        // 天气图标
        Text(
            text = getWeatherEmoji(weatherCode),
            fontSize = 20.sp,
            modifier = Modifier.weight(1f)
        )
        
        // 温度范围
        Text(
            text = "${tempMax?.toInt() ?: "--"}° / ${tempMin?.toInt() ?: "--"}°",
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            color = Color(0xFF2196F3),
            modifier = Modifier.weight(1f)
        )
    }
    
    Divider(color = Color.LightGray.copy(alpha = 0.3f))
}
