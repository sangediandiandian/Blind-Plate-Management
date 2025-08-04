package com.blindplate.service.dto;

import lombok.Data;
import lombok.Builder;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDateTime;

/**
 * 盲板计划数据传输对象
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BlindPlatePlanDTO {
    
    /**
     * 主键ID
     */
    private String id;
    
    /**
     * 计划编号
     */
    private String planNo;
    
    /**
     * 工作包ID
     */
    private String workPackageId;
    
    /**
     * 关联的流程图元素ID
     */
    private String diagramElementId;
    
    /**
     * 关联的法兰副点位ID
     */
    private String flangePointId;
    
    /**
     * 盲板点位名称
     */
    private String blindPointName;
    
    /**
     * 盲板点位描述
     */
    private String blindPointDescription;
    
    /**
     * 操作类型：INSTALL-安装，REMOVE-拆除
     */
    private String operationType;
    
    /**
     * 盲板类型：8字盲板、平面插板等
     */
    private String blindPlateType;
    
    /**
     * 盲板规格
     */
    private String blindPlateSpec;
    
    /**
     * 管线编号
     */
    private String pipelineNo;
    
    /**
     * 管线规格
     */
    private String pipelineSpec;
    
    /**
     * 介质名称
     */
    private String mediumName;
    
    /**
     * 工作压力
     */
    private String workingPressure;
    
    /**
     * 工作温度
     */
    private String workingTemperature;
    
    /**
     * 计划开始时间
     */
    private LocalDateTime plannedStartTime;
    
    /**
     * 计划结束时间
     */
    private LocalDateTime plannedEndTime;
    
    /**
     * 优先级：HIGH-高，MEDIUM-中，LOW-低
     */
    private String priority;
    
    /**
     * 风险等级：HIGH-高风险，MEDIUM-中风险，LOW-低风险
     */
    private String riskLevel;
    
    /**
     * 安全注意事项
     */
    private String safetyNotes;
    
    /**
     * 作业要求
     */
    private String workRequirements;
    
    /**
     * 验收标准
     */
    private String acceptanceCriteria;
    
    /**
     * 二维码
     */
    private String qrCode;
    
    /**
     * 状态：DRAFT-草稿，APPROVED-已审批，IN_PROGRESS-进行中，COMPLETED-已完成
     */
    private String status;
    
    /**
     * 备注
     */
    private String remarks;
    
    /**
     * 创建时间
     */
    private LocalDateTime createdAt;
    
    /**
     * 更新时间
     */
    private LocalDateTime updatedAt;
    
    /**
     * 创建人
     */
    private String createdBy;
    
    /**
     * 更新人
     */
    private String updatedBy;
    
    /**
     * 关联的流程图元素信息
     */
    private DiagramElementDTO diagramElement;
    
    /**
     * 关联的法兰副点位信息
     */
    private FlangePointDTO flangePoint;
}