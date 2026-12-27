package com.kogdazhedomoi;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.os.SystemClock;
import android.widget.RemoteViews;
import java.util.Calendar;

public class WidgetBaseProvider extends AppWidgetProvider {
    static final String ACTION_TICK = "com.kogdazhedomoi.WIDGET_TICK";

    static final String[][][] LESSONS = {
        {
            {"08:00","08:30","Разговоры о важном","36"},
            {"08:40","09:25","Информатика","20"},
            {"09:35","10:20","Английский","2"},
            {"10:45","11:30","Биология","3"},
            {"11:45","12:30","Литература","22"},
            {"12:50","13:35","История","7"},
            {"13:45","14:30","Музыка","36"}
        },
        {
            {"08:00","08:45","Английский","12"},
            {"08:55","09:40","Русский язык","22"},
            {"10:00","10:45","Алгебра","35"},
            {"11:00","11:45","Алгебра","35"},
            {"12:00","12:45","Труд","9"},
            {"13:05","13:50","Физика","19"}
        },
        {
            {"08:00","08:45","Русский язык","22"},
            {"08:55","09:40","Физкультура","Спортзал"},
            {"10:00","10:45","География","23"},
            {"11:00","11:45","Русский язык","22"},
            {"12:00","12:45","Вероятность","35"},
            {"13:05","13:50","История","7"},
            {"14:00","14:45","Труд","9"}
        },
        {
            {"08:00","08:45","Английский","22"},
            {"08:55","09:40","История","7"},
            {"10:00","10:45","Алгебра","35"},
            {"11:00","11:45","Русский язык","22"},
            {"12:00","12:45","Физкультура","Спортзал"},
            {"13:05","13:50","Литература","22"}
        },
        {
            {"08:00","08:45","Геометрия","35"},
            {"08:55","09:40","Русский пр.","22"},
            {"10:00","10:45","Физика","19"},
            {"11:00","11:45","В мире литературы","22"},
            {"12:00","12:45","География","23"},
            {"13:05","13:50","ИЗО","36"},
            {"14:00","14:45","Геометрия","35"}
        }
    };

    @Override public void onUpdate(Context context, AppWidgetManager manager, int[] ids) {
        super.onUpdate(context, manager, ids);
        refreshAll(context);
        schedule(context);
    }

    @Override public void onReceive(Context context, Intent intent) {
        super.onReceive(context, intent);
        if (ACTION_TICK.equals(intent.getAction())) refreshAll(context);
    }

    @Override public void onDeleted(Context context, int[] ids) {
        super.onDeleted(context, ids);
        AppWidgetManager manager = AppWidgetManager.getInstance(context);
        if (manager.getAppWidgetIds(new ComponentName(context, SmallWidgetProvider.class)).length == 0
                && manager.getAppWidgetIds(new ComponentName(context, WideWidgetProvider.class)).length == 0) cancel(context);
    }

    static void refreshAll(Context context) {
        AppWidgetManager manager = AppWidgetManager.getInstance(context);
        update(context, manager, manager.getAppWidgetIds(new ComponentName(context, SmallWidgetProvider.class)), false);
        update(context, manager, manager.getAppWidgetIds(new ComponentName(context, WideWidgetProvider.class)), true);
    }

