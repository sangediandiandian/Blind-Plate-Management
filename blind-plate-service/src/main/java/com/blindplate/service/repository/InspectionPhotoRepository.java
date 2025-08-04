package com.blindplate.service.repository;

import com.blindplate.service.entity.InspectionPhoto;
import java.util.List;

/**
 * 验收照片Repository接口
 */
public interface InspectionPhotoRepository {
    
    /**
     * 插入验收照片
     */
    void insert(InspectionPhoto inspectionPhoto);
    
    /**
     * 批量插入验收照片
     */
    void batchInsert(List<InspectionPhoto> inspectionPhotos);
    
    /**
     * 根据ID查询验收照片
     */
    InspectionPhoto selectById(String id);
    
    /**
     * 更新验收照片
     */
    void updateById(InspectionPhoto inspectionPhoto);
    
    /**
     * 根据ID删除验收照片
     */
    void deleteById(String id);
    
    /**
     * 根据验收记录ID查询照片列表
     */
    List<InspectionPhoto> findByInspectionRecordId(String inspectionRecordId);
    
    /**
     * 根据验收记录ID删除照片
     */
    void deleteByInspectionRecordId(String inspectionRecordId);
    
    /**
     * 根据文件名查询照片
     */
    InspectionPhoto findByFileName(String fileName);
    
    /**
     * 查询所有验收照片
     */
    List<InspectionPhoto> selectList();
}