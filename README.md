# FIX Acceptor Server

基于 Spring Boot 和 QuickFIX/J 的 FIX 服务器，用于接收并响应 Trade Capture Report 消息。该服务器主要用于测试环境，验证 FIX 客户端的功能。

## 功能特性

- 接收 Trade Capture Report Request 消息
- 接收 Trade Capture Report 消息
- 从 JSON 文件读取响应数据
- 支持 FIX 5.0 SP2 协议
- 使用 Maven 管理项目依赖

## 技术栈

- Spring Boot 3.2.0
- QuickFIX/J 2.3.1
- Java 17
- Maven

## 项目结构

```
fix-acceptor/
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/example/fixacceptor/
│   │   │       ├── FixAcceptorApplication.java      # Spring Boot 主类
│   │   │       ├── config/
│   │   │       │   └── FixServerConfig.java         # FIX 服务器配置
│   │   │       └── service/
│   │   │           ├── FixServerService.java        # FIX 服务器启动服务
│   │   │           ├── TradeCaptureReportApplication.java  # FIX 消息处理应用
│   │   │           └── TradeCaptureResponseService.java     # 响应数据生成服务
│   │   └── resources/
│   │       ├── application.properties               # Spring Boot 配置
│   │       ├── quickfixj.cfg                        # QuickFIX/J 配置
│   │       └── test-data/
│   │           └── trade-capture-response.json      # 测试响应数据
└── pom.xml
```

## 配置说明

### application.properties

```properties
# FIX 配置文件路径
fix.config.file=quickfixj.cfg
# 响应数据文件路径（相对于 classpath）
fix.data.file=test-data/trade-capture-response.json
```

### quickfixj.cfg

FIX 服务器的主要配置文件，包含：
- 监听端口：9876
- 协议版本：FIXT.1.1 / FIX.5.0SP2
- 连接类型：Acceptor（接受连接）
- 心跳间隔：30秒

### trade-capture-response.json

响应数据的 JSON 文件，包含 Trade Capture Report 的字段值。可以随时修改此文件来调整测试数据。

示例：
```json
{
  "TradeReportID": "TR20240101001",
  "TradeReportTransType": "0",
  "TradeReportType": "0",
  "Symbol": "AAPL",
  "SecurityID": "037833100",
  "SecurityIDSource": "4",
  "LastQty": 100.0,
  "LastPx": 150.25,
  "TransactTime": "20240101-10:30:00.000",
  "Side": "1",
  "OrderQty": 100.0,
  "Currency": "USD",
  "NoPartyIDs": 2,
  "PartyIDs": [...]
}
```

## 编译和运行

### 使用 Maven 编译

```bash
mvn clean compile
```

### 运行服务器

```bash
mvn spring-boot:run
```

或者打包后运行：

```bash
mvn clean package
java -jar target/fix-acceptor-1.0.0.jar
```

## 使用说明

1. **启动服务器**
   - 运行 Spring Boot 应用
   - 服务器将在端口 9876 上监听 FIX 连接

2. **连接客户端**
   - 客户端需要配置为连接到 `localhost:9876`
   - SenderCompID: CLIENT
   - TargetCompID: FIX_ACCEPTOR

3. **发送 Trade Capture Report Request**
   - 客户端发送 Trade Capture Report Request (MsgType=AE)
   - 服务器会自动从 JSON 文件读取数据并响应 Trade Capture Report

4. **修改测试数据**
   - 编辑 `src/main/resources/test-data/trade-capture-response.json`
   - 重启服务器或重新加载配置（如果支持热加载）

## 日志

日志文件位置：
- FIX 消息日志：`log/` 目录
- 应用日志：控制台输出

日志级别可在 `application.properties` 中配置。

## 注意事项

1. 这是一个简化的测试服务器，用于验证 FIX 客户端功能
2. PartyID 重复组的完整支持已简化，可根据需要扩展
3. 数据字典文件（FIXT11.xml, FIX50SP2.xml）需要从 QuickFIX/J 获取
4. 确保端口 9876 未被其他程序占用

## 扩展功能

如需扩展功能，可以：
- 在 `TradeCaptureResponseService` 中添加更多字段支持
- 在 `TradeCaptureReportApplication` 中添加更多消息类型处理
- 实现动态数据生成逻辑
- 添加数据库支持以存储交易数据

