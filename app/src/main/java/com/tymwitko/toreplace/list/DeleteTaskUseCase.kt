package com.tymwitko.toreplace.list

import com.tymwitko.toreplace.calendar.CalendarManager
import com.tymwitko.toreplace.common.Result
import com.tymwitko.toreplace.common.TaskListError
import com.tymwitko.toreplace.list.db.ChoreEntry
import com.tymwitko.toreplace.list.db.ChoreRepository

class DeleteTaskUseCase(
  private val choreRepository: ChoreRepository,
  private val calendarManager: CalendarManager
) {
  suspend operator fun invoke(task: Task): Result<Task, TaskListError> =
    try {
      choreRepository.deleteChore(ChoreEntry(task))
      task.calendarId?.let(calendarManager::deleteCalendarEntry)
      Result.Success(task)
    } catch (e: Exception) {
      Result.Failure(TaskListError.Exception(e.message.orEmpty()))
    }
}
