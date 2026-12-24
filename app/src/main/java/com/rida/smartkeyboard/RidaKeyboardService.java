package com.rida.smartkeyboard;

import android.inputmethodservice.InputMethodService;
import android.view.View;
import android.widget.TextView;

/**
 * Initial input method service for RIDA Smart Keyboard.
 * The full keyboard layout and language engine will be added in later phases.
 */
public class RidaKeyboardService extends InputMethodService {

    @Override
    public View onCreateInputView() {
        TextView placeholder = new TextView(this);
        placeholder.setText("RIDA Smart Keyboard");
        placeholder.setTextSize(18);
        placeholder.setPadding(24, 32, 24, 32);
        placeholder.setTextColor(0xFFFFFFFF);
        placeholder.setBackgroundColor(0xFF171923);
        placeholder.setGravity(android.view.Gravity.CENTER);
        return placeholder;
    }
}
