package com.rida.smartkeyboard;
import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.app.AlertDialog;
import android.content.SharedPreferences;

public class SettingsActivity extends Activity {
 private final int bg=Color.rgb(12,16,29),panel=Color.rgb(24,30,48),cyan=Color.rgb(0,220,255);
 private SharedPreferences prefs;private TextView themeValue;
 @Override protected void onResume(){super.onResume();RidaKeyboardService service=RidaKeyboardService.getActiveService();if(service!=null)service.refreshAppearance();}
 @Override public void onCreate(Bundle b){super.onCreate(b);prefs=getSharedPreferences("rida_settings",MODE_PRIVATE);getWindow().setStatusBarColor(bg);getWindow().setNavigationBarColor(bg);
  LinearLayout root=new LinearLayout(this);root.setOrientation(1);root.setPadding(dp(20),dp(22),dp(20),dp(20));root.setBackgroundColor(bg);
  TextView back=label("‹  BACK",14,cyan,true);root.addView(back);back.setOnClickListener(v->finish());
  TextView title=label("RIDA Settings",27,Color.WHITE,true);LinearLayout.LayoutParams tl=lp(-1,-2);tl.topMargin=dp(15);root.addView(title,tl);root.addView(label("Personalize your typing experience.",13,0xFF9AA8C4,false));
  section(root,"LANGUAGE");addSwitch(root,"Default language","Choose English or বাংলা as your preferred starting language","language_bangla",false);addSwitch(root,"Avro phonetic typing","Avro rules, Banglish dictionary and live candidate suggestions","avro_enabled",true);
  section(root,"APPEARANCE & THEMES");addThemePicker(root);addColorCustomization(root,"Keyboard background","custom_background_color",true);addColorCustomization(root,"Keycap colour","custom_key_color",false);addAccentPicker(root);
  section(root,"TYPING FEEDBACK");addSwitch(root,"Key sound","Play a click sound when typing","key_sound",false);addSwitch(root,"Key vibration","Vibrate when a key is pressed","key_vibration",false);
  section(root,"SMART INPUT");addSwitch(root,"Emoji keyboard","Show the emoji button on the keyboard toolbar","emoji_enabled",true);addSwitch(root,"Word suggestions","Show local suggestions while typing","suggestions_enabled",true);addSwitch(root,"Autocorrect","Apply basic local corrections for common words","autocorrect_enabled",true);
  section(root,"ADVANCED PERSONALIZATION");addSwitch(root,"Animated chrome reflection","Subtle metallic light response (no rainbow cycling)","rgb_animation",false);addSeekBar(root,"Key sound volume","key_sound_volume",0,100,50,"%");addSeekBar(root,"Animation speed","animation_speed",50,150,100,"%");addSeekBar(root,"Animation size","animation_size",50,150,100,"%");addSeekBar(root,"Overall keyboard size","keyboard_size",85,120,100,"%");addSeekBar(root,"Key size / height", "key_height", 42, 64, 54, " dp");addSeekBar(root,"Key spacing","key_spacing",0,6,2," dp");addSeekBar(root,"Keyboard opacity","keyboard_opacity",65,100,100,"%");
  section(root,"KEYBOARD PREVIEW");addKeyboardPreview(root);
  section(root,"PRIVACY & SECURITY");addPrivacyPanel(root);
  TextView note=label("Settings save automatically. Keyboard size, key height and animation controls apply immediately when RIDA is active.",12,0xFF8492AD,false);LinearLayout.LayoutParams nl=lp(-1,-2);nl.topMargin=dp(22);root.addView(note,nl);ScrollView scroll=new ScrollView(this);scroll.setFillViewport(true);scroll.addView(root);setContentView(scroll);
 }
 private void addKeyboardPreview(LinearLayout root){
  LinearLayout box=card();box.setTag("rida_live_preview");int theme=Math.max(0,Math.min(4,prefs.getInt("theme_index",0)));int previewBg=prefs.getInt("custom_background_color",new int[]{0xFF171B27,0xFFE9EDF3,0xFF10131D,0xFF0B2638,0xFF2B1724}[theme]);box.setBackground(shape(previewBg));LinearLayout.LayoutParams p=lp(-1,-2);p.topMargin=dp(8);root.addView(box,p);
  box.addView(label("Live style preview",14,Color.WHITE,true));
  TextView sub=label("Sample keys • appearance follows the selected theme",11,0xFF9AA8C4,false);LinearLayout.LayoutParams sp=lp(-1,-2);sp.topMargin=dp(4);box.addView(sub,sp);
  LinearLayout row=new LinearLayout(this);row.setGravity(Gravity.CENTER);LinearLayout.LayoutParams rp=lp(-1,dp(44));rp.topMargin=dp(12);box.addView(row,rp);
  String[] keys={"Q","W","E","R","T"};boolean dark=theme==0||theme==2||theme==3;int fill=prefs.getInt("custom_key_color",new int[]{0xFF303746,0xFFFFFFFF,0xFF242A38,0xFF16445A,0xFF583044}[theme]);int edge=prefs.getInt("accent_color",0xFF00D9FF);
  for(String key:keys){TextView k=label(key,16,Color.luminance(fill)<0.45f?Color.WHITE:0xFF202632,true);k.setGravity(Gravity.CENTER);GradientDrawable shape=new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,new int[]{0xFFFDFDFD,fill,0xFFB7BAC3});shape.setCornerRadius(dp(24));shape.setStroke(dp(1),edge);k.setBackground(shape);k.setElevation(dp(4));LinearLayout.LayoutParams kp=new LinearLayout.LayoutParams(0,-1,1);kp.setMargins(dp(3),0,dp(3),0);row.addView(k,kp);}
 }
 private void refreshKeyboardPreview(LinearLayout root){View old=root.findViewWithTag("rida_live_preview");int index=old==null?root.getChildCount():root.indexOfChild(old);if(old!=null)root.removeView(old);addKeyboardPreview(root);View fresh=root.getChildAt(root.getChildCount()-1);root.removeView(fresh);root.addView(fresh,Math.max(0,Math.min(index,root.getChildCount())));}
 private void addPrivacyPanel(LinearLayout root){
  LinearLayout box=card();LinearLayout.LayoutParams p=lp(-1,-2);p.topMargin=dp(8);root.addView(box,p);
  box.addView(label("On-device privacy",15,Color.WHITE,true));
  TextView status=label("Network permission: not requested by this app",12,0xFF7EE7C4,true);LinearLayout.LayoutParams st=lp(-1,-2);st.topMargin=dp(8);box.addView(status,st);
  TextView details=label("RIDA does not include an account, analytics or cloud-sync feature. Typed text is delivered to the app you are typing in through Android's Input Method framework. Theme and preference choices are stored locally. Voice typing uses the Android speech-recognition service you have installed; that provider may process audio under its own privacy policy.",12,0xFF9AA8C4,false);LinearLayout.LayoutParams dt=lp(-1,-2);dt.topMargin=dp(7);box.addView(details,dt);
  TextView reminder=label("Avoid entering passwords or sensitive information into untrusted apps. Android may show a system warning when enabling a third-party keyboard.",11,0xFFFFC777,false);LinearLayout.LayoutParams rt=lp(-1,-2);rt.topMargin=dp(10);box.addView(reminder,rt);
 }
 private void addSeekBar(LinearLayout root,String title,String key,int min,int max,int def,String unit){
  LinearLayout box=card();LinearLayout.LayoutParams p=lp(-1,-2);p.topMargin=dp(8);root.addView(box,p);box.setOrientation(1);
  TextView heading=label(title,15,Color.WHITE,true);box.addView(heading);
  TextView value=label(String.valueOf(prefs.getInt(key,def))+unit,12,0xFF9AA8C4,false);LinearLayout.LayoutParams vp=lp(-1,-2);vp.topMargin=dp(3);box.addView(value,vp);
  SeekBar seek=new SeekBar(this);seek.setMax(max-min);seek.setProgress(Math.max(0,Math.min(max-min,prefs.getInt(key,def)-min)));box.addView(seek);
  seek.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){public void onProgressChanged(SeekBar b,int progress,boolean fromUser){int n=min+progress;value.setText(n+unit);if(fromUser)prefs.edit().putInt(key,n).apply();}public void onStartTrackingTouch(SeekBar b){}public void onStopTrackingTouch(SeekBar b){}});
 }
 private void addAccentPicker(LinearLayout root){
  LinearLayout box=card();LinearLayout.LayoutParams p=lp(-1,-2);p.topMargin=dp(8);root.addView(box,p);
  LinearLayout texts=new LinearLayout(this);texts.setOrientation(1);box.addView(texts,new LinearLayout.LayoutParams(0,-2,1));
  texts.addView(label("RGB accent colour",15,Color.WHITE,true));
  TextView value=label(accentName(prefs.getInt("accent_index",0)),12,0xFF9AA8C4,false);LinearLayout.LayoutParams vp=lp(-1,-2);vp.topMargin=dp(3);texts.addView(value,vp);
  Button change=new Button(this);change.setText("CHANGE");change.setTextSize(11);box.addView(change);
  change.setOnClickListener(v->{int n=(prefs.getInt("accent_index",0)+1)%5;prefs.edit().putInt("accent_index",n).putInt("accent_color",accentColor(n)).apply();value.setText(accentName(n));});
 }
 private String accentName(int i){return new String[]{"Cyan","Violet","Magenta","Amber","Emerald"}[Math.max(0,Math.min(4,i))];}
 private int accentColor(int i){return new int[]{0xFF00D9FF,0xFF8A5CFF,0xFFFF3D9A,0xFFFFC247,0xFF42E695}[Math.max(0,Math.min(4,i))];}
 private void addThemePicker(LinearLayout root){LinearLayout box=card();LinearLayout.LayoutParams p=lp(-1,-2);p.topMargin=dp(8);root.addView(box,p);box.setOrientation(1);themeValue=label("Theme: "+themeName(prefs.getInt("theme_index",0)),15,Color.WHITE,true);box.addView(themeValue);Button change=new Button(this);change.setText("CHOOSE THEME");change.setTextSize(12);box.addView(change);change.setOnClickListener(v->{String[] names={"Dark Mood","White Mood","RGB Mood","Ocean Glass","Sunset Neon"};new AlertDialog.Builder(this).setTitle("Select keyboard theme").setSingleChoiceItems(names,Math.max(0,Math.min(4,prefs.getInt("theme_index",0))),(d,which)->{int[] bg={0xFF171B27,0xFFE9EDF3,0xFF10131D,0xFF0B2638,0xFF2B1724};int[] key={0xFF303746,0xFFFFFFFF,0xFF242A38,0xFF16445A,0xFF583044};int[] accents={0xFF8D9CFF,0xFF00A8FF,0xFF00E5FF,0xFF35D6C5,0xFFFF6B9A};prefs.edit().putInt("theme_index",which).putInt("custom_background_color",bg[which]).putInt("custom_key_color",key[which]).putInt("accent_color",accents[which]).putBoolean("rgb_enabled",which==2).apply();themeValue.setText("Theme: "+themeName(which));refreshKeyboardPreview(root);d.dismiss();}).setNegativeButton("CLOSE",null).show();});}
 private String themeName(int i){String[] names={"Dark Mood","White Mood","RGB Mood","Ocean Glass","Sunset Neon"};return names[Math.max(0,Math.min(4,i))];}
 private void addColorCustomization(LinearLayout root,String title,String key,boolean background){LinearLayout box=card();LinearLayout.LayoutParams p=lp(-1,-2);p.topMargin=dp(8);root.addView(box,p);box.setOrientation(1);box.addView(label(title,15,Color.WHITE,true));Button choose=new Button(this);choose.setText("CUSTOMIZE COLOUR");box.addView(choose);choose.setOnClickListener(v->{String[] names={"Midnight","Graphite","Ocean","Violet","White","Silver","Emerald","Sunset"};int[] colors={0xFF101522,0xFF303746,0xFF16445A,0xFF49346B,0xFFFFFFFF,0xFFE2E8F0,0xFF174D3D,0xFF583044};new AlertDialog.Builder(this).setTitle(title).setItems(names,(d,which)->{prefs.edit().putInt(key,colors[which]).apply();refreshKeyboardPreview(root);}).show();});}
 private void section(LinearLayout root,String s){TextView t=label(s,11,cyan,true);LinearLayout.LayoutParams p=lp(-1,-2);p.topMargin=dp(25);p.bottomMargin=dp(8);root.addView(t,p);}
 private void addSwitch(LinearLayout root,String title,String sub,String key,boolean def){LinearLayout box=card();LinearLayout.LayoutParams p=lp(-1,-2);p.topMargin=dp(8);root.addView(box,p);LinearLayout texts=new LinearLayout(this);texts.setOrientation(1);box.addView(texts,new LinearLayout.LayoutParams(0,-2,1));texts.addView(label(title,15,Color.WHITE,true));TextView detail=label(sub,11,0xFF9AA8C4,false);LinearLayout.LayoutParams d=lp(-1,-2);d.topMargin=dp(3);texts.addView(detail,d);Switch sw=new Switch(this);sw.setChecked(prefs.getBoolean(key,def));box.addView(sw);sw.setOnCheckedChangeListener((v,on)->{SharedPreferences.Editor edit=prefs.edit().putBoolean(key,on);if(key.equals("language_bangla"))edit.putInt("input_mode",on?1:0);edit.apply();});box.setOnClickListener(v->sw.setChecked(!sw.isChecked()));}
 private LinearLayout card(){LinearLayout b=new LinearLayout(this);b.setGravity(Gravity.CENTER_VERTICAL);b.setPadding(dp(15),dp(12),dp(12),dp(12));b.setBackground(shape(panel));return b;}
 private TextView label(String s,int z,int c,boolean bold){TextView t=new TextView(this);t.setText(s);t.setTextSize(z);t.setTextColor(c);if(bold)t.setTypeface(Typeface.DEFAULT,Typeface.BOLD);return t;}
 private GradientDrawable shape(int c){GradientDrawable d=new GradientDrawable();d.setColor(c);d.setCornerRadius(dp(15));return d;}
 private LinearLayout.LayoutParams lp(int w,int h){return new LinearLayout.LayoutParams(w,h);}
 private int dp(int n){return (int)(n*getResources().getDisplayMetrics().density+.5f);}
}