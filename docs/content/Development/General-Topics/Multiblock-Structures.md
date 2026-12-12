---
title: 多方块结构开发
---


# 多方块结构开发

`MultiblockMachineBuilder.pattern(name, factory)` 注册命名结构。`MultiblockControllerMachine.DEFAULT_STRUCTURE` 对应 `main`。`requiresStructure(name, dependencies...)` 声明终端搭建该结构时需要一并搭建的其他结构。 [结构文件格式](../../Modpacks/Other-Topics/Multiblock-Structures.md)


## 注册结构

`PatternBuilder` 位于 `api.multiblock.pattern.dsl`。Java 和 Kotlin 都可通过 `start(definition, name)` 构造结构。构建器为 `~` 注册主机谓词，为空格注册任意方块谓词，其他字符通过 `where` 绑定 `PatternPredicate`。

??? example "为现有多方块构建器绑定主体和扩展结构"

    ```java
    builder.pattern(MultiblockControllerMachine.DEFAULT_STRUCTURE, definition ->
                    PatternBuilder.start(definition)
                            .aisle("XXX", "X~X", "XXX")
                            .where('X', PatternPredicate.blocks(Blocks.BRICKS))
                            .build())
            .pattern("extension", definition ->
                    PatternBuilder.start(definition, "extension")
                            .aisle(" ~ ")
                            .aisle("XXX")
                            .where('X', PatternPredicate.blocks(Blocks.STONE_BRICKS))
                            .build())
            .requiresStructure("extension", MultiblockControllerMachine.DEFAULT_STRUCTURE);
    ```

两套结构均以同一主机为锚点。设计可同时搭建的命名结构时，重叠位置应满足各自的谓词。使用 `appendDefinition()` 可以把当前结构键的资源定义引入构建器。需要把代码定义作为资源缺失时的回退时，在工厂中写入可独立成型的布局。

## 结构对象与资源

Java DSL、JSON 和二进制都使用 `PatternDefinition`。`definition.getKey()` 返回唯一的 `StructurePatternKey`。使用 `type.file(root, key)` 生成路径，使用 `type.key(root.relativize(file))` 反解。`root` 指向 `multiblock/` 目录。下例从一棵源目录读取 JSON，再把二进制发布到另一棵目录。

```java
var key = StructurePatternKey.main(ResourceLocation.parse("gtpm:distillation_tower"));
var json = StructureDefinitionType.JSON;
var binary = StructureDefinitionType.BINARY_ZSTD;
var source = PatternJsonCodec.read(json.file(inputRoot, key), key);
var target = binary.file(outputRoot, source.getKey());
PatternBinaryCodec.write(target, source);
var restored = PatternBinaryCodec.read(target, binary.key(outputRoot.relativize(target)));
```

`PatternJsonCodec.encode(definition)` 与 `decode(key, JsonElement)` 可在内存中读写 JSON。`PatternBinaryCodec.encode(definition)` 与 `decode(key, byte[])` 直接读写一个带内容长度和校验的 Zstd 帧。节点、绑定、表达式和约束按类型逐字段编码，重复字符串在单个定义中共享。解压体上限为 16 MiB。文件写入使用同目录临时文件和原子替换。两种格式均由路径提供身份，无版本、迁移或旧格式读取逻辑。要发布二进制，仅打包对应的二进制文件。

`PatternNode.Repeat` 的 `axis`、`minimum`、`maximum` 分别使用 `PatternNode.Argument.Constant` 或 `Reference`。Java 也可通过接收具体方向和两个整数的构造器声明常量。`Count.Auto.INSTANCE` 使用重复探测，`Count.Dimension` 共享根尺寸，`Count.Expression` 直接求值。片段参数绑定在布局展开前完成。不要合并有独立层号的固定单元，使用 [`slices` 简写](../../Modpacks/Other-Topics/Multiblock-Structures.md#节点与顺序) 可保留这些单元。

`StructureCache` 通过已加载模组的文件索引选择来源。重载时按源文件内容的 SHA-256 摘要复用未变化的定义，并使选中范围的已编译结构失效。只有已索引的对应键、格式和内容摘要都匹配时才会清除旧副本。磁盘镜像不参与来源选择。


## 注册可序列化的结构谓词

在 `IGTAddon.registerStructurePredicateTypes()` 中使用 `GTRegistrate.structurePredicate(name).codec(codec).register()` 注册实现 `StructurePredicate` 的类型。附属 JSON 以带命名空间的类型 ID 为键，载荷对象保留 `MapCodec` 的字段名，例如 `{"example:temperature":{"minimum":300}}`。无参数类型可写成 `"example:empty"`。

资源加载可早于附属注册。编译时 `PredicateRegistry` 按 ID 查找类型，`PredicateType` 通过 `JavaOps` 将属性交给注册的 `MapCodec`，未知类型会报告 ID。`PatternBuilder.where` 等入口持有的 Java 运行时谓词仅供进程内匹配。序列化时请使用带注册类型和数据属性的 `PatternPredicateDefinition`，两种写入器都会拒绝 `java` 运行时对象。

`observePosition` 通过世界状态生成匹配观察结果。`candidateStates` 与 `previewChoices` 提供供预览、终端和等级选择使用的候选。`collectDependencies` 声明匹配读取的位置，成型检测按这些位置跟踪方块变化。`diagnose` 为匹配失败提供 Jade 所用的原因。 [StructurePredicate 源码](https://github.com/ModularMCLib/GregTech-Post-Modern/blob/1.21/src/main/java/com/modularmc/gtpm/api/multiblock/structurepredicate/StructurePredicate.kt)


## 注册材料来源

`GTRegistrate.materialSource(name, priority, provider).register()` 注册 `MaterialRequestProvider`。提供者接收玩家和本次材料请求，通过 `MaterialRequest.Result` 提供材料来源与绑定。批次规划向各来源查询同一批需求，按优先级从小到大分配，拆除返还按相反顺序处理。内置玩家物品栏优先级为 `0`，AE2 无线来源优先级为 `100`。


## 成型检测与预览

`MultiBlockPattern` 根据统一的结构模型解析布局并匹配世界。服务端收集候选读取依赖，按区块和位置索引结构变化，以共享预算分批处理检测。已有匹配快照可用于增量检查，候选依赖发生变化时会取消过时的检测。匹配成功后在服务端提交成型状态和部件归属。

终端与 JEI、EMI 都通过 `BatchPlanner` 展开结构、选择候选和计算材料。查看器使用无世界绑定的预览，终端使用当前主机的位置、朝向和世界状态生成实际计划。结构重载使已缓存的预览计划失效。 [玩家操作](../../Gameplay/Multiblocks.md)
