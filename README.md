# TorosamyEssential

面向 Paper 服务端的综合基础插件：内置 Vault 经济、家与传送系统、物品与容器管理、玩家状态管理，以及一批整蛊 / 娱乐指令。

## 功能特性

- **经济**：内置 Vault 经济实现（余额、转账、管理员增减、积分排行榜），可配置货币符号与余额上下限；检测到其它经济插件时默认不抢占 Vault 服务
- **家与传送点**：多家的家（数量按权限分级）、全局传送点、主城点、`/back` 返回，统一使用倒计时传送（移动取消）
- **玩家传送**：`tpa` / `tpahere` 请求（自动过期、屏蔽、静默、自动同意），同一玩家可同时与多人互发请求，接受 / 拒绝需指定玩家，请求在聊天栏内可点击
- **物品管理**：给予 / 清空 / 丢弃 / 出售物品，刷怪笼、自定义物品识别，背包满时的处理策略可配置
- **容器**：末影箱、他人背包、垃圾桶、工作台、铁砧、制图台、砂轮、织布机、锻造台、切石机
- **状态管理**：游戏模式、飞行、治疗、喂食、药水效果、附魔、修理、装备交换、隐身
- **娱乐整蛊**：`suicidebomb`、`nuke`、`lightning`、`burnher`、`louis`、`mamba`、`soap`、`chrono-stasis`、`blink` 及多种发射物指令
- **玩家数据**：余额、家、登录 / 退出时间、登录 IP、各类开关，保存在 `userdata/<玩家名>.yml`

## 环境要求

| 项目 | 要求 |
| --- | --- |
| 服务端 | Paper（`api-version` 为 1.13） |
| 前置插件 | TorosamyCore（必需）、Vault（必需，经济通过 Vault 注册）、PlaceholderAPI（TorosamyCore 的依赖） |
| Java | 25（构建用） |

## 安装

1. 将 `PlaceholderAPI`、`Vault`、`TorosamyCore` 与本插件放入 `plugins/`。
2. 首次启动生成 `plugins/TorosamyEssential/` 下的 `config.yml`、`lang.yml`、`warps.yml`、`worth.yml`，以及 `userdata/` 目录。
3. 用 `/setspawn`、`/setwarp <名称>` 设置主城与传送点；`worth.yml` 默认没有收购价，需要自行填写。
4. 用权限插件给玩家组分配下方权限节点（插件未在 `plugin.yml` 声明权限，默认只有 OP 可用）。
5. 修改配置后执行 `/ess reload`；要同时重载玩家数据需执行 `/ess reload true`。

## 指令与权限

> 参数 `[方括号]` 为可选。多数“对自己 / 对他人”成对的指令，对他人使用的是 `.other` 结尾的权限。

### 管理员

| 指令 | 说明 | 权限 |
| --- | --- | --- |
| `/ess reload [user]` | 重载配置、传送点与收购价；`user` 为 true 时同时重载玩家数据 | `essentials.reload` |
| `/say <消息>` | 按 `config.yml` 的 `say` 模板向全服与后台广播 | `essentials.say` |
| `/list` | 当前在线人数与名单 | `essentials.list` |
| `/seen info <玩家>` | 玩家上次登录 / 退出时间与登录过的 IP | `essentials.seen` |
| `/seen ip <IP>` | 查询使用过该 IP 的玩家 | `essentials.seen` |
| `/kickall` | 踢出所有在线玩家 | `essentials.kickall` |
| `/v` | 切换隐身 | `essentials.invisible` |

### 经济

| 指令 | 说明 | 权限 |
| --- | --- | --- |
| `/bal` | 查看自己的余额 | `essentials.economy.bal` |
| `/bal <玩家>` | 查看他人余额（支持离线） | `essentials.economy.bal.other` |
| `/baltop [页码]` | 积分排行榜，每页 8 条 | `essentials.economy.baltop` |
| `/eco set <玩家> <数量>` | 设置余额 | `essentials.economy.set` |
| `/eco give <玩家> <数量> [是否提示] [是否记录]` | 增加余额（支持离线） | `essentials.economy.give` |
| `/eco take <玩家> <数量> [是否提示] [是否记录]` | 扣除余额（支持离线） | `essentials.economy.take` |
| `/pay <玩家> <数量>` | 向玩家转账（支持离线） | `essentials.economy.pay` |

