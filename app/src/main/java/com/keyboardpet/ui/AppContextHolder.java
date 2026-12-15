package com.keyboardpet.ui;

import android.content.Context;

/**
 * 全局 Context 持有者（由 Application 或首次使用时注入）。
 */
public final class AppContextHolder {

    private static Context appContext;

    private AppContextHolder() {
    }

    public static void init(Context ctx) {
        if (ctx != null) {
            appContext = ctx.getApplicationContext();
        }
    }

    public static Context get() {
        return appContext;
    }
}
