package org.jeecg.modules.wms.analysis.service;

import org.jeecg.modules.wms.analysis.vo.TodoTask;
import org.jeecg.modules.wms.analysis.vo.MonthlyCount;

import java.util.List;

/**
 * @author Mr.M
 * @version 1.0
 * @description 首页大屏接口
 * @date 2025/8/13 19:02
 */
public interface BigscreenService {

    /**
     * 查询待办任务
     */

    public List<TodoTask> findTodoTaskList(String warehouseId);

    /**
     * 查询入库趋势（当年每月入库单数量）
     * @param warehouseId 仓库id
     * @return 每月入库单数量列表
     */
    public List<MonthlyCount> findInOrderMonthlyCount(String warehouseId);

    /**
     * 查询出库趋势（当年每月出库单数量）
     * @param warehouseId 仓库id
     * @return 每月出库单数量列表
     */
    public List<MonthlyCount> findOutOrderMonthlyCount(String warehouseId);
}