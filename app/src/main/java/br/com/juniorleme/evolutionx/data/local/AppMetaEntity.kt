package br.com.juniorleme.evolutionx.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Tabela técnica mínima: o Room exige ao menos uma entidade. As entidades reais
 * (exercícios, programas, sessões) entram a partir do ticket 02.
 */
@Entity(tableName = "app_meta")
data class AppMetaEntity(
    @PrimaryKey val key: String,
    val value: String,
)
