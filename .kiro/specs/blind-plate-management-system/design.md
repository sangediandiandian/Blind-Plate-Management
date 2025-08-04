# 设计文档

## 概述

盲板管理系统是一个基于SOA架构的企业级工业安全管理平台，采用前后端分离的B/S架构设计，支持Web端和移动端双平台应用。系统通过微服务架构实现各功能模块的解耦，确保系统的可扩展性和可维护性。

## 架构设计

### 整体架构

```mermaid
graph TB
    subgraph "前端层"
        A[Web管理端] 
        B[移动APP端]
    end
    
    subgraph "网关层"
        C[API网关]
        D[认证服务]
    end
    
    subgraph "应用服务层"
        E[流程图服务]
        F[台账管理服务]
        G[方案编制服务]
        H[审批流程服务]
        I[作业管控服务]
        J[看板服务]
        K[文件服务]
    end
    
    subgraph "数据层"
        L[PolarDB-PG主库]
        M[Redis缓存]
        N[文件存储]
    end
    
    subgraph "集成层"
        O[作业票系统接口]
        P[视频系统接口]
        Q[工艺技术平台接口]
    end
    
    A --> C
    B --> C
    C --> D
    C --> E
    C --> F
    C --> G
    C --> H
    C --> I
    C --> J
    C --> K
    
    E --> L
    F --> L
    G --> L
    H --> L
    I --> L
    J --> M
    K --> N
    
    H --> O
    I --> P
    E --> Q
```

### 技术栈选择

**后端技术栈：**
- 框架：Spring Boot 2.7+ (Java 11)
- 数据库：PolarDB-PG 11+
- 缓存：Redis 6.0+
- 消息队列：RabbitMQ 3.8+
- 文件存储：MinIO/阿里云OSS
- 图形处理：Apache Batik (SVG处理)

**前端技术栈：**
- Web端：Vue 3 + TypeScript + Element Plus
- 移动端：Flutter 3.0+ (支持Android 11+)
- 图形绘制：Fabric.js / Konva.js
- 地图组件：自研矢量图编辑器

## 组件和接口设计

### 核心服务组件

#### 1. 流程图服务 (ProcessDiagramService)

**职责：** 处理工艺流程图的绘制、存储、转换和管理

**主要接口：**
```java
public interface ProcessDiagramService {
    // 创建流程图
    DiagramDTO createDiagram(CreateDiagramRequest request);
    
    // 保存矢量图数据
    void saveDiagramData(String diagramId, String svgData);
    
    // 转换为PDF
    byte[] convertToPdf(String diagramId);
    
    // 图元关联设备数据
    void linkElementToEquipment(String elementId, String equipmentId);
    
    // 获取流程图库
    List<DiagramTreeNode> getDiagramLibrary(String organizationId);
}
```

#### 2. 台账管理服务 (LedgerService)

**职责：** 管理各类盲板台账数据

**主要接口：**
```java
public interface LedgerService {
    // 法兰副点位台账管理
    List<FlangePointDTO> getFlangePoints(QueryRequest request);
    void importFlangePoints(List<FlangePointDTO> points);
    
    // 盲板台账管理
    List<BlindPlateDTO> getBlindPlates(QueryRequest request);
    void updateBlindPlateStatus(String plateId, PlateStatus status);
    
    // 台账与流程图关联
    void linkLedgerToDiagram(String ledgerId, String diagramId);
}
```

#### 3. 方案编制服务 (SchemeService)

**职责：** 处理盲板抽堵方案的编制和管理

**主要接口：**
```java
public interface SchemeService {
    // 创建工作包
    WorkPackageDTO createWorkPackage(CreateWorkPackageRequest request);
    
    // 生成盲板计划
    List<BlindPlatePlanDTO> generatePlanFromDiagram(String diagramId);
    
    // 二维码生成
    List<QRCodeDTO> generateQRCodes(String workPackageId);
    
    // 图元映射管理
    void mapElementToPlan(String elementId, String planId);
}
```

#### 4. 审批流程服务 (ApprovalService)

**职责：** 处理各类审批流程

**主要接口：**
```java
public interface ApprovalService {
    // 提交审批
    String submitApproval(SubmitApprovalRequest request);
    
    // 处理审批
    void processApproval(String approvalId, ApprovalAction action);
    
    // 获取待办事项
    List<PendingTaskDTO> getPendingTasks(String userId);
    
    // 发送审批通知
    void sendApprovalNotification(String approvalId);
}
```

