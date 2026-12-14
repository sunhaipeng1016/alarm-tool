<p align="center">
  <img src="assets/alarm-tool-logo.png" width="440" alt="AlarmTool Logo">
</p>

# AlarmTool

[![License](https://img.shields.io/badge/license-MIT-blue.svg)](LICENSE)
[![Java](https://img.shields.io/badge/Java-8%2B-orange.svg)](https://www.oracle.com/java/)
[![Maven Central](https://img.shields.io/badge/maven-v1.0.0-green.svg)](https://github.com/sunhaipeng/alarm-tool)

轻量级 Java 异常报警工具，**一行代码**将异常告警推送到飞书群聊，支持卡片消息和 Webhook 两种模式。

## 功能特性

- **零框架依赖**：纯 Java SE，兼容 JDK 8+，无需 Spring
- **异步非阻塞**：内置线程池异步发送，不阻塞业务线程
- **双模式**：飞书卡片消息（推荐）/ 机器人 Webhook 纯文本
- **可折叠堆栈**：堆栈信息默认折叠，避免刷屏
- **告警分级**：LOW / MEDIUM / HIGH / CRITICAL
- **链路追踪**：可附带 Zipkin / SkyWalking 链路地址
- **高并发保护**：内置去重、限流、队列丢弃三层防护，防止告警风暴

## 快速开始

### 1. 添加 Maven 依赖

```xml
<dependency>
    <groupId>com.github.sunhaipeng</groupId>
    <artifactId>alarm-tool</artifactId>
    <version>1.0.0</version>
</dependency>
```

### 2. 创建配置文件

在 `src/main/resources` 下创建 `alarm.properties`：

```properties
# 飞书应用凭证（卡片消息模式，推荐）
feishu.application.appid=cli_xxxxxxxx
feishu.application.appsecret=xxxxxxxxxxxxxxxx
feishu.application.receiveidtype=chat_id
feishu.application.receiveid=oc_xxxxxxxx

# 飞书 Webhook 地址（纯文本模式，可选）
feishu.webhook.url=https://open.feishu.cn/open-apis/bot/v2/hook/xxxxxxxx
```

### 3. 初始化并发送告警

```java
// 初始化（幂等，应用启动时调用一次）
InputStream is = Demo.class.getResourceAsStream("/alarm.properties");
AlarmTool.init(new AlarmConfig.PropertiesAlarmConfig(is));

try {
    // 你的业务代码...
    int result = 1 / 0;
} catch (Exception e) {
    // 最简形式（安全模式，自动去重 + 限流）
    AlarmTool.alarm(e);

    // 带自定义消息
    AlarmTool.alarm(e, "订单支付失败，订单号：12345");

    // 完整参数：消息、级别、链路地址、是否打印堆栈
    AlarmTool.alarm(e, "订单支付失败", AlarmLevel.HIGH,
            "http://zipkin.example.com/trace/abc", true);
}
```

## API 参考

```java
// 初始化（必须在发送告警前调用，幂等操作）
AlarmTool.init(config);

// 发送告警（安全模式，受去重和限流保护）
AlarmTool.alarm(exception);
AlarmTool.alarm(exception, message);
AlarmTool.alarm(exception, message, alarmLevel, zipkinUrl, printStack);

// 全量模式：跳过去重和限流，每条都发到飞书（关键业务场景）
AlarmTool.alarm(exception, message, alarmLevel, zipkinUrl, printStack, true);

// 监控指标（可接入 Prometheus 等监控系统）
AlarmTool.getDedupCount();       // 去重拦截次数
AlarmTool.getRateLimitCount();   // 限流拦截次数
AlarmTool.getDiscardCount();     // 队列满丢弃次数
AlarmTool.getFailureCount();     // 发送失败次数

// 其他
String hostname = AlarmTool.getHostname();
AlarmTool.shutdown();            // 应用关闭时调用，释放线程池和 HTTP 连接
```

### 参数说明

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| `exception` | `Exception` | 是 | 异常对象，为 null 时忽略本次告警 |
| `message` | `String` | 否 | 自定义消息，显示在卡片"自定义消息"模块 |
| `alarmLevel` | `AlarmLevel` | 否 | 告警级别，默认 LOW；可选 LOW / MEDIUM / HIGH / CRITICAL |
| `zipkinUrl` | `String` | 否 | 链路追踪地址，显示在卡片"链路查看"模块 |
| `printStack` | `boolean` | 否 | 是否包含堆栈信息，默认 true |
| `fullReport` | `boolean` | 否 | 是否全量上报，默认 false；true 则跳过所有保护直接发送 |

## 配置说明

| 配置 Key | 默认值 | 说明 |
|----------|--------|------|
| `feishu.application.appid` | 空 | 飞书应用 AppId |
| `feishu.application.appsecret` | 空 | 飞书应用 AppSecret |
| `feishu.application.receiveidtype` | `open_id` | 接收者类型：open_id / user_id / chat_id（群聊） |
| `feishu.application.msgtype` | `interactive` | 消息类型，卡片消息固定为 interactive |
| `feishu.application.receiveid` | 空 | 接收者 ID，群聊以 oc_ 开头 |
| `feishu.webhook.url` | 空 | 飞书机器人 Webhook 地址 |
| `alarm.dedup.window.seconds` | `60` | 去重窗口（秒），同一异常在此时间内只发一次 |
| `alarm.max.per.minute` | `60` | 每分钟最大告警条数，超过则丢弃 |

**发送模式优先级**：配置了 `appid` + `appsecret` 时使用卡片消息；只配置 `webhook.url` 时使用 Webhook 纯文本；两者都配置时优先卡片消息（失败不会自动降级）。

配置通过 `AlarmConfig` 接口抽象，内置 `PropertiesAlarmConfig` 实现，也可自行实现该接口对接 Apollo、Nacos 等配置中心。

## 高并发保护

业务代码高并发报错时会产生告警风暴，AlarmTool 内置三层防护，默认开启：

1. **去重**：同一异常（类名 + 错误信息）在 60 秒窗口内只发一次
2. **限流**：每分钟最多发送 60 条，超过则丢弃
3. **队列丢弃**：线程池队列容量 500，满后丢弃而非阻塞调用方线程

各层拦截次数可通过 `getDedupCount()` / `getRateLimitCount()` / `getDiscardCount()` 获取。

关键业务场景（如支付回调失败）需要每条告警都送达时，传入 `fullReport=true` 跳过所有保护：

```java
AlarmTool.alarm(e, "支付回调失败", AlarmLevel.CRITICAL, null, true, true);
```

## 扩展开发

接入其他 IM 平台（钉钉 / 企微）只需实现 `AlarmSender` 接口，并在 `AlarmTool.init()` 中注册。
