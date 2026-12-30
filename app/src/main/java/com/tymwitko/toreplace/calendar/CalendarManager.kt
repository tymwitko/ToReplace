package com.tymwitko.toreplace.calendar

import android.content.ContentResolver
import android.content.ContentUris
import android.content.ContentValues
import android.icu.util.Calendar
import android.provider.CalendarContract.Events
import androidx.compose.ui.text.intl.Locale
import androidx.core.net.toUri
import com.tymwitko.toreplace.list.Task
import kotlinx.datetime.LocalDate

class CalendarManager(private val contentResolver: ContentResolver) {

  fun deleteCalendarEntry(id: Long) {
    val calendarUri = "content://com.android.calendar/events".toUri()
    val uri = ContentUris.withAppendedId(calendarUri, id)
    contentResolver.delete(uri, null, null)
  }

  fun updateCalendarEntry(
    task: Task,
    date: LocalDate
  ): Long? {
    task.calendarId?.let(::deleteCalendarEntry)
    return addCalendarEntry(task.name, task.description, date)
  }

  private fun addCalendarEntry(
    title: String,
    description: String,
    date: LocalDate
  ): Long? {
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
    return uri?.lastPathSegment?.toLong()
  }
}
