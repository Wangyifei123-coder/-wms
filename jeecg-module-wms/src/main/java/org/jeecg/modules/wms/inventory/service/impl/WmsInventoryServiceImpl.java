package org.jeecg.modules.wms.inventory.service.impl;


import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.PageDTO;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import org.jeecg.modules.wms.inventory.entity.WmsInventory;
import org.jeecg.modules.wms.inventory.mapper.WmsInventoryMapper;
import org.jeecg.modules.wms.inventory.service.IWmsInventoryService;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import java.util.List;

/**
 * @Description: 库存表
 * @Author: jeecg-boot
 * @Date:   2026-05-20
 * @Version: V1.0
 */
@Service
public class WmsInventoryServiceImpl extends ServiceImpl<WmsInventoryMapper, WmsInventory> implements IWmsInventoryService {


    /**
     * 查询唯一库存记录
     * @param productId
     * @param locationCode
     * @param batchNumber
     * @return
     */
    @Override
    public WmsInventory getInventoryByUniqueKey(String productId, String locationCode, String batchNumber) {
        WmsInventory wmsInventorySource = getOne(new LambdaQueryWrapper<WmsInventory>()
                .eq(WmsInventory::getProductId, productId)
                .eq(WmsInventory::getLocationCode, locationCode)
                .eq(StringUtils.isNotEmpty(batchNumber),WmsInventory::getBatchNumber, batchNumber)//批次号不为空时，查询批次号
                .eq(StringUtils.isEmpty(batchNumber),WmsInventory::getBatchNumber, ""));//批次号为空时，置空
        return wmsInventorySource;
    }


    /**
     * 分页列表查询
     * @param wmsInventory
     * @param pageNo
     * @param pageSize
     * @return
     */
    @Override
    public IPage<WmsInventory> queryPage(WmsInventory wmsInventory, Integer pageNo, Integer pageSize) {
        //开始分页
        Page<Object> page = PageHelper.startPage(pageNo, pageSize);

        List<WmsInventory> list = baseMapper.queryList(wmsInventory);

        PageDTO<WmsInventory> pageDTO = new PageDTO<>();
        pageDTO.setRecords(list);
        pageDTO.setTotal(page.getTotal());//总记录数
        pageDTO.setPages(page.getPages());//总页数
        pageDTO.setCurrent(page.getPageNum());//当前页
        pageDTO.setSize(page.getPageSize());//每页记录数

        return pageDTO;
    }
}
