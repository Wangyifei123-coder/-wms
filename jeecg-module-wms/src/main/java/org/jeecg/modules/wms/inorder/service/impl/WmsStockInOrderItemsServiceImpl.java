package org.jeecg.modules.wms.inorder.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.jeecg.modules.wms.WarehouseDictEnum;
import org.jeecg.modules.wms.inorder.entity.WmsStockInOrderItems;
import org.jeecg.modules.wms.inorder.mapper.WmsStockInOrderItemsMapper;
import org.jeecg.modules.wms.inorder.service.IWmsStockInOrderItemsService;
import org.jeecg.modules.wms.wmstask.entity.WmsTasksRecords;
import org.jeecg.modules.wms.wmstask.service.IWmsTasksRecordsService;
import org.springframework.stereotype.Service;
import java.util.List;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * @Description: 入库单明细
 * @Author: jeecg-boot
 * @Date:   2026-05-17
 * @Version: V1.0
 */
@Service
public class WmsStockInOrderItemsServiceImpl extends ServiceImpl<WmsStockInOrderItemsMapper, WmsStockInOrderItems> implements IWmsStockInOrderItemsService {
	
	@Autowired
	private WmsStockInOrderItemsMapper wmsStockInOrderItemsMapper;
	@Autowired
	private IWmsTasksRecordsService wmsTasksRecordsService;

	@Override
	public List<WmsStockInOrderItems> selectByMainId(String mainId) {
		return wmsStockInOrderItemsMapper.selectByMainId(mainId);
	}

	@Override
	public void updateReceivedStatus(String stockInOrderItemId) {
		//查询入库单明细
		WmsStockInOrderItems stockInOrderItemUpdate = getById(stockInOrderItemId);

		//根据入库单明细id查询任务记录表
		LambdaQueryWrapper<WmsTasksRecords> eq = new LambdaQueryWrapper<WmsTasksRecords>().eq(WmsTasksRecords::getStockInOrderItemId, stockInOrderItemId);
		List<WmsTasksRecords> wmsTasksRecordsList = wmsTasksRecordsService.list(eq);
		//使用stream流汇总wmsTasksRecordsList中的不良品数量
		int badQuantity = wmsTasksRecordsList.stream().filter(wmsTasksRecord -> wmsTasksRecord.getInventoryAttribute().equals(WarehouseDictEnum.INVENTORY_ATTRIBUTE_DEFECTIVE.getCode())).mapToInt(WmsTasksRecords::getExecQuantity).sum();
		//良品数量
		int goodQuantity = wmsTasksRecordsList.stream().filter(wmsTasksRecord -> wmsTasksRecord.getInventoryAttribute().equals(WarehouseDictEnum.INVENTORY_ATTRIBUTE_GOOD.getCode())).mapToInt(WmsTasksRecords::getExecQuantity).sum();
		if(badQuantity > 0){
			stockInOrderItemUpdate.setDefectiveQuantity(badQuantity);
		}
		if(goodQuantity > 0){
			stockInOrderItemUpdate.setReceivedQuantity(goodQuantity);
		}
		//如果良品数量加不良品数量等于入库单明细采购数量则更新入库单明细状态为已完成
		if(stockInOrderItemUpdate.getExpectedQuantity().equals(stockInOrderItemUpdate.getReceivedQuantity() + stockInOrderItemUpdate.getDefectiveQuantity())){
			stockInOrderItemUpdate.setStatus(WarehouseDictEnum.INBOUND_DETAIL_RECEIVED.getCode());
		}

		updateById(stockInOrderItemUpdate);
	}
}
