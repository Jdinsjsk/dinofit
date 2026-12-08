package com.dinofit.app

import android.app.Application
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.isDialog
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.dinofit.app.core.common.FitnessMath
import com.dinofit.app.core.designsystem.DinoColors
import com.dinofit.app.core.designsystem.DinoFitTheme
import com.dinofit.app.core.designsystem.DinoType
import com.dinofit.app.core.designsystem.Panel
import com.dinofit.app.core.designsystem.ProgressChart
import com.dinofit.app.core.designsystem.progressSummary
import com.dinofit.app.core.model.DaySteps
import com.dinofit.app.core.model.DinoFact
import com.dinofit.app.core.model.DinoRanks
import com.dinofit.app.core.model.Exercise
import com.dinofit.app.core.model.ExerciseCatalog
import com.dinofit.app.core.model.ExerciseEntry
import com.dinofit.app.core.model.FavoriteMeal
import com.dinofit.app.core.model.LatLng
import com.dinofit.app.core.model.Meal
import com.dinofit.app.core.model.MealSource
import com.dinofit.app.core.model.MuscleGroup
import com.dinofit.app.core.model.Nutrients
import com.dinofit.app.core.model.PersonalRecord
import com.dinofit.app.core.model.ProgressPoint
import com.dinofit.app.core.model.Streak
import com.dinofit.app.core.model.UserProfile
import com.dinofit.app.core.model.Walk
import com.dinofit.app.core.model.WorkoutSession
import com.dinofit.app.core.model.WorkoutSet
import com.dinofit.app.core.ui.toSummary
import com.dinofit.app.feature.fact.FactDialog
import com.dinofit.app.feature.fact.FactUiState
import com.dinofit.app.feature.home.HomeScreen
import com.dinofit.app.feature.home.HomeUiState
import com.dinofit.app.feature.meals.MacroTargets
import com.dinofit.app.feature.meals.MealDraft
import com.dinofit.app.feature.meals.MealsScreen
import com.dinofit.app.feature.meals.MealsUiState
import com.dinofit.app.feature.meals.ScanState
import com.dinofit.app.feature.ranks.RanksScreen
import com.dinofit.app.feature.ranks.RanksUiState
import com.dinofit.app.feature.walk.WalkScreen
import com.dinofit.app.feature.walk.WalkSummary
import com.dinofit.app.feature.walk.WalkUiState
import com.dinofit.app.feature.workout.ActiveEntry
import com.dinofit.app.feature.workout.ExerciseFormDialog
import com.dinofit.app.feature.workout.RankUpDialog
import com.dinofit.app.feature.workout.TemplateUi
import com.dinofit.app.feature.workout.WorkoutScreen
import com.dinofit.app.feature.workout.WorkoutUiState
import com.github.takahirom.roborazzi.captureRoboImage
import com.github.takahirom.roborazzi.captureScreenRoboImage
import kotlinx.coroutines.flow.flowOf
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.time.LocalDate
import java.time.ZoneId

/** Dessine les vrais écrans de l'app avec des données d'exemple, pour la présentation. */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w393dp-h852dp-xxhdpi", application = Application::class)
class ShowcaseShots {
    @get:Rule val rule = createComposeRule()

    private val today = LocalDate.of(2026, 12, 8)
    private fun at(daysAgo: Long, hour: Int) =
        today.minusDays(daysAgo).atTime(hour, 0).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()

    private val profile = UserProfile(name = "Alex", age = 24, weightKg = 78.0, heightCm = 180)
    private fun ex(id: String) = ExerciseCatalog.first { it.id == id }
    private fun sets(vararg s: Pair<Double, Int>) = s.mapIndexed { i, (kg, r) -> WorkoutSet(i.toLong(), kg, r, true) }

