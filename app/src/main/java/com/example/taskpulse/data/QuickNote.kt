package com.example.taskpulse.data

import java.util.UUID

data class QuickNote(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val body: String = "",
    val category: String = "Personal",
    val isPinned: Boolean = false,
    val updatedAtMillis: Long = System.currentTimeMillis()
) {
    companion object {
        val CATEGORIES = listOf("Personal", "Work", "Ideas", "Goals", "Journal")
    }
}
