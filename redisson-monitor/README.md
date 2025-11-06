# Redisson 分布式组件全景监控中心

## 概述

Redisson 分布式组件全景监控中心是一个用于实时监控 Redisson 分布式锁和限流器运行状态的可视化管理平台。它提供了实时数据展示、历史数据分析、资源链路图谱和参数动态调整等功能，帮助开发者更好地理解和管理分布式系统中的锁和限流器。

## 功能特性

### 📊 实时监控
- **锁状态监控**：实时显示所有分布式锁的状态、持有线程、持有次数等信息
- **限流器监控**：实时显示所有限流器的速率、可用许可证、请求次数等信息
- **WebSocket 推送**：实时数据推送，延迟低于 1 秒

### 📈 数据分析
- **趋势图表**：展示锁和限流器的历史趋势
- **热力图**：直观显示锁竞争情况
- **历史数据查询**：支持按时间范围查询历史监控数据
- **对比分析**：不同时间区间数据对比

### 📉 资源图谱
- **锁依赖链路**：展示锁之间的依赖关系
- **限流器链路**：展示限流器的调用链路
- **拓扑图**：可视化资源分布情况

### ⚙️ 动态管理
- **参数调整**：支持动态调整限流器参数
- **锁管理**：支持手动释放锁
- **告警配置**：自定义告警规则

### 🎨 可视化界面
- 现代化的响应式界面设计
- 实时数据仪表盘
- 交互式图表
- 锁竞争热力图

## 技术架构

### 后端技术栈
- **Spring Boot 3**：应用框架
- **Redisson 3**：分布式组件客户端
- **InfluxDB**：时间序列数据库，用于存储监控数据
- **WebSocket**：实时数据推送
- **REST API**：数据查询接口

### 前端技术栈
- **HTML5** + **CSS3** + **JavaScript**：页面开发
- **Chart.js**：图表库
- **STOMP.js**：WebSocket 客户端
- **SockJS**：WebSocket 协议支持

### 数据流程

1. **数据收集**：定期从 Redis 中收集锁和限流器的运行数据
2. **数据存储**：将监控数据存储到 InfluxDB 时间序列数据库
3. **数据处理**：实时处理和分析监控数据
4. **数据展示**：通过 WebSocket 将实时数据推送到前端
5. **数据查询**：提供 REST API 查询历史数据

## 快速开始

### 环境要求

- Java 17+ 
- Redis 6.0+ 
- InfluxDB 2.0+（可选，用于存储历史数据）

### 安装配置

1. **配置 Redis 连接**
   ```yaml
   spring:
     redis:
       redisson:
         config: classpath:redisson.yaml
   ```

2. **配置 InfluxDB（可选）**
   ```yaml
   influxdb:
     url: http://localhost:8086
     token: your-token
     org: your-org
     bucket: redisson-monitor
     enabled: true
   ```

3. **启动应用**
   ```bash
   java -jar redisson-monitor-1.0.0-SNAPSHOT.jar
   ```

4. **访问界面**
   打开浏览器访问 http://localhost:8080

### 项目构建

```bash
# 编译项目
mvn compile

# 运行测试
mvn test

# 打包项目
mvn package
```

## 核心功能说明

### 1. 实时监控仪表盘

- 显示总锁数量和限流器数量
- 显示锁竞争次数和限流次数
- 实时更新的统计卡片
- 直观的数值展示

### 2. 趋势图表

- **锁状态趋势图**：展示已锁定和未锁定锁的数量变化趋势
- **限流器趋势图**：展示可用许可证数量的变化趋势
- 支持最近 1 分钟、5 分钟、15 分钟数据展示
- 可缩放和拖拽的交互式图表

### 3. 锁竞争热力图

- 以颜色区分锁竞争程度
  - 绿色：未锁定
  - 金色：低竞争（持有次数 < 3）
  - 橙色：中竞争（3 ≤ 持有次数 < 6）
  - 红色：高竞争（持有次数 ≥ 6）
- 鼠标悬停显示详细信息
- 支持点击查看锁详情

