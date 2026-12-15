package com.keyboardpet.ui;

/**
 * 悬浮窗服务实例的静态持有者，用于无障碍服务与主界面间通信。
 */
public final class FloatingWindowServiceHolder {

    private static FloatingWindowService instance;

    private FloatingWindowServiceHolder() {
    }

    public static void set(FloatingWindowService service) {
        instance = service;
    }

    public static FloatingWindowService get() {
        return instance;
    }

    public static void clear(FloatingWindowService service) {
        if (instance == service) {
            instance = null;
        }
    }
}
