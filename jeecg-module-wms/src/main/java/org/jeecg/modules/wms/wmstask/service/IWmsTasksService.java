package org.jeecg.modules.wms.wmstask.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import org.jeecg.modules.wms.wmstask.entity.WmsTasks;
import com.baomidou.mybatisplus.extension.service.IService;
import org.jeecg.modules.wms.wmstask.entity.WmsTasksRecords;

/**
 * @Description: 任务表
 * @Author: jeecg-boot
 * @Date:   2026-05-19
 * @Version: V1.0
 */
public interface IWmsTasksService extends IService<WmsTasks> {


    /**
     * 创建收货任务
     * @param inOrderId
     * @param operator
     */
    void createRecieveTask(String inOrderId, String operator);


    /**
     * 分页查询任务
     * @param wmsTasks
     * @param pageNo
     * @param pageSize
     * @return
     */
    IPage<WmsTasks> pageQuery(WmsTasks wmsTasks, Integer pageNo, Integer pageSize);


    /**
     * 收货
     * @param wmsTasksRecords
     */
    void receive(WmsTasksRecords wmsTasksRecords);

    /**
     * 执行任务 收货，拣货，上架都用此方法
     */
    public WmsTasks execute(WmsTasksRecords wmsTasksRecords);


    /**
     * 上架
     * @param wmsTasksRecords
     */
    void putaway(WmsTasksRecords wmsTasksRecords);

    /**
     * 自动创建上架任务
     * @param inOrderId
     */
    void createPutawayTask(String inOrderId);
}