    private val sessions = listOf(
        WorkoutSession(1, at(1, 18), 64, true, listOf(
            ExerciseEntry(ex("bench"), 0, sets(80.0 to 8, 80.0 to 8, 80.0 to 7, 75.0 to 8)),
            ExerciseEntry(ex("incline"), 1, sets(30.0 to 10, 30.0 to 10, 30.0 to 9)),
            ExerciseEntry(ex("dips"), 2, sets(10.0 to 10, 10.0 to 10, 10.0 to 9)),
            ExerciseEntry(ex("lateral"), 3, sets(12.0 to 14, 12.0 to 13, 12.0 to 12)),
        ), note = "Grosse forme. Banc cran 3, essayer 82,5 kg la prochaine fois."),
        WorkoutSession(2, at(3, 18), 71, true, listOf(
            ExerciseEntry(ex("deadlift"), 0, sets(140.0 to 5, 140.0 to 5, 140.0 to 5)),
            ExerciseEntry(ex("pullup"), 1, sets(0.0 to 10, 0.0 to 9, 0.0 to 8)),
            ExerciseEntry(ex("row"), 2, sets(70.0 to 10, 70.0 to 10, 70.0 to 9)),
        )),
        WorkoutSession(3, at(5, 17), 58, true, listOf(
            ExerciseEntry(ex("squat"), 0, sets(110.0 to 6, 110.0 to 6, 110.0 to 5)),
            ExerciseEntry(ex("legpress"), 1, sets(200.0 to 12, 200.0 to 12, 200.0 to 10)),
            ExerciseEntry(ex("rdl"), 2, sets(90.0 to 10, 90.0 to 10)),
        )),
    )
    private val streak = Streak(count = 12, alive = true, atRisk = false, best = 15)
    private val tonnage = 340_400.0
    private val rank = FitnessMath.rankFor(tonnage)
    private val nextRank = DinoRanks.firstOrNull { it.level == rank.level + 1 }

    private fun shot(name: String, wholeScreen: Boolean = false, millis: Long = 3_000, dialogOnly: Boolean = false, content: @Composable () -> Unit) {
        rule.mainClock.autoAdvance = false
        rule.setContent {
            DinoFitTheme { Box(Modifier.fillMaxSize().background(DinoColors.Bg)) { content() } }
        }
        rule.mainClock.advanceTimeBy(millis)
        val path = "build/shots/$name.png"
        when {
            dialogOnly -> rule.onNode(isDialog()).captureRoboImage(path)
            wholeScreen -> captureScreenRoboImage(path)
            else -> rule.onRoot().captureRoboImage(path)
        }
    }

    @Test fun s01_fact() = shot("01-fact", wholeScreen = true) {
        FactDialog(
            FactUiState.Shown(
                DinoFact("Tyrannosaurus", "Tyrannosaurus had one of the strongest bites of any land animal, strong enough to crush bone.", "https://dinofacts.fyi"),
                DinoRanks.first { it.id == "tyrannosaure" },
            ),
            onDismiss = {},
        )
    }

    @Test fun s02_home() = shot("02-home") {
        HomeScreen(
            HomeUiState.Success(
                profile = profile, todaySteps = 8_432,
                week = (6 downTo 0).map { DaySteps(today.minusDays(it.toLong()), listOf(9_120, 11_480, 6_300, 12_050, 7_900, 10_400, 8_432)[6 - it]) },
                distanceKm = 6.1, kcalToday = 412, activeMinutes = 64, weekSummary = "65 682 pas cette semaine",
                tonnageKg = tonnage, rank = rank, nextRank = nextRank,
                progress = nextRank?.let { ((tonnage - rank.minKg) / (it.minKg - rank.minKg)).toFloat() } ?: 1f,
                recentSessions = sessions.map { it.toSummary(profile) },
                hasActiveSession = false, sensorAvailable = true, counting = true, streak = streak,
                eatenKcal = 1_640, kcalGoal = 2_600, update = null,
            ),
            onAction = {}, onOpenWorkout = {}, onOpenRanks = {}, onOpenWalk = {}, onOpenMeals = {}, onOpenProfile = {},
        )
    }

