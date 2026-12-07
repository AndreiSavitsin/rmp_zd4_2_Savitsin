package com.example.rmp_pr17_savitsin

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.Date
import java.util.UUID

@Entity
data class Crime(
    @PrimaryKey var id: String = UUID.randomUUID().toString(),
    var title: String = "",
    var date: Date = Date(),
    var isSolved: Boolean = false,
    var suspect: String = "",
    var suspectPhoneId: String = "",
    var type: String = "Уголовное",
    var sender: String = ""
)