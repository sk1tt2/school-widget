
package com.schoolwidget

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.widget.RemoteViews
import java.util.Calendar

class ScheduleWidget : AppWidgetProvider() {

    private data class Lesson(
        val subject: String,
        val start: Int,
        val end: Int
    )

    private val times = listOf(
        540 to 580,
        590 to 630,
        640 to 680,
        705 to 745,
        770 to 810,
        820 to 860,
        870 to 910,
        920 to 960
    )

    private val schedule = mapOf(
        Calendar.MONDAY to listOf(
            "Разговоры о важном",
            "Русский язык",
            "Биология",
            "ОБЗР",
            "Алгебра",
            "Английский язык",
            "Физическая культура",
            "Функциональная грамотность"
        ),
        Calendar.TUESDAY to listOf(
            "Геометрия",
            "География",
            "История",
            "Химия",
            "Русский язык",
            "Физика",
            "Литература"
        ),
        Calendar.WEDNESDAY to listOf(
            "Биология",
            "Алгебра",
            "Труд",
            "Английский язык",
            "История",
            "Русский язык",
            "Литература"
        ),
        Calendar.THURSDAY to listOf(
            "Геометрия",
            "Химия",
            "Физика",
            "Физическая культура",
            "История",
            "Вероятность и статистика",
            "Музыка"
        ),
        Calendar.FRIDAY to listOf(
            "Физическая культура",
            "Алгебра",
            "География",
            "Английский язык",
            "Информатика",
            "",
            "Общешкольная линейка"
        )
    )

    override fun onUpdate(
        context: Context,
        manager: AppWidgetManager,
        ids: IntArray
    ) {
        for (id in ids) {
            updateWidget(context, manager, id)
        }
    }

    private fun updateWidget(
        context: Context,
        manager: AppWidgetManager,
        id: Int
    ) {
        val views = RemoteViews(
            context.packageName,
            R.layout.schedule_widget
        )

        val calendar = Calendar.getInstance()
        val day = calendar.get(Calendar.DAY_OF_WEEK)
        val now = calendar.get(Calendar.HOUR_OF_DAY) * 60 +
                calendar.get(Calendar.MINUTE)

        val dayNames = mapOf(
            Calendar.MONDAY to "ПОНЕДЕЛЬНИК",
            Calendar.TUESDAY to "ВТОРНИК",
            Calendar.WEDNESDAY to "СРЕДА",
            Calendar.THURSDAY to "ЧЕТВЕРГ",
            Calendar.FRIDAY to "ПЯТНИЦА"
        )

        views.setTextViewText(
            R.id.widget_day,
            dayNames[day] ?: "ВЫХОДНОЙ"
        )

        val subjects = schedule[day]

        if (subjects == null) {
            views.setTextViewText(
                R.id.widget_title,
                "Сегодня выходной"
            )
            views.setTextViewText(
                R.id.widget_subject,
                "Отдыхай! ✨"
            )
            views.setTextViewText(
                R.id.widget_time,
                ""
            )
        } else {
            val lessons = subjects.mapIndexedNotNull {
                index, subject ->
                if (subject.isBlank()) null
                else Lesson(
                    subject,
                    times[index].first,
                    times[index].second
                )
            }

            val current = lessons.firstOrNull {
                now >= it.start && now < it.end
            }

            val next = lessons.firstOrNull {
                now < it.start
            }

            val lesson = current ?: next

            if (lesson == null) {
                views.setTextViewText(
                    R.id.widget_title,
                    "Уроки закончились"
                )
                views.setTextViewText(
                    R.id.widget_subject,
                    "Можно отдыхать!"
                )
                views.setTextViewText(
                    R.id.widget_time,
                    ""
                )
            } else {
                val number = subjects.indexOf(lesson.subject) + 1

                views.setTextViewText(
                    R.id.widget_title,
                    if (current != null)
                        "Сейчас идёт урок"
                    else
                        "Следующий урок №$number"
                )

                views.setTextViewText(
                    R.id.widget_subject,
                    lesson.subject
                )

                val start = "%02d:%02d".format(
                    lesson.start / 60,
                    lesson.start % 60
                )
                val end = "%02d:%02d".format(
                    lesson.end / 60,
                    lesson.end % 60
                )

                views.setTextViewText(
                    R.id.widget_time,
                    "$start — $end"
                )
            }
        }

        manager.updateAppWidget(id, views)
    }
}
