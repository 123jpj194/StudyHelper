package com.qg.studuyhelper.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * 技能规划实体类
 */
@Entity(tableName = "study_plans")
data class StudyPlan(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val title: String,
    val content: String,
    val startTime: Long, // 开始时间戳
    val duration: Int, // 持续时间（分钟）
    val isCompleted: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)
