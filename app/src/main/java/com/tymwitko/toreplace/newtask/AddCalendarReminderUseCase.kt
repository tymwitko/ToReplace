package com.tymwitko.toreplace.newtask

import android.content.Intent
import android.icu.util.Calendar
import kotlinx.datetime.LocalDate

class AddCalendarReminderUseCase {
  operator fun invoke(
    id: Int?,
    title: String,
    description: String,
    date: LocalDate,
    startActivity: (Intent) -> Unit
  ) {
    val calendar = Calendar.getInstance()
    calendar.set(date.year, date.month.ordinal, date.day)
    val intent = Intent(Intent.ACTION_EDIT)
    intent.apply {
      type = "vnd.android.cursor.item/event"
      putExtra("beginTime", calendar.timeInMillis)
      putExtra("allDay", true)
      putExtra("title", title)
      putExtra("description", description)
      putExtra("calendar_id", id)
    }
    startActivity(intent)
  }
}
