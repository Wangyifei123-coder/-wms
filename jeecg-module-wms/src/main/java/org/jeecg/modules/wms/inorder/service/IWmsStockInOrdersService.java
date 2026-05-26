package org.jeecg.modules.wms.inorder.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import org.jeecg.modules.wms.inorder.entity.WmsStockInOrderItems;
import org.jeecg.modules.wms.inorder.entity.WmsStockInOrders;
import com.baomidou.mybatisplus.extension.service.IService;
import java.io.Serializable;
import java.util.Collection;
import java.util.List;

/**
 * @Description: 入库单主表
 * @Author: jeecg-boot
 * @Date:   2026-05-17
 * @Version: V1.0
 */
public interface IWmsStockInOrdersService extends IService<WmsStockInOrders> {

	/**
	 * 添加
	 * @param wmsStockInOrders
	 */
	public void add(WmsStockInOrders wmsStockInOrders);



	/**
	 * 添加一对多
	 *
	 * @param wmsStockInOrders
	 * @param wmsStockInOrderItemsList
	 */
	public void saveMain(WmsStockInOrders wmsStockInOrders,List<WmsStockInOrderItems> wmsStockInOrderItemsList) ;
	
	/**
	 * 修改一对多
	 *
   * @param wmsStockInOrders
   * @param wmsStockInOrderItemsList
	 */
	public void updateMain(WmsStockInOrders wmsStockInOrders,List<WmsStockInOrderItems> wmsStockInOrderItemsList);
	
	/**
	 * 删除一对多
	 *
	 * @param id
	 */
	public void delMain (String id);
	
	/**
	 * 批量删除一对多
	 *
	 * @param idList
	 */
	public void delBatchMain (Collection<? extends Serializable> idList);


	/**
	 * 分页列表查询
	 * @param wmsStockInOrders
	 * @param pageNo
	 * @param pageSize
	 * @return
	 */
	IPage<WmsStockInOrders> queryList(WmsStockInOrders wmsStockInOrders, Integer pageNo, Integer pageSize);

	/**
	 * 提交审核
	 * @param id
	 */
	void submitAudit(String id);


	/**
	 * 审核
	 * @param wmsStockInOrders
	 */
	void audit(WmsStockInOrders wmsStockInOrders);

	/**
	 * 更新收货完成状态
	 * @param stockInOrderId 入库单id
	 * @return 更新后的入库单状态
	 */
	String updateReceivedStatus(String stockInOrderId);


	/**
	 * 更新上架完成状态
	 * @param stockInOrderId
	 * @return
	 */
	String updatePutawayStatus(String stockInOrderId);
}
