package com.blindplate.service.repository;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.blindplate.service.entity.WorkGroupMember;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 工作组成员Repository
 */
@Mapper
public interface WorkGroupMemberRepository extends BaseMapper<WorkGroupMember> {
    
    /**
     * 根据工作组ID查询成员列表
     * 
     * @param workGroupId 工作组ID
     * @return 成员列表
     */
    List<WorkGroupMember> findByWorkGroupId(@Param("workGroupId") String workGroupId);
    
    /**
     * 根据用户ID查询所属工作组列表
     * 
     * @param userId 用户ID
     * @return 工作组成员列表
     */
    List<WorkGroupMember> findByUserId(@Param("userId") String userId);
    
    /**
     * 根据工作组ID和用户ID查询成员信息
     * 
     * @param workGroupId 工作组ID
     * @param userId 用户ID
     * @return 成员信息
     */
    WorkGroupMember findByWorkGroupIdAndUserId(@Param("workGroupId") String workGroupId, @Param("userId") String userId);
    
    /**
     * 根据工作组ID删除所有成员
     * 
     * @param workGroupId 工作组ID
     * @return 删除数量
     */
    int deleteByWorkGroupId(@Param("workGroupId") String workGroupId);
    
    /**
     * 批量插入工作组成员
     * 
     * @param members 成员列表
     * @return 插入数量
     */
    int batchInsert(@Param("members") List<WorkGroupMember> members);
}