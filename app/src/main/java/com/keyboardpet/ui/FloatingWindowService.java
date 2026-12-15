package com.keyboardpet.ui;

import android.animation.ValueAnimator;
import android.annotation.SuppressLint;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.PixelFormat;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.os.IBinder;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.core.content.ContextCompat;

import com.keyboardpet.R;

/**
 * 悬浮窗服务：在键盘顶部右侧显示宠物角色。
 *
 * 核心行为（硬性要求）：
 * - 整图显示角色，不拆零件、不裁剪。
 * - 表情只整图切换。
 * - 打字时只做整张图的轻微 scaleX/scaleY 弹性（Q弹），不做拆零件动画。
 * - 悬浮窗不拦截触摸（FLAG_NOT_FOCUSABLE + 触摸穿透）。
 * - 保留讯飞9键、气泡显示输入文本。
 */
public class FloatingWindowService extends Service {

    private WindowManager windowManager;
    private View floatView;
    private ImageView petImage;
    private TextView bubbleText;
    private LinearLayout keyboardLayout;

    private CharacterLoader characterLoader;
    private SettingsStore settings;
    private ValueAnimator bounceAnimator;

    // 悬浮窗布局参数
    private WindowManager.LayoutParams floatParams;

    private int currentExpression = 0;

    @Override
    public void onCreate() {
        super.onCreate();
        windowManager = (WindowManager) getSystemService(Context.WINDOW_SERVICE);
        characterLoader = new CharacterLoader();
        settings = new SettingsStore(this);
        AppContextHolder.init(this);
        FloatingWindowServiceHolder.set(this);
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        if (floatView == null) {
            createFloatView();
        }
        applySettings();
        return START_STICKY;
    }

    @SuppressLint("InflateParams")
    private void createFloatView() {
        LayoutInflater inflater = LayoutInflater.from(this);
        floatView = inflater.inflate(R.layout.floating_pet, null);

        petImage = floatView.findViewById(R.id.pet_image);
        bubbleText = floatView.findViewById(R.id.bubble_text);
        keyboardLayout = floatView.findViewById(R.id.keyboard_layout);

        setupKeyboard(keyboardLayout);

        // 加载默认表情整图
        currentExpression = settings.getExpressionIndex();
        updatePetImage(currentExpression);

        // 悬浮窗参数：键盘顶部右侧，不拦截触摸
        floatParams = new WindowManager.LayoutParams(
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.WRAP_CONTENT,
                Build.VERSION.SDK_INT >= Build.VERSION_CODES.O
                        ? WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
                        : WindowManager.LayoutParams.TYPE_PHONE,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                        | WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL
                        | WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
                PixelFormat.TRANSLUCENT
        );
        floatParams.gravity = Gravity.TOP | Gravity.RIGHT;
        floatParams.x = 0;
        floatParams.y = 200; // 默认位置，实际由键盘高度决定

        windowManager.addView(floatView, floatParams);

        // 拖拽支持（触摸穿透之外，角色本体可拖动调整位置）
        floatView.setOnTouchListener(new View.OnTouchListener() {
            private int startX, startY;
            private float touchStartX, touchStartY;

            @Override
            public boolean onTouch(View v, MotionEvent event) {
                switch (event.getAction()) {
                    case MotionEvent.ACTION_DOWN:
                        startX = floatParams.x;
                        startY = floatParams.y;
                        touchStartX = event.getRawX();
                        touchStartY = event.getRawY();
                        return true;
                    case MotionEvent.ACTION_MOVE:
                        floatParams.x = startX + (int) (touchStartX - event.getRawX());
                        floatParams.y = startY + (int) (event.getRawY() - touchStartY);
                        windowManager.updateViewLayout(floatView, floatParams);
                        return true;
                    case MotionEvent.ACTION_UP:
                        // 保存偏移
                        settings.setOffsetX(floatParams.x);
                        settings.setOffsetY(floatParams.y);
                        return true;
                }
                return false;
            }
        });
    }