### 家

| 指令 | 说明 | 权限 |
| --- | --- | --- |
| `/home [家名]` | 传送到默认 / 指定家 | `essentials.home` |
| `/sethome [家名]` | 把当前位置设为默认 / 指定家 | `essentials.sethome` |
| `/delhome [家名]` | 删除默认 / 指定家 | `essentials.delhome` |
| `/homes` | 列出自己的家 | `essentials.homes` |

### 传送点与主城

| 指令 | 说明 | 权限 |
| --- | --- | --- |
| `/setwarp <名称>` | 设置传送点 | `essentials.setwarp` |
| `/delwarp <名称>` | 删除传送点 | `essentials.delwarp` |
| `/warps` | 列出所有传送点 | `essentials.warps` |
| `/warp <名称>` | 传送到传送点 | `essentials.warp` |
| `/setspawn` | 把当前位置设为主城点 | `essentials.setspawn` |
| `/spawn` | 传送到主城点 | `essentials.spawn` |

### 玩家传送

| 指令 | 说明 | 权限 |
| --- | --- | --- |
| `/tpa <玩家>` | 请求传送到对方 | `essentials.tpa` |
| `/tpahere <玩家>` | 请求对方传送到自己 | `essentials.tpahere` |
| `/tpaccept <玩家>` | 接受指定玩家发来的传送请求 | `essentials.tpaccept` |
| `/tpdeny <玩家>` | 拒绝指定玩家发来的传送请求 | `essentials.tpdeny` |
| `/tpacancel <玩家>` | 取消自己发出的请求 | `essentials.tpacancel` |
| `/tpignore <玩家>` | 屏蔽 / 取消屏蔽某玩家的请求 | `essentials.tpignore` |
| `/tptoggle` | 切换“不接收任何请求” | `essentials.tptoggle` |
| `/tpauto` | 切换自动同意 | `essentials.tpauto` |
| `/tphere <玩家>` | 强制把玩家传送到自己位置 | `essentials.tphere` |
| `/back` | 返回上一次传送前的位置 | `essentials.back` |

### 物品与背包

| 指令 | 说明 | 权限 |
| --- | --- | --- |
| `/give <玩家> <物品> [数量] [是否提示]` | 给予原版物品 | `essentials.give` |
| `/give hand <数量> <玩家> [是否提示]` | 复制手上的物品给玩家 | `essentials.give` |
| `/give drop <物品> <玩家> [数量]` | 在玩家脚下生成掉落物 | `essentials.give` |
| `/give spawner <玩家> <实体> [数量] [是否提示]` | 给予指定实体的刷怪笼 | `essentials.give` |
| `/clear` | 清空自己的背包 | `essentials.clear` |
| `/clear <玩家>` | 清空指定玩家背包 | `essentials.clear` |
| `/clear <玩家> <物品> <数量>` | 从背包移除指定数量物品 | `essentials.clear` |
| `/clear hand <玩家> [数量]` | 消耗玩家手中物品（数量省略则整只） | `essentials.clear` |
| `/drop hand <玩家> [数量]` | 让玩家丢出手中物品（数量省略则整只） | `essentials.drop.hand` |
| `/sell hand` | 出售手中物品 | `essentials.sell.hand` |
| `/sell all` | 出售背包中同材质的物品 | `essentials.sell.all` |
| `/repair`、`/repair hand` | 修复手中物品 | `essentials.repair` |
| `/repair all` | 修复背包中所有可修复物品（按件计费） | `essentials.repair` |
| `/armor get <玩家>` | 取走并保存目标玩家的装备 | `essentials.armor` |
| `/armor open <玩家>` | 打开已保存的装备栏 | `essentials.armor` |
| `/armor remove <玩家>` | 删除已保存的装备栏 | `essentials.armor` |
| `/equip <玩家> [HEAD\|CHEST\|LEGS\|FEET]` | 把手持物品与指定装备槽交换 | `essentials.equip` |
| `/hat` | 把手持物品戴到头上 | `essentials.hat` |

### 容器

