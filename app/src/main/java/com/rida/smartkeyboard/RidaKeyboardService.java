package com.rida.smartkeyboard;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.inputmethodservice.InputMethodService;
import android.media.AudioManager;
import android.os.Build;
import android.os.Vibrator;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.animation.OvershootInterpolator;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputConnection;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

public class RidaKeyboardService extends InputMethodService {
 private boolean bangla=false, shifted=false, numberMode=false, symbols=false, emojiOpen=false;
 private LinearLayout keyboard;
 private SharedPreferences prefs;
 private static final String[][] EN={{"q","w","e","r","t","y","u","i","o","p"},{"a","s","d","f","g","h","j","k","l"},{"⇧","z","x","c","v","b","n","m","⌫"},{"?123",",","😊","🌐","space",".","↵"}};
 private static final String[][] BN={{"ৌ","ৈ","া","ী","ূ","ব","হ","গ","দ","জ"},{"ো","ে","্","ি","ু","প","র","ক","ত"},{"⇧","ং","ম","ন","স","ল","য","য়","⌫"},{"?123",",","😊","🌐","space",".","↵"}};
 private static final String[][] NUM={{"1","2","3","4","5","6","7","8","9","0"},{"@","#","৳","%","&","-","+","(",")","/"},{"=\\<","*","\\u0022","'",":",";","!","?","⌫"},{"ABC",",","😊","🌐","space",".","↵"}};
 private static final String[][] SYM={{"~","\\u0060","|","•","√","π","÷","×","¶","∆"},{"£","¢","€","¥","^","°","=","{","}","\\\\"},{"ABC","<",">","[","]","%","!","?","⌫"},{"?123",",","😊","🌐","space",".","↵"}};

