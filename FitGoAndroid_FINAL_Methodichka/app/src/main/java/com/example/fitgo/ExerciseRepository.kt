package com.example.fitgo

object ExerciseRepository {
    fun getAll(): List<Exercise> = listOf(
        Exercise("Push-ups", 15, 3),
        Exercise("Squats", 20, 3)
    )
}
