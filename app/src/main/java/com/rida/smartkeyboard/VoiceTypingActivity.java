package com.rida.smartkeyboard;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.speech.RecognizerIntent;
import android.widget.Toast;
import java.util.ArrayList;
import java.util.Locale;

public class VoiceTypingActivity extends Activity {
    private static final int REQUEST_SPEECH = 42;
    private boolean bangla;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        bangla = getIntent().getBooleanExtra(
            "rida_bangla",
            getSharedPreferences("rida_settings", MODE_PRIVATE)
                .getBoolean("language_bangla", false)
        );
        launchSpeechRecognizer();
    }

    private void launchSpeechRecognizer() {
        Intent intent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
        String language = bangla ? "bn-BD" : "en-US";
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, language);
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, language);
        intent.putExtra(RecognizerIntent.EXTRA_ONLY_RETURN_LANGUAGE_PREFERENCE, true);
        intent.putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 5);
        intent.putExtra(RecognizerIntent.EXTRA_PROMPT,
                bangla ? "বলুন, RIDA লিখে দেবে" : "Speak to type with RIDA");

        try {
            if (intent.resolveActivity(getPackageManager()) == null) {
                Toast.makeText(this, "No speech recognition app is available.", Toast.LENGTH_LONG).show();
                finish();
                return;
            }
            startActivityForResult(intent, REQUEST_SPEECH);
        } catch (SecurityException | android.content.ActivityNotFoundException error) {
            Toast.makeText(this, "Voice typing is unavailable. Check your speech service.", Toast.LENGTH_LONG).show();
            finish();
        }
    }

    @Override protected void onActivityResult(int request, int result, Intent data) {
        super.onActivityResult(request, result, data);
        if (request != REQUEST_SPEECH) {
            finish();
            return;
        }
        if (result == RESULT_OK && data != null) {
            ArrayList<String> matches =
                    data.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS);
            if (matches != null && !matches.isEmpty() && matches.get(0) != null
                    && !matches.get(0).trim().isEmpty()) {
                RidaKeyboardService service = RidaKeyboardService.getActiveService();
                if (service != null) {
                    service.commitVoiceText(matches.get(0).trim());
                } else {
                    Toast.makeText(this, "Return to a text field and try voice typing again.",
                            Toast.LENGTH_LONG).show();
                }
            } else {
                Toast.makeText(this, "No speech was recognized. Please try again.",
                        Toast.LENGTH_SHORT).show();
            }
        } else {
            Toast.makeText(this, "Voice typing was cancelled or no speech was recognized.",
                    Toast.LENGTH_SHORT).show();
        }
        finish();
    }
}