    /** 加载并显示表情整图（ARGB_8888，alpha=1f） */
    private void updatePetImage(int expressionIndex) {
        currentExpression = expressionIndex;
        String assetName = CharacterLoader.EXPRESSIONS[expressionIndex];
        Bitmap bmp = characterLoader.load(assetName);
        if (bmp != null && !bmp.isRecycled()) {
            petImage.setImageBitmap(bmp);
        } else {
            // 图片未上传时的占位
            Drawable placeholder = ContextCompat.getDrawable(this, R.drawable.ic_launcher_foreground);
            petImage.setImageDrawable(placeholder);
        }
    }

    /** 打字时的 Q 弹动画：整张图轻微 scaleX/scaleY */
    public void triggerBounce() {
        if (petImage == null) {
            return;
        }
        if (bounceAnimator != null && bounceAnimator.isRunning()) {
            bounceAnimator.cancel();
        }
        bounceAnimator = ValueAnimator.ofFloat(1.0f, 0.92f, 1.06f, 1.0f);
        bounceAnimator.setDuration(260);
        bounceAnimator.setInterpolator(new AccelerateDecelerateInterpolator());
        bounceAnimator.addUpdateListener(animation -> {
            float s = (float) animation.getAnimatedValue();
            petImage.setScaleX(s);
            petImage.setScaleY(s);
        });
        bounceAnimator.start();
    }

    /** 更新气泡文本 */
    public void updateBubble(String text) {
        if (bubbleText == null) {
            return;
        }
        if (text == null || text.isEmpty()) {
            bubbleText.setVisibility(View.GONE);
        } else {
            bubbleText.setVisibility(View.VISIBLE);
            bubbleText.setText(text);
        }
    }

    /** 切换表情（整图切换） */
    public void switchExpression(int index) {
        if (index < 0 || index >= CharacterLoader.EXPRESSIONS.length) {
            return;
        }
        settings.setExpressionIndex(index);
        updatePetImage(index);
    }

    /** 应用设置：大小、偏移 */
    private void applySettings() {
        if (petImage == null || floatView == null) {
            return;
        }
        float density = getResources().getDisplayMetrics().density;
        int sizePx = (int) (settings.getSize() * density);
        FrameLayout.LayoutParams lp = (FrameLayout.LayoutParams) petImage.getLayoutParams();
        if (lp != null) {
            lp.width = sizePx;
            lp.height = sizePx;
            petImage.setLayoutParams(lp);
        }
        if (floatParams != null) {
            floatParams.x = (int) (settings.getOffsetX() * density);
            floatParams.y = (int) (settings.getOffsetY() * density);
            if (floatView.getParent() != null) {
                windowManager.updateViewLayout(floatView, floatParams);
            }
        }
    }

    /** 构建讯飞9键键盘（数字键） */
    private void setupKeyboard(LinearLayout keyboardLayout) {
        String[] keys = {"1", "2", "3", "4", "5", "6", "7", "8", "9"};
        for (String key : keys) {
            TextView keyView = new TextView(this);
            keyView.setText(key);
            keyView.setGravity(Gravity.CENTER);
            keyView.setTextSize(18);
            keyView.setTextColor(ContextCompat.getColor(this, android.R.color.black));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    0, dp(48), 1f);
            keyView.setLayoutParams(lp);
            keyView.setOnClickListener(v -> onKeyPressed(key));
            keyboardLayout.addView(keyView);
        }
    }

    /** 键按下：追加字符到气泡，并触发 Q 弹 */
    private void onKeyPressed(String key) {
        if (bubbleText == null) {
            return;
        }
        String current = bubbleText.getText() == null ? "" : bubbleText.getText().toString();
        bubbleText.setText(current + key);
        bubbleText.setVisibility(View.VISIBLE);
        triggerBounce();
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density);
    }

    @Override
    public void onDestroy() {
        FloatingWindowServiceHolder.clear(this);
        if (floatView != null && windowManager != null) {
            try {
                windowManager.removeView(floatView);
            } catch (Exception ignored) {
            }
        }
        if (characterLoader != null) {
            characterLoader.clear();
        }
        super.onDestroy();
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}