| 指令 | 说明 | 权限 |
| --- | --- | --- |
| `/ec [玩家]` | 打开自己 / 指定玩家的末影箱 | `essentials.enderchest` / 他人 `essentials.enderchest.other` |
| `/inv <玩家>` | 查看指定玩家的背包 | `essentials.inventory.other` |
| `/trash` | 打开 54 格临时垃圾桶（关闭即清空） | `essentials.trash` |
| `/wb [玩家]` | 工作台 | `essentials.workbench` / 他人 `.other` |
| `/anvil [玩家]` | 铁砧 | `essentials.anvil` / 他人 `.other` |
| `/cartographytable [玩家]` | 制图台 | `essentials.cartographytable` / 他人 `.other` |
| `/grindstone [玩家]` | 砂轮 | `essentials.grindstone` / 他人 `.other` |
| `/loom [玩家]` | 织布机 | `essentials.loom` / 他人 `.other` |
| `/smithingtable [玩家]` | 锻造台 | `essentials.smithingtable` / 他人 `.other` |
| `/stonecutter [玩家]` | 切石机 | `essentials.stonecutter` / 他人 `.other` |

### 状态与属性

| 指令 | 说明 | 权限 |
| --- | --- | --- |
| `/gm <模式> [玩家]` | 切换游戏模式，别名 `/gamemode`，模式可用 `survival`/`creative`/`adventure`/`spectator` 或 `0`~`3` | 对应 `essentials.gamemode.<模式>`，对他人为 `.others` |
| `/fly`、`/fly <玩家>` | 切换自己 / 目标玩家的飞行 | `essentials.fly` / 他人 `essentials.fly.other` |
| `/fly <玩家> on\|off [是否提示]` | 直接开启 / 关闭目标玩家飞行 | `essentials.fly.other` |
| `/heal`、`/heal <玩家>` | 恢复生命、饥饿度并清除药水效果 | `essentials.heal` / 他人 `essentials.heal.other` |
| `/feed` | 为自己恢复饥饿度（计费） | `essentials.feed` |
| `/feed add <玩家> [饱食度] [饱和度]` | 增加玩家饥饿度（计费） | `essentials.feed.add` |
| `/feed set <玩家> [饱食度] [饱和度]` | 直接设置玩家饥饿度（计费） | `essentials.feed.other` |
| `/effect give <玩家> <药水> <秒> [等级] [环境] [粒子] [图标] [是否提示]` | 施加药水效果，秒数小于 1 表示永久 | `essentials.effect.give` |
| `/effect clear <玩家> [药水] [是否提示]` | 清除药水效果（`all` 表示全部） | `essentials.effect.clear` |
| `/enchant give <玩家> <附魔> [等级] [是否提示] [允许自定义物品]` | 给手上物品加附魔 | `essentials.enchant.give` |
| `/enchant clear <玩家> [附魔] [是否提示] [允许自定义物品]` | 清除手上物品附魔 | `essentials.enchant.clear` |
| `/anchor login toggle` | 切换固定上线位置 | `essentials.anchor.login` |
| `/anchor respawn toggle` | 切换固定复活位置 | `essentials.anchor.respawn` |

### 娱乐与整蛊

| 指令 | 说明 | 权限 |
| --- | --- | --- |
| `/suicide` | 自杀（可配置扣费与死亡文案） | `essentials.suicide` |
| `/burn <玩家> <秒>` | 点燃玩家 | `essentials.burn` |
| `/lightning [玩家]` | 召唤闪电 | `essentials.lightning` |
| `/nuke [玩家]` | 在目标周围引爆 25 个 TNT | `essentials.nuke` |
| `/explosion <玩家> [威力] [火焰] [破坏方块] [粒子]` | 在目标位置爆炸 | `essentials.explosion` |
| `/superjump <水平速度> <垂直速度> [玩家]` | 朝视线方向大跳 | `essentials.superjump` |
| `/vector <x> <y> <z> [玩家]` | 直接设置玩家速度 | `essentials.vector` |
| `/windcharge` / `/fireball` / `/arrow` / `/spit` / `/tntcannon` / `/throwegg` / `/throwpearl` / `/snowball` `<玩家>` | 让玩家发射对应投掷物 | `essentials.<对应名称>` |
| `/soap <玩家> <目标> [距离]` | 把目标传到指定玩家身后（距离 1~10） | `essentials.soap` |
| `/chrono-stasis <玩家> <秒> [是否提示]` | 时停玩家（最长 120 秒） | `essentials.chrono-stasis` |
| `/space-exchange <玩家> <目标>` | 交换两名玩家的位置 | `essentials.space-exchange` |
| `/blink <玩家> <距离>` | 让玩家朝视线闪现（最长 50 格） | `essentials.blink` |
| `/burnher` | 在脚下生成会燃烧 2 分钟的女巫 | `essentials.burnher` |
| `/louis` | 掉落自己的头颅并死亡（可扣费） | `essentials.louis` |
| `/suicidebomb`、`/kamikaze` | 原地自爆并炸伤周围玩家 | `essentials.suicidebomb` |
| `/mamba` | 把自己“肘”出服务器 | `essentials.mamba` |

