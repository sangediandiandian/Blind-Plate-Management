package com.blindplate.service.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 盲板计划实体
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("blind_plate_plan")
public class BlindPlatePlan {
    
    /**
     * 主键ID
     */
    @TableId(value = "id", type = IdType.ASSIGN_UUID)
    private String id;
    
    /**
     * 计划编号
     */
    @TableField("plan_no")
    private String planNo;
    
    /**
     * 工作包ID
     */
    @TableField("work_package_id")
    private String workPackageId;
    
    /**
     * 关联的流程图元素ID
     */
    @TableField("diagram_element_id")
    private String diagramElementId;
    
    /**
     * 关联的法兰副点位ID
     */
    @TableField("flange_point_id")
    private String flangePointId;
    
    /**
     * 盲板点位名称
     */
    @TableField("blind_point_name")
    private String blindPointName;
    
    /**
     * 盲板点位描述
     */
    @TableField("blind_point_description")
    private String blindPointDescription;
    
    /**
     * 操作类型：INSTALL-安装，REMOVE-拆除
     */
    @TableField("operation_type")
    private String operationType;
    
    /**
     * 盲板类型：8字盲板、平面插板等
     */
    @TableField("blind_plate_type")
    private String blindPlateType;
    
    /**
     * 盲板规格
     */
    @TableField("blind_plate_spec")
    private String blindPlateSpec;
    
    /**
     * 管线编号
     */
    @TableField("pipeline_no")
    private String pipelineNo;
    
    /**
     * 管线规格
     */
    @TableField("pipeline_spec")
    private String pipelineSpec;
    
    /**
     * 介质名称
     */
    @TableField("medium_name")
    private String mediumName;
    
    /**
     * 工作压力
     */
    @TableField("working_pressure")
    private String workingPressure;
    
    /**
     * 工作温度
     */
    @TableField("working_temperature")
    private String workingTemperature;
    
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
     * 安全注意事项
     */
    @TableField("safety_notes")
    private String safetyNotes;
    
    /**
     * 作业要求
     */
    @TableField("work_requirements")
    private String workRequirements;
    
    /**
     * 验收标准
     */
    @TableField("acceptance_criteria")
    private String acceptanceCriteria;
    
    /**
     * 二维码
     */
    @TableField("qr_code")
    private String qrCode;
    
    /**
     * 状态：DRAFT-草稿，APPROVED-已审批，IN_PROGRESS-进行中，COMPLETED-已完成
     */
    @TableField("status")
    private String status;
    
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
     * 关联的工作包信息（非数据库字段）
     */
    @TableField(exist = false)
    private WorkPackage workPackage;
    
    /**
     * 关联的流程图元素信息（非数据库字段）
     */
    @TableField(exist = false)
    private DiagramElement diagramElement;
    
    /**
     * 关联的法兰副点位信息（非数据库字段）
     */
    @TableField(exist = false)
    private FlangePoint flangePoint;
}