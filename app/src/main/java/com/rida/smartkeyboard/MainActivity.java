package com.rida.smartkeyboard;

import android.app.Activity;
import android.content.Intent;
import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.LinearLayout;
import android.widget.TextView;

public class MainActivity extends Activity {
    private final int bg = Color.rgb(12, 16, 29);
    private final int panel = Color.rgb(24, 30, 48);
    private final int cyan = Color.rgb(0, 220, 255);

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(bg);
        getWindow().setNavigationBarColor(bg);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(22), dp(24), dp(22), dp(22));
        root.setBackgroundColor(bg);

        TextView brand = text("⌨  RIDA", 22, cyan, true);brand.setTypeface(Typeface.create("sans-serif-black",Typeface.BOLD));
        root.addView(brand);
        TextView title = text("SMART KEYBOARD", 23, Color.WHITE, true);
        LinearLayout.LayoutParams titleLp = params(-1, -2); titleLp.topMargin=dp(5); root.addView(title,titleLp);
        TextView sub = text("Your typing experience, upgraded.", 14, 0xFF9AA8C4, false);
        LinearLayout.LayoutParams subLp=params(-1,-2); subLp.topMargin=dp(5); root.addView(sub,subLp);

        LinearLayout preview = card();
        LinearLayout.LayoutParams p=params(-1,-2); p.topMargin=dp(26); root.addView(preview,p);
        TextView badge=text("●  RETRO MECHANICAL EDITION",11,cyan,true); preview.addView(badge);
        TextView sample=text("RIDA  •  বাংলা  •  English",20,Color.WHITE,true);
        LinearLayout.LayoutParams sm=params(-1,-2); sm.topMargin=dp(13); preview.addView(sample,sm);
        TextView hint=text("Chrome-rimmed typewriter keycaps with mechanical depth",12,0xFF9AA8C4,false);
        LinearLayout.LayoutParams hi=params(-1,-2); hi.topMargin=dp(7); preview.addView(hint,hi);

        TextView setup=text("GET STARTED",12,0xFF9AA8C4,true);
        LinearLayout.LayoutParams sl=params(-1,-2); sl.topMargin=dp(28); root.addView(setup,sl);
        addAction(root,"1. Enable RIDA Keyboard","Allow it in Android keyboard settings",true,()->startActivity(new Intent(Settings.ACTION_INPUT_METHOD_SETTINGS)));
        addAction(root,"2. Select RIDA Keyboard","Choose it as your current keyboard",false,()->{
            InputMethodManager imm=(InputMethodManager)getSystemService(Context.INPUT_METHOD_SERVICE);
            if(imm!=null) imm.showInputMethodPicker();
        });
        addAction(root,"Keyboard Settings","Language, theme, sound and vibration",false,()->startActivity(new Intent(this,SettingsActivity.class)));

        TextView footer=text("RIDA SMART KEYBOARD  •  Version 1.1",10,0xFF71809F,true);
        footer.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams fl=params(-1,-2); fl.topMargin=dp(25); root.addView(footer,fl);
        setContentView(root);
    }

    private void addAction(LinearLayout root,String heading,String detail,boolean primary,Runnable action){
        LinearLayout box=card();
        LinearLayout.LayoutParams lp=params(-1,-2); lp.topMargin=dp(12); root.addView(box,lp);
        TextView h=text(heading,16,primary?Color.BLACK:Color.WHITE,true);
        TextView d=text(detail,12,primary?0xFF123344:0xFF9AA8C4,false);
        box.addView(h); LinearLayout.LayoutParams dl=params(-1,-2); dl.topMargin=dp(5); box.addView(d,dl);
        box.setBackground(drawable(primary?cyan:panel,16));
        box.setOnClickListener(v->action.run());
    }
    private LinearLayout card(){ LinearLayout l=new LinearLayout(this); l.setOrientation(1); l.setPadding(dp(17),dp(17),dp(17),dp(17)); l.setBackground(drawable(panel,18)); return l; }
    private GradientDrawable drawable(int color,int radius){ GradientDrawable d=new GradientDrawable(); d.setColor(color); d.setCornerRadius(dp(radius)); return d; }
    private TextView text(String s,int size,int color,boolean bold){ TextView t=new TextView(this); t.setText(s); t.setTextSize(size); t.setTextColor(color); if(bold)t.setTypeface(Typeface.DEFAULT,Typeface.BOLD); return t; }
    private LinearLayout.LayoutParams params(int w,int h){return new LinearLayout.LayoutParams(w,h);}
    private int dp(int n){return (int)(n*getResources().getDisplayMetrics().density+0.5f);}
}