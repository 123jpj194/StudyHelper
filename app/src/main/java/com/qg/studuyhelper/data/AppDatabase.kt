package com.qg.studuyhelper.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.qg.studuyhelper.data.dao.NoteDao
import com.qg.studuyhelper.data.dao.StudyPlanDao
import com.qg.studuyhelper.data.dao.UserDao
import com.qg.studuyhelper.data.model.Note
import com.qg.studuyhelper.data.model.StudyPlan
import com.qg.studuyhelper.data.model.User

/**
 * 应用数据库
 */
@Database//数据库注解，指定数据库实体类、版本号、是否导出模式
    (entities = [User::class, Note::class, StudyPlan::class],
    version = 1,
    exportSchema = false
    )
abstract class AppDatabase : RoomDatabase() {
    
    abstract fun userDao(): UserDao
    abstract fun noteDao(): NoteDao
    abstract fun studyPlanDao(): StudyPlanDao
    
   //伴生对象，类似Java的static成员，但是功能更强大
    companion object {
        @Volatile// 保证多线程安全
        private var INSTANCE: AppDatabase? = null
        
        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,// 应用上下文
                    AppDatabase::class.java,// 数据库类
                    "study_helper_database"// 数据库名称
                )
                    .fallbackToDestructiveMigration()
                    // 数据库迁移时，直接删除旧数据(仅用于开发环境, 生产环境不建议使用)
                    .build()
                INSTANCE = instance
                instance// 返回数据库实例
            }
        }
    }
}
