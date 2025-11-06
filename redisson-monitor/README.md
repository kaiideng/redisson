# Redisson 分布式冲突诊断平台

Redisson 分布式冲突诊断平台是一个用于监控和诊断 Redisson 分布式组件的工具，提供了锁状态监控、事务链路追踪、死锁自动检测和一键释放等功能。

## 功能特性

### 1. 实时监控
- **锁状态监控**：实时展示所有分布式锁的状态、持有者、持有次数等信息
- **事务链路追踪**：可视化展示事务执行链路和锁持有关系
- **跨集群状态同步**：支持多集群环境下的状态同步和集中监控

### 2. 死锁管理
- **自动检测**：定期自动检测分布式死锁
- **手动检测**：支持手动触发死锁检测
- **一键释放**：提供死锁一键释放功能，快速解决分布式锁冲突
- **冲突回放**：支持死锁场景回放，便于问题分析

### 3. 数据持久化
- 使用 InfluxDB 存储历史监控数据
- 支持历史数据查询和分析
- 提供数据可视化界面

### 4. 告警功能
- 死锁检测告警
- 锁超时告警
- 事务超时告警

## 技术栈

- **后端**：Spring Boot 3.2.0 + Java 17
- **前端**：HTML5 + JavaScript + WebSocket
- **数据存储**：InfluxDB 2.x
- **Redisson**：3.24.3

## 快速开始

### 1. 配置要求

- Java 17 或以上版本
- Redis 3.2 或以上版本
- InfluxDB 2.x（可选，用于数据持久化）

### 2. 配置文件

修改 `src/main/resources/application.yml` 文件：

```yaml
spring:
  application:
    name: redisson-monitor
  redis:
    redisson:
      config: classpath:redisson.yaml

server:
  port: 8080

management:
  endpoints:
    web:
      exposure:
        include: health,info,metrics

influxdb:
  url: http://localhost:8086
  token: your-token
  org: your-org
  bucket: redisson-monitor
  enabled: true
```

修改 `src/main/resources/redisson.yaml` 文件配置 Redis 连接：

```yaml
singleServerConfig:
  address: "redis://127.0.0.1:6379"
  connectionMinimumIdleSize: 10
  connectionPoolSize: 64
  database: 0
threads: 16
transportMode: "NIO"
```

### 3. 启动应用

使用 Maven 启动应用：

```bash
mvn spring-boot:run
```

访问 http://localhost:8080 即可进入监控界面。

### 4. 访问监控界面

在浏览器中输入 http://localhost:8080 访问监控平台：

- 实时查看锁和事务状态
- 手动触发数据收集和死锁检测
- 查看死锁检测结果并一键释放

## 项目结构

```
redisson-monitor/
├── src/
│   ├── main/
│   │   ├── java/org/redisson/monitor/
│   │   │   ├── config/          # 配置类
│   │   │   ├── controller/      # 控制器
│   │   │   ├── model/           # 数据模型
│   │   │   ├── service/         # 服务层
│   │   │   └── RedissonMonitorApplication.java  # 主类
│   │   └── resources/
│   │       ├── static/          # 静态资源
│   │       ├── application.yml  # 应用配置
│   │       └── redisson.yaml    # Redisson配置
│   └── test/                    # 测试代码
├── pom.xml                      # Maven配置
└── README.md                    # 项目文档
```

## API 接口

### 1. 数据收集

```
POST /api/collect
```

手动触发数据收集

### 2. 死锁检测

```
POST /api/detect-deadlocks
```

手动触发死锁检测

### 3. 释放死锁

```
POST /api/release-deadlock
Content-Type: application/json

["lock1", "lock2"]
```

释放指定的锁

### 4. 查询锁历史数据

```
GET /api/lock-stats?start=2023-01-01T00:00:00Z&end=2023-01-02T00:00:00Z&lockName=myLock
```

查询指定时间范围内的锁历史数据

### 5. 查询事务历史数据

```
GET /api/transaction-stats?start=2023-01-01T00:00:00Z&end=2023-01-02T00:00:00Z&transactionId=tx123
```

查询指定时间范围内的事务历史数据

## 集成说明

### 1. 与 Redisson 集成

在你的应用中使用 Redisson 时，确保使用的是 3.24.3 或以上版本：

```xml
<dependency>
    <groupId>org.redisson</groupId>
    <artifactId>redisson-spring-boot-starter</artifactId>
    <version>3.24.3</version>
</dependency>
```

### 2. 与 Spring Boot 集成

在 Spring Boot 应用中配置 Redisson 监控平台：

```yaml
redisson:
  monitor:
    enabled: true
    url: http://localhost:8080
```

## 开发说明

### 1. 构建项目

```bash
mvn clean package
```

### 2. 运行测试

```bash
mvn test
```

### 3. 代码质量检查

```bash
mvn checkstyle:check
```

## 注意事项

1. 死锁检测功能需要额外的性能开销，建议根据实际情况调整检测频率
2. 一键释放死锁功能需要谨慎使用，可能会导致业务数据不一致
3. 数据持久化功能依赖 InfluxDB，需要提前安装和配置
4. 跨集群监控需要在每个集群中部署监控代理

## 未来规划

1. 支持更多分布式组件的监控（限流器、队列等）
2. 提供更详细的事务链路分析
3. 支持多租户环境
4. 提供 REST API 和 SDK 供第三方系统集成
5. 支持告警规则自定义
6. 提供更丰富的数据可视化图表

## 许可证

Apache License 2.0
