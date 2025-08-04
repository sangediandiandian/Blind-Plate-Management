package com.blindplate.service.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 工作包实体
 * 用于管理盲板抽堵作业的工作包
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("work_package")
public class WorkPackage {
    
    /**
     * 主键ID
     */
    @TableId(value = "id", type = IdType.ASSIGN_UUID)
    private String id;
    
    /**
     * 工作包名称
     */
    @TableField("name")
    private String name;
    
    /**
     * 工作包编号
     */
    @TableField("package_no")
    private String packageNo;
    
    /**
     * 工作包类型：DAILY-日常维护，MAINTENANCE-大修，EMERGENCY-紧急抢修
     */
    @TableField("package_type")
    private String packageType;
    
    /**
     * 所属组织ID
     */
    @TableField("organization_id")
    private String organizationId;
    
    /**
     * 关联流程图ID
     */
    @TableField("diagram_id")
    private String diagramId;
    
    /**
     * 工作包描述
     */
    @TableField("description")
    private String description;
    
    /**
     * 计划开始时间
     */
    @TableField("planned_start_time")
    private LocalDateTime plannedStartTime;
    
    /**
     * 计划结束时间
     */
    @TableField("planned_end_time")
    private LocalDateTime plannedEndTime;
    
    /**
     * 实际开始时间
     */
    @TableField("actual_start_time")
    private LocalDateTime actualStartTime;
    
    /**
     * 实际结束时间
     */
    @TableField("actual_end_time")
    private LocalDateTime actualEndTime;
    
    /**
     * 工作包状态：DRAFT-草稿，SUBMITTED-已提交，APPROVED-已审批，IN_PROGRESS-进行中，COMPLETED-已完成，CANCELLED-已取消
     */
    @TableField("status")
    private String status;
    
    /**
     * 审批状态：PENDING-待审批，APPROVED-已审批，REJECTED-已驳回
     */
    @TableField("approval_status")
    private String approvalStatus;
    
    /**
     * 负责人ID
     */
    @TableField("responsible_person_id")
    private String responsiblePersonId;
    
    /**
     * 负责人姓名
     */
    @TableField("responsible_person_name")
    private String responsiblePersonName;
    
    /**
     * 施工单位
     */
    @TableField("construction_unit")
    private String constructionUnit;
    
    /**
     * 优先级：HIGH-高，MEDIUM-中，LOW-低
     */
    @TableField("priority")
    private String priority;
    
    /**
     * 风险等级：HIGH-高风险，MEDIUM-中风险，LOW-低风险
     */
    @TableField("risk_level")
    private String riskLevel;
    
    /**
     * 模板ID（如果基于模板创建）
     */
    @TableField("template_id")
    private String templateId;
    
    /**
     * 备注
     */
    @TableField("remarks")
    private String remarks;
    
    /**
     * 创建时间
     */
    @TableField(value = "created_at", fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
    
    /**
     * 更新时间
     */
    @TableField(value = "updated_at", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
    
    /**
     * 创建人
     */
    @TableField("created_by")
    private String createdBy;
    
    /**
     * 更新人
     */
    @TableField("updated_by")
    private String updatedBy;
    
    /**
     * 逻辑删除标识：0-未删除，1-已删除
     */
    @TableLogic
    @TableField("deleted")
    private Integer deleted;
    
    /**
     * 关联的盲板计划列表（非数据库字段）
     */
    @TableField(exist = false)
    private List<BlindPlateLedger> blindPlatePlans;
    
    /**
     * 所属组织信息（非数据库字段）
     */
    @TableField(exist = false)
    private Organization organization;
    
    /**
     * 关联的流程图信息（非数据库字段）
     */
    @TableField(exist = false)
    private Diagram diagram;
    
    /**
     * 负责人信息（非数据库字段）
     */
    @TableField(exist = false)
    private User responsiblePerson;
}