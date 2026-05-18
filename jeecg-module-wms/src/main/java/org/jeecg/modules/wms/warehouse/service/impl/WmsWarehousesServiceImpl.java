package org.jeecg.modules.wms.warehouse.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import me.zhyd.oauth.utils.StringUtils;
import org.jeecg.common.exception.JeecgBootException;
import org.jeecg.modules.wms.WarehouseDictEnum;
import org.jeecg.modules.wms.warehouse.entity.WmsWarehouses;
import org.jeecg.modules.wms.warehouse.mapper.WmsWarehousesMapper;
import org.jeecg.modules.wms.warehouse.service.IWmsWarehousesService;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

/**
 * @Description: 仓库表
 * @Author: jeecg-boot
 * @Date:   2026-05-14
 * @Version: V1.0
 */
@Service
public class WmsWarehousesServiceImpl extends ServiceImpl<WmsWarehousesMapper, WmsWarehouses> implements IWmsWarehousesService {

    @Override
    public void add(WmsWarehouses wmsWarehouses) {
        //添加时校验仓库代码是否已存在 sql select count(*) from wms_warehouses where warehouse_code = ?
        LambdaQueryWrapper<WmsWarehouses> ne = new LambdaQueryWrapper<WmsWarehouses>()
                .eq(WmsWarehouses::getWarehouseCode, wmsWarehouses.getWarehouseCode());
        if (this.count(ne) > 0) {
            throw new RuntimeException("仓库代码已存在");
        }
        //初始状态为“创建”
        wmsWarehouses.setStatus(WarehouseDictEnum.STATUS_CREATED.getCode());
        save(wmsWarehouses);
    }

    @Override
    public void edit(WmsWarehouses wmsWarehouses) {
        //修改时校验仓库代码是否已存在 sql select count(*) from wms_warehouses where warehouse_code = ? and id != ?
        LambdaQueryWrapper<WmsWarehouses> ne = new LambdaQueryWrapper<WmsWarehouses>()
                .eq(WmsWarehouses::getWarehouseCode, wmsWarehouses.getWarehouseCode())
                .ne(WmsWarehouses::getId, wmsWarehouses.getId());
        if (this.count(ne) > 0) {
            throw new RuntimeException("仓库代码已存在");
        }
        updateById(wmsWarehouses);
    }

    /**
     * 启动仓库
     * @param id
     */
    @Override
    public void enable(String id) {
        //检验参数是否为空
        if(StringUtils.isEmpty(id)){
            throw new JeecgBootException("参数为空");
        }
        //检验仓库是否存在
        WmsWarehouses wmsWarehouses = this.getById(id);
        if(wmsWarehouses == null){
            throw new JeecgBootException("仓库不存在");
        }
        //仓库状态为“创建”或"禁用"时方可启用
        if(!(wmsWarehouses.getStatus().equals(WarehouseDictEnum.STATUS_CREATED.getCode()) || wmsWarehouses.getStatus().equals(WarehouseDictEnum.STATUS_INACTIVE.getCode()))){
            throw new JeecgBootException("仓库状态为“创建”或禁用时方可启用");
        }
        wmsWarehouses.setStatus(WarehouseDictEnum.STATUS_ACTIVE.getCode());
        updateById(wmsWarehouses);
    }

    /**
     * 禁用仓库
     * @param id
     */
    @Override
    public void disable(String id) {
        //检验参数是否为空
        if(StringUtils.isEmpty(id)){
            throw new JeecgBootException("参数为空");
        }
        //检验仓库是否存在
        WmsWarehouses wmsWarehouses = this.getById(id);
        if(wmsWarehouses == null){
            throw new JeecgBootException("仓库不存在");
        }
        //仓库状态为“启用”时方可禁用
        if(!(wmsWarehouses.getStatus().equals(WarehouseDictEnum.STATUS_ACTIVE.getCode()))){
            throw new JeecgBootException("仓库状态“启用”时方可禁用");
        }
        wmsWarehouses.setStatus(WarehouseDictEnum.STATUS_INACTIVE.getCode());
        updateById(wmsWarehouses);
    }


}
