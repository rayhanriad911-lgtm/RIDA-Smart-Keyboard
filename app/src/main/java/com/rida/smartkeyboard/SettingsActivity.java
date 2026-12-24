package com.rida.smartkeyboard;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.Switch;
import android.widget.TextView;
import android.content.SharedPreferences;

public class SettingsActivity extends Activity {
    private final int bg=Color.rgb(12,16,29), panel=Color.rgb(24,30,48), cyan=Color.rgb(0,220,255);
    private SharedPreferences prefs;
    @Override public void onCreate(Bundle b){
        super.onCreate(b); prefs=getSharedPreferences("rida_settings",MODE_PRIVATE);
        getWindow().setStatusBarColor(bg); getWindow().setNavigationBarColor(bg);
        LinearLayout root=new LinearLayout(this); root.setOrientation(1); root.setPadding(dp(20),dp(22),dp(20),dp(20)); root.setBackgroundColor(bg);
        TextView back=label("‹  BACK",14,cyan,true); root.addView(back); back.setOnClickListener(v->finish());
        TextView title=label("Keyboard Settings",27,Color.WHITE,true); LinearLayout.LayoutParams tl=lp(-1,-2);tl.topMargin=dp(15);root.addView(title,tl);
        TextView desc=label("Make RIDA work the way you like.",13,0xFF9AA8C4,false);root.addView(desc);
        section(root,"LANGUAGE");
        addChoice(root,"Default language","English / বাংলা","language_bangla",false);
        section(root,"APPEARANCE");
        addChoice(root,"RGB glow effect","Accent lighting style","rgb_enabled",true);
        addChoice(root,"Dark mechanical theme","Premium dark keyboard look","dark_theme",true);
        section(root,"TYPING");
        addChoice(root,"Key sound","Play a sound when a key is pressed","key_sound",false);
        addChoice(root,"Key vibration","Vibrate on key press","key_vibration",false);
        TextView note=label("Changes are saved automatically. More themes and language tools will be added in upcoming updates.",12,0xFF8492AD,false);
        LinearLayout.LayoutParams nl=lp(-1,-2);nl.topMargin=dp(22);root.addView(note,nl);
        setContentView(root);
    }
    private void section(LinearLayout root,String s){TextView t=label(s,11,cyan,true);LinearLayout.LayoutParams p=lp(-1,-2);p.topMargin=dp(25);p.bottomMargin=dp(8);root.addView(t,p);}
    private void addChoice(LinearLayout root,String title,String sub,String key,boolean def){
        LinearLayout box=new LinearLayout(this);box.setGravity(Gravity.CENTER_VERTICAL);box.setPadding(dp(15),dp(12),dp(12),dp(12));box.setBackground(shape(panel));
        LinearLayout.LayoutParams p=lp(-1,-2);p.topMargin=dp(8);root.addView(box,p);
        LinearLayout texts=new LinearLayout(this);texts.setOrientation(1);box.addView(texts,new LinearLayout.LayoutParams(0,-2,1));
        texts.addView(label(title,15,Color.WHITE,true));TextView detail=label(sub,11,0xFF9AA8C4,false);LinearLayout.LayoutParams d=lp(-1,-2);d.topMargin=dp(3);texts.addView(detail,d);
        Switch sw=new Switch(this);sw.setChecked(prefs.getBoolean(key,def));sw.setText("");box.addView(sw);sw.setOnCheckedChangeListener((v,on)->prefs.edit().putBoolean(key,on).apply());
        box.setOnClickListener(v->sw.setChecked(!sw.isChecked()));
    }
    private TextView label(String s,int size,int color,boolean bold){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);if(bold)t.setTypeface(Typeface.DEFAULT,Typeface.BOLD);return t;}
    private GradientDrawable shape(int c){GradientDrawable d=new GradientDrawable();d.setColor(c);d.setCornerRadius(dp(15));return d;}
    private LinearLayout.LayoutParams lp(int w,int h){return new LinearLayout.LayoutParams(w,h);}
    private int dp(int n){return (int)(n*getResources().getDisplayMetrics().density+0.5f);}
}