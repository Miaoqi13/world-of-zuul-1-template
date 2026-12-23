# World of Zuul 软件工程实践报告

- 项目仓库：<https://github.com/Miaoqi13/world-of-zuul-1-template>
- 分析基线：模板仓库提交 `9c68839`
- 运行环境：JDK 24.0.2

## 1 原工程运行

原工程为 Java 实现的控制台文本冒险游戏，源码位于 `src/cn/edu/whut/sept/zuul`，入口类为 `Main`。原工程最初未提供 Maven 或 Gradle 构建配置，当前工程已增加 Maven 配置；原始版本使用 `javac` 编译：

```powershell
New-Item -ItemType Directory -Force out | Out-Null
javac -encoding UTF-8 -d out (Get-ChildItem -Recurse src -Filter *.java).FullName
java -cp out cn.edu.whut.sept.zuul.Main
```

启动后玩家位于 `outside`。原工程支持 `help`、`go`、`quit` 三个命令。执行 `go east` 可进入 `theater`，`go west` 返回 `outside`；执行 `go south` 进入 `lab`，再执行 `go east` 到达 `office`。不存在的命令、没有出口的方向以及缺少方向的 `go` 会输出错误提示；`quit` 结束游戏。

## 2 原工程代码结构

原工程源码已补充 Javadoc 注释。类职责、类间关系和运行流程如下。

### 2.1 类职责

| 类 | 职责 |
|---|---|
| `Main` | 创建 `Game` 对象，调用 `play()` 启动游戏 |
| `Game` | 创建房间和出口映射，维护当前房间，执行命令循环和命令分派 |
| `Parser` | 读取终端输入，拆分为命令词和第二个单词；通过 `CommandWords` 校验命令词，随后返回 `Command` |
| `CommandWords` | 维护合法命令词集合，提供合法性判断和命令列表输出 |
| `Command` | 保存命令词和第二个单词 |
| `Room` | 保存房间描述；通过 `HashMap` 维护方向到相邻房间的映射 |

`Main` 依赖 `Game`。`Game` 组合 `Parser`，并通过 `currentRoom` 关联 `Room`，在 `processCommand()` 中依赖 `Command`。`Parser` 组合 `CommandWords` 并创建 `Command`。`Room` 通过 `exits` 引用其他房间，形成一对多自关联。类之间没有循环依赖。

### 2.2 UML 类图

![原工程 UML 类图](original-class-diagram.png)

图 1 原工程 UML 类图

### 2.3 对象创建与命令流程

`Main.main()` 创建 `Game`。`Game` 构造时调用 `createRooms()` 建立 `outside`、`theater`、`pub`、`lab`、`office` 五个房间及出口，并将 `currentRoom` 设为 `outside`。`Game.play()` 输出欢迎信息后进入循环：`Parser.getCommand()` 读取并解析输入，`Game.processCommand()` 按命令词执行帮助、移动或退出逻辑。收到 `quit` 后循环结束。

### 2.4 房间与出口

起始房间为 `outside`，各房间配置如下：

| 房间 | 描述 | 出口 |
|---|---|---|
| `outside` | outside the main entrance of the university | `east` → `theater`，`south` → `lab`，`west` → `pub` |
| `theater` | in a lecture theater | `west` → `outside` |
| `pub` | in the campus pub | `east` → `outside` |
| `lab` | in a computing lab | `north` → `outside`，`east` → `office` |
| `office` | in the computing admin office | `west` → `lab` |

## 3 原工程的问题与改进项

| 编号 | 问题 | 位置 | 改进方向 |
|---|---|---|---|
| P-01 | 使用连续的 `if/else if` 按命令词分派，新增命令需要修改该方法 | `Game.processCommand()` | 引入命令处理器接口和映射表，将命令分派与主流程分离 |
| P-02 | 合法命令词在 `CommandWords` 和 `Game` 的命令分派处分别维护，新增命令需要同时修改 | `CommandWords`、`Game` | 统一命令定义和分派注册，减少两处不一致的风险 |
| P-03 | 直接读取 `System.in` 并向 `System.out` 输出，输入输出无法替换 | `Parser`、`Game` | 通过构造器注入输入流和输出流，便于编写单元测试 |
| P-04 | 没有独立的玩家对象、房间物品和移动历史 | 领域模型 | 增加 `Player`、`Item` 及房间历史栈，支持背包、负重、物品查看和回退 |
| P-05 | 项目没有构建配置和测试目录，现有行为只能通过手工运行验证 | 工程配置 | 增加 Maven 和 JUnit 5，补充面向各命令的单元测试 |

P-01、P-02、P-04 和 P-05 已在后续的重构、模型和测试工作中处理，P-03 仍待后续改进。

## 4 命令分派与注册重构

`Game.processCommand()` 原来用多个 `if/else if` 判断 `help`、`go`、`quit`。重构后引入 `CommandHandler` 接口及 `HelpHandler`、`GoHandler`、`QuitHandler` 三个初始实现类；后续功能继续按同一接口添加了 `LookHandler`、`TakeHandler`、`DropHandler`、`ItemsHandler`、`EatHandler`、`BackHandler`、`TalkHandler`、`SearchHandler`、`MapHandler`、`SaveHandler` 和 `LoadHandler`。`Game` 在构造时创建处理器映射，并注册命令词与处理器的对应关系。

`processCommand()` 现在先检查命令是否可识别，再根据命令词从映射中查找处理器并调用 `execute()`。帮助、移动、退出和错误提示的输出与原工程一致；后续新增命令的输出由对应处理器产生。`Game` 中的 `printHelp()`、`goRoom()`、`quit()` 由 `private` 调整为包内可见，供处理器调用；`processCommand()` 也改为包内可见，便于测试直接调用。

