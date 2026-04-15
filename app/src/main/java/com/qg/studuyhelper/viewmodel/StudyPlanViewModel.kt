package com.qg.studuyhelper.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.qg.studuyhelper.data.AppDatabase
import com.qg.studuyhelper.data.model.StudyPlan
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

/**
 * 学习规划ViewModel
 */
class StudyPlanViewModel(application: Application) : AndroidViewModel(application) {
    
    private val database = AppDatabase.getDatabase(application)
    private val planDao = database.studyPlanDao()
    
    val allPlans: Flow<List<StudyPlan>> = planDao.getAllPlans()
    val uncompletedPlans: Flow<List<StudyPlan>> = planDao.getUncompletedPlans()
    val completedPlans: Flow<List<StudyPlan>> = planDao.getCompletedPlans()
    
    fun insertPlan(plan: StudyPlan, callback: (Boolean) -> Unit) {
        viewModelScope.launch {
            try {
                planDao.insertStudyPlan(plan)
                callback(true)
            } catch (e: Exception) {
                e.printStackTrace()
                callback(false)
            }
        }
    }
    
    fun updatePlan(plan: StudyPlan, callback: (Boolean) -> Unit) {
        viewModelScope.launch {
            try {
                planDao.updateStudyPlan(plan)
                callback(true)
            } catch (e: Exception) {
                e.printStackTrace()
                callback(false)
            }
        }
    }
    
    fun deletePlan(plan: StudyPlan, callback: (Boolean) -> Unit) {
        viewModelScope.launch {
            try {
                planDao.deleteStudyPlan(plan)
                callback(true)
            } catch (e: Exception) {
                e.printStackTrace()
                callback(false)
            }
        }
    }
    
    fun deletePlansByIds(ids: List<Int>, callback: (Boolean) -> Unit) {
        viewModelScope.launch {
            try {
                planDao.deletePlansByIds(ids)
                callback(true)
            } catch (e: Exception) {
                e.printStackTrace()
                callback(false)
            }
        }
    }
    
    fun getPlansByDay(startOfDay: Long, endOfDay: Long): Flow<List<StudyPlan>> {
        return planDao.getPlansByDay(startOfDay, endOfDay)
    }
    
    fun getPlansByMonth(startOfMonth: Long, endOfMonth: Long): Flow<List<StudyPlan>> {
        return planDao.getPlansByMonth(startOfMonth, endOfMonth)
    }
    
    suspend fun getPlanById(id: Int): StudyPlan? {
        return try {
            planDao.getPlanById(id)
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
}
