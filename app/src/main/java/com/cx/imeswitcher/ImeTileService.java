package com.cx.imeswitcher;

import android.app.PendingIntent;
import android.content.Intent;
import android.graphics.drawable.Icon;
import android.os.Build;
import android.service.quicksettings.Tile;
import android.service.quicksettings.TileService;
import android.util.Log;
import android.view.inputmethod.InputMethodManager;

/**
 * 控制中心磁贴：点一下收起控制中心，并呼出系统原生的输入法选择器。
 */
public class ImeTileService extends TileService {

    private static final String TAG = "ImeTileService";
    private static final int REQUEST_CODE_PICKER = 1001;

    @Override
    public void onStartListening() {
        super.onStartListening();
        Tile tile = getQsTile();
        if (tile != null) {
            tile.setLabel(getString(R.string.tile_label));
            tile.setIcon(Icon.createWithResource(this, R.drawable.ic_tile_ime));
            tile.updateTile();
        }
    }

    @Override
    public void onClick() {
        super.onClick();
        if (isLocked()) {
            unlockAndRun(this::launchPickerActivity);
        } else {
            launchPickerActivity();
        }
    }

    private void launchPickerActivity() {
        Intent intent = new Intent(this, PickerActivity.class)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                // Android 14 起后台启动 Activity 受限，必须通过 PendingIntent 交给系统启动。
                PendingIntent pendingIntent = PendingIntent.getActivity(
                        this,
                        REQUEST_CODE_PICKER,
                        intent,
                        PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
                startActivityAndCollapse(pendingIntent);
            } else {
                startActivityAndCollapse(intent);
            }
        } catch (Throwable t) {
            Log.w(TAG, "startActivityAndCollapse failed, calling picker directly", t);
            try {
                InputMethodManager imm = getSystemService(InputMethodManager.class);
                if (imm != null) {
                    imm.showInputMethodPicker();
                }
            } catch (Throwable inner) {
                Log.e(TAG, "showInputMethodPicker also failed", inner);
            }
        }
    }
}
