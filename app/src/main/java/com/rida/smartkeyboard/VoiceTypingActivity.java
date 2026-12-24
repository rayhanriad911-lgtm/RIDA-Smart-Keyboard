package com.rida.smartkeyboard;
import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.speech.RecognizerIntent;
import android.widget.Toast;
import java.util.ArrayList;
import java.util.Locale;

public class VoiceTypingActivity extends Activity {
 @Override protected void onCreate(Bundle state){super.onCreate(state);try{Intent i=new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);i.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL,RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);boolean bangla=getIntent().getBooleanExtra("rida_bangla",getSharedPreferences("rida_settings",MODE_PRIVATE).getBoolean("language_bangla",false));i.putExtra(RecognizerIntent.EXTRA_LANGUAGE,bangla?"bn-BD":"en-US");i.putExtra(RecognizerIntent.EXTRA_PROMPT,"Speak to type with RIDA");startActivityForResult(i,42);}catch(Exception e){Toast.makeText(this,"Voice typing is not available on this device.",Toast.LENGTH_LONG).show();finish();}}
 @Override protected void onActivityResult(int request,int result,Intent data){super.onActivityResult(request,result,data);if(request==42&&result==RESULT_OK&&data!=null){ArrayList<String> results=data.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS);RidaKeyboardService service=RidaKeyboardService.getActiveService();if(service!=null&&results!=null&&!results.isEmpty())service.commitVoiceText(results.get(0));else Toast.makeText(this,"Could not return text to the keyboard.",Toast.LENGTH_SHORT).show();}finish();}
}