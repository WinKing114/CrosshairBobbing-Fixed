# CrosshairBobbing Fixed（准星摇晃修复）

<img src="https://raw.githubusercontent.com/intergrav/devins-badges/0a3449fd26bf1375d2c5c26f096c8f30aa358766/assets/cozy/supported/forge_64h.png" alt="Forge" height="44"> <img src="https://raw.githubusercontent.com/intergrav/devins-badges/0a3449fd26bf1375d2c5c26f096c8f30aa358766/assets/cozy/supported/fabric_64h.png" alt="Fabric" height="44"> <a href="https://www.curseforge.com/minecraft/mc-mods/crosshairbobbing-fixed/files"><img src="https://raw.githubusercontent.com/intergrav/devins-badges/0a3449fd26bf1375d2c5c26f096c8f30aa358766/assets/cozy/available/curseforge_64h.png" alt="Files on CurseForge" height="44"></a>

[English](README.md)

打开视角摇晃，准星会随脚步移动。拉弓时准星压扁，普通近战命中时轻摆，打出暴击时旋转。

## 动画与设置

- 在 Forge 1.20 系列，准星旁的攻击指示器会跟着准星转动。
- 切换快捷栏物品时，准星会轻轻偏移，可调节偏移幅度与时长。
- 蹲下、进食和弩上弦等动画可以在 `config/xbob.json` 中单独开关。

## 安装与版本

放入客户端的 `mods/` 文件夹即可进入原版服务器。安装前移除使用相同模组 ID 的原作。

[通用发布包](https://www.curseforge.com/minecraft/mc-mods/crosshairbobbing-fixed/files)在同一个 JAR 中包含 Forge 和 Fabric 适配，构建目标为 Minecraft 1.16.5、1.17.1、1.19、1.19.3、1.20.1 和 1.20.2。实机记录限于此前的 1.20.1 构建。

本地构建另提供 Fabric/Quilt 分组包和 NeoForge 1.20.1、1.20.2 独立包，均未发布。按[版本表](https://github.com/WinKing114/CrosshairBobbing-Fixed/blob/main/TESTING.md#local-loader-variants)选择一个文件。Quilt 请使用分组包，通用包在 Quilt 上会跳过初始化。

[更新记录](CHANGELOG.md) · [测试范围](https://github.com/WinKing114/CrosshairBobbing-Fixed/blob/main/TESTING.md) · [反馈问题](https://github.com/WinKing114/CrosshairBobbing-Fixed/issues)

<a href="https://www.paypal.com/donate/?business=dubole114%40gmail.com"><img src="https://raw.githubusercontent.com/intergrav/devins-badges/0a3449fd26bf1375d2c5c26f096c8f30aa358766/assets/cozy/donate/paypal-singular_64h.png" alt="Support the project on PayPal" height="44"></a>

本项目是 Krash220 的 Crosshair Bobbing 的非官方分支，采用 GPL-3.0-only 许可证。[原作与修改声明](NOTICE)