    private val custom = Exercise("c-hip01", "Hip thrust machine", MuscleGroup.LEGS, custom = true)

    @Test fun s03_workoutIdle() = shot("03-workout") {
        WorkoutScreen(
            WorkoutUiState.Idle(
                history = sessions.map { it.toSummary(profile) }, streak = streak,
                templates = listOf(
                    TemplateUi(1, "Push", "4 exercices : Développé couché, Développé incliné haltères, Dips, Élévations latérales"),
                    TemplateUi(2, "Pull", "3 exercices : Soulevé de terre, Tractions, Rowing barre"),
                    TemplateUi(3, "Legs", "3 exercices : Squat, Presse à cuisses, Soulevé de terre jambes tendues"),
                ),
            ),
            exercises = ExerciseCatalog + custom,
            onAction = {},
        )
    }

    @Test fun s04_workoutActive() = shot("04-session") {
        WorkoutScreen(
            WorkoutUiState.Active(
                sessionId = 9, startedAt = System.currentTimeMillis() - 38 * 60_000L - 12_000,
                entries = listOf(
                    ActiveEntry(0, ex("bench"), "Dernière fois : 4 × 8 à 80 kg", listOf(
                        WorkoutSet(11, 82.5, 8, true), WorkoutSet(12, 82.5, 7, true), WorkoutSet(13, 82.5, 7, true), WorkoutSet(14, 80.0, 0, false),
                    )),
                    ActiveEntry(1, ex("dips"), "Dernière fois : 3 × 10 à 10 kg. Ton poids du corps est compté en plus du lest", listOf(
                        WorkoutSet(21, 12.5, 10, true), WorkoutSet(22, 12.5, 0, false), WorkoutSet(23, 12.5, 0, false),
                    )),
                ),
                tonnage = "4,6 t", validatedSets = 4, note = "Banc cran 3. Épaule OK.",
            ),
            exercises = ExerciseCatalog,
            onAction = {},
        )
    }

    @Test fun s05_customExercise() = shot("05-custom-exercise", dialogOnly = true) {
        ExerciseFormDialog(
            initialName = "Hip thrust machine", initialGroup = MuscleGroup.LEGS,
            existingNames = ExerciseCatalog.map { it.name.lowercase() }.toSet(), addsToSession = true,
            onSave = { _, _, _ -> }, onDismiss = {},
        )
    }

    @Test fun s06_rankUp() = shot("06-rank-up", wholeScreen = true, millis = 4_000) {
        RankUpDialog(DinoRanks.first { it.level == rank.level + 1 }, onDismiss = {})
    }

    private val benchCurve = listOf(84.0, 85.5, 87.0, 86.0, 89.0, 90.5, 92.0, 91.0, 94.0, 96.5, 98.0, 101.0)
        .mapIndexed { i, v -> ProgressPoint(at((11 - i) * 7L, 18), v) }

    @Test fun s07_ranks() = shot("07-ranks", millis = 4_000) {
        RanksScreen(
            RanksUiState.Success(
                tonnageKg = tonnage, currentLevel = rank.level, ranks = DinoRanks,
                records = listOf(
                    PersonalRecord(ex("deadlift"), 140.0, 5, 163.0),
                    PersonalRecord(ex("squat"), 110.0, 6, 132.0),
                    PersonalRecord(ex("bench"), 82.5, 8, 104.5),
                ),
                sessions = 48, sets = 960, gymKcal = 21_300,
                progressions = mapOf("bench" to benchCurve),
            ),
        )
    }

    @Test fun s08_progress() = shot("08-progress") {
        Column(Modifier.fillMaxSize().padding(16.dp)) {
            Text("Développé couché", style = DinoType.Title, color = DinoColors.Ink, modifier = Modifier.padding(top = 20.dp, bottom = 12.dp))
            Panel(title = "Max estimé sur 1 répétition") {
                ProgressChart(benchCurve, Modifier.fillMaxWidth().height(220.dp))
                Text(progressSummary(benchCurve), style = DinoType.Body, color = DinoColors.InkDim, modifier = Modifier.padding(top = 12.dp))
            }
        }
    }