#### 5. 作业管控服务 (OperationControlService)

**职责：** 现场作业过程的管控和跟踪

**主要接口：**
```java
public interface OperationControlService {
    // 配置验收模板
    void configureInspectionTemplate(InspectionTemplateDTO template);
    
    // 指派作业人员
    void assignWorkers(String planId, List<WorkerAssignmentDTO> assignments);
    
    // 现场验收
    void submitInspection(InspectionRecordDTO record);
    
    // 生成确认表
    byte[] generateConfirmationReport(String workPackageId);
}
```

### 数据模型设计

#### 核心实体关系

```mermaid
erDiagram
    ORGANIZATION ||--o{ DIAGRAM : contains
    DIAGRAM ||--o{ DIAGRAM_ELEMENT : contains
    DIAGRAM_ELEMENT ||--o{ BLIND_PLATE_PLAN : generates
    
    WORK_PACKAGE ||--o{ BLIND_PLATE_PLAN : contains
    BLIND_PLATE_PLAN ||--o{ OPERATION_RECORD : tracks
    
    USER ||--o{ APPROVAL_RECORD : processes
    WORK_PACKAGE ||--o{ APPROVAL_RECORD : requires
    
    FLANGE_POINT ||--o{ BLIND_PLATE_LEDGER : references
    BLIND_PLATE_LEDGER ||--o{ OPERATION_RECORD : updates
    
    ORGANIZATION {
        string id PK
        string name
        string parent_id FK
        string type
        datetime created_at
    }
    
    DIAGRAM {
        string id PK
        string name
        string organization_id FK
        string svg_data
        string pdf_url
        string type
        datetime created_at
    }
    
    WORK_PACKAGE {
        string id PK
        string name
        string organization_id FK
        string type
        string status
        datetime created_at
    }
    
    BLIND_PLATE_PLAN {
        string id PK
        string work_package_id FK
        string flange_point_id FK
        string operation_type
        string qr_code
        string status
        datetime planned_time
    }
```

## 错误处理

### 异常分类和处理策略

1. **业务异常 (BusinessException)**
   - 数据验证失败
   - 业务规则违反
   - 状态转换错误

2. **系统异常 (SystemException)**
   - 数据库连接失败
   - 外部服务调用失败
   - 文件处理错误

3. **集成异常 (IntegrationException)**
   - 第三方系统接口调用失败
   - 数据格式不匹配
   - 认证授权失败

### 错误处理机制

```java
@ControllerAdvice
public class GlobalExceptionHandler {
    
    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ErrorResponse> handleBusinessException(BusinessException e) {
        return ResponseEntity.badRequest()
            .body(ErrorResponse.builder()
                .code(e.getErrorCode())
                .message(e.getMessage())
                .timestamp(LocalDateTime.now())
                .build());
    }
    
    @ExceptionHandler(SystemException.class)
    public ResponseEntity<ErrorResponse> handleSystemException(SystemException e) {
        // 记录详细错误日志
        log.error("System error occurred", e);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
            .body(ErrorResponse.builder()
                .code("SYSTEM_ERROR")
                .message("系统内部错误，请稍后重试")
                .build());
    }
}
```

## 测试策略

### 测试层次

1. **单元测试**
   - 服务层业务逻辑测试
   - 工具类和算法测试
   - 覆盖率要求：≥80%

2. **集成测试**
   - 数据库操作测试
   - 外部系统接口测试
   - 消息队列测试

3. **端到端测试**
   - 完整业务流程测试
   - 用户界面自动化测试
   - 性能和负载测试

### 测试工具和框架

- **后端测试：** JUnit 5 + Mockito + TestContainers
- **前端测试：** Jest + Vue Test Utils
- **API测试：** Postman + Newman
- **性能测试：** JMeter
- **移动端测试：** Flutter Integration Test

### 关键测试场景

1. **流程图绘制和转换**
   - SVG数据的正确性验证
   - PDF转换质量测试
   - 大型流程图性能测试

2. **并发操作测试**
   - 200用户并发访问测试
   - 数据一致性验证
   - 锁机制有效性测试

3. **移动端兼容性测试**
   - Android 11+版本兼容性
   - 不同屏幕尺寸适配
   - 离线功能测试

4. **集成接口测试**
   - 作业票系统对接测试
   - 视频系统集成测试
   - 统一认证集成测试