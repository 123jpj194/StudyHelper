package com.qg.studuyhelper.data.network

import retrofit2.http.GET
import retrofit2.http.Query

/**
 * 天气API接口 - Open-Meteo (免费开源，支持实时+预报)
 * API文档：https://open-meteo.com/
 */
interface WeatherApiService {
    
    @GET("v1/forecast")//接口路径，访问接口获取天气数据
    suspend fun getWeather(
        @Query("latitude") latitude: Double,
        @Query("longitude") longitude: Double,
        @Query("current") current: String =
"temperature_2m,relative_humidity_2m,apparent_temperature,weather_code,wind_speed_10m,wind_direction_10m,pressure_msl,cloud_cover",
        @Query("daily") daily: String =
"weather_code,temperature_2m_max,temperature_2m_min,precipitation_sum,wind_speed_10m_max",
        @Query("forecast_days") forecastDays: Int = 7
    ): retrofit2.Response<WeatherResponse>
}
