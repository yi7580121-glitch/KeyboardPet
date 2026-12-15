package com.keyboardpet.ui;

import android.app.Application;

/**
 * 应用入口，初始化全局 Context 持有者。
 */
public class KeyboardPetApp extends Application {

    @Override
    public void onCreate() {
        super.onCreate();
        AppContextHolder.init(this);
    }
}
