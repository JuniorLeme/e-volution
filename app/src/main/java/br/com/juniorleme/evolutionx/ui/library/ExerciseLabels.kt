package br.com.juniorleme.evolutionx.ui.library

import androidx.annotation.StringRes
import br.com.juniorleme.evolutionx.R
import br.com.juniorleme.evolutionx.domain.exercise.ExerciseError
import br.com.juniorleme.evolutionx.domain.model.Equipment
import br.com.juniorleme.evolutionx.domain.model.MetricType
import br.com.juniorleme.evolutionx.domain.model.MovementPattern
import br.com.juniorleme.evolutionx.domain.model.MuscleGroup

@StringRes
fun MuscleGroup.labelRes(): Int = when (this) {
    MuscleGroup.CHEST -> R.string.muscle_chest
    MuscleGroup.BACK -> R.string.muscle_back
    MuscleGroup.SHOULDERS -> R.string.muscle_shoulders
    MuscleGroup.BICEPS -> R.string.muscle_biceps
    MuscleGroup.TRICEPS -> R.string.muscle_triceps
    MuscleGroup.FOREARMS -> R.string.muscle_forearms
    MuscleGroup.QUADS -> R.string.muscle_quads
    MuscleGroup.HAMSTRINGS -> R.string.muscle_hamstrings
    MuscleGroup.GLUTES -> R.string.muscle_glutes
    MuscleGroup.CALVES -> R.string.muscle_calves
    MuscleGroup.ABS -> R.string.muscle_abs
    MuscleGroup.LOWER_BACK -> R.string.muscle_lower_back
}

@StringRes
fun MovementPattern.labelRes(): Int = when (this) {
    MovementPattern.HORIZONTAL_PUSH -> R.string.pattern_horizontal_push
    MovementPattern.VERTICAL_PUSH -> R.string.pattern_vertical_push
    MovementPattern.HORIZONTAL_PULL -> R.string.pattern_horizontal_pull
    MovementPattern.VERTICAL_PULL -> R.string.pattern_vertical_pull
    MovementPattern.SQUAT -> R.string.pattern_squat
    MovementPattern.HIP_HINGE -> R.string.pattern_hip_hinge
    MovementPattern.ISOLATION -> R.string.pattern_isolation
    MovementPattern.CORE -> R.string.pattern_core
}

@StringRes
fun Equipment.labelRes(): Int = when (this) {
    Equipment.BARBELL -> R.string.equipment_barbell
    Equipment.DUMBBELL -> R.string.equipment_dumbbell
    Equipment.MACHINE -> R.string.equipment_machine
    Equipment.CABLE -> R.string.equipment_cable
    Equipment.BODYWEIGHT -> R.string.equipment_bodyweight
    Equipment.KETTLEBELL -> R.string.equipment_kettlebell
    Equipment.OTHER -> R.string.equipment_other
}

@StringRes
fun MetricType.labelRes(): Int = when (this) {
    MetricType.LOAD_REPS -> R.string.metric_load_reps
    MetricType.REPS_ONLY -> R.string.metric_reps_only
}

@StringRes
fun ExerciseError.messageRes(): Int = when (this) {
    ExerciseError.NAME_REQUIRED -> R.string.exercise_error_name_required
    ExerciseError.NAME_TOO_LONG -> R.string.exercise_error_name_too_long
    ExerciseError.NAME_DUPLICATE -> R.string.exercise_error_name_duplicate
    ExerciseError.INCREMENT_INVALID -> R.string.exercise_error_increment
}
