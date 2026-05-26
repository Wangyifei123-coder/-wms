package org.jeecg.modules.wms.wmstask.service.impl;

import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.PageDTO;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import org.jeecg.common.exception.JeecgBootException;
import org.jeecg.common.util.DateUtils;
import org.jeecg.common.util.RedisUtil;
import org.jeecg.modules.wms.WarehouseDictEnum;
import org.jeecg.modules.wms.inorder.entity.WmsStockInOrderItems;
import org.jeecg.modules.wms.inorder.entity.WmsStockInOrders;
import org.jeecg.modules.wms.inorder.service.IWmsStockInOrderItemsService;
import org.jeecg.modules.wms.inorder.service.IWmsStockInOrdersService;
import org.jeecg.modules.wms.inventory.vo.WmsInventoryTransParam;
import org.jeecg.modules.wms.inventory.service.impl.WmsInventoryTransByPutaway;
import org.jeecg.modules.wms.wmstask.entity.WmsTasks;
import org.jeecg.modules.wms.wmstask.entity.WmsTasksRecords;
import org.jeecg.modules.wms.wmstask.mapper.WmsTasksMapper;
import org.jeecg.modules.wms.wmstask.mapper.WmsTasksRecordsMapper;
import org.jeecg.modules.wms.wmstask.service.IWmsTasksRecordsService;
import org.jeecg.modules.wms.wmstask.service.IWmsTasksService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;

/**
 * @Description: 任务表
 * @Author: jeecg-boot
 * @Date:   2026-05-19
 * @Version: V1.0
 */
@Service
public class WmsTasksServiceImpl extends ServiceImpl<WmsTasksMapper, WmsTasks> implements IWmsTasksService {

    @Autowired
    private IWmsStockInOrdersService wmsStockInOrdersService;
    @Autowired
    private IWmsStockInOrderItemsService stockInOrderItemsService;
    @Autowired
    private IWmsTasksRecordsService wmsTasksRecordsService;
    @Autowired
    private RedisUtil redisUtil;
    @Autowired
    private WmsInventoryTransByPutaway wmsInventoryTransByPutaway;
    @Autowired
    private WmsTasksRecordsMapper wmsTasksRecordsMapper;




    /**
     * 创建收货任务
     * @param inOrderId
     * @param operator
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void createRecieveTask(String inOrderId, String operator) {

        //获取入库单信息
        WmsStockInOrders stockInOrders = wmsStockInOrdersService.getById(inOrderId);
        //仓库
        String warehouseId = stockInOrders.getWarehouseId();
        //入库单状态
        String status = stockInOrders.getStatus();

        if(!(status.equals(WarehouseDictEnum.INBOUND_APPROVED.getCode()))){
            throw new JeecgBootException("入库单状态为审核通过时才可创建收货任务！");
        }

        //根据入库单id查询入库单明细列表
        List<WmsStockInOrderItems> stockInOrderItems = stockInOrderItemsService.selectByMainId(inOrderId);

        //根据入库单明细表创建收货任务
        for(WmsStockInOrderItems stockInOrderItem : stockInOrderItems) {
            //创建收货任务
            WmsTasks wmsTasks = new WmsTasks();
            //任务类型,收货任务
            wmsTasks.setTaskType(WarehouseDictEnum.TASK_TYPE_RECEIVING.getCode());
            //任务状态，已创建
            wmsTasks.setTaskStatus(WarehouseDictEnum.TASK_STATUS_CREATED.getCode());
            //任务创建时间
            wmsTasks.setCreateTime(new Date());
            //任务号
            wmsTasks.setTaskNumber(generateTaskCode());
            //目的仓库
            wmsTasks.setTargetWarehouseId(warehouseId);
            //入库单id
            wmsTasks.setStockInOrderId(stockInOrderItem.getOrderId());
            //入库单明细id
            wmsTasks.setStockInOrderItemId(stockInOrderItem.getId());
            //商品id
            wmsTasks.setProductId(stockInOrderItem.getProductId());
            //商品采购数量
            wmsTasks.setQuantity(stockInOrderItem.getExpectedQuantity());
            //完成数量为0
            wmsTasks.setCompletedQuantity(0);
            //执行人
            wmsTasks.setOperator(operator);
            //创建任务
            save(wmsTasks);
        }
        //更新入库单状态为收货中
        WmsStockInOrders stockInOrdersUpdate = new WmsStockInOrders();
        stockInOrdersUpdate.setId(inOrderId);//入库单id
        stockInOrdersUpdate.setStatus(WarehouseDictEnum.INBOUND_RECEIVING.getCode());//收货中
        boolean b = wmsStockInOrdersService.updateById(stockInOrdersUpdate);
        if(!b){
            throw new JeecgBootException("创建收货任务过程中更新入库单状态失败");
        }

        //根据入库单id更新入库单明细状态为收货中
        boolean update = stockInOrderItemsService.update(null,
                new LambdaUpdateWrapper<WmsStockInOrderItems>().eq(WmsStockInOrderItems::getOrderId, inOrderId)
                        .set(WmsStockInOrderItems::getStatus, WarehouseDictEnum.INBOUND_DETAIL_RECEIVING.getCode()));
        if(!update){
            throw new JeecgBootException("创建收货任务过程中更新入库单明细状态失败");
        }


    }



    /**
     * 任务号自动生成  TSK+年月日+5位序号
     */
    public String generateTaskCode(){
        //参考上边的代码实现
        String time = DateUtils.now().substring(0, 10).replace("-", "");
        String key = "tsk_number"+time;
        long incr = redisUtil.incr(key, 1);
        if(incr == 1){
            //设置过期时间，设置24小时+10秒的目的是避免并发产生订单号重复
            redisUtil.expire(key, 24*60*60+10);
        }
        //将incr组成4位字符串
        String incrStr = String.format("%05d", incr);
        String taskNumber = "TSK"+time+incrStr;

        return taskNumber;
    }


