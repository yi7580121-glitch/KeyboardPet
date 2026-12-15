package com.keyboardpet.ui;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.text.TextWatcher;
import android.text.Editable;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.SeekBar;
import android.widget.Switch;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.keyboardpet.R;

/**
 * 主设置界面：
 * - 悬浮窗开关
 * - 无障碍服务入口
 * - 大小/偏移滑块
 * - 表情切换
 * - 本地测试输入框（打字触发 Q 弹）
 */
public class MainActivity extends AppCompatActivity {

    private SettingsStore settings;

    private Switch enableSwitch;
    private SeekBar sizeSeekBar;
    private TextView sizeValue;
    private SeekBar offsetXSeekBar;
    private TextView offsetXValue;
    private SeekBar offsetYSeekBar;
    private TextView offsetYValue;
    private ImageView previewImage;
    private EditText testInput;

    private CharacterLoader characterLoader;
    private int previewExpression = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        settings = new SettingsStore(this);
        characterLoader = new CharacterLoader();
        AppContextHolder.init(this);

        bindViews();
        setupListeners();
        loadState();
    }

    private void bindViews() {
        enableSwitch = findViewById(R.id.switch_enabled);
        sizeSeekBar = findViewById(R.id.seek_size);
        sizeValue = findViewById(R.id.text_size_value);
        offsetXSeekBar = findViewById(R.id.seek_offset_x);
        offsetXValue = findViewById(R.id.text_offset_x_value);
        offsetYSeekBar = findViewById(R.id.seek_offset_y);
        offsetYValue = findViewById(R.id.text_offset_y_value);
        previewImage = findViewById(R.id.preview_image);
        testInput = findViewById(R.id.test_input);
        Button btnOpenAccessibility = findViewById(R.id.btn_accessibility);
        Button btnExpression1 = findViewById(R.id.btn_expr_1);
        Button btnExpression2 = findViewById(R.id.btn_expr_2);
        Button btnExpression3 = findViewById(R.id.btn_expr_3);
        Button btnExpression4 = findViewById(R.id.btn_expr_4);

        btnOpenAccessibility.setOnClickListener(v -> openAccessibilitySettings());

        btnExpression1.setOnClickListener(v -> setPreviewExpression(0));
        btnExpression2.setOnClickListener(v -> setPreviewExpression(1));
        btnExpression3.setOnClickListener(v -> setPreviewExpression(2));
        btnExpression4.setOnClickListener(v -> setPreviewExpression(3));
    }

    private void setupListeners() {
        enableSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> {
            settings.setEnabled(isChecked);
            applyFloatingWindow();
        });

        sizeSeekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                int size = progress + 60; // 60~260 dp
                sizeValue.setText(size + " dp");
                settings.setSize(size);
                if (fromUser) {
                    applyFloatingWindow();
                }
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {
            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
            }
        });

        offsetXSeekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                int offset = progress - 100; // -100 ~ +100 dp
                offsetXValue.setText(offset + " dp");
                settings.setOffsetX(offset);
                if (fromUser) {
                    applyFloatingWindow();
                }
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {
            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
            }
        });

        offsetYSeekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                int offset = progress - 100;
                offsetYValue.setText(offset + " dp");
                settings.setOffsetY(offset);
                if (fromUser) {
                    applyFloatingWindow();
                }
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {
            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
            }
        });

        // 本地测试输入框：打字触发 Q 弹
        testInput.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (s.length() > 0 && enableSwitch.isChecked()) {
                    triggerTestBounce();
                }
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });
    }

    private void triggerTestBounce() {
        FloatingWindowService svc = FloatingWindowServiceHolder.get();
        if (svc != null) {
            svc.triggerBounce();
            svc.updateBubble(testInput.getText().toString());
        }
    }

    private void setPreviewExpression(int index) {
        previewExpression = index;
        String assetName = CharacterLoader.EXPRESSIONS[index];
        android.graphics.Bitmap bmp = characterLoader.load(assetName);
        if (bmp != null && !bmp.isRecycled()) {
            previewImage.setImageBitmap(bmp);
        } else {
            previewImage.setImageResource(R.drawable.ic_launcher_foreground);
        }
        settings.setExpressionIndex(index);
        // 同步悬浮窗表情
        FloatingWindowService svc = FloatingWindowServiceHolder.get();
        if (svc != null) {
            svc.switchExpression(index);
        }
    }

    private void loadState() {
        enableSwitch.setChecked(settings.isEnabled());
        sizeSeekBar.setProgress(settings.getSize() - 60);
        offsetXSeekBar.setProgress(settings.getOffsetX() + 100);
        offsetYSeekBar.setProgress(settings.getOffsetY() + 100);
        previewExpression = settings.getExpressionIndex();
        setPreviewExpression(previewExpression);
    }

    /** 根据开关状态启动/停止悬浮窗 */
    private void applyFloatingWindow() {
        if (enableSwitch.isChecked()) {
            if (!Settings.canDrawOverlays(this)) {
                requestOverlayPermission();
                return;
            }
            KeyboardPetAccessibilityService.startFloatingService(this);
        } else {
            KeyboardPetAccessibilityService.stopFloatingService(this);
        }
    }

    private void requestOverlayPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            Intent intent = new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:" + getPackageName()));
            startActivity(intent);
        }
    }

    private void openAccessibilitySettings() {
        Intent intent = new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS);
        startActivity(intent);
    }

    @Override
    protected void onResume() {
        super.onResume();
        // 返回界面时刷新开关状态
        enableSwitch.setChecked(settings.isEnabled());
    }
}
