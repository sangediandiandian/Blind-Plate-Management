package com.blindplate.service.repository;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.blindplate.service.entity.ApprovalRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 审批记录Repository
 */
@Mapper
public interface ApprovalRecordRepository extends BaseMapper<ApprovalRecord> {

    /**
     * 根据审批实例ID查询审批记录
     */
    List<ApprovalRecord> selectByInstanceId(@Param("instanceId") String instanceId);

    /**
     * 查询用户的审批历史
     */
    List<ApprovalRecord> selectByApprover(@Param("approverId") String approverId);

    /**
     * 查询节点的审批记录
     */
    List<ApprovalRecord> selectByNodeId(@Param("nodeId") String nodeId);
}