package com.blindplate.service.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * 创建工作组请求
 */
@Data
public class CreateWorkGroupRequest {
    
    /**
     * 工作组名称
     */
    @NotBlank(message = "工作组名称不能为空")
    private String name;
    
    /**
     * 工作组编码
     */
    @NotBlank(message = "工作组编码不能为空")
    private String code;
    
    /**
     * 工作组描述
     */
    private String description;
    
    /**
     * 工作组类型：CONSTRUCTION-施工组，INSPECTION-验收组，SUPERVISION-监督组
     */
    @NotBlank(message = "工作组类型不能为空")
    private String type;
    
    /**
     * 所属组织ID
     */
    @NotBlank(message = "所属组织ID不能为空")
    private String organizationId;
    
    /**
     * 组长用户ID
     */
    @NotBlank(message = "组长用户ID不能为空")
    private String leaderId;
    
    /**
     * 专业类别：MECHANICAL-机械，ELECTRICAL-电气，INSTRUMENTATION-仪表等
     */
    private String specialty;
    
    /**
     * 资质等级：A-高级，B-中级，C-初级
     */
    private String qualificationLevel;
    
    /**
     * 初始成员用户ID列表
     */
    private List<String> memberUserIds;
}