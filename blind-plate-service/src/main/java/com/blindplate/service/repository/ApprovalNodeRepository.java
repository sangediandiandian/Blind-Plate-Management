package com.blindplate.service.repository;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.blindplate.service.entity.ApprovalNode;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 审批节点Repository
 */
@Mapper
public interface ApprovalNodeRepository extends BaseMapper<ApprovalNode> {

    /**
     * 根据流程ID查询审批节点
     */
    List<ApprovalNode> selectByFlowId(@Param("flowId") String flowId);

    /**
     * 查询下一个审批节点
     */
    ApprovalNode selectNextNode(@Param("flowId") String flowId, @Param("currentOrder") Integer currentOrder);

    /**
     * 查询第一个审批节点
     */
    ApprovalNode selectFirstNode(@Param("flowId") String flowId);
}