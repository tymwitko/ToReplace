package com.tymwitko.toreplace.newtask

import android.content.ContentResolver
import android.content.ContentValues
import android.icu.util.Calendar
import android.provider.CalendarContract.Events
import androidx.compose.ui.text.intl.Locale
import com.tymwitko.toreplace.common.CalendarError
import com.tymwitko.toreplace.common.Error
import com.tymwitko.toreplace.common.Result
import kotlinx.datetime.LocalDate

class AddCalendarReminderUseCase(private val contentResolver: ContentResolver) {
  operator fun invoke(
    title: String,
    description: String,
    date: LocalDate
  ): Result<Long, Error> = try {
    val calendar = Calendar.getInstance()
    calendar.set(date.year, date.month.ordinal, date.day)

    val values = ContentValues()
    values.apply {
      put(Events.DTSTART, calendar.timeInMillis)
      put(Events.DTEND, calendar.timeInMillis + 1)
      put(Events.ALL_DAY, true)
      put(Events.CALENDAR_ID, 1)
      put(Events.EVENT_TIMEZONE, Locale.current.region)
      put(Events.TITLE, title)
      put(Events.DESCRIPTION, description)
    }
    val uri = contentResolver.insert(Events.CONTENT_URI, values)

    val eventID = uri!!.lastPathSegment!!.toLong()
    Result.Success(eventID)
  } catch (e: Exception) {
    Result.Failure(CalendarError.Exception(e.stackTraceToString()))
  }
}
