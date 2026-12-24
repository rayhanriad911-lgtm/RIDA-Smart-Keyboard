package com.rida.smartkeyboard;

import android.app.Activity;
import android.os.Bundle;
import android.Manifest;
import android.content.pm.PackageManager;
import android.widget.Toast;

/** Small permission bridge; speech recognition itself stays in the IME keyboard panel. */
public class VoiceTypingActivity extends Activity {
    private static final int REQUEST_MIC = 77;
    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        if (android.os.Build.VERSION.SDK_INT >= 23
                && checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.RECORD_AUDIO}, REQUEST_MIC);
        } else {
            resumeKeyboardVoice();
        }
    }
    @Override public void onRequestPermissionsResult(int request, String[] permissions, int[] results) {
        super.onRequestPermissionsResult(request, permissions, results);
        if (request == REQUEST_MIC) {
            if (results.length > 0 && results[0] == PackageManager.PERMISSION_GRANTED) resumeKeyboardVoice();
            else Toast.makeText(this, "Microphone permission is required for voice typing.", Toast.LENGTH_LONG).show();
        }
        finish();
    }
    private void resumeKeyboardVoice() {
        RidaKeyboardService service = RidaKeyboardService.getActiveService();
        if (service != null) service.resumeInlineVoice();
        else Toast.makeText(this, "Return to a text field and open Voice Typing again.", Toast.LENGTH_LONG).show();
        finish();
    }
}