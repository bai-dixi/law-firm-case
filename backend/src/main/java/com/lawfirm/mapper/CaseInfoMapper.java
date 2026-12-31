package com.lawfirm.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.lawfirm.entity.CaseInfo;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

public interface CaseInfoMapper extends BaseMapper<CaseInfo> {

    /** 案件状态分布 */
    @Select("SELECT status AS name, COUNT(*) AS value FROM case_info GROUP BY status")
    List<Map<String, Object>> countByStatus();

    /** 案件类型分布 */
    @Select("SELECT case_type AS name, COUNT(*) AS value FROM case_info GROUP BY case_type")
    List<Map<String, Object>> countByType();

    /** 最近 N 个月每月新增案件数 */
    @Select("SELECT DATE_FORMAT(create_time, '%Y-%m') AS month, COUNT(*) AS value " +
            "FROM case_info WHERE create_time >= DATE_SUB(NOW(), INTERVAL #{months} MONTH) " +
            "GROUP BY month ORDER BY month")
    List<Map<String, Object>> countByMonth(@Param("months") int months);

    /** 待办任务数（含无案件的通用待办） */
    @Select("SELECT COUNT(*) FROM case_task WHERE status = '待办'")
    long countPendingTasks();
}
