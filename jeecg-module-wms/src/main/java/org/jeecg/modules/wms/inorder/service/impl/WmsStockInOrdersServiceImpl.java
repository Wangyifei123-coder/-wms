package org.jeecg.modules.wms.inorder.service.impl;

import cn.hutool.core.date.DateUtil;
import com.baomidou.mybatisplus.core.injector.methods.SelectById;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.PageDTO;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import org.jeecg.common.exception.JeecgBootException;
import org.jeecg.common.util.DateUtils;
import org.jeecg.common.util.RedisUtil;
import org.jeecg.modules.wms.WarehouseDictEnum;
import org.jeecg.modules.wms.inorder.entity.WmsStockInOrders;
import org.jeecg.modules.wms.inorder.entity.WmsStockInOrderItems;
import org.jeecg.modules.wms.inorder.mapper.WmsStockInOrderItemsMapper;
import org.jeecg.modules.wms.inorder.mapper.WmsStockInOrdersMapper;
import org.jeecg.modules.wms.inorder.service.IWmsStockInOrderItemsService;
import org.jeecg.modules.wms.inorder.service.IWmsStockInOrdersService;
import org.springframework.stereotype.Service;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import java.io.Serializable;
import java.text.DateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Collection;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @Description: 入库单主表
 * @Author: jeecg-boot
 * @Date:   2026-05-17
 * @Version: V1.0
 */
@Service
public class WmsStockInOrdersServiceImpl extends ServiceImpl<WmsStockInOrdersMapper, WmsStockInOrders> implements IWmsStockInOrdersService {

	@Autowired
	private WmsStockInOrdersMapper wmsStockInOrdersMapper;
	@Autowired
	private WmsStockInOrderItemsMapper wmsStockInOrderItemsMapper;
	@Autowired
	private RedisUtil redisUtil;
	@Autowired
	private IWmsStockInOrderItemsService wmsStockInOrderItemsService;


	/**
	 * 新增入库单
	 * @param wmsStockInOrders
	 */
	@Override
	public void add(WmsStockInOrders wmsStockInOrders) {
		//入库单号自动生成
		String orderNumber = generateInordersNumber();
		//设置入库单号
		wmsStockInOrders.setOrderNumber(orderNumber);
		//默认状态设为初始状态
		wmsStockInOrders.setStatus(WarehouseDictEnum.INBOUND_INITIAL.getCode());

		wmsStockInOrdersMapper.insert(wmsStockInOrders);
	}

	/**
	 * 入库单号自动生成
	 * @return
	 */
	public String generateInordersNumber(){
		String time = DateUtils.now().substring(0, 10).replace("-", "");
		//key
		String key = "wms:asn_number"+time;
		long incr = redisUtil.incr(key, 1);
		if(incr == 1){
			//设置过期时间，设置24小时+10秒的目的是避免并发产生订单号重复
			redisUtil.expire(key, 24*60*60+10);
		}
		//将incr组成4位字符串
		String incrStr = String.format("%04d", incr);
		//拼接
		String orderNumber = "ASN"+time+incrStr;

		return orderNumber;
	}






	@Override
	@Transactional(rollbackFor = Exception.class)
	public void saveMain(WmsStockInOrders wmsStockInOrders, List<WmsStockInOrderItems> wmsStockInOrderItemsList) {
		wmsStockInOrdersMapper.insert(wmsStockInOrders);
		if(wmsStockInOrderItemsList!=null && wmsStockInOrderItemsList.size()>0) {
			for(WmsStockInOrderItems entity:wmsStockInOrderItemsList) {
				//外键设置
				entity.setOrderId(wmsStockInOrders.getId());
				wmsStockInOrderItemsMapper.insert(entity);
			}
		}
	}

