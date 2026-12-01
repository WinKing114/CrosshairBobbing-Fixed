# CrosshairBobbing Fixed（准星摇晃修复）

<img alt="Minecraft 1.16.2-1.20.2" src="https://img.shields.io/badge/Minecraft-1.16.2--1.20.2-5b9c51?style=flat"> <img alt="Forge + Fabric" src="https://img.shields.io/badge/Loader-Forge_%2B_Fabric-5b9c51?style=flat"> <a href="https://github.com/WinKing114/CrosshairBobbing-Fixed"><img alt="GitHub Source" src="https://img.shields.io/badge/GitHub-Source-5b9c51?style=flat"></a> <a href="https://www.curseforge.com/minecraft/mc-mods/crosshairbobbing-fixed/files"><img alt="CurseForge" src="https://img.shields.io/badge/CurseForge-Download-5b9c51?style=flat"></a>

[English](README.md)

打开视角摇晃后，世界在动，准星却钉在屏幕正中，你瞄准的那个点会从准星上滑开。这个模组让准星跟着镜头移动，始终压在你瞄准的方块或生物上，并保留原作的挥砍、旋转与倾斜动画。它是Krash220所著Crosshair Bobbing的非官方分支：这个分支修掉了加载器崩溃、错位的攻击指示器和TaCZ冲突，以CrosshairBobbing Fixed的名义发布。

- **视角摇晃**：开启视角摇晃后，准星跟着镜头移动，不再固定在屏幕中心。
- **视场角**：偏移每帧从相机矩阵重算，改变FOV或疾跑都不会让准星偏离目标。
- **潜行**：蹲下时准星随之倾斜。
- **物品动画**：切换快捷栏槽位时准星平移，弩上弦时旋转，进食时倾斜。
- **瞄准**：拉弓或举三叉戟时准星横向拉宽、纵向压扁，松手后恢复。
- **三叉戟**：三叉戟的旋转攻击会让准星跟着转。
- **攻击**：每次命中时准星挥砍，暴击时额外旋转。
- **攻击指示器**：指示器跟着准星一起旋转和缩放，不再留在原地。
- **TaCZ**：变换在TaCZ自己的准星图层内执行；TaCZ更新改动这些内部实现时，这部分会写一条日志后自动关闭，而不是崩溃。
- **配置**：`config/xbob.json`每个动画一个开关（`bob`、`sneak`、`item`、`aim`、`spear`、`xbow`、`eat`、`atk`），默认全部开启。
- **客户端模组**：只有客户端需要这个JAR，原版玩家可以照常进入同一服务器。

## 安装

把JAR放进`mods`文件夹，并删除使用同一mod ID的原版Crosshair Bobbing。模组支持Minecraft 1.16.2–1.20.2上的Forge与Fabric，服务端不需要安装。在Quilt上它会加载但保持不生效，并把原因写进日志；超出这个范围的Minecraft版本会被明确拒绝，而不是加载错误的实现。本分支沿用上游的GPL-3.0-only许可证，见[NOTICE](NOTICE)。

[CurseForge下载](https://www.curseforge.com/minecraft/mc-mods/crosshairbobbing-fixed/files) · [更新记录](CHANGELOG.md) · [反馈问题](https://github.com/WinKing114/CrosshairBobbing-Fixed/issues)

<a href="https://www.paypal.com/cgi-bin/webscr?cmd=_donations&amp;business=dubole114@gmail.com"><img alt="Donate via PayPal" src="https://img.shields.io/badge/PayPal-Donate-5b9c51?style=flat"></a>
