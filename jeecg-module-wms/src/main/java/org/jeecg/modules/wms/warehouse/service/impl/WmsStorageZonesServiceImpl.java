package org.jeecg.modules.wms.warehouse.service.impl;

import com.alibaba.druid.util.StringUtils;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.PageDTO;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import org.jeecg.common.exception.JeecgBootException;
import org.jeecg.modules.wms.WarehouseDictEnum;
import org.jeecg.modules.wms.warehouse.entity.WmsStorageZones;
import org.jeecg.modules.wms.warehouse.mapper.WmsStorageZonesMapper;
import org.jeecg.modules.wms.warehouse.service.IWmsStorageZonesService;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import java.util.List;

/**
 * @Description: 储区表
 * @Author: jeecg-boot
 * @Date:   2026-05-14
 * @Version: V1.0
 */
@Service
public class WmsStorageZonesServiceImpl extends ServiceImpl<WmsStorageZonesMapper, WmsStorageZones> implements IWmsStorageZonesService {

    @Override
    public IPage<WmsStorageZones> queryList(WmsStorageZones wmsStorageZones, Integer pageNo, Integer pageSize) {

        //开始分页查询
        Page<Object> page = PageHelper.startPage(pageNo, pageSize);

        List<WmsStorageZones> list = baseMapper.queryList(wmsStorageZones);

        PageDTO<WmsStorageZones> wmsStorageZonesPageDTO = new PageDTO<>();
        wmsStorageZonesPageDTO.setRecords(list);
        wmsStorageZonesPageDTO.setTotal(page.getTotal());//总记录数
        wmsStorageZonesPageDTO.setPages(page.getPages());//总页数
        wmsStorageZonesPageDTO.setCurrent(page.getPageNum());//当前页码
        wmsStorageZonesPageDTO.setSize(page.getPageSize());//每页记录数

        return wmsStorageZonesPageDTO;
    }


    /**
     * 启用储区
     * @param id
     */
    @Override
    public void enable(String id) {
        //判断参数是否为空
        if(StringUtils.isEmpty(id)){
            throw new JeecgBootException("参数为空");
        }
        //检验储区是否存在
        WmsStorageZones wmsStorageZones = this.getById(id);
        if(wmsStorageZones == null){
            throw new JeecgBootException("储区不存在");
        }
        //储区状态为“创建”或“禁用”时方可启用
        if(!(wmsStorageZones.getStatus().equals(WarehouseDictEnum.STATUS_CREATED.getCode()) ||
                wmsStorageZones.getStatus().equals(WarehouseDictEnum.STATUS_INACTIVE.getCode()))){
            throw new JeecgBootException("储区状态为“创建”或“禁用”时方可启用");
        }
        //启用储区
        wmsStorageZones.setStatus(WarehouseDictEnum.STATUS_ACTIVE.getCode());
        updateById(wmsStorageZones);

    }


    /**
     * 禁用储区
     * @param id
     */
    @Override
    public void disable(String id) {

        //判断参数是否为空
        if(StringUtils.isEmpty(id)){
            throw new JeecgBootException("参数为空");
        }
        //检验储区是否存在
        WmsStorageZones wmsStorageZones = this.getById(id);
        if(wmsStorageZones == null){
            throw new JeecgBootException("储区不存在");
        }
        //储区状态为“启用”时方可禁用
        if(!(wmsStorageZones.getStatus().equals(WarehouseDictEnum.STATUS_ACTIVE.getCode()))){
            throw new JeecgBootException("储区状态为“启用”时方可禁用");
        }
        //禁用储区
        wmsStorageZones.setStatus(WarehouseDictEnum.STATUS_INACTIVE.getCode());
        updateById(wmsStorageZones);
    }
}
