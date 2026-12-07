package com.cx.imeswitcher;

import android.app.Activity;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.inputmethod.InputMethodManager;

/**
 * 不显示任何界面的中转 Activity。
 *
 * <p>由磁贴通过 startActivityAndCollapse 拉起。系统 InputMethodManagerService 会忽略
 * 来自“非焦点窗口”的 showInputMethodPicker 请求，所以必须等本 Activity 获得窗口焦点后
 * 再调用；并且要一直存活到用户关掉选择器，否则选择器会随宿主窗口一起消失。</p>
 */
public class PickerActivity extends Activity {

    private static final String TAG = "PickerActivity";

    /** 获得焦点后稍等片刻，确保 IMMS 已把本窗口登记为 focused client。 */
    private static final long FOCUS_SETTLE_MS = 200L;
    /** 调用后若迟迟没有失去焦点，说明选择器没弹出来，避免留下不可见窗口。 */
    private static final long PICKER_CONFIRM_MS = 1500L;

    private final Handler handler = new Handler(Looper.getMainLooper());

    private boolean pickerRequested;
    private boolean pickerVisible;
    private boolean finished;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (savedInstanceState != null) {
            finish();
        }
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);

        if (!hasFocus) {
            // 选择器对话框会抢走焦点，说明它已经显示出来了。
            if (pickerRequested) {
                pickerVisible = true;
            }
            return;
        }

        if (!pickerRequested) {
            pickerRequested = true;
            handler.postDelayed(this::showPicker, FOCUS_SETTLE_MS);
        } else if (pickerVisible) {
            // 选择器关闭，焦点回到中转页，可以退场了。
            finishSafely();
        }
    }

    private void showPicker() {
        if (isFinishing() || isDestroyed()) {
            return;
        }
        try {
            InputMethodManager imm = getSystemService(InputMethodManager.class);
            if (imm == null) {
                throw new IllegalStateException("InputMethodManager is unavailable");
            }
            imm.showInputMethodPicker();
            Log.i(TAG, "showInputMethodPicker requested");
        } catch (Throwable t) {
            Log.e(TAG, "Failed to show the input method picker", t);
            finishSafely();
            return;
        }

        handler.postDelayed(() -> {
            if (!pickerVisible && hasWindowFocus() && !isFinishing()) {
                Log.w(TAG, "Picker did not take focus, closing host activity");
                finishSafely();
            }
        }, PICKER_CONFIRM_MS);
    }

    @Override
    protected void onStop() {
        super.onStop();
        // 用户切走或锁屏时不再需要这个透明宿主。
        if (pickerRequested) {
            finishSafely();
        }
    }

    private void finishSafely() {
        if (!finished) {
            finished = true;
            finish();
        }
    }
}
