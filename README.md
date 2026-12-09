# TorosamyEssential

面向 Paper 服务端的综合基础插件，内置 Vault 经济、家与传送系统、物品/背包管理以及大量管理指令。

## 功能特性

- 内置 Vault 经济实现：余额查询、玩家转账、管理员增减、积分排行榜，可配置货币符号与余额上下限
- 家系统：可设置多个家，数量上限由默认值、最大值与 `essentials.home.amount.<数量>` 权限共同决定
- 传送系统：`spawn`、`warp`、`tpa`/`tpahere` 请求（自动过期、屏蔽、静默、自动接受）、`/back` 返回，带传送冷却与落点校验
- 玩家数据持久化：余额、家、上次登录/退出时间、登录 IP、各类开关，保存到 `userdata/<玩家名>.yml`
- 物品与容器：`give`/`clear`/`hgive`/`hclear`/`hdrop`、末影箱、他人背包、垃圾桶、工作台/铁砧/制图台等原版界面
- 快捷管理：游戏模式、飞行、治疗/喂食、药水效果、附魔、隐身、清理掉落物、固定上线点与复活点
- 娱乐与整蛊指令：`superjump`、`vector`、`nuke`、`lightning`、`burnher`、`louis`、`mamba`、`suicidebomb` 及各类发射物指令
- 其他：`/say`、`/list`、`/seen`、`/seen-ip`、`/kickall`、主城保护半径、潜影盒快速打开、物品收购

## 环境要求

| 项目 | 要求 |
| --- | --- |
| 服务端 | Paper（使用 `paper-api`，`plugin.yml` 中 `api-version` 为 1.13） |
| 前置插件 | TorosamyCore（必需）、Vault（必需，经济服务通过 Vault 注册） |
| Java | 25（父 POM `maven.compiler.release` 设置） |

## 安装

1. 将 `TorosamyCore`、`Vault` 与本插件 `TorosamyEssential.jar` 放入服务端 `plugins/` 目录。
2. 启动服务器，插件会在 `plugins/TorosamyEssential/` 下生成 `config.yml`、`lang.yml`、`warps.yml`、`worth.yml`。
3. 按需修改配置；`worth.yml` 默认所有材质价格为 `0.0`，需要自行填写收购价。
4. 使用 `/setspawn`、`/setwarp <名称>` 设置主城与传送点，之后可用 `/ess reload` 重载配置。

## 指令

