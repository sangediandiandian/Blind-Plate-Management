package com.blindplate.service.repository;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.blindplate.service.entity.ApprovalInstance;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 审批实例Repository
 */
@Mapper
public interface ApprovalInstanceRepository extends BaseMapper<ApprovalInstance> {

    /**
     * 根据业务对象查询审批实例
     */
    ApprovalInstance selectByBusinessId(@Param("businessId") String businessId, 
                                       @Param("businessType") String businessType);

    /**
     * 查询用户的待办审批
     */
    List<ApprovalInstance> selectPendingByApprover(@Param("approverId") String approverId);

    /**
     * 查询用户申请的审批实例
     */
    List<ApprovalInstance> selectByApplicant(@Param("applicantId") String applicantId);

    /**
     * 查询超时的审批实例
     */
    List<ApprovalInstance> selectTimeoutInstances();

    /**
     * 统计待审批数量
     */
    Long countPendingByApprover(@Param("approverId") String approverId);
}