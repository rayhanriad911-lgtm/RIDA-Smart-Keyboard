package com.rida.smartkeyboard;
import android.content.SharedPreferences;
import android.animation.ArgbEvaluator;
import android.animation.ValueAnimator;
import java.util.ArrayList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.inputmethodservice.InputMethodService;
import android.media.AudioManager;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.os.Vibrator;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.animation.OvershootInterpolator;
import android.view.inputmethod.EditorInfo;
import android.text.InputType;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.style.StyleSpan;
import android.view.inputmethod.InputConnection;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.ScrollView;
import android.widget.HorizontalScrollView;

public class RidaKeyboardService extends InputMethodService {
 private boolean bangla=false, shifted=false, numberMode=false, symbols=false, emojiOpen=false, voiceOpen=false;
 private boolean boldEnabled=false, italicEnabled=false;
 private VoiceRecognitionController voiceController; private TextView voiceStatus; private boolean voiceHasComposing=false;
 private final Handler voiceHandler=new Handler(Looper.getMainLooper());
 private int inputMode=0; // 0=English, 1=Bengali layout, 2=Avro phonetic
 private boolean sensitiveField=false, suggestionsAllowed=true;
 private LinearLayout keyboard;
 private SharedPreferences prefs;
 private String phoneticBuffer="";
 private final ArrayList<GradientDrawable> keyDrawables=new ArrayList<>();
 private ValueAnimator rgbAnimator;
 private final ArrayList<ValueAnimator> waveformAnimators=new ArrayList<>();
 private LinearLayout suggestionRow;
 private int activeAccent=0xFF00D9FF;
 private int activeKeyboardBackground=0xFFDADBE4;
 private int activeChromeRim=0xFFB7BAC3;
 private static RidaKeyboardService activeService;
 public static RidaKeyboardService getActiveService(){return activeService;}
 public void commitVoiceText(String value){InputConnection ic=getCurrentInputConnection();if(ic!=null)ic.commitText(styled(value),1);voiceHasComposing=false;}
 private CharSequence styled(String value){
  if(value==null||value.isEmpty()||(!boldEnabled&&!italicEnabled))return value==null?"":value;
  StringBuilder mapped=new StringBuilder();
  for(int offset=0;offset<value.length();){
   int cp=value.codePointAt(offset);offset+=Character.charCount(cp);int out=cp;
   if(cp>='A'&&cp<='Z')out=(boldEnabled&&italicEnabled?0x1D468:boldEnabled?0x1D400:0x1D434)+(cp-'A');
   else if(cp>='a'&&cp<='z'){if(boldEnabled&&italicEnabled)out=0x1D482+(cp-'a');else if(boldEnabled)out=0x1D41A+(cp-'a');else{out=0x1D44E+(cp-'a');if(cp=='h')out=0x210E;}}
   else if(boldEnabled&&!italicEnabled&&cp>='0'&&cp<='9')out=0x1D7CE+(cp-'0');
   mapped.appendCodePoint(out);
  }
  SpannableString out=new SpannableString(mapped.toString());
  int style=boldEnabled&&italicEnabled?Typeface.BOLD_ITALIC:boldEnabled?Typeface.BOLD:Typeface.ITALIC;
  out.setSpan(new StyleSpan(style),0,out.length(),Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);return out;
 }
 private void toggleFormat(boolean bold){if(bold)boldEnabled=!boldEnabled;else italicEnabled=!italicEnabled;rebuild();}
 public void refreshAppearance(){if(keyboard!=null){prefs=getSharedPreferences("rida_settings",MODE_PRIVATE);rebuild();}}
 private void cycleLanguage(){commitPhonetic(getCurrentInputConnection());inputMode=(inputMode+1)%3;bangla=inputMode==1;prefs.edit().putInt("input_mode",inputMode).putBoolean("language_bangla",bangla).apply();numberMode=false;symbols=false;shifted=false;rebuild();}
 private void toggleVoice(){if(voiceOpen){voiceOpen=false;stopVoiceAndWaveform();rebuild();return;}emojiOpen=false;voiceOpen=true;rebuild();if(Build.VERSION.SDK_INT>=23&&checkSelfPermission(android.Manifest.permission.RECORD_AUDIO)!=android.content.pm.PackageManager.PERMISSION_GRANTED){try{startActivity(new android.content.Intent(this,VoiceTypingActivity.class).addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK));}catch(Exception ignored){}return;}startInlineVoice();}
 /** Reopens the inline voice panel after the permission bridge Activity returns. */
 public void resumeInlineVoice(){
  if(keyboard==null){voiceOpen=true;return;}
  voiceOpen=true;emojiOpen=false;rebuild();
  if(android.os.Build.VERSION.SDK_INT<23||checkSelfPermission(android.Manifest.permission.RECORD_AUDIO)==android.content.pm.PackageManager.PERMISSION_GRANTED){startInlineVoice();}
 }
 private void clipboard(String action){
  InputConnection ic=getCurrentInputConnection();if(ic==null)return;
  android.content.ClipboardManager cm=(android.content.ClipboardManager)getSystemService(CLIPBOARD_SERVICE);
  try{
   switch(action){
    case "cut":case "copy":
     // The long-press command operates on the entire editable field.
     ic.performContextMenuAction(android.R.id.selectAll);
     CharSequence selected=ic.getSelectedText(0);
     if(selected!=null&&selected.length()>0){
      if(cm!=null)cm.setPrimaryClip(android.content.ClipData.newPlainText("RIDA",selected));
      if(action.equals("cut"))ic.commitText("",1);
     }else ic.performContextMenuAction(action.equals("cut")?android.R.id.cut:android.R.id.copy);
     break;
    case "paste":
     if(cm!=null&&cm.hasPrimaryClip()&&cm.getPrimaryClip().getItemCount()>0){
      CharSequence clip=cm.getPrimaryClip().getItemAt(0).coerceToText(this);
      if(clip!=null)ic.commitText(clip,1);
     }else ic.performContextMenuAction(android.R.id.paste);
     break;
    case "undo":
     long now=android.os.SystemClock.uptimeMillis();
     ic.sendKeyEvent(new android.view.KeyEvent(now,now,android.view.KeyEvent.ACTION_DOWN,android.view.KeyEvent.KEYCODE_Z,0,android.view.KeyEvent.META_CTRL_ON));
     ic.sendKeyEvent(new android.view.KeyEvent(now,now,android.view.KeyEvent.ACTION_UP,android.view.KeyEvent.KEYCODE_Z,0,android.view.KeyEvent.META_CTRL_ON));
     break;
   }
  }catch(RuntimeException ignored){
   if(action.equals("undo"))return;
   int menu=action.equals("cut")?android.R.id.cut:action.equals("copy")?android.R.id.copy:android.R.id.paste;
   ic.performContextMenuAction(menu);
  }
 }
 private static final String[][] EN={{"q","w","e","r","t","y","u","i","o","p"},{"a","s","d","f","g","h","j","k","l"},{"⇧","z","x","c","v","b","n","m","⌫"},{"?123",",","🌐","space",".","?","↵"}};
 private static final String[][] BN={{"ৌ","ৈ","া","ী","ূ","ব","হ","গ","দ","জ"},{"ো","ে","্","ি","ু","প","র","ক","ত"},{"⇧","ং","ম","ন","স","ল","য","য়","⌫"},{"?123",",","🌐","space",".","?","↵"}};
 private static final String[][] NUM={{"1","2","3","4","5","6","7","8","9","0"},{"@","#","৳","%","&","-","+","(",")","/"},{"SYM","*","\"","'",":",";","!","?","⌫"},{"ABC",",","🌐","space",".","?","↵"}};
 private static final String[][] BN_NUM={{"১","২","৩","৪","৫","৬","৭","৮","৯","০"},{"@","#","৳","%","&","-","+","(",")","/"},{"SYM","*","\\","'",":",";","!","?","⌫"},{"ABC",",","🌐","space",".","?","↵"}};
 private static final String[][] SYM={{"~","`","|","•","√","π","÷","×","¶","∆"},{"£","¢","€","¥","^","°","=","{","}","\\"},{"ABC","<",">","[","]","%","!","?","⌫"},{"?123",",","🌐","space",".","?","↵"}};

 @Override public void onStartInput(EditorInfo attribute,boolean restarting){super.onStartInput(attribute,restarting);phoneticBuffer="";shifted=false;int cls=attribute==null?0:(attribute.inputType&InputType.TYPE_MASK_CLASS);int variation=attribute==null?0:(attribute.inputType&InputType.TYPE_MASK_VARIATION);sensitiveField=(cls==InputType.TYPE_CLASS_TEXT&&(variation==InputType.TYPE_TEXT_VARIATION_PASSWORD||variation==InputType.TYPE_TEXT_VARIATION_WEB_PASSWORD||variation==InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD))||(cls==InputType.TYPE_CLASS_NUMBER&&variation==InputType.TYPE_NUMBER_VARIATION_PASSWORD);suggestionsAllowed=!sensitiveField&&(attribute==null||(attribute.inputType&InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS)==0);}
 @Override public void onFinishInputView(boolean finishingInput){if(!phoneticBuffer.isEmpty()){InputConnection ic=getCurrentInputConnection();if(ic!=null)ic.finishComposingText();phoneticBuffer="";}stopVoiceAndWaveform();voiceOpen=false;super.onFinishInputView(finishingInput);}
 @Override public void onCreate(){super.onCreate();activeService=this;}
 @Override public void onDestroy(){stopVoiceAndWaveform();if(rgbAnimator!=null)rgbAnimator.cancel();if(activeService==this)activeService=null;super.onDestroy();}
 private void stopVoiceAndWaveform(){if(voiceController!=null){voiceController.destroy();voiceController=null;}for(ValueAnimator animator:new ArrayList<>(waveformAnimators)){animator.cancel();}waveformAnimators.clear();}
 @Override public View onCreateInputView(){keyboard=new LinearLayout(this);keyboard.setOrientation(1);keyboard.setPadding(dp(6),dp(8),dp(6),dp(8));rebuild();return keyboard;}
 @Override public void onStartInputView(EditorInfo info,boolean restarting){super.onStartInputView(info,restarting);if(keyboard!=null){prefs=getSharedPreferences("rida_settings",MODE_PRIVATE);inputMode=prefs.getInt("input_mode",prefs.getBoolean("language_bangla",false)?1:0);bangla=inputMode==1;rebuild();}}
 private void rebuild(){
  if(keyboard==null)return;stopVoiceAndWaveform();if(rgbAnimator!=null){rgbAnimator.cancel();rgbAnimator=null;}keyDrawables.clear();prefs=getSharedPreferences("rida_settings",MODE_PRIVATE);keyboard.removeAllViews();
  int theme=Math.max(0,Math.min(4,prefs.getInt("theme_index",0)));boolean dark=theme==0||theme==2||theme==3;int bg=prefs.getInt("custom_background_color",new int[]{0xFF171B27,0xFFE9EDF3,0xFF10131D,0xFF0B2638,0xFF2B1724}[theme]);int key=prefs.getInt("custom_key_color",new int[]{0xFF303746,0xFFFFFFFF,0xFF242A38,0xFF16445A,0xFF583044}[theme]);int accent=prefs.getInt("accent_color",new int[]{0xFF8D9CFF,0xFF00A8FF,0xFF00E5FF,0xFF35D6C5,0xFFFF6B9A}[theme]);
  activeAccent=accent;activeKeyboardBackground=bg;activeChromeRim=blend(accent,0xFFB7BAC3,.55f);float keyboardScale=prefs.getInt("keyboard_size",100)/100f;keyboard.setPadding(dp(6),Math.round(dp(8)*keyboardScale),dp(6),Math.round(dp(8)*keyboardScale));keyboard.setBackground(metal(activeKeyboardBackground,activeChromeRim));keyboard.setAlpha(Math.max(.65f,Math.min(1f,prefs.getInt("keyboard_opacity",100)/100f)));
  LinearLayout toolbar=new LinearLayout(this);toolbar.setGravity(Gravity.CENTER_VERTICAL);float uiScale=prefs.getInt("keyboard_size",100)/100f;
  toolbar.setPadding(dp(5),dp(1),dp(5),dp(5));keyboard.addView(toolbar,new LinearLayout.LayoutParams(-1,Math.round(dp(35)*uiScale)));
  addLanguageTool(toolbar,dark);
  addFormatTool(toolbar,"B",boldEnabled,()->toggleFormat(true),dark);
  addFormatTool(toolbar,"I",italicEnabled,()->toggleFormat(false),dark);
  if(voiceOpen)addVoiceWave(toolbar,accent);else addRidaBrand(toolbar,accent,dark);
  if(prefs.getBoolean("emoji_enabled",true)) addTool(toolbar,emojiOpen?"⌨":"😊",()->{emojiOpen=!emojiOpen;voiceOpen=false;rebuild();});
  if(!sensitiveField)addTool(toolbar,"🎙",this::toggleVoice);
  addTool(toolbar,"⚙",()->{try{startActivity(new android.content.Intent(this,SettingsActivity.class).addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK));}catch(Exception ignored){}});
  if(emojiOpen){addEmojiPanel(accent);return;}if(suggestionsAllowed&&(inputMode==0||inputMode==2)&&prefs.getBoolean("suggestions_enabled",true))addSuggestions(accent);
  String[][] rows=symbols?SYM:numberMode?(inputMode==1?BN_NUM:NUM):bangla?BN:EN;
  for(String[] row:rows){LinearLayout line=new LinearLayout(this);line.setGravity(Gravity.CENTER);LinearLayout.LayoutParams rp=new LinearLayout.LayoutParams(-1,Math.round(dp(prefs.getInt("key_height",54))*uiScale));rp.bottomMargin=dp(prefs.getInt("key_spacing",2)+3);keyboard.addView(line,rp);
   for(String token:row){String shown=token.equals("space")?(inputMode==2?"Avro / Space":inputMode==1?"বাংলা / Space":"English / Space"):(shifted&&token.matches("[a-z]")?token.toUpperCase():token);Button b=makeKey(shown,token.equals("⌫")?0xFFD92F42:key,accent,token.length()>1?10:16);float weight=token.equals("space")?3.4f:("↵ ?123 ABC SYM ⇧ ⌫".contains(token)?1.35f:1f);LinearLayout.LayoutParams kp=new LinearLayout.LayoutParams(0,-1,weight);kp.setMargins(dp(prefs.getInt("key_spacing",2)),0,dp(prefs.getInt("key_spacing",2)),0);line.addView(b,kp);b.setOnClickListener(v->press(token));if(token.equals("x")||token.equals("c")||token.equals("z")||token.equals("v")){b.setOnLongClickListener(v->{clipboard(token.equals("x")?"cut":token.equals("c")?"copy":token.equals("z")?"undo":"paste");feedback();return true;});}}
  }
  startRgbAnimation();
 }
 private static final String[] EMOJI_CATEGORIES=EmojiCatalog.NAMES;
 private static final String[][] EMOJI_DATA={
  {"😀","😃","😄","😁","😆","😅","😂","🤣","🥲","😊","😇","🙂","🙃","😉","😌","😍","🥰","😘","😗","😙","😚","😋","😛","😜","🤪","😝","🤑","🤗","🤭","🫢","🫣","🤫","🤔","🫡","🤐","🤨","😐","😑","😶","🫥","😏","😒","🙄","😬","😮‍💨","🤥","😌","😔","😪","🤤","😴","😷","🤒","🤕","🤢","🤮","🤧","🥵","🥶","🥴","😵","🤯","🤠","🥳","🥸","😎","🤓","🧐","😕","🫤","😟","🙁","☹️","😮","😯","😲","😳","🥺","🥹","😦","😧","😨","😰","😥","😢","😭","😱","😖","😣","😞","😓","😩","😫","🥱","😤","😡","😠","🤬","😈","👿","💀","☠️","💩","🤡","👻","👽","👾","🤖","🎃","😺","😸","😹","😻","😼","😽","🙀","😿","😾"},
  {"👋","🤚","🖐️","✋","🖖","🫱","🫲","🫳","🫴","🫷","🫸","👌","🤌","🤏","✌️","🤞","🫰","🤟","🤘","🤙","👈","👉","👆","🖕","👇","☝️","🫵","👍","👎","✊","👊","🤛","🤜","👏","🙌","🫶","👐","🤲","🤝","🙏","✍️","💅","🤳","💪","🦾","🦿","🦵","🦶","👂","🦻","👃","🧠","🫀","🫁","🦷","🦴","👀","👁️","👅","👄","🫦","👶","🧒","👦","👧","🧑","👱","👨","🧔","🧔‍♂️","🧔‍♀️","👨‍🦰","👨‍🦱","👨‍🦳","👨‍🦲","👩","👩‍🦰","👩‍🦱","👩‍🦳","👩‍🦲","🧓","👴","👵","🙍","🙎","🙅","🙆","💁","🙋","🧏","🙇","🤦","🤷","🧑‍⚕️","👨‍⚕️","👩‍⚕️","🧑‍🎓","👨‍🎓","👩‍🎓","🧑‍🏫","👨‍🏫","👩‍🏫","🧑‍⚖️","👨‍⚖️","👩‍⚖️","🧑‍🌾","👨‍🌾","👩‍🌾","🧑‍🍳","👨‍🍳","👩‍🍳","🧑‍🔧","👨‍🔧","👩‍🔧","🧑‍🏭","👨‍🏭","👩‍🏭","🧑‍💻","👨‍💻","👩‍💻","🧑‍💼","👨‍💼","👩‍💼","🧑‍🔬","👨‍🔬","👩‍🔬","🧑‍🎤","👨‍🎤","👩‍🎤","🧑‍🎨","👨‍🎨","👩‍🎨","🧑‍✈️","👨‍✈️","👩‍✈️","🧑‍🚀","👨‍🚀","👩‍🚀","🧑‍🚒","👨‍🚒","👩‍🚒","👮","🕵️","💂","🥷","👷","🤴","👸","👳","👲","🧕","🤵","👰","🤰","🫃","🫄","🤱","👼","🎅","🤶","🧑‍🎄","🦸","🦹","🧙","🧚","🧛","🧜","🧝","🧞","🧟","💆","💇","🚶","🧍","🧎","🏃","💃","🕺","🕴️","👯","🧖","🧗","🧘","🛀","🛌","🧑‍🤝‍🧑","👭","👫","👬","💏","💑","👪","🗣️","👤","👥"} ,
  {"🐶","🐱","🐭","🐹","🐰","🦊","🐻","🐼","🐻‍❄️","🐨","🐯","🦁","🐮","🐷","🐸","🐵","🙈","🙉","🙊","🐒","🐔","🐧","🐦","🐤","🐣","🦆","🦅","🦉","🦇","🐺","🐗","🐴","🦄","🐝","🪱","🐛","🦋","🐌","🐞","🐜","🪰","🪲","🪳","🦟","🦗","🕷️","🦂","🐢","🐍","🦎","🦖","🦕","🐙","🦑","🦐","🦞","🦀","🐡","🐠","🐟","🐬","🐳","🐋","🦈","🐊","🐅","🐆","🦓","🦍","🦧","🦣","🐘","🦛","🦏","🐪","🐫","🦒","🦘","🐃","🐂","🐄","🐎","🐖","🐏","🐑","🦙","🐐","🦌","🐕","🐩","🦮","🐕‍🦺","🐈","🐈‍⬛","🪽","🪶","🐓","🦃","🦤","🦚","🦜","🦢","🦩","🕊️","🐇","🦝","🦨","🦡","🦫","🦦","🦥","🐁","🐀","🐿️","🦔"},
  {"🍏","🍎","🍐","🍊","🍋","🍋‍🟩","🍌","🍉","🍇","🍓","🫐","🍈","🍒","🍑","🥭","🍍","🥥","🥝","🍅","🍆","🥑","🥦","🥬","🥒","🌶️","🫑","🌽","🥕","🫒","🧄","🧅","🥔","🍠","🫘","🥐","🥯","🍞","🥖","🥨","🧀","🥚","🍳","🧈","🥞","🧇","🥓","🥩","🍗","🍖","🦴","🌭","🍔","🍟","🍕","🫓","🥪","🥙","🧆","🌮","🌯","🫔","🥗","🥘","🫕","🥫","🍝","🍜","🍲","🍛","🍣","🍱","🥟","🦪","🍤","🍙","🍚","🍘","🍥","🥠","🥮","🍢","🍡","🍧","🍨","🍦","🥧","🧁","🍰","🎂","🍮","🍭","🍬","🍫","🍿","🍩","🍪","🌰","🥜","🍯","🥛","🍼","☕","🫖","🍵","🧃","🥤","🧋","🍶","🍺","🍻","🥂","🍷","🥃","🍸","🍹","🧉","🍾"},
  {"⚽","🏀","🏈","⚾","🥎","🎾","🏐","🏉","🥏","🎱","🪀","🏓","🏸","🏒","🏑","🥍","🏏","🪃","🥅","⛳","🪁","🏹","🎣","🤿","🥊","🥋","🎽","🛹","🛼","🛷","⛸️","🥌","🎿","⛷️","🏂","🪂","🏋️","🤼","🤸","⛹️","🤺","🤾","🏌️","🏇","🧘","🏄","🏊","🚣","🧗","🚵","🚴","🏆","🥇","🥈","🥉","🏅","🎖️","🏵️","🎗️","🎫","🎟️","🎪","🤹","🎭","🩰","🎨","🎬","🎤","🎧","🎼","🎹","🥁","🪘","🎷","🎺","🪗","🎸","🪕","🎻","🪇","🎮","🕹️","🎲","♟️","🎯","🎳","🎰","🧩"},
  {"🚗","🚕","🚙","🚌","🚎","🏎️","🚓","🚑","🚒","🚐","🛻","🚚","🚛","🚜","🛵","🏍️","🛺","🚲","🛴","🛹","🛼","🚏","🛣️","🛤️","🛢️","⛽","🚨","🚥","🚦","🛑","🚧","⚓","🛟","⛵","🛶","🚤","🛳️","⛴️","🛥️","🚢","✈️","🛩️","🛫","🛬","🪂","💺","🚁","🚟","🚠","🚡","🛰️","🚀","🛸","🌍","🌎","🌏","🌐","🗺️","🧭","🏔️","⛰️","🌋","🗻","🏕️","🏖️","🏜️","🏝️","🏞️","🏟️","🏛️","🏗️","🧱","🪨","🪵","🏘️","🏚️","🏠","🏡","🏢","🏣","🏤","🏥","🏦","🏨","🏩","🏪","🏫","🏬","🏭","🏯","🏰","💒","🗼","🗽","⛪","🕌","🛕","🕍","⛩️","🕋","⛲","⛺","🌁","🌃","🏙️","🌄","🌅","🌆","🌇","🌉","♨️"},
  {"⌚","📱","📲","💻","⌨️","🖥️","🖨️","🖱️","🖲️","🕹️","💽","💾","💿","📀","📼","📷","📸","📹","🎥","📽️","🎞️","📞","☎️","📟","📠","📺","📻","🎙️","🎚️","🎛️","🧭","⏱️","⏲️","⏰","🕰️","⌛","⏳","📡","🔋","🪫","🔌","💡","🔦","🕯️","🪔","🧯","🛢️","🛍️","💸","💵","💴","💶","💷","🪙","💰","💳","🧾","💎","⚖️","🪜","🧰","🔧","🔨","⚒️","🛠️","⛏️","🔩","⚙️","🧱","⛓️","🪝","🧲","🪚","🪛","🔗","🧪","🧫","🧬","🔬","🔭","📡","💉","🩸","💊","🩹","🩺","🚪","🪞","🪟","🛏️","🛋️","🪑","🚽","🚿","🛁","🪠","🧴","🧷","🧹","🧺","🧻","🪣","🧼","🫧","🪥","🧽","🧯","🛒","🎁","🎈","🎀","🎊","🎉","🪅","🪩","🎎","🏮","🎐","🧧","✉️","📩","📦","📫","📬","📭","📮","📯","📜","📃","📄","📑","🧾","📊","📈","📉","🗒️","🗓️","📆","📅","🗑️","📇","🗃️","🗳️","📋","📁","📂","🗂️","📰","📓","📔","📒","📕","📗","📘","📙","📚","📖","🔖","🧷","🔒","🔓","🔏","🔐","🔑","🗝️"},
  {"❤️","🧡","💛","💚","💙","🩵","💜","🖤","🩶","🤍","🤎","❤️‍🔥","❤️‍🩹","❣️","💕","💞","💓","💗","💖","💘","💝","💟","☮️","✝️","☪️","🕉️","☸️","✡️","🔯","🕎","☯️","☦️","🛐","⛎","♈","♉","♊","♋","♌","♍","♎","♏","♐","♑","♒","♓","🆔","⚛️","🉑","☢️","☣️","📴","📳","🈶","🈚","🈸","🈺","🈷️","✴️","🆚","💮","🉐","㊙️","㊗️","🈴","🈵","🈹","🈲","🅰️","🅱️","🆎","🆑","🅾️","🆘","❌","⭕","🚫","💯","💢","♨️","🚷","🚯","🚳","🚱","🔞","📵","🚭","❗","❕","❓","❔","‼️","⁉️","🔅","🔆","〽️","⚠️","🚸","🔱","⚜️","🔰","♻️","✅","☑️","✔️","❎","✳️","❇️","🌐","💠","Ⓜ️","🌀","💤","🏧","🚾","♿","🅿️","🛗","🈳","🈂️","🛂","🛃","🛄","🛅","🚹","🚺","🚻","🚼","🚮","🎦","📶","🈁","🔣","ℹ️","🔤","🔡","🔠","🆗","🆕","🆙","🆒","🆓","🆖","🔴","🟠","🟡","🟢","🔵","🟣","⚫","⚪","🟤","🔺","🔻","🔸","🔹","🔶","🔷","🔳","🔲","▪️","▫️","◾","◽","◼️","◻️","⬛","⬜","🟥","🟧","🟨","🟩","🟦","🟪","🟫","⭐","🌟","✨","⚡","🔥","💥","🌈","☀️","🌤️","⛅","🌥️","☁️","🌦️","🌧️","⛈️","🌩️","🌨️","❄️","☃️","⛄","🌬️","💨","💧","💦","☔","☂️"},
  {"🏳️","🏴","🏁","🚩","🏳️‍🌈","🏳️‍⚧️","🇧🇩","🇺🇸","🇬🇧","🇨🇦","🇦🇺","🇮🇳","🇵🇰","🇸🇦","🇦🇪","🇯🇵","🇰🇷","🇨🇳","🇫🇷","🇩🇪","🇮🇹","🇪🇸","🇧🇷","🇷🇺","🇹🇷","🇳🇵","🇱🇰","🇲🇾","🇸🇬","🇹🇭","🇮🇩","🇳🇿","🇿🇦","🇲🇽","🇦🇷","🇳🇬","🇪🇬","🇵🇸","🇺🇦","🇵🇭"}
 };
 private int emojiCategory=1;
 private void addEmojiPanel(int accent){
  TextView heading=new TextView(this);heading.setText(EMOJI_CATEGORIES[Math.min(emojiCategory,EMOJI_CATEGORIES.length-1)].toUpperCase());heading.setTextColor(0xFF777B84);heading.setTextSize(12);heading.setTypeface(Typeface.DEFAULT,Typeface.BOLD);heading.setGravity(Gravity.CENTER_VERTICAL);heading.setPadding(dp(10),dp(2),dp(10),dp(2));keyboard.addView(heading,new LinearLayout.LayoutParams(-1,dp(26)));
  LinearLayout bottom=new LinearLayout(this);bottom.setGravity(Gravity.CENTER);keyboard.addView(bottom,new LinearLayout.LayoutParams(-1,dp(42)));
  for(int i=0;i<EmojiCatalog.ICONS.length;i++){final int index=i;TextView tab=new TextView(this);tab.setText(EmojiCatalog.ICONS[i]);tab.setTextSize(18);tab.setTextColor(0xFF34363D);tab.setGravity(Gravity.CENTER);tab.setBackground(keyDrawable(i==emojiCategory?0xFFD8DCE5:0xFFF4F4F5,accent));tab.setContentDescription(EMOJI_CATEGORIES[i]);LinearLayout.LayoutParams tp=new LinearLayout.LayoutParams(0,-1,1f);tp.setMargins(dp(1),0,dp(1),0);bottom.addView(tab,tp);tab.setOnClickListener(v->{emojiCategory=index;heading.setText(EMOJI_CATEGORIES[index].toUpperCase());for(int j=0;j<bottom.getChildCount()-1;j++)bottom.getChildAt(j).setBackground(keyDrawable(j==index?0xFFD8DCE5:0xFFF4F4F5,accent));showEmojiCategory(index,accent);});}
  TextView back=new TextView(this);back.setText("⌫");back.setTextSize(18);back.setTextColor(0xFF292B30);back.setGravity(Gravity.CENTER);back.setBackground(keyDrawable(0xFFF4F4F5,accent));LinearLayout.LayoutParams bp=new LinearLayout.LayoutParams(dp(42),-1);bp.setMargins(dp(2),0,0,0);bottom.addView(back,bp);back.setOnClickListener(v->{InputConnection ic=getCurrentInputConnection();if(ic!=null)ic.deleteSurroundingText(1,0);});
  showEmojiCategory(emojiCategory,accent);
 }
 private void showEmojiCategory(int category,int accent){
  // Keep the picker inside the IME bounds; the scroll area never opens a full-screen activity.
  View old=keyboard.findViewWithTag("rida_emoji_scroll");if(old!=null)keyboard.removeView(old);
  ScrollView scroll=new ScrollView(this);scroll.setTag("rida_emoji_scroll");scroll.setFillViewport(false);scroll.setVerticalScrollBarEnabled(true);
  LinearLayout grid=new LinearLayout(this);grid.setOrientation(LinearLayout.VERTICAL);grid.setPadding(dp(2),dp(3),dp(2),dp(3));
  String[] values=category==0?getRecentEmojis():EmojiCatalog.get(category);
  for(int i=0;i<values.length;i+=8){LinearLayout row=new LinearLayout(this);row.setGravity(Gravity.CENTER);LinearLayout.LayoutParams rp=new LinearLayout.LayoutParams(-1,dp(44));rp.bottomMargin=dp(2);grid.addView(row,rp);
   for(int j=i;j<Math.min(i+8,values.length);j++){final String em=values[j];TextView cell=new TextView(this);cell.setText(em);cell.setTextSize(23);cell.setGravity(Gravity.CENTER);cell.setBackground(keyDrawable(0xFFF4F4F5,accent));LinearLayout.LayoutParams ep=new LinearLayout.LayoutParams(0,-1,1);ep.setMargins(dp(1),0,dp(1),0);row.addView(cell,ep);cell.setOnClickListener(v->{InputConnection ic=getCurrentInputConnection();if(ic!=null)ic.commitText(em,1);recordRecentEmoji(em);});}
  }
  scroll.addView(grid);int insertAt=keyboard.getChildCount()-1;keyboard.addView(scroll,insertAt,new LinearLayout.LayoutParams(-1,0,1f));
 }


 private String[] getRecentEmojis(){
  String raw=prefs.getString("recent_emojis","");
  if(raw.isEmpty())return new String[0];
  return raw.split("\\|");
 }
 private void recordRecentEmoji(String emoji){
  java.util.LinkedHashSet<String> recent=new java.util.LinkedHashSet<>();
  recent.add(emoji);
  for(String old:getRecentEmojis()){if(recent.size()<30)recent.add(old);}
  StringBuilder value=new StringBuilder();
  for(String item:recent){if(value.length()>0)value.append('|');value.append(item);}
  prefs.edit().putString("recent_emojis",value.toString()).apply();
 }

 private void addVoiceWave(LinearLayout toolbar,int accent){
  LinearLayout wave=new LinearLayout(this);wave.setGravity(Gravity.CENTER);LinearLayout.LayoutParams wp=new LinearLayout.LayoutParams(0,-1,1f);wp.setMargins(dp(3),0,dp(3),0);toolbar.addView(wave,wp);
  int[] colors={0xFF00D9FF,0xFF7C4DFF,0xFFFF4081,0xFF00C853};
  for(int i=0;i<9;i++){View bar=new View(this);bar.setBackground(keyDrawable(colors[i%colors.length],accent));LinearLayout.LayoutParams bp=new LinearLayout.LayoutParams(dp(4),dp(7+(i%3)*3));bp.setMargins(dp(2),0,dp(2),0);wave.addView(bar,bp);ValueAnimator pulse=ValueAnimator.ofFloat(.45f,1.9f);pulse.setDuration(Math.max(180,(320+(i%4)*90)*100L/Math.max(50,prefs.getInt("animation_speed",100))));pulse.setRepeatMode(ValueAnimator.REVERSE);pulse.setRepeatCount(ValueAnimator.INFINITE);pulse.setStartDelay(i*45);pulse.addUpdateListener(a->bar.setScaleY((Float)a.getAnimatedValue()));waveformAnimators.add(pulse);pulse.start();}
 }
 private void addVoicePanel(int accent){
  LinearLayout panel=new LinearLayout(this);panel.setOrientation(LinearLayout.VERTICAL);panel.setGravity(Gravity.CENTER);panel.setPadding(dp(12),dp(6),dp(12),dp(6));keyboard.addView(panel,new LinearLayout.LayoutParams(-1,dp(185)));
  TextView mic=new TextView(this);mic.setText("🎙");mic.setTextSize(32);mic.setGravity(Gravity.CENTER);panel.addView(mic,new LinearLayout.LayoutParams(-1,dp(42)));
  voiceStatus=new TextView(this);voiceStatus.setText("Tap Start to begin voice typing");voiceStatus.setTextColor(0xFF34363D);voiceStatus.setGravity(Gravity.CENTER);panel.addView(voiceStatus,new LinearLayout.LayoutParams(-1,dp(30)));
  LinearLayout wave=new LinearLayout(this);wave.setGravity(Gravity.CENTER);panel.addView(wave,new LinearLayout.LayoutParams(-1,dp(48)));
  for(int i=0;i<17;i++){View bar=new View(this);bar.setBackground(keyDrawable(i%2==0?0xFF8066D8:0xFF42A5D8,accent));LinearLayout.LayoutParams bp=new LinearLayout.LayoutParams(dp(5),dp(10+(i%4)*6));bp.setMargins(dp(2),0,dp(2),0);wave.addView(bar,bp);ValueAnimator pulse=ValueAnimator.ofFloat(0.55f,1.65f);pulse.setDuration(Math.max(180,(420+(i%5)*110)*100L/Math.max(50,prefs.getInt("animation_speed",100))));pulse.setRepeatMode(ValueAnimator.REVERSE);pulse.setRepeatCount(ValueAnimator.INFINITE);pulse.setStartDelay(i*35);pulse.addUpdateListener(a->bar.setScaleY((Float)a.getAnimatedValue()));waveformAnimators.add(pulse);pulse.start();}
  LinearLayout actions=new LinearLayout(this);actions.setGravity(Gravity.CENTER);panel.addView(actions,new LinearLayout.LayoutParams(-1,dp(42)));
  Button start=makeKey("Start",0xFF8066D8,accent,14);actions.addView(start,new LinearLayout.LayoutParams(dp(110),-1));
  start.setOnClickListener(v->{if(android.os.Build.VERSION.SDK_INT>=23&&checkSelfPermission(android.Manifest.permission.RECORD_AUDIO)!=android.content.pm.PackageManager.PERMISSION_GRANTED){voiceStatus.setText("Microphone permission required. Open RIDA app to grant access.");try{startActivity(new android.content.Intent(this,VoiceTypingActivity.class).addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK));}catch(Exception ignored){}return;}startInlineVoice();});
  Button cancel=makeKey("Cancel",0xFFD92F42,accent,14);LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(dp(100),-1);cp.setMargins(dp(8),0,0,0);actions.addView(cancel,cp);cancel.setOnClickListener(v->{if(voiceController!=null)voiceController.cancel();voiceOpen=false;rebuild();});
 }
 private void startInlineVoice(){
  if(voiceController!=null)voiceController.destroy();
  voiceController=new VoiceRecognitionController(this,new VoiceRecognitionController.Listener(){
   public void onStatus(String m){if(voiceStatus!=null)voiceStatus.setText(m);}
   public void onPartial(String m){if(m!=null&&!m.equals("Listening…")){InputConnection ic=getCurrentInputConnection();if(ic!=null){ic.setComposingText(styled(m),1);voiceHasComposing=true;}}}
   public void onResult(String m){InputConnection ic=getCurrentInputConnection();if(ic!=null)ic.commitText(styled(m),1);voiceHasComposing=false;if(voiceOpen){voiceHandler.postDelayed(()->{if(voiceOpen&&voiceController!=null)voiceController.start(inputMode==1?"bn-BD":"en-US");},350);}}
   public void onError(String m){voiceOpen=false;stopVoiceAndWaveform();rebuild();android.widget.Toast.makeText(RidaKeyboardService.this,m,android.widget.Toast.LENGTH_SHORT).show();}
  });
  voiceController.start(inputMode==1?"bn-BD":"en-US");
 }

 private void startRgbAnimation(){
  // Keep the mechanical design restrained: the selected accent is applied to the chrome,
  // while the optional highlight gently pulses instead of running a distracting rainbow loop.
  if(!prefs.getBoolean("rgb_enabled",false)&&!prefs.getBoolean("rgb_animation",false))return;
  if(rgbAnimator!=null)rgbAnimator.cancel();
  final int base=prefs.getInt("accent_color",activeAccent);
  rgbAnimator=ValueAnimator.ofFloat(0f,1f);rgbAnimator.setDuration(Math.max(700,2400L*100/Math.max(50,prefs.getInt("animation_speed",100))));rgbAnimator.setRepeatMode(ValueAnimator.REVERSE);rgbAnimator.setRepeatCount(ValueAnimator.INFINITE);
  rgbAnimator.addUpdateListener(a->{if(keyboard!=null){float f=(Float)a.getAnimatedValue();keyboard.setBackground(metal(activeKeyboardBackground,blend(base,activeChromeRim,.25f+.25f*f)));}});rgbAnimator.start();
 }
 private void addLanguageTool(LinearLayout row,boolean dark){
  String label=inputMode==0?"ENG":inputMode==1?"বাংলা":"AVRO";
  TextView t=new TextView(this);t.setText(label+" ▾");t.setTextSize(11);t.setTypeface(Typeface.DEFAULT,Typeface.BOLD);t.setGravity(Gravity.CENTER);t.setTextColor(dark?0xFFF4F7FF:0xFF202632);
  GradientDrawable border=new GradientDrawable();border.setColor(dark?0xFF263247:0xFFF7FAFD);border.setCornerRadius(dp(7));border.setStroke(dp(1),activeAccent);t.setBackground(border);
  LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(dp(57),dp(29));p.setMargins(dp(1),0,dp(3),0);row.addView(t,p);t.setOnClickListener(v->cycleLanguage());
 }
 private void addRidaBrand(LinearLayout row,int accent,boolean dark){
  TextView brand=new TextView(this);brand.setText("RIDA KEYBOARD");brand.setTextSize(13);brand.setTypeface(Typeface.create("sans-serif-black",Typeface.BOLD));brand.setGravity(Gravity.CENTER);brand.setTextColor(dark?0xFFF5FBFF:0xFF17243A);brand.setLetterSpacing(.055f);row.addView(brand,new LinearLayout.LayoutParams(0,-1,1f));
  ValueAnimator glow=ValueAnimator.ofFloat(.35f,1f);glow.setDuration(Math.max(700,1700L*100/Math.max(50,prefs.getInt("animation_speed",100))));glow.setRepeatMode(ValueAnimator.REVERSE);glow.setRepeatCount(ValueAnimator.INFINITE);glow.addUpdateListener(a->{float v=(Float)a.getAnimatedValue();brand.setShadowLayer(dp(2+(int)(7*v)),0,0,blend(accent,0xFFFFFFFF,.18f));brand.setAlpha(.78f+.22f*v);});waveformAnimators.add(glow);glow.start();
 }
 private Integer[] toObjects(int[] values){Integer[] out=new Integer[values.length];for(int i=0;i<values.length;i++)out[i]=values[i];return out;}
 private void addTool(LinearLayout row,String s,Runnable r){TextView t=new TextView(this);t.setText(s);t.setTextSize(18);t.setGravity(Gravity.CENTER);t.setTextColor(Color.luminance(activeKeyboardBackground)>0.5f?0xFF292B30:0xFFF4F7FF);row.addView(t,new LinearLayout.LayoutParams(dp(38),-1));t.setOnClickListener(v->r.run());}
 private void addFormatTool(LinearLayout row,String s,boolean active,Runnable r,boolean dark){TextView t=new TextView(this);t.setText(s);t.setTextSize(15);t.setTypeface(Typeface.DEFAULT,s.equals("I")?Typeface.ITALIC:Typeface.BOLD);t.setGravity(Gravity.CENTER);t.setTextColor(active?0xFF00CFFF:(dark?0xFFEAF2FF:0xFF29313D));t.setBackground(keyDrawable(active?0xFF263D52:(dark?0xFF303746:0xFFF4F6F8),activeAccent));LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(dp(29),dp(29));p.setMargins(dp(2),0,dp(2),0);row.addView(t,p);t.setOnClickListener(v->r.run());}
 private Button makeKey(String s,int color,int accent,int size){MechanicalKeyButton b=new MechanicalKeyButton(this);b.setText(s);b.setTextSize(size);boolean dark=Color.luminance(color)<0.45f;b.setTextColor(s.equals("⌫")?0xFFFFFFFF:(dark?0xFFFFFFFF:0xFF151B25));b.setTypeface(Typeface.create("sans-serif-condensed",Typeface.BOLD));b.setShadowLayer(dp(1),0,dp(1),dark?0xFF000000:0x66FFFFFF);b.setAllCaps(false);b.setPadding(dp(1),0,dp(1),0);b.setMinWidth(0);b.setMinimumWidth(0);b.setElevation(dp(5));b.setMechanicalColors(color,accent,dark?0xFFF4F4F5:0xFF292B30);b.setCameraDistance(dp(9000));b.setOnTouchListener((v,e)->{if(e.getAction()==MotionEvent.ACTION_DOWN){v.animate().cancel();float cx=e.getX()/Math.max(1,v.getWidth())-.5f;float cy=e.getY()/Math.max(1,v.getHeight())-.5f;float intensity=prefs.getInt("animation_size",100)/100f;v.animate().translationY(Math.round(dp(3)*intensity)).scaleX(1f-.04f*intensity).scaleY(1f-.04f*intensity).rotationX(-cy*9f*intensity).rotationY(cx*9f*intensity).setDuration(Math.max(25,65*100/Math.max(50,prefs.getInt("animation_speed",100)))).start();}else if(e.getAction()==MotionEvent.ACTION_UP||e.getAction()==MotionEvent.ACTION_CANCEL){v.animate().translationY(0).scaleX(1f).scaleY(1f).rotationX(0).rotationY(0).setDuration(Math.max(90,230*100/Math.max(50,prefs.getInt("animation_speed",100)))).setInterpolator(new OvershootInterpolator(1.35f)).start();}return false;});return b;}
 private void press(String token){InputConnection ic=getCurrentInputConnection();if(ic==null)return;feedback();
  switch(token){case "⇧":shifted=!shifted;rebuild();return;case "⌫":if(!phoneticBuffer.isEmpty()&&inputMode==2){phoneticBuffer=phoneticBuffer.substring(0,phoneticBuffer.length()-1);if(phoneticBuffer.isEmpty())ic.finishComposingText();else ic.setComposingText(styled(avro(phoneticBuffer)),1);updateSuggestions(activeAccent);}else{ic.deleteSurroundingText(1,0);if(inputMode==0)updateSuggestions(activeAccent);}return;
   case "↵":commitPhonetic(ic);EditorInfo info=getCurrentInputEditorInfo();if(info!=null){int action=info.imeOptions&EditorInfo.IME_MASK_ACTION;if(action!=EditorInfo.IME_ACTION_NONE&&action!=EditorInfo.IME_ACTION_UNSPECIFIED)ic.performEditorAction(action);else ic.commitText(styled("\n"),1);}else ic.commitText("\n",1);return;
   case "🌐":case "lang":cycleLanguage();return;case "space":if(inputMode==2&&!phoneticBuffer.isEmpty()){commitPhonetic(ic);ic.commitText(styled(" "),1);}else{if(inputMode==0&&suggestionsAllowed&&prefs.getBoolean("autocorrect_enabled",true))applyEnglishAutoCorrect(ic);ic.commitText(" ",1);}if(inputMode==0)updateSuggestions(activeAccent);return;
   case "?123":numberMode=true;symbols=false;rebuild();return;case "SYM":symbols=true;rebuild();return;case "ABC":numberMode=false;symbols=false;rebuild();return;
   case ",":commitPhonetic(ic);if(inputMode==0&&suggestionsAllowed&&prefs.getBoolean("autocorrect_enabled",true))applyEnglishAutoCorrect(ic);ic.commitText(styled(","),1);if(inputMode==0)updateSuggestions(activeAccent);return;case ".":commitPhonetic(ic);if(inputMode==0&&suggestionsAllowed&&prefs.getBoolean("autocorrect_enabled",true))applyEnglishAutoCorrect(ic);ic.commitText(styled("."),1);if(inputMode==0)updateSuggestions(activeAccent);return;
   default:String out=token;if(inputMode==0&&shifted&&token.length()==1){commitPhonetic(ic);out=token.toUpperCase();ic.commitText(styled(out),1);shifted=false;rebuild();return;}if(inputMode==2&&prefs.getBoolean("avro_enabled",true)&&token.matches("[a-z]")){String typed=shifted?token.toUpperCase():token;phoneticBuffer+=typed;ic.setComposingText(styled(avro(phoneticBuffer)),1);if(shifted){shifted=false;rebuild();}updateSuggestions(activeAccent);return;}commitPhonetic(ic);ic.commitText(styled(out),1);if(inputMode==0)updateSuggestions(activeAccent);
  }
 }

 private void addSuggestions(int accent){
  suggestionRow=new LinearLayout(this);suggestionRow.setGravity(Gravity.CENTER);LinearLayout.LayoutParams rp=new LinearLayout.LayoutParams(-1,dp(36));rp.bottomMargin=dp(4);keyboard.addView(suggestionRow,rp);updateSuggestions(accent);
 }
 private String currentEnglishWord(InputConnection ic){
  if(ic==null)return "";CharSequence before=ic.getTextBeforeCursor(64,0);if(before==null)return "";
  String text=before.toString();int start=text.length();
  while(start>0&&Character.isLetter(text.charAt(start-1)))start--;
  return text.substring(start);
 }
 private void applyEnglishAutoCorrect(InputConnection ic){
  if(!suggestionsAllowed)return;
  String word=currentEnglishWord(ic);if(word.isEmpty())return;
  String corrected=SmartTypingEngine.correct(word);
  if(!corrected.equals(word)){ic.deleteSurroundingText(word.length(),0);ic.commitText(styled(corrected),1);}
 }
 private void updateSuggestions(int accent){
  if(suggestionRow==null)return;suggestionRow.removeAllViews();if(!suggestionsAllowed)return;
  if(inputMode==0){
   String prefix=currentEnglishWord(getCurrentInputConnection());if(prefix.isEmpty())return;
   String[] choices=SmartTypingEngine.suggestions(prefix);
   for(String choice:choices)addSuggestionChip(choice,accent,true);
   return;
  }
  if(inputMode!=2||phoneticBuffer.isEmpty())return;
  String[] choices=BengaliTransliterator.suggestions(phoneticBuffer);
  for(String choice:choices)addSuggestionChip(choice,accent,false);
 }
 private void addSuggestionChip(String choice,int accent,boolean english){
  TextView chip=new TextView(this);chip.setText(choice);chip.setTextColor(0xFF34363D);chip.setTextSize(13);chip.setGravity(Gravity.CENTER);chip.setPadding(dp(8),0,dp(8),0);chip.setBackground(keyDrawable(0xFFEFF0F4,accent));LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(0,-1,1);cp.setMargins(dp(2),0,dp(2),0);suggestionRow.addView(chip,cp);
  chip.setOnClickListener(v->{InputConnection ic=getCurrentInputConnection();if(ic!=null){if(english){String word=currentEnglishWord(ic);if(!word.isEmpty())ic.deleteSurroundingText(word.length(),0);}ic.commitText(styled(choice),1);phoneticBuffer="";}updateSuggestions(activeAccent);});
 }
 private void commitPhonetic(InputConnection ic){if(ic!=null&&!phoneticBuffer.isEmpty()){String converted=avro(phoneticBuffer);if(suggestionsAllowed&&prefs.getBoolean("autocorrect_enabled",true)){String w=phoneticBuffer.toLowerCase();if(w.equals("teh"))converted="তে";else if(w.equals("ami"))converted="আমি";else if(w.equals("tumi"))converted="তুমি";}ic.commitText(styled(converted),1);phoneticBuffer="";}}
 private String avro(String raw){return BengaliTransliterator.convert(raw);}
 private void feedback(){if(prefs==null)prefs=getSharedPreferences("rida_settings",MODE_PRIVATE);if(prefs.getBoolean("key_sound",false)){AudioManager am=(AudioManager)getSystemService(AUDIO_SERVICE);if(am!=null)am.playSoundEffect(AudioManager.FX_KEY_CLICK,Math.max(0f,Math.min(1f,prefs.getInt("key_sound_volume",50)/100f)));}if(prefs.getBoolean("key_vibration",false)){Vibrator v=(Vibrator)getSystemService(VIBRATOR_SERVICE);if(v!=null&&v.hasVibrator()){if(Build.VERSION.SDK_INT>=26)v.vibrate(android.os.VibrationEffect.createOneShot(18,45));else v.vibrate(18);}}}
 private GradientDrawable keyDrawable(int c,int a){GradientDrawable d=new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,new int[]{blend(c,0xFF69798D,.22f),c,blend(c,0xFF05070B,.25f)});d.setCornerRadius(dp(24));d.setStroke(dp(1),0xFF9FA5AC);return d;}
 private GradientDrawable metal(int c,int a){GradientDrawable d=new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,new int[]{blend(c,0xFFFFFFFF,.24f),c,blend(c,0xFF9A9DA8,.12f)});d.setCornerRadius(dp(24));d.setStroke(dp(1),a);return d;}
 private int blend(int a,int b,float r){return Color.rgb((int)(Color.red(a)*(1-r)+Color.red(b)*r),(int)(Color.green(a)*(1-r)+Color.green(b)*r),(int)(Color.blue(a)*(1-r)+Color.blue(b)*r));}
 private int dp(int n){return (int)(n*getResources().getDisplayMetrics().density+.5f);}
}