| 指令 | 说明 | 所需权限 |
| --- | --- | --- |
| `/baltop [页码]` | 查看积分排行榜，每页 8 条 | `essentials.economy.baltop` |
| `/bal [玩家]` | 查看自己或指定玩家的余额 | `essentials.economy.bal`；查看他人需 `essentials.economy.bal.other` |
| `/eco set <玩家> <数量>` | 设置玩家余额 | `essentials.economy.set` |
| `/eco give <玩家> <数量> [是否提示] [是否输出]` | 给予玩家余额 | `essentials.economy.give` |
| `/eco take <玩家> <数量> [是否提示] [是否输出]` | 扣除玩家余额 | `essentials.economy.take` |
| `/pay <玩家> <数量>` | 向在线玩家转账 | `essentials.economy.pay` |
| `/ess reload` | 重载配置、传送点、收购价与玩家数据 | `essentials.reload` |
| `/say <消息>` | 按 `config.yml` 的 `say` 格式向全服与后台广播 | `essentials.say` |
| `/list` | 查看历史最高在线、当前在线人数与名单 | `essentials.list` |
| `/seen <玩家>` | 查看玩家上次登录/退出时间与登录过的 IP | `essentials.seen` |
| `/seen-ip <IP>` | 查询使用过该 IP 的玩家 | `essentials.seen` |
| `/clean-drops` | 立即清理所有世界中的掉落物 | `essentials.clean` |
| `/kickall` | 踢出所有在线玩家（控制台执行时踢出全部） | `essentials.kickall` |
| `/v`、`/invisible` | 切换隐身，并对其他在线玩家隐藏/显示自己 | `essentials.invisible` |
| `/home [家名]` | 传送到默认或指定家 | `essentials.home` |
| `/sethome [家名]` | 将当前位置设为默认或指定家 | `essentials.sethome` |
| `/delhome [家名]` | 删除默认或指定家 | `essentials.delhome` |
| `/homes` | 列出自己拥有的家 | `essentials.homes` |
| `/setwarp <名称>` | 设置传送点 | `essentials.setwarp` |
| `/delwarp <名称>` | 删除传送点 | `essentials.delwarp` |
| `/warps` | 列出所有传送点 | `essentials.warps` |
| `/warp <名称>` | 传送到指定传送点 | `essentials.warp` |
| `/setspawn` | 将当前位置设为主城点 | `essentials.setspawn` |
| `/spawn` | 传送到主城点 | `essentials.spawn` |
| `/tpa <玩家>` | 请求传送到对方位置 | `essentials.tpa` |
| `/tpahere <玩家>` | 请求对方传送到自己位置 | `essentials.tpahere` |
| `/tpaccept` | 接受收到的传送请求 | `essentials.tpaccept` |
| `/tpdeny` | 拒绝收到的传送请求 | `essentials.tpdeny` |
| `/tpacancel <玩家>` | 取消自己发出的传送请求 | `essentials.tpacancel` |
| `/tpignore <玩家>` | 屏蔽或取消屏蔽某玩家的传送请求 | `essentials.tpignore` |
| `/tptoggle` | 切换是否接收传送请求 | `essentials.tptoggle` |
| `/tpauto` | 切换自动同意传送请求 | `essentials.tpauto` |
| `/tphere <玩家>` | 强制将玩家传送到自己位置 | `essentials.tphere` |
| `/back` | 传送回上一次传送前的位置 | `essentials.back` |
| `/chrono-stasis <玩家> <tick> <秒>` | 定身目标玩家指定秒数 | `essentials.chrono.stasis` |
| `/space-exchange <玩家> <目标>` | 交换两名玩家的位置 | `essentials.space.exchange` |
| `/blink <玩家> <距离>` | 让玩家朝视线方向闪现，遇方块停止 | `essentials.blink` |
| `/repair`、`/repair hand` | 修复手中物品，可配置消耗余额 | `essentials.repair` |
| `/repair all` | 修复背包内所有可修复物品 | `essentials.repair` |
| `/ec [玩家]` | 打开自己或指定玩家的末影箱 | `essentials.enderchest`；指定他人需 `essentials.enderchest.other` |
| `/inv <玩家>` | 打开指定玩家的背包 | `essentials.inventory.other` |
| `/trash` | 打开一个 54 格临时垃圾桶 | `essentials.trash` |
| `/wb [玩家]` | 打开工作台 | `essentials.workbench`；指定他人需 `essentials.workbench.other` |
| `/anvil [玩家]` | 打开铁砧 | `essentials.anvil`；指定他人需 `essentials.anvil.other` |
| `/cartographytable [玩家]` | 打开制图台 | `essentials.cartographytable`；指定他人需 `essentials.cartographytable.other` |
| `/grindstone [玩家]` | 打开砂轮 | `essentials.grindstone`；指定他人需 `essentials.grindstone.other` |
| `/loom [玩家]` | 打开织布机 | `essentials.loom`；指定他人需 `essentials.loom.other` |
| `/smithingtable [玩家]` | 打开锻造台 | `essentials.smithingtable`；指定他人需 `essentials.smithingtable.other` |
| `/stonecutter [玩家]` | 打开切石机 | `essentials.stonecutter`；指定他人需 `essentials.stonecutter.other` |
| `/give <玩家> <物品> [数量] [是否提示]` | 给予原版物品，背包满时按配置掉落 | `essentials.give` |
| `/clear [玩家]` | 清空自己或指定玩家背包 | `essentials.clear` |
| `/clear <玩家> <物品> <数量>` | 从背包移除指定数量物品 | `essentials.clear` |
| `/hgive <数量> <玩家> [是否提示]` | 复制手中物品给玩家 | `essentials.hgive` |
| `/hdrop <玩家> [数量]` | 丢弃目标玩家手中的指定数量物品 | `essentials.hdrop` |
| `/hclear <玩家> [数量]` | 消耗目标玩家手中的指定数量物品 | `essentials.hclear` |
| `/spawner <玩家> <实体> [数量] [是否提示]` | 给予带指定实体的刷怪笼 | `essentials.spawner` |
| `/spawn-drops <物品> <玩家> [数量]` | 在玩家位置自然生成掉落物 | `essentials.spawm-drops` |
| `/sell hand` | 出售手中 TorosamyCore 自定义物品 | `essentials.sell` |
| `/sell all` | 出售背包内所有同材质自定义物品 | `essentials.all` |
| `/gm <survival\|creative\|adventure\|spectator\|0\|1\|2\|3> [玩家]` | 切换自己或他人的游戏模式，别名 `/gamemode` | `essentials.gamemode.survival` 等；对他人为 `.others` |
| `/effect give <玩家> <类型> [秒] [等级] [环境] [粒子] [图标] [是否提示]` | 给予药水效果，秒数小于 1 时为永久 | `essentials.effect.give` |
| `/effect clear <玩家> [类型] [是否提示]` | 清除指定或全部药水效果 | `essentials.effect.clear` |
| `/enchant give <玩家> <类型> [等级] [是否提示] [允许自定义物品]` | 给手上物品添加附魔 | `essentials.enchant.give` |
| `/enchant clear <玩家> [类型] [是否提示] [允许自定义物品]` | 清除手上物品的附魔 | `essentials.enchant.clear` |
| `/heal [玩家]` | 恢复生命、饥饿度并清除药水效果 | `essentials.heal`；指定他人需 `essentials.heal.other` |
| `/feed [玩家] [饱食度] [饱和度]` | 恢复饥饿度 | `essentials.feed`；指定他人需 `essentials.feed.other` |
| `/add-feed <玩家> [饱食度] [饱和度]` | 增加玩家饥饿度 | `essentials.feed.add` |
| `/fly [玩家] [on\|off] [是否提示]` | 切换自己或他人的飞行 | `essentials.fly`；指定他人需 `essentials.fly.other` |
| `/suicide` | 自杀，可配置消耗余额与死亡提示 | `essentials.suicide` |
| `/armor get <玩家>` | 取走并保存玩家身上装备 | `essentials.armor` |
| `/armor open <玩家>` | 打开已保存的玩家装备栏 | `essentials.armor` |
| `/armor remove <玩家>` | 删除已保存的玩家装备栏 | `essentials.armor` |
| `/equip <玩家> [HEAD\|CHEST\|LEGS\|FEET]` | 将手中物品与指定装备槽交换 | `essentials.equip` |
| `/hat` | 将手中物品戴在头上 | `essentials.hat` |
| `/burn <玩家> <秒>` | 点燃目标玩家指定秒数 | `essentials.burn` |
| `/lightning [玩家]` | 在自己或目标玩家位置召唤闪电 | `essentials.lightning` |
| `/nuke [玩家]` | 在目标玩家周围引爆 25 个 TNT | `essentials.nuke` |
| `/explosion <玩家> [威力] [火焰] [破坏方块] [粒子]` | 在目标位置生成爆炸 | `essentials.explosion` |
| `/superjump <水平速度> <垂直速度> [玩家]` | 给玩家一个朝视线方向的大跳 | `essentials.superjump` |
| `/vector <x> <y> <z> [玩家]` | 直接设置玩家速度 | `essentials.vector` |
| `/windcharge <玩家>` | 让玩家发射风弹 | `essentials.windcharge` |
| `/fireball <玩家>` | 让玩家发射火球 | `essentials.fireball` |
| `/arrow <玩家>` | 让玩家发射箭矢 | `essentials.arrow` |
| `/spit <玩家>` | 让玩家发射羊驼口水 | `essentials.spit` |
| `/tntcannon <玩家>` | 让玩家发射点燃的 TNT | `essentials.tntcannon` |
| `/throwegg <玩家>` | 让玩家投掷鸡蛋 | `essentials.throwegg` |
| `/throwpearl <玩家>` | 让玩家投掷末影珍珠 | `essentials.throwpearl` |
| `/snowball <玩家>` | 让玩家投掷雪球 | `essentials.snowball` |
| `/drop-soap <丢出者> <目标> [距离]` | 将目标传送到丢出者身后 | `essentials.drop-soap` |
| `/burnher` | 在脚下生成一只燃烧的女巫 | `essentials.burnher` |
| `/louis` | 掉落自己的头颅并死亡，可配置消耗余额 | `essentials.louis` |
| `/mamba` | 将自己踢出服务器并广播 | `essentials.mamba` |
| `/suicidebomb`、`/kamikaze` | 自爆并炸死周围实体 | `essentials.suicidebomb` |
| `/tplogin toggle` | 切换是否使用固定上线位置 | `essentials.tplogin` |
| `/respawn point toggle` | 切换是否使用固定复活位置 | `essentials.respawn.point` |

