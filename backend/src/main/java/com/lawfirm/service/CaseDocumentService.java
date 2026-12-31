package com.lawfirm.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lawfirm.common.BusinessException;
import com.lawfirm.entity.CaseDocument;
import com.lawfirm.entity.CaseInfo;
import com.lawfirm.mapper.CaseDocumentMapper;
import com.lawfirm.mapper.CaseInfoMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class CaseDocumentService {

    private final CaseDocumentMapper documentMapper;
    private final CaseInfoMapper caseInfoMapper;

    @Value("${upload.dir}")
    private String uploadDir;

    public CaseDocumentService(CaseDocumentMapper documentMapper, CaseInfoMapper caseInfoMapper) {
        this.documentMapper = documentMapper;
        this.caseInfoMapper = caseInfoMapper;
    }

    /** 上传文档，返回保存记录 */
    public CaseDocument upload(Long caseId, MultipartFile file, Long uploaderId, String remark) throws IOException {
        if (caseInfoMapper.selectById(caseId) == null) {
            throw new BusinessException("案件不存在");
        }
        File dir = new File(uploadDir);
        if (!dir.exists() && !dir.mkdirs()) {
            throw new BusinessException("上传目录创建失败");
        }
        String original = file.getOriginalFilename() == null ? "未命名文件" : file.getOriginalFilename();
        String ext = original.contains(".")
                ? original.substring(original.lastIndexOf('.')) : "";
        String storedName = UUID.randomUUID().toString().replace("-", "") + ext;

        File target = new File(dir, storedName);
        file.transferTo(target.getAbsoluteFile());

        CaseDocument doc = new CaseDocument();
        doc.setCaseId(caseId);
        doc.setFileName(original);
        doc.setFileUrl(storedName);
        doc.setFileSize(file.getSize());
        doc.setUploaderId(uploaderId);
        doc.setUploadTime(LocalDateTime.now());
        doc.setRemark(remark);
        documentMapper.insert(doc);
        return doc;
    }

    public Page<CaseDocument> page(int pageNum, int pageSize, Long caseId) {
        LambdaQueryWrapper<CaseDocument> qw = new LambdaQueryWrapper<>();
        if (caseId != null) {
            qw.eq(CaseDocument::getCaseId, caseId);
        }
        qw.orderByDesc(CaseDocument::getId);
        Page<CaseDocument> page = documentMapper.selectPage(new Page<>(pageNum, pageSize), qw);
        List<CaseDocument> records = page.getRecords();
        if (!records.isEmpty()) {
            Map<Long, String> nameMap = caseInfoMapper.selectBatchIds(
                            records.stream().map(CaseDocument::getCaseId).collect(Collectors.toSet()))
                    .stream().collect(Collectors.toMap(CaseInfo::getId, CaseInfo::getCaseName, (a, b) -> a));
            for (CaseDocument d : records) {
                d.setCaseName(nameMap.getOrDefault(d.getCaseId(), "-"));
            }
        }
        return page;
    }

    public CaseDocument getById(Long id) {
        CaseDocument d = documentMapper.selectById(id);
        if (d == null) {
            throw new BusinessException("文档不存在");
        }
        return d;
    }

    /** 返回存储文件对象 */
    public File getFile(CaseDocument doc) {
        File f = new File(uploadDir, doc.getFileUrl());
        if (!f.exists()) {
            throw new BusinessException("文件已丢失");
        }
        return f;
    }

    public void delete(Long id) {
        CaseDocument d = getById(id);
        File f = new File(uploadDir, d.getFileUrl());
        if (f.exists()) {
            f.delete();
        }
        documentMapper.deleteById(id);
    }

    public boolean hasDocument(String fileUrl) {
        return StringUtils.isNotBlank(fileUrl);
    }
}
