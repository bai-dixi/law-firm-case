package com.lawfirm.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lawfirm.common.BusinessException;
import com.lawfirm.entity.CaseFee;
import com.lawfirm.entity.CaseInfo;
import com.lawfirm.mapper.CaseFeeMapper;
import com.lawfirm.mapper.CaseInfoMapper;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class CaseFeeService {

    private final CaseFeeMapper feeMapper;
    private final CaseInfoMapper caseInfoMapper;

    public CaseFeeService(CaseFeeMapper feeMapper, CaseInfoMapper caseInfoMapper) {
        this.feeMapper = feeMapper;
        this.caseInfoMapper = caseInfoMapper;
    }

    public Page<CaseFee> page(int pageNum, int pageSize, Long caseId, String feeType) {
        LambdaQueryWrapper<CaseFee> qw = new LambdaQueryWrapper<>();
        if (caseId != null) {
            qw.eq(CaseFee::getCaseId, caseId);
        }
        if (feeType != null && !feeType.isEmpty()) {
            qw.eq(CaseFee::getFeeType, feeType);
        }
        qw.orderByDesc(CaseFee::getId);
        Page<CaseFee> page = feeMapper.selectPage(new Page<>(pageNum, pageSize), qw);
        List<CaseFee> records = page.getRecords();
        if (!records.isEmpty()) {
            Map<Long, String> nameMap = caseInfoMapper.selectBatchIds(
                            records.stream().map(CaseFee::getCaseId).collect(Collectors.toSet()))
                    .stream().collect(Collectors.toMap(CaseInfo::getId, CaseInfo::getCaseName, (a, b) -> a));
            for (CaseFee f : records) {
                f.setCaseName(nameMap.getOrDefault(f.getCaseId(), "-"));
            }
        }
        return page;
    }

    /** 汇总：总收入、总支出、净收入 */
    public Map<String, Object> summary(Long caseId) {
        LambdaQueryWrapper<CaseFee> qw = new LambdaQueryWrapper<>();
        if (caseId != null) {
            qw.eq(CaseFee::getCaseId, caseId);
        }
        List<CaseFee> list = feeMapper.selectList(qw);
        BigDecimal income = BigDecimal.ZERO, expense = BigDecimal.ZERO;
        for (CaseFee f : list) {
            if ("收入".equals(f.getFeeType())) {
                income = income.add(f.getAmount());
            } else {
                expense = expense.add(f.getAmount());
            }
        }
        Map<String, Object> map = new HashMap<>();
        map.put("income", income);
        map.put("expense", expense);
        map.put("net", income.subtract(expense));
        return map;
    }

    public CaseFee add(CaseFee fee) {
        fee.setCreateTime(LocalDateTime.now());
        feeMapper.insert(fee);
        return fee;
    }

    public void update(CaseFee fee) {
        if (feeMapper.selectById(fee.getId()) == null) {
            throw new BusinessException("费用记录不存在");
        }
        feeMapper.updateById(fee);
    }

    public void delete(Long id) {
        feeMapper.deleteById(id);
    }
}
