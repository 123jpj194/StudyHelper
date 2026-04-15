package com.qg.studuyhelper.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * 心得笔记实体类
 */
@Entity//标记类为数据库实体，指定表名
(tableName = "notes")
data class Note(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val title: String,
    val content: String,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)