    private val meals = listOf(
        Meal(1, today, at(0, 8), "Skyr nature + flocons d'avoine", Nutrients(390.0, 32.0, 52.0, 6.0), MealSource.BARCODE),
        Meal(2, today, at(0, 12), "Poulet, riz, brocolis", Nutrients(720.0, 52.0, 88.0, 14.0), MealSource.PHOTO_AI),
        Meal(3, today, at(0, 16), "Barre protéinée", Nutrients(210.0, 20.0, 18.0, 7.0), MealSource.LABEL),
        Meal(4, today, at(0, 19), "Shaker whey + banane", Nutrients(320.0, 30.0, 40.0, 4.0), MealSource.REPEAT),
    )
    private val mealsState = MealsUiState.Success(
        date = today, goal = 2_600, suggestedGoal = 2_550,
        eaten = meals.fold(Nutrients.ZERO) { a, m -> a + m.nutrients },
        targets = MacroTargets(150.0, 300.0, 80.0), meals = meals, apiKey = "",
        favorites = listOf(FavoriteMeal(1, "Shaker whey + banane", Nutrients(320.0, 30.0, 40.0, 4.0))),
        recents = listOf(FavoriteMeal(2, "Poulet, riz, brocolis", Nutrients(720.0, 52.0, 88.0, 14.0))),
        favoriteNames = setOf("Shaker whey + banane"),
    )

    @Composable private fun Meals(scan: ScanState) = MealsScreen(
        mealsState, scan, {}, {}, {}, {}, { _, _, _ -> }, {}, {}, {}, {}, {}, { _, _, _ -> },
    )

    @Test fun s09_meals() = shot("09-meals") { Meals(ScanState.Idle) }

    @Test fun s10_scan() = shot("10-scan", wholeScreen = true) {
        Meals(
            ScanState.Review(
                MealDraft(
                    name = "Skyr nature 0 %", per100g = Nutrients(63.0, 11.0, 4.0, 0.2), grams = 150.0,
                    total = Nutrients(94.5, 16.5, 6.0, 0.3), source = MealSource.BARCODE,
                    note = "Trouvé sur Open Food Facts",
                ),
            ),
        )
    }

    private val walks = listOf(
        WalkSummary(1, "Dimanche 6 décembre", "5,4 km", "1 h 02", "7 214", "11:28 /km", "268 kcal"),
        WalkSummary(2, "Jeudi 3 décembre", "3,1 km", "36 min", "4 120", "11:36 /km", "154 kcal"),
        WalkSummary(3, "Lundi 30 novembre", "7,8 km", "1 h 31", "10 480", "11:40 /km", "389 kcal"),
    )

    @Test fun s11_walk() = shot("11-walk") {
        WalkScreen(
            WalkUiState.Idle(todaySteps = 8_432, stepGoal = 10_000, walks = walks, totalDistance = "16,3 km"),
            permissionDenied = false, onStart = {}, onStop = {}, onDelete = {}, pointsFor = { flowOf(emptyList()) },
        )
    }

    @Test fun s12_walkActive() = shot("12-walk-live") {
        val base = LatLng(48.8566, 2.3522)
        val pts = (0..60).map { i ->
            val t = i / 60.0
            LatLng(base.lat + 0.012 * t + 0.002 * kotlin.math.sin(t * 9), base.lon + 0.018 * t - 0.003 * kotlin.math.cos(t * 6))
        }
        WalkScreen(
            WalkUiState.Active(Walk(5, System.currentTimeMillis() - 24 * 60_000L, null, 2_140.0, 2_870), pts, "11:12 /km", "108 kcal"),
            permissionDenied = false, onStart = {}, onStop = {}, onDelete = {}, pointsFor = { flowOf(emptyList()) },
        )
    }
}