处理器映射使用 `LinkedHashMap`，当前按 `go`、`quit`、`help`、`look`、`take`、`drop`、`items`、`eat`、`back`、`talk`、`search`、`map`、`save`、`load` 注册。创建解析器时，将处理器映射的键集合传给 `Parser`，`Parser` 再据此创建 `CommandWords`。合法命令词和帮助输出此时都由处理器注册信息决定，新增命令只需增加并注册处理器，不再修改静态命令数组。该改动处理了 P-01 和 P-02。

## 5 构建与单元测试

新增 `pom.xml`，使用 Maven 3.9 和 JUnit 5.11.4；源码目录保持为 `src`，测试代码放在 `test`。在项目根目录执行：

```bash
mvn test
```

当前测试类及覆盖内容如下：

| 测试类 | 覆盖内容 |
|---|---|
| `CommandTest` | 命令对象保存命令词和第二个单词 |
| `CommandWordsTest` | 合法与非法命令判断，以及由外部命令集合初始化的命令词 |
| `ParserTest` | 大小写兼容、命令别名、命令解析、未知命令、空行和多余单词 |
| `RoomTest` | 房间描述、出口和物品操作 |
| `GameCommandTest` | 帮助、移动、方向缩写、查看房间、退出、未知命令和参数错误 |
| `GameItemCommandTest` | take、drop、take all、drop all、items、eat 和负重限制 |
| `GameBackTest` | 多级 back 和无历史房间提示 |
| `GameQuestTest` | 门锁与钥匙、任务完成条件 |
| `GameTeleportTest` | 传送房间与历史回退 |
| `GameNpcMapTest` | NPC 对话和已访问房间地图 |
| `GameSearchTest` | 隐藏物品搜索 |
| `GameSaveTest` | 文件存档和读档 |
| `ItemTest` | 物品名称、描述、重量和显示文本 |
| `PlayerTest` | 玩家位置、背包、负重上限、容量变化、移动历史和访问记录 |

共 57 个测试，全部通过。此外新增 `.github/workflows/maven.yml`，在 push 和创建 PR 时运行 `mvn test`。

模板自带的 `Lint Code Base` 使用 super-linter 的默认 Java/Checkstyle 规则，其中要求左花括号与语句同行、为字段补充 Javadoc 等。本工程保持样例代码原有的花括号风格，没有按该规则重排代码；命令与逻辑验证以 Maven 的 `mvn test` 和 `Maven Tests` 工作流为准。

## 6 物品、房间和玩家模型

新增 `Item` 类，保存名称、描述和重量。`Room` 增加物品集合，支持按名称添加、查询、移除物品，并计算房间物品总重量；`getLongDescription()` 同时输出出口、物品列表和房间物品总重量。

新增 `Player` 类，保存姓名、当前房间、背包和负重上限。`Game` 不再直接持有当前房间，房间移动通过 `Player` 的当前位置完成。`Player` 提供物品查询、添加、移除和总重量计算，并在添加物品时检查负重上限。初始负重上限为 10。

新增 `look` 命令及其处理器，用于输出当前房间的完整描述。`theater`、`lab`、`office` 中各放置一件物品，用于验证房间物品显示和 `look` 命令。

## 7 物品命令、魔法饼干与回退

实现 `take`、`drop`、`take all`、`drop all`、`items`、`eat` 和 `back` 命令及对应处理器。`take` 和 `drop` 按物品名称在房间与背包之间移动物品；`take` 在加入背包前检查负重，超限时保留物品并输出提示；`take all` 和 `drop all` 批量处理物品；`items` 输出房间和玩家的物品列表及各自总重量。

`Player` 保存房间移动历史。`go` 使用 `moveTo()` 记录原房间，`back` 通过 `goBack()` 逐层取回；历史为空时输出提示。

`Game` 创建房间时从非起始房间中随机选择一处，放置名为 `cookie`、描述为 magic cookie 的物品。玩家执行 `eat cookie` 后移除该物品，负重上限增加 5，从 10 变为 15。`Game` 提供包内可见的 `Random` 构造器，使测试可以控制随机选择。

## 8 世界扩展、地图与存档

房间增加名称和 `Game` 的 `rooms` 映射。`theater` 北侧增加传送房间 `portal`，进入后随机传送到 `outside`、`pub`、`lab` 或 `office`；`lab` 东侧通往 `office` 的出口上锁，玩家需要在 `pub` 找到 `key` 才能解锁；`office` 中放置 `diploma`，玩家携带 `diploma` 回到 `outside` 即完成游戏。`pub` 中增加 NPC `guide`，用于提示办公室门锁和钥匙的位置。`theater` 中增加隐藏物品 `coin`，可通过 `search` 发现。

新增 `talk`、`search`、`map`、`save` 和 `load` 命令及对应处理器。`map` 显示玩家访问过的房间和当前位置；`talk` 显示指定 NPC 的对话；`search` 将房间中的隐藏物品变为可见；`save` 和 `load` 通过 Java 序列化把玩家、房间和随机数状态写入或读取 `zuul-save.dat`。解析器支持命令词大小写兼容和 `l`、`i`、`inv`、`q`、`h`、`b`、`m` 等命令缩写；`go` 支持 `n`、`s`、`e`、`w` 方向缩写。

## 9 后续工作

本轮单机功能已经完成。后续按进度考虑：

1. 增加 Swing 图形界面。
2. 补充最终 UML 类图和报告整理。

网络多人和数据库不纳入本轮范围。