    private static void update(Context context, AppWidgetManager manager, int[] ids, boolean wide) {
        for (int id : ids) {
            RemoteViews views = new RemoteViews(context.getPackageName(), wide ? R.layout.widget_wide : R.layout.widget_small);
            Calendar now = Calendar.getInstance();
            int day = now.get(Calendar.DAY_OF_WEEK) - Calendar.MONDAY;
            int minute = now.get(Calendar.HOUR_OF_DAY) * 60 + now.get(Calendar.MINUTE);
            String themeSubject = "";
            String pattern = "";\n            int lessonProgress = 0;\n            int dayProgress = 0;\n            int bgColor = 0xFFE9E3F5;\n            int accentColor = 0xFF7655A6;
            String[] dayNames = {"ПОНЕДЕЛЬНИК", "ВТОРНИК", "СРЕДА", "ЧЕТВЕРГ", "ПЯТНИЦА"};
            views.setTextViewText(R.id.widget_day, (day >= 0 && day < 5) ? dayNames[day] : "ШКОЛЬНЫЕ КАНИКУЛЫ");
            if (day < 0 || day > 4) {
                views.setTextViewText(R.id.widget_subject, "УРААА! ВЫХОДНЫЕ!");
                views.setTextViewText(R.id.widget_time, "Можно отдыхать 🏠");
                views.setTextViewText(R.id.widget_countdown, "Свобода!");
                views.setTextViewText(R.id.widget_room, "");
                views.setTextViewText(R.id.widget_next, "");\n                lessonProgress = 100; dayProgress = 100;\n                bgColor = 0xFFDDF3E5; accentColor = 0xFF27845B;
            } else {
                String[][] lessons = LESSONS[day];
                int selected = -1;
                boolean active = false;
                for (int i = 0; i < lessons.length; i++) {
                    int start = toMinutes(lessons[i][0]), end = toMinutes(lessons[i][1]);
                    if (minute >= start && minute < end) { selected = i; active = true; break; }
                    if (minute < start) { selected = i; break; }
                }

                if (selected == -1) {
                    int lastEnd = toMinutes(lessons[lessons.length - 1][1]);
                    views.setTextViewText(R.id.widget_subject, minute >= lastEnd + 5 ? "УРААА, СВОБОДА!" : "Уроки закончились!");
                    views.setTextViewText(R.id.widget_time, "Домой! 🏠");
                    views.setTextViewText(R.id.widget_countdown, "До завтра");
                    views.setTextViewText(R.id.widget_room, "");
                    views.setTextViewText(R.id.widget_next, "");\n                    lessonProgress = 100; dayProgress = 100;\n                    bgColor = 0xFFDDF3E5; accentColor = 0xFF27845B;
                } else {
                    String[] lesson = lessons[selected];
                    themeSubject = lesson[2];
                    pattern = patternFor(themeSubject);
                    int start = toMinutes(lesson[0]), end = toMinutes(lesson[1]);
                    lessonProgress = active ? Math.max(0, Math.min(100, (minute - start) * 100 / Math.max(1, end - start))) : 0;
                    int totalDuration = 0, elapsedDuration = 0;
                    for (String[] item : lessons) {
                        int a = toMinutes(item[0]), b = toMinutes(item[1]);
                        totalDuration += b - a;
                        if (minute >= b) elapsedDuration += b - a;
                        else if (minute > a) elapsedDuration += minute - a;
                    }
                    dayProgress = Math.max(0, Math.min(100, elapsedDuration * 100 / Math.max(1, totalDuration)));
                    int target = active ? end : start;
                    int left = Math.max(0, target - minute);
                    int[] colors = colorsFor(themeSubject);
                    bgColor = colors[0]; accentColor = colors[1];
                    views.setTextViewText(R.id.widget_subject, (active ? "Сейчас: " : "Дальше: ") + lesson[2]);
                    views.setTextViewText(R.id.widget_time, lesson[0] + "–" + lesson[1]);
                    views.setTextViewText(R.id.widget_countdown, active ? "До конца " + left + " мин" : "Начало через " + left + " мин");
                    views.setTextViewText(R.id.widget_room, "Кабинет: " + lesson[3]);

                    int next = selected + 1;
                    if (next < lessons.length) {
                        String[] upcoming = lessons[next];
                        views.setTextViewText(R.id.widget_next, (active ? "СЛЕДУЮЩИЙ: " : "ПОТОМ: ") + upcoming[2] + " · " + upcoming[0] + " · каб. " + upcoming[3]);
                    } else {
                        views.setTextViewText(R.id.widget_next, "Это последний урок на сегодня");
                    }
                }
            }

            views.setInt(R.id.widget_root, "setBackgroundColor", bgColor);
            views.setTextColor(R.id.widget_day, accentColor);
            views.setTextColor(R.id.widget_subject, 0xFF252039);
            views.setTextColor(R.id.widget_time, 0xFF4D4262);
            views.setTextColor(R.id.widget_countdown, accentColor);
            views.setTextColor(R.id.widget_room, 0xFF4D4262);
            views.setTextColor(R.id.widget_next, 0xFF4D4262);
            views.setTextColor(R.id.widget_pattern, accentColor);
            views.setTextViewText(R.id.widget_pattern, pattern);
            views.setProgressBar(R.id.widget_lesson_progress, 100, lessonProgress, false);
            views.setProgressBar(R.id.widget_day_progress, 100, dayProgress, false);
            views.setTextViewText(R.id.widget_day_progress_label, "День: " + dayProgress + "%");
            views.setTextViewText(R.id.widget_lesson_progress_label, "Урок: " + lessonProgress + "%");
            manager.updateAppWidget(id, views);
        }
    }



