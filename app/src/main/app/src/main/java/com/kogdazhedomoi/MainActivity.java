
package com.kogdazhedomoi;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class MainActivity extends Activity {

    String[][] lessons = {
        {
            "08:00–08:30 | Разговоры о важном | каб. 36",
            "08:40–09:25 | Информатика | каб. 20",
            "09:35–10:20 | Английский | каб. 2",
            "10:45–11:30 | Биология | каб. 3",
            "11:45–12:30 | Литература | каб. 22",
            "12:50–13:35 | История | каб. 7",
            "13:45–14:30 | Музыка | каб. 36"
        },
        {
            "08:00–08:45 | Английский | каб. 12",
            "08:55–09:40 | Русский язык | каб. 22",
            "10:00–10:45 | Алгебра | каб. 35",
            "11:00–11:45 | Алгебра | каб. 35",
            "12:00–12:45 | Труд | каб. 9",
            "13:05–13:50 | Физика | каб. 19"
        },
        {
            "08:00–08:45 | Русский язык | каб. 22",
            "08:55–09:40 | Физкультура | Спортзал",
            "10:00–10:45 | География | каб. 23",
            "11:00–11:45 | Русский язык | каб. 22",
            "12:00–12:45 | Вероятность | каб. 35",
            "13:05–13:50 | История | каб. 7",
            "14:00–14:45 | Труд | каб. 9"
        },
        {
            "08:00–08:45 | Английский | каб. 22",
            "08:55–09:40 | История | каб. 7",
            "10:00–10:45 | Алгебра | каб. 35",
            "11:00–11:45 | Русский язык | каб. 22",
            "12:00–12:45 | Физкультура | Спортзал",
            "13:05–13:50 | Литература | каб. 22"
        },
        {
            "08:00–08:45 | Геометрия | каб. 35",
            "08:55–09:40 | Русский пр. | каб. 22",
            "10:00–10:45 | Физика | каб. 19",
            "11:00–11:45 | В мире литературы | каб. 22",
            "12:00–12:45 | География | каб. 23",
            "13:05–13:50 | ИЗО | каб. 36",
            "14:00–14:45 | Геометрия | каб. 35"
        }
    };

    String[] days = {
        "Понедельник",
        "Вторник",
        "Среда",
        "Четверг",
        "Пятница"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        ScrollView scroll = new ScrollView(this);
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(32, 36, 32, 36);
        layout.setBackgroundColor(Color.rgb(245, 240, 255));

        TextView title = new TextView(this);
        title.setText("Когда же домой!? 🏠");
        title.setTextSize(28);
        title.setTypeface(null, Typeface.BOLD);
        title.setTextColor(Color.rgb(90, 50, 150));
        title.setGravity(Gravity.CENTER);
        layout.addView(title);

        Calendar calendar = Calendar.getInstance();
        int day = calendar.get(Calendar.DAY_OF_WEEK);

        TextView date = new TextView(this);
        date.setText(new SimpleDateFormat(
            "dd MMMM yyyy",
            new Locale("ru")
        ).format(calendar.getTime()));
        date.setTextSize(17);
        date.setGravity(Gravity.CENTER);
        date.setPadding(0, 16, 0, 20);
        layout.addView(date);

        int index = day - Calendar.MONDAY;

        if (index >= 0 && index < 5) {
            TextView dayTitle = new TextView(this);
            dayTitle.setText(days[index]);
            dayTitle.setTextSize(23);
            dayTitle.setTypeface(null, Typeface.BOLD);
            dayTitle.setTextColor(Color.rgb(90, 50, 150));
            dayTitle.setPadding(0, 8, 0, 16);
            layout.addView(dayTitle);

            for (String lesson : lessons[index]) {
                TextView item = new TextView(this);
                item.setText("📚  " + lesson);
                item.setTextSize(17);
                item.setTextColor(Color.rgb(45, 35, 65));
                item.setPadding(20, 20, 20, 20);

                item.setBackgroundColor(Color.WHITE);

                LinearLayout.LayoutParams params =
                    new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                    );

                params.setMargins(0, 0, 0, 12);
                layout.addView(item, params);
            }
        } else {
            TextView weekend = new TextView(this);
            weekend.setText("УРААА! ВЫХОДНЫЕ! 🎉");
            weekend.setTextSize(26);
            weekend.setGravity(Gravity.CENTER);
            weekend.setPadding(0, 50, 0, 50);
            layout.addView(weekend);
        }

        scroll.addView(layout);
        setContentView(scroll);
    }
}