    /**
     * 分页查询任务
     */
    @Override
    public IPage<WmsTasks> pageQuery(WmsTasks wmsTasks, Integer pageNo, Integer pageSize) {
        //开始分页
        Page<Object> page = PageHelper.startPage(pageNo, pageSize);

        List<WmsTasks> list = baseMapper.pageQuery(wmsTasks);

        PageDTO<WmsTasks> wmsTasksPageDTO = new PageDTO<>();
        wmsTasksPageDTO.setRecords(list);
        wmsTasksPageDTO.setTotal(page.getTotal());
        wmsTasksPageDTO.setSize(page.getPageSize());
        wmsTasksPageDTO.setCurrent(page.getPageNum());
        wmsTasksPageDTO.setPages(page.getPages());


        return wmsTasksPageDTO;
    }


    /**
     * 收货
     * @param wmsTasksRecords
     */
    @Override
    public void receive(WmsTasksRecords wmsTasksRecords) {

        //使用公共方法，执行收货操作
        WmsTasks wmsTasks = execute(wmsTasksRecords);

        //更新入库单明细中的收货数量及不良品数量，当良品数量加不良品数量等采购数量，更新状态为收货完成
        stockInOrderItemsService.updateReceivedStatus(wmsTasks.getStockInOrderItemId());
        //更新入库单状态为收货完成或收货中
        String inOrderStatus = wmsStockInOrdersService.updateReceivedStatus(wmsTasks.getStockInOrderId());

        // todo 如果入库单收货完成，自动创建上架任务
        if(WarehouseDictEnum.INBOUND_RECEIVED.getCode().equals(inOrderStatus)){
            //创建上架任务
            createPutawayTask(wmsTasks.getStockInOrderId());
        }

        //存储库存信息
        //库存属性
        String inventoryAttribute = wmsTasksRecords.getInventoryAttribute();
        //向库存表中添加库存记录
        //wmsInventoryService.createInventoryByReceive(wmsTasksRecords);
        WmsInventoryTransParam inventoryTransParam = new WmsInventoryTransParam();//库存变更参数设置
        inventoryTransParam.setProductId(wmsTasksRecords.getProductId());
        inventoryTransParam.setExecQuantity(wmsTasksRecords.getExecQuantity());
        inventoryTransParam.setWarehouseId(wmsTasksRecords.getTargetWarehouseId());
        inventoryTransParam.setSourceLocationCode(wmsTasks.getSourceLocationCode());
        inventoryTransParam.setTargetLocationCode(wmsTasksRecords.getTargetLocationCode());
        inventoryTransParam.setBatchNumber(wmsTasksRecords.getBatchNumber());
        inventoryTransParam.setExpiryDate(wmsTasksRecords.getExpiryDate());
        inventoryTransParam.setTransactionType(WarehouseDictEnum.INVENTORY_PUTAWAY.getCode());
        //保质期到期日
        inventoryTransParam.setExpiryDate(wmsTasksRecords.getExpiryDate());
        //入库时间
        inventoryTransParam.setOperationTime(wmsTasksRecords.getOperationTime());
        //库存属性为良品则可售
        if(WarehouseDictEnum.INVENTORY_ATTRIBUTE_GOOD.getCode().equals(inventoryAttribute)){
            inventoryTransParam.setIsSellable("1");
        }else{
            inventoryTransParam.setIsSellable("0");
        }

        //存储库存
        wmsInventoryTransByPutaway.transfer(inventoryTransParam);
    }


