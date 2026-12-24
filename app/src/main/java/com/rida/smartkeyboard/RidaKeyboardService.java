package com.rida.smartkeyboard;

import android.inputmethodservice.InputMethodService;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.inputmethod.InputConnection;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.media.AudioManager;
import android.os.Vibrator;
import android.os.Build;

public class RidaKeyboardService extends InputMethodService {
    private boolean bangla=false, shifted=false;
    private LinearLayout keyboard;
    private final String[][] en={{"q","w","e","r","t","y","u","i","o","p"},{"a","s","d","f","g","h","j","k","l"},{"⇧","z","x","c","v","b","n","m","⌫"},{"?123",",","🌐","space",".","↵"}};
    private final String[][] bn={{"ৌ","ৈ","া","ী","ূ","ব","হ","গ","দ","জ"},{"ো","ে","্","ি","ু","প","র","ক","ত"},{"⇧","ং","ম","ন","স","ব","ল","য়","⌫"},{"?123",",","🌐","space",".","↵"}};
    @Override public View onCreateInputView(){return build();}
    @Override public void onStartInputView(android.view.inputmethod.EditorInfo info,boolean restarting){super.onStartInputView(info,restarting);if(keyboard!=null)rebuild();}
    private View build(){
        keyboard=new LinearLayout(this);keyboard.setOrientation(1);keyboard.setPadding(dp(5),dp(8),dp(5),dp(8));
        rebuild();return keyboard;
    }
    private void rebuild(){
        if(keyboard==null)return;keyboard.removeAllViews();
        SharedPreferences p=getSharedPreferences("rida_settings",MODE_PRIVATE);
        int bg=p.getBoolean("dark_theme",true)?0xFF111827:0xFFE5EAF2;
        int keyColor=p.getBoolean("rgb_enabled",true)?0xFF24364D:0xFF344054;
        keyboard.setBackgroundColor(bg);
        LinearLayout top=new LinearLayout(this);top.setGravity(Gravity.CENTER_VERTICAL);top.setPadding(dp(5),dp(2),dp(5),dp(7));keyboard.addView(top);
        TextView brand=new TextView(this);brand.setText("RIDA  •  "+(bangla?"বাংলা":"EN"));brand.setTextColor(0xFF00DCFF);brand.setTypeface(null,Typeface.BOLD);brand.setTextSize(13);top.addView(brand,new LinearLayout.LayoutParams(0,dp(32),1));
        Button settings=new Button(this);settings.setText("⚙");settings.setTextSize(14);top.addView(settings);settings.setOnClickListener(v->{try{startActivity(new android.content.Intent(this,SettingsActivity.class).addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK));}catch(Exception ignored){}});
        String[][] rows=bangla?bn:en;
        for(String[] row:rows){LinearLayout line=new LinearLayout(this);line.setGravity(Gravity.CENTER);LinearLayout.LayoutParams rowLp=new LinearLayout.LayoutParams(-1,dp(49));rowLp.bottomMargin=dp(5);keyboard.addView(line,rowLp);
            for(String key:row){Button b=new Button(this);String shown=key.equals("space")?"English/বাংলা":key;b.setText(shown);b.setTextSize(key.length()>1?10:17);b.setTextColor(Color.WHITE);b.setAllCaps(false);b.setPadding(dp(1),0,dp(1),0);b.setMinWidth(0);b.setMinimumWidth(0);b.setBackground(draw(keyColor));
                LinearLayout.LayoutParams k=new LinearLayout.LayoutParams(0,-1,key.equals("space")?4f:1f);k.setMargins(dp(2),0,dp(2),0);line.addView(b,k);b.setOnClickListener(v->press(key,p));}
        }
    }
    private void press(String key,SharedPreferences p){
        InputConnection ic=getCurrentInputConnection();if(ic==null)return;
        if(p.getBoolean("key_sound",false)){AudioManager am=(AudioManager)getSystemService(AUDIO_SERVICE);if(am!=null)am.playSoundEffect(AudioManager.FX_KEY_CLICK);}
        if(p.getBoolean("key_vibration",false)){Vibrator vib=(Vibrator)getSystemService(VIBRATOR_SERVICE);if(vib!=null&&vib.hasVibrator()){if(Build.VERSION.SDK_INT>=26)vib.vibrate(android.os.VibrationEffect.createOneShot(18,45));else vib.vibrate(18);}}
        switch(key){
            case "⇧": shifted=!shifted;rebuild();return;
            case "⌫": ic.deleteSurroundingText(1,0);return;
            case "↵": ic.commitText("\n",1);return;
            case "🌐": bangla=!bangla;rebuild();return;
            case "space":ic.commitText(" ",1);return;
            case "?123":ic.commitText("123",1);return;
            default:String out=key;if(!bangla&&shifted)out=key.toUpperCase();ic.commitText(out,1);if(shifted){shifted=false;rebuild();}
        }
    }
    private GradientDrawable draw(int c){GradientDrawable d=new GradientDrawable();d.setColor(c);d.setCornerRadius(dp(8));d.setStroke(dp(1),0xFF00AFCB);return d;}
    private int dp(int n){return (int)(n*getResources().getDisplayMetrics().density+0.5f);}
}