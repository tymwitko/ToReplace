package com.tymwitko.toreplace.list

import android.content.ContentResolver
import android.content.ContentUris
import androidx.core.net.toUri
import com.tymwitko.toreplace.common.Result
import com.tymwitko.toreplace.common.TaskListError
import com.tymwitko.toreplace.list.db.ChoreEntry
import com.tymwitko.toreplace.list.db.ChoreRepository

class DeleteTaskUseCase(
  private val choreRepository: ChoreRepository,
  private val contentResolver: ContentResolver
) {
  suspend operator fun invoke(task: Task): Result<Task, TaskListError> =
    try {
      choreRepository.deleteChore(ChoreEntry(task))
      task.calendarId?.let(::deleteCalendarEntry)
      Result.Success(task)
    } catch (e: Exception) {
      Result.Failure(TaskListError.Exception(e.message.orEmpty()))
    }

  private fun deleteCalendarEntry(id: Long) {
    val calendarUri = "content://com.android.calendar/events".toUri()
    val uri = ContentUris.withAppendedId(calendarUri, id)
    contentResolver.delete(uri, null, null)
  }
}
