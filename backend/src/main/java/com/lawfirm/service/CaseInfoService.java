package com.lawfirm.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lawfirm.common.BusinessException;
import com.lawfirm.entity.CaseInfo;
import com.lawfirm.entity.Client;
import com.lawfirm.entity.Lawyer;
import com.lawfirm.mapper.CaseInfoMapper;
import com.lawfirm.mapper.ClientMapper;
import com.lawfirm.mapper.LawyerMapper;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class CaseInfoService {

    public static final List<String> STATUS_FLOW =
            Arrays.asList("待立案", "已立案", "审理中", "已结案", "已归档");

    private final CaseInfoMapper caseInfoMapper;
    private final ClientMapper clientMapper;
    private final LawyerMapper lawyerMapper;

    public CaseInfoService(CaseInfoMapper caseInfoMapper,
                           ClientMapper clientMapper,
                           LawyerMapper lawyerMapper) {
        this.caseInfoMapper = caseInfoMapper;
        this.clientMapper = clientMapper;
        this.lawyerMapper = lawyerMapper;
    }

    public Page<CaseInfo> page(int pageNum, int pageSize, String keyword, String status) {
        LambdaQueryWrapper<CaseInfo> qw = new LambdaQueryWrapper<>();
        if (StringUtils.isNotBlank(keyword)) {
            qw.and(w -> w.like(CaseInfo::getCaseNo, keyword)
                    .or().like(CaseInfo::getCaseName, keyword));
        }
        if (StringUtils.isNotBlank(status)) {
            qw.eq(CaseInfo::getStatus, status);
        }
        qw.orderByDesc(CaseInfo::getId);
        Page<CaseInfo> page = caseInfoMapper.selectPage(new Page<>(pageNum, pageSize), qw);
        fillNames(page.getRecords());
        return page;
    }

    /** 填充客户名/律师名 */
    private void fillNames(List<CaseInfo> cases) {
        if (cases == null || cases.isEmpty()) {
            return;
        }
        Map<Long, String> clientMap = clientMapper.selectBatchIds(
                        cases.stream().map(CaseInfo::getClientId).collect(Collectors.toSet()))
                .stream().collect(Collectors.toMap(Client::getId, Client::getName, (a, b) -> a));
        Map<Long, String> lawyerMap = lawyerMapper.selectBatchIds(
                        cases.stream().map(CaseInfo::getLawyerId).collect(Collectors.toSet()))
                .stream().collect(Collectors.toMap(Lawyer::getId, Lawyer::getName, (a, b) -> a));
        for (CaseInfo c : cases) {
            c.setClientName(clientMap.getOrDefault(c.getClientId(), "-"));
            c.setLawyerName(lawyerMap.getOrDefault(c.getLawyerId(), "-"));
        }
    }

    public CaseInfo getById(Long id) {
        CaseInfo c = caseInfoMapper.selectById(id);
        if (c == null) {
            throw new BusinessException("案件不存在");
        }
        fillNames(Arrays.asList(c));
        return c;
    }

    public CaseInfo add(CaseInfo c) {
        if (StringUtils.isBlank(c.getStatus())) {
            c.setStatus("待立案");
        }
        if (StringUtils.isBlank(c.getCaseNo())) {
            // 自动生成案号：日期 + 随机 4 位
            c.setCaseNo("案" + String.format("%tY%<tm%<td", LocalDateTime.now())
                    + String.format("%04d", (int) (Math.random() * 10000)));
        }
        c.setCreateTime(LocalDateTime.now());
        c.setUpdateTime(LocalDateTime.now());
        caseInfoMapper.insert(c);
        return c;
    }

    public void update(CaseInfo c) {
        if (caseInfoMapper.selectById(c.getId()) == null) {
            throw new BusinessException("案件不存在");
        }
        c.setUpdateTime(LocalDateTime.now());
        caseInfoMapper.updateById(c);
    }

    /** 状态流转：只能按顺序前进，或自由回退 */
    public void changeStatus(Long id, String targetStatus) {
        CaseInfo db = getById(id);
        if (!STATUS_FLOW.contains(targetStatus)) {
            throw new BusinessException("非法的案件状态：" + targetStatus);
        }
        int cur = STATUS_FLOW.indexOf(db.getStatus());
        int next = STATUS_FLOW.indexOf(targetStatus);
        if (next < cur) {
            throw new BusinessException("案件状态不能回退：" + db.getStatus() + " → " + targetStatus);
        }
        db.setStatus(targetStatus);
        if ("已结案".equals(targetStatus)) {
            db.setCloseDate(java.time.LocalDate.now());
        }
        db.setUpdateTime(LocalDateTime.now());
        caseInfoMapper.updateById(db);
    }

    public void delete(Long id) {
        caseInfoMapper.deleteById(id);
    }

    public Map<String, Object> dashboard() {
        Map<String, Object> data = new HashMap<>();
        data.put("totalCases", caseInfoMapper.selectCount(null));
        data.put("activeCases", caseInfoMapper.selectCount(new LambdaQueryWrapper<CaseInfo>()
                .in(CaseInfo::getStatus, "待立案", "已立案", "审理中")));
        data.put("closedCases", caseInfoMapper.selectCount(new LambdaQueryWrapper<CaseInfo>()
                .in(CaseInfo::getStatus, "已结案", "已归档")));
        data.put("totalClients", clientMapper.selectCount(null));
        data.put("totalLawyers", lawyerMapper.selectCount(null));
        data.put("pendingTasks", caseInfoMapper.countPendingTasks());
        data.put("statusDist", caseInfoMapper.countByStatus());
        data.put("typeDist", caseInfoMapper.countByType());
        data.put("monthTrend", caseInfoMapper.countByMonth(6));
        return data;
    }
}
