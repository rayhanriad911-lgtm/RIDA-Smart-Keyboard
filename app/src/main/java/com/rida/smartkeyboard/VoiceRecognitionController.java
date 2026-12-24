package com.rida.smartkeyboard;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.speech.RecognitionListener;
import android.speech.RecognizerIntent;
import android.speech.SpeechRecognizer;
import java.util.ArrayList;

/** Owns Android speech recognition for the lifetime of the inline IME voice panel. */
public final class VoiceRecognitionController {
    public interface Listener {
        void onStatus(String message);
        void onPartial(String text);
        void onResult(String text);
        void onError(String message);
    }
    private final Context context;
    private final Listener listener;
    private SpeechRecognizer recognizer;
    private boolean destroyed;
    public VoiceRecognitionController(Context context, Listener listener) {
        this.context = context;
        this.listener = listener;
    }
    public boolean start(String languageTag) {
        if (destroyed) return false;
        if (!SpeechRecognizer.isRecognitionAvailable(context)) {
            listener.onError("Speech recognition service is unavailable.");
            return false;
        }
        try {
            if (recognizer != null) recognizer.destroy();
            recognizer = SpeechRecognizer.createSpeechRecognizer(context);
            recognizer.setRecognitionListener(new RecognitionListener() {
                public void onReadyForSpeech(Bundle params) { listener.onStatus("Listening…"); }
                public void onBeginningOfSpeech() { listener.onStatus("Listening… speak now"); }
                public void onRmsChanged(float rmsdB) { listener.onPartial("Listening…"); }
                public void onBufferReceived(byte[] buffer) {}
                public void onEndOfSpeech() { listener.onStatus("Processing speech…"); }
                public void onError(int error) {
                    listener.onError(error == SpeechRecognizer.ERROR_NO_MATCH
                        ? "No speech recognized. Try again."
                        : "Voice recognition stopped. Please try again.");
                }
                public void onResults(Bundle results) {
                    ArrayList<String> matches = results.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION);
                    if (matches != null && !matches.isEmpty() && matches.get(0) != null)
                        listener.onResult(matches.get(0));
                    else listener.onError("No speech recognized.");
                }
                public void onPartialResults(Bundle partialResults) {
                    ArrayList<String> matches = partialResults.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION);
                    if (matches != null && !matches.isEmpty()) listener.onPartial(matches.get(0));
                }
                public void onEvent(int eventType, Bundle params) {}
            });
            Intent intent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
            intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
            intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, languageTag);
            intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, languageTag);
            // Request on-device/service language detection where supported so Bangla and English
            // can both be recognized without switching the keyboard layout first.
            intent.putExtra("android.speech.extra.LANGUAGE_DETECTION_ALLOWED", true);
            ArrayList<String> preferredLanguages = new ArrayList<>();
            preferredLanguages.add("bn-BD");
            preferredLanguages.add("en-US");
            intent.putStringArrayListExtra("android.speech.extra.LANGUAGE_DETECTION_PREFERRED_LANGUAGES", preferredLanguages);
            intent.putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true);
            intent.putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 3);
            recognizer.startListening(intent);
            listener.onStatus("Starting microphone…");
            return true;
        } catch (RuntimeException ex) {
            listener.onError("Microphone permission or speech service unavailable.");
            return false;
        }
    }
    public void cancel() {
        if (recognizer != null) {
            try { recognizer.cancel(); } catch (RuntimeException ignored) {}
        }
    }
    public void destroy() {
        destroyed = true;
        if (recognizer != null) {
            try { recognizer.cancel(); recognizer.destroy(); } catch (RuntimeException ignored) {}
            recognizer = null;
        }
    }
}