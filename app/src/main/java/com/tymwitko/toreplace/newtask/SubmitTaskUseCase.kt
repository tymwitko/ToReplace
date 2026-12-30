package com.tymwitko.toreplace.newtask

import com.tymwitko.toreplace.calendar.CalendarManager
import com.tymwitko.toreplace.common.Result
import com.tymwitko.toreplace.common.TaskListError
import com.tymwitko.toreplace.list.Task
import com.tymwitko.toreplace.list.db.ChoreEntry
import com.tymwitko.toreplace.list.db.ChoreRepository
import kotlinx.datetime.LocalDate

class SubmitTaskUseCase(
  private val choreRepository: ChoreRepository,
  private val calendarManager: CalendarManager
) {
  suspend operator fun invoke(
    task: Task,
    shouldSaveToCalendar: Boolean,
    date: LocalDate
  ): Result<Task, TaskListError> = try {
    var tempTask = task
    if (shouldSaveToCalendar) calendarManager.updateCalendarEntry(tempTask, date)
      .also {
        tempTask = tempTask.copy(calendarId = it)
      }
    val entry = ChoreEntry(tempTask)
    tempTask.id?.let {
      choreRepository.updateChore(entry)
    } ?: run {
      choreRepository.addChore(entry)
    }
    Result.Success(tempTask)
  } catch (e: Exception) {
    Result.Failure(TaskListError.Exception(e.stackTraceToString()))
  }
}
