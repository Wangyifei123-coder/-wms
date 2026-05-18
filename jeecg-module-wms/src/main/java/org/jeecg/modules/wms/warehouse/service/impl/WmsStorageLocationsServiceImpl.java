package org.jeecg.modules.wms.warehouse.service.impl;

import com.alibaba.druid.util.StringUtils;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.PageDTO;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import org.jeecg.common.exception.JeecgBootException;
import org.jeecg.modules.wms.WarehouseDictEnum;
import org.jeecg.modules.wms.warehouse.entity.WmsStorageLocations;
import org.jeecg.modules.wms.warehouse.entity.WmsStorageZones;
import org.jeecg.modules.wms.warehouse.mapper.WmsStorageLocationsMapper;
import org.jeecg.modules.wms.warehouse.service.IWmsStorageLocationsService;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import java.util.List;

/**
 * @Description: 储位表
 * @Author: jeecg-boot
 * @Date:   2026-05-14
 * @Version: V1.0
 */
@Service
public class WmsStorageLocationsServiceImpl extends ServiceImpl<WmsStorageLocationsMapper, WmsStorageLocations> implements IWmsStorageLocationsService {

    //分页查询库区信息
    @Override
    public IPage<WmsStorageLocations> queryList(WmsStorageLocations wmsStorageLocations, Integer pageNo, Integer pageSize) {
        //开始分页
        Page<Object> page = PageHelper.startPage(pageNo, pageSize);

        List<WmsStorageLocations> list = baseMapper.queryList(wmsStorageLocations);

        PageDTO<WmsStorageLocations> wmsStorageLocationsPageDTO = new PageDTO<>();
        wmsStorageLocationsPageDTO.setRecords(list);
        wmsStorageLocationsPageDTO.setTotal(page.getTotal());//总记录数
        wmsStorageLocationsPageDTO.setPages(page.getPages());//总页数
        wmsStorageLocationsPageDTO.setCurrent(page.getPageNum());//当前页码
        wmsStorageLocationsPageDTO.setSize(page.getPageSize());//每页记录数

        return wmsStorageLocationsPageDTO;





    }


    /**
     * 修改
     * @param wmsStorageLocations
     */
    @Override
    public void edit(WmsStorageLocations wmsStorageLocations) {
        if(wmsStorageLocations.getStatus().equals(WarehouseDictEnum.STATUS_ACTIVE.getCode())){
            //启用时不准修改
            throw new JeecgBootException("储位启用时不可修改");
        }
        baseMapper.updateById(wmsStorageLocations);

    }

    @Override
    public void enable(String id) {
        //判断参数是否为空
        if(StringUtils.isEmpty(id)){
            throw new JeecgBootException("参数为空");
        }
        //检验储位是否存在
        WmsStorageLocations wmsStorageLocations = this.getById(id);
        if(wmsStorageLocations == null){
            throw new JeecgBootException("储位不存在");
        }
        //储位状态为“创建”或“禁用”时方可启用
        if(!(wmsStorageLocations.getStatus().equals(WarehouseDictEnum.STATUS_CREATED.getCode()) ||
                wmsStorageLocations.getStatus().equals(WarehouseDictEnum.STATUS_INACTIVE.getCode()))){
            throw new JeecgBootException("储位状态为“创建”或“禁用”时方可启用");
        }
        //启用储位
        wmsStorageLocations.setStatus(WarehouseDictEnum.STATUS_ACTIVE.getCode());
        updateById(wmsStorageLocations);
    }

    @Override
    public void disable(String id) {

        //判断参数是否为空
        if(StringUtils.isEmpty(id)){
            throw new JeecgBootException("参数为空");
        }
        //检验储位是否存在
        WmsStorageLocations wmsStorageLocations = this.getById(id);
        if(wmsStorageLocations == null){
            throw new JeecgBootException("储位不存在");
        }
        //储位状态为“启用”时方可禁用
        if(!(wmsStorageLocations.getStatus().equals(WarehouseDictEnum.STATUS_ACTIVE.getCode()))){
            throw new JeecgBootException("储位状态为“启用”时方可禁用");
        }
        //禁用储位
        wmsStorageLocations.setStatus(WarehouseDictEnum.STATUS_INACTIVE.getCode());
        updateById(wmsStorageLocations);
    }
}
