package org.jeecg.modules.wms.analysis.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import org.jeecg.modules.wms.analysis.vo.TodoTask;
import org.jeecg.modules.wms.inorder.entity.WmsStockInOrders;
import org.jeecg.modules.wms.wmstask.entity.WmsTasks;

import java.util.List;
import java.util.Map;

/**
 * @Description: 大屏mapper
 * @Author: jeecg-boot
 * @Date:   2025-04-16
 * @Version: V1.0
 */
public interface BigscreenMapper extends BaseMapper<WmsTasks> {

    /**
     * 统计任务
     */
    List<WmsTasks> countTaskList(WmsTasks wmsTasks);

    /**
     * 统计包裹数量（按状态分组）
     * @param warehouseId 仓库id
     * @param date 日期（年-月-日）
     * @return 包裹状态及数量列表
     */
    List<Map<String, Object>> countShipmentByStatus(@Param("warehouseId") String warehouseId, @Param("date") String date);

    /**
     * 统计入库单数量（按月分组）
     * @param warehouseId 仓库id
     * @param year 年份
     * @return 月份及数量列表
     */
    List<Map<String, Object>> countInOrdersByMonth(@Param("warehouseId") String warehouseId, @Param("year") int year);

    /**
     * 统计出库单数量（按月分组）
     * @param warehouseId 仓库id
     * @param year 年份
     * @return 月份及数量列表
     */
    List<Map<String, Object>> countOutOrdersByMonth(@Param("warehouseId") String warehouseId, @Param("year") int year);

}