### 4. 历史数据查询

- 按时间范围查询锁和限流器历史数据
- 支持导出查询结果
- 多维度数据筛选
- 数据对比分析

### 5. 资源链路图谱

- 展示锁和限流器之间的依赖关系
- 可视化资源调用链路
- 支持缩放和平移操作
- 节点详情查看

## REST API 接口

### 查询锁历史数据

```
GET /api/lock-stats
```

**参数**：
- `lockName`：可选，锁名称
- `start`：必填，开始时间（ISO 8601 格式）
- `end`：必填，结束时间（ISO 8601 格式）

### 查询限流器历史数据

```
GET /api/limiter-stats
```

**参数**：
- `limiterName`：可选，限流器名称
- `start`：必填，开始时间（ISO 8601 格式）
- `end`：必填，结束时间（ISO 8601 格式）

## 配置说明

### 核心配置项

| 配置项 | 说明 | 默认值 |
|-------|------|--------|
| `server.port` | 服务端口 | 8080 |
| `spring.redis.redisson.config` | Redisson 配置文件路径 | classpath:redisson.yaml |
| `influxdb.url` | InfluxDB 地址 | http://localhost:8086 |
| `influxdb.token` | InfluxDB 访问令牌 | - |
| `influxdb.org` | InfluxDB 组织名称 | - |
| `influxdb.bucket` | InfluxDB 存储桶 | redisson-monitor |
| `influxdb.enabled` | 是否启用 InfluxDB | true |

### Redisson 配置示例

```yaml
singleServerConfig:
  address: "redis://127.0.0.1:6379"
  connectionMinimumIdleSize: 10
  connectionPoolSize: 64
  database: 0
threads: 16
transportMode: "NIO"
```

## 技术特点

1. **低侵入性**：无需修改现有 Redisson 代码
2. **高性能**：异步数据收集和处理
3. **可扩展**：模块化架构，支持插件扩展
4. **易集成**：与 Spring Boot 无缝集成
5. **可视化**：直观的图表和热力图展示
6. **实时性**：WebSocket 实时数据推送

## 监控数据说明

### 锁监控数据

| 字段 | 类型 | 说明 |
|------|------|------|
| `lockName` | String | 锁名称 |
| `lockType` | String | 锁类型（如 RedissonLock、RedissonReadLock 等） |
| `isLocked` | Boolean | 是否被锁定 |
| `isHeldByCurrentThread` | Boolean | 是否被当前线程持有 |
| `holdCount` | Integer | 持有次数 |
| `threadId` | Long | 持有线程 ID |
| `timestamp` | Instant | 时间戳 |

### 限流器监控数据

| 字段 | 类型 | 说明 |
|------|------|------|
| `limiterName` | String | 限流器名称 |
| `rate` | Long | 速率 |
| `rateInterval` | Long | 速率间隔 |
| `permitsPerSecond` | Integer | 每秒许可证数量 |
| `availablePermits` | Long | 可用许可证数量 |
| `acquireTime` | Long | 获取许可证耗时 |
| `timestamp` | Instant | 时间戳 |

## 扩展功能

### 1. 告警系统

- 支持配置锁竞争阈值告警
- 支持配置限流阈值告警
- 支持邮件、短信、Webhook 等告警方式

### 2. 日志系统

- 记录所有锁和限流器的操作日志
- 支持日志查询和分析
- 支持日志导出

### 3. 权限管理

- 支持用户认证和授权
- 不同角色不同权限
- 操作审计日志

## 注意事项

1. **性能影响**：监控中心会定期从 Redis 收集数据，可能对性能产生轻微影响
2. **数据存储**：启用 InfluxDB 可以保留历史数据，但会增加存储开销
3. **配置安全**：生产环境中请配置合适的安全措施，如密码保护、IP 白名单等
4. **版本兼容性**：确保 Redisson 版本与监控中心版本兼容

## 版本历史

- 1.0.0-SNAPSHOT：初始版本，支持基本监控功能

## 贡献

欢迎提交 Issue 和 Pull Request！

## 许可证

Apache License 2.0
