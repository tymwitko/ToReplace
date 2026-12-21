package com.tymwitko.toreplace.newtask

import android.content.ContentResolver
import android.content.ContentValues
import android.content.Intent
import android.icu.util.Calendar
import android.provider.CalendarContract.Events
import androidx.compose.ui.text.intl.Locale
import com.tymwitko.toreplace.common.CalendarError
import com.tymwitko.toreplace.common.Error
import com.tymwitko.toreplace.common.Result
import kotlinx.datetime.LocalDate

class AddCalendarReminderUseCase(private val contentResolver: ContentResolver) {
  operator fun invoke(
    id: Int?,
    title: String,
    description: String,
    date: LocalDate,
    startActivity: (Intent) -> Unit
  ): Result<Long, Error> = try {
    val calendar = Calendar.getInstance()
    calendar.set(date.year, date.month.ordinal, date.day)

    val values = ContentValues()
    values.put(Events.DTSTART, calendar.timeInMillis)
    values.put(Events.DTEND, calendar.timeInMillis + 1)
    values.put(Events.ALL_DAY, true)
    values.put(Events.CALENDAR_ID, 1)
    values.put(Events.EVENT_TIMEZONE, Locale.current.region)
    values.put(Events.TITLE, title)
    values.put(Events.DESCRIPTION, description)
    val uri = contentResolver.insert(Events.CONTENT_URI, values)

    val eventID = uri!!.lastPathSegment!!.toLong()
    Result.Success(eventID)
  } catch (e: Exception) {
    Result.Failure(CalendarError.Exception(e.stackTraceToString()))
  }
}
