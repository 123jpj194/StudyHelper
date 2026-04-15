package com.qg.studuyhelper.data.network

import com.google.gson.annotations.SerializedName

/**
 * Open-Meteo 天气响应数据类（支持实时+预报）
 */
data class WeatherResponse(
    @SerializedName("current") val current: CurrentWeather?,           // 当前天气数据
    @SerializedName("daily") val daily: DailyForecast?                 // 每日预报数据
)

/**
 * 当前天气数据
 */
data class CurrentWeather(
    @SerializedName("time") val time: String?,                        // 观测时间
    @SerializedName("temperature_2m") val temperature: Double?,       // 温度
    @SerializedName("relative_humidity_2m") val humidity: Int?,       // 相对湿度
    @SerializedName("apparent_temperature") val feelsLike: Double?,   // 体感温度
    @SerializedName("weather_code") val weatherCode: Int?,            // 天气状况代码
    @SerializedName("wind_speed_10m") val windSpeed: Double?,         // 风速
)

/**
 * 每日预报数据
 */
data class DailyForecast(
    @SerializedName("time") val time: List<String>?,                  // 日期列表
    @SerializedName("weather_code") val weatherCode: List<Int>?,      // 天气代码列表
    @SerializedName("temperature_2m_max") val tempMax: List<Double>?, // 最高温列表
    @SerializedName("temperature_2m_min") val tempMin: List<Double>?, // 最低温列表
    @SerializedName("precipitation_sum") val precipitation: List<Double>?, // 降水量列表
    @SerializedName("wind_speed_10m_max") val windSpeedMax: List<Double>? // 最大风速列表
)
