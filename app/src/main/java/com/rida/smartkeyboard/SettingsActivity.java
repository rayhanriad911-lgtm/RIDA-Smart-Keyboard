package com.rida.smartkeyboard;
import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.ScrollView;
import android.content.SharedPreferences;

public class SettingsActivity extends Activity {
 private final int bg=Color.rgb(12,16,29),panel=Color.rgb(24,30,48),cyan=Color.rgb(0,220,255);
 private SharedPreferences prefs;private TextView themeValue;
 @Override public void onCreate(Bundle b){super.onCreate(b);prefs=getSharedPreferences("rida_settings",MODE_PRIVATE);getWindow().setStatusBarColor(bg);getWindow().setNavigationBarColor(bg);
  LinearLayout root=new LinearLayout(this);root.setOrientation(1);root.setPadding(dp(20),dp(22),dp(20),dp(20));root.setBackgroundColor(bg);
  TextView back=label("‹  BACK",14,cyan,true);root.addView(back);back.setOnClickListener(v->finish());
  TextView title=label("RIDA Settings",27,Color.WHITE,true);LinearLayout.LayoutParams tl=lp(-1,-2);tl.topMargin=dp(15);root.addView(title,tl);root.addView(label("Personalize your typing experience.",13,0xFF9AA8C4,false));
  section(root,"LANGUAGE");addSwitch(root,"Default language","Choose English or বাংলা as your preferred starting language","language_bangla",false);
  section(root,"APPEARANCE & THEMES");addSwitch(root,"RGB glow effect","Accent lighting around the keys","rgb_enabled",true);addSwitch(root,"Dark mechanical theme","Use the dark keyboard appearance","dark_theme",true);addThemePicker(root);
  section(root,"TYPING FEEDBACK");addSwitch(root,"Key sound","Play a click sound when typing","key_sound",false);addSwitch(root,"Key vibration","Vibrate when a key is pressed","key_vibration",false);
  section(root,"SMART INPUT");addSwitch(root,"Emoji keyboard","Show the emoji button on the keyboard toolbar","emoji_enabled",true);
  section(root,"KEYBOARD PREVIEW");addKeyboardPreview(root);
  section(root,"PRIVACY & SECURITY");addPrivacyPanel(root);
  TextView note=label("Settings are saved automatically. Reopen the keyboard to apply appearance changes.",12,0xFF8492AD,false);LinearLayout.LayoutParams nl=lp(-1,-2);nl.topMargin=dp(22);root.addView(note,nl);ScrollView scroll=new ScrollView(this);scroll.setFillViewport(true);scroll.addView(root);setContentView(scroll);
 }
 private void addThemePicker(LinearLayout root){LinearLayout box=card();LinearLayout.LayoutParams p=lp(-1,-2);p.topMargin=dp(8);root.addView(box,p);LinearLayout texts=new LinearLayout(this);texts.setOrientation(1);box.addView(texts,new LinearLayout.LayoutParams(0,-2,1));texts.addView(label("Keyboard color theme",15,Color.WHITE,true));themeValue=label(themeName(prefs.getInt("theme_index",0)),12,0xFF9AA8C4,false);LinearLayout.LayoutParams sub=lp(-1,-2);sub.topMargin=dp(3);texts.addView(themeValue,sub);Button change=new Button(this);change.setText("CHANGE");change.setTextSize(11);box.addView(change);change.setOnClickListener(v->{int n=(prefs.getInt("theme_index",0)+1)%3;prefs.edit().putInt("theme_index",n).apply();themeValue.setText(themeName(n));});}
 private String themeName(int i){return i==1?"Steel Silver":i==2?"Ocean RGB":"Midnight RGB";}
 private void section(LinearLayout root,String s){TextView t=label(s,11,cyan,true);LinearLayout.LayoutParams p=lp(-1,-2);p.topMargin=dp(25);p.bottomMargin=dp(8);root.addView(t,p);}
 private void addSwitch(LinearLayout root,String title,String sub,String key,boolean def){LinearLayout box=card();LinearLayout.LayoutParams p=lp(-1,-2);p.topMargin=dp(8);root.addView(box,p);LinearLayout texts=new LinearLayout(this);texts.setOrientation(1);box.addView(texts,new LinearLayout.LayoutParams(0,-2,1));texts.addView(label(title,15,Color.WHITE,true));TextView detail=label(sub,11,0xFF9AA8C4,false);LinearLayout.LayoutParams d=lp(-1,-2);d.topMargin=dp(3);texts.addView(detail,d);Switch sw=new Switch(this);sw.setChecked(prefs.getBoolean(key,def));box.addView(sw);sw.setOnCheckedChangeListener((v,on)->prefs.edit().putBoolean(key,on).apply());box.setOnClickListener(v->sw.setChecked(!sw.isChecked()));}
 private LinearLayout card(){LinearLayout b=new LinearLayout(this);b.setGravity(Gravity.CENTER_VERTICAL);b.setPadding(dp(15),dp(12),dp(12),dp(12));b.setBackground(shape(panel));return b;}
 private TextView label(String s,int z,int c,boolean bold){TextView t=new TextView(this);t.setText(s);t.setTextSize(z);t.setTextColor(c);if(bold)t.setTypeface(Typeface.DEFAULT,Typeface.BOLD);return t;}
 private GradientDrawable shape(int c){GradientDrawable d=new GradientDrawable();d.setColor(c);d.setCornerRadius(dp(15));return d;}
 private LinearLayout.LayoutParams lp(int w,int h){return new LinearLayout.LayoutParams(w,h);}
 private int dp(int n){return (int)(n*getResources().getDisplayMetrics().density+.5f);}
}