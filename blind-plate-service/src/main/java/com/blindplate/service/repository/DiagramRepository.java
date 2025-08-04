package com.blindplate.service.repository;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.blindplate.service.entity.Diagram;
import org.apache.ibatis.annotations.Mapper;

/**
 * 流程图数据访问接口
 */
@Mapper
public interface DiagramRepository extends BaseMapper<Diagram> {
}