---
title: 多方块结构文件
---

# 多方块结构文件

用机器 ID 与结构名共同标识一个多方块结构。默认结构名为 `main`。同一台机器可以注册多个命名结构，供成型检测、预览和搭建使用。

## 文件位置与加载

下面的路径都相对于模组 JAR 的资源根目录。JSON 与二进制任选一种发布。

| 机器 ID | 结构名 | JSON | 二进制 |
| --- | --- | --- | --- |
| `example:factory` | `main` | `multiblock/example/json/factory/_main.json` | `multiblock/example/binary/factory/_main.bin.zst` |
| `example:factory` | `press` | `multiblock/example/json/factory/_named/press.json` | `multiblock/example/binary/factory/_named/press.bin.zst` |
| `example:factory/press` | `main` | `multiblock/example/json/factory/press/_main.json` | `multiblock/example/binary/factory/press/_main.bin.zst` |

机器路径可含多级目录。结构名只占一个资源路径段，若以下划线开头，文件名再加一个下划线。例如结构名 `_main` 写成 `_named/__main.json`。`main` 必须用 `_main`。名称和路径段不能为空、不能以点结尾。正文不含 `machine`、`structure` 或版本号。旧路径和旧格式均不再读取。

- 加载器只索引已加载模组的 `multiblock/`。两个模组或两种格式发布了同一个键会报重复定义。没有资源时，注册的 Java 或 Kotlin 工厂可以提供独立布局。使用 `appendDefinition()` 的工厂需要对应资源。代码注册的成型条件继续生效。
- `<游戏目录>/gtpm/multiblock-cache/` 是生成副本。编辑模组的源文件后重新加载。同一键的独立二进制来源应发布在模组的 `binary/` 下。缓存目录中遗留的二进制不会覆盖 JSON。
- 在开发环境的集成服务端，管理员可运行 `/gtceu structure_cache reload`。追加 `json` 或 `binary` 可按发布格式重载。再追加机器 ID 可只重载该机器的主结构和命名结构，例如 `/gtceu structure_cache reload json gtpm:distillation_tower`。更换发布格式后执行全量重载。

## 最小定义

`body` 为必填字段。以下示例将 `X` 绑定为铁块，`#` 使用内置空气谓词。`~` 代表主机，空格默认接受任意方块。固定布局从外到内依次是深度切片、行、行内字符。

```json
{
  "where": { "X": { "block": "minecraft:iron_block" } },
  "body": { "fixed": [["XXX", "X~X", "XXX"], ["XXX", "X#X", "XXX"]] }
}
```

| 可选字段 | 省略时的含义 |
| --- | --- |
| `axes` | 依次将深、高、宽映射为 `["front", "up", "left"]`。蒸馏塔使用 `["up", "back", "right"]`。 |
| `mirror`、`extended` | 均为 `false`，分别控制镜像和扩展朝向。 |
| `origin` | `"controller"`，控制器位置无偏移。可写其他令牌、绝对偏移 `[深, 高, 宽]` 或 `{"token":"~","offset":[0,1,0]}`。 |
| `params`、`fragments`、`where` | 没有附加参数、片段或谓词绑定。 |
| `measure`、`size`、`constraints` | 没有测量、尺寸比较或事实计数约束。 |

## 节点与顺序

| 节点 | 用法 |
| --- | --- |
| `{"fixed":[["AAA","AAA"]]}` | 一个固定单元，可含多层。 |
| `{"slices":[["AAA"],["BBB"]]}` | 沿深度依次排列两个独立的单层单元。每个单元保留自己的层号和重复描述符。 |
| `[节点, 节点]` | 沿 `front` 顺序排列子节点。其他轴可写 `{"up":[节点, 节点]}` 或 `{"left":[节点, 节点]}`。 |
| `{"repeat":{...}}` | 用 `id`、`max`、`body` 描述重复段。`axis` 默认为 `front`，`negative` 默认为 `false`，`min` 默认为 `0`。轴和边界均可写 `"$参数名"`。 |
| `{"choice":{...}}` | `id` 标识选择点。`choices` 是有序数组，每项为 `{"选项名":节点}`。可另给 `priority` 名称数组。 |
| `{"use":"片段名"}` | 引用片段。带参数时写 `{"use":{"row":{"B":"X","I":"#"}}}`。 |
| `{"placed":{"at":[0,1,0],"body":节点}}` | 将子节点按局部坐标平移。 |
| `{"assembly":{...}}` | `root` 使用与 `use` 相同的片段载荷。`slots` 按顺序连接 `one`、`optional`、`chain` 或 `choice` 模块。 |

