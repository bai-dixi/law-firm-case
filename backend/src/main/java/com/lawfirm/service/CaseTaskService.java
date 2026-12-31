package com.lawfirm.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lawfirm.common.BusinessException;
import com.lawfirm.entity.CaseTask;
import com.lawfirm.mapper.CaseTaskMapper;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class CaseTaskService {

    private final CaseTaskMapper taskMapper;

    public CaseTaskService(CaseTaskMapper taskMapper) {
        this.taskMapper = taskMapper;
    }

    public Page<CaseTask> page(int pageNum, int pageSize, Long caseId, String status, LocalDate date) {
        LambdaQueryWrapper<CaseTask> qw = new LambdaQueryWrapper<>();
        if (caseId != null) {
            qw.eq(CaseTask::getCaseId, caseId);
        }
        if (StringUtils.isNotBlank(status)) {
            qw.eq(CaseTask::getStatus, status);
        }
        if (date != null) {
            qw.eq(CaseTask::getTaskDate, date);
        }
        qw.orderByAsc(CaseTask::getTaskDate).orderByDesc(CaseTask::getId);
        return taskMapper.selectPage(new Page<>(pageNum, pageSize), qw);
    }

    /** 今日待办 */
    public List<CaseTask> todayTodos() {
        return taskMapper.selectList(new LambdaQueryWrapper<CaseTask>()
                .eq(CaseTask::getTaskDate, LocalDate.now())
                .eq(CaseTask::getStatus, "待办")
                .orderByAsc(CaseTask::getTaskDate));
    }

    public CaseTask add(CaseTask task) {
        if (StringUtils.isBlank(task.getStatus())) {
            task.setStatus("待办");
        }
        task.setCreateTime(LocalDateTime.now());
        taskMapper.insert(task);
        return task;
    }

    public void update(CaseTask task) {
        if (taskMapper.selectById(task.getId()) == null) {
            throw new BusinessException("任务不存在");
        }
        taskMapper.updateById(task);
    }

    public void toggle(Long id) {
        CaseTask t = taskMapper.selectById(id);
        if (t == null) {
            throw new BusinessException("任务不存在");
        }
        t.setStatus("已完成".equals(t.getStatus()) ? "待办" : "已完成");
        taskMapper.updateById(t);
    }

    public void delete(Long id) {
        taskMapper.deleteById(id);
    }
}
