package br.com.juniorleme.evolutionx.data

import br.com.juniorleme.evolutionx.data.backup.BackupCodec
import br.com.juniorleme.evolutionx.data.backup.BackupDocument
import br.com.juniorleme.evolutionx.data.local.BlockSnapshotEntity
import br.com.juniorleme.evolutionx.data.local.BlockSnapshotExerciseEntity
import br.com.juniorleme.evolutionx.data.local.BodyWeightEntity
import br.com.juniorleme.evolutionx.data.local.ExerciseEntity
import br.com.juniorleme.evolutionx.data.local.GoalEntity
import br.com.juniorleme.evolutionx.data.local.ProgramEntity
import br.com.juniorleme.evolutionx.data.local.RoutineEntity
import br.com.juniorleme.evolutionx.data.local.RoutineExerciseEntity
import br.com.juniorleme.evolutionx.data.local.SessionEntity
import br.com.juniorleme.evolutionx.data.local.SessionExerciseEntity
import br.com.juniorleme.evolutionx.data.local.SetEntity
import br.com.juniorleme.evolutionx.domain.backup.BackupInspection
import br.com.juniorleme.evolutionx.domain.backup.InvalidReason
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class BackupCodecTest {
    private fun sample() = BackupDocument(
        exportedAt = 1_700_000_000_000,
        exercises = listOf(
            ExerciseEntity("cat-supino", "Supino reto", "CHEST", "TRICEPS,SHOULDERS", "HORIZONTAL_PUSH", "Supinos", "BARBELL", "LOAD_REPS", 2.5, "", false, true, 0),
            ExerciseEntity("custom-1", "Meu exercício ção", "BICEPS", "", "ISOLATION", "Roscas", null, "LOAD_REPS", 2.0, "nota \"com aspas\"\nlinha", true, false, 0),
        ),
        programs = listOf(ProgramEntity(1, "ABC", true, 1, 100, 3, 2, 50, 1)),
        routines = listOf(RoutineEntity(1, 1, "A", 0)),
        routineExercises = listOf(RoutineExerciseEntity(1, 1, "cat-supino", 0, 3, 2, 8, 12, 2.5, 120)),
        sessions = listOf(SessionEntity(1, 1, 1, "A", false, 1000, 2000, "COMPLETED")),
        sessionExercises = listOf(SessionExerciseEntity(1, 1, "cat-supino", 0, 3, 2, 8, 12, 2.5, 120)),
        sets = listOf(SetEntity(1, 1, 1, "cat-supino", 1, "WORK", 80.5, 10, 1500), SetEntity(2, 1, 1, "cat-supino", 2, "WORK", null, 8, 1600)),
        blockSnapshots = listOf(BlockSnapshotEntity(1, 1, "ABC", 1, 2, 6, 10, 20, null)),
        blockSnapshotExercises = listOf(
            BlockSnapshotExerciseEntity(1, 1, "cat-supino", "Supino reto", false, "EVOLVED", 3, 82.5, 110.0, 104, true, 3, 80.0, 101.3, 96, 3.1, 8.6, 8.3, "KEEP", null),
        ),
        bodyWeights = listOf(BodyWeightEntity(1, 20_000, 80.2, 5)),
        goals = listOf(GoalEntity(1, "BODY_WEIGHT", "Peso", null, null, null, null, 78.0, 80.2, null, 20_000, false)),
    )

    @Test fun idaEVoltaReproduzOsMesmosDados() {
        val doc = sample()
        val (inspection, parsed) = BackupCodec.parse(BackupCodec.encode(doc))
        assertTrue(inspection is BackupInspection.Valid)
        assertEquals(doc, parsed)
    }

    @Test fun resumoContaProgramasSessoesSeriesEMetas() {
        val summary = (BackupCodec.parse(BackupCodec.encode(sample())).first as BackupInspection.Valid).summary
        assertEquals(1, summary.schemaVersion)
        assertEquals(1, summary.programs)
        assertEquals(1, summary.sessions)
        assertEquals(2, summary.sets)
        assertEquals(1, summary.goals)
    }

    @Test fun backupVazioEhValido() {
        val (i, d) = BackupCodec.parse(BackupCodec.encode(BackupDocument(exportedAt = 1)))
        assertTrue(i is BackupInspection.Valid)
        assertNotNull(d)
    }

    @Test fun textoCorrompidoEhRecusado() {
        val (i, d) = BackupCodec.parse("{ isto nao eh json")
        assertEquals(BackupInspection.Invalid(InvalidReason.NOT_JSON), i)
        assertNull(d)
        assertEquals(BackupInspection.Invalid(InvalidReason.NOT_JSON), BackupCodec.parse("[1,2,3]").first)
        assertEquals(BackupInspection.Invalid(InvalidReason.NOT_JSON), BackupCodec.parse("").first)
    }

    @Test fun semVersaoEhRecusado() {
        assertEquals(BackupInspection.Invalid(InvalidReason.MISSING_VERSION), BackupCodec.parse("""{"app":"e-volution"}""").first)
        assertEquals(BackupInspection.Invalid(InvalidReason.MISSING_VERSION), BackupCodec.parse("""{"app":"e-volution","schemaVersion":"x"}""").first)
    }

    @Test fun deOutroAppEhRecusado() {
        assertEquals(BackupInspection.Invalid(InvalidReason.WRONG_APP), BackupCodec.parse("""{"app":"outro","schemaVersion":1}""").first)
    }

    @Test fun versaoFuturaEhRecusadaComMensagemPropria() {
        val text = BackupCodec.encode(sample()).replace("\"schemaVersion\": 1", "\"schemaVersion\": 99")
        val (i, d) = BackupCodec.parse(text)
        assertEquals(BackupInspection.FutureVersion(99, BackupCodec.SCHEMA_VERSION), i)
        assertNull(d)
    }

    @Test fun estruturaInvalidaEhRecusada() {
        val text = """{"app":"e-volution","schemaVersion":1,"exportedAt":1,"programs":"nao eh lista"}"""
        assertEquals(BackupInspection.Invalid(InvalidReason.BAD_STRUCTURE), BackupCodec.parse(text).first)
    }

    @Test fun referenciasQuebradasSaoRecusadas() {
        val broken = sample().copy(sets = sample().sets + SetEntity(9, 77, 1, "cat-supino", 1, "WORK", 1.0, 1, 1))
        assertEquals(BackupInspection.Invalid(InvalidReason.BROKEN_REFERENCES), BackupCodec.parse(BackupCodec.encode(broken)).first)
    }

    @Test fun idsRepetidosSaoRecusados() {
        val dup = sample().copy(bodyWeights = sample().bodyWeights + sample().bodyWeights)
        assertEquals(BackupInspection.Invalid(InvalidReason.BROKEN_REFERENCES), BackupCodec.parse(BackupCodec.encode(dup)).first)
    }

    @Test fun camposDesconhecidosSaoIgnorados() {
        val text = BackupCodec.encode(sample()).replaceFirst("\"exportedAt\"", "\"extra\": 1,\n    \"exportedAt\"")
        assertTrue(BackupCodec.parse(text).first is BackupInspection.Valid)
    }
}
