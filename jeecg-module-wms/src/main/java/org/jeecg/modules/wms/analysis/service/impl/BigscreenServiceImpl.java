package org.jeecg.modules.wms.analysis.service.impl;

import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.util.DateUtils;
import org.jeecg.modules.wms.analysis.mapper.BigscreenMapper;
import org.jeecg.modules.wms.analysis.service.BigscreenService;
import org.jeecg.modules.wms.analysis.vo.MonthlyCount;
import org.jeecg.modules.wms.analysis.vo.TodoTask;
import org.jeecg.modules.wms.config.WarehouseDictEnum;
import org.jeecg.modules.wms.wmstask.entity.WmsTasks;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @author Mr.M
 * @version 1.0
 * @description 首页大屏接口实现类
 * @date 2025/8/13 19:03
 */

@Service
@Slf4j
public class BigscreenServiceImpl implements BigscreenService {

    @Autowired
    private BigscreenMapper bigscreenMapper;

    @Override
    @Cacheable(value = "sys:cache:bigscreen:todotasklist",key = "#warehouseId",cacheManager = "cacheManager30Minutes")
    public List<TodoTask> findTodoTaskList(String warehouseId) {
    //所有待收货任务数量
    int totalReceivingTaskCount = 0;
    //所有待上架任务数量
    int totalPutawayTaskCount = 0;
    //所有待拣货任务数量
    int totalPickingTaskCount = 0;
    //所有待发货任务数量
    int totalDeliveryTaskCount = 0;

    //已完成收货任务数量
    int completedReceivingTaskCount = 0;
    //已完成上架任务数量
    int completedPutawayTaskCount = 0;
    //已完成拣货任务数量
    int completedPickingTaskCount = 0;
    //已完成发货任务数量
    int completedDeliveryTaskCount = 0;

    //当前时间(年-月-日)
    String date = DateUtils.formatDate(new Date(), "yyyy-MM-dd");
    WmsTasks wmsTasks = new WmsTasks();
    wmsTasks.setCreateTimeString(date);
    //仓库id
    wmsTasks.setTargetWarehouseId(warehouseId);
    List<WmsTasks> allTodoTaskList = bigscreenMapper.countTaskList(wmsTasks);
    for (WmsTasks task : allTodoTaskList){
        switch (task.getTaskType()){
            case "RECEIVING_TASK":
                totalReceivingTaskCount = task.getTaskCount();
                break;
            case "PUTAWAY_TASK":
                totalPutawayTaskCount = task.getTaskCount();
                break;
            case "PICKING_TASK":
                totalPickingTaskCount = task.getTaskCount();
                break;
            case "Delivery_TASK":
                totalDeliveryTaskCount = task.getTaskCount();
                break;
        }
    }


    wmsTasks.setTaskStatus(WarehouseDictEnum.TASK_STATUS_COMPLETED.getCode());
    //统计已完成的任务
    List<WmsTasks> completedTodoTaskList = bigscreenMapper.countTaskList(wmsTasks);
    for (WmsTasks task : completedTodoTaskList){
        switch (task.getTaskType()){
            case "RECEIVING_TASK":
                completedReceivingTaskCount = task.getTaskCount();
                break;
            case "PUTAWAY_TASK":
                completedPutawayTaskCount = task.getTaskCount();
                break;
            case "PICKING_TASK":
                completedPickingTaskCount = task.getTaskCount();
        }
    }


    //待收货任务数量
    int todoReceivingTaskCount = totalReceivingTaskCount - completedReceivingTaskCount;
    //待上架任务数量
    int todoPutawayTaskCount = totalPutawayTaskCount - completedPutawayTaskCount;
    //待拣货任务数量
    int todoPickingTaskCount = totalPickingTaskCount - completedPickingTaskCount;

    /**
     * 参考下边的静态数据构建List<TodoTask>
     *     new TodoTask("待收货任务","visit-count|svg",10,5,"当天"),
     *                new TodoTask("待上架任务","total-sales|svg",10,5,"当天"),
     *                new TodoTask("待审核任务","download-count|svg",10,5,"当天")
     */

    //待发货数量：统计已创建、已打包的包裹数
    int todoShipmentCount = 0;
    //已发货数量：统计已发货的包裹数量
    int shippedShipmentCount = 0;

    List<Map<String, Object>> shipmentStatusList = bigscreenMapper.countShipmentByStatus(warehouseId, date);
    for (Map<String, Object> shipmentStatus : shipmentStatusList) {
        String shipmentStatusStr = (String) shipmentStatus.get("shipmentStatus");
        int count = ((Number) shipmentStatus.get("shipmentCount")).intValue();
        if (WarehouseDictEnum.PACKAGE_STATUS_CREATED.getCode().equals(shipmentStatusStr)
                || WarehouseDictEnum.PACKAGE_STATUS_PACKED.getCode().equals(shipmentStatusStr)) {
            todoShipmentCount += count;
        } else if (WarehouseDictEnum.PACKAGE_STATUS_SHIPPED.getCode().equals(shipmentStatusStr)) {
            shippedShipmentCount += count;
        }
    }

    List<TodoTask> todoTaskList = new ArrayList<>();
    todoTaskList.add(new TodoTask("待收货任务","visit-count|svg",todoReceivingTaskCount,completedReceivingTaskCount,"当天"));
    todoTaskList.add(new TodoTask("待上架任务","total-sales|svg",todoPutawayTaskCount,completedPutawayTaskCount,"当天"));
    todoTaskList.add(new TodoTask("待拣货任务","download-count|svg",todoPickingTaskCount,completedPickingTaskCount,"当天"));
    todoTaskList.add(new TodoTask("待发货数","transaction|svg",todoShipmentCount,shippedShipmentCount,"当天"));

    return todoTaskList;
  }

