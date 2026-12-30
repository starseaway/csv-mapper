# CsvMapper（CSV 对象映射框架）

<div align="center">
  <img src="csv-mapper-logo.svg" width="500" alt="csv-mapper-logo">
</div>

![Version](https://img.shields.io/badge/version-1.3.0-blue)
![License](https://img.shields.io/badge/license-Apache%202.0-green)
![API](https://img.shields.io/badge/API-19%2B-brightgreen)

## 一、模块简介
CsvMapper 是一个给 Android 项目用的 CSV 文件读写与对象映射框架。

框架通过注解驱动的方式统一定义对象与 CSV 之间的映射关系，读写过程都会基于这些映射规则进行处理；在框架底层，
基于 **[有限状态机（FSM）](doc/ARCHITECTURE.md#二finite-state-machine有限状态机)** 实现的解析流程，并严格遵循了 RFC 4180 规范。

- **[RFC 4180 官方文档](https://datatracker.ietf.org/doc/html/rfc4180)**
- **[RFC 4180（Apifox 中文文档）](https://docs.apifox.com/csv)**

同时，CsvMapper 也提供了对泛型比较友好的读写 API。

在平时处理 CSV 相关功能时，经常会遇到这些问题：

- 手写 `split(",")` 遇到引号、逗号嵌套或者换行，解析结果立刻错位
- 对象与 CSV 行之间的映射关系，需要手动维护，改个字段就可能出 bug
- 文件稍微大一点，一次性 `readAllLines()` 全读进内存，很容易 OOM

所以 CsvMapper 做的，就是把这些问题统一抽象掉，统一收敛成一套稳定的处理方式。

---

### 1. 效果预览
<div align="left">
  <img src="doc/img/csv-mapper-demo.gif" width="350" alt="csv-mapper-demo">
</div>

下载体验：[release-csv-mapper-V1.0.apk](doc/apk/release-csv-mapper-V1.0.apk)

---

### 2. 架构设计与 FSM 核心原理

详见 [ARCHITECTURE.md](doc/ARCHITECTURE.md)，包含分层架构图与 FSM 状态机原理解析。

---

## 二、核心能力

- 解析层完全兼容 **[RFC 4180（中文）](https://docs.apifox.com/csv)** 标准，支持引号、换行和特殊字符，不会因复杂格式出错。

- 通过 `@CsvColumn` 实现对象自动映射，写入支持设置最大字符数和截断等格式控制。

- 列表中的每个元素对应一行，元素既可以是注解对象，也可以是 `int[]`、`List<Integer>`、`String` 这类数组、集合或单值。

- 批量读写支持逐行进度回调，写入时可自定义表头、按索引生成数据行。

- 同时支持文件和输入 / 输出流，Android 的 assets、`Uri` 可以直接读写。

- 大文件场景下提供逐行迭代器，不必担心 OOM。

- 可通过 `CsvFieldMapper` 接口接入自定义转换逻辑，反射元数据会在首次解析后缓存，同类型反射不会重复开销。

---

## 三、SDK 适用范围

| 项目         | 要求                 |
|------------|--------------------|
| Min SDK    | 19（Android 4.4）及以上 |
| JVM Target | 1.8                |
| Kotlin     | 1.9+               |

---

## 四、集成方式

### 1. 添加仓库地址

```groovy
maven { url 'https://jitpack.io' }
```

### 2. 添加依赖

```groovy
implementation 'com.github.starseaway:csv-mapper:1.3.0'
```

```kotlin
implementation("com.github.starseaway:csv-mapper:1.3.0")
```

---

## 五、使用教程

### 1. 定义数据模型

用 `@CsvColumn` 声明字段与 CSV 列的映射关系，支持按列名或列索引绑定：

```java
package com.xinyi.app.csvmapper.model;

import androidx.annotation.NonNull;

import com.xinyi.csvmapper.annotation.CsvColumn;

/**
 * 用户数据模型（测试）
 *
 * <p> 展示框架的注解驱动对象的读写能力，通过 {link CsvColumn} 注解声明字段与 CSV 列的映射关系 </p>
 *
 * @author 新一
 * @date 2026/4/23 17:39
 */
public class UserModel {

    /**
     * 用户 ID
     */
    @CsvColumn(name = "id", index = 0)
    private int id;

    /**
     * 用户名
     */
    @CsvColumn(name = "name", index = 1)
    private String name;

    /**
     * 年龄
     */
    @CsvColumn(name = "age", index = 2)
    private int age;

    /**
     * 座右铭
     *
     * <p> 可以选择设置最大长度和超出时的截断符号：maxLength = 20, truncateSuffix = "…" </p>
     */
    @CsvColumn(name = "motto", index = 4)
    private String motto;

    /**
     * 无参构造函数
     *
     * <p> 注解映射时框架通过反射调用此构造函数创建实例，必须保留 </p>
     */
    public UserModel() { }

    /**
     * 构造函数
     *
     * @param id 用户 ID
     * @param name 用户名
     * @param age 年龄
     * @param motto 座右铭
     */
    public UserModel(int id, String name, int age, String motto) {
        this.id = id;
        this.name = name;
        this.age = age;
        this.motto = motto;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public int getAge() {
        return age;
    }

    public String getMotto() {
        return motto;
    }

    @NonNull
    @Override
    public String toString() {
        return "{" + "id=" + id + ", name=" + name + ", age=" + age + ", motto=" + motto + "}";
    }
}
```

### 2. 写入 CSV

```java
void testWriterCsv() {
    List<UserModel> users = new ArrayList<>();
    // 填充数据
    // users.add

    // 泛型类型令牌方式，类型明确
    CsvMapper.serialize(file, users, new CsvTypeToken<List<UserModel>>() { });
    
    // 从第一个元素运行时类型推断
    CsvMapper.serialize(file, users);
}
```

生成结果：

```
id,name,age,motto
1,希尔科,38,每个人的心里都有一头怪兽，只不过有些人学会了如何与它共处。
2,卡米尔,26,世界既不黑，也不白，而是一道精致的灰。
3,时光,80,人生最痛苦的事莫过于明知要失去，却还没有发生。
4,婕拉,32,世间万物，表里如一者，又有几何？
5,无极剑圣,35,真正的大师永远都怀着一颗学徒的心。
6,艾克,18,时间不在乎你拥有多少，而在于你如何使用。
7,深海泰坦,42,倘若你迷失在黑暗之中，除了前行别无他法。
8,塔里克,33,我曾踏足山巅，也曾进入低谷，二者都让我受益良多。
9,佐伊,14,时光啊就像潮水，它送来了一切，也会带走一切。
```

#### UTF-8 字节序标记（BOM）

向表格软件导出时，可开启 `writeBom(true)` 帮助识别中文。此选项仅适用于 UTF-8，默认关闭。

```java
void test() {
    CsvWriteConfig config = CsvWriteConfig.builder()
            .writeBom(true)
            .build();
    CsvMapper.serialize(file, users, config);
}
```

每个写入器只在输出开头写入一次 BOM。读取 UTF-8 文件或流时，框架自动跳过开头的 BOM。

### 3. 读取 CSV

```java
// 泛型类型令牌（完整类型信息，支持复杂泛型）
List<UserModel> users = CsvMapper.parse(file, new CsvTypeToken<List<UserModel>>() { });

// 指定 Class 单一对象类型
List<UserModel> users = CsvMapper.parse(file, UserModel.class);
```

自定义解析配置：

```java
CsvConfig config = new CsvConfig.Builder<>()
    .delimiter(';') // 分号分隔
    .charset(StandardCharsets.UTF_8) // UTF-8 编码
    .headerMode(HeaderMode.PRESENT) // 首行为表头（默认 AUTO：跟随行类型）
    .trimWhitespace(true) // 自动 trim 字段空白
    .build();

List<UserModel> users = CsvMapper.parse(file, UserModel.class, config);
// CsvMapper.parse(file, new CsvTypeToken<List<UserModel>>() { }, config);
```

> 泛型类型令牌原理是通过匿名子类把泛型信息 “保存在字节码里”，再通过反射读取出来。
> `CsvTypeToken` 与 Gson 的 `TypeToken`、Fastjson 的 `TypeReference` 原理完全一致。

### 4. 数组、集合与单值

列表元素不是注解对象时，一个元素对应一行，按列的位置读写，默认没有表头：

```java
void testArrayRow() {
    List<int[]> matrix = Arrays.asList(new int[]{1, 2, 3}, new int[]{4, 5, 6});
    CsvMapper.serialize(file, matrix);
    // 1,2,3
    // 4,5,6

    List<int[]> rows = CsvMapper.parse(file, int[].class);
    List<List<Integer>> lists = CsvMapper.parse(file, new CsvTypeToken<List<List<Integer>>>() { });

    // 单值：每行一列
    List<String> names = CsvMapper.parse(file, String.class);
}
```

- 数组和集合的元素支持 `String`、基本类型及其包装类型。
- 写入支持只读集合。读取时，`List` 使用 `ArrayList`，`Set` 使用 `LinkedHashSet`，指定具体集合类型时需要无参构造函数。
- 读取集合时用 `CsvTypeToken` 声明元素类型，默认按 `String` 处理。

其他类型可以注册自定义行适配器，自行决定一行如何与单元格互相转换：

```java
void testRegisterRowAdapter() {
    CsvRowAdapters.register(Point.class, new CsvRowAdapter<Point>() {

        @Override
        public List<String> header() {
            // 表头列名，返回 null 表示没有表头
            return Arrays.asList("x", "y");
        }

        @Override
        public List<String> toCells(Point point) {
            return Arrays.asList(String.valueOf(point.x), String.valueOf(point.y));
        }

        @Override
        public Point map(CsvRow row) {
            return new Point(Integer.parseInt(row.get("x")), Integer.parseInt(row.get("y")));
        }
    });
}
```

#### 批量读写进度

`serialize` 和 `parse` 在每行处理成功后同步回调，表头和跳过的空行不计入进度。对象读写器的 `writeAll`、`readAll` 使用相同配置，每次调用单独计数。

```java
void test() {
    CsvWriteConfig writeConfig = CsvWriteConfig.builder()
            .onProgress((done, total) -> System.out.println(done + "/" + total))
            .build();
    CsvMapper.serialize(file, users, writeConfig);
}

void test() {
    CsvConfig readConfig = CsvConfig.builder()
            .onProgress((done, total) -> System.out.println("已读取 " + done + " 行"))
            .build();
    List<UserModel> result = CsvMapper.parse(file, UserModel.class, readConfig);
}
```

- 写入进度表示已写入缓冲区的数据行数，`serialize` 正常返回时输出流已关闭。
- 读取采用单遍解析，`total` 为 `CsvProgressListener.UNKNOWN_TOTAL`（-1）。
- 在回调中抛出 `CancellationException` 可中止操作，已写入的内容由调用方处理。

#### 自定义表头与按需写入

通过 `header` 指定列名，写入时优先使用这些列名。`HeaderMode.ABSENT` 会省略表头。已备好的数组或集合列表可直接传给 `serialize`，需要逐行生成时传入行类型、总行数和行数据提供器。

```java
void test() {
    int[] x = {1, 2, 3};
    int[] y = {10, 20, 30};
    CsvWriteConfig config = CsvWriteConfig.builder()
            .header(Arrays.asList("x", "y"))
            .onProgress((done, total) -> System.out.println(done + "/" + total))
            .build();

    CsvMapper.serialize(file, int[].class, x.length, config, i -> new int[]{x[i], y[i]});
}
```

行索引从 0 开始，按顺序取值。读取带表头的数组或集合时使用 `HeaderMode.PRESENT`。

### 5. 流读写（assets / Uri）

所有文件读写 API 都有对应的输入 / 输出流版本：

```java
void testStream() {
    // 读取 assets
    List<UserModel> users = CsvMapper.parse(context.getAssets().open("users.csv"), UserModel.class);

    // 写入 Uri（例如通过系统文件选择器获得）
    CsvMapper.serialize(context.getContentResolver().openOutputStream(uri), users);
}
```

流的关闭规则：

- `parse` / `serialize` 执行结束后会关闭传入的流。
- `objectReader` / `objectWriter` / `reader` / `writer` 接管传入的流，关闭读写器时一并关闭。

### 6. 表头模式

通过 `CsvConfig` 的 `headerMode` 控制首行是否为表头，读取和写入共用这一配置：

| 模式           | 读取                                     | 写入                                   |
|----------------|------------------------------------------|----------------------------------------|
| `AUTO`（默认） | 注解对象读取表头；数组、集合、单值不读取 | 注解对象写出表头；数组、集合、单值不写 |
| `PRESENT`      | 首行作为表头                             | 写出行类型的表头                       |
| `ABSENT`       | 首行就是数据                             | 不写表头                               |

例如读取一个带表头的数字表格：

```java
void testHeaderMode() {
    CsvConfig config = new CsvConfig.Builder<>().headerMode(HeaderMode.PRESENT).build();
    List<int[]> rows = CsvMapper.parse(file, int[].class, config);
}
```

> 底层读取器 `CsvMapper.reader()` 没有行类型，`AUTO` 按没有表头处理。
> 需要按列名取值或调用 `getHeader()` 时，请显式指定 `HeaderMode.PRESENT`。

### 7. 逐行读取（大文件场景）

大文件不要用 `parse()` 一次性加载，建议用迭代器逐行处理：

```java
void testReadNextLine() {
    CsvConfig config = new CsvConfig.Builder<>().headerMode(HeaderMode.PRESENT).build();
    try (CsvReader reader = CsvMapper.reader(file, config)) {
        // 首行已作为表头读取
        List<String> header = reader.getHeader();

        // 逐行读取数据行
        CsvRow row;
        while ((row = reader.readNextRow()) != null) {
            // 支持按 列名 或者 列索引 获取当前数据
            String name = row.get("name");
            String id = row.get(0);
        }
    } // catch
}
```

也可以用对象读取器逐条映射为对象，见下方 [底层 API](#9-底层-api)。

### 8. 自定义字段类型转换器

内置支持常见基础类型，其他类型可以通过实现 `CsvFieldMapper` 接口：

```java
public class DateFieldMapper implements CsvFieldMapper<Date> {

    private final SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

    @Override
    public Date convert(String rawValue) {
        try {
            return rawValue == null ? null : sdf.parse(rawValue);
        } catch (ParseException exception) {
            throw new CsvMappingException("日期格式错误: " + rawValue, exception);
        }
    }
}
```

使用时在 `@CsvColumn` 上指定：

```java
@CsvColumn(name = "created_at", mapper = DateFieldMapper.class)
private Date createdAt;
```

### 9. 底层 API

需要精细控制时，可以直接操作底层读写器：

```java
void testCsvMapper() {
    // 读取器
    try (CsvReader reader = CsvMapper.reader(inputStream, config)) {
        List<CsvRow> rows = reader.readAllRows();
        List<String> header = reader.getHeader();
    } // catch

    // 写入器
    try (CsvWriter writer = CsvMapper.writer(outputStream, writeConfig)) {
        writer.writeHeader(Arrays.asList("id", "name", "age"));
        writer.writeRow("1", "张三", "24");
    } // catch

    // 对象读取器（逐条读取）
    try (CsvObjectReader<UserModel> reader = CsvMapper.objectReader(file, UserModel.class)) {
        UserModel user;
        while ((user = reader.readNext()) != null) {
            LogUtil.d("name = " + user);
        }
    } // catch

    // 对象写入器（逐条写入）
    try (CsvObjectWriter<UserModel> writer = CsvMapper.objectWriter(file, UserModel.class)) {
        writer.writeHeader();
        writer.writeAll(users);
    } // catch
}
```