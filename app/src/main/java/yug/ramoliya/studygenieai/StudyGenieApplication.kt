package yug.ramoliya.studygenieai

import android.app.Application
import yug.ramoliya.studygenieai.di.AppContainer

class StudyGenieApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
