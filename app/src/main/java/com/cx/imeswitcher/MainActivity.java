package com.cx.imeswitcher;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.os.Bundle;
import android.provider.Settings;
import android.view.inputmethod.InputMethodManager;
import android.widget.Toast;

public class MainActivity extends Activity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        findViewById(R.id.btn_picker).setOnClickListener(v -> showPicker());
        findViewById(R.id.btn_ime_settings).setOnClickListener(v -> openImeSettings());
    }

    private void showPicker() {
        try {
            InputMethodManager imm = getSystemService(InputMethodManager.class);
            if (imm == null) {
                throw new IllegalStateException("InputMethodManager is unavailable");
            }
            imm.showInputMethodPicker();
        } catch (Throwable t) {
            Toast.makeText(this, R.string.picker_failed, Toast.LENGTH_LONG).show();
        }
    }

    private void openImeSettings() {
        try {
            startActivity(new Intent(Settings.ACTION_INPUT_METHOD_SETTINGS));
        } catch (ActivityNotFoundException e) {
            Toast.makeText(this, R.string.ime_settings_unavailable, Toast.LENGTH_LONG).show();
        }
    }
}
