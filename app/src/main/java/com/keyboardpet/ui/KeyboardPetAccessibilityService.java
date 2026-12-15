package com.keyboardpet.ui;

import android.accessibilityservice.AccessibilityService;
import android.content.Context;
import android.content.Intent;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo;

/**
 * 无障碍服务：监听键盘弹出、输入框文本变化，驱动悬浮窗气泡显示与 Q 弹。
 *
 * - 监听输入文本，把最近输入内容显示到气泡。
 * - 检测键盘弹出，调整悬浮窗位置到键盘顶部右侧。
 * - 不拦截任何触摸事件（仅观察，不改写事件）。
 */
public class KeyboardPetAccessibilityService extends AccessibilityService {

    private static KeyboardPetAccessibilityService instance;

    private FloatingWindowService floatingService; // 弱引用由系统管理，这里仅作标记
    private String lastText = "";

    public static KeyboardPetAccessibilityService getInstance() {
        return instance;
    }

    @Override
    protected void onServiceConnected() {
        super.onServiceConnected();
        instance = this;
    }

    @Override
    public void onAccessibilityEvent(AccessibilityEvent event) {
        if (!new SettingsStore(this).isEnabled()) {
            return;
        }

        int eventType = event.getEventType();

        // 输入框文本变化 → 更新气泡 + Q 弹
        if (eventType == AccessibilityEvent.TYPE_VIEW_TEXT_CHANGED) {
            CharSequence text = event.getText() == null || event.getText().isEmpty()
                    ? null : event.getText().get(event.getText().size() - 1);
            if (text != null && text.length() > 0) {
                String s = text.toString();
                if (!s.equals(lastText)) {
                    lastText = s;
                    notifyTextChanged(s);
                }
            }
        }

        // 窗口状态变化 → 检测键盘弹出
        if (eventType == AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) {
            CharSequence cls = event.getClassName();
            if (cls != null && isKeyboard(cls.toString())) {
                // 键盘弹出
                notifyKeyboardShown();
            }
        }
    }

    private boolean isKeyboard(String className) {
        String lower = className.toLowerCase();
        return lower.contains("inputmethod")
                || lower.contains("keyboard")
                || lower.contains("ime");
    }

    private void notifyTextChanged(String text) {
        FloatingWindowService svc = getFloatingService();
        if (svc != null) {
            svc.updateBubble(trimTo(text, 50));
            svc.triggerBounce();
        }
    }

    private void notifyKeyboardShown() {
        FloatingWindowService svc = getFloatingService();
        if (svc != null) {
            // 键盘弹出时确保悬浮窗可见（位置由服务自己管理）
        }
    }

    private String trimTo(String s, int max) {
        if (s.length() <= max) {
            return s;
        }
        return s.substring(s.length() - max);
    }

    /** 获取悬浮窗服务实例（通过 binder 或静态引用） */
    private FloatingWindowService getFloatingService() {
        return FloatingWindowServiceHolder.get();
    }

    @Override
    public void onInterrupt() {
        instance = null;
    }

    @Override
    public void onDestroy() {
        instance = null;
        super.onDestroy();
    }

    /**
     * 启动悬浮窗服务（由主界面调用）。
     */
    public static void startFloatingService(Context ctx) {
        Intent intent = new Intent(ctx, FloatingWindowService.class);
        ctx.startService(intent);
    }

    /**
     * 停止悬浮窗服务。
     */
    public static void stopFloatingService(Context ctx) {
        Intent intent = new Intent(ctx, FloatingWindowService.class);
        ctx.stopService(intent);
    }
}
