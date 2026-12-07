package com.scripturepath.app.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.scripturepath.app.MainActivity
import com.scripturepath.app.R
import com.scripturepath.app.data.db.BibleCharacterSeed
import com.scripturepath.app.data.learning.HeroLearningCatalog
import java.util.Calendar

class DailyVerseWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        val heroes = BibleCharacterSeed.characters
        if (heroes.isEmpty()) return
        val daySeed = Calendar.getInstance().get(Calendar.DAY_OF_YEAR)
        val hero = heroes[daySeed % heroes.size]
        val pack = HeroLearningCatalog.getPack(hero.id)

        val verseText = pack?.memoryVerseText
            ?: hero.lifeLesson
        val footerText = if (pack != null) {
            "${pack.memoryVerseRef} • Hero: ${hero.name}"
        } else {
            "${hero.bookAndChapter} • ${hero.name}"
        }

        val launchIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            2001,
            launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        appWidgetIds.forEach { widgetId ->
            val views = RemoteViews(context.packageName, R.layout.widget_daily_verse).apply {
                setTextViewText(R.id.widget_header, "ScripturePath • Daily Verse")
                setTextViewText(R.id.widget_verse, "\"$verseText\"")
                setTextViewText(R.id.widget_footer, footerText)
                setOnClickPendingIntent(R.id.widget_root, pendingIntent)
            }
            appWidgetManager.updateAppWidget(widgetId, views)
        }
    }
}
