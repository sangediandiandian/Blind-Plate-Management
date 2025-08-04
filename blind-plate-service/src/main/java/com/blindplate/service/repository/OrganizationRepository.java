package com.blindplate.service.repository;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.blindplate.service.entity.Organization;
import org.apache.ibatis.annotations.Mapper;

/**
 * 组织架构数据访问接口
 */
@Mapper
public interface OrganizationRepository extends BaseMapper<Organization> {
}