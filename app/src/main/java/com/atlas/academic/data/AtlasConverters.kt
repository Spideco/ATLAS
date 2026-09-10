package com.atlas.academic.data

import androidx.room.TypeConverter
import java.time.LocalDate
import java.time.LocalTime

class AtlasConverters {
    @TypeConverter fun dateToString(value: LocalDate?): String? = value?.toString()
    @TypeConverter fun stringToDate(value: String?): LocalDate? = value?.let(LocalDate::parse)
    @TypeConverter fun timeToString(value: LocalTime?): String? = value?.toString()
    @TypeConverter fun stringToTime(value: String?): LocalTime? = value?.let(LocalTime::parse)
    @TypeConverter fun reminderToString(value: TaskReminder?): String? = value?.name
    @TypeConverter fun stringToReminder(value: String?): TaskReminder? = value?.let(TaskReminder::valueOf)
}
