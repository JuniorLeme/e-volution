package br.com.juniorleme.evolutionx.data.local

import kotlinx.serialization.Serializable
import androidx.room.Entity
import androidx.room.PrimaryKey
import br.com.juniorleme.evolutionx.domain.model.Equipment
import br.com.juniorleme.evolutionx.domain.model.Exercise
import br.com.juniorleme.evolutionx.domain.model.MetricType
import br.com.juniorleme.evolutionx.domain.model.MovementPattern
import br.com.juniorleme.evolutionx.domain.model.MuscleGroup

@Entity(tableName = "exercise")
@Serializable
data class ExerciseEntity(
    @PrimaryKey val id: String,
    val name: String,
    val primaryMuscle: String,
    /** Grupos separados por vírgula. */
    val secondaryMuscles: String,
    val pattern: String,
    val family: String,
    val equipment: String?,
    val metric: String,
    val defaultIncrementKg: Double,
    val notes: String,
    val archived: Boolean,
    val fromCatalog: Boolean,
    val difficulty: Int = 0,
)

fun ExerciseEntity.toDomain() = Exercise(
    id = id,
    name = name,
    primaryMuscle = MuscleGroup.valueOf(primaryMuscle),
    secondaryMuscles = secondaryMuscles.split(',').filter { it.isNotBlank() }
        .map { MuscleGroup.valueOf(it) }.toSet(),
    pattern = MovementPattern.valueOf(pattern),
    family = family,
    equipment = equipment?.let { Equipment.valueOf(it) },
    metric = MetricType.valueOf(metric),
    defaultIncrementKg = defaultIncrementKg,
    notes = notes,
    archived = archived,
    fromCatalog = fromCatalog,
    difficulty = difficulty,
)

fun Exercise.toEntity() = ExerciseEntity(
    id = id,
    name = name.trim(),
    primaryMuscle = primaryMuscle.name,
    secondaryMuscles = secondaryMuscles.joinToString(",") { it.name },
    pattern = pattern.name,
    family = family.trim(),
    equipment = equipment?.name,
    metric = metric.name,
    defaultIncrementKg = defaultIncrementKg,
    notes = notes,
    archived = archived,
    fromCatalog = fromCatalog,
    difficulty = difficulty,
)
