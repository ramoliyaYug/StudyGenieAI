package yug.ramoliya.studygenieai.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow
import yug.ramoliya.studygenieai.data.entity.NoteEntity
import yug.ramoliya.studygenieai.data.entity.QuestionEntity
import yug.ramoliya.studygenieai.data.entity.StudyPlanEntity

@Dao
interface NoteDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(note: NoteEntity): Long

    @Update
    suspend fun update(note: NoteEntity)

    @Delete
    suspend fun delete(note: NoteEntity)

    @Query("SELECT * FROM notes ORDER BY createdAt DESC")
    fun getAll(): Flow<List<NoteEntity>>

    @Query("SELECT * FROM notes WHERE id = :id")
    suspend fun getById(id: Long): NoteEntity?
}

@Dao
interface QuestionDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(question: QuestionEntity): Long

    @Query("SELECT * FROM questions WHERE noteId = :noteId AND type = :type ORDER BY id ASC")
    fun getByNoteAndType(noteId: Long, type: String): Flow<List<QuestionEntity>>

    @Query("SELECT * FROM questions ORDER BY id DESC")
    fun getAll(): Flow<List<QuestionEntity>>

    @Query("DELETE FROM questions WHERE noteId = :noteId")
    suspend fun deleteByNoteId(noteId: Long)
}

@Dao
interface StudyPlanDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(plan: StudyPlanEntity): Long

    @Update
    suspend fun update(plan: StudyPlanEntity)

    @Delete
    suspend fun delete(plan: StudyPlanEntity)

    @Query("SELECT * FROM study_plans ORDER BY createdAt DESC")
    fun getAll(): Flow<List<StudyPlanEntity>>

    @Query("SELECT * FROM study_plans WHERE id = :id")
    suspend fun getById(id: Long): StudyPlanEntity?
}