	/**
	 * 更新入库单
	 * @param wmsStockInOrders
	 * @param wmsStockInOrderItemsList
	 */
	@Override
	@Transactional(rollbackFor = Exception.class)
	public void updateMain(WmsStockInOrders wmsStockInOrders,List<WmsStockInOrderItems> wmsStockInOrderItemsList) {
		//初始状态、审核失败状态可以修改
		if(!(WarehouseDictEnum.INBOUND_INITIAL.getCode().equals(wmsStockInOrders.getStatus())
				|| WarehouseDictEnum.INBOUND_REJECTED.getCode().equals(wmsStockInOrders.getStatus()))){
			throw new JeecgBootException("非初始状态、审核失败状态入库单不允许修改");
		}

		if(wmsStockInOrderItemsList==null || wmsStockInOrderItemsList.size()<=0){
			//抛出异常
			throw new JeecgBootException("请选择入库单明细");
		}
		//删除入库单明细数据
		wmsStockInOrderItemsMapper.deleteByMainId(wmsStockInOrders.getId());
		//对子表数据按商品分组,使用Stream流实现
		Map<String, List<WmsStockInOrderItems>> collect = wmsStockInOrderItemsList.stream().collect(Collectors.groupingBy(WmsStockInOrderItems::getProductId));
		//对List<WmsStockInOrderItems>进行合并
		List<WmsStockInOrderItems> mergeList = new ArrayList<>();
		collect.entrySet().stream().forEach(entry -> {
			List<WmsStockInOrderItems> value = entry.getValue();
			WmsStockInOrderItems merge = value.get(0);
			//明细的状态为初始状态
			merge.setStatus(WarehouseDictEnum.INBOUND_DETAIL_INITIAL.getCode());
			//入库单主表id
			merge.setOrderId(wmsStockInOrders.getId());
			if(value!=null && value.size()>1){
				merge.setExpectedQuantity(value.stream().mapToInt(WmsStockInOrderItems::getExpectedQuantity).sum());
				mergeList.add( merge);
			}else{
				mergeList.add(merge);
			}
		});

		int sum = mergeList.stream().mapToInt(WmsStockInOrderItems::getExpectedQuantity).sum();
		wmsStockInOrders.setTotalExpectedQuantity(sum);

		//添加子表数据
		boolean b = wmsStockInOrderItemsService.saveBatch(mergeList);
		if(!b){
			throw new JeecgBootException("保存入库单明细失败");
		}
		//更新入库单
		int i = wmsStockInOrdersMapper.updateById(wmsStockInOrders);
		if(i<=0){
			throw new JeecgBootException("更新入库单失败");
		}

	}


