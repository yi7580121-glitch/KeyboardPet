package com.keyboardpet.ui;

import android.content.Context;
import android.content.res.AssetManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;

import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

/**
 * 角色图片加载器。
 *
 * 硬性要求：
 * - 原样加载整图，不做任何抠图/去白底/羽化/阈值透明/裁剪/旋转/叠加。
 * - 使用 ARGB_8888 解码，最终 alpha = 1f（完全不透明，整图显示）。
 * - 角色只整图显示；表情只整图切换。
 */
public class CharacterLoader {

    // 4 张表情图片的固定文件名（用户手动上传到 assets，代码原样加载）
    public static final String[] EXPRESSIONS = {
            "expression_1.png",
            "expression_2.png",
            "expression_3.png",
            "expression_4.png"
    };

    private final Map<String, Bitmap> cache = new HashMap<>();

    /**
     * 按文件名从 assets 加载整图 Bitmap。
     * 全程 ARGB_8888，最终 alpha 强制为 1f，不做任何像素处理。
     */
    public Bitmap load(String assetName) {
        if (cache.containsKey(assetName)) {
            return cache.get(assetName);
        }
        Bitmap bmp = decodeRaw(assetName);
        if (bmp != null) {
            cache.put(assetName, bmp);
        }
        return bmp;
    }

    /**
     * 原样解码：ARGB_8888，inScaled=false 保证不缩放，inPreferredConfig 指定位深。
     */
    private Bitmap decodeRaw(String assetName) {
        Context ctx = AppContextHolder.get();
        if (ctx == null) {
            return null;
        }
        AssetManager am = ctx.getAssets();
        InputStream in = null;
        try {
            in = am.open(assetName);
            BitmapFactory.Options opts = new BitmapFactory.Options();
            opts.inPreferredConfig = Bitmap.Config.ARGB_8888;
            opts.inScaled = false;
            opts.inDither = false;
            opts.inPremultiplied = true;
            Bitmap bmp = BitmapFactory.decodeStream(in, null, opts);
            if (bmp != null) {
                // 确保整图完全不透明：alpha = 1f（原样显示，不做透明抠图）
                bmp = bmp.copy(Bitmap.Config.ARGB_8888, false);
                bmp.setHasAlpha(false);
            }
            return bmp;
        } catch (IOException e) {
            return null;
        } finally {
            if (in != null) {
                try {
                    in.close();
                } catch (IOException ignored) {
                }
            }
        }
    }

    /**
     * 释放所有缓存 Bitmap。
     */
    public void clear() {
        for (Bitmap bmp : cache.values()) {
            if (bmp != null && !bmp.isRecycled()) {
                bmp.recycle();
            }
        }
        cache.clear();
    }
}