### 其他权限

| 权限 | 说明 |
| --- | --- |
| `essentials.invisible` | 使用 `/v` |
| `essentials.invisible.see` | 能看见处于隐身状态的玩家（建议给管理组） |
| `essentials.invisible.effect` | 隐身时额外附带隐身药水效果（盔甲可见性也随之改变） |
| `essentials.spawner.<实体名>` | 放置带该实体的刷怪笼，例如 `essentials.spawner.zombie` |
| `essentials.home.amount.<数量>` | 家的数量上限档位，与 `home.default-amount`、`home.max-amount` 配合 |
| `essentials.repair.bypass.economy` 等 | 跳过对应指令的经济扣费（见 `config.yml`） |
| `essentials.teleport.cooldown.bypass` | TorosamyCore 的传送倒计时绕过权限（本插件所有倒计时传送通用） |

## config.yml

```yaml
economy:
  min-amount: 0.0
  max-amount: 1000000000.0
  currency-symbol: $
  balance-top-during: 300
  take-over: false
teleport:
  teleport-wait-seconds: 3
  teleport-wait-bypass-permission: essentials.teleport.cooldown.bypass
  request-valid-duration: 120
home:
  default-amount: 3
  max-amount: 10
  amount-permission: essentials.home.amount.<amount>
```

| 配置项 | 说明 |
| --- | --- |
| `economy.min-amount` / `max-amount` | 余额下限 / 上限，超出范围的增减会被拒绝 |
| `economy.currency-symbol` | 货币符号，显示在金额前 |
| `economy.balance-top-during` | 排行榜缓存时间（秒），期间内重复查询不重算 |
| `economy.take-over` | 服务器已有其它经济插件时，是否以最高优先级接管 Vault 经济服务；默认 `false`（只告警不注册） |
| `teleport.teleport-wait-seconds` | 传送倒计时秒数 |
| `teleport.teleport-wait-bypass-permission` | 拥有该权限的玩家跳过传送倒计时并立即传送 |
| `teleport.request-valid-duration` | `tpa` 请求的有效期（秒） |
| `home.default-amount` / `max-amount` | 家的默认数量与最大档位 |
| `home.amount-permission` | 家的数量档位权限模板，`<amount>` 会被替换成数字 |

其余配置：

| 配置项 | 说明 |
| --- | --- |
| `louis` / `suicide` / `feed` / `heal` / `repair` | 经济扣费配置组：`economy-enable`（是否启用）、`economy-amount`（金额）、`economy-bypass-permission`（免扣费权限） |
| `tp-login` | 固定上线位置：`enable`、`default-enable`、`location` |
| `respawn-point` | 固定复活位置：同上 |
| `spawn` | 主城坐标（`/setspawn` 会写回这里） |
| `give-more-item-drop-ground` | 给予物品时背包已满，`true` 掉在脚下、`false` 直接丢失 |
| `worth-system-enable` | 是否启用收购系统（`/sell`） |
| `worth.yml` | 材质 → 单价，`-1` 表示不收 |
| `spawn-protect-radius` | 主城保护半径：范围内的玩家受到的实体伤害会被取消，`0` 表示关闭 |
| `suicide-bomb-power` / `suicide-bomb-reason` | `/suicidebomb` 的爆炸威力与随机死亡文案 |
| `ball-speed` | 投掷物指令（风弹、火球、箭等）的初速度 |
| `say` | `/say` 输出的多行模板，`%message%` 为玩家输入的内容，支持 MiniMessage |

