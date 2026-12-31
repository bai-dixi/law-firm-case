package com.lawfirm.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lawfirm.common.BusinessException;
import com.lawfirm.entity.Lawyer;
import com.lawfirm.mapper.LawyerMapper;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class LawyerService {

    private final LawyerMapper lawyerMapper;

    public LawyerService(LawyerMapper lawyerMapper) {
        this.lawyerMapper = lawyerMapper;
    }

    public Page<Lawyer> page(int pageNum, int pageSize, String keyword) {
        LambdaQueryWrapper<Lawyer> qw = new LambdaQueryWrapper<>();
        if (StringUtils.isNotBlank(keyword)) {
            qw.and(w -> w.like(Lawyer::getName, keyword)
                    .or().like(Lawyer::getPhone, keyword)
                    .or().like(Lawyer::getSpecialty, keyword));
        }
        qw.orderByDesc(Lawyer::getId);
        return lawyerMapper.selectPage(new Page<>(pageNum, pageSize), qw);
    }

    /** 在职律师下拉列表 */
    public List<Lawyer> listActive() {
        return lawyerMapper.selectList(new LambdaQueryWrapper<Lawyer>()
                .eq(Lawyer::getStatus, "在职"));
    }

    public Lawyer add(Lawyer lawyer) {
        if (StringUtils.isBlank(lawyer.getStatus())) {
            lawyer.setStatus("在职");
        }
        lawyer.setCreateTime(LocalDateTime.now());
        lawyerMapper.insert(lawyer);
        return lawyer;
    }

    public void update(Lawyer lawyer) {
        if (lawyerMapper.selectById(lawyer.getId()) == null) {
            throw new BusinessException("律师不存在");
        }
        lawyerMapper.updateById(lawyer);
    }

    public void delete(Long id) {
        lawyerMapper.deleteById(id);
    }
}
