package com.blindplate.service.repository;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.blindplate.service.entity.PersonnelQualification;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDate;
import java.util.List;

/**
 * 人员资质Repository
 */
@Mapper
public interface PersonnelQualificationRepository extends BaseMapper<PersonnelQualification> {
    
    /**
     * 根据用户ID查询资质列表
     * 
     * @param userId 用户ID
     * @return 资质列表
     */
    List<PersonnelQualification> findByUserId(@Param("userId") String userId);
    
    /**
     * 根据资质类型查询资质列表
     * 
     * @param qualificationType 资质类型
     * @return 资质列表
     */
    List<PersonnelQualification> findByQualificationType(@Param("qualificationType") String qualificationType);
    
    /**
     * 根据适用专业查询资质列表
     * 
     * @param applicableSpecialty 适用专业
     * @return 资质列表
     */
    List<PersonnelQualification> findByApplicableSpecialty(@Param("applicableSpecialty") String applicableSpecialty);
    
    /**
     * 根据适用作业类型查询资质列表
     * 
     * @param applicableWorkType 适用作业类型
     * @return 资质列表
     */
    List<PersonnelQualification> findByApplicableWorkType(@Param("applicableWorkType") String applicableWorkType);
    
    /**
     * 查询即将过期的资质列表
     * 
     * @param days 天数（多少天内过期）
     * @return 资质列表
     */
    List<PersonnelQualification> findExpiringSoon(@Param("days") int days);
    
    /**
     * 查询已过期的资质列表
     * 
     * @return 资质列表
     */
    List<PersonnelQualification> findExpired();
    
    /**
     * 验证用户是否具有指定资质
     * 
     * @param userId 用户ID
     * @param qualificationType 资质类型
     * @param applicableSpecialty 适用专业
     * @param applicableWorkType 适用作业类型
     * @return 是否具有资质
     */
    boolean hasValidQualification(@Param("userId") String userId,
                                  @Param("qualificationType") String qualificationType,
                                  @Param("applicableSpecialty") String applicableSpecialty,
                                  @Param("applicableWorkType") String applicableWorkType);
    
    /**
     * 根据用户ID和资质类型查询有效资质
     * 
     * @param userId 用户ID
     * @param qualificationType 资质类型
     * @return 资质列表
     */
    List<PersonnelQualification> findValidQualificationsByUserIdAndType(@Param("userId") String userId,
                                                                         @Param("qualificationType") String qualificationType);
}