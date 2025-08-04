package com.blindplate.service.repository;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.blindplate.service.entity.PersonnelAssignment;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 人员指派Repository
 */
@Mapper
public interface PersonnelAssignmentRepository extends BaseMapper<PersonnelAssignment> {
    
    /**
     * 根据盲板计划ID查询指派列表
     * 
     * @param blindPlatePlanId 盲板计划ID
     * @return 指派列表
     */
    List<PersonnelAssignment> findByBlindPlatePlanId(@Param("blindPlatePlanId") String blindPlatePlanId);
    
    /**
     * 根据工作包ID查询指派列表
     * 
     * @param workPackageId 工作包ID
     * @return 指派列表
     */
    List<PersonnelAssignment> findByWorkPackageId(@Param("workPackageId") String workPackageId);
    
    /**
     * 根据被指派用户ID查询指派列表
     * 
     * @param assignedUserId 被指派用户ID
     * @return 指派列表
     */
    List<PersonnelAssignment> findByAssignedUserId(@Param("assignedUserId") String assignedUserId);
    
    /**
     * 根据工作组ID查询指派列表
     * 
     * @param workGroupId 工作组ID
     * @return 指派列表
     */
    List<PersonnelAssignment> findByWorkGroupId(@Param("workGroupId") String workGroupId);
    
    /**
     * 根据指派类型查询指派列表
     * 
     * @param assignmentType 指派类型
     * @return 指派列表
     */
    List<PersonnelAssignment> findByAssignmentType(@Param("assignmentType") String assignmentType);
    
    /**
     * 根据状态查询指派列表
     * 
     * @param status 状态
     * @return 指派列表
     */
    List<PersonnelAssignment> findByStatus(@Param("status") String status);
    
    /**
     * 检查用户是否已被指派到指定计划
     * 
     * @param blindPlatePlanId 盲板计划ID
     * @param assignedUserId 被指派用户ID
     * @param assignmentType 指派类型
     * @return 是否已指派
     */
    boolean existsByBlindPlatePlanIdAndAssignedUserIdAndAssignmentType(
            @Param("blindPlatePlanId") String blindPlatePlanId,
            @Param("assignedUserId") String assignedUserId,
            @Param("assignmentType") String assignmentType);
    
    /**
     * 批量插入人员指派
     * 
     * @param assignments 指派列表
     * @return 插入数量
     */
    int batchInsert(@Param("assignments") List<PersonnelAssignment> assignments);
}