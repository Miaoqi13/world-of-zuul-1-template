# World of Zuul 软件工程实践报告

- 项目仓库：<https://github.com/Miaoqi13/world-of-zuul-1-template>
- 分析基线：模板仓库提交 `9c68839`
- 运行环境：JDK 24.0.2

## 1 原工程运行

原工程为 Java 实现的控制台文本冒险游戏，源码位于 `src/cn/edu/whut/sept/zuul`，入口类为 `Main`。项目未提供 Maven 或 Gradle 构建配置，当前使用 `javac` 编译：

```powershell
New-Item -ItemType Directory -Force out | Out-Null
javac -encoding UTF-8 -d out (Get-ChildItem -Recurse src -Filter *.java).FullName
java -cp out cn.edu.whut.sept.zuul.Main
```

启动后玩家位于 `outside`。当前仅支持 `help`、`go`、`quit` 三个命令。执行 `go east` 可进入 `theater`，`go west` 返回 `outside`；执行 `go south` 进入 `lab`，再执行 `go east` 到达 `office`。不存在的命令、没有出口的方向以及缺少方向的 `go` 会输出错误提示；`quit` 结束游戏。

## 2 代码结构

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

## 3 问题与改进项

| 编号 | 问题 | 位置 | 改进方向 |
|---|---|---|---|
| P-01 | 使用连续的 `if/else if` 按命令词分派，新增命令需要修改该方法 | `Game.processCommand()` | 引入命令处理器接口和映射表，将命令分派与主流程分离 |
| P-02 | 合法命令词在 `CommandWords` 和 `Game` 的条件分支中分别维护，新增命令需要同时修改 | `CommandWords`、`Game.processCommand()` | 统一命令定义和分派注册，减少两处不一致的风险 |
| P-03 | 直接读取 `System.in` 并向 `System.out` 输出，输入输出无法替换 | `Parser`、`Game` | 通过构造器注入输入流和输出流，便于编写单元测试 |
| P-04 | 没有独立的玩家对象、房间物品和移动历史 | 领域模型 | 增加 `Player`、`Item` 及房间历史栈，支持背包、负重、物品查看和回退 |
| P-05 | 项目没有构建配置和测试目录，现有行为只能通过手工运行验证 | 工程配置 | 增加 Maven 和 JUnit 5，补充面向各命令的单元测试 |

## 4 后续工作

1. 重构命令分派，保持 `help`、`go`、`quit` 的行为不变，并增加回归测试。
2. 增加房间物品和 `look` 命令；增加 `Player`、背包、`take`、`drop`、`drop all`、`items`，以及 magic cookie 和 `eat cookie`。
3. 记录房间移动历史，实现支持多级回退的 `back`。
4. 补充单元测试、Javadoc、扩展后的 UML 类图及功能说明。