## 权限

插件未在 `plugin.yml` 中声明权限节点，除标注为「由配置项定义」的节点外，默认值均为「未声明」，请通过服务端权限插件或 OP 分配。

| 权限节点 | 说明 | 默认 |
| --- | --- | --- |
| `essentials.economy.baltop` | 查看积分排行榜 | 未声明 |
| `essentials.economy.bal` | 查看自己的余额 | 未声明 |
| `essentials.economy.bal.other` | 查看他人余额 | 未声明 |
| `essentials.economy.set` | 设置玩家余额 | 未声明 |
| `essentials.economy.give` | 给予玩家余额 | 未声明 |
| `essentials.economy.take` | 扣除玩家余额 | 未声明 |
| `essentials.economy.pay` | 使用 `/pay` 转账 | 未声明 |
| `essentials.reload` | 重载插件 | 未声明 |
| `essentials.say` | 使用 `/say` | 未声明 |
| `essentials.clean` | 手动清理掉落物 | 未声明 |
| `essentials.seen` | 查看玩家信息与 IP 记录 | 未声明 |
| `essentials.list` | 查看在线名单 | 未声明 |
| `essentials.kickall` | 踢出所有玩家 | 未声明 |
| `essentials.invisible` | 切换隐身 | 未声明 |
| `essentials.home` | 传送到家 | 未声明 |
| `essentials.sethome` | 设置家 | 未声明 |
| `essentials.delhome` | 删除家 | 未声明 |
| `essentials.homes` | 列出自己的家 | 未声明 |
| `essentials.setwarp` | 设置传送点 | 未声明 |
| `essentials.delwarp` | 删除传送点 | 未声明 |
| `essentials.warps` | 列出传送点 | 未声明 |
| `essentials.warp` | 使用传送点 | 未声明 |
| `essentials.setspawn` | 设置主城点 | 未声明 |
| `essentials.spawn` | 传送到主城点 | 未声明 |
| `essentials.tpa` | 发起 `/tpa` 请求 | 未声明 |
| `essentials.tpahere` | 发起 `/tpahere` 请求 | 未声明 |
| `essentials.tpacancel` | 取消传送请求 | 未声明 |
| `essentials.tpaccept` | 接受传送请求 | 未声明 |
| `essentials.tpdeny` | 拒绝传送请求 | 未声明 |
| `essentials.tpignore` | 屏蔽玩家传送请求 | 未声明 |
| `essentials.tptoggle` | 切换接收传送请求 | 未声明 |
| `essentials.tpauto` | 切换自动接受传送请求 | 未声明 |
| `essentials.tphere` | 强制拉人 | 未声明 |
| `essentials.back` | 返回上一位置 | 未声明 |
| `essentials.chrono.stasis` | 定身玩家 | 未声明 |
| `essentials.space.exchange` | 交换玩家位置 | 未声明 |
| `essentials.blink` | 让玩家闪现 | 未声明 |
| `essentials.repair` | 修复物品 | 未声明 |
| `essentials.enderchest` | 打开自己的末影箱 | 未声明 |
| `essentials.enderchest.other` | 打开他人末影箱 | 未声明 |
| `essentials.inventory.other` | 打开他人背包 | 未声明 |
| `essentials.trash` | 打开垃圾桶 | 未声明 |
| `essentials.workbench` | 打开工作台 | 未声明 |
| `essentials.workbench.other` | 为他人打开工作台 | 未声明 |
| `essentials.anvil` | 打开铁砧 | 未声明 |
| `essentials.anvil.other` | 为他人打开铁砧 | 未声明 |
| `essentials.cartographytable` | 打开制图台 | 未声明 |
| `essentials.cartographytable.other` | 为他人打开制图台 | 未声明 |
| `essentials.grindstone` | 打开砂轮 | 未声明 |
| `essentials.grindstone.other` | 为他人打开砂轮 | 未声明 |
| `essentials.loom` | 打开织布机 | 未声明 |
| `essentials.loom.other` | 为他人打开织布机 | 未声明 |
| `essentials.smithingtable` | 打开锻造台 | 未声明 |
| `essentials.smithingtable.other` | 为他人打开锻造台 | 未声明 |
| `essentials.stonecutter` | 打开切石机 | 未声明 |
| `essentials.stonecutter.other` | 为他人打开切石机 | 未声明 |
| `essentials.give` | 给予原版物品 | 未声明 |
| `essentials.clear` | 清空或移除背包物品 | 未声明 |
| `essentials.hgive` | 复制手中物品给玩家 | 未声明 |
| `essentials.hdrop` | 丢弃他人物品 | 未声明 |
| `essentials.hclear` | 消耗他人物品 | 未声明 |
| `essentials.spawner` | 给予刷怪笼 | 未声明 |
| `essentials.spawner.<实体名>` | 放置对应实体的刷怪笼（实体名小写） | 未声明 |
| `essentials.spawm-drops` | 在玩家位置生成掉落物 | 未声明 |
| `essentials.sell` | 出售手中物品 | 未声明 |
| `essentials.all` | 出售背包内同类物品 | 未声明 |
| `essentials.gamemode.survival` | 切换自己为生存模式 | 未声明 |
| `essentials.gamemode.survival.others` | 切换他人为生存模式 | 未声明 |
| `essentials.gamemode.creative` | 切换自己为创造模式 | 未声明 |
| `essentials.gamemode.creative.others` | 切换他人为创造模式 | 未声明 |
| `essentials.gamemode.adventure` | 切换自己为冒险模式 | 未声明 |
| `essentials.gamemode.adventure.others` | 切换他人为冒险模式 | 未声明 |
| `essentials.gamemode.spectator` | 切换自己为旁观模式 | 未声明 |
| `essentials.gamemode.spectator.others` | 切换他人为旁观模式 | 未声明 |
| `essentials.effect.give` | 给予药水效果 | 未声明 |
| `essentials.effect.clear` | 清除药水效果 | 未声明 |
| `essentials.enchant.give` | 添加附魔 | 未声明 |
| `essentials.enchant.clear` | 清除附魔 | 未声明 |
| `essentials.heal` | 治疗自己 | 未声明 |
| `essentials.heal.other` | 治疗他人 | 未声明 |
| `essentials.feed` | 恢复自己的饥饿度 | 未声明 |
| `essentials.feed.other` | 恢复他人饥饿度 | 未声明 |
| `essentials.feed.add` | 增加玩家饥饿度 | 未声明 |
| `essentials.fly` | 切换自己的飞行 | 未声明 |
| `essentials.fly.other` | 切换他人飞行 | 未声明 |
| `essentials.suicide` | 使用 `/suicide` | 未声明 |
| `essentials.armor` | 管理玩家装备栏 | 未声明 |
| `essentials.equip` | 为玩家穿戴手持物品 | 未声明 |
| `essentials.hat` | 将物品戴在头上 | 未声明 |
| `essentials.burn` | 点燃玩家 | 未声明 |
| `essentials.lightning` | 召唤闪电 | 未声明 |
| `essentials.nuke` | 核爆 | 未声明 |
| `essentials.explosion` | 制造爆炸 | 未声明 |
| `essentials.superjump` | 大跳 | 未声明 |
| `essentials.vector` | 设置玩家速度 | 未声明 |
| `essentials.windcharge` | 发射风弹 | 未声明 |
| `essentials.fireball` | 发射火球 | 未声明 |
| `essentials.arrow` | 发射箭矢 | 未声明 |
| `essentials.spit` | 发射羊驼口水 | 未声明 |
| `essentials.tntcannon` | 发射 TNT | 未声明 |
| `essentials.throwegg` | 投掷鸡蛋 | 未声明 |
| `essentials.throwpearl` | 投掷末影珍珠 | 未声明 |
| `essentials.snowball` | 投掷雪球 | 未声明 |
| `essentials.drop-soap` | 丢肥皂 | 未声明 |
| `essentials.burnher` | 烧死女巫 | 未声明 |
| `essentials.louis` | 使用 `/louis` | 未声明 |
| `essentials.mamba` | 使用 `/mamba` | 未声明 |
| `essentials.suicidebomb` | 自爆 | 未声明 |
| `essentials.tplogin` | 切换固定上线点 | 未声明 |
| `essentials.respawn.point` | 切换固定复活点 | 未声明 |
| `essentials.home.amount.<数量>` | 提升可设置的家数量上限 | 由 `home.amount-permission` 定义 |
| `essentials.fastopen.shulker` | 左键快速打开潜影盒 | 由 `fast-open-shulker-permission` 定义 |
| `essentials.repair.bypass.economy` | 修复不消耗余额 | 由 `repair.economy.bypass-permission` 定义 |
| `essentials.louis.bypass.economy` | `/louis` 不消耗余额 | 由 `louis.economy.bypass-permission` 定义 |
| `essentials.suicide.bypass.economy` | `/suicide` 不消耗余额 | 由 `suicide.economy.bypass-permission` 定义 |
| `essentials.feed.bypass.economy` | `/feed` 不消耗余额 | 由 `feed.economy.bypass-permission` 定义 |
| `essentials.heal.bypass.economy` | `/heal` 不消耗余额 | 由 `heal.economy.bypass-permission` 定义 |

