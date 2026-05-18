package org.jeecg.modules.wms.inorder.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Param;
import org.jeecg.modules.wms.inorder.entity.WmsStockInOrders;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
 * @Description: 入库单主表
 * @Author: jeecg-boot
 * @Date:   2026-05-17
 * @Version: V1.0
 */
public interface WmsStockInOrdersMapper extends BaseMapper<WmsStockInOrders> {


    /**
     * 分页列表查询
     * @param wmsStockInOrders
     */
    List<WmsStockInOrders> queryList(WmsStockInOrders wmsStockInOrders);
}
