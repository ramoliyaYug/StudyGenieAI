package yug.ramoliya.studygenieai.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import yug.ramoliya.studygenieai.data.dao.NoteDao
import yug.ramoliya.studygenieai.data.dao.QuestionDao
import yug.ramoliya.studygenieai.data.dao.StudyPlanDao
import yug.ramoliya.studygenieai.data.entity.NoteEntity
import yug.ramoliya.studygenieai.data.entity.QuestionEntity
import yug.ramoliya.studygenieai.data.entity.StudyPlanEntity

@Database(
    entities = [NoteEntity::class, QuestionEntity::class, StudyPlanEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun noteDao(): NoteDao
    abstract fun questionDao(): QuestionDao
    abstract fun studyPlanDao(): StudyPlanDao

    companion object {
        @Volatile private var INSTANCE: AppDatabase? = null

        fun get(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "study_genie_ai.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
