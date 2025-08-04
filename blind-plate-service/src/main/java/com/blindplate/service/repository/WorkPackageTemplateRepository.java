package com.blindplate.service.repository;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.blindplate.service.dto.WorkPackageQueryRequest;
import com.blindplate.service.entity.WorkPackageTemplate;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 工作包模板数据访问接口
 */
@Mapper
public interface WorkPackageTemplateRepository extends BaseMapper<WorkPackageTemplate> {
    
    /**
     * 分页查询工作包模板（带关联信息）
     * @param page 分页参数
     * @param request 查询条件
     * @return 分页结果
     */
    IPage<WorkPackageTemplate> selectTemplatesWithDetails(Page<WorkPackageTemplate> page, @Param("request") WorkPackageQueryRequest request);
    
    /**
     * 根据组织ID查询可用的模板列表
     * @param organizationId 组织ID
     * @param templateType 模板类型（可选）
     * @return 模板列表
     */
    List<WorkPackageTemplate> selectAvailableTemplates(@Param("organizationId") String organizationId, 
                                                       @Param("templateType") String templateType);
    
    /**
     * 根据模板类型查询模板列表
     * @param templateType 模板类型
     * @return 模板列表
     */
    List<WorkPackageTemplate> selectByTemplateType(@Param("templateType") String templateType);
    
    /**
     * 根据模板编号查询模板
     * @param templateNo 模板编号
     * @return 模板
     */
    WorkPackageTemplate selectByTemplateNo(@Param("templateNo") String templateNo);
    
    /**
     * 增加模板使用次数
     * @param templateId 模板ID
     * @return 更新行数
     */
    int incrementUsageCount(@Param("templateId") String templateId);
    
    /**
     * 获取最受欢迎的模板列表
     * @param organizationId 组织ID
     * @param limit 限制数量
     * @return 模板列表
     */
    List<WorkPackageTemplate> selectPopularTemplates(@Param("organizationId") String organizationId, 
                                                     @Param("limit") Integer limit);
    
    /**
     * 生成模板编号
     * @param templateType 模板类型
     * @param organizationId 组织ID
     * @return 模板编号
     */
    String generateTemplateNo(@Param("templateType") String templateType, @Param("organizationId") String organizationId);
}