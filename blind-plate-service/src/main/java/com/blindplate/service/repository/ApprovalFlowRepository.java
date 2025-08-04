package com.blindplate.service.repository;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.blindplate.service.entity.ApprovalFlow;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 审批流程Repository
 */
@Mapper
public interface ApprovalFlowRepository extends BaseMapper<ApprovalFlow> {

    /**
     * 根据流程类型和组织ID查询审批流程
     */
    ApprovalFlow selectByFlowTypeAndOrganization(@Param("flowType") String flowType, 
                                                @Param("organizationId") String organizationId);

    /**
     * 查询组织下的所有审批流程
     */
    List<ApprovalFlow> selectByOrganizationId(@Param("organizationId") String organizationId);

    /**
     * 查询启用状态的审批流程
     */
    List<ApprovalFlow> selectActiveFlows(@Param("organizationId") String organizationId);
}