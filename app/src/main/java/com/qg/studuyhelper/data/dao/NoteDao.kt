package com.qg.studuyhelper.data.dao

import androidx.room.*
import com.qg.studuyhelper.data.model.Note
import kotlinx.coroutines.flow.Flow



/**
 * 心得笔记数据访问对象
 */
@Dao//标记接口为数据库访问对象
interface NoteDao {
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)//插入笔记，若笔记已存在，则替换旧
    suspend fun insertNote(note: Note): Long
    
    @Update//更新笔记
    suspend fun updateNote(note: Note)
    
    @Delete//删除笔记
    suspend fun deleteNote(note: Note)
    
    @Query("DELETE FROM notes WHERE id IN (:noteIds)")//批量删除笔记
    suspend fun deleteNotesByIds(noteIds: List<Int>)
    
    @Query("SELECT * FROM notes ORDER BY updatedAt DESC")//查询所有笔记，按更新时间降序排序
    fun getAllNotes(): Flow<List<Note>>
    
    @Query("SELECT * FROM notes WHERE id = :id")//根据ID查询笔记
    suspend fun getNoteById(id: Int): Note?
}
