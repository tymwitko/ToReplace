package com.tymwitko.toreplace.common

sealed class CalendarError: Error {
  object Empty: CalendarError()
  data class Exception(val message: String): CalendarError()
}
