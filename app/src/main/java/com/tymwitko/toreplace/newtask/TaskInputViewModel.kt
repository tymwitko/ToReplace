package com.tymwitko.toreplace.newtask

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tymwitko.toreplace.common.Error
import com.tymwitko.toreplace.common.Result
import com.tymwitko.toreplace.list.CycleType
import com.tymwitko.toreplace.list.DeleteTaskUseCase
import com.tymwitko.toreplace.list.FetchTasksUseCase
import com.tymwitko.toreplace.list.Interval
import com.tymwitko.toreplace.list.Task
import com.tymwitko.toreplace.list.toTimeBased
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalDate
import kotlinx.datetime.plus

class TaskInputViewModel(
  private val submitTaskUseCase: SubmitTaskUseCase,
  private val fetchTasksUseCase: FetchTasksUseCase,
  private val addCalendarReminderUseCase: AddCalendarReminderUseCase,
  private val deleteTaskUseCase: DeleteTaskUseCase,
  private val dispatcher: CoroutineDispatcher = Dispatchers.IO
) : ViewModel() {
  fun submit(
    id: Long?,
    title: String,
    desc: String,
    number: Int,
    calendarId: Long?,
    cycleType: CycleType,
    startDate: LocalDate,
    shouldSaveToCalendar: Boolean,
    onSuccess: () -> Unit
  ) {
    viewModelScope.launch(dispatcher) {
      val date = startDate.plus(number.toLong(), cycleType.toTimeBased())
      var task =
        Task(
          id,
          title,
          desc,
          Interval(number, cycleType),
          startDate,
          calendarId
        )
      if (shouldSaveToCalendar) getCalendarId(task, date)
        .also {
          task = task.copy(calendarId = it)
        }
      if (submitTaskUseCase(task) is Result.Success)
        viewModelScope.launch(Dispatchers.Main) { onSuccess() }
    }
  }

  fun getFullTask(taskId: Long, onResult: (Task) -> Unit) {
    viewModelScope.launch(dispatcher) {
      (fetchTasksUseCase.fetchSingleTask(taskId) as? Result.Success)?.let {
        viewModelScope.launch(Dispatchers.Main) {
          onResult(it.data)
        }
      }
    }
  }

  private fun getNewCalendarId(
    task: Task,
    date: LocalDate
  ): Result<Long, Error> {
    task.calendarId?.let(deleteTaskUseCase::deleteCalendarEntry)
    return addCalendarReminderUseCase(task.name, task.description, date)
  }

  private fun getCalendarId(
    task: Task,
    date: LocalDate
  ) = when (
    val res = if (task.id != null) getNewCalendarId(task, date)
    else addCalendarReminderUseCase(
      task.name,
      task.description,
      date
    )
  ) {
    is Result.Success -> res.data
    is Result.Failure -> null
  }
}
