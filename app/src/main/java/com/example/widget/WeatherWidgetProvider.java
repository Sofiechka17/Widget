package com.example.widget;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.text.format.DateFormat;
import android.widget.RemoteViews;

import com.bumptech.glide.Glide;
import com.bumptech.glide.request.target.AppWidgetTarget;

import org.json.JSONObject;

import java.util.Date;

public class WeatherWidgetProvider extends AppWidgetProvider {

    public static final String ACTION_REFRESH = "com.example.widget.ACTION_REFRESH";

    @Override
    public void onUpdate(Context context, AppWidgetManager appWidgetManager, int[] appWidgetIds) {
        for (int appWidgetId : appWidgetIds) {
            updateAppWidget(context, appWidgetManager, appWidgetId);
        }
    }

    static void updateAppWidget(final Context context,
                                final AppWidgetManager appWidgetManager,
                                final int appWidgetId) {

        final RemoteViews views = new RemoteViews(context.getPackageName(),
                R.layout.widget_weather);

        // Используем анонимный класс для получения данных
        new ConnectFetch(context, "Orenburg", new OnConnectionCompleteListener() {
            @Override
            public void onSuccess(JSONObject response) {
                renderWeather(response, context, views, appWidgetId);
                pushWidgetUpdate(context, views); // Добавлен вызов
            }

            @Override
            public void onFail(String message) {
                views.setTextViewText(R.id.details_field, "Ошибка");
                pushWidgetUpdate(context, views); // Добавлен вызов
            }
        });

        // Обновляем виджет сразу
        appWidgetManager.updateAppWidget(appWidgetId, views);
    }

    public static void pushWidgetUpdate(Context context, RemoteViews rv) {
        ComponentName myWidget = new ComponentName(context, WeatherWidgetProvider.class);
        AppWidgetManager manager = AppWidgetManager.getInstance(context);
        manager.updateAppWidget(myWidget, rv);
    }

    public static void renderWeather(JSONObject json, Context context, RemoteViews remoteViews, int appWidgetId) {
        try {
            AppWidgetTarget appWidgetTarget = new AppWidgetTarget(
                    context, remoteViews, R.id.weather_icon, appWidgetId
            );

            Glide.with(context.getApplicationContext())
                    .load(ConnectFetch.getIconUrl(json))
                    .asBitmap()
                    .into(appWidgetTarget);

            remoteViews.setTextViewText(R.id.details_field,
                    StaticWeatherAnalyze.getTemperatureField(json));

            pushWidgetUpdate(context, remoteViews);
        } catch(Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void onReceive(Context context, Intent intent) {
        super.onReceive(context, intent);
        if (ACTION_REFRESH.equals(intent.getAction())) {
            AppWidgetManager appWidgetManager = AppWidgetManager.getInstance(context);
            ComponentName thisAppWidget = new ComponentName(context.getPackageName(),
                    WeatherWidgetProvider.class.getName());
            int[] appWidgetIds = appWidgetManager.getAppWidgetIds(thisAppWidget);
            onUpdate(context, appWidgetManager, appWidgetIds);
        }
    }
}