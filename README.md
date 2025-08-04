# 盲板管理系统 (Blind Plate Management System)

## 项目概述

盲板管理系统是一个基于Spring Boot的企业级工业安全管理平台，采用微服务架构设计，支持Web端和移动端双平台应用。

## 技术栈

- **后端框架**: Spring Boot 2.7.14
- **数据库**: PolarDB-PG (PostgreSQL 11+)
- **缓存**: Redis 6.0+
- **安全框架**: Spring Security + JWT
- **ORM框架**: MyBatis-Plus 3.5.3.1
- **构建工具**: Maven 3.6+
- **JDK版本**: Java 11

## 项目结构

```
blind-plate-management-system/
├── blind-plate-common/          # 通用组件模块
│   ├── src/main/java/
│   │   └── com/blindplate/common/
│   │       ├── exception/       # 异常类
│   │       ├── response/        # 响应结果类
│   │       └── util/           # 工具类
│   └── pom.xml
├── blind-plate-service/         # 业务服务模块
│   ├── src/main/java/
│   │   └── com/blindplate/service/
│   │       └── config/         # 配置类
│   └── pom.xml
├── blind-plate-web/            # Web管理端模块
│   ├── src/main/java/
│   │   └── com/blindplate/web/
│   │       ├── controller/     # 控制器
│   │       ├── security/       # 安全配置
│   │       └── exception/      # 异常处理
│   ├── src/main/resources/
│   │   └── application.yml     # 配置文件
│   └── pom.xml
├── blind-plate-mobile-api/     # 移动端API模块
│   ├── src/main/java/
│   │   └── com/blindplate/mobile/
│   │       ├── controller/     # 控制器
│   │       ├── security/       # 安全配置
│   │       └── exception/      # 异常处理
│   ├── src/main/resources/
│   │   └── application.yml     # 配置文件
│   └── pom.xml
└── pom.xml                     # 父级POM文件
```

## 核心功能模块

1. **统一异常处理**: 全局异常处理机制，支持业务异常、系统异常和集成异常
2. **JWT认证**: 基于JWT的无状态认证机制
3. **Spring Security**: 完整的安全框架集成
4. **数据库配置**: PolarDB-PG数据库连接和MyBatis-Plus配置
5. **Redis缓存**: Redis缓存配置和连接池管理
6. **日志框架**: 完整的日志配置和文件管理

## 环境要求

- JDK 11+
- Maven 3.6+
- PolarDB-PG 11+ 或 PostgreSQL 11+
- Redis 6.0+

## 快速开始

### 1. 环境准备

确保已安装并启动以下服务：
- PostgreSQL数据库
- Redis服务

### 2. 数据库配置

创建数据库：
```sql
CREATE DATABASE blind_plate_db;
CREATE USER blind_plate_user WITH PASSWORD 'blind_plate_pass';
GRANT ALL PRIVILEGES ON DATABASE blind_plate_db TO blind_plate_user;
```

### 3. 配置文件

根据实际环境修改配置文件中的数据库和Redis连接信息：
- `blind-plate-web/src/main/resources/application.yml`
- `blind-plate-mobile-api/src/main/resources/application.yml`

### 4. 编译项目

```bash
mvn clean compile
```

### 5. 启动应用

启动Web端：
```bash
cd blind-plate-web
mvn spring-boot:run
```

启动移动端API：
```bash
cd blind-plate-mobile-api
mvn spring-boot:run
```

### 6. 验证部署

- Web端健康检查: http://localhost:8080/blind-plate-web/api/health
- 移动端健康检查: http://localhost:8081/blind-plate-mobile/api/health

## 配置说明

### 数据库配置
- 支持连接池配置
- 自动驼峰命名转换
- 逻辑删除支持

### Redis配置
- 连接池配置
- JSON序列化支持
- 超时和重试机制

### JWT配置
- 可配置密钥和过期时间
- 支持环境变量覆盖

### 日志配置
- 分级日志输出
- 文件滚动和归档
- 可配置日志级别

## 开发规范

1. **包命名**: 统一使用 `com.blindplate` 作为根包名
2. **异常处理**: 使用统一的异常类和全局异常处理器
3. **响应格式**: 使用统一的 `Result<T>` 响应格式
4. **安全认证**: 所有API接口都需要JWT认证（除了登录和健康检查）
5. **代码注释**: 所有类和方法都需要添加中文注释

## 后续开发

当前完成了项目的基础架构搭建，包括：
- ✅ 多模块项目结构
- ✅ PolarDB-PG数据库配置
- ✅ Redis缓存配置
- ✅ Spring Security和JWT认证
- ✅ 统一异常处理和日志框架

下一步需要实现具体的业务功能模块。