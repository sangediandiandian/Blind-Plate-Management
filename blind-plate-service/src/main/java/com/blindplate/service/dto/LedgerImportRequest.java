package com.blindplate.service.dto;

import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

/**
 * 台账导入请求
 */
@Data
public class LedgerImportRequest {
    
    /**
     * 上传的Excel文件
     */
    private MultipartFile file;
    
    /**
     * 组织ID
     */
    private String organizationId;
    
    /**
     * 导入类型：flange_point-法兰副点位, blind_plate_ledger-盲板台账
     */
    private String importType;
    
    /**
     * 是否覆盖已存在的数据
     */
    private Boolean overwrite = false;
    
    /**
     * 操作人
     */
    private String operatorId;
}