# CrosshairBobbing Fixed（准星摇晃修复）

<img src="https://raw.githubusercontent.com/intergrav/devins-badges/0a3449fd26bf1375d2c5c26f096c8f30aa358766/assets/cozy/supported/forge_64h.png" alt="Forge" height="44"> <img src="https://raw.githubusercontent.com/intergrav/devins-badges/0a3449fd26bf1375d2c5c26f096c8f30aa358766/assets/cozy/supported/fabric_64h.png" alt="Fabric" height="44"> <a href="https://www.curseforge.com/minecraft/mc-mods/crosshairbobbing-fixed/files"><img src="https://raw.githubusercontent.com/intergrav/devins-badges/0a3449fd26bf1375d2c5c26f096c8f30aa358766/assets/cozy/available/curseforge_64h.png" alt="Files on CurseForge" height="44"></a>

[English](README.md)

打开视角摇晃，你的准星会随脚步移动。拉弓时准星压扁，普通近战命中时轻摆，打出暴击时旋转。

## 动画与设置

- 在 Forge 1.20 系列，准星旁的攻击指示器会跟着准星转动。
- 切换快捷栏物品时，准星会轻轻偏移，你可以在 `config/xbob.json` 中调节偏移幅度、距离与时长。
- 蹲下、进食和弩上弦等动画可以在 `config/xbob.json` 中单独开关。

## 实机截图

| 近战挥击与攻击指示器 | 潜行倾斜 |
| --- | --- |
| ![Forge 1.20.1 近战挥击与攻击指示器](docs/screenshots/01_forge_1201_melee_swing_and_attack_indicator.png) | ![Forge 1.20.1 潜行倾斜](docs/screenshots/02_forge_1201_sneak_tilt_meadow.png) |

| 拉弓压扁 | 游戏内配置界面 |
| --- | --- |
| ![Forge 1.20.1 拉弓压扁](docs/screenshots/03_forge_1201_bow_draw_flatten.png) | ![Forge 1.20.1 配置界面](docs/screenshots/04_forge_1201_config_screen.png) |

## 安装与版本

只需在客户端的 `mods/` 文件夹放入一个 JAR 即可进入原版服务器。安装前先移除使用相同模组 ID 的原作。

[通用发布包](https://www.curseforge.com/minecraft/mc-mods/crosshairbobbing-fixed/files)在同一个 JAR 中包含 Forge 和 Fabric 适配，构建目标为 Minecraft 1.16.5、1.17.1、1.19、1.19.3、1.20.1 和 1.20.2（不支持 Forge 1.17）。实机记录集中在 Minecraft 1.20.1。

如需单版本独立包，请按[加载器与版本表](TESTING.md#local-loader-variants)选择一个文件：Quilt 请使用对应的 Fabric/Quilt 独立分组包（通用包在 Quilt 上会自动跳过初始化），NeoForge 提供 1.20.1 与 1.20.2 两个独立包。

[更新记录](CHANGELOG.md) · [测试范围](TESTING.md) · [反馈问题](https://github.com/WinKing114/CrosshairBobbing-Fixed/issues)

<a href="https://www.paypal.com/donate/?business=dubole114%40gmail.com"><img src="https://raw.githubusercontent.com/intergrav/devins-badges/0a3449fd26bf1375d2c5c26f096c8f30aa358766/assets/cozy/donate/paypal-singular_64h.png" alt="Support the project on PayPal" height="44"></a>

本项目是 Krash220 的 Crosshair Bobbing 的非官方分支，采用 GPL-3.0-only 许可证。[原作与修改声明](NOTICE)
