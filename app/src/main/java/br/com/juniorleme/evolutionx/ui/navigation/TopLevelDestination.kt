package br.com.juniorleme.evolutionx.ui.navigation

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LibraryBooks
import androidx.compose.material.icons.rounded.TrackChanges
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.ui.graphics.vector.ImageVector
import br.com.juniorleme.evolutionx.R

/** Os quatro destinos de primeiro nível (UI-02). */
enum class TopLevelDestination(
    val route: String,
    @StringRes val labelRes: Int,
    val icon: ImageVector,
) {
    TODAY("today", R.string.nav_today, Icons.Rounded.Home),
    PROGRESS("progress", R.string.nav_progress, Icons.Rounded.TrendingUp),
    GOALS("goals", R.string.nav_goals, Icons.Rounded.TrackChanges),
    LIBRARY("library", R.string.nav_library, Icons.Rounded.LibraryBooks),
}

object Routes {
    const val SETTINGS = "settings"
    const val PANE_EMPTY = "pane/empty"
    const val SETTINGS_PATTERN = "settings?exportNow={exportNow}"
    const val SETTINGS_EXPORT = "settings?exportNow=true"
    const val ANDROID_BACKUP = "settings/android-backup"
    const val RECORDS = "progress/records"
    const val GOAL_TYPE = "goals/new"
    const val GOAL_FORM = "goals/new/{type}"
    fun goalForm(type: String) = "goals/new/$type"
    const val BLOCK = "block/{programId}"
    const val BLOCK_CLOSE = "block/{programId}/close"
    const val BLOCK_HISTORY = "blocks/history"
    const val BLOCK_SNAPSHOT = "blocks/snapshot/{snapshotId}"
    fun blockClose(id: Long) = "block/$id/close"
    fun blockSnapshot(id: Long) = "blocks/snapshot/$id"
    fun block(id: Long) = "block/$id"
    const val EXERCISE_NEW = "library/exercise/new"
    const val EXERCISE_DETAIL = "library/exercise/{exerciseId}"
    const val EXERCISE_EDIT = "library/exercise/{exerciseId}/edit"

    const val PROGRAM_NEW = "library/program/new"
    const val PROGRAM = "library/program/{programId}"
    const val ROUTINE = "library/routine/{routineId}"
    const val ROUTINE_PICK = "library/routine/{routineId}/pick"

    const val EXECUTION = "workout/{sessionId}"
    const val SESSION_PICK = "workout/{sessionId}/pick"
    const val SUMMARY = "workout/{sessionId}/summary"

    fun execution(id: Long) = "workout/$id"
    fun sessionPick(id: Long) = "workout/$id/pick"
    fun summary(id: Long) = "workout/$id/summary"
    const val SESSION_DETAIL = "history/{sessionId}"
    fun sessionDetail(id: Long) = "history/$id"
    fun program(id: Long) = "library/program/$id"
    fun routine(id: Long) = "library/routine/$id"
    fun routinePick(id: Long) = "library/routine/$id/pick"
    fun exerciseDetail(id: String) = "library/exercise/$id"
    fun exerciseEdit(id: String) = "library/exercise/$id/edit"
}
