package com.blindplate.web.controller;

import com.blindplate.service.service.OperationControlService;
import com.blindplate.service.dto.*;
import com.blindplate.common.response.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 现场验收控制器
 */
@RestController
@RequestMapping("/api/inspection")
public class InspectionController {
    
    @Autowired
    private OperationControlService operationControlService;
    
    /**
     * 提交现场验收记录
     */
    @PostMapping("/submit")
    public Result<InspectionRecordDTO> submitInspection(@RequestBody SubmitInspectionRequest request) {
        return operationControlService.submitInspection(request);
    }
    
    /**
     * 根据ID查询验收记录
     */
    @GetMapping("/{inspectionRecordId}")
    public Result<InspectionRecordDTO> getInspectionRecord(@PathVariable String inspectionRecordId) {
        return operationControlService.getInspectionRecord(inspectionRecordId);
    }
    
    /**
     * 根据盲板计划ID查询验收记录列表
     */
    @GetMapping("/plan/{blindPlatePlanId}")
    public Result<List<InspectionRecordDTO>> getInspectionRecordsByPlan(@PathVariable String blindPlatePlanId) {
        return operationControlService.getInspectionRecordsByPlan(blindPlatePlanId);
    }
    
    /**
     * 根据工作包ID查询验收记录列表
     */
    @GetMapping("/work-package/{workPackageId}")
    public Result<List<InspectionRecordDTO>> getInspectionRecordsByWorkPackage(@PathVariable String workPackageId) {
        return operationControlService.getInspectionRecordsByWorkPackage(workPackageId);
    }
    
    /**
     * 根据验收人员ID查询验收记录列表
     */
    @GetMapping("/inspector/{inspectorUserId}")
    public Result<List<InspectionRecordDTO>> getInspectionRecordsByInspector(@PathVariable String inspectorUserId) {
        return operationControlService.getInspectionRecordsByInspector(inspectorUserId);
    }
    
    /**
     * 验证电子签名
     */
    @PostMapping("/validate-signature")
    public Result<Boolean> validateElectronicSignature(@RequestBody ValidateSignatureRequest request) {
        return operationControlService.validateElectronicSignature(
            request.getSignatureData(), 
            request.getUserId(), 
            request.getDeviceInfo()
        );
    }
    
    /**
     * 更新验收记录状态
     */
    @PutMapping("/{inspectionRecordId}/status")
    public Result<Void> updateInspectionRecordStatus(@PathVariable String inspectionRecordId, 
                                                    @RequestBody UpdateStatusRequest request) {
        return operationControlService.updateInspectionRecordStatus(inspectionRecordId, request.getStatus());
    }
    
    /**
     * 删除验收记录
     */
    @DeleteMapping("/{inspectionRecordId}")
    public Result<Void> deleteInspectionRecord(@PathVariable String inspectionRecordId) {
        return operationControlService.deleteInspectionRecord(inspectionRecordId);
    }
    
    /**
     * 根据二维码查询验收记录
     */
    @GetMapping("/qr-code/{qrCode}")
    public Result<InspectionRecordDTO> getInspectionRecordByQrCode(@PathVariable String qrCode) {
        return operationControlService.getInspectionRecordByQrCode(qrCode);
    }
    
    /**
     * 添加照片标注
     */
    @PostMapping("/photo/{photoId}/annotation")
    public Result<PhotoAnnotationDTO> addPhotoAnnotation(@PathVariable String photoId, 
                                                        @RequestBody PhotoAnnotationDTO annotation) {
        return operationControlService.addPhotoAnnotation(photoId, annotation);
    }
    
    /**
     * 更新照片标注
     */
    @PutMapping("/annotation/{annotationId}")
    public Result<PhotoAnnotationDTO> updatePhotoAnnotation(@PathVariable String annotationId, 
                                                           @RequestBody PhotoAnnotationDTO annotation) {
        return operationControlService.updatePhotoAnnotation(annotationId, annotation);
    }
    
    /**
     * 删除照片标注
     */
    @DeleteMapping("/annotation/{annotationId}")
    public Result<Void> deletePhotoAnnotation(@PathVariable String annotationId) {
        return operationControlService.deletePhotoAnnotation(annotationId);
    }
    
    /**
     * 根据照片ID查询标注列表
     */
    @GetMapping("/photo/{photoId}/annotations")
    public Result<List<PhotoAnnotationDTO>> getPhotoAnnotations(@PathVariable String photoId) {
        return operationControlService.getPhotoAnnotations(photoId);
    }
    
    // 内部类：验证签名请求
    public static class ValidateSignatureRequest {
        private String signatureData;
        private String userId;
        private String deviceInfo;
        
        // Getters and Setters
        public String getSignatureData() {
            return signatureData;
        }
        
        public void setSignatureData(String signatureData) {
            this.signatureData = signatureData;
        }
        
        public String getUserId() {
            return userId;
        }
        
        public void setUserId(String userId) {
            this.userId = userId;
        }
        
        public String getDeviceInfo() {
            return deviceInfo;
        }
        
        public void setDeviceInfo(String deviceInfo) {
            this.deviceInfo = deviceInfo;
        }
    }
    
    // 内部类：更新状态请求
    public static class UpdateStatusRequest {
        private String status;
        
        // Getters and Setters
        public String getStatus() {
            return status;
        }
        
        public void setStatus(String status) {
            this.status = status;
        }
    }
}