	@Override
	@Transactional(rollbackFor = Exception.class)
	public void delMain(String id) {
		wmsStockInOrderItemsMapper.deleteByMainId(id);
		wmsStockInOrdersMapper.deleteById(id);
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public void delBatchMain(Collection<? extends Serializable> idList) {
		for(Serializable id:idList) {
			wmsStockInOrderItemsMapper.deleteByMainId(id.toString());
			wmsStockInOrdersMapper.deleteById(id);
		}
	}


	/**
	 * 分页列表查询
	 * @param wmsStockInOrders
	 * @param pageNo
	 * @param pageSize
	 * @return
	 */
	@Override
	public IPage<WmsStockInOrders> queryList(WmsStockInOrders wmsStockInOrders, Integer pageNo, Integer pageSize) {
		//开始分页
		Page<Object> page = PageHelper.startPage(pageNo, pageSize);

		List<WmsStockInOrders> list = baseMapper.queryList(wmsStockInOrders);

		PageDTO<WmsStockInOrders> pageDTO = new PageDTO<>();
		pageDTO.setRecords(list);
		pageDTO.setTotal(page.getTotal());//总记录数
		pageDTO.setPages(page.getPages());//总页数
		pageDTO.setCurrent(page.getPageNum());//当前页
		pageDTO.setSize(page.getPageSize());//每页记录数

		return pageDTO;
	}

	/**
	 * 提交审核
	 * @param id
	 */
	@Override
	@Transactional(rollbackFor = Exception.class)
	public void submitAudit(String id) {

		WmsStockInOrders order = getById(id);
		//查询入库单是否为空
		if(order == null){
			throw new JeecgBootException("入库单为空");
		}

		//检验入库单状态
		if(!(WarehouseDictEnum.INBOUND_INITIAL.getCode().equals(order.getStatus()) ||
				WarehouseDictEnum.INBOUND_REJECTED.getCode().equals(order.getStatus()))){
	throw new JeecgBootException("非初始状态、审核失败状态的入库单不允许提交审核");
}

		//更新入库单状态为提交审核
		order.setStatus(WarehouseDictEnum.INBOUND_SUBMIT_AUDIT.getCode());
		wmsStockInOrdersMapper.updateById(order);
	}


	/**
	 * 审核
	 * @param wmsStockInOrders
	 */
	@Override
	public void audit(WmsStockInOrders wmsStockInOrders) {

		WmsStockInOrders order = getById(wmsStockInOrders.getId());
		//查询入库单是否为空
		if(order == null){
			throw new JeecgBootException("入库单为空");
		}
		//查询入库明细是否为空
		List<WmsStockInOrderItems> items = wmsStockInOrderItemsMapper.selectByMainId(order.getId());
		if(items == null || items.size()<=0){
			throw new JeecgBootException("入库单明细为空");
		}
		//检验入库单状态
		if(!(WarehouseDictEnum.INBOUND_SUBMIT_AUDIT.getCode().equals(order.getStatus()))){
			throw new JeecgBootException("非提交审核状态的入库单不允许审核");
		}
		//更新入库单状态
		order.setStatus(wmsStockInOrders.getStatus());

		wmsStockInOrdersMapper.updateById(order);
	}

	/**
	 * 更新收货完成状态
	 * @param stockInOrderId 入库单id
	 */
	public String updateReceivedStatus(String stockInOrderId){
		WmsStockInOrders stockInOrdersUpdate = getById(stockInOrderId);
		if(stockInOrdersUpdate==null) {
			//异常
			throw new JeecgBootException("入库单不存在");
		}
		//当前状态只有是收货中或审核通过时方可更新收货状态
		if(!(WarehouseDictEnum.INBOUND_RECEIVING.getCode().equals(stockInOrdersUpdate.getStatus())
				|| WarehouseDictEnum.INBOUND_APPROVED.getCode().equals(stockInOrdersUpdate.getStatus()))){
			throw new JeecgBootException("非收货中、审核通过状态入库单不允许更新收货状态");
		}
		//根据入库单id查询所有入库单明细的完成数量总和
		List<WmsStockInOrderItems> stockInOrderItems = wmsStockInOrderItemsService.selectByMainId(stockInOrderId);
		//使用stream流汇总stockInOrderItems中完成收货数量总和
		int totalCompletedQuantity = stockInOrderItems.stream().mapToInt(WmsStockInOrderItems::getReceivedQuantity).sum();
		//不良品数量
		int totalBadQuantity = stockInOrderItems.stream().mapToInt(WmsStockInOrderItems::getDefectiveQuantity).sum();
		// 如果stockInOrderItems中存在一个未收货完成则最终状态为未收货完成，否则为收货完成
		boolean b1 = stockInOrderItems.stream().anyMatch(stockInOrderItem -> !stockInOrderItem.getStatus().equals(WarehouseDictEnum.INBOUND_DETAIL_RECEIVED.getCode()));
		//新状态
		String status = b1 ? WarehouseDictEnum.INBOUND_RECEIVING.getCode() : WarehouseDictEnum.INBOUND_RECEIVED.getCode();
		//更新收货总量
		stockInOrdersUpdate.setTotalReceivedQuantity(totalCompletedQuantity);
		//更新不良品数量
		stockInOrdersUpdate.setTotalDefectiveQuantity(totalBadQuantity);
		stockInOrdersUpdate.setStatus(status);
		updateById(stockInOrdersUpdate);
		return status;
	}

	/**
	 * 更新上架完成状态
	 * @param stockInOrderId 入库单id
	 */
	public String updatePutawayStatus(String stockInOrderId){
		WmsStockInOrders stockInOrdersUpdate = getById(stockInOrderId);
		if(stockInOrdersUpdate==null) {
			throw new JeecgBootException("入库单不存在");
		}
		//当前状态只有是上架中方可更新上架状态
		if(!(WarehouseDictEnum.INBOUND_PUTAWAYING.getCode().equals(stockInOrdersUpdate.getStatus()))){
			throw new JeecgBootException("非上架中状态的入库单不允许更新上架状态");
		}
		//根据入库单id查询所有入库单明细
		List<WmsStockInOrderItems> stockInOrderItems = wmsStockInOrderItemsService.selectByMainId(stockInOrderId);
		//使用stream流汇总入库单明细中上架数量总和
		int totalShelvedQuantity = stockInOrderItems.stream().mapToInt(WmsStockInOrderItems::getShelvedQuantity).sum();
		//使用stream流汇总入库单明细中收货数量总和
		int totalReceivedQuantity = stockInOrderItems.stream().mapToInt(WmsStockInOrderItems::getReceivedQuantity).sum();
		//如果收货总数等于上架总数则上架完成，否则为上架中
		String status = totalReceivedQuantity > 0 && totalReceivedQuantity == totalShelvedQuantity
				? WarehouseDictEnum.INBOUND_PUTAWAYED.getCode()
				: WarehouseDictEnum.INBOUND_PUTAWAYING.getCode();
		//更新已上架总量
		stockInOrdersUpdate.setTotalShelvedQuantity(totalShelvedQuantity);
		stockInOrdersUpdate.setStatus(status);
		updateById(stockInOrdersUpdate);
		return status;
	}


}