 @Override public View onCreateInputView(){keyboard=new LinearLayout(this);keyboard.setOrientation(1);keyboard.setPadding(dp(6),dp(8),dp(6),dp(8));rebuild();return keyboard;}
 @Override public void onStartInputView(EditorInfo info,boolean restarting){super.onStartInputView(info,restarting);if(keyboard!=null){prefs=getSharedPreferences("rida_settings",MODE_PRIVATE);bangla=prefs.getBoolean("language_bangla",false);rebuild();}}
 private void rebuild(){
  if(keyboard==null)return;prefs=getSharedPreferences("rida_settings",MODE_PRIVATE);keyboard.removeAllViews();
  int theme=prefs.getInt("theme_index",0);boolean dark=prefs.getBoolean("dark_theme",true);int bg=!dark?0xFFE9EEF5:theme==2?0xFF101827:0xFF10131D;int key=!dark?0xFF526176:theme==2?0xFF183C45:0xFF263449;int accent=prefs.getBoolean("rgb_enabled",true)?0xFF00D9FF:0xFF8A9BB5;
  keyboard.setBackground(metal(bg,accent));
  LinearLayout toolbar=new LinearLayout(this);toolbar.setGravity(Gravity.CENTER_VERTICAL);toolbar.setPadding(dp(5),dp(1),dp(5),dp(5));keyboard.addView(toolbar,new LinearLayout.LayoutParams(-1,dp(35)));
  TextView brand=new TextView(this);brand.setText("RIDA  •  "+(bangla?"বাংলা":"EN"));brand.setTextColor(accent);brand.setTextSize(13);brand.setTypeface(Typeface.DEFAULT,Typeface.BOLD);toolbar.addView(brand,new LinearLayout.LayoutParams(0,-1,1));
  if(prefs.getBoolean("emoji_enabled",true)) addTool(toolbar,emojiOpen?"⌨":"😊",()->{emojiOpen=!emojiOpen;rebuild();});
  addTool(toolbar,"⚙",()->{try{startActivity(new android.content.Intent(this,SettingsActivity.class).addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK));}catch(Exception ignored){}});
  if(emojiOpen){addEmojiPanel(accent);return;}
  String[][] rows=symbols?SYM:numberMode?NUM:bangla?BN:EN;
  for(String[] row:rows){LinearLayout line=new LinearLayout(this);line.setGravity(Gravity.CENTER);LinearLayout.LayoutParams rp=new LinearLayout.LayoutParams(-1,dp(47));rp.bottomMargin=dp(5);keyboard.addView(line,rp);
   for(String token:row){String shown=token.equals("space")?"English / বাংলা":token;Button b=makeKey(shown,key,accent,token.length()>1?10:16);float weight=token.equals("space")?3.4f:("↵ ?123 ABC ⇧ ⌫ =\\<".contains(token)?1.35f:1f);LinearLayout.LayoutParams kp=new LinearLayout.LayoutParams(0,-1,weight);kp.setMargins(dp(2),0,dp(2),0);line.addView(b,kp);b.setOnClickListener(v->press(token));}
  }
 }
 private void addEmojiPanel(int accent){
  String[] es={"😀","😁","😂","🤣","😊","😍","🥰","😘","😎","😭","😡","👍","👎","👏","🙏","❤️","💕","🔥","🎉","🌹","🍔","🍕","☕","⚽","🚗","🐱","🐶","🌈","⭐","💯"};
  LinearLayout line=null;for(int i=0;i<es.length;i++){if(i%5==0){line=new LinearLayout(this);line.setGravity(Gravity.CENTER);LinearLayout.LayoutParams rp=new LinearLayout.LayoutParams(-1,dp(48));rp.bottomMargin=dp(4);keyboard.addView(line,rp);}final String em=es[i];Button b=makeKey(em,0xFF263449,accent,22);line.addView(b,new LinearLayout.LayoutParams(0,-1,1));b.setOnClickListener(v->{InputConnection ic=getCurrentInputConnection();if(ic!=null)ic.commitText(em,1);});}
  LinearLayout bottom=new LinearLayout(this);bottom.setGravity(Gravity.CENTER);keyboard.addView(bottom,new LinearLayout.LayoutParams(-1,dp(44)));Button back=makeKey("⌫",0xFF263449,accent,16);bottom.addView(back,new LinearLayout.LayoutParams(0,-1,1));back.setOnClickListener(v->{InputConnection ic=getCurrentInputConnection();if(ic!=null)ic.deleteSurroundingText(1,0);});Button done=makeKey("ABC",0xFF263449,accent,14);LinearLayout.LayoutParams dl=new LinearLayout.LayoutParams(0,-1,1);dl.setMargins(dp(4),0,0,0);bottom.addView(done,dl);done.setOnClickListener(v->{emojiOpen=false;rebuild();});
 }
 private void addTool(LinearLayout row,String s,Runnable r){TextView t=new TextView(this);t.setText(s);t.setTextSize(18);t.setGravity(Gravity.CENTER);t.setTextColor(Color.WHITE);row.addView(t,new LinearLayout.LayoutParams(dp(42),-1));t.setOnClickListener(v->r.run());}
 private Button makeKey(String s,int color,int accent,int size){Button b=new Button(this);b.setText(s);b.setTextSize(size);b.setTextColor(Color.WHITE);b.setAllCaps(false);b.setPadding(dp(1),0,dp(1),0);b.setMinWidth(0);b.setMinimumWidth(0);b.setElevation(dp(5));b.setBackground(keyDrawable(color,accent));b.setOnTouchListener((v,e)->{if(e.getAction()==MotionEvent.ACTION_DOWN){v.animate().cancel();v.animate().translationY(dp(3)).scaleX(.97f).scaleY(.97f).setDuration(55).start();}else if(e.getAction()==MotionEvent.ACTION_UP||e.getAction()==MotionEvent.ACTION_CANCEL){v.animate().translationY(0).scaleX(1f).scaleY(1f).setDuration(190).setInterpolator(new OvershootInterpolator(1.25f)).start();}return false;});return b;}
 private void press(String token){InputConnection ic=getCurrentInputConnection();if(ic==null)return;feedback();
  switch(token){case "⇧":shifted=!shifted;rebuild();return;case "⌫":ic.deleteSurroundingText(1,0);return;
   case "↵":EditorInfo info=getCurrentInputEditorInfo();if(info!=null){int action=info.imeOptions&EditorInfo.IME_MASK_ACTION;if(action!=EditorInfo.IME_ACTION_NONE&&action!=EditorInfo.IME_ACTION_UNSPECIFIED)ic.performEditorAction(action);else ic.commitText("\n",1);}else ic.commitText("\\n",1);return;
   case "🌐":bangla=!bangla;numberMode=false;symbols=false;shifted=false;rebuild();return;case "space":ic.commitText(" ",1);return;
   case "?123":numberMode=true;symbols=false;rebuild();return;case "=\\<":symbols=true;rebuild();return;case "ABC":numberMode=false;symbols=false;rebuild();return;
   case ",":ic.commitText(",",1);return;case ".":ic.commitText(".",1);return;
   default:String out=token;if(!bangla&&shifted&&token.length()==1)out=token.toUpperCase();ic.commitText(out,1);if(shifted){shifted=false;rebuild();}
  }
 }
 private void feedback(){if(prefs==null)prefs=getSharedPreferences("rida_settings",MODE_PRIVATE);if(prefs.getBoolean("key_sound",false)){AudioManager am=(AudioManager)getSystemService(AUDIO_SERVICE);if(am!=null)am.playSoundEffect(AudioManager.FX_KEY_CLICK);}if(prefs.getBoolean("key_vibration",false)){Vibrator v=(Vibrator)getSystemService(VIBRATOR_SERVICE);if(v!=null&&v.hasVibrator()){if(Build.VERSION.SDK_INT>=26)v.vibrate(android.os.VibrationEffect.createOneShot(18,45));else v.vibrate(18);}}}
 private GradientDrawable keyDrawable(int c,int a){GradientDrawable d=new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,new int[]{blend(c,0xFF69798D,.22f),c,blend(c,0xFF05070B,.25f)});d.setCornerRadius(dp(13));d.setStroke(dp(1),a);return d;}
 private GradientDrawable metal(int c,int a){GradientDrawable d=new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,new int[]{blend(c,0xFF8995A6,.18f),c,blend(c,0xFF000000,.25f)});d.setCornerRadius(dp(16));d.setStroke(dp(1),a);return d;}
 private int blend(int a,int b,float r){return Color.rgb((int)(Color.red(a)*(1-r)+Color.red(b)*r),(int)(Color.green(a)*(1-r)+Color.green(b)*r),(int)(Color.blue(a)*(1-r)+Color.blue(b)*r));}
 private int dp(int n){return (int)(n*getResources().getDisplayMetrics().density+.5f);}
}