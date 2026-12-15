package com.keyboardpet.ui;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * 设置存储：开关、大小、偏移等。
 */
public class SettingsStore {

    private static final String PREFS = "keyboard_pet_prefs";

    private static final String KEY_ENABLED = "enabled";
    private static final String KEY_SIZE = "pet_size";
    private static final String KEY_OFFSET_X = "offset_x";
    private static final String KEY_OFFSET_Y = "offset_y";
    private static final String KEY_EXPRESSION = "expression_index";

    private final SharedPreferences sp;

    public SettingsStore(Context ctx) {
        sp = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    public boolean isEnabled() {
        return sp.getBoolean(KEY_ENABLED, true);
    }

    public void setEnabled(boolean enabled) {
        sp.edit().putBoolean(KEY_ENABLED, enabled).apply();
    }

    /** 宠物显示大小（dp），默认 120 */
    public int getSize() {
        return sp.getInt(KEY_SIZE, 120);
    }

    public void setSize(int sizeDp) {
        sp.edit().putInt(KEY_SIZE, sizeDp).apply();
    }

    /** 水平偏移（dp），正值向右 */
    public int getOffsetX() {
        return sp.getInt(KEY_OFFSET_X, 0);
    }

    public void setOffsetX(int offsetDp) {
        sp.edit().putInt(KEY_OFFSET_X, offsetDp).apply();
    }

    /** 垂直偏移（dp），正值向下 */
    public int getOffsetY() {
        return sp.getInt(KEY_OFFSET_Y, 0);
    }

    public void setOffsetY(int offsetDp) {
        sp.edit().putInt(KEY_OFFSET_Y, offsetDp).apply();
    }

    /** 当前表情索引（0~3） */
    public int getExpressionIndex() {
        return sp.getInt(KEY_EXPRESSION, 0);
    }

    public void setExpressionIndex(int index) {
        sp.edit().putInt(KEY_EXPRESSION, Math.max(0, Math.min(3, index))).apply();
    }
}