    @Override
    @Cacheable(value = "sys:cache:bigscreen:inordermonthly", key = "#warehouseId", cacheManager = "cacheManager30Minutes")
    public List<MonthlyCount> findInOrderMonthlyCount(String warehouseId) {
        int currentYear = Calendar.getInstance().get(Calendar.YEAR);
        List<Map<String, Object>> dbResult = bigscreenMapper.countInOrdersByMonth(warehouseId, currentYear);
        return fillMonthlyData(dbResult);
    }

    @Override
    @Cacheable(value = "sys:cache:bigscreen:outordermonthly", key = "#warehouseId", cacheManager = "cacheManager30Minutes")
    public List<MonthlyCount> findOutOrderMonthlyCount(String warehouseId) {
        int currentYear = Calendar.getInstance().get(Calendar.YEAR);
        List<Map<String, Object>> dbResult = bigscreenMapper.countOutOrdersByMonth(warehouseId, currentYear);
        return fillMonthlyData(dbResult);
    }

    /**
     * 将数据库查询结果填充为12个月的数据，没有数据的月份补零
     * @param dbResult 数据库查询结果，包含 month 和 orderCount 字段
     * @return 12个月的数据列表
     */
    private List<MonthlyCount> fillMonthlyData(List<Map<String, Object>> dbResult) {
        // 将数据库结果转换为 Map，key 为月份，value 为数量
        Map<Integer, Integer> monthCountMap = new HashMap<>();
        if (dbResult != null && !dbResult.isEmpty()) {
            for (Map<String, Object> row : dbResult) {
                int month = ((Number) row.get("month")).intValue();
                int count = ((Number) row.get("orderCount")).intValue();
                monthCountMap.put(month, count);
            }
        }

        // 填充12个月的数据，没有数据的月份补零
        List<MonthlyCount> result = new ArrayList<>();
        for (int i = 1; i <= 12; i++) {
            int count = monthCountMap.getOrDefault(i, 0);
            result.add(new MonthlyCount(i + "月", count));
        }
        return result;
    }

}