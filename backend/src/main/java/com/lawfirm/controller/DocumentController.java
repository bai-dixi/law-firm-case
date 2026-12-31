package com.lawfirm.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lawfirm.common.Result;
import com.lawfirm.entity.CaseDocument;
import com.lawfirm.service.CaseDocumentService;
import org.springframework.core.io.FileSystemResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import java.io.File;
import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/**
 * 案件文档管理
 */
@RestController
@RequestMapping("/api/document")
public class DocumentController {

    private final CaseDocumentService documentService;

    public DocumentController(CaseDocumentService documentService) {
        this.documentService = documentService;
    }

    @PostMapping("/upload")
    public Result<CaseDocument> upload(@RequestParam("file") MultipartFile file,
                                       @RequestParam("caseId") Long caseId,
                                       @RequestParam(required = false) String remark,
                                       HttpServletRequest request) {
        try {
            Long userId = (Long) request.getAttribute("userId");
            return Result.ok(documentService.upload(caseId, file, userId, remark));
        } catch (Exception e) {
            return Result.error("上传失败：" + e.getMessage());
        }
    }

    @GetMapping("/page")
    public Result<Page<CaseDocument>> page(@RequestParam(defaultValue = "1") int pageNum,
                                           @RequestParam(defaultValue = "10") int pageSize,
                                           @RequestParam(required = false) Long caseId) {
        return Result.ok(documentService.page(pageNum, pageSize, caseId));
    }

    @GetMapping("/download/{id}")
    public ResponseEntity<FileSystemResource> download(@PathVariable Long id) {
        CaseDocument doc = documentService.getById(id);
        File file = documentService.getFile(doc);
        String encoded;
        try {
            encoded = URLEncoder.encode(doc.getFileName(), StandardCharsets.UTF_8.name())
                    .replace("+", "%20");
        } catch (UnsupportedEncodingException e) {
            encoded = "file";
        }
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename*=UTF-8''" + encoded)
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(new FileSystemResource(file));
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        documentService.delete(id);
        return Result.ok();
    }
}