## lang.yml

所有玩家可见文本都在 `lang.yml`，支持 `&` 颜色代码与 PlaceholderAPI 变量。常用占位符：

| 占位符 | 说明 |
| --- | --- |
| `%player_name%` | 相关玩家名（多数文案由插件显式替换；传送请求文案通过 PlaceholderAPI 解析） |
| `%amount%` / `%now_amount%` | 本次数量 / 当前余额 |
| `%item%` / `%home_name%` / `%warp_name%` / `%entity%` | 物品、家名、传送点名、实体名 |
| `%expired%` / `%seconds%` / `%time%` | 剩余秒数 / 秒数 / 时间 |
| `%holder%` / `%list%` / `%now%` / `%rank%` | 列表内容、在线名单、在线人数、排名 |

## 数据文件

| 文件 | 说明 |
| --- | --- |
| `userdata/<玩家名>.yml` | 玩家数据：`money`、`ip`、`homes`、`teleport-ignored`、`teleport-silence`、`auto-accept-teleport`、`invisible`、`tp-login`、`respawn-point`、`last-location`、`logout-location`、`last-login-time`、`last-logout-time` |
| `warps.yml` | 传送点：名称 → 坐标 |
| `worth.yml` | 收购价：材质名 → 单价 |
| `config.yml` / `lang.yml` | 插件配置与文案 |

> 玩家数据以**游戏名**为主键（适配第三方登录 / 同名登录的服务器），改名会导致数据分裂。

## 行为说明

- **经济**：通过 Vault 对外提供；`/eco`、`/pay`、`/sell` 与第三方插件的 Vault 调用读写同一份余额。玩家数据在退出与关服时落盘。
- **传送**：`tpa`/`tpahere` 每对玩家、每种请求只保留一条，同一玩家可以同时向多个玩家发起；对同一玩家重新发起会覆盖旧请求，双方互发（A→B 与 B→A）也可以同时存在；请求过期后自动取消并通知双方。接受 / 拒绝必须带玩家名（`/tpaccept <玩家>`、`/tpdeny <玩家>`）；`/tpignore` 或开启静默时会清掉相关待处理请求（静默会同时清掉自己发出的请求）。
- **隐身**：`/v` 对没有 `essentials.invisible.see` 的玩家隐藏自己；拥有 `essentials.invisible.effect` 时额外附加隐身药水。隐身状态会持久化，重进服务器自动恢复。
- **/ess reload**：默认只重载配置、传送点与收购价；需要重新读取所有玩家数据时执行 `/ess reload true`（会丢弃当前内存中尚未落盘的改动）。
- 掉落物自动清理、快捷打开潜影盒、`/add-feed`、`/hgive`、`/spawn-drops` 等旧功能已移除。

## 常见问题

**Q：/bal 显示 0，但我设置过余额？**
先确认 `/eco give` 的目标名字与实际登录名完全一致（数据以游戏名为主键），再确认 `economy.max-amount` 没有被设得过小导致入账失败。

**Q：玩家提示“没有权限”，但我给了 `essentials.give`？**
`/give spawner` 只是发放；**放置**刷怪笼还需要 `essentials.spawner.<实体名>`。

**Q：`/v` 之后管理组也看不到我？**
管理组需要 `essentials.invisible.see`。

**Q：`/home`、`/spawn` 一直提示“传送地点不安全”？**
目标世界没有加载，或坐标所在世界已被卸载。确认 `config.yml` 里的世界名与服务端一致。

**Q：`/pay` 后对方的钱没变化？**
确认对方账户存在（`/bal <玩家>` 能查到），并检查是否配置了 `economy.max-amount` 上限。

**Q：`/sell` 提示没有收购价？**
需要在 `worth.yml` 里给对应材质填价格（`-1` 视为不收）；另外 `/sell` 只处理非自定义的普通物品。

## License

[GPL-3.0 license](./LICENSE)