package com.blindplate.service.integration;

import com.blindplate.service.service.OperationControlService;
import com.blindplate.service.dto.*;
import com.blindplate.service.entity.*;
import com.blindplate.service.repository.*;
import com.blindplate.common.response.Result;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 现场验收服务集成测试
 */
@SpringBootTest
@ActiveProfiles("test")
@Transactional
public class InspectionServiceIntegrationTest {
    
    @Autowired
    private OperationControlService operationControlService;
    
    @Autowired
    private InspectionRecordRepository inspectionRecordRepository;
    
    @Autowired
    private InspectionPhotoRepository inspectionPhotoRepository;
    
    @Autowired
    private PhotoAnnotationRepository photoAnnotationRepository;
    
    @Autowired
    private InspectionStandardResultRepository inspectionStandardResultRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private BlindPlatePlanRepository blindPlatePlanRepository;
    
    @Autowired
    private WorkPackageRepository workPackageRepository;
    
    private String testUserId;
    private String testBlindPlatePlanId;
    private String testWorkPackageId;
    
    @BeforeEach
    void setUp() {
        // 创建测试用户
        User testUser = new User();
        testUser.setId(UUID.randomUUID().toString());
        testUser.setUsername("test_inspector");
        testUser.setRealName("测试验收员");
        testUser.setEmail("test@example.com");
        testUser.setStatus(1);
        testUser.setCreatedAt(LocalDateTime.now());
        testUser.setUpdatedAt(LocalDateTime.now());
        userRepository.insert(testUser);
        testUserId = testUser.getId();
        
        // 创建测试工作包
        WorkPackage testWorkPackage = new WorkPackage();
        testWorkPackage.setId(UUID.randomUUID().toString());
        testWorkPackage.setName("测试工作包");
        testWorkPackage.setType("BLIND_PLATE_REMOVAL");
        testWorkPackage.setStatus("APPROVED");
        testWorkPackage.setCreatedAt(LocalDateTime.now());
        testWorkPackage.setUpdatedAt(LocalDateTime.now());
        workPackageRepository.insert(testWorkPackage);
        testWorkPackageId = testWorkPackage.getId();
        
        // 创建测试盲板计划
        BlindPlatePlan testPlan = new BlindPlatePlan();
        testPlan.setId(UUID.randomUUID().toString());
        testPlan.setWorkPackageId(testWorkPackageId);
        testPlan.setOperationType("REMOVAL");
        testPlan.setStatus("ASSIGNED");
        testPlan.setCreatedAt(LocalDateTime.now());
        testPlan.setUpdatedAt(LocalDateTime.now());
        blindPlatePlanRepository.insert(testPlan);
        testBlindPlatePlanId = testPlan.getId();
    }
    
    @Test
    void testSubmitInspectionWithPhotosAndAnnotations() {
        // 准备测试数据
        SubmitInspectionRequest request = new SubmitInspectionRequest();
        request.setBlindPlatePlanId(testBlindPlatePlanId);
        request.setWorkPackageId(testWorkPackageId);
        request.setInspectionType("SAFETY_BRIEFING");
        request.setInspectorUserId(testUserId);
        request.setInspectionResult("PASSED");
        request.setRemarks("安全技术交底完成");
        request.setInspectionTime(LocalDateTime.now());
        request.setLocation("装置A区域");
        request.setQrCode("QR123456");
        
        // 电子签名信息
        request.setSignatureData("data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAYAAAAfFcSJAAAADUlEQVR42mNkYPhfDwAChwGA60e6kgAAAABJRU5ErkJggg==");
        request.setSignatureType("PNG");
        request.setSignatureDeviceInfo("Android 11, Model: Test Device");
        request.setSignatureIpAddress("192.168.1.100");
        
        // 照片信息
        List<SubmitInspectionRequest.InspectionPhotoRequest> photos = new ArrayList<>();
        SubmitInspectionRequest.InspectionPhotoRequest photo = new SubmitInspectionRequest.InspectionPhotoRequest();
        photo.setFileName("inspection_photo_001.jpg");
        photo.setOriginalFileName("现场照片001.jpg");
        photo.setFilePath("/uploads/inspection/2024/01/inspection_photo_001.jpg");
        photo.setFileUrl("https://example.com/uploads/inspection/2024/01/inspection_photo_001.jpg");
        photo.setFileSize("2048576");
        photo.setMimeType("image/jpeg");
        photo.setDescription("法兰副现场照片");
        photo.setLocation("装置A区域法兰副F001");
        photo.setCaptureTime(LocalDateTime.now());
        
        // 照片标注
        List<SubmitInspectionRequest.PhotoAnnotationRequest> annotations = new ArrayList<>();
        SubmitInspectionRequest.PhotoAnnotationRequest annotation = new SubmitInspectionRequest.PhotoAnnotationRequest();
        annotation.setAnnotationType("HIGHLIGHT");
        annotation.setAnnotationText("法兰副位置");
        annotation.setAnnotationColor("#FF0000");
        annotation.setPositionX(100.0);
        annotation.setPositionY(150.0);
        annotation.setWidth(50.0);
        annotation.setHeight(30.0);
        annotation.setShape("RECTANGLE");
        annotation.setTargetObjectType("FLANGE_POINT");
        annotation.setTargetObjectId("FP001");
        annotation.setTargetObjectName("法兰副F001");
        annotations.add(annotation);
        
        photo.setAnnotations(annotations);
        photos.add(photo);
        request.setPhotos(photos);
        
        // 验收标准检查结果
        List<SubmitInspectionRequest.InspectionStandardResultRequest> standardResults = new ArrayList<>();
        SubmitInspectionRequest.InspectionStandardResultRequest standardResult = new SubmitInspectionRequest.InspectionStandardResultRequest();
        standardResult.setInspectionStandardId("STD001");
        standardResult.setCheckResult("PASSED");
        standardResult.setActualValue("符合要求");
        standardResult.setExpectedValue("符合安全规范");
        standardResult.setRemarks("检查通过");
        standardResults.add(standardResult);
        request.setStandardResults(standardResults);
        
        // 执行测试
        Result<InspectionRecordDTO> result = operationControlService.submitInspection(request);
        
        // 验证结果
        assertTrue(result.isSuccess());
        assertNotNull(result.getData());
        
        InspectionRecordDTO inspectionRecord = result.getData();
        assertEquals(testBlindPlatePlanId, inspectionRecord.getBlindPlatePlanId());
        assertEquals(testWorkPackageId, inspectionRecord.getWorkPackageId());
        assertEquals("SAFETY_BRIEFING", inspectionRecord.getInspectionType());
        assertEquals(testUserId, inspectionRecord.getInspectorUserId());
        assertEquals("PASSED", inspectionRecord.getInspectionResult());
        assertEquals("SUBMITTED", inspectionRecord.getStatus());
        assertNotNull(inspectionRecord.getSignatureData());
        
        // 验证照片和标注
        assertNotNull(inspectionRecord.getPhotos());
        assertEquals(1, inspectionRecord.getPhotos().size());
        
        InspectionPhotoDTO photoDTO = inspectionRecord.getPhotos().get(0);
        assertEquals("inspection_photo_001.jpg", photoDTO.getFileName());
        assertEquals("现场照片001.jpg", photoDTO.getOriginalFileName());
        
        assertNotNull(photoDTO.getAnnotations());
        assertEquals(1, photoDTO.getAnnotations().size());
        
        PhotoAnnotationDTO annotationDTO = photoDTO.getAnnotations().get(0);
        assertEquals("HIGHLIGHT", annotationDTO.getAnnotationType());
        assertEquals("法兰副位置", annotationDTO.getAnnotationText());
        assertEquals("#FF0000", annotationDTO.getAnnotationColor());
        
        // 验证验收标准检查结果
        assertNotNull(inspectionRecord.getStandardResults());
        assertEquals(1, inspectionRecord.getStandardResults().size());
        
        InspectionStandardResultDTO standardResultDTO = inspectionRecord.getStandardResults().get(0);
        assertEquals("STD001", standardResultDTO.getInspectionStandardId());
        assertEquals("PASSED", standardResultDTO.getCheckResult());
        assertEquals("符合要求", standardResultDTO.getActualValue());
    }
    
    @Test
    void testGetInspectionRecordsByPlan() {
        // 先创建一个验收记录
        SubmitInspectionRequest request = new SubmitInspectionRequest();
        request.setBlindPlatePlanId(testBlindPlatePlanId);
        request.setWorkPackageId(testWorkPackageId);
        request.setInspectionType("NODE_INSPECTION");
        request.setInspectorUserId(testUserId);
        request.setInspectionResult("PASSED");
        request.setRemarks("节点验收完成");
        
        operationControlService.submitInspection(request);
        
        // 查询验收记录
        Result<List<InspectionRecordDTO>> result = operationControlService.getInspectionRecordsByPlan(testBlindPlatePlanId);
        
        // 验证结果
        assertTrue(result.isSuccess());
        assertNotNull(result.getData());
        assertFalse(result.getData().isEmpty());
        
        InspectionRecordDTO inspectionRecord = result.getData().get(0);
        assertEquals(testBlindPlatePlanId, inspectionRecord.getBlindPlatePlanId());
        assertEquals("NODE_INSPECTION", inspectionRecord.getInspectionType());
        assertEquals("PASSED", inspectionRecord.getInspectionResult());
    }
    
    @Test
    void testValidateElectronicSignature() {
        // 测试有效签名
        String validSignatureData = "data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAYAAAAfFcSJAAAADUlEQVR42mNkYPhfDwAChwGA60e6kgAAAABJRU5ErkJggg==";
        String deviceInfo = "Android 11, Model: Test Device";
        
        Result<Boolean> result = operationControlService.validateElectronicSignature(validSignatureData, testUserId, deviceInfo);
        
        assertTrue(result.isSuccess());
        assertTrue(result.getData());
        
        // 测试无效签名
        String invalidSignatureData = "invalid_signature";
        Result<Boolean> invalidResult = operationControlService.validateElectronicSignature(invalidSignatureData, testUserId, deviceInfo);
        
        assertTrue(invalidResult.isSuccess());
        assertFalse(invalidResult.getData());
    }
    
    @Test
    void testGetInspectionRecordByQrCode() {
        // 先创建一个验收记录
        String qrCode = "QR_TEST_" + System.currentTimeMillis();
        SubmitInspectionRequest request = new SubmitInspectionRequest();
        request.setBlindPlatePlanId(testBlindPlatePlanId);
        request.setWorkPackageId(testWorkPackageId);
        request.setInspectionType("COMPLETION_VERIFICATION");
        request.setInspectorUserId(testUserId);
        request.setInspectionResult("PASSED");
        request.setQrCode(qrCode);
        
        operationControlService.submitInspection(request);
        
        // 通过二维码查询验收记录
        Result<InspectionRecordDTO> result = operationControlService.getInspectionRecordByQrCode(qrCode);
        
        // 验证结果
        assertTrue(result.isSuccess());
        assertNotNull(result.getData());
        assertEquals(qrCode, result.getData().getQrCode());
        assertEquals("COMPLETION_VERIFICATION", result.getData().getInspectionType());
    }
    
    @Test
    void testPhotoAnnotationOperations() {
        // 先创建一个带照片的验收记录
        SubmitInspectionRequest request = new SubmitInspectionRequest();
        request.setBlindPlatePlanId(testBlindPlatePlanId);
        request.setWorkPackageId(testWorkPackageId);
        request.setInspectionType("SAFETY_BRIEFING");
        request.setInspectorUserId(testUserId);
        request.setInspectionResult("PASSED");
        
        List<SubmitInspectionRequest.InspectionPhotoRequest> photos = new ArrayList<>();
        SubmitInspectionRequest.InspectionPhotoRequest photo = new SubmitInspectionRequest.InspectionPhotoRequest();
        photo.setFileName("test_photo.jpg");
        photo.setOriginalFileName("测试照片.jpg");
        photo.setFilePath("/test/path/test_photo.jpg");
        photos.add(photo);
        request.setPhotos(photos);
        
        Result<InspectionRecordDTO> submitResult = operationControlService.submitInspection(request);
        assertTrue(submitResult.isSuccess());
        
        String photoId = submitResult.getData().getPhotos().get(0).getId();
        
        // 测试添加照片标注
        PhotoAnnotationDTO annotation = new PhotoAnnotationDTO();
        annotation.setAnnotationType("HIGHLIGHT");
        annotation.setAnnotationText("重要位置");
        annotation.setAnnotationColor("#00FF00");
        annotation.setPositionX(200.0);
        annotation.setPositionY(300.0);
        annotation.setWidth(100.0);
        annotation.setHeight(50.0);
        annotation.setShape("CIRCLE");
        annotation.setCreatedBy(testUserId);
        
        Result<PhotoAnnotationDTO> addResult = operationControlService.addPhotoAnnotation(photoId, annotation);
        assertTrue(addResult.isSuccess());
        assertNotNull(addResult.getData().getId());
        
        String annotationId = addResult.getData().getId();
        
        // 测试查询照片标注
        Result<List<PhotoAnnotationDTO>> getResult = operationControlService.getPhotoAnnotations(photoId);
        assertTrue(getResult.isSuccess());
        assertEquals(1, getResult.getData().size());
        
        // 测试更新照片标注
        PhotoAnnotationDTO updateAnnotation = new PhotoAnnotationDTO();
        updateAnnotation.setAnnotationType("HIGHLIGHT");
        updateAnnotation.setAnnotationText("更新后的标注");
        updateAnnotation.setAnnotationColor("#0000FF");
        
        Result<PhotoAnnotationDTO> updateResult = operationControlService.updatePhotoAnnotation(annotationId, updateAnnotation);
        assertTrue(updateResult.isSuccess());
        assertEquals("更新后的标注", updateResult.getData().getAnnotationText());
        assertEquals("#0000FF", updateResult.getData().getAnnotationColor());
        
        // 测试删除照片标注
        Result<Void> deleteResult = operationControlService.deletePhotoAnnotation(annotationId);
        assertTrue(deleteResult.isSuccess());
        
        // 验证标注已删除
        Result<List<PhotoAnnotationDTO>> getAfterDeleteResult = operationControlService.getPhotoAnnotations(photoId);
        assertTrue(getAfterDeleteResult.isSuccess());
        assertTrue(getAfterDeleteResult.getData().isEmpty());
    }
    
