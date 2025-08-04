package com.blindplate.service.repository;

import com.blindplate.service.entity.PhotoAnnotation;
import java.util.List;

/**
 * 照片标注Repository接口
 */
public interface PhotoAnnotationRepository {
    
    /**
     * 插入照片标注
     */
    void insert(PhotoAnnotation photoAnnotation);
    
    /**
     * 批量插入照片标注
     */
    void batchInsert(List<PhotoAnnotation> photoAnnotations);
    
    /**
     * 根据ID查询照片标注
     */
    PhotoAnnotation selectById(String id);
    
    /**
     * 更新照片标注
     */
    void updateById(PhotoAnnotation photoAnnotation);
    
    /**
     * 根据ID删除照片标注
     */
    void deleteById(String id);
    
    /**
     * 根据照片ID查询标注列表
     */
    List<PhotoAnnotation> findByPhotoId(String photoId);
    
    /**
     * 根据照片ID删除标注
     */
    void deleteByPhotoId(String photoId);
    
    /**
     * 根据标注类型查询标注列表
     */
    List<PhotoAnnotation> findByAnnotationType(String annotationType);
    
    /**
     * 根据目标对象类型和ID查询标注列表
     */
    List<PhotoAnnotation> findByTargetObject(String targetObjectType, String targetObjectId);
    
    /**
     * 根据创建人查询标注列表
     */
    List<PhotoAnnotation> findByCreatedBy(String createdBy);
    
    /**
     * 查询所有照片标注
     */
    List<PhotoAnnotation> selectList();
}