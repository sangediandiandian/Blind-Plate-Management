package com.blindplate.service.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 盲板台账实体
 * 用于管理盲板的使用记录和状态跟踪
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("blind_plate_ledger")
public class BlindPlateLedger {
    
    /**
     * 主键ID
     */
    @TableId(value = "id", type = IdType.ASSIGN_UUID)
    private String id;
    
    /**
     * 台账编号
     */
    @TableField("ledger_no")
    private String ledgerNo;
    
    /**
     * 关联的法兰副点位ID
     */
    @TableField("flange_point_id")
    private String flangePointId;
    
    /**
     * 关联的盲板ID
     */
    @TableField("blind_plate_id")
    private String blindPlateId;
    
    /**
     * 所属组织ID
     */
    @TableField("organization_id")
    private String organizationId;
    
    /**
     * 台账类型：在线盲板总台账、8字盲板台账、平面插板台账
     */
    @TableField("ledger_type")
    private String ledgerType;
    
    /**
     * 当前操作状态：已安装、已拆除、待安装、待拆除
     */
    @TableField("operation_status")
    private String operationStatus;
    
    /**
     * 安装时间
     */
    @TableField("install_time")
    private LocalDateTime installTime;
    
    /**
     * 安装人员
     */
    @TableField("install_person")
    private String installPerson;
    
    /**
     * 拆除时间
     */
    @TableField("remove_time")
    private LocalDateTime removeTime;
    
    /**
     * 拆除人员
     */
    @TableField("remove_person")
    private String removePerson;
    
    /**
     * 关联的工作包ID
     */
    @TableField("work_package_id")
    private String workPackageId;
    
    /**
     * 关联的作业计划ID
     */
    @TableField("operation_plan_id")
    private String operationPlanId;
    
    /**
     * 操作类型：安装、拆除
     */
    @TableField("operation_type")
    private String operationType;
    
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
     * 验收状态：待验收、已验收、验收不通过
     */
    @TableField("acceptance_status")
    private String acceptanceStatus;
    
    /**
     * 验收人员
     */
    @TableField("acceptance_person")
    private String acceptancePerson;
    
    /**
     * 验收时间
     */
    @TableField("acceptance_time")
    private LocalDateTime acceptanceTime;
    
    /**
     * 验收备注
     */
    @TableField("acceptance_remarks")
    private String acceptanceRemarks;
    
    /**
     * 二维码
     */
    @TableField("qr_code")
    private String qrCode;
    
    /**
     * 备注
     */
    @TableField("remarks")
    private String remarks;
    
    /**
     * 状态：1-启用，0-禁用
     */
    @TableField("status")
    private Integer status;
    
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
     * 关联的法兰副点位信息（非数据库字段）
     */
    @TableField(exist = false)
    private FlangePoint flangePoint;
    
    /**
     * 关联的盲板信息（非数据库字段）
     */
    @TableField(exist = false)
    private BlindPlate blindPlate;
    
    /**
     * 所属组织信息（非数据库字段）
     */
    @TableField(exist = false)
    private Organization organization;
}