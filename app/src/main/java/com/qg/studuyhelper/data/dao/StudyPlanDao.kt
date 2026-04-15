package com.qg.studuyhelper.data.dao

import androidx.room.*
import com.qg.studuyhelper.data.model.StudyPlan
import kotlinx.coroutines.flow.Flow

/**
 * 学习规划数据访问对象
 */
@Dao
interface StudyPlanDao {
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)//冲突处理，替换旧数据
    suspend fun insertStudyPlan(studyPlan: StudyPlan): Long
    
    @Update//更新计划
    suspend fun updateStudyPlan(studyPlan: StudyPlan)
    
    @Delete//删除计划
    suspend fun deleteStudyPlan(studyPlan: StudyPlan)
    
    @Query("DELETE FROM study_plans WHERE id IN (:planIds)")//批量删除计划
    suspend fun deletePlansByIds(planIds: List<Int>)
    
    @Query("SELECT * FROM study_plans ORDER BY startTime ASC")//查询所有计划，按开始时间升序排序
    fun getAllPlans(): Flow<List<StudyPlan>>

    @Query("SELECT * FROM study_plans WHERE id = :id")//根据ID查询计划
    suspend fun getPlanById(id: Int): StudyPlan?
    
    /**
     * 查询某一天的计划
     */
    @Query("SELECT * FROM study_plans WHERE startTime >= :startOfDay AND startTime < :endOfDay ORDER BY startTime ASC")
    fun getPlansByDay(startOfDay: Long, endOfDay: Long): Flow<List<StudyPlan>>
    
    /**
     * 查询某个月的计划
     */
    @Query("SELECT * FROM study_plans WHERE startTime >= :startOfMonth AND startTime < :endOfMonth ORDER BY startTime ASC")
    fun getPlansByMonth(startOfMonth: Long, endOfMonth: Long): Flow<List<StudyPlan>>
    
    /**
     * 查询未完成的计划
     */
    @Query("SELECT * FROM study_plans WHERE isCompleted = 0 ORDER BY startTime ASC")
    fun getUncompletedPlans(): Flow<List<StudyPlan>>
    
    /**
     * 查询已完成的计划
     */
    @Query("SELECT * FROM study_plans WHERE isCompleted = 1 ORDER BY startTime ASC")
    fun getCompletedPlans(): Flow<List<StudyPlan>>
}
