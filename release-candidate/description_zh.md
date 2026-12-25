# CrosshairBobbing Fixed（准星摇晃修复）

镜头与手臂一直在动，现在准星也会跟着动；下方的快捷栏与血条依然稳在原处。

| **挥击与暴击** | **步伐与潜行** | **拉弓与切格** |
| :---: | :---: | :---: |
| <img src="https://raw.githubusercontent.com/WinKing114/CrosshairBobbing-Fixed/main/docs/screenshots/crops/melee_swing_reticle.png" alt="近战挥击准星与跟随转动的攻击指示器" width="240"> | <img src="https://raw.githubusercontent.com/WinKing114/CrosshairBobbing-Fixed/main/docs/screenshots/crops/sneak_tilt_reticle.png" alt="潜行时的准星倾斜" width="240"> | <img src="https://raw.githubusercontent.com/WinKing114/CrosshairBobbing-Fixed/main/docs/screenshots/crops/bow_draw_reticle.png" alt="拉弓时的准星压扁展宽" width="240"> |
| 普通命中轻摆回正，下落暴击旋转；Forge 1.20 攻击指示器随准星转动。 | 跟随视角摇晃与受伤倾斜，潜行时准星自然侧倾。 | 拉弓时压扁展宽，切换快捷栏给出短促可控的轻移。 |

打开原版视角摇晃即可随步伐、受伤倾斜、传送门扭曲以及可选的 CameraOverhaul 运动；拉弓、潜行、吃东西、弩上弦与三叉戟激流各有克制反馈，切换快捷栏的偏移幅度、距离与时长都可在 `config/xbob.json` 微调。

普通近战轻摆迅速回正，下落暴击保留旋转；在 Forge 1.20 系列中攻击指示器与准星同步偏转，其余 HUD 保持不动。8 项动画均可随时在游戏内配置界面（Forge 配置页 / Fabric Mod Menu）或 `config/xbob.json` 单独关闭。

### 游戏内开关

<img src="https://raw.githubusercontent.com/WinKing114/CrosshairBobbing-Fixed/main/docs/screenshots/crops/config_toggles.png" alt="包含 8 项独立动画开关的游戏内配置界面" width="560">

## 安装与选包

纯客户端模组，可直接进入原版服务器。在客户端 `mods/` 文件夹放入一个 JAR，并先移除同为 `xbob` 模组 ID 的原作 Crosshair Bobbing。

| 加载器 | 选用文件 | Minecraft 范围 |
| --- | --- | --- |
| Forge / Fabric | [通用包](https://www.curseforge.com/minecraft/mc-mods/crosshairbobbing-fixed/files) | Minecraft 1.16.2–1.20.2（不支持 Forge 1.17） |
| Quilt | 独立 Fabric / Quilt 分组包 | 按对应 Minecraft 版本家族选用 |
| NeoForge | 独立 NeoForge 包 | Minecraft 1.20.1 或 1.20.2 |

实机验证覆盖 Minecraft 1.20.1，其余版本已完成构建校验。

---

<img src="https://raw.githubusercontent.com/intergrav/devins-badges/0a3449fd26bf1375d2c5c26f096c8f30aa358766/assets/cozy/supported/forge_64h.png" alt="Forge" height="44"> <img src="https://raw.githubusercontent.com/intergrav/devins-badges/0a3449fd26bf1375d2c5c26f096c8f30aa358766/assets/cozy/supported/fabric_64h.png" alt="Fabric" height="44"> <a href="https://www.curseforge.com/minecraft/mc-mods/crosshairbobbing-fixed/files"><img src="https://raw.githubusercontent.com/intergrav/devins-badges/0a3449fd26bf1375d2c5c26f096c8f30aa358766/assets/cozy/available/curseforge_64h.png" alt="Files on CurseForge" height="44"></a> <a href="https://www.paypal.com/donate/?business=dubole114%40gmail.com"><img src="https://raw.githubusercontent.com/intergrav/devins-badges/0a3449fd26bf1375d2c5c26f096c8f30aa358766/assets/cozy/donate/paypal-singular_64h.png" alt="Support the project on PayPal" height="44"></a>

<a href="https://github.com/WinKing114/CrosshairBobbing-Fixed">源码仓库</a> · <a href="https://github.com/WinKing114/CrosshairBobbing-Fixed/issues">反馈问题</a>

本项目是 <a href="https://github.com/Krash220/CrosshairBobbingMod">Krash220 的 Crosshair Bobbing</a> 的非官方分支，采用 GPL-3.0-only 许可证。