    /**
     * 执行任务
     * @param wmsTasksRecords
     * @return
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public WmsTasks execute(WmsTasksRecords wmsTasksRecords) {
        //任务id
        String taskId = wmsTasksRecords.getTaskId();
        //查询任务
        WmsTasks wmsTasks = this.getById(taskId);
        if(wmsTasks == null){
            throw new JeecgBootException("任务不存在");
        }

        //计划数量
        Integer planQuantity = wmsTasks.getQuantity();
        //完成数量
        Integer completedQuantity = wmsTasks.getCompletedQuantity();
        //本次执行数量
        Integer executeQuantity = wmsTasksRecords.getExecQuantity();
        //总执行数量不能大于计划数量
        if(completedQuantity+executeQuantity>planQuantity){
            throw new JeecgBootException("总执行数量不能大于计划数量");
        }


        //仓库id
        wmsTasksRecords.setTargetWarehouseId(wmsTasks.getTargetWarehouseId());
        //入库单id
        wmsTasksRecords.setStockInOrderId(wmsTasks.getStockInOrderId());
        //入库单明细id
        wmsTasksRecords.setStockInOrderItemId(wmsTasks.getStockInOrderItemId());
        //波次id 用于波次管理
        wmsTasksRecords.setWaveOrderId(wmsTasks.getWaveOrderId());
        //波次拣货明细id 用于波次管理
        wmsTasksRecords.setWaveSkuSummaryId(wmsTasks.getWaveSkuSummaryId());
        //任务id
        wmsTasksRecords.setTaskId(wmsTasks.getId());
        //商品 id
        wmsTasksRecords.setProductId(wmsTasks.getProductId());
        //任务编码
        wmsTasksRecords.setTaskNumber(wmsTasks.getTaskNumber());
        //任务类型
        wmsTasksRecords.setTaskType(wmsTasks.getTaskType());
        //执行时间
        wmsTasksRecords.setOperationTime(new Date());
        //执行人
        wmsTasksRecords.setOperator(wmsTasks.getOperator());

        //添加任务执行记录
        boolean save = wmsTasksRecordsService.save(wmsTasksRecords);
        if(!save){
            throw new JeecgBootException("添加任务执行记录失败");
        }

        //向任务表增加完成收货数量
        LambdaUpdateWrapper<WmsTasks> wmsTasksLambdaUpdateWrapper = new LambdaUpdateWrapper<WmsTasks>()
                .eq(WmsTasks::getId, taskId)
                .setSql("completed_quantity = completed_quantity + {0}", executeQuantity);

        boolean update = this.update(wmsTasksLambdaUpdateWrapper);
        if(!update){
            throw new JeecgBootException("更新完成收货数量任务失败");
        }


        //重新查询最新数据
        wmsTasks = this.getById(taskId);
        //查询完成数量
        completedQuantity = wmsTasks.getCompletedQuantity();
        //如果完成数量等于计划数量，更新任务状态为已完成
        if(completedQuantity.equals(planQuantity)){
            wmsTasks.setTaskStatus(WarehouseDictEnum.TASK_STATUS_COMPLETED.getCode());
            this.updateById(wmsTasks);
        }
        return wmsTasks;
    }



    /**
     * 自动创建上架任务
     * @param inOrderId
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void createPutawayTask(String inOrderId) {

        //获取入库单信息
        WmsStockInOrders stockInOrders = wmsStockInOrdersService.getById(inOrderId);
        //如果非收货完成状态则不创建上架任务
        if(!WarehouseDictEnum.INBOUND_RECEIVED.getCode().equals(stockInOrders.getStatus())){
            return;
        }

        //根据入库单id查询任务记录表中为收货类型的任务且收货类型为良品
        List<WmsTasksRecords> putawayTasks = wmsTasksRecordsMapper.selectByOrderIdAndTaskType(inOrderId, WarehouseDictEnum.TASK_TYPE_RECEIVING.getCode(), WarehouseDictEnum.RECEIVING_GOOD.getCode());

        //根据收货记录自动创建上架任务
        for(WmsTasksRecords putawayTask : putawayTasks) {
            //创建上架任务
            WmsTasks wmsTasks = new WmsTasks();
            wmsTasks.setTaskNumber(generateTaskCode());//任务编号
            wmsTasks.setTaskType(WarehouseDictEnum.TASK_TYPE_PUTAWAY.getCode());//设置任务类型为上架任务
            wmsTasks.setTaskStatus(WarehouseDictEnum.TASK_STATUS_CREATED.getCode());//设置任务状态为已创建
            wmsTasks.setCreateTime(new Date());//设置创建时间
            wmsTasks.setStockInOrderId(putawayTask.getStockInOrderId());//设置入库单id
            wmsTasks.setStockInOrderItemId(putawayTask.getStockInOrderItemId());//设置入库单明细id
            wmsTasks.setProductId(putawayTask.getProductId());//设置商品id
            wmsTasks.setQuantity(putawayTask.getExecQuantity());//待上架数量为收货完成数量
            wmsTasks.setCompletedQuantity(0);//设置完成数量为0
            wmsTasks.setSourceLocationCode(putawayTask.getTargetLocationCode());//来源储位编码为目标储位编码
            wmsTasks.setSourceContainerCode(putawayTask.getTargetContainerCode());//来源容器编码为目标容器编码
            wmsTasks.setTargetWarehouseId(putawayTask.getTargetWarehouseId());//设置仓库id
            wmsTasks.setBatchNumber(putawayTask.getBatchNumber());//设置批次号
            wmsTasks.setExpiryDate(putawayTask.getExpiryDate());//设置保质期到期日
            wmsTasks.setOperator(putawayTask.getOperator());//设置操作人
            save(wmsTasks);
        }

        //更新入库单状态为上架中
        WmsStockInOrders stockInOrdersUpdate = new WmsStockInOrders();
        stockInOrdersUpdate.setId(inOrderId);
        stockInOrdersUpdate.setStatus(WarehouseDictEnum.INBOUND_PUTAWAYING.getCode());
        boolean b = wmsStockInOrdersService.updateById(stockInOrdersUpdate);
        if(!b){
            throw new JeecgBootException("创建上架任务过程中更新入库单状态失败");
        }
    }

    /**
     * 上架
     * @param wmsTasksRecords
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void putaway(WmsTasksRecords wmsTasksRecords) {

        //使用公共方法，执行上架操作
        WmsTasks wmsTasks = execute(wmsTasksRecords);

        //查询上架任务记录，计算上架总数并记录到入库单明细
        stockInOrderItemsService.updatePutawayStatus(wmsTasks.getStockInOrderItemId());
        //更新入库单状态为上架完成或上架中
        String inOrderStatus = wmsStockInOrdersService.updatePutawayStatus(wmsTasks.getStockInOrderId());

        //向库存表中添加库存记录
        //wmsInventoryService.createInventoryByReceive(wmsTasksRecords);
        WmsInventoryTransParam inventoryTransParam = new WmsInventoryTransParam();//库存变更参数设置
        inventoryTransParam.setProductId(wmsTasksRecords.getProductId());
        inventoryTransParam.setExecQuantity(wmsTasksRecords.getExecQuantity());
        inventoryTransParam.setWarehouseId(wmsTasksRecords.getTargetWarehouseId());
        inventoryTransParam.setSourceLocationCode(wmsTasksRecords.getSourceLocationCode());
        inventoryTransParam.setTargetLocationCode(wmsTasksRecords.getTargetLocationCode());
        inventoryTransParam.setBatchNumber(wmsTasksRecords.getBatchNumber());
        inventoryTransParam.setExpiryDate(wmsTasksRecords.getExpiryDate());
        inventoryTransParam.setTransactionType(WarehouseDictEnum.INVENTORY_PUTAWAY.getCode());
        inventoryTransParam.setRemarks("上架,入库单:" + wmsTasksRecords.getStockInOrderId());
        //上架时间
        inventoryTransParam.setOperationTime(wmsTasksRecords.getOperationTime());

        //存储库存
        wmsInventoryTransByPutaway.transfer(inventoryTransParam);
    }

}
