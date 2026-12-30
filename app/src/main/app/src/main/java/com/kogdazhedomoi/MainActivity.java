package com.kogdazhedomoi;

import android.app.Activity;
import android.app.AlarmManager;
import android.provider.Settings;
import android.content.Context;
import android.content.ClipData;
import android.content.Intent;
import android.net.Uri;
import android.view.DragEvent;
import android.view.MotionEvent;
import android.widget.Toast;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import com.googlecode.tesseract.android.TessBaseAPI;
import android.app.AlertDialog;
import android.text.InputType;
import android.text.InputFilter;
import android.os.Build;
import android.Manifest;
import android.content.pm.PackageManager;
import android.widget.Switch;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.ImageView;
import android.os.Bundle;
import android.graphics.*;
import android.graphics.drawable.Drawable;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class MainActivity extends Activity {
    private boolean dark;
    private int pageColor, cardText, mutedText, dateText;
    private int visualTheme = 0;
    private int neonColor = 0xFF00D9FF;
    private int themeAccent = 0xFF00D9FF;
    private String nickname = "";
    private boolean darkWidgets = false;
    private String[][] lessons = {
        {"08:00–08:30 | Разговоры о важном | каб. 36","08:40–09:25 | Информатика | каб. 20","09:35–10:20 | Английский | каб. 2","10:45–11:30 | Биология | каб. 3","11:45–12:30 | Литература | каб. 22","12:50–13:35 | История | каб. 7","13:45–14:30 | Музыка | каб. 36"},
        {"08:00–08:45 | Английский | каб. 12","08:55–09:40 | Русский язык | каб. 22","10:00–10:45 | Алгебра | каб. 35","11:00–11:45 | Алгебра | каб. 35","12:00–12:45 | Труд | каб. 9","13:05–13:50 | Физика | каб. 19"},
        {"08:00–08:45 | Русский язык | каб. 22","08:55–09:40 | Физкультура | Спортзал","10:00–10:45 | География | каб. 23","11:00–11:45 | Русский язык | каб. 22","12:00–12:45 | Вероятность | каб. 35","13:05–13:50 | История | каб. 7","14:00–14:45 | Труд | каб. 9"},
        {"08:00–08:45 | Английский | каб. 22","08:55–09:40 | История | каб. 7","10:00–10:45 | Алгебра | каб. 35","11:00–11:45 | Русский язык | каб. 22","12:00–12:45 | Физкультура | Спортзал","13:05–13:50 | Литература | каб. 22"},
        {"08:00–08:45 | Геометрия | каб. 35","08:55–09:40 | Русский пр. | каб. 22","10:00–10:45 | Физика | каб. 19","11:00–11:45 | В мире литературы | каб. 22","12:00–12:45 | География | каб. 23","13:05–13:50 | ИЗО | каб. 36","14:00–14:45 | Геометрия | каб. 35"}
    };
    private final String[] days = {"ПОНЕДЕЛЬНИК","ВТОРНИК","СРЕДА","ЧЕТВЕРГ","ПЯТНИЦА"};

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        dark=getPreferences(0).getBoolean("dark_theme",false);
        visualTheme=getPreferences(0).getInt("visual_theme",0);
        neonColor=getPreferences(0).getInt("neon_color",0xFF00D9FF);
        themeAccent=visualTheme==2?neonColor:(visualTheme==1?0xFFFFB52E:0xFF8AA4B8);
        nickname=getPreferences(0).getString("nickname","");
        if(nickname.length()>12){nickname=nickname.substring(0,12);getPreferences(0).edit().putString("nickname",nickname).apply();}
        darkWidgets=getSharedPreferences("widget_settings",MODE_PRIVATE).getBoolean("dark_widgets",false);
        lessons=ScheduleStore.load(this,lessons);
        WidgetBaseProvider.ensureUpdates(this);
        requestExactAlarmAccessIfNeeded();
        if(Build.VERSION.SDK_INT>=33 && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)!=PackageManager.PERMISSION_GRANTED){
            requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS},7301);
        }
        // Пять совершенно разных арт-направлений: индивидуальная палитра, контраст и настроение.
        pageColor=dark?0xFF111923:0xFFF0F5F8;
        cardText=dark?0xFFEAF3F8:0xFF253746;
        mutedText=dark?0xFF9EB4C3:0xFF607B8D;
        dateText=dark?0xFFD5E8F3:0xFF42677E;
        themeAccent=0xFF9DBDCE;
        if(visualTheme==1){ // Киноплёнка 90-х: уголь, карамель и кирпичный янтарь
            pageColor=0xFF211711;cardText=0xFFFFE9D0;mutedText=0xFFD5A477;dateText=0xFFFFBD72;themeAccent=0xFFFF9E52;
        } else if(visualTheme==2){ // Cyberpunk: глубокий индиго и регулируемый неон
            pageColor=0xFF080B1B;cardText=0xFFEAFBFF;mutedText=neonColor;dateText=neonColor;themeAccent=neonColor;
        } else if(visualTheme==3){ // Aurora: северный океан и полярное сияние
            pageColor=0xFF071D20;cardText=0xFFE0FFF4;mutedText=0xFF83CDB9;dateText=0xFF9AF2D5;themeAccent=0xFF42E6B4;
        } else if(visualTheme==4){ // Arcade Pop: сливовый фон, электрическая фуксия и лайм
            pageColor=0xFF1B0925;cardText=0xFFFFE9FF;mutedText=0xFFD79BD8;dateText=0xFFFF8CF2;themeAccent=0xFFFF4FD8;
        } else if(visualTheme==5){ // Космос
            pageColor=0xFF050817;cardText=0xFFF1F4FF;mutedText=0xFF9BADEB;dateText=0xFFB9C8FF;themeAccent=0xFF8B7CFF;
        }
        // Тон времени суток меняет атмосферу мягко и не размывает выбранный стиль.
        Calendar atmosphereClock=Calendar.getInstance();
        int atmosphereMinutes=atmosphereClock.get(Calendar.HOUR_OF_DAY)*60+atmosphereClock.get(Calendar.MINUTE);
        int atmosphereColor=atmosphereMinutes<9*60?0xFF62B9FF:atmosphereMinutes<12*60?0xFF45D6B0:atmosphereMinutes<13*60+30?0xFF9A8BFF:atmosphereMinutes<14*60+45?0xFFFFA45B:0xFF39FF7A;
        pageColor=blendAtmosphere(pageColor,atmosphereColor);
        mutedText=blendAtmosphere(mutedText,atmosphereColor);
        dateText=blendAtmosphere(dateText,atmosphereColor);
        getWindow().setStatusBarColor(pageColor);
        getWindow().setNavigationBarColor(pageColor);
        getWindow().getDecorView().setSystemUiVisibility(dark?0:(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR | View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR));

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(dp(20), dp(22), dp(20), dp(28));
        page.setBackground(new PagePatternDrawable());

        Calendar cal=Calendar.getInstance();
        TextView date=text(new SimpleDateFormat("EEEE, d MMMM",new Locale("ru")).format(cal.getTime()),16,dateText,true);
        date.setPadding(dp(3),dp(22),0,dp(12));
        LinearLayout scheduleTop=new LinearLayout(this);
        scheduleTop.setOrientation(LinearLayout.HORIZONTAL);
        scheduleTop.setGravity(Gravity.CENTER_VERTICAL);
        date.setPadding(dp(3),dp(18),0,dp(10));
        scheduleTop.addView(date,new LinearLayout.LayoutParams(0,-2,1));
        TextView settingsGear=text("⚙",23,dark?0xFFBDA9E8:0xFF665483,true);
        settingsGear.setGravity(Gravity.CENTER);
        settingsGear.setBackground(new LessonDrawable("Алгебра"));
        LinearLayout.LayoutParams gearParams=new LinearLayout.LayoutParams(-2,-2);
        gearParams.leftMargin=dp(10);
        scheduleTop.addView(settingsGear,gearParams);
        settingsGear.setOnClickListener(v->showSettings());
        page.addView(scheduleTop,new LinearLayout.LayoutParams(-1,-2));

        TextView weekQuick=text("▦  Расписание недели",13,dark?Color.WHITE:Color.BLACK,true);
        weekQuick.setGravity(Gravity.CENTER);weekQuick.setSingleLine(true);
        weekQuick.setPadding(dp(12),dp(9),dp(12),dp(9));weekQuick.setBackground(new HeroDrawable());
        LinearLayout.LayoutParams weekQuickParams=new LinearLayout.LayoutParams(-1,-2);weekQuickParams.topMargin=dp(5);weekQuickParams.bottomMargin=dp(8);
        page.addView(weekQuick,weekQuickParams);weekQuick.setOnClickListener(v->showWeekSchedule());

        int index=cal.get(Calendar.DAY_OF_WEEK)-Calendar.MONDAY;
        if(index>=0 && index<5){
            TextView heading=text(days[index],12,0xFF8A7AA3,true);
            heading.setLetterSpacing(.16f);
            heading.setPadding(dp(3),0,0,dp(12));
            page.addView(heading);
            int now=cal.get(Calendar.HOUR_OF_DAY)*60+cal.get(Calendar.MINUTE);
            for(int i=0;i<lessons[index].length;i++){
                String lesson=lessons[index][i];
                String[] parts=lesson.split("\\|",-1);
                String time=parts.length>0?parts[0].trim():"";
                String subject=parts.length>1&&!parts[1].trim().isEmpty()?parts[1].trim():"Урок";
                String room=parts.length>2?parts[2].trim():"";
                String[] timeParts=time.replace('—','–').split("–");
                int start=timeParts.length>0?safeMinutes(timeParts[0],8*60):8*60;
                int end=timeParts.length>1?safeMinutes(timeParts[1],start+45):start+45;
                boolean current=now>=start && now<end;
                boolean next=!current && now<start;
                LinearLayout card=new LinearLayout(this);
                card.setOrientation(LinearLayout.VERTICAL);
                card.setPadding(dp(13),dp(8),dp(13),dp(8));
                card.setBackground(new LessonDrawable(subject));
                TextView top=text((current?"● СЕЙЧАС":next?"ДАЛЬШЕ":"УРОК "+(i+1)),9,current?0xFF39B7A2:(dark?0xFFC8B5EA:0xFF77658F),true);
                top.setLetterSpacing(.12f);
                card.addView(top);
                LinearLayout row=new LinearLayout(this);
                row.setGravity(Gravity.CENTER_VERTICAL);
                row.setOrientation(LinearLayout.HORIZONTAL);
                TextView name=text(subject,14,cardText,true);
                row.addView(name,new LinearLayout.LayoutParams(0,-2,1));
                TextView clock=text(time,12,mutedText,true);
                row.addView(clock);
                card.addView(row);
                TextView roomView=text("⌖  "+room,12,mutedText,false);
                roomView.setPadding(0,dp(2),0,0);
                card.addView(roomView);
                if(current || next){
                    int remaining=current?end-now:start-now;
                    TextView timer=text(current?"До конца: "+remaining+" мин":"До начала: "+remaining+" мин",11,dark?0xFF62D6BD:0xFF167C70,true);
                    timer.setPadding(0,dp(7),0,0);
                    card.addView(timer);
                }
                LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(-1,-2);
                cp.bottomMargin=dp(6);
                page.addView(card,cp);
            }
        }else{
            LinearLayout free=new LinearLayout(this);
            free.setOrientation(LinearLayout.VERTICAL);
            free.setGravity(Gravity.CENTER);
            free.setPadding(dp(20),dp(40),dp(20),dp(40));
            free.setBackground(new LessonDrawable("Музыка"));
            TextView yay=text("УРААА! ВЫХОДНЫЕ! 🎉",24,cardText,true);
            free.addView(yay);
            TextView relax=text("Сегодня никаких уроков. Наслаждайся свободой!",14,mutedText,false);
            relax.setPadding(0,dp(8),0,0);
            free.addView(relax);
            page.addView(free);
        }
        LinearLayout hero = new LinearLayout(this);
        hero.setOrientation(LinearLayout.VERTICAL);
        hero.setPadding(dp(22),dp(22),dp(22),dp(22));
        hero.setBackground(new HeroDrawable());
        TextView eyebrow = text("ТВОЙ ШКОЛЬНЫЙ НАВИГАТОР",11,dark?0xFFE9E0FF:0xFF17131D,true);
        eyebrow.setLetterSpacing(.13f);
        hero.addView(eyebrow);
        TextView title = text("Когда же домой?",25,dark?Color.WHITE:Color.BLACK,true);
        title.setPadding(0,dp(7),0,dp(4));
        hero.addView(title);
        TextView subtitle = text("Расписание, которое считает минуты до свободы.",13,dark?0xFFE9E4F4:0xFF17131D,false);
        hero.addView(subtitle);
        page.addView(hero,new LinearLayout.LayoutParams(-1,-2));
        TextView accessPrank=text("🔑  Получение Прав Доступа",14,0xFFFFE7E7,true);
        accessPrank.setGravity(Gravity.CENTER);
        accessPrank.setPadding(dp(14),dp(13),dp(14),dp(13));
        accessPrank.setBackground(new LessonDrawable("История"));
        LinearLayout.LayoutParams prankParams=new LinearLayout.LayoutParams(-1,-2);
        prankParams.topMargin=dp(9);
        page.addView(accessPrank,prankParams);
        accessPrank.setOnClickListener(v->showFakeAccess());

        LinearLayout profile = new LinearLayout(this);
        profile.setOrientation(LinearLayout.VERTICAL);
        profile.setPadding(dp(16),dp(13),dp(16),dp(13));
        profile.setBackground(new LessonDrawable("Литература"));
        TextView greeting=text(nickname.isEmpty()?"Добавить имя или прозвище":"Привет, "+nickname+"! Изменить имя",15,cardText,true);
        profile.addView(greeting);
        greeting.setOnClickListener(v->editNickname());
        TextView homework=text((nickname.isEmpty()?"А ты сделал домашку?":nickname+", а ты сделал домашку?"),16,cardText,true);
        homework.setPadding(0,dp(9),0,0);
        profile.addView(homework);
        homework.setOnClickListener(v->new AlertDialog.Builder(this)
            .setTitle(nickname.isEmpty()?"А ты сделал домашку?":nickname+", а ты сделал домашку?")
            .setMessage("Проверим? Все задания уже выполнены?")
            .setPositiveButton("Да, всё готово! 🎉",(d,w)->{})
            .setNegativeButton("Пока нет, напомни мне",(d,w)->{})
            .show());
        LinearLayout.LayoutParams profileParams=new LinearLayout.LayoutParams(-1,-2);
        profileParams.topMargin=dp(12);
        page.addView(profile,profileParams);

        addCompactHomeButtons(page);
        addBananaClicker(page);




        TextView footer=text("Сделано с любовью к последнему звонку ♡",11,dark?0xFF827696:0xFF9A8EAC,false);
        footer.setGravity(Gravity.CENTER);
        footer.setPadding(0,dp(12),0,0);
        page.addView(footer);
        scroll.addView(page);
        setContentView(scroll);
    }






    private void addBananaClicker(LinearLayout parent){
        LinearLayout card=new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(16),dp(14),dp(16),dp(14));
        card.setBackground(new LessonDrawable("Биология"));
        LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(-1,-2);
        cp.topMargin=dp(12);
        parent.addView(card,cp);

        TextView title=text("🍌 БАНАНЫЧ — ГЛАВНЫЙ ПО ПРИКОЛАМ",17,cardText,true);
        card.addView(title);
        TextView subtitle=text("Сделай минимум 150 тапов за день, чтобы день засчитался в серию!",12,mutedText,false);
        subtitle.setPadding(0,dp(3),0,dp(8));
        card.addView(subtitle);

        BananaBuddy buddy=new BananaBuddy(this);
        card.addView(buddy,new LinearLayout.LayoutParams(-1,dp(218)));
        android.content.SharedPreferences prefs=getPreferences(0);
        buddy.setLegTapCount(prefs.getInt("banana_leg_taps",0));
        Calendar todayCal=Calendar.getInstance();
        long today=dayStamp(todayCal);
        long last=prefs.getLong("banana_last_day",0L);
        int streak=prefs.getInt("banana_streak",0);
        int dailyTaps=prefs.getLong("banana_daily_taps_day",0L)==today
                ? prefs.getInt("banana_daily_taps",0) : 0;
        if(last>0 && last<today-1){
            streak=0;
            prefs.edit().putInt("banana_streak",0).apply();
        }
        TextView stats=text("🍌 Кликов сегодня: "+dailyTaps+"/150     🔥 "+(streak>=5?"Серия: "+streak+" дн.":"До серии: "+streak+"/5 дней"),14,cardText,true);
        stats.setGravity(Gravity.CENTER);
        stats.setPadding(0,dp(8),0,dp(5));
        card.addView(stats);
        TextView message=text(streak>=5 ? "СЕРИЯ АКТИВНА! Ты прошёл первые 5 дней! 🔥" : "Набирай 150 тапов ежедневно. Серия откроется на 5-й день подряд!",12,mutedText,true);
        message.setGravity(Gravity.CENTER);
        card.addView(message);

        buddy.setOnTouchListener((v,event)->{
            if(event.getAction()==android.view.MotionEvent.ACTION_UP){
                float centerX=v.getWidth()*.5f, centerY=v.getHeight()*.70f;
                boolean legArea=event.getY()>=centerY+dp(34) && event.getY()<=centerY+dp(94)
                    && (Math.abs(event.getX()-(centerX-dp(18)))<=dp(25)
                        || Math.abs(event.getX()-(centerX+dp(18)))<=dp(25));
                if(legArea){
                    int taps=prefs.getInt("banana_leg_taps",0)+1;
                    prefs.edit().putInt("banana_leg_taps",taps).apply();
                    buddy.setLegTapCount(taps);
                    if(taps>=5){
                        message.setText("🌴 БАНАНОВАЯ ПАЛЬМА ВЫРОСЛА! Секрет разблокирован!");
                        Toast.makeText(MainActivity.this,"🌴 Банановая пальма выросла!",Toast.LENGTH_SHORT).show();
                    }else{
                        message.setText("Нажми по ногам ещё "+(5-taps)+" раз — вырастет пальма! ("+taps+"/5)");
                        Toast.makeText(MainActivity.this,"Нажатий по ногам: "+taps+"/5",Toast.LENGTH_SHORT).show();
                    }
                    return true;
                }
            }
            return false;
        });
        buddy.setOnClickListener(v->{
            long day=dayStamp(Calendar.getInstance());
            long storedDay=prefs.getLong("banana_daily_taps_day",0L);
            int count=prefs.getInt("banana_taps",0)+1;
            int todayCount=storedDay==day ? prefs.getInt("banana_daily_taps",0)+1 : 1;
            long previous=prefs.getLong("banana_last_day",0L);
            int current=prefs.getInt("banana_streak",0);
            boolean qualified=previous==day;
            if(!qualified && todayCount>=150){
                if(previous==day-1) current++;
                else current=1;
                qualified=true;
                prefs.edit().putInt("banana_streak",current).putLong("banana_last_day",day).apply();
            }
            prefs.edit().putInt("banana_taps",count)
                    .putInt("banana_daily_taps",todayCount)
                    .putLong("banana_daily_taps_day",day).apply();
            stats.setText("🍌 Кликов сегодня: "+todayCount+"/150     🔥 "+(current>=5?"Серия: "+current+" дн.":"До серии: "+current+"/5 дней"));
            message.setText(current>=5
                    ? (qualified ? "СЕРИЯ АКТИВНА! Продолжай в том же духе! 🔥" : "Осталось "+Math.max(0,150-todayCount)+" тапов до засчитанного дня!")
                    : (qualified ? "День засчитан! До открытия серии осталось "+(5-current)+" дн." : "Осталось "+Math.max(0,150-todayCount)+" тапов до засчитанного дня!"));
            buddy.poke();
        });
    }

    private class BananaBuddy extends View{
        private final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
        private float bounce=0f,tilt=0f,bubbleProgress=1f;
        private boolean jumping=false,bubbleAnimating=false,talking=false;
        private String phrase="Привет! Я Бананыч 🍌";
        private int mood=0;
        private int legTapCount=0;
        void setLegTapCount(int count){legTapCount=count;invalidate();}
        private long talkUntil=System.currentTimeMillis()+1800;
        BananaBuddy(Context context){super(context);setLayerType(View.LAYER_TYPE_SOFTWARE,null);postInvalidateDelayed(25);}
        void poke(){
            jumping=true;bounce=-dp(24);tilt=(float)(Math.random()*12-6);
            String[] phrases={"Йоу, я Бананыч!","Свобода уже рядом!","Бро, держим курс домой!","Ещё немного — и звонок!","Ты сегодня машина!","Урок тает, как мороженое!","Домой на всех парах!","Финиш ближе, чем кажется!","Я верю в тебя!","Звонок, я тебя слышу!","Свободааа!","Ты легенда, брат!","Скоро можно выдохнуть!","Учёба не победит наш настрой!","Пять минут славы — и домой!","Я тут для поддержки 🍌"};
            phrase=phrases[(int)(Math.random()*phrases.length)];mood=(mood+1)%4;
            bubbleProgress=0f;bubbleAnimating=true;talking=true;talkUntil=System.currentTimeMillis()+1700;invalidate();
        }
        private void stroke(Canvas c,float x1,float y1,float x2,float y2,int color,float width){
            p.setColor(color);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(dp(width));p.setStrokeCap(Paint.Cap.ROUND);p.setStrokeJoin(Paint.Join.ROUND);c.drawLine(x1,y1,x2,y2,p);p.setStyle(Paint.Style.FILL);
        }
        @Override protected void onDraw(Canvas canvas){
            super.onDraw(canvas);float w=getWidth(),h=getHeight(),cx=w*.50f,cy=h*.70f+bounce;
            long now=System.currentTimeMillis();talking=now<talkUntil;
            canvas.save();canvas.translate(cx,cy);canvas.rotate(tilt+(float)Math.sin(now/480.0)*1.1f);
            // Бананыч теперь именно банан: изогнутый жёлтый плод с кожурой и коричневыми кончиками.
            Path body=new Path();
            body.moveTo(-dp(35),dp(48));
            body.cubicTo(-dp(66),dp(18),-dp(65),-dp(34),-dp(39),-dp(72));
            body.cubicTo(-dp(18),-dp(103),dp(17),-dp(103),dp(39),-dp(82));
            body.cubicTo(dp(17),-dp(88),-dp(2),-dp(69),-dp(14),-dp(43));
            body.cubicTo(-dp(29),-dp(11),-dp(23),dp(23),-dp(4),dp(47));
            body.cubicTo(-dp(15),dp(59),-dp(27),dp(57),-dp(35),dp(48));
            body.close();
            p.setShadowLayer(dp(8),0,dp(3),0x665A3B00);
            p.setShader(new LinearGradient(-dp(35),-dp(100),dp(30),dp(55),new int[]{0xFFFFFF9A,0xFFFFE52E,0xFFFFC400,0xFFE99A00},null,Shader.TileMode.CLAMP));
            canvas.drawPath(body,p);p.setShader(null);p.clearShadowLayer();
            p.setColor(0xFFB97800);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(dp(3));canvas.drawPath(body,p);p.setStyle(Paint.Style.FILL);
            Path peel=new Path();peel.moveTo(-dp(43),-dp(54));peel.cubicTo(-dp(27),-dp(83),dp(2),-dp(94),dp(27),-dp(79));peel.cubicTo(dp(3),-dp(83),-dp(17),-dp(58),-dp(25),-dp(31));peel.cubicTo(-dp(34),-dp(2),-dp(26),dp(25),-dp(10),dp(43));peel.cubicTo(-dp(34),dp(27),-dp(49),-dp(12),-dp(43),-dp(54));peel.close();
            p.setColor(0x55FFF7A0);canvas.drawPath(peel,p);
            p.setColor(0xFF8B5A16);canvas.drawOval(-dp(43),dp(43),-dp(25),dp(56),p);
            // Руки и ноги — золотистые, с заметными ладонями и тёмными кедами.
            stroke(canvas,-dp(29),-dp(12),-dp(49),-dp(23),0xFFE6A900,10);stroke(canvas,-dp(49),-dp(23),-dp(61),-dp(43),0xFFFFD52E,9);
            stroke(canvas,dp(29),-dp(12),dp(49),-dp(24),0xFFE6A900,10);stroke(canvas,dp(49),-dp(24),dp(61),-dp(43),0xFFFFD52E,9);
            p.setColor(0xFFFFD52E);canvas.drawCircle(-dp(63),-dp(46),dp(8),p);canvas.drawCircle(dp(63),-dp(46),dp(8),p);
            stroke(canvas,-dp(67),-dp(50),-dp(72),-dp(55),0xFFFFD52E,4);stroke(canvas,dp(67),-dp(50),dp(72),-dp(55),0xFFFFD52E,4);
            stroke(canvas,-dp(13),dp(40),-dp(18),dp(69),0xFFD99B00,11);stroke(canvas,dp(13),dp(40),dp(18),dp(69),0xFFD99B00,11);
            p.setColor(0xFF263B59);canvas.drawRoundRect(-dp(32),dp(65),-dp(7),dp(76),dp(6),dp(6),p);canvas.drawRoundRect(dp(7),dp(65),dp(32),dp(76),dp(6),dp(6),p);
            p.setColor(0xFFFFD45B);canvas.drawRoundRect(-dp(29),dp(66),-dp(11),dp(69),dp(2),dp(2),p);canvas.drawRoundRect(dp(11),dp(66),dp(29),dp(69),dp(2),dp(2),p);
            // Большие глаза, выразительные брови и рот, который двигается во время реплики.
            p.setColor(0xFFFFFDF2);canvas.drawOval(-dp(29),-dp(54),-dp(7),-dp(23),p);canvas.drawOval(dp(7),-dp(54),dp(29),-dp(23),p);
            p.setColor(0xFF54251C);canvas.drawOval(-dp(24),-dp(49),-dp(11),-dp(26),p);canvas.drawOval(dp(11),-dp(49),dp(24),-dp(26),p);
            p.setColor(Color.WHITE);canvas.drawCircle(-dp(20),-dp(44),dp(4),p);canvas.drawCircle(dp(16),-dp(44),dp(4),p);
            stroke(canvas,-dp(30),-dp(61),-dp(10),-dp(58),0xFF7E2419,4);stroke(canvas,dp(10),-dp(58),dp(30),-dp(62),0xFF7E2419,4);
            p.setColor(0xFF70251C);
            if(talking && (now/130)%2==0){canvas.drawOval(-dp(9),-dp(17),dp(9),dp(4),p);p.setColor(0xFFFF8B91);canvas.drawOval(-dp(5),-dp(2),dp(5),dp(2),p);}
            else if(mood==1){canvas.drawOval(-dp(7),-dp(15),dp(7),dp(1),p);}
            else{p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(dp(3));canvas.drawArc(-dp(11),-dp(18),dp(11),dp(2),15,150,false,p);p.setStyle(Paint.Style.FILL);}
            p.setColor(0xFFFFA17B);canvas.drawCircle(-dp(32),-dp(21),dp(5),p);canvas.drawCircle(dp(32),-dp(21),dp(5),p);
            canvas.restore();
            if(legTapCount>=5){
                float px=w*.16f, py=h*.91f;
                p.setColor(0xFF8B5A2B);canvas.drawRoundRect(px-dp(4),py-dp(42),px+dp(4),py,dp(3),dp(3),p);
                p.setColor(0xFF31B86A);
                for(int leaf=0;leaf<6;leaf++){
                    canvas.save();canvas.rotate(-75+leaf*30,px,py-dp(40));
                    canvas.drawOval(px-dp(3),py-dp(88),px+dp(10),py-dp(34),p);
                    canvas.restore();
                }
                p.setColor(0xFFFFD52E);canvas.drawCircle(px,py-dp(34),dp(7),p);
            }
            // Реплика вылетает от рта: плавно растёт и перемещается вверх, вместо прямоугольника в углу.
            if(bubbleAnimating){bubbleProgress=Math.min(1f,bubbleProgress+0.075f);if(bubbleProgress>=1f)bubbleAnimating=false;}
            float t=bubbleAnimating?bubbleProgress:1f;float eased=1f-(1f-t)*(1f-t);
            float bubbleY=h*.14f+(1f-eased)*h*.31f;int alpha=Math.min(255,(int)(255*eased));
            float bubbleW=Math.min(w-dp(12),Math.max(dp(125),p.measureText(phrase)+dp(28)));
            float left=(w-bubbleW)/2f;float top=bubbleY;
            p.setColor((alpha<<24)|(dark?0x0030233B:0x00FFF0D8));canvas.drawRoundRect(left,top,left+bubbleW,top+dp(39),dp(15),dp(15),p);
            Path tail=new Path();tail.moveTo(w/2f-dp(7),top+dp(34));tail.lineTo(w/2f,top+dp(45)+(1f-eased)*dp(22));tail.lineTo(w/2f+dp(7),top+dp(34));tail.close();canvas.drawPath(tail,p);
            p.setColor((alpha<<24)|(dark?0x00FFD8A2:0x0068240F));p.setTextAlign(Paint.Align.CENTER);p.setTypeface(Typeface.create("sans-serif-rounded",Typeface.BOLD));p.setTextSize(dp(10));
            String shown=phrase;while(p.measureText(shown)>bubbleW-dp(18)&&shown.length()>5)shown=shown.substring(0,shown.length()-2)+"…";canvas.drawText(shown,w/2f,top+dp(24),p);
            p.setColor(cardText);p.setTextSize(dp(10));canvas.drawText("НАЖМИ НА КОСМОБРО 🚀",w/2f,h-dp(3),p);
            if(jumping){bounce+=dp(3);if(bounce>=0){bounce=0;jumping=false;}postInvalidateDelayed(25);}
            else if(bubbleAnimating||talking){postInvalidateDelayed(35);}
            else postInvalidateDelayed(450);
        }
    }

    private void addCompactHomeButtons(LinearLayout parent){
        String[] labels={"⌕ Поиск уроков","✎ Моё расписание","📚 Шпаргалки","➗ Калькулятор"};
        Runnable[] actions={()->searchLessons(),()->showCustomScheduleOptions(),()->showCheatSheetClasses(),()->showMathCalculator()};
        for(int i=0;i<labels.length;i+=2){
            LinearLayout row=new LinearLayout(this);row.setOrientation(LinearLayout.HORIZONTAL);
            LinearLayout.LayoutParams rp=new LinearLayout.LayoutParams(-1,-2);rp.topMargin=dp(6);parent.addView(row,rp);
            for(int j=i;j<Math.min(i+2,labels.length);j++){final int k=j;
                TextView button=text(labels[j],13,cardText,true);button.setGravity(Gravity.CENTER);button.setMaxLines(2);button.setPadding(dp(8),dp(8),dp(8),dp(8));
                button.setBackground(new LessonDrawable(j==3?"Алгебра":j==2?"Литература":"Информатика"));
                LinearLayout.LayoutParams bp=new LinearLayout.LayoutParams(0,dp(48),1);if(j>i)bp.leftMargin=dp(6);row.addView(button,bp);button.setOnClickListener(v->actions[k].run());
            }
        }
    }
    private void showMathCalculator(){
        EditText input=new EditText(this);input.setSingleLine(true);input.setText("3/4 + 2/5");input.setTextSize(18);input.setHint("25% от 480 · 3/4 + 2/5 · 120 + 15%");
        input.setTextColor(cardText);input.setHintTextColor(mutedText);
        if(Build.VERSION.SDK_INT>=21)input.setBackgroundTintList(android.content.res.ColorStateList.valueOf(dark?0xFFBDA9E0:0xFF77658F));
        TextView output=text("Ответ и ход решения появятся здесь",15,cardText,true);
        output.setTextColor(cardText);output.setBackgroundColor(dark?0xFF202638:0xFFF1EDF7);
        output.setPadding(dp(12),dp(12),dp(12),dp(12));output.setMinHeight(dp(104));
        LinearLayout panel=new LinearLayout(this);panel.setOrientation(LinearLayout.VERTICAL);panel.setPadding(dp(16),dp(8),dp(16),dp(8));panel.setBackgroundColor(pageColor);
        panel.addView(text("Дроби, проценты и обычные выражения. Примеры: 25% от 480; 120 + 15%; 3/4 + 2/5; 3/4 * 8.",12,mutedText,false));panel.addView(input);panel.addView(output);
        AlertDialog dialog=new AlertDialog.Builder(this).setTitle("➗ Математический калькулятор").setView(panel).setPositiveButton("Решить",null).setNeutralButton("Геометрия",null).setNegativeButton("Закрыть",null).create();
        dialog.setOnShowListener(v->{
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(view->{try{output.setText(solveMathProblem(input.getText().toString()));}catch(Exception e){output.setText("Не понял пример. Проверь запись: 25% от 480 или 3/4 + 2/5.");}});
            dialog.getButton(AlertDialog.BUTTON_NEUTRAL).setOnClickListener(view->{dialog.dismiss();showGeometryCalculator();});
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setTextColor(dark?0xFFFFC36B:0xFF69439A);
            dialog.getButton(AlertDialog.BUTTON_NEUTRAL).setTextColor(dark?0xFFBDA9E0:0xFF69439A);
            dialog.getButton(AlertDialog.BUTTON_NEGATIVE).setTextColor(dark?0xFFBDA9E0:0xFF69439A);
        });dialog.show();
    }
    private String solveMathProblem(String raw){
        String x=raw.trim().toLowerCase(new Locale("ru")).replace(',','.').replace("процентов","%").replace("процента","%").replace("процент","%");
        java.util.regex.Matcher m=java.util.regex.Pattern.compile("^([0-9]+(?:\\.[0-9]+)?)\\s*%\\s*от\\s*([0-9]+(?:\\.[0-9]+)?)$").matcher(x);
        if(m.matches()){double pct=Double.parseDouble(m.group(1)),base=Double.parseDouble(m.group(2)),v=base*pct/100;return "Решение:\\n1) "+pct+"% = "+pct+"/100 = "+(pct/100)+"\\n2) "+base+" × "+pct+"/100 = "+fmt(v)+"\\nОтвет: "+fmt(v);}
        m=java.util.regex.Pattern.compile("^([0-9]+(?:\\.[0-9]+)?)\\s*([+-])\\s*([0-9]+(?:\\.[0-9]+)?)\\s*%$").matcher(x);
        if(m.matches()){double base=Double.parseDouble(m.group(1)),pct=Double.parseDouble(m.group(3)),delta=base*pct/100,v=base+(m.group(2).equals("+")?delta:-delta);return "Решение:\\n1) "+pct+"% от "+base+" = "+fmt(delta)+"\\n2) "+base+(m.group(2).equals("+")?" + ":" − ")+fmt(delta)+" = "+fmt(v)+"\\nОтвет: "+fmt(v);}
        String[] t=x.split("\\s+");if(t.length==3){double value;
            if(t[0].contains("/")||t[2].contains("/")){long[] a=parseFraction(t[0]),b=parseFraction(t[2]);long n,d;switch(t[1]){case "+":n=a[0]*b[1]+b[0]*a[1];d=a[1]*b[1];break;case "-":case "−":n=a[0]*b[1]-b[0]*a[1];d=a[1]*b[1];break;case "*":case "×":n=a[0]*b[0];d=a[1]*b[1];break;case "/":case "÷":if(b[0]==0)throw new ArithmeticException();n=a[0]*b[1];d=a[1]*b[0];break;default:throw new IllegalArgumentException();}if(d==0)throw new ArithmeticException();if(d<0){n=-n;d=-d;}long g=gcd(Math.abs(n),d);n/=g;d/=g;value=(double)n/d;return "Решение:\\n"+t[0]+" "+t[1]+" "+t[2]+" = "+(d==1?n:n+"/"+d)+"\\nДесятичный вид: "+fmt(value);}
            double a=Double.parseDouble(t[0]),b=Double.parseDouble(t[2]);switch(t[1]){case "+":value=a+b;break;case "-":case "−":value=a-b;break;case "*":case "×":value=a*b;break;case "/":case "÷":if(b==0)throw new ArithmeticException();value=a/b;break;default:throw new IllegalArgumentException();}return "Решение:\\n"+a+" "+t[1]+" "+b+" = "+fmt(value)+"\\nОтвет: "+fmt(value);}
        throw new IllegalArgumentException();
    }
    private long[] parseFraction(String raw){
        String value=raw.trim().replace('−','-');
        String[] parts=value.split("/");
        if(parts.length!=2)throw new IllegalArgumentException("Некорректная дробь");
        long numerator=Long.parseLong(parts[0].trim());
        long denominator=Long.parseLong(parts[1].trim());
        if(denominator==0)throw new ArithmeticException("Деление на ноль");
        if(denominator<0){numerator=-numerator;denominator=-denominator;}
        long g=gcd(Math.abs(numerator),denominator);
        return new long[]{numerator/g,denominator/g};
    }
    private long gcd(long a,long b){
        a=Math.abs(a);b=Math.abs(b);
        while(b!=0){long t=a%b;a=b;b=t;}
        return a==0?1:a;
    }
    private String fmt(double v){if(Double.isNaN(v)||Double.isInfinite(v))throw new ArithmeticException();return String.format(Locale.US,"%.6f",v).replaceAll("0+$","").replaceAll("\\.$","");}
    private void showGeometryCalculator(){
        String[] shapes={"Прямоугольник","Квадрат","Треугольник (основание и высота)","Круг","Прямоугольный треугольник (катеты)"};
        new AlertDialog.Builder(this).setTitle("📐 Геометрический калькулятор").setItems(shapes,(d,which)->{
            LinearLayout box=new LinearLayout(this);box.setOrientation(LinearLayout.VERTICAL);box.setPadding(dp(18),dp(8),dp(18),dp(8));
            EditText a=new EditText(this),b=new EditText(this);a.setInputType(InputType.TYPE_CLASS_NUMBER|InputType.TYPE_NUMBER_FLAG_DECIMAL);b.setInputType(InputType.TYPE_CLASS_NUMBER|InputType.TYPE_NUMBER_FLAG_DECIMAL);a.setHint(which==3?"Радиус":"Основание / сторона");b.setHint(which==0?"Ширина":which==2?"Высота":which==4?"Второй катет":"Вторая сторона (не нужна)");box.addView(a);if(which==0||which==2||which==4)box.addView(b);
            TextView result=text("Площадь и периметр появятся здесь",14,cardText,true);
            result.setTextColor(cardText);result.setBackgroundColor(dark?0xFF202638:0xFFF1EDF7);result.setPadding(dp(12),dp(12),dp(12),dp(12));box.setBackgroundColor(pageColor);box.addView(result);
            AlertDialog calc=new AlertDialog.Builder(this).setTitle(shapes[which]).setView(box).setPositiveButton("Рассчитать",null).setNegativeButton("Закрыть",null).create();
            calc.setOnShowListener(v->calc.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(btn->{try{double x=Double.parseDouble(a.getText().toString().replace(',','.'));double area,perimeter;String unit="";if(x<=0)throw new Exception();if(which==0){double y=Double.parseDouble(b.getText().toString().replace(',','.'));if(y<=0)throw new Exception();area=x*y;perimeter=2*(x+y);}else if(which==1){area=x*x;perimeter=4*x;}else if(which==2){double y=Double.parseDouble(b.getText().toString().replace(',','.'));if(y<=0)throw new Exception();area=x*y/2;perimeter=0;unit="Периметр нельзя найти без длин всех трёх сторон.\\n";}else if(which==4){double y=Double.parseDouble(b.getText().toString().replace(',','.'));if(y<=0)throw new Exception();double hyp=Math.sqrt(x*x+y*y);area=x*y/2;perimeter=x+y+hyp;unit="Гипотенуза по теореме Пифагора: "+fmt(hyp)+"\\n";}else{area=Math.PI*x*x;perimeter=2*Math.PI*x;}result.setText("Формула площади: "+(which==3?"S = πr²":(which==2||which==4)?"S = ab / 2":which==1?"S = a²":"S = ab")+"\\nПлощадь: "+fmt(area)+"\\n"+unit+(perimeter>0?"Периметр / длина окружности: "+fmt(perimeter):""));}catch(Exception e){result.setText("Введи положительные числа.");}}));calc.show();
        }).show();
    }
    private void addHomeButton(LinearLayout parent,String label,Runnable action){
        TextView button=text(label,14,cardText,true);
        button.setGravity(Gravity.CENTER);
        button.setPadding(dp(14),dp(13),dp(14),dp(13));
        button.setBackground(new LessonDrawable(label.contains("Шпаргалки")?"Алгебра":"Информатика"));
        LinearLayout.LayoutParams params=new LinearLayout.LayoutParams(-1,-2);
        params.topMargin=dp(8);
        parent.addView(button,params);
        button.setOnClickListener(v->action.run());
    }

    private String normalizeSearch(String value){
        if (value == null) return "";
        return value.toLowerCase(new Locale("ru")).replace('ё','е')
            .replace('—','–').replace('−','-')
            .replaceAll("[^\\p{L}\\p{N}:]+"," ").trim().replaceAll("\\s+"," ");
    }

    private void searchLessons(){
        LinearLayout panel=new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setPadding(dp(18),dp(10),dp(18),dp(8));
        panel.setBackgroundColor(pageColor);
        TextView hint=text("Ищи по предмету, дню, кабинету или времени. Например: «алгебра», «среда», «35», «08:00».",12,mutedText,false);
        panel.addView(hint);
        EditText query=new EditText(this);
        query.setSingleLine(true);
        query.setTextColor(cardText);
        query.setHintTextColor(mutedText);
        query.setHint("Название, кабинет, день или время");
        query.setTextSize(16);
        query.setPadding(dp(10),dp(9),dp(10),dp(9));
        if(Build.VERSION.SDK_INT>=21)query.setBackgroundTintList(android.content.res.ColorStateList.valueOf(dark?0xFFBDA9E0:0xFF77658F));
        LinearLayout.LayoutParams qp=new LinearLayout.LayoutParams(-1,-2);qp.topMargin=dp(8);
        panel.addView(query,qp);
        TextView results=text("Начни вводить запрос — результаты появятся здесь.",14,cardText,false);
        results.setPadding(0,dp(12),0,dp(5));
        ScrollView resultScroll=new ScrollView(this);
        resultScroll.setFillViewport(false);
        resultScroll.addView(results);
        panel.removeView(results);
        panel.addView(resultScroll,new LinearLayout.LayoutParams(-1,dp(300)));
        TextView dialogTitle=text("Поиск уроков",20,cardText,true);
        dialogTitle.setPadding(dp(20),dp(16),dp(20),dp(4));
        AlertDialog dialog=new AlertDialog.Builder(this).setCustomTitle(dialogTitle).setView(panel)
            .setNegativeButton("Закрыть",null).create();
        Runnable update=()->{
            String raw=query.getText().toString();
            String q=normalizeSearch(raw);
            if(q.isEmpty()){results.setText("Начни вводить запрос — покажу подходящие уроки.");return;}
            StringBuilder out=new StringBuilder();
            int found=0;
            String[] terms=q.split(" ");
            for(int d=0;d<days.length;d++){
                if(lessons==null || d>=lessons.length || lessons[d]==null) continue;
                for(int i=0;i<lessons[d].length;i++){
                    String entry=lessons[d][i];
                    if(entry==null || entry.trim().isEmpty()) continue;
                    String[] parts=entry.split("\\|",-1);
                    String time=parts.length>0?parts[0].trim():"";
                    String subject=parts.length>1?parts[1].trim():"";
                    String room=parts.length>2?parts[2].trim():"";
                    String hay=normalizeSearch(days[d]+" "+subject+" "+room+" "+time+" урок "+(i+1));
                    boolean match=true;
                    for(String term:terms)if(!hay.contains(term)){match=false;break;}
                    if(match){
                        if(found>0)out.append("\n");
                        out.append("✦ ").append(days[d]).append("  ·  УРОК ").append(i+1).append("\n");
                        out.append(subject).append("\n");
                        out.append("◷ ").append(time);
                        if(!room.isEmpty())out.append("   ·   ⌖ ").append(room);
                        out.append("\n");
                        found++;
                    }
                }
            }
            if(found==0)out.append("Ничего не найдено. Попробуй часть названия, номер кабинета или день недели.");
            else out.insert(0,"Найдено уроков: "+found+"\n\n");
            results.setText(out.toString());
        };
        query.addTextChangedListener(new android.text.TextWatcher(){
            public void beforeTextChanged(CharSequence s,int st,int count,int after){}
            public void onTextChanged(CharSequence s,int st,int before,int count){update.run();}
            public void afterTextChanged(android.text.Editable e){}
        });
        dialog.show();
        if(dialog.getWindow()!=null){
            dialog.getWindow().setBackgroundDrawable(new android.graphics.drawable.ColorDrawable(pageColor));
            dialog.getWindow().setLayout(-1,(int)(getResources().getDisplayMetrics().heightPixels*.78f));
        }
        android.widget.Button close=dialog.getButton(AlertDialog.BUTTON_NEGATIVE);
        if(close!=null)close.setTextColor(dark?0xFFD8C8F4:0xFF665080);
    }

    private void showCustomScheduleOptions(){
        new AlertDialog.Builder(this).setTitle("Моё расписание")
            .setMessage("Добавь расписание текстом или выбери фотографию. После распознавания можно будет поправить текст перед сохранением.")
            .setPositiveButton("Ввести текст",(d,w)->editScheduleText(""))
            .setNeutralButton("Выбрать фото",(d,w)->{
                Intent pick=new Intent(Intent.ACTION_OPEN_DOCUMENT);
                pick.setType("image/*");pick.addCategory(Intent.CATEGORY_OPENABLE);
                startActivityForResult(pick,7301);
            })
            .setNegativeButton("Отмена",null).show();
    }

    private void editScheduleText(String initial){
        EditText input=new EditText(this);
        input.setGravity(Gravity.TOP|Gravity.START);
        input.setMinLines(8);
        input.setText(initial);
        input.setHint("Одна строка на урок:\nПонедельник; 08:00-08:45; Алгебра; 35");
        new AlertDialog.Builder(this).setTitle("Расписание текстом").setMessage("Формат: День; время; предмет; кабинет. Можно вставить распознанный текст и поправить его.")
            .setView(input).setPositiveButton("Сохранить",(d,w)->{
                String[][] parsed=parseScheduleText(input.getText().toString());
                if(parsed==null){new AlertDialog.Builder(this).setMessage("Не удалось распознать строки. Используй формат: День; 08:00-08:45; Предмет; кабинет").setPositiveButton("Понятно",null).show();return;}
                lessons=parsed;ScheduleStore.save(this,lessons);WidgetBaseProvider.refreshAll(this);recreate();
                Toast.makeText(this,"Расписание сохранено!",Toast.LENGTH_LONG).show();
            }).setNegativeButton("Отмена",null).show();
    }

    private String[][] parseScheduleText(String raw){
        java.util.ArrayList<java.util.ArrayList<String>> result=new java.util.ArrayList<>();
        for(int i=0;i<5;i++) result.add(new java.util.ArrayList<>());
        if(raw==null) return null;
        String[] lines=raw.split("\\r?\\n");
        int currentDay=-1, accepted=0;
        java.util.regex.Pattern timePattern=java.util.regex.Pattern.compile("(\\d{1,2}:\\d{2})\\s*[-–—]\\s*(\\d{1,2}:\\d{2})");
        for(String original:lines){
            String line=original.trim().replace('–','-').replace('—','-');
            if(line.isEmpty()) continue;
            String lower=line.toLowerCase(new Locale("ru")).replace('ё','е');
            int explicitDay=-1;
            String[] dayNames={"понедельник","вторник","среда","четверг","пятница"};
            String[] dayShort={"пн","вт","ср","чт","пт"};
            for(int d=0;d<5;d++){
                if(lower.matches("^"+dayNames[d]+"\\s*[:;,-]?\\s*.*") || lower.startsWith(dayShort[d]+" ") || lower.equals(dayShort[d]) || lower.startsWith(dayShort[d]+":") || lower.startsWith(dayShort[d]+".")){
                    explicitDay=d;
                    String prefix=lower.startsWith(dayNames[d])?dayNames[d]:dayShort[d];
                    line=line.substring(Math.min(prefix.length(),line.length())).trim().replaceFirst("^[\\s:;,|]+","");
                    currentDay=d;
                    break;
                }
            }
            if(explicitDay>=0 && line.trim().isEmpty()) continue;
            int day=explicitDay>=0?explicitDay:currentDay;
            if(day<0) continue;
            java.util.regex.Matcher tm=timePattern.matcher(line);
            if(!tm.find()) continue;
            String begin=tm.group(1).trim(), finish=tm.group(2).trim();
            int beginMin=safeMinutes(begin,-1), finishMin=safeMinutes(finish,-1);
            if(beginMin<0||finishMin<=beginMin||beginMin>=1440||finishMin>1440) continue;
            String tail=line.substring(tm.end()).trim().replaceFirst("^[\\s;|,\\t]+","");
            String subject="",room="";
            String[] fields=tail.split("[;|,\\t]",3);
            if(fields.length>0) subject=fields[0].trim();
            if(fields.length>1) room=fields[1].trim();
            if(fields.length==1){
                java.util.regex.Matcher roomMatcher=java.util.regex.Pattern.compile("(?i)\\s+(?:каб(?:инет)?\\.?|ауд\\.?)\\s*№?\\s*([\\w-]+)$").matcher(tail);
                if(roomMatcher.find()){room=roomMatcher.group(1);subject=tail.substring(0,roomMatcher.start()).trim();}
            }
            if(subject.isEmpty()) subject=tail.trim();
            if(subject.isEmpty()) continue;
            room=room.replaceFirst("(?i)^(?:каб(?:инет)?\\.?|ауд\\.?)\\s*№?\\s*","");
            result.get(day).add(begin+"–"+finish+" | "+subject+" | "+room);
            accepted++;
        }
        if(accepted==0) return null;
        String[][] out=new String[5][];
        for(int d=0;d<5;d++){
            java.util.Collections.sort(result.get(d),(a,b)->safeMinutes(a.split("\\|")[0].split("–")[0],0)-safeMinutes(b.split("\\|")[0].split("–")[0],0));
            out[d]=result.get(d).toArray(new String[0]);
        }
        return out;
    }

    @Override protected void onActivityResult(int requestCode,int resultCode,Intent data){
        super.onActivityResult(requestCode,resultCode,data);
        if(requestCode==7302 && resultCode==RESULT_OK && data!=null && data.getData()!=null){
            Uri photo=data.getData();
            try{
                getContentResolver().takePersistableUriPermission(photo,Intent.FLAG_GRANT_READ_URI_PERMISSION);
                getPreferences(0).edit().putString("wallpaper_uri",photo.toString()).apply();
                Toast.makeText(this,"Фото установлено на фон! 📸",Toast.LENGTH_SHORT).show();
                recreate();
            }catch(Exception error){
                Toast.makeText(this,"Не получилось сохранить доступ к фото.",Toast.LENGTH_LONG).show();
            }
            return;
        }
        if(requestCode==7301 && resultCode==RESULT_OK && data!=null && data.getData()!=null){
            Uri uri=data.getData();
            try{
                Bitmap bitmap;
                try(InputStream stream=getContentResolver().openInputStream(uri)){
                    bitmap=BitmapFactory.decodeStream(stream);
                }
                if(bitmap==null)throw new Exception("Image decode failed");
                Toast.makeText(this,"Читаю расписание на фото…",Toast.LENGTH_SHORT).show();
                new Thread(()->{
                    TessBaseAPI tess=new TessBaseAPI();
                    try{
                        File base=new File(getFilesDir(),"tesseract");
                        File dataDir=new File(base,"tessdata");
                        if(!dataDir.exists() && !dataDir.mkdirs())throw new Exception("Cannot create OCR folder");
                        File trained=new File(dataDir,"rus.traineddata");
                        if(!trained.exists()){
                            try(InputStream in=getAssets().open("tessdata/rus.traineddata");
                                FileOutputStream out=new FileOutputStream(trained)){
                                byte[] buffer=new byte[8192];int count;
                                while((count=in.read(buffer))!=-1)out.write(buffer,0,count);
                            }
                        }
                        if(!tess.init(base.getAbsolutePath(),"rus"))throw new Exception("Russian OCR model unavailable");
                        tess.setImage(bitmap);
                        String recognized=tess.getUTF8Text();
                        tess.recycle();
                        runOnUiThread(()->editScheduleText(recognized));
                    }catch(Exception error){
                        try{tess.recycle();}catch(Exception ignored){}
                        runOnUiThread(()->Toast.makeText(this,"Не удалось распознать фото. Попробуй более чёткий снимок или введи расписание вручную.",Toast.LENGTH_LONG).show());
                    }finally{bitmap.recycle();}
                }).start();
            }catch(Exception e){Toast.makeText(this,"Не удалось открыть фотографию.",Toast.LENGTH_LONG).show();}
        }
    }

    private void showCheatSheetClasses(){
        String[] classes={"5 класс","6 класс","7 класс","8 класс","9 класс","10 класс","11 класс"};
        new AlertDialog.Builder(this).setTitle("Выбери класс").setItems(classes,(d,which)->showCheatSheetSubjects(which+5)).show();
    }

    private void showCheatSheetSubjects(int grade){
        String[] subjects={"Математика","Вероятность и статистика","Русский язык","Русский практикум","Литература","Английский язык","История","География","Биология","Физика","Химия","Информатика","Труд","ИЗО","Музыка","Разговоры о важном"};
        new AlertDialog.Builder(this).setTitle(grade+" класс · предметы").setItems(subjects,(d,which)->showCheatSheet(grade,subjects[which])).show();
    }

    private void showCheatSheet(int grade,String subject){
        String body;
        if(subject.equals("Математика")) body=grade<=6?"Дроби: a/b. Чтобы сложить дроби с разными знаменателями, приведи их к общему знаменателю.\nПроценты: p% = p/100.\nПериметр прямоугольника: P=2(a+b). Площадь: S=ab.":grade<=8?"Линейное уравнение: ax+b=0 ⇒ x=−b/a.\nФормулы: (a+b)²=a²+2ab+b²; (a−b)²=a²−2ab+b².\nПифагор: a²+b²=c².":"Квадратное уравнение: ax²+bx+c=0; D=b²−4ac; x=(-b±√D)/(2a).\nФункция: y=kx+b.\nТригонометрия: sin²x+cos²x=1.";
        else if(subject.equals("Вероятность и статистика")) body="Среднее арифметическое: (x₁+…+xₙ)/n.\nВероятность события: P=m/n, где m — благоприятные исходы, n — все равновозможные исходы.\nСумма вероятностей противоположных событий равна 1.";
        else if(subject.equals("Русский практикум")) body="Проверяй орфограмму: найди правило → подбери проверочное слово → объясни написание.\nВ сложном предложении найди грамматические основы и расставь знаки препинания.";
        else if(subject.equals("Труд")) body="Перед работой: цель → эскиз → материалы и инструменты → план → техника безопасности → проверка результата.\nНа чертеже указывай размеры и соблюдай масштаб.";
        else if(subject.equals("ИЗО")) body="Основные цвета: красный, жёлтый, синий.\nТёплые цвета: красный, оранжевый, жёлтый; холодные: синий, голубой, зелёный.\nКомпозиция: центр внимания, баланс, контраст.";
        else if(subject.equals("Музыка")) body="Ритм — организация длительностей; мелодия — последовательность звуков; темп — скорость исполнения.\nНоты: до–ре–ми–фа–соль–ля–си.\nДинамика: piano (тихо), forte (громко).";
        else if(subject.equals("Разговоры о важном")) body="Для обсуждения темы: сформулируй главную мысль → приведи 2 аргумента → пример из жизни или истории → сделай вывод.\nУважай другие точки зрения и проверяй факты.";
        else if(subject.equals("Физика")) body="Скорость: v=s/t. Путь: s=vt.\nПлотность: ρ=m/V. Сила: F=ma.\nРабота: A=Fs. Мощность: P=A/t.\nДавление: p=F/S.";
        else if(subject.equals("Химия")) body="Вещество состоит из атомов и молекул.\nМассовая доля: ω=m(вещества)/m(смеси)·100%.\nСохраняются число атомов каждого элемента и общий заряд.";
        else if(subject.equals("Биология")) body="Клетка — структурная единица живого организма.\nЯдро хранит наследственную информацию (ДНК).\nФотосинтез: углекислый газ + вода → глюкоза + кислород (на свету).";
        else if(subject.equals("География")) body="Экватор — 0° широты. Нулевой меридиан — 0° долготы.\nШирота бывает северная и южная; долгота — восточная и западная.\nМасштаб показывает отношение расстояния на карте к реальному.";
        else if(subject.equals("История")) body="Разбирай событие по схеме: дата → место → участники → причины → ход → последствия.\nДля ответа сравнивай источники и различай факт и оценку.";
        else if(subject.equals("Русский язык")) body="Грамматическая основа: подлежащее + сказуемое.\nПричастие обозначает признак по действию; деепричастие — добавочное действие.\nПроверяй безударные гласные подбором проверочного слова.";
        else if(subject.equals("Литература")) body="Для анализа произведения: автор → эпоха → тема → идея → конфликт → герои → композиция → художественные средства.\nТема — о чём текст; идея — что автор хотел сказать.";
        else if(subject.equals("Английский язык")) body="Present Simple: I/you/we/they + V; he/she/it + V-s.\nPast Simple: V-ed или 2-я форма неправильного глагола.\nFuture Simple: will + V.";
        else if(subject.equals("Информатика")) body="Алгоритм — точная последовательность действий.\n1 байт = 8 бит. Двоичные цифры: 0 и 1.\nУсловие: if; повторение: for/while; вывод: print.";
        else body="Повторяй определения, ключевые правила и примеры из своего учебника.";
        int sheetBg=dark?0xFF211D2B:0xFFFFFCFF;
        int sheetText=dark?0xFFF7F2FF:0xFF211B2B;
        int sheetMuted=dark?0xFFC9BBDD:0xFF665A78;
        int sheetAccent=dark?0xFFD8BFFF:0xFF6845A0;

        LinearLayout sheet=new LinearLayout(this);
        sheet.setOrientation(LinearLayout.VERTICAL);
        sheet.setPadding(dp(20),dp(18),dp(20),dp(18));
        sheet.setBackgroundColor(sheetBg);

        TextView eyebrow=text("ШПАРГАЛКА · "+grade+" КЛАСС",11,sheetAccent,true);
        eyebrow.setLetterSpacing(.10f);
        sheet.addView(eyebrow);

        TextView heading=text(subject,22,sheetText,true);
        heading.setPadding(0,dp(7),0,dp(12));
        sheet.addView(heading);

        View divider=new View(this);
        divider.setBackgroundColor(dark?0xFF51445F:0xFFE6DDED);
        sheet.addView(divider,new LinearLayout.LayoutParams(-1,dp(1)));

        TextView content=text(body,15,sheetText,false);
        content.setLineSpacing(dp(5),1.05f);
        content.setPadding(0,dp(16),0,dp(12));
        sheet.addView(content);

        TextView note=text("Подсказка: используй памятку для повторения и обязательно сверяйся с учебником.",12,sheetMuted,false);
        note.setPadding(0,dp(8),0,dp(4));
        sheet.addView(note);

        AlertDialog dialog=new AlertDialog.Builder(this).setView(sheet).create();
        dialog.setOnShowListener(ignored->{
            if(dialog.getWindow()!=null)dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        });
        dialog.show();
        dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        android.widget.Button close=new android.widget.Button(this);
        close.setText("ПОНЯТНО");
        close.setTextColor(sheetAccent);
        close.setBackgroundTintList(android.content.res.ColorStateList.valueOf(sheetBg));
        close.setOnClickListener(v->dialog.dismiss());
        LinearLayout.LayoutParams closeParams=new LinearLayout.LayoutParams(-1,-2);
        closeParams.topMargin=dp(4);
        sheet.addView(close,closeParams);
    }

    private void showFakeAccess(){
        LinearLayout panel=new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setGravity(Gravity.CENTER_HORIZONTAL);
        panel.setPadding(dp(14),dp(14),dp(14),dp(14));
        panel.setBackgroundColor(dark?0xFF17151D:0xFFF5F1FA);

        TextView message=text("Пшол вон отсюда",22,dark?0xFFFFD6D6:0xFF9D2435,true);
        message.setGravity(Gravity.CENTER);
        message.setPadding(0,dp(4),0,dp(12));
        panel.addView(message,new LinearLayout.LayoutParams(-1,-2));

        ImageView ronaldo=new ImageView(this);
        ronaldo.setImageResource(R.drawable.ronaldo_reaction);
        ronaldo.setAdjustViewBounds(true);
        ronaldo.setScaleType(ImageView.ScaleType.FIT_CENTER);
        LinearLayout.LayoutParams imageParams=new LinearLayout.LayoutParams(-1,dp(235));
        panel.addView(ronaldo,imageParams);

        new AlertDialog.Builder(this)
            .setView(panel)
            .setPositiveButton("Понял 😂",null)
            .show();
    }

    private void showSettings(){
        LinearLayout box=new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(20),dp(8),dp(20),dp(8));
        box.setBackgroundColor(pageColor);

        TextView appearance=text("ВНЕШНИЙ ВИД",11,mutedText,true);
        appearance.setPadding(0,dp(8),0,dp(5));
        box.addView(appearance);

        Switch themeSwitch=new Switch(this);
        themeSwitch.setText("Тёмная тема приложения");
        themeSwitch.setTextColor(cardText);
        themeSwitch.setChecked(dark);
        box.addView(themeSwitch);
        themeSwitch.setOnCheckedChangeListener((button,checked)->{
            getPreferences(0).edit().putBoolean("dark_theme",checked).apply();
            dark=checked;
            recreate();
        });

        Switch widgetSwitch=new Switch(this);
        widgetSwitch.setText("Тёмные виджеты");
        widgetSwitch.setTextColor(cardText);
        widgetSwitch.setChecked(darkWidgets);
        box.addView(widgetSwitch);
        widgetSwitch.setOnCheckedChangeListener((button,checked)->{
            darkWidgets=checked;
            getSharedPreferences("widget_settings",MODE_PRIVATE).edit().putBoolean("dark_widgets",checked).apply();
            com.kogdazhedomoi.WidgetBaseProvider.ensureUpdates(this);
        });

        android.content.SharedPreferences patternPrefs=getSharedPreferences("widget_settings",MODE_PRIVATE);
        Switch patternsSwitch=new Switch(this);
        patternsSwitch.setText("Автоматические узоры по предмету");
        patternsSwitch.setTextColor(cardText);
        patternsSwitch.setChecked(patternPrefs.getBoolean("auto_patterns",true));
        box.addView(patternsSwitch);
        patternsSwitch.setOnCheckedChangeListener((button,checked)->{
            patternPrefs.edit().putBoolean("auto_patterns",checked).apply();
            com.kogdazhedomoi.WidgetBaseProvider.refreshAll(this);
        });

        TextView intensityLabel=text("ИНТЕНСИВНОСТЬ УЗОРОВ",11,mutedText,true);
        intensityLabel.setPadding(0,dp(8),0,dp(4));
        box.addView(intensityLabel);
        String[] intensityNames={"Слабая","Средняя","Яркая"};
        android.widget.Spinner intensityPicker=new android.widget.Spinner(this);
        android.widget.ArrayAdapter<String> intensityAdapter=themedSpinnerAdapter(intensityNames);
        intensityAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        intensityPicker.setAdapter(intensityAdapter);
        intensityPicker.setBackgroundTintList(android.content.res.ColorStateList.valueOf(themeAccent));
        intensityPicker.setSelection(Math.max(0,Math.min(2,patternPrefs.getInt("pattern_intensity",1))));
        box.addView(intensityPicker);
        intensityPicker.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener(){
            public void onNothingSelected(android.widget.AdapterView<?> parent){}
            public void onItemSelected(android.widget.AdapterView<?> parent,View view,int position,long id){
                if(patternPrefs.getInt("pattern_intensity",1)==position)return;
                patternPrefs.edit().putInt("pattern_intensity",position).apply();
                com.kogdazhedomoi.WidgetBaseProvider.refreshAll(MainActivity.this);
            }
        });

        View divider=new View(this);
        divider.setBackgroundColor(dark?0x557F6C9C:0x557A668F);
        LinearLayout.LayoutParams dividerParams=new LinearLayout.LayoutParams(-1,dp(1));
        dividerParams.topMargin=dp(12);dividerParams.bottomMargin=dp(10);
        box.addView(divider,dividerParams);

        TextView styleLabel=text("ТЕМА ПРИЛОЖЕНИЯ И ВИДЖЕТОВ",11,mutedText,true);
        styleLabel.setPadding(0,dp(8),0,dp(5));
        box.addView(styleLabel);
        String[] themeNames={"Ледяное стекло","Киноплёнка 90-х","Киберпанк: неон","Северное сияние","Arcade Pop","Космос"};
        android.widget.Spinner themePicker=new android.widget.Spinner(this);
        android.widget.ArrayAdapter<String> themeAdapter=themedSpinnerAdapter(themeNames);
        themeAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        themePicker.setAdapter(themeAdapter);
        themePicker.setBackgroundTintList(android.content.res.ColorStateList.valueOf(themeAccent));
        themePicker.setSelection(Math.max(0,Math.min(5,visualTheme)));
        box.addView(themePicker);
        themePicker.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener(){
            public void onNothingSelected(android.widget.AdapterView<?> parent){}
            public void onItemSelected(android.widget.AdapterView<?> parent,View view,int position,long id){
                if(visualTheme==position)return;
                visualTheme=position;
                themeAccent=visualTheme==2?neonColor:visualTheme==1?0xFFFF9E52:visualTheme==3?0xFF42E6B4:visualTheme==4?0xFFFF4FD8:visualTheme==5?0xFF8B7CFF:0xFF9DBDCE;
                dark=true;
                getPreferences(0).edit().putInt("visual_theme",visualTheme).putBoolean("dark_theme",true).apply();
                getSharedPreferences("widget_settings",MODE_PRIVATE).edit().putInt("visual_theme",visualTheme).putInt("neon_color",neonColor).putBoolean("dark_widgets",true).apply();
                darkWidgets=true;
                WidgetBaseProvider.refreshAll(MainActivity.this);
                recreate();
            }
        });
        String[] colorNames={"Голубой","Фиолетовый","Розовый","Красный","Зелёный","Оранжевый","Жёлтый","Ледяной"};
        int[] colors={0xFF00D9FF,0xFFA855F7,0xFFFF45B5,0xFFFF4545,0xFF39E879,0xFFFF9D32,0xFFFFE34A,0xFFD8F4FF};
        String selectedNeonName="Голубой";
        for(int i=0;i<colors.length;i++)if(colors[i]==neonColor)selectedNeonName=colorNames[i];
        TextView wallpaperButton=text("🖼  МОЁ ФОТО НА ФОНЕ",14,cardText,true);
        wallpaperButton.setGravity(Gravity.CENTER);
        wallpaperButton.setPadding(dp(12),dp(12),dp(12),dp(12));
        wallpaperButton.setBackground(new LessonDrawable("ИЗО"));
        box.addView(wallpaperButton);
        wallpaperButton.setOnClickListener(v->{
            Intent pick=new Intent(Intent.ACTION_OPEN_DOCUMENT);
            pick.addCategory(Intent.CATEGORY_OPENABLE);
            pick.setType("image/*");
            pick.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION|Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);
            startActivityForResult(pick,7302);
        });
        TextView clearWallpaper=text("Убрать своё фото · вернуть узор темы",12,mutedText,false);
        clearWallpaper.setGravity(Gravity.CENTER);
        clearWallpaper.setPadding(0,dp(6),0,dp(8));
        box.addView(clearWallpaper);
        clearWallpaper.setOnClickListener(v->{getPreferences(0).edit().remove("wallpaper_uri").apply();recreate();});
        TextView neonColorButton=text("🎨  Цвет неона: "+selectedNeonName,14,cardText,true);
        neonColorButton.setPadding(0,dp(10),0,dp(10));
        neonColorButton.setEnabled(visualTheme==2);
        neonColorButton.setAlpha(visualTheme==2?1f:.42f);
        box.addView(neonColorButton);
        neonColorButton.setOnClickListener(v->{
            if(visualTheme!=2){
                Toast.makeText(this,"Сначала выбери тему «Неон»",Toast.LENGTH_SHORT).show();
                return;
            }
            int selected=-1;
            for(int i=0;i<colors.length;i++)if(colors[i]==neonColor)selected=i;
            new AlertDialog.Builder(this).setTitle("Цвет неоновой подсветки")
                .setSingleChoiceItems(colorNames,selected,(d,which)->{
                    neonColor=colors[which];themeAccent=neonColor;
                    getPreferences(0).edit().putInt("neon_color",neonColor).apply();
                    getSharedPreferences("widget_settings",MODE_PRIVATE).edit().putInt("neon_color",neonColor).apply();
                    WidgetBaseProvider.refreshAll(this);
                    d.dismiss();recreate();
                }).setNegativeButton("Отмена",null).show();
        });

        TextView reminders=text("НАПОМИНАНИЯ",11,mutedText,true);
        reminders.setPadding(0,dp(4),0,dp(5));
        box.addView(reminders);
        Switch homeworkSwitch=new Switch(this);
        homeworkSwitch.setText("Напоминать о домашке");
        homeworkSwitch.setTextColor(cardText);
        boolean enabled=getPreferences(0).getBoolean("homework_reminder",false);
        homeworkSwitch.setChecked(enabled);
        box.addView(homeworkSwitch);
        TextView timeHint=text("Каждый день в 18:00",12,mutedText,false);
        timeHint.setPadding(0,dp(3),0,dp(5));
        box.addView(timeHint);
        homeworkSwitch.setOnCheckedChangeListener((button,checked)->{
            if(checked){
                if(Build.VERSION.SDK_INT>=33 && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)!=PackageManager.PERMISSION_GRANTED){
                    getPreferences(0).edit().putBoolean("pending_homework_reminder",true).apply();
                    requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS},7102);
                }else{
                    getPreferences(0).edit().putBoolean("homework_reminder",true).apply();
                    HomeworkReminderReceiver.schedule(this);
                }
            }else{
                getPreferences(0).edit().putBoolean("homework_reminder",false).putBoolean("pending_homework_reminder",false).apply();
                HomeworkReminderReceiver.cancel(this);
            }
        });

        TextView nameButton=text("✎  Изменить имя или прозвище",14,cardText,true);
        nameButton.setPadding(0,dp(16),0,dp(8));
        box.addView(nameButton);
        nameButton.setOnClickListener(v->{editNickname();});

        AlertDialog settingsDialog=new AlertDialog.Builder(this).setTitle("Настройки").setView(box)
            .setPositiveButton("Готово",null).show();
        if(settingsDialog.getWindow()!=null) settingsDialog.getWindow().setBackgroundDrawable(new android.graphics.drawable.ColorDrawable(pageColor));
        int dialogTitleId=getResources().getIdentifier("alertTitle","id","android");
        TextView dialogTitle=settingsDialog.findViewById(dialogTitleId);
        if(dialogTitle!=null) dialogTitle.setTextColor(cardText);
        settingsDialog.getButton(AlertDialog.BUTTON_POSITIVE).setTextColor(themeAccent);
    }

    private void requestExactAlarmAccessIfNeeded(){
        if(Build.VERSION.SDK_INT<31) return;
        AlarmManager alarmManager=(AlarmManager)getSystemService(ALARM_SERVICE);
        if(alarmManager==null || alarmManager.canScheduleExactAlarms()) return;
        if(getPreferences(0).getBoolean("exact_alarm_prompted",false)) return;
        new AlertDialog.Builder(this)
            .setTitle("Точный таймер уроков")
            .setMessage("Чтобы виджеты точнее обновляли обратный отсчёт до конца урока и начала следующего даже при выключенном экране, разреши приложению планировать точные будильники. Доступ к часам телефона не нужен — приложение сверяется с системным временем.")
            .setPositiveButton("Разрешить",(dialog,which)->{
                getPreferences(0).edit().putBoolean("exact_alarm_prompted",true).apply();
                try{
                    Intent settingsIntent=new Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM,
                        Uri.parse("package:"+getPackageName()));
                    startActivity(settingsIntent);
                }catch(Exception ignored){}
            })
            .setNegativeButton("Пока нет",(dialog,which)->getPreferences(0).edit().putBoolean("exact_alarm_prompted",true).apply())
            .show();
    }

    @Override protected void onResume(){
        super.onResume();
        WidgetBaseProvider.ensureUpdates(this);
    }

    @Override public void onRequestPermissionsResult(int requestCode,String[] permissions,int[] grantResults){
        super.onRequestPermissionsResult(requestCode,permissions,grantResults);
        if(requestCode==7102){
            boolean granted=grantResults.length>0 && grantResults[0]==PackageManager.PERMISSION_GRANTED;
            getPreferences(0).edit().putBoolean("pending_homework_reminder",false).putBoolean("homework_reminder",granted).apply();
            if(granted) HomeworkReminderReceiver.schedule(this);
            else new AlertDialog.Builder(this).setMessage("Разреши уведомления для приложения в настройках телефона, чтобы получать напоминания о домашке.")
                .setPositiveButton("Понятно",null).show();
        }
    }

    private void editNickname(){
        EditText field=new EditText(this);
        field.setSingleLine(true);
        field.setFilters(new InputFilter[]{new InputFilter.LengthFilter(12)});
        field.setHint("До 12 символов");
        field.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
        field.setText(nickname);
        new AlertDialog.Builder(this).setTitle("Как к тебе обращаться?")
            .setView(field)
            .setPositiveButton("Сохранить",(d,w)->{
                nickname=field.getText().toString().trim();
                getPreferences(0).edit().putString("nickname",nickname).apply();
                recreate();
            }).setNegativeButton("Отмена",null).show();
    }

    private void showWeekSchedule(){
        ScrollView sc=new ScrollView(this);sc.setFillViewport(true);sc.setBackgroundColor(pageColor);
        LinearLayout content=new LinearLayout(this);content.setOrientation(LinearLayout.VERTICAL);content.setPadding(dp(16),dp(16),dp(16),dp(20));content.setBackgroundColor(pageColor);
        LinearLayout hero=new LinearLayout(this);hero.setOrientation(LinearLayout.VERTICAL);hero.setPadding(dp(17),dp(16),dp(17),dp(16));hero.setBackground(new HeroDrawable());
        TextView over=text("ТВОЯ НЕДЕЛЯ",10,dark?0xFFE9E0FF:0xFF17131D,true);over.setLetterSpacing(.16f);hero.addView(over);
        TextView heading=text("Расписание уроков",21,dark?Color.WHITE:Color.BLACK,true);heading.setPadding(0,dp(4),0,dp(3));hero.addView(heading);
        hero.addView(text("Выбери день — покажу только его уроки",12,dark?0xFFE9E4F4:0xFF17131D,false));content.addView(hero,new LinearLayout.LayoutParams(-1,-2));
        LinearLayout tabs=new LinearLayout(this);tabs.setOrientation(LinearLayout.HORIZONTAL);tabs.setGravity(Gravity.CENTER);tabs.setPadding(0,dp(12),0,dp(7));content.addView(tabs,new LinearLayout.LayoutParams(-1,-2));
        LinearLayout lessonPanel=new LinearLayout(this);lessonPanel.setOrientation(LinearLayout.VERTICAL);content.addView(lessonPanel,new LinearLayout.LayoutParams(-1,-2));
        int today=Calendar.getInstance().get(Calendar.DAY_OF_WEEK)-Calendar.MONDAY;final int[] selectedDay={today>=0&&today<5?today:0};final TextView[] tabViews=new TextView[5];
        final Runnable[] renderDayRef=new Runnable[1];renderDayRef[0]=()->{
            lessonPanel.removeAllViews();
            for(int d=0;d<5;d++){TextView tab=tabViews[d];if(tab!=null){boolean selected=d==selectedDay[0];tab.setTextColor(selected?0xFFFFFFFF:(dark?0xFFD6C8EC:0xFF665483));tab.setBackground(selected?new HeroDrawable():new LessonDrawable(d==0?"Русский язык":d==1?"Алгебра":d==2?"Биология":d==3?"География":"Английский"));tab.setAlpha(selected?1f:.82f);}}
            int d=selectedDay[0];LinearLayout dayHeader=new LinearLayout(this);dayHeader.setGravity(Gravity.CENTER_VERTICAL);dayHeader.setPadding(dp(13),dp(12),dp(13),dp(12));dayHeader.setBackground(new LessonDrawable(d==0?"Русский язык":d==1?"Алгебра":d==2?"Биология":d==3?"География":"Английский"));
            TextView dayName=text(new String[]{"ПН · ПОНЕДЕЛЬНИК","ВТ · ВТОРНИК","СР · СРЕДА","ЧТ · ЧЕТВЕРГ","ПТ · ПЯТНИЦА"}[d],13,cardText,true);dayHeader.addView(dayName,new LinearLayout.LayoutParams(0,-2,1));dayHeader.addView(text(lessons[d].length+" уроков",11,mutedText,true));
            LinearLayout.LayoutParams hp=new LinearLayout.LayoutParams(-1,-2);hp.bottomMargin=dp(9);lessonPanel.addView(dayHeader,hp);
            for(int i=0;i<lessons[d].length;i++){
                String[] parts=lessons[d][i].split("\\|",-1);String time=parts.length>0?parts[0].trim():"";String subject=parts.length>1?parts[1].trim():"Урок";String room=parts.length>2?parts[2].trim():"";
                LinearLayout row=new LinearLayout(this);row.setOrientation(LinearLayout.VERTICAL);row.setPadding(dp(13),dp(11),dp(13),dp(10));row.setBackground(new LessonDrawable(subject));
                TextView meta=text("УРОК "+(i+1)+"   ·   "+time,10,mutedText,true);meta.setLetterSpacing(.04f);row.addView(meta);
                TextView subjectView=text(subject,16,cardText,true);subjectView.setPadding(0,dp(3),0,dp(1));row.addView(subjectView);row.addView(text("⌖  "+room,11,mutedText,false));
                LinearLayout.LayoutParams rp=new LinearLayout.LayoutParams(-1,-2);rp.bottomMargin=dp(8);lessonPanel.addView(row,rp);
                final int dragDay=d,dragIndex=i;row.setOnLongClickListener(v->{ClipData data=ClipData.newPlainText("lesson",dragDay+":"+dragIndex);v.startDrag(data,new View.DragShadowBuilder(v),null,0);Toast.makeText(this,"Зажми карточку и перетащи, чтобы поменять порядок",Toast.LENGTH_SHORT).show();return true;});
                row.setOnDragListener((target,event)->{if(event.getAction()==DragEvent.ACTION_DRAG_STARTED)return event.getClipDescription().hasMimeType("text/plain");if(event.getAction()==DragEvent.ACTION_DRAG_ENTERED){target.setAlpha(.6f);return true;}if(event.getAction()==DragEvent.ACTION_DRAG_EXITED){target.setAlpha(1f);return true;}if(event.getAction()==DragEvent.ACTION_DROP){target.setAlpha(1f);try{String[] from=event.getClipData().getItemAt(0).getText().toString().split(":");int fromDay=Integer.parseInt(from[0]),fromIndex=Integer.parseInt(from[1]);String temp=lessons[fromDay][fromIndex];lessons[fromDay][fromIndex]=lessons[dragDay][dragIndex];lessons[dragDay][dragIndex]=temp;ScheduleStore.save(this,lessons);WidgetBaseProvider.refreshAll(this);Toast.makeText(this,"Порядок сохранён!",Toast.LENGTH_SHORT).show();renderDayRef[0].run();return true;}catch(Exception ignored){return false;}}if(event.getAction()==DragEvent.ACTION_DRAG_ENDED)target.setAlpha(1f);return true;});
            }
            TextView note=text("🔥 Бананыч напоминает: ещё немного — и свобода!",11,mutedText,true);note.setGravity(Gravity.CENTER);note.setPadding(0,dp(11),0,dp(5));lessonPanel.addView(note);
        };
        String[] labels={"ПН","ВТ","СР","ЧТ","ПТ"};for(int d=0;d<5;d++){final int day=d;TextView tab=text(labels[d],13,dark?0xFFD6C8EC:0xFF665483,true);tab.setGravity(Gravity.CENTER);tab.setPadding(dp(5),dp(11),dp(5),dp(11));LinearLayout.LayoutParams tp=new LinearLayout.LayoutParams(0,-2,1);tp.setMargins(dp(2),0,dp(2),0);tabs.addView(tab,tp);tabViews[d]=tab;tab.setOnClickListener(v->{selectedDay[0]=day;renderDayRef[0].run();});}
        renderDayRef[0].run();sc.addView(content);AlertDialog dialog=new AlertDialog.Builder(this).setView(sc).setPositiveButton("Готово",null).create();dialog.show();
        if(dialog.getWindow()!=null){dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);dialog.getWindow().setLayout(-1,(int)(getResources().getDisplayMetrics().heightPixels*.88f));}dialog.getButton(AlertDialog.BUTTON_POSITIVE).setTextColor(dark?0xFFD8C8F4:0xFF665080);
    }

    private long dayStamp(Calendar source){
        java.util.Calendar utc=new java.util.GregorianCalendar(java.util.TimeZone.getTimeZone("UTC"));
        utc.clear();
        utc.set(source.get(Calendar.YEAR),source.get(Calendar.MONTH),source.get(Calendar.DAY_OF_MONTH),0,0,0);
        return utc.getTimeInMillis()/86400000L;
    }

    private int safeMinutes(String value,int fallback){
        try{return minutes(value.trim());}catch(Exception ignored){return fallback;}
    }

    private int blendAtmosphere(int base,int accent){
        int r=(Color.red(base)*88+Color.red(accent)*12)/100;
        int g=(Color.green(base)*88+Color.green(accent)*12)/100;
        int b=(Color.blue(base)*88+Color.blue(accent)*12)/100;
        return Color.rgb(r,g,b);
    }

    private int blendTheme(int base,int accent){
        int r=(Color.red(base)*65+Color.red(accent)*35)/100;
        int g=(Color.green(base)*65+Color.green(accent)*35)/100;
        int b=(Color.blue(base)*65+Color.blue(accent)*35)/100;
        return Color.rgb(r,g,b);
    }

    private TextView text(String value,int size,int color,boolean bold){
        TextView t=new TextView(this);t.setText(value);t.setTextSize(size);t.setTextColor(color);
        if(bold)t.setTypeface(null,android.graphics.Typeface.BOLD);
        return t;
    }
    private android.widget.ArrayAdapter<String> themedSpinnerAdapter(String[] values){
        return new android.widget.ArrayAdapter<String>(this,android.R.layout.simple_spinner_item,values){
            private TextView styledView(String value){
                TextView row=new TextView(MainActivity.this);
                row.setText(value);row.setTextColor(cardText);row.setTextSize(14);
                row.setBackgroundColor(pageColor);row.setPadding(dp(12),dp(10),dp(12),dp(10));
                return row;
            }
            @Override public View getView(int position,View convertView,android.view.ViewGroup parent){
                return styledView(getItem(position));
            }
            @Override public View getDropDownView(int position,View convertView,android.view.ViewGroup parent){
                return styledView(getItem(position));
            }
        };
    }
    private int dp(float v){return (int)(v*getResources().getDisplayMetrics().density+.5f);}
    private int minutes(String s){String[] p=s.split(":");return Integer.parseInt(p[0])*60+Integer.parseInt(p[1]);}

    private class PagePatternDrawable extends Drawable{
        private final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG);
        private Bitmap photo;
        PagePatternDrawable(){
            String saved=getPreferences(0).getString("wallpaper_uri",null);
            if(saved!=null){
                try{
                    Uri uri=Uri.parse(saved);
                    BitmapFactory.Options opts=new BitmapFactory.Options();
                    opts.inJustDecodeBounds=true;
                    try(InputStream in=getContentResolver().openInputStream(uri)){BitmapFactory.decodeStream(in,null,opts);}
                    int sample=1;
                    while(opts.outWidth/sample>1200 || opts.outHeight/sample>1800)sample*=2;
                    opts.inJustDecodeBounds=false;opts.inSampleSize=sample;
                    try(InputStream in=getContentResolver().openInputStream(uri)){photo=BitmapFactory.decodeStream(in,null,opts);}
                }catch(Exception ignored){photo=null;}
            }
        }
        @Override public void draw(Canvas c){
            Rect b=getBounds();
            if(photo!=null){
                paint.setShader(new BitmapShader(photo,Shader.TileMode.CLAMP,Shader.TileMode.CLAMP));
                Matrix matrix=new Matrix();
                float scale=Math.max((float)b.width()/photo.getWidth(),(float)b.height()/photo.getHeight());
                matrix.setScale(scale,scale);
                matrix.postTranslate(b.left+(b.width()-photo.getWidth()*scale)/2f,b.top+(b.height()-photo.getHeight()*scale)/2f);
                paint.getShader().setLocalMatrix(matrix);
                c.drawRect(b,paint);paint.setShader(null);
                paint.setColor(dark?0x9907111B:0x88FFFFFF);c.drawRect(b,paint);paint.setColor(Color.WHITE);
                if(visualTheme!=5)return;
            }else{
                paint.setShader(new LinearGradient(b.left,b.top,b.right,b.bottom,new int[]{pageColor,blendTheme(pageColor,themeAccent),pageColor},null,Shader.TileMode.CLAMP));
                c.drawRect(b,paint);paint.setShader(null);
            }
            int flowPhase=(int)((System.currentTimeMillis()/600L)%3);int flowingAccent=visualTheme==2?(flowPhase==0?neonColor:flowPhase==1?0xFFFF4FD8:0xFF9B7CFF):visualTheme==3?(flowPhase==0?0xFF42E6B4:flowPhase==1?0xFF79F2D0:0xFF69D9FF):visualTheme==4?(flowPhase==0?0xFFFF4FD8:flowPhase==1?0xFF8BFF70:0xFFFFE45E):themeAccent;paint.setColor(visualTheme>=2&&visualTheme<=4?flowingAccent:themeAccent);paint.setAlpha(visualTheme==2?32:visualTheme==4?40:visualTheme==3?30:visualTheme==5?44:24);if(visualTheme>=2&&visualTheme<=4)getWindow().getDecorView().postInvalidateDelayed(420);
            paint.setStyle(Paint.Style.STROKE);paint.setStrokeWidth(dp(1.4f));
            if(visualTheme==0){ // fragmented glass panels
                for(int y=b.top+dp(24);y<b.bottom;y+=dp(115)){c.drawRoundRect(b.left+dp(8),y,b.right-dp(8),y+dp(62),dp(18),dp(18),paint);c.drawLine(b.left+dp(22),y+dp(22),b.right-dp(25),y+dp(22),paint);}
                for(int x=b.left+dp(28);x<b.right;x+=dp(74))c.drawLine(x,b.top,x+dp(36),b.bottom,paint);
            }else if(visualTheme==1){ // retro film perforations and frames
                for(int y=b.top+dp(28);y<b.bottom;y+=dp(155)){c.drawRoundRect(b.left+dp(10),y,b.right-dp(10),y+dp(90),dp(4),dp(4),paint);for(int x=b.left+dp(18);x<b.right;x+=dp(34)){c.drawRect(x,y-dp(7),x+dp(12),y+dp(2),paint);c.drawRect(x,y+dp(94),x+dp(12),y+dp(103),paint);}}
            }else if(visualTheme==2){ // cyber circuit traces
                for(int y=b.top+dp(30);y<b.bottom;y+=dp(125)){float x=b.left+dp(15);Path path=new Path();path.moveTo(x,y);path.lineTo(x+dp(38),y);path.lineTo(x+dp(38),y+dp(32));path.lineTo(b.right-dp(18),y+dp(32));path.lineTo(b.right-dp(18),y+dp(68));c.drawPath(path,paint);c.drawCircle(b.right-dp(18),y+dp(68),dp(5),paint);}
            }else if(visualTheme==3){ // flowing aurora ribbons
                for(int y=b.top+dp(65);y<b.bottom;y+=dp(190)){Path wave=new Path();wave.moveTo(b.left,y);wave.cubicTo(b.left+dp(70),y-dp(50),b.right-dp(65),y+dp(50),b.right,y);c.drawPath(wave,paint);wave.reset();wave.moveTo(b.left,y+dp(24));wave.cubicTo(b.left+dp(60),y-dp(12),b.right-dp(55),y+dp(75),b.right,y+dp(24));c.drawPath(wave,paint);}
            }else if(visualTheme==4){ // comic halftone dots and zigzag lightning
                for(int y=b.top+dp(35);y<b.bottom;y+=dp(78))for(int x=b.left+dp(22);x<b.right;x+=dp(28))c.drawCircle(x,y,dp(2),paint);
                for(int y=b.top+dp(80);y<b.bottom;y+=dp(220)){Path bolt=new Path();bolt.moveTo(b.right-dp(35),y);bolt.lineTo(b.right-dp(70),y+dp(42));bolt.lineTo(b.right-dp(28),y+dp(42));bolt.lineTo(b.right-dp(58),y+dp(86));c.drawPath(bolt,paint);}
            }else{ // Космос: спокойный фон и редкие мерцающие звёзды
                long tick=System.currentTimeMillis()/180L;
                paint.setStyle(Paint.Style.FILL);
                paint.setShader(new android.graphics.RadialGradient(b.left+b.width()*.24f,b.top+b.height()*.25f,dp(210),new int[]{0x443F39A0,0x1830478A,0x003D5AB8},null,Shader.TileMode.CLAMP));
                c.drawRect(b,paint);paint.setShader(null);
                paint.setShader(new android.graphics.RadialGradient(b.left+b.width()*.82f,b.top+b.height()*.72f,dp(230),new int[]{0x332A879B,0x123A6A9A,0x003A6A9A},null,Shader.TileMode.CLAMP));
                c.drawRect(b,paint);paint.setShader(null);
                float[][] stars={{.09f,.12f},{.27f,.08f},{.48f,.19f},{.76f,.11f},{.91f,.29f},{.17f,.43f},{.62f,.51f},{.84f,.73f},{.31f,.84f},{.68f,.91f}};
                for(int i=0;i<stars.length;i++){
                    float x=b.left+b.width()*stars[i][0],y=b.top+b.height()*stars[i][1];
                    float pulse=(float)(Math.sin(tick*.22+i*2.1)*.5+.5);
                    paint.setColor(i%3==0?0xFFFFE9B0:0xFFDCE8FF);
                    paint.setAlpha(35+(int)(pulse*190));
                    float radius=dp(i%3==0?2.2f:1.35f);
                    c.drawCircle(x,y,radius*(.75f+pulse*.45f),paint);
                    if(i%4==0){paint.setAlpha((int)(pulse*95));paint.setStrokeWidth(dp(1));paint.setStyle(Paint.Style.STROKE);c.drawLine(x-dp(4),y,x+dp(4),y,paint);c.drawLine(x,y-dp(4),x,y+dp(4),paint);paint.setStyle(Paint.Style.FILL);}
                }
                getWindow().getDecorView().postInvalidateDelayed(180);

            }
            paint.setStyle(Paint.Style.FILL);paint.setAlpha(255);
        }
        @Override public void setAlpha(int a){}
        @Override public void setColorFilter(android.graphics.ColorFilter f){}
        @Override public int getOpacity(){return photo==null?android.graphics.PixelFormat.OPAQUE:android.graphics.PixelFormat.TRANSLUCENT;}
    }

    private class HeroDrawable extends Drawable{
        Paint p=new Paint(3);
        @Override public void draw(Canvas c){
            Rect b=getBounds();RectF r=new RectF(b);
            int c1,c2,c3,motif;
            switch(visualTheme){
                case 1:c1=0xFF211711;c2=0xFF493020;c3=0xFF6D3C24;motif=0xFFFF9E52;break;
                case 2:c1=0xFF080B1B;c2=blendTheme(0xFF111A38,themeAccent);c3=0xFF17234A;motif=themeAccent;break;
                case 3:c1=0xFF071D20;c2=0xFF0D3B38;c3=0xFF14524A;motif=0xFF42E6B4;break;
                case 4:c1=0xFF1B0925;c2=0xFF43144D;c3=0xFF64205D;motif=0xFFFF4FD8;break;
                case 5:c1=0xFF050817;c2=0xFF111B3D;c3=0xFF241C55;motif=0xFF8B7CFF;break;
                default:c1=0xFF111923;c2=0xFF263746;c3=0xFF344F60;motif=0xFF9DBDCE;break;
            }
            p.setShader(new LinearGradient(b.left,b.top,b.right,b.bottom,new int[]{c1,c2,c3},null,Shader.TileMode.CLAMP));
            c.drawRoundRect(r,dp(24),dp(24),p);p.setShader(null);
            p.setColor(motif);p.setAlpha(visualTheme==2?135:visualTheme==3?105:visualTheme==4?125:75);p.setStyle(Paint.Style.STROKE);
            p.setStrokeWidth(dp(visualTheme==2?1.8f:visualTheme==4?2.2f:1.3f));
            if(visualTheme==1){ // винтажные кольца как блики на плёнке
                c.drawCircle(b.right-dp(25),b.top+dp(25),dp(42),p);c.drawCircle(b.right-dp(25),b.top+dp(25),dp(56),p);
                c.drawLine(b.left+dp(14),b.bottom-dp(16),b.right-dp(14),b.bottom-dp(16),p);
            }else if(visualTheme==2){ // кибер-сетка и диагональные лазеры
                for(int k=1;k<=4;k++)c.drawLine(b.left+dp(18),b.top+dp(k*15),b.right-dp(18),b.top+dp(k*15),p);
                c.drawLine(b.right-dp(72),b.top,b.right-dp(12),b.bottom,p);c.drawCircle(b.right-dp(30),b.top+dp(30),dp(30),p);
            }else if(visualTheme==3){ // дуги северного сияния
                c.drawArc(b.right-dp(125),b.top-dp(28),b.right+dp(28),b.bottom+dp(45),185,155,false,p);
                c.drawArc(b.right-dp(100),b.top-dp(8),b.right+dp(48),b.bottom+dp(22),185,155,false,p);
                c.drawCircle(b.right-dp(25),b.top+dp(24),dp(5),p);
            }else if(visualTheme==4){ // pop-звезда и диагональные комикс-штрихи
                Path star=new Path();float sx=b.right-dp(40),sy=b.top+dp(28);
                for(int k=0;k<10;k++){double a=-Math.PI/2+k*Math.PI/5;float rad=dp(k%2==0?27:12);float px=sx+(float)Math.cos(a)*rad,py=sy+(float)Math.sin(a)*rad;if(k==0)star.moveTo(px,py);else star.lineTo(px,py);}star.close();c.drawPath(star,p);
                for(int k=0;k<3;k++)c.drawLine(b.right-dp(100+k*8),b.top+dp(8),b.right-dp(55+k*8),b.top+dp(48),p);
            }else if(visualTheme==0){ // холодные тонкие контуры стекла
                c.drawCircle(b.right-dp(25),b.top+dp(25),dp(38),p);c.drawCircle(b.right-dp(25),b.top+dp(25),dp(52),p);
                c.drawLine(b.left+dp(16),b.top+dp(16),b.left+dp(68),b.top+dp(16),p);
            }else{
                 p.setAlpha(65);c.drawCircle(b.right-dp(48),b.top+dp(42),dp(31),p);
                 p.setAlpha(120);c.drawOval(b.right-dp(102),b.top+dp(29),b.right+dp(7),b.top+dp(55),p);
                 p.setAlpha(70);c.drawOval(b.right-dp(111),b.top+dp(23),b.right+dp(16),b.top+dp(61),p);
                 p.setAlpha(145);for(int k=0;k<14;k++){float x=b.left+dp(14+(k*37)%Math.max(40,(int)(b.width()/dp(1)-28)));float y=b.top+dp(12+(k*29)%Math.max(30,(int)(b.height()/dp(1)-24)));c.drawCircle(x,y,dp(k%4==0?2.4f:1.3f),p);if(k%4==0){c.drawLine(x-dp(5),y,x+dp(5),y,p);c.drawLine(x,y-dp(5),x,y+dp(5),p);}}
             }
            p.setStyle(Paint.Style.FILL);p.setAlpha(255);
        }
        @Override public void setAlpha(int a){} @Override public void setColorFilter(android.graphics.ColorFilter f){} @Override public int getOpacity(){return android.graphics.PixelFormat.TRANSLUCENT;}
    }

    private class LessonDrawable extends Drawable{
        private final String subject;private final Paint p=new Paint(3);
        LessonDrawable(String s){subject=s;}
        private void drawSubjectTexture(Canvas c,Rect b,String s,int ink){
            p.setColor(ink);p.setAlpha(visualTheme==2?38:visualTheme==4?42:visualTheme==5?68:visualTheme==1?36:30);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(dp(1.15f));float sx=dp(72),sy=dp(54);
            if(visualTheme==5){
                p.setAlpha(100);
                for(int row=0;row<3;row++)for(int col=0;col<5;col++){
                    float x=b.left+dp(18+col*62),y=b.top+dp(16+row*42);
                    c.drawCircle(x,y,dp((row+col)%4==0?3:1.6f),p);
                }
                c.drawArc(b.right-dp(92),b.top-dp(24),b.right+dp(16),b.top+dp(84),8,160,false,p);
                c.drawArc(b.right-dp(82),b.top-dp(14),b.right+dp(6),b.top+dp(74),8,160,false,p);
            }
            if(s.contains("Рус")){for(float y=b.top+dp(12);y<b.bottom;y+=sy)for(float x=b.left+dp(18);x<b.right;x+=sx){Path q=new Path();q.moveTo(x,y-dp(10));q.lineTo(x+dp(9),y);q.lineTo(x,y+dp(10));q.lineTo(x-dp(9),y);q.close();c.drawPath(q,p);c.drawCircle(x,y,dp(3),p);c.drawLine(x-dp(15),y-dp(15),x-dp(8),y-dp(8),p);c.drawLine(x+dp(15),y+dp(15),x+dp(8),y+dp(8),p);}}
            else if(s.contains("Англ")){for(float y=b.top+dp(10);y<b.bottom;y+=sy)for(float x=b.left+dp(10);x<b.right;x+=sx){RectF f=new RectF(x,y,x+dp(34),y+dp(24));c.drawRect(f,p);c.drawLine(f.left,f.top,f.right,f.bottom,p);c.drawLine(f.right,f.top,f.left,f.bottom,p);c.drawLine(f.centerX(),f.top,f.centerX(),f.bottom,p);c.drawLine(f.left,f.centerY(),f.right,f.centerY(),p);}}
            else if(s.contains("Биол")){for(float y=b.top+dp(14);y<b.bottom;y+=sy)for(float x=b.left+dp(14);x<b.right;x+=sx){c.drawCircle(x,y,dp(15),p);c.drawCircle(x+dp(3),y-dp(2),dp(5),p);c.drawCircle(x-dp(7),y+dp(6),dp(2),p);c.drawLine(x-dp(12),y-dp(5),x+dp(11),y+dp(8),p);}}
            else if(s.contains("Геог")){for(float y=b.top+dp(18);y<b.bottom;y+=sy)for(float x=b.left+dp(18);x<b.right;x+=sx){c.drawCircle(x,y,dp(17),p);c.drawOval(x-dp(8),y-dp(17),x+dp(8),y+dp(17),p);c.drawLine(x-dp(16),y,x+dp(16),y,p);c.drawLine(x-dp(12),y-dp(10),x+dp(12),y-dp(10),p);c.drawLine(x-dp(12),y+dp(10),x+dp(12),y+dp(10),p);}}
            else if(s.contains("Литера")){for(float y=b.top+dp(15);y<b.bottom;y+=sy)for(float x=b.left+dp(14);x<b.right;x+=sx){c.drawLine(x,y,x+dp(14),y-dp(8),p);c.drawLine(x+dp(14),y-dp(8),x+dp(28),y,p);c.drawLine(x,y,x+dp(14),y+dp(8),p);c.drawLine(x+dp(14),y+dp(8),x+dp(28),y,p);c.drawLine(x+dp(14),y-dp(8),x+dp(14),y+dp(8),p);}}
            else if(s.contains("Музы")){for(float y=b.top+dp(12);y<b.bottom;y+=sy)for(float x=b.left+dp(10);x<b.right;x+=sx){for(int k=0;k<5;k++)c.drawLine(x,y+dp(k*4),x+dp(48),y+dp(k*4),p);p.setStyle(Paint.Style.FILL);c.drawCircle(x+dp(12),y+dp(12),dp(3),p);c.drawLine(x+dp(15),y+dp(12),x+dp(15),y-dp(5),p);p.setStyle(Paint.Style.STROKE);}}
            else if(s.contains("Физ")){for(float y=b.top+dp(18);y<b.bottom;y+=sy)for(float x=b.left+dp(20);x<b.right;x+=sx){c.drawOval(x-dp(17),y-dp(7),x+dp(17),y+dp(7),p);c.drawOval(x-dp(7),y-dp(17),x+dp(7),y+dp(17),p);c.drawCircle(x,y,dp(3),p);}}
            else if(s.contains("Алг")||s.contains("Геом")||s.contains("Вероят")){p.setTextSize(dp(12));String[] f={"x²+y²","π · ∠","a²+b²","P(A)=m/n"};int j=0;for(float y=b.top+dp(18);y<b.bottom;y+=sy)for(float x=b.left+dp(8);x<b.right;x+=sx)c.drawText(f[(j++)%f.length],x,y,p);}
            else{for(float y=b.top+dp(15);y<b.bottom;y+=sy)for(float x=b.left+dp(15);x<b.right;x+=sx){c.drawCircle(x,y,dp(13),p);c.drawCircle(x,y,dp(4),p);}}p.setStyle(Paint.Style.STROKE);p.setAlpha(255);
        }
        @Override public void draw(Canvas c){
            Rect b=getBounds();RectF r=new RectF(b);
            int base,line;
            switch(visualTheme){
                case 1:base=0xFF352419;line=subject.contains("Физ")?0xFFFFB56B:subject.contains("Алг")||subject.contains("Геом")?0xFFFFD166:subject.contains("Биол")||subject.contains("Геог")?0xFFB7D77B:0xFFFF8A65;break;
                case 2:base=0xFF10162A;line=themeAccent;break;
                case 3:base=subject.contains("Физ")?0xFF10313A:subject.contains("Алг")||subject.contains("Геом")?0xFF15352F:0xFF12302B;line=subject.contains("Алг")||subject.contains("Геом")?0xFF9DF2C8:0xFF42E6B4;break;
                case 4:base=0xFF30113A;line=subject.contains("Алг")||subject.contains("Геом")?0xFFFFE45E:subject.contains("Биол")||subject.contains("Геог")?0xFF8BFF70:0xFFFF4FD8;break;
                case 5:base=0xFF0C1230;line=subject.contains("Алг")||subject.contains("Геом")?0xFFB8A8FF:subject.contains("Биол")?0xFF8DE6D8:0xFF91A9FF;break;
                default:base=dark?(subject.contains("Физ")?0xFF1C3045:subject.contains("Алг")||subject.contains("Геом")||subject.contains("Вероят")?0xFF302544:subject.contains("Биол")||subject.contains("Геог")||subject.contains("Информ")?0xFF203729:subject.contains("Ист")||subject.contains("Литера")||subject.contains("Музы")?0xFF3B2B2A:0xFF2B2638):(subject.contains("Физ")?0xFFE8F3FF:subject.contains("Алг")||subject.contains("Геом")||subject.contains("Вероят")?0xFFF0E9FF:subject.contains("Биол")||subject.contains("Геог")||subject.contains("Информ")?0xFFE9F5EC:subject.contains("Ист")||subject.contains("Литера")||subject.contains("Музы")?0xFFFFF0E6:0xFFF0ECF8);line=dark?0xFF9DBDCE:(subject.contains("Физ")?0xFFB7D7F4:subject.contains("Алг")||subject.contains("Геом")||subject.contains("Вероят")?0xFFCDBAF0:subject.contains("Биол")||subject.contains("Геог")||subject.contains("Информ")?0xFFB8DDBE:0xFFEBC9B0);break;
            }
            p.setColor(base);c.drawRoundRect(r,dp(19),dp(19),p);
            c.save();Path clip=new Path();clip.addRoundRect(r,dp(19),dp(19),Path.Direction.CW);c.clipPath(clip);
            drawSubjectTexture(c,b,subject,line);
            p.setColor(line);p.setAlpha(visualTheme==2?235:visualTheme==3?210:visualTheme==4?225:visualTheme==5?230:visualTheme==1?190:145);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(dp(visualTheme==2?2.8f:visualTheme==4?2.5f:visualTheme==5?2.4f:visualTheme==1?2.1f:visualTheme==3?2f:1.6f));
            float x=b.right-dp(42),y=b.centerY();
            if(subject.contains("Алг")||subject.contains("Геом")||subject.contains("Вероят")){
                for(int k=0;k<4;k++){c.drawLine(x-dp(35)+k*dp(15),b.top+dp(5),x-dp(35)+k*dp(15),b.bottom-dp(5),p);c.drawLine(x-dp(45),b.top+dp(8)+k*dp(15),b.right,b.top+dp(8)+k*dp(15),p);}
                p.setStyle(Paint.Style.FILL);p.setTextSize(dp(25));c.drawText("π",x-dp(14),y+dp(8),p);
            }else if(subject.contains("Биол")||subject.contains("Геог")||subject.contains("Информ")){
                c.drawCircle(x,y,dp(22),p);c.drawCircle(x-dp(17),y-dp(12),dp(5),p);c.drawCircle(x+dp(17),y-dp(12),dp(5),p);c.drawCircle(x,y+dp(19),dp(5),p);c.drawLine(x-dp(17),y-dp(12),x,y+dp(19),p);c.drawLine(x+dp(17),y-dp(12),x,y+dp(19),p);
            }else if(subject.contains("Музы")){
                p.setStyle(Paint.Style.FILL);p.setTextSize(dp(34));c.drawText("♫",x-dp(20),y+dp(12),p);
            }else if(subject.contains("Литера")||subject.contains("Рус")){
                c.drawRoundRect(x-dp(28),y-dp(20),x,y+dp(22),dp(3),dp(3),p);c.drawRoundRect(x,y-dp(20),x+dp(28),y+dp(22),dp(3),dp(3),p);c.drawLine(x,y-dp(18),x,y+dp(20),p);
            }else if(subject.contains("Физ")){
                c.drawCircle(x,y,dp(22),p);c.drawOval(x-dp(11),y-dp(25),x+dp(11),y+dp(25),p);c.drawOval(x-dp(25),y-dp(10),x+dp(25),y+dp(10),p);
            }else{
                c.drawRect(x-dp(22),y-dp(22),x+dp(22),y+dp(22),p);c.drawLine(x-dp(22),y-dp(22),x+dp(22),y+dp(22),p);c.drawLine(x+dp(22),y-dp(22),x-dp(22),y+dp(22),p);
            }
            p.setStyle(Paint.Style.FILL);p.setAlpha(255);c.restore();
        }
        @Override public void setAlpha(int a){} @Override public void setColorFilter(android.graphics.ColorFilter f){} @Override public int getOpacity(){return android.graphics.PixelFormat.TRANSLUCENT;}
    }
}
