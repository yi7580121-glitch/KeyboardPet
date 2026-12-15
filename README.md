# KeyboardPet - 键盘宠物

极简稳定的 Android 键盘悬浮挂件项目。在键盘顶部右侧显示一个 Q 版角色宠物，跟随打字做 Q 弹动画。

## 功能特性

- **整图显示角色**：角色图片原样加载，不做任何抠图/去白底/裁剪/旋转处理
- **表情整图切换**：4 个表情图片整张切换，不拆零件
- **打字 Q 弹**：输入时角色整张图轻微 scaleX/scaleY 弹性动画
- **讯飞 9 键**：悬浮窗内嵌 9 键数字键盘
- **气泡显示输入文本**：实时显示当前输入内容
- **无障碍悬浮窗**：贴在键盘顶部右侧，不拦截触摸
- **设置界面**：开关、大小/偏移滑块、表情选择、本地测试输入框

## 图片要求

请将 4 张**干净的透明背景 PNG** 上传到 `app/src/main/assets/`，文件名固定为：

| 文件名 | 说明 |
|--------|------|
| `expression_1.png` | 表情 1（默认） |
| `expression_2.png` | 表情 2 |
| `expression_3.png` | 表情 3 |
| `expression_4.png` | 表情 4 |

**硬性约束**：
- 必须是透明背景 PNG（带 alpha 通道）
- 代码以 `ARGB_8888` 原样加载整图，最终 `alpha=1f`
- **不做**任何图片处理脚本：抠图、去白底、羽化、阈值透明、JPEG 转换、裁剪、旋转、叠加

## 构建

```bash
# 环境要求：JDK 17、Android SDK (build-tools 34 / platform 34)、Gradle 8.7
./gradlew assembleDebug
```

产物：`app/build/outputs/apk/debug/app-debug.apk`

## 使用

1. 安装 APK
2. 打开应用，授予「悬浮窗」权限
3. 开启「无障碍服务」（用于监听键盘弹出与输入文本）
4. 打开任意输入框，宠物会出现在键盘顶部右侧
5. 在设置中调整大小、偏移、表情

## 权限

- `SYSTEM_ALERT_WINDOW`：悬浮窗显示
- 无障碍服务：监听键盘弹出与输入文本（仅观察，不改写事件）

## 技术要点

- 悬浮窗 `FLAG_NOT_FOCUSABLE` + `FLAG_NOT_TOUCH_MODAL`：不拦截触摸
- 图片加载：`BitmapFactory.Options` 指定 `ARGB_8888` + `inScaled=false`，`setHasAlpha(false)` 保证整图不透明显示
- 动画：仅整图 `ValueAnimator` scaleX/scaleY，无拆零件动画