片段可以声明自己的 `params`、`where`、`anchors`、`ports` 和 `body`。端口需要 `dir`，`at` 默认为零偏移。竖直端口默认以 `front` 为向上方向，其他端口默认以 `up` 为向上方向。可通过 `up` 改写，或用 `boundary` 选择边界，例如 `{"after":"depth"}`。

模块槽位用 `id` 标识，`host` 指定主片段端口。模块通过 `fragment`、`in`、可选的 `out`、`args` 和子 `slots` 描述。链式模块必须给出 `max`，`min` 默认为零，`backtrack` 默认为 `true`。选择型槽位的 `choices` 是形如 `{"选项名":模块}` 的有序数组，可提供 `priority`。

## 重复、测量与尺寸

`params` 中的整数范围写作 `[最小值, 最大值]`。其他参数类型为 `token`、`predicate`、`dir` 和 `fragment`。绑定时字符串代表令牌，整数代表常量。`ref` 引用谓词令牌，`predicate` 内联谓词，`dir` 和 `fragment` 传入方向和片段名，`expr` 传入整数表达式。

| `repeat.count` | 匹配行为 |
| --- | --- |
| 省略 | 自动探测重复次数。例如蒸馏塔的 `unit_2` 允许重复 0 到 10 次。 |
| `{"dim":"width","offset":-3,"div":2}` | 共享根维度，次数为 `floor((width - 3) / 2)`。`offset` 默认 0，`div` 默认 1 且必须为正。没有测量绑定时，每个维度生成一个共享的重复描述符。木炭堆用不同偏移处理奇偶宽度。 |
| `{"-":["$right",1]}` | 直接计算表达式，不生成可调重复描述符。超净间使用测得的左右、前后和向下距离计算内部空间。 |

表达式支持整数、`"$参数名"`、`{"span":"width"}` 以及 `+`、`-`、`*`、`/` 的两个有序操作数。除法向下取整。`span` 用于展开后的尺寸比较，轴为 `depth`、`height` 或 `width`。

`measure` 中的 `param` 绑定测量结果，`dir` 指定探测方向，`until` 指定边界谓词。`id` 默认同参数名，`at` 默认为零偏移，`range` 默认使用参数的整数范围。`size` 中每个比较使用 `==`、`!=`、`<`、`<=`、`>` 或 `>=`，并可附带 `message`。例如 `{"<=":[{"-":["$left","$right"]},1]}` 限制左半径最多比右半径大一格。

可直接查看 [蒸馏塔](https://github.com/ModularMCLib/GregTech-Post-Modern/blob/1.21/src/main/resources/multiblock/gtpm/json/distillation_tower/_main.json)、[超净间](https://github.com/ModularMCLib/GregTech-Post-Modern/blob/1.21/src/main/resources/multiblock/gtpm/json/cleanroom/_main.json) 和 [木炭堆点火器](https://github.com/ModularMCLib/GregTech-Post-Modern/blob/1.21/src/main/resources/multiblock/gtpm/json/charcoal_pile_igniter/_main.json) 的完整定义。

## 谓词与数量

无参数谓词可直接写字符串，例如 `"air"`、`"any"`、`"coil"`。有参数时用单键对象，键为类型，值为载荷。`block` 接受一个或多个方块 ID，`block_tag` 接受标签 ID。`concat` 的候选按数组顺序匹配。

```json
{
  "concat": [
    { "limit": { "of": { "block": "gtpm:clean_machine_casing" }, "min": 9 } },
    { "part": [
      { "ability": "input_energy", "min": 1, "max": 2, "preview": 1 },
      "import_items",
      { "ability": "maintenance", "count": 1 }
    ] }
  ]
}
```

`part` 的单个能力可直接写成 `{"part":"muffler"}`。数组中的各项分别计数。要让多个能力共用计数，在一项的 `ability` 中填写能力数组。`min` 和 `max` 是全局限制，`count` 代表相同的上下限，不能与二者并用。`layerMin` 和 `layerMax` 限制每层数量，`preview` 设置预览数量。

通过 `{"is":"cleanroom_inner","facts":"cleanroom.interior"}` 为成功匹配添加事实。`facts` 也可写成数组，`name` 可选。顶层 `constraints` 按 `fact` 统计次数，`min` 默认 0，`max` 默认 `2147483647`，可用 `message` 说明失败原因。`scope` 默认为 `all`，也可用 `fragment:<id>`、`node:<id>` 或 `repeat:<id>`。

附属谓词用完整命名空间，例如 `{"example:temperature":{"minimum":300}}`。载荷字段由注册的编解码器定义。详见[多方块开发接口](../../Development/General-Topics/Multiblock-Structures.md)。