    @Test
    void testUpdateInspectionRecordStatus() {
        // 先创建一个验收记录
        SubmitInspectionRequest request = new SubmitInspectionRequest();
        request.setBlindPlatePlanId(testBlindPlatePlanId);
        request.setWorkPackageId(testWorkPackageId);
        request.setInspectionType("NODE_INSPECTION");
        request.setInspectorUserId(testUserId);
        request.setInspectionResult("PASSED");
        
        Result<InspectionRecordDTO> submitResult = operationControlService.submitInspection(request);
        assertTrue(submitResult.isSuccess());
        
        String inspectionRecordId = submitResult.getData().getId();
        assertEquals("SUBMITTED", submitResult.getData().getStatus());
        
        // 更新状态
        Result<Void> updateResult = operationControlService.updateInspectionRecordStatus(inspectionRecordId, "APPROVED");
        assertTrue(updateResult.isSuccess());
        
        // 验证状态已更新
        Result<InspectionRecordDTO> getResult = operationControlService.getInspectionRecord(inspectionRecordId);
        assertTrue(getResult.isSuccess());
        assertEquals("APPROVED", getResult.getData().getStatus());
    }
    
    @Test
    void testDeleteInspectionRecord() {
        // 先创建一个验收记录
        SubmitInspectionRequest request = new SubmitInspectionRequest();
        request.setBlindPlatePlanId(testBlindPlatePlanId);
        request.setWorkPackageId(testWorkPackageId);
        request.setInspectionType("SAFETY_BRIEFING");
        request.setInspectorUserId(testUserId);
        request.setInspectionResult("PASSED");
        
        Result<InspectionRecordDTO> submitResult = operationControlService.submitInspection(request);
        assertTrue(submitResult.isSuccess());
        
        String inspectionRecordId = submitResult.getData().getId();
        
        // 删除验收记录
        Result<Void> deleteResult = operationControlService.deleteInspectionRecord(inspectionRecordId);
        assertTrue(deleteResult.isSuccess());
        
        // 验证记录已删除
        Result<InspectionRecordDTO> getResult = operationControlService.getInspectionRecord(inspectionRecordId);
        assertFalse(getResult.isSuccess());
        assertEquals("验收记录不存在", getResult.getMessage());
    }
    
    @Test
    void testSubmitInspectionValidation() {
        // 测试缺少必填字段的情况
        SubmitInspectionRequest request = new SubmitInspectionRequest();
        // 不设置必填字段
        
        Result<InspectionRecordDTO> result = operationControlService.submitInspection(request);
        assertFalse(result.isSuccess());
        assertTrue(result.getMessage().contains("不能为空"));
        
        // 测试无效的盲板计划ID
        request.setBlindPlatePlanId("INVALID_ID");
        request.setInspectorUserId(testUserId);
        request.setInspectionType("SAFETY_BRIEFING");
        request.setInspectionResult("PASSED");
        
        Result<InspectionRecordDTO> invalidPlanResult = operationControlService.submitInspection(request);
        assertFalse(invalidPlanResult.isSuccess());
        assertEquals("盲板计划不存在", invalidPlanResult.getMessage());
        
        // 测试无效的验收人员ID
        request.setBlindPlatePlanId(testBlindPlatePlanId);
        request.setInspectorUserId("INVALID_USER_ID");
        
        Result<InspectionRecordDTO> invalidUserResult = operationControlService.submitInspection(request);
        assertFalse(invalidUserResult.isSuccess());
        assertEquals("验收人员不存在", invalidUserResult.getMessage());
    }
}