package com.example.widget;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.text.format.DateFormat;
import android.widget.RemoteViews;

import java.util.Date;

public class WeatherWidgetProvider extends AppWidgetProvider {

    public static final String ACTION_REFRESH = "com.example.widget.ACTION_REFRESH";

    private static final String CITY = "Оренбург";
    private static final String TEMP = "−3°C";
    private static final String DESC = "Ясно";

    @Override
    public void onUpdate(Context context, AppWidgetManager manager, int[] appWidgetIds) {
        for (int id : appWidgetIds) {
            RemoteViews views = buildViews(context);
            attachClickRefresh(context, views);
            manager.updateAppWidget(id, views);
        }
    }

    @Override
    public void onReceive(Context context, Intent intent) {
        super.onReceive(context, intent);
        if (ACTION_REFRESH.equals(intent.getAction())) {
            AppWidgetManager manager = AppWidgetManager.getInstance(context);
            int[] ids = manager.getAppWidgetIds(new ComponentName(context, WeatherWidgetProvider.class));
            for (int id : ids) {
                RemoteViews views = buildViews(context);
                attachClickRefresh(context, views);
                manager.updateAppWidget(id, views);
            }
        }
    }

    private RemoteViews buildViews(Context context) {
        RemoteViews views = new RemoteViews(context.getPackageName(), R.layout.widget_weather);
        views.setTextViewText(R.id.city, CITY);
        views.setTextViewText(R.id.temp, TEMP);
        views.setTextViewText(R.id.desc, DESC);

        String ts = DateFormat.getTimeFormat(context).format(new Date());
        views.setTextViewText(R.id.updated, context.getString(R.string.widget_updated) + " " + ts);
        return views;
    }

    private void attachClickRefresh(Context context, RemoteViews views) {
        Intent intent = new Intent(context, WeatherWidgetProvider.class).setAction(ACTION_REFRESH);
        PendingIntent pi = PendingIntent.getBroadcast(
                context,
                0,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        views.setOnClickPendingIntent(R.id.icon, pi);
        views.setOnClickPendingIntent(R.id.city, pi);
        views.setOnClickPendingIntent(R.id.temp, pi);
        views.setOnClickPendingIntent(R.id.desc, pi);
        views.setOnClickPendingIntent(R.id.updated, pi);
    }
}
