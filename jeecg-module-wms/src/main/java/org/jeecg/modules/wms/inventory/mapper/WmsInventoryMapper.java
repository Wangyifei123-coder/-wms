package org.jeecg.modules.wms.inventory.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Param;
import org.jeecg.modules.wms.inventory.entity.WmsInventory;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
 * @Description: 库存表
 * @Author: jeecg-boot
 * @Date:   2026-05-20
 * @Version: V1.0
 */
public interface WmsInventoryMapper extends BaseMapper<WmsInventory> {

    /**
     * 库存列表查询
     * @param wmsInventory
     * @return
     */
    List<WmsInventory> queryList(WmsInventory wmsInventory);

}
