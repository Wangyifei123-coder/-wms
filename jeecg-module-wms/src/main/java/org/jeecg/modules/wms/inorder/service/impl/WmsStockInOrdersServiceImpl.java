package org.jeecg.modules.wms.inorder.service.impl;

import cn.hutool.core.date.DateUtil;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.PageDTO;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import org.jeecg.common.util.DateUtils;
import org.jeecg.common.util.RedisUtil;
import org.jeecg.modules.wms.WarehouseDictEnum;
import org.jeecg.modules.wms.inorder.entity.WmsStockInOrders;
import org.jeecg.modules.wms.inorder.entity.WmsStockInOrderItems;
import org.jeecg.modules.wms.inorder.mapper.WmsStockInOrderItemsMapper;
import org.jeecg.modules.wms.inorder.mapper.WmsStockInOrdersMapper;
import org.jeecg.modules.wms.inorder.service.IWmsStockInOrdersService;
import org.springframework.stereotype.Service;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import java.io.Serializable;
import java.text.DateFormat;
import java.util.List;
import java.util.Collection;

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

	@Override
	@Transactional(rollbackFor = Exception.class)
	public void updateMain(WmsStockInOrders wmsStockInOrders,List<WmsStockInOrderItems> wmsStockInOrderItemsList) {
		wmsStockInOrdersMapper.updateById(wmsStockInOrders);

		//1.先删除子表数据
		wmsStockInOrderItemsMapper.deleteByMainId(wmsStockInOrders.getId());

		//2.子表数据重新插入
		if(wmsStockInOrderItemsList!=null && wmsStockInOrderItemsList.size()>0) {
			for(WmsStockInOrderItems entity:wmsStockInOrderItemsList) {
				//外键设置
				entity.setOrderId(wmsStockInOrders.getId());
				wmsStockInOrderItemsMapper.insert(entity);
			}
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

}