## 配置文件

插件运行后会在 `plugins/TorosamyEssential/` 生成以下文件：

- `config.yml`：主配置
- `lang.yml`：所有提示文本、可点击消息的悬浮与执行内容及消息格式
- `warps.yml`：`warps` 传送点与 `spawn` 主城点坐标
- `worth.yml`：按 `Material` 名称配置的收购价，默认全为 `0.0`
- `userdata/<玩家名>.yml`：玩家余额、家、登录/退出时间、IP 与开关项

`config.yml` 主要配置项：

```yaml
economy:
  min-amount: 0.0            # 余额下限
  max-amount: 9.9999999E7    # 余额上限
  currency-symbol: $         # 货币符号
  baltop-during: 300         # 排行榜缓存时间（秒）

home:
  default-amount: 3          # 默认可设置的家数量
  max-amount: 10             # 权限可提升到的最大数量
  amount-permission: essentials.home.amount.<amount>

teleport:
  cooldown: 3                # 传送读秒
teleport-request:
  valid-duration: 120        # 传送请求有效期（秒）

give-more-item-drop-ground: true   # 背包满时多余物品掉落在脚下
worth-system-enable: true          # 是否启用 worth.yml 收购价
spawn-protect-radius: 200          # 主城保护半径
clean-drops-enable: false          # 是否定时清理掉落物
clean-drops-seconds: 300
clean-drops-remind-seconds: 30
```

