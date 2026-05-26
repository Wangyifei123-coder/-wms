package org.jeecg.modules.wms.wmstask.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.jeecg.modules.wms.wmstask.entity.WmsTasksRecords;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
 * @Description: 任务执行记录表
 * @Author: jeecg-boot
 * @Date:   2026-05-19
 * @Version: V1.0
 */
public interface WmsTasksRecordsMapper extends BaseMapper<WmsTasksRecords> {

    /**
     * 任务记录列表
     */
    public List<WmsTasksRecords> queryList(WmsTasksRecords wmsTasksRecords);


    /**
     * 根据入库单id，任务类型以及收货类型查询
     * @param inOrderId
     * @param code
     * @param code1
     * @return
     */
    @Select(value = "select * from wms_tasks_records where stock_in_order_id = #{inOrderId} and task_type = #{code} and inventory_attribute = #{code1}")
    List<WmsTasksRecords> selectByOrderIdAndTaskType(@Param("inOrderId") String inOrderId, @Param("code") String code, @Param("code1") String code1);
}
