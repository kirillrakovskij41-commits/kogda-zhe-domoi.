package com.kogdazhedomoi;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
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
        ensureUpdates(context);
    }

    @Override public void onEnabled(Context context) {
        super.onEnabled(context);
        ensureUpdates(context);
    }

    @Override public void onAppWidgetOptionsChanged(Context context, AppWidgetManager manager, int appWidgetId, android.os.Bundle newOptions) {
        super.onAppWidgetOptionsChanged(context, manager, appWidgetId, newOptions);
        refreshAll(context);
    }

    @Override public void onDisabled(Context context) {
        super.onDisabled(context);
        AppWidgetManager manager = AppWidgetManager.getInstance(context);
        if (manager.getAppWidgetIds(new ComponentName(context, SmallWidgetProvider.class)).length == 0
                && manager.getAppWidgetIds(new ComponentName(context, WideWidgetProvider.class)).length == 0) {
            cancel(context);
        }
    }

    static void ensureUpdates(Context context) {
        refreshAll(context);
        schedule(context);
    }

    @Override public void onReceive(Context context, Intent intent) {
        super.onReceive(context, intent);
        if (intent != null) {
            String action = intent.getAction();
            if (ACTION_TICK.equals(action)) {
                refreshAll(context);
                schedule(context);
            } else if (Intent.ACTION_TIME_CHANGED.equals(action) || Intent.ACTION_TIMEZONE_CHANGED.equals(action)) {
                ensureUpdates(context);
            }
        }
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
            int calendarDay = now.get(Calendar.DAY_OF_WEEK);
            int day = calendarDay - Calendar.MONDAY;
            int hour = now.get(Calendar.HOUR_OF_DAY);
            boolean previewTomorrow = calendarDay == Calendar.SUNDAY || hour >= 22 || hour < 6;
            if (previewTomorrow) {
                if (calendarDay == Calendar.SUNDAY || calendarDay == Calendar.SATURDAY) day = 0;
                else if (hour >= 22) day = (day + 1) % 5;
                else day = Math.max(0, day);
            }
            int secondOfMinute = now.get(Calendar.SECOND);
            String clockText = String.format(java.util.Locale.getDefault(), "%02d:%02d:%02d",
                    now.get(Calendar.HOUR_OF_DAY), now.get(Calendar.MINUTE), now.get(Calendar.SECOND));
            long mascotCycle = System.currentTimeMillis() / 120000L;
            long mascotPhase = System.currentTimeMillis() % 120000L;
            boolean mascotPeek = mascotPhase < 32000L;
            float mascotProgress = mascotPhase < 2200L ? mascotPhase / 2200f
                    : mascotPhase > 29800L ? (32000L - mascotPhase) / 2200f : 1f;
            mascotProgress = Math.max(0f, Math.min(1f, mascotProgress));
            float mascotOffset = (1f - mascotProgress) * 58f * context.getResources().getDisplayMetrics().density;
            String[] mascotPhrases = {"ЕЩЁ ЧУТЬ-ЧУТЬ! 🍌", "ДЕРЖИМ КУРС ДОМОЙ!", "Я СЛЕЖУ ЗА ЗВОНКОМ!", "СВОБОДА БЛИЖЕ!", "БРО, ТЫ СПРАВИШЬСЯ!"};
            String mascotPhrase = mascotPhrases[(int)(mascotCycle % mascotPhrases.length)];
            int minute = previewTomorrow ? 0 : hour * 60 + now.get(Calendar.MINUTE);
            String themeSubject = "";
            String pattern = "";
            int lessonProgress = 0;
            int remainingProgress = 0;
            int remainingMinutes = 0;
            boolean active = false;
            int dayProgress = 0;
            int bgColor = 0xFFE9E3F5;
            int accentColor = 0xFF7655A6;
            android.content.SharedPreferences widgetPrefs = context.getSharedPreferences("widget_settings", Context.MODE_PRIVATE);
            boolean darkWidgets = widgetPrefs.getBoolean("dark_widgets", false);
            boolean autoPatterns = widgetPrefs.getBoolean("auto_patterns", true);
            int patternIntensity = widgetPrefs.getInt("pattern_intensity", 1);
            int visualTheme = widgetPrefs.getInt("visual_theme", 0);
            int neonColor = widgetPrefs.getInt("neon_color", 0xFF00D9FF);
            String[] dayNames = {"ПОНЕДЕЛЬНИК", "ВТОРНИК", "СРЕДА", "ЧЕТВЕРГ", "ПЯТНИЦА"};
            views.setTextViewText(R.id.widget_day, (day >= 0 && day < 5) ? (previewTomorrow ? "ЗАВТРА · " : "") + dayNames[day] : "ШКОЛЬНЫЕ КАНИКУЛЫ");
            if (day < 0 || day > 4) {
                if (autoPatterns) pattern = "✦  СВОБОДА!  ✦\\n☁ домой  •  отдых  •  перезагрузка ☁";
                views.setTextViewText(R.id.widget_subject, "УРААА! ВЫХОДНЫЕ!");
                views.setTextViewText(R.id.widget_time, "Можно отдыхать 🏠");
                views.setTextViewText(R.id.widget_countdown, "Свобода!");
                views.setTextViewText(R.id.widget_room, "");
                views.setTextViewText(R.id.widget_next, "");
                lessonProgress = 100; remainingProgress = 0; remainingMinutes = 0; dayProgress = 100;
                bgColor = darkWidgets ? 0xFF172B24 : 0xFFDDF3E5; accentColor = darkWidgets ? 0xFF8ED8AD : 0xFF27845B;
            } else {
                String[][] lessons = lessonsForDay(context, day);
                if (lessons.length == 0) lessons = new String[][]{{"08:00", "08:01", "В этот день нет уроков", ""}};
                int selected = -1;
                active = false;
                for (int i = 0; i < lessons.length; i++) {
                    int start = toMinutes(lessons[i][0]), end = toMinutes(lessons[i][1]);
                    if (minute >= start && minute < end) { selected = i; active = true; break; }
                    if (minute < start) { selected = i; break; }
                }

                if (selected == -1) {
                    if (autoPatterns) pattern = "✦  СВОБОДА!  ✦\\n★  уроки позади  •  пора домой  ★";
                    int lastEnd = toMinutes(lessons[lessons.length - 1][1]);
                    views.setTextViewText(R.id.widget_subject, minute >= lastEnd + 5 ? "УРААА, СВОБОДА!" : "Уроки закончились!");
                    views.setTextViewText(R.id.widget_time, "Домой! 🏠");
                    views.setTextViewText(R.id.widget_countdown, "До завтра");
                    views.setTextViewText(R.id.widget_room, "");
                    views.setTextViewText(R.id.widget_next, "");
                    lessonProgress = 100; dayProgress = 100;
                    bgColor = darkWidgets ? 0xFF172B24 : 0xFFDDF3E5; accentColor = darkWidgets ? 0xFF8ED8AD : 0xFF27845B;
                } else {
                    String[] lesson = lessons[selected];
                    boolean onBreak = !active && selected > 0
                            && minute >= toMinutes(lessons[selected - 1][1])
                            && minute < toMinutes(lesson[0]);
                    themeSubject = onBreak ? "Перемена" : lesson[2];
                    pattern = autoPatterns ? patternFor(themeSubject, patternIntensity) : "";
                    int start = toMinutes(lesson[0]), end = toMinutes(lesson[1]);
                    int nowSeconds = minute * 60 + secondOfMinute;
                    int startSeconds = start * 60;
                    int endSeconds = end * 60;
                    int durationSeconds = Math.max(1, endSeconds - startSeconds);
                    int elapsedSeconds = nowSeconds - startSeconds;
                    int secondsLeft = endSeconds - nowSeconds;
                    lessonProgress = active ? Math.max(0, Math.min(100, elapsedSeconds * 100 / durationSeconds)) : 0;
                    remainingMinutes = active ? Math.max(0, (secondsLeft + 59) / 60) : 0;
                    remainingProgress = active ? Math.max(0, Math.min(100, secondsLeft * 100 / durationSeconds)) : 0;
                    int firstStart = toMinutes(lessons[0][0]);
                    int lastEnd = toMinutes(lessons[lessons.length - 1][1]);
                    dayProgress = Math.max(0, Math.min(100,
                            (minute - firstStart) * 100 / Math.max(1, lastEnd - firstStart)));
                    int targetSeconds = (active ? end : start) * 60;
                    int leftSeconds = Math.max(0, targetSeconds - nowSeconds);
                    int[] colors = colorsFor(themeSubject, darkWidgets);
                    bgColor = colors[0]; accentColor = colors[1];
                    if (visualTheme == 0) {
                        bgColor = darkWidgets ? 0xFF202833 : 0xFFE8EDF2;
                        accentColor = darkWidgets ? 0xFF9AAFC1 : 0xFF63798C;
                    } else if (visualTheme == 1) {
                        bgColor = darkWidgets ? 0xFF2D241A : 0xFFFFF0D4;
                        accentColor = darkWidgets ? 0xFFFFC45E : 0xFFBD7A1D;
                    } else if (visualTheme == 2) {
                        bgColor = 0xFF0D1328;
                        accentColor = neonColor;
                    } else if (visualTheme == 5) {
                        bgColor = 0xFF080D24;
                        accentColor = 0xFFB8A8FF;
                    }
                    views.setTextViewText(R.id.widget_subject, previewTomorrow
                            ? "Завтра: " + lesson[2]
                            : onBreak ? "Перемена ☁️"
                            : (active ? "Сейчас: " : "Дальше: ") + lesson[2]);
                    views.setTextViewText(R.id.widget_time, onBreak
                            ? lessons[selected - 1][1] + "–" + lesson[0]
                            : lesson[0] + "–" + lesson[1]);
                    views.setTextViewText(R.id.widget_countdown, previewTomorrow
                            ? "План на следующий день"
                            : onBreak ? "До конца перемены " + formatRemaining(leftSeconds)
                            : active ? "До конца урока " + formatRemaining(leftSeconds)
                            : "До начала " + formatRemaining(leftSeconds));
                    views.setTextViewText(R.id.widget_room, onBreak ? "Следующий кабинет: " + lesson[3] : "Кабинет: " + lesson[3]);

                    int next = active ? selected + 1 : selected;
                    if (next < lessons.length) {
                        String[] upcoming = lessons[next];
                        String detail = "Следующий урок: " + upcoming[2] + " · каб. " + upcoming[3] + " · " + upcoming[0];
                        if (active) {
                            int breakMinutes = Math.max(0, toMinutes(upcoming[0]) - end);
                            detail += "  |  Перемена " + breakMinutes + " мин (" + lesson[1] + "–" + upcoming[0] + ")";
                        } else if (onBreak) {
                            detail += "  |  Перемена до " + upcoming[0];
                        }
                        views.setTextViewText(R.id.widget_next, detail);
                    } else {
                        views.setTextViewText(R.id.widget_next, "Это последний урок на сегодня");
                    }
                }
            }

            Intent openApp = new Intent(context, MainActivity.class);
            openApp.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
            PendingIntent openPending = PendingIntent.getActivity(context, 8100 + id, openApp,
                    PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
            views.setOnClickPendingIntent(R.id.widget_root, openPending);
            int widgetBackground = visualTheme == 5 ? R.drawable.widget_bg_space
                    : darkWidgets ? R.drawable.widget_bg_dark
                    : visualTheme == 0 ? R.drawable.widget_bg_blue
                    : visualTheme == 1 ? R.drawable.widget_bg_peach
                    : visualTheme == 2 ? R.drawable.widget_bg_dark
                    : visualTheme == 3 ? R.drawable.widget_bg_green
                    : R.drawable.widget_bg_purple;
            views.setInt(R.id.widget_root, "setBackgroundResource", widgetBackground);
            views.setTextViewText(R.id.widget_clock, clockText);
            String freedomText;
            if (day < 0 || day > 4) {
                freedomText = "СВОБОДА! 🎉";
            } else if (previewTomorrow) {
                freedomText = "До свободы · расписание";
            } else {
                String[][] freedomLessons = lessonsForDay(context, day);
                if (freedomLessons.length == 0) {
                    freedomText = "Свобода!";
                } else {
                    int freedomEnd = toMinutes(freedomLessons[freedomLessons.length - 1][1]) * 60;
                    int nowSeconds = hour * 3600 + now.get(Calendar.MINUTE) * 60 + secondOfMinute;
                    int secondsToFreedom = freedomEnd - nowSeconds;
                    freedomText = secondsToFreedom <= 0 ? "СВОБОДА! 🎉" : "До свободы " + String.format(java.util.Locale.getDefault(), "%02d:%02d", secondsToFreedom / 3600, (secondsToFreedom % 3600) / 60);
                }
            }
            views.setTextViewText(R.id.widget_freedom_label, freedomText);
            views.setTextViewText(R.id.widget_bananych, mascotPhrase);
            views.setViewVisibility(R.id.widget_bananych, mascotPeek ? android.view.View.VISIBLE : android.view.View.GONE);
            views.setViewVisibility(R.id.widget_mascot, mascotPeek ? android.view.View.VISIBLE : android.view.View.GONE);
            views.setFloat(R.id.widget_mascot, "setTranslationX", mascotOffset);
            views.setFloat(R.id.widget_mascot, "setAlpha", mascotProgress);
            views.setFloat(R.id.widget_bananych, "setTranslationX", mascotOffset);
            views.setFloat(R.id.widget_bananych, "setAlpha", mascotProgress);
            android.os.BatteryManager batteryManager = (android.os.BatteryManager) context.getSystemService(Context.BATTERY_SERVICE);
            int batteryLevel = batteryManager == null ? -1 : batteryManager.getIntProperty(android.os.BatteryManager.BATTERY_PROPERTY_CAPACITY);
            views.setTextViewText(R.id.widget_battery, batteryLevel >= 0 ? "▰  " + batteryLevel + "%" : "▰  --%");
            if (!wide) {
                views.setViewVisibility(R.id.widget_next, android.view.View.GONE);
                views.setViewVisibility(R.id.widget_pattern, android.view.View.GONE);
                views.setViewVisibility(R.id.widget_day_progress_label, android.view.View.GONE);
                views.setViewVisibility(R.id.widget_day_progress, android.view.View.GONE);
            }
            boolean darkSurface = darkWidgets || visualTheme == 5 || visualTheme == 2;
            int mainText = darkSurface ? 0xFFF0ECFA : 0xFF252039;
            int secondaryText = darkSurface ? 0xFFBEB5D0 : 0xFF4D4262;
            views.setTextColor(R.id.widget_day, accentColor);
            views.setTextColor(R.id.widget_clock, accentColor);
            views.setTextColor(R.id.widget_freedom_label, accentColor);
            views.setTextColor(R.id.widget_battery, darkSurface ? 0xFFE8E8F2 : 0xFF4A5360);
            views.setTextColor(R.id.widget_subject, mainText);
            views.setTextColor(R.id.widget_time, secondaryText);
            views.setTextColor(R.id.widget_countdown, accentColor);
            views.setTextColor(R.id.widget_room, secondaryText);
            views.setTextColor(R.id.widget_next, secondaryText);
            views.setTextColor(R.id.widget_pattern, accentColor);
            views.setTextColor(R.id.widget_lesson_progress_label, secondaryText);
            views.setTextColor(R.id.widget_day_progress_label, secondaryText);
            views.setTextViewText(R.id.widget_pattern, pattern);
            views.setViewVisibility(R.id.widget_pattern, pattern.isEmpty() ? android.view.View.GONE : android.view.View.VISIBLE);
            views.setFloat(R.id.widget_pattern, "setAlpha", patternIntensity == 0 ? 0.42f : patternIntensity == 1 ? 0.68f : 0.92f);
            views.setProgressBar(R.id.widget_lesson_progress, 100, lessonProgress, false);
            views.setProgressBar(R.id.widget_day_progress, 100, dayProgress, false);
            views.setTextViewText(R.id.widget_day_progress_label, "Прогресс учебного дня: " + dayProgress + "%");
            views.setTextViewText(R.id.widget_lesson_progress_label, active ? "До конца урока: " + formatRemaining(remainingMinutes * 60) : "Урок: " + lessonProgress + "%");
            manager.updateAppWidget(id, views);
        }
    }




    private static String[][] lessonsForDay(Context context, int day) {
        String[][] fallback = new String[LESSONS.length][];
        for (int d = 0; d < LESSONS.length; d++) {
            fallback[d] = new String[LESSONS[d].length];
            for (int i = 0; i < LESSONS[d].length; i++) {
                String[] item = LESSONS[d][i];
                fallback[d][i] = item[0] + "–" + item[1] + " | " + item[2] + " | " + item[3];
            }
        }
        String[][] saved = ScheduleStore.load(context, fallback);
        if (day < 0 || day >= saved.length || saved[day] == null) return new String[0][4];
        String[][] result = new String[saved[day].length][4];
        for (int i = 0; i < saved[day].length; i++) {
            String entry = saved[day][i] == null ? "" : saved[day][i];
            String[] parts = entry.split("\\|", -1);
            String time = parts.length > 0 ? parts[0].trim().replace('—','–') : "";
            String[] times = time.split("–", -1);
            String start = times.length > 0 ? times[0].trim() : "";
            String end = times.length > 1 ? times[1].trim() : "";
            if (!validTime(start) || !validTime(end) || toMinutes(end) <= toMinutes(start)) {
                start = "08:00";
                end = "08:45";
            }
            result[i][0] = start;
            result[i][1] = end;
            result[i][2] = parts.length > 1 && !parts[1].trim().isEmpty() ? parts[1].trim() : "Урок";
            result[i][3] = parts.length > 2 ? parts[2].trim().replace("каб.","").trim() : "";
        }
        return result;
    }

    private static int[] colorsFor(String subject, boolean dark) {
        if (subject.contains("Перемен")) return dark
                ? new int[]{0xFF202A3D, 0xFF9CB8E8}
                : new int[]{0xFFE4EEFF, 0xFF6486C5};
        if (dark) {
            if (subject.contains("Физ")) return new int[]{0xFF14283A,0xFF77B8F0};
            if (subject.contains("Алг") || subject.contains("Геом") || subject.contains("Вероят")) return new int[]{0xFF261D38,0xFFC0A0FF};
            if (subject.contains("Биол")) return new int[]{0xFF172D20,0xFF8BD49C};
            if (subject.contains("Геог")) return new int[]{0xFF142D2A,0xFF75CDBB};
            if (subject.contains("Информ")) return new int[]{0xFF152B30,0xFF7ACBD1};
            if (subject.contains("Ист")) return new int[]{0xFF38251B,0xFFFFB77F};
            if (subject.contains("Литера") || subject.contains("Рус")) return new int[]{0xFF38202A,0xFFFF9FB9};
            if (subject.contains("Музы")) return new int[]{0xFF351D32,0xFFF29BD5};
            if (subject.contains("Англ")) return new int[]{0xFF1D2540,0xFF9EB5FF};
            if (subject.contains("ИЗО")) return new int[]{0xFF38251C,0xFFFFB58B};
            if (subject.contains("Труд")) return new int[]{0xFF272A31,0xFFB8C1D0};
            return new int[]{0xFF242033,0xFFC0A0FF};
        }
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

    private static String patternFor(String subject, int intensity) {
        String[] lines;
        if (subject.contains("Перемен")) lines = new String[]{"☁     ✦       ☁     ✧", "☆       ☁       ☆", "≈≈  лёгкий ветер  ≈≈"};
        else if (subject.contains("Алг")) lines = new String[]{"y = 2x + 3  •  x² − 9 = 0", "(a+b)²=a²+2ab+b²  •  D=b²−4ac", "√81=9  •  ∑xᵢ  •  3x=15 → x=5"};
        else if (subject.contains("Геом")) lines = new String[]{"△ ABC  •  ∠A+∠B+∠C=180°", "a²+b²=c²  •  π≈3,14  •  S=πr²", "⊥  ∥  ◇  •  медиана  •  биссектриса"};
        else if (subject.contains("Вероят")) lines = new String[]{"P(A)=m/n  •  шанс  •  событие", "0≤P≤1  •  дерево вариантов", "монета: ½  •  кубик: ⅙"};

        else if (subject.contains("Физ")) lines = new String[]{"F=ma  •  E=mc²  •  v=s/t", "λν=c  •  a=Δv/Δt  •  ∑F=0", "⚡  I=U/R  •  P=A/t  •  ⚛"};
        else if (subject.contains("Биол")) lines = new String[]{"🧬 ДНК  •  клетка  •  ядро  •  митоз", "❧ лист  •  хлоропласт  •  молекула", "A–T  /  G–C  •  жизнь в деталях"};
        else if (subject.contains("Информ")) lines = new String[]{"0101 1010 0011  •  { code(); }", "if (x > 0)  •  алгоритм  •  0xFF", "⌘  input → process → output"};
        else if (subject.contains("Геог")) lines = new String[]{"🌍 N ↑  •  экватор  •  меридиан", "широта φ  /  долгота λ", "23°26′  •  климат  •  материки"};
        else if (subject.contains("Ист")) lines = new String[]{"⌛  862  •  988  •  1242  •  1380", "▥ летопись  •  свиток  •  эпоха", "I  II  III  IV  V  •  дата → событие"};
        else if (subject.contains("Литера")) lines = new String[]{"❝ Читайте — и узнавайте мир ❞", "Пушкин  •  Толстой  •  Чехов", "слово ✒ сюжет  •  строфа  •  образ"};
        else if (subject.contains("Рус")) lines = new String[]{"Сущ.  •  глагол  •  прилагательное", "подлежащее + сказуемое = основа", "❝ Слово — дело великое ❞  •  орфография"};
        else if (subject.contains("Музы")) lines = new String[]{"♪  ♫  ♬   𝄞  •  do re mi fa", "ритм  /  мелодия  /  гармония", "♩  ♪  ♫  — музыка вокруг"};
        else if (subject.contains("Англ")) lines = new String[]{"A B C  •  words  •  grammar", "Present Simple  •  verb  •  noun", "Hello!  •  learn a little every day"};
        else if (subject.contains("ИЗО")) lines = new String[]{"△  ○  ◇  •  палитра  •  эскиз", "RGB  •  свет  •  композиция", "✦  цвет рождает настроение  ✦"};
        else if (subject.contains("Труд")) lines = new String[]{"✂  проект  •  чертёж  •  мастерская", "линия  •  размер  •  материал", "⚙  придумай → создай → проверь"};
        else if (subject.contains("Физк")) lines = new String[]{"🏃  движение  •  сила  •  скорость", "v = s/t  •  разминка  •  команда", "★  быстрее  /  выше  /  сильнее"};
        else lines = new String[]{"✦  знания открывают двери  ✦", "шаг за шагом  •  урок за уроком"};
        if (intensity <= 0) return lines[0];
        if (intensity == 1) return lines.length > 1 ? lines[0] + "\n" + lines[1] : lines[0];
        return android.text.TextUtils.join("\n", lines);
    }
    private static boolean validTime(String time) {
        return time != null && toMinutes(time) >= 0;
    }

    private static int toMinutes(String time) {
        if (time == null) return -1;
        try {
            String[] parts = time.trim().split(":");
            if (parts.length != 2) return -1;
            int hour = Integer.parseInt(parts[0].trim());
            int minute = Integer.parseInt(parts[1].trim());
            if (hour < 0 || hour > 23 || minute < 0 || minute > 59) return -1;
            return hour * 60 + minute;
        } catch (RuntimeException ignored) {
            return -1;
        }
    }

    private static String formatRemaining(int seconds) {
        int safe = Math.max(0, seconds);
        return String.format(java.util.Locale.getDefault(), "%02d:%02d", safe / 60, safe % 60);
    }

    private static void schedule(Context context) {
        AlarmManager am = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (am == null) return;
        Intent i = new Intent(context, SmallWidgetProvider.class).setAction(ACTION_TICK);
        PendingIntent pi = PendingIntent.getBroadcast(context, 7041, i, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        long triggerAt = System.currentTimeMillis() + 1000L;
        if (android.os.Build.VERSION.SDK_INT >= 31 && am.canScheduleExactAlarms()) {
            am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pi);
        } else if (android.os.Build.VERSION.SDK_INT >= 23) {
            am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pi);
        } else {
            am.setExact(AlarmManager.RTC_WAKEUP, triggerAt, pi);
        }
    }

    private static void cancel(Context context) {
        Intent i = new Intent(context, SmallWidgetProvider.class).setAction(ACTION_TICK);
        PendingIntent pi = PendingIntent.getBroadcast(context, 7041, i, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        AlarmManager am = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        am.cancel(pi);
    }
}