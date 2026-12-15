请将 4 张干净的透明背景 PNG 图片上传到本目录（app/src/main/assets/），并按以下文件名命名：

1. expression_1.png  —— 表情1（默认表情）
2. expression_2.png  —— 表情2
3. expression_3.png  —— 表情3
4. expression_4.png  —— 表情4

注意事项：
- 必须是透明背景的 PNG（带 alpha 通道）。
- 代码会原样 ARGB_8888 加载整图，最终 alpha=1f（整图完全不透明显示）。
- 不做任何抠图、去白底、羽化、阈值透明、裁剪、旋转、叠加处理。
- 上传完成后重新构建 APK 即可。