另有 `repair`、`louis`、`suicide`、`feed`、`heal` 等段落的 `economy.enable`、`bypass-permission`、`amount` 用于控制对应指令的扣费；`tp-login` 与 `respawn-point` 段落的 `enable`、`world`、`x`、`y`、`z`、`yaw`、`pitch` 用于配置固定上线点与复活点；`say` 控制 `/say` 的广播格式，`ball-speed` 控制发射物速度，`suicide-bomb-power`、`suicide-bomb-reason` 控制 `/suicidebomb` 的威力与死亡提示，`fast-open-shulker-permission` 指定快速打开潜影盒所需权限。

## 常见问题

**Q：如何修改货币名称与余额上下限？**
修改 `config.yml` 中 `economy.currency-symbol`、`economy.min-amount`、`economy.max-amount`，然后执行 `/ess reload`。

**Q：为什么设置不了更多的家？**
从 `home.max-amount` 开始向下查找玩家拥有的 `essentials.home.amount.<数量>` 权限，未找到时使用 `home.default-amount`。

**Q：`/sell` 提示「该物品没有设置对应的系统收购价格」？**
`/sell` 只对 TorosamyCore 自定义物品生效，并且需要在 `worth.yml` 中按物品材质填写非 0 价格。

**Q：修改配置后需要重启吗？**
执行 `/ess reload` 会重新加载 `config.yml`、`lang.yml`、`warps.yml`、`worth.yml` 与玩家数据，无需重启。

**Q：玩家数据保存在哪里？**
保存在 `plugins/TorosamyEssential/userdata/<玩家名>.yml`，玩家退出时写入，插件关闭时也会统一保存。
