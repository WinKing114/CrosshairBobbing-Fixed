# CrosshairBobbing Fixed（准星摇晃修复）

<img src="https://raw.githubusercontent.com/intergrav/devins-badges/0a3449fd26bf1375d2c5c26f096c8f30aa358766/assets/cozy/supported/forge_64h.png" alt="Forge" height="44"> <img src="https://raw.githubusercontent.com/intergrav/devins-badges/0a3449fd26bf1375d2c5c26f096c8f30aa358766/assets/cozy/supported/fabric_64h.png" alt="Fabric" height="44"> <a href="https://www.curseforge.com/minecraft/mc-mods/crosshairbobbing-fixed/files"><img src="https://raw.githubusercontent.com/intergrav/devins-badges/0a3449fd26bf1375d2c5c26f096c8f30aa358766/assets/cozy/available/curseforge_64h.png" alt="Files on CurseForge" height="44"></a>

打开视角摇晃，你的准星会随脚步移动。拉弓时准星压扁，普通近战命中时轻摆，打出暴击时旋转。

## 功能特点

- **视角与移动**：跟随原版视角摇晃、受伤倾斜、传送门扭曲，并可选联动 CameraOverhaul。
- **战斗反馈**：普通近战命中后迅速回正，下落暴击保留旋转。在 Forge 1.20 系列中，准星旁的原版攻击指示器会跟随准星转动，而血条、快捷栏和第三方 HUD 保持原位。
- **切换物品**：切换快捷栏物品时，准星会给出短暂、可控的轻移，你可以在 `config/xbob.json` 中调节幅度、距离与时长。
- **独立开关**：视角摇晃、潜行、切换物品、拉弓瞄准、三叉戟激流、弩上弦、进食与攻击动画都可以在 `config/xbob.json` 或游戏内配置界面（Forge 配置页 / Fabric Mod Menu）单独开关。

## 安装与兼容

只需在客户端的 `mods/` 文件夹放入一个 JAR 即可进入原版服务器。由于沿用 `xbob` 模组 ID，安装前请先移除原作 Crosshair Bobbing。

- **通用包（Forge / Fabric）**：面向 Minecraft 1.16.2–1.20.2（编译目标涵盖 1.16.5、1.17.1、1.19、1.19.3、1.20.1 和 1.20.2；不支持 Forge 1.17）。
- **独立 Fabric / Quilt 分组包**：如果你使用 Quilt，请改用对应版本的独立分组包（通用包在 Quilt 上会自动跳过初始化）；Fabric 玩家也可以按需选用单版本分组包。
- **独立 NeoForge 包**：提供 Minecraft 1.20.1 与 1.20.2 两个独立包。
- **Java 要求**：1.16.2–1.16.5 需 Java 8+，1.17–1.18 需 Java 16+，1.19–1.20.2 需 Java 17+。

实机验证集中在 Minecraft 1.20.1，其余版本已完成构建与自动校验。

## 链接与许可

<a href="https://github.com/WinKing114/CrosshairBobbing-Fixed">源码仓库</a> · <a href="https://github.com/WinKing114/CrosshairBobbing-Fixed/issues">反馈问题</a>

<a href="https://www.paypal.com/donate/?business=dubole114%40gmail.com"><img src="https://raw.githubusercontent.com/intergrav/devins-badges/0a3449fd26bf1375d2c5c26f096c8f30aa358766/assets/cozy/donate/paypal-singular_64h.png" alt="Support the project on PayPal" height="44"></a>

本项目是 <a href="https://github.com/Krash220/CrosshairBobbingMod">Krash220 的 Crosshair Bobbing</a> 的非官方修复分支，采用 GPL-3.0-only 许可证。