    private static int[] colorsFor(String subject) {
        if (subject.contains("Физ")) return new int[]{0xFFDCEEFF,0xFF347CB8};
        if (subject.contains("Алг") || subject.contains("Геом") || subject.contains("Вероят")) return new int[]{0xFFE9DEFF,0xFF7650B5};
        if (subject.contains("Биол")) return new int[]{0xFFDDF3E2,0xFF398653};
        if (subject.contains("Геог")) return new int[]{0xFFD9F0E9,0xFF268777};
        if (subject.contains("Информ")) return new int[]{0xFFDCEFEF,0xFF267E83};
        if (subject.contains("Ист")) return new int[]{0xFFFFE8D5,0xFFB56A35};
        if (subject.contains("Литера") || subject.contains("Рус")) return new int[]{0xFFFFE3E9,0xFFB34F70};
        if (subject.contains("Музы")) return new int[]{0xFFFFE6F4,0xFFAD4E91};
        if (subject.contains("Англ")) return new int[]{0xFFE0E8FF,0xFF4D68B5};
        if (subject.contains("ИЗО")) return new int[]{0xFFFFE8D9,0xFFB86D45};
        if (subject.contains("Труд")) return new int[]{0xFFE7E8EC,0xFF626C7A};
        return new int[]{0xFFE9E3F5,0xFF7655A6};
    }
\n    private static String patternFor(String subject) {
        if (subject.contains("Алг") || subject.contains("Геом") || subject.contains("Вероят"))
            return "a² + b² = c²     x = (−b ± √D) / 2a\n∑xᵢ   π ≈ 3,14   √49 = 7   3x + 5 = 20";
        if (subject.contains("Физ"))
            return "F = ma     v = s / t     E = mc²\n⚛  λν = c     P = A / t";
        if (subject.contains("Биол"))
            return "DNA  •  клетка  •  митоз  •  ДНК";
        if (subject.contains("Информ"))
            return "01 10 11 00     { code(); }     </>";
        if (subject.contains("Геог"))
            return "N ↑     экватор ─── меридиан     🌍";
        if (subject.contains("Ист"))
            return "⌛  даты  •  эпохи  •  события  •  хроника";
        if (subject.contains("Литера") || subject.contains("Рус"))
            return "❝ слово • сюжет • глава • строфа ❞";
        if (subject.contains("Музы"))
            return "♪  ♫  ♬     do · re · mi · fa";
        if (subject.contains("Англ"))
            return "A B C   •   words   •   grammar   •   hello!";
        if (subject.contains("ИЗО"))
            return "△  ○  ◇     палитра  •  эскиз  •  цвет";
        if (subject.contains("Труд"))
            return "✂  проект  •  чертёж  •  мастерская";
        return "✦  учись красиво  •  мечтай смело  ✦";
    }

    private static int toMinutes(String time) {
        String[] p = time.split(":");
        return Integer.parseInt(p[0]) * 60 + Integer.parseInt(p[1]);
    }

    private static void schedule(Context context) {
        AlarmManager am = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        Intent i = new Intent(context, SmallWidgetProvider.class).setAction(ACTION_TICK);
        PendingIntent pi = PendingIntent.getBroadcast(context, 7041, i, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        am.setInexactRepeating(AlarmManager.ELAPSED_REALTIME, SystemClock.elapsedRealtime() + 60000, 60000, pi);
    }

    private static void cancel(Context context) {
        Intent i = new Intent(context, SmallWidgetProvider.class).setAction(ACTION_TICK);
        PendingIntent pi = PendingIntent.getBroadcast(context, 7041, i, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        AlarmManager am = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        am.cancel(pi);
    }
}