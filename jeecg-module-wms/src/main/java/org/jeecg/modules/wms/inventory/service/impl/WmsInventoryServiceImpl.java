package org.jeecg.modules.wms.inventory.service.impl;


import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.PageDTO;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import org.jeecg.modules.wms.goods.entity.WmsCargoOwners;
import org.jeecg.modules.wms.goods.entity.WmsProducts;
import org.jeecg.modules.wms.goods.excel.WmsProductsImport;
import org.jeecg.modules.wms.goods.service.IWmsCargoOwnersService;
import org.jeecg.modules.wms.goods.service.IWmsProductsService;
import org.jeecg.modules.wms.inventory.entity.WmsInventory;
import org.jeecg.modules.wms.inventory.excel.WmsInventoryImport;
import org.jeecg.modules.wms.inventory.mapper.WmsInventoryMapper;
import org.jeecg.modules.wms.inventory.service.IWmsInventoryService;
import org.jeecg.modules.wms.warehouse.entity.WmsWarehouses;
import org.jeecg.modules.wms.warehouse.service.IWmsWarehousesService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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

    @Autowired
    private IWmsWarehousesService wmsWarehousesService;
    @Autowired
    private IWmsCargoOwnersService wmsCargoOwnersService;
    @Autowired
    private IWmsProductsService wmsProductsService;
    @Autowired
    private IWmsInventoryService wmsInventoryService;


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


    /**
     * 导入库存
     * @param wmsInventoryImportList
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void importProduct(List<WmsInventoryImport> wmsInventoryImportList) {
        for (WmsInventoryImport wmsInventoryImport : wmsInventoryImportList){
            WmsInventory wmsInventory = convertWmsInventory(wmsInventoryImport);
            WmsInventory existInventory = getInventoryByUniqueKey(
                    wmsInventory.getProductId(),
                    wmsInventory.getLocationCode(),
                    wmsInventory.getBatchNumber());
            if (existInventory != null) {
                existInventory.setStockQuantity(existInventory.getStockQuantity() + wmsInventory.getStockQuantity());
                existInventory.setAvailableQuantity(existInventory.getAvailableQuantity() + wmsInventory.getStockQuantity());
                wmsInventoryService.updateById(existInventory);
            } else {
                wmsInventory.setAvailableQuantity(wmsInventory.getStockQuantity());
                wmsInventoryService.save(wmsInventory);
            }
        }
    }

    /**
     * 将WmsInventoryImport转换为WmsInventory
     * @param wmsInventoryImport
     * @return WmsInventory
     */
    private WmsInventory convertWmsInventory(WmsInventoryImport wmsInventoryImport) {
        WmsInventory wmsInventory = new WmsInventory();
        BeanUtils.copyProperties(wmsInventoryImport, wmsInventory);

        //处理名称
        //仓库名称
        String warehouseName = wmsInventoryImport.getWarehouseName();
        //根据仓库名称查询仓库id
        LambdaQueryWrapper<WmsWarehouses> queryWrapper1 = new LambdaQueryWrapper<WmsWarehouses>()
                .eq(WmsWarehouses::getWarehouseName, warehouseName);
        WmsWarehouses wmsWarehouses = wmsWarehousesService.getOne(queryWrapper1);
        if (wmsWarehouses == null) {
            throw new RuntimeException("仓库名称【" + warehouseName + "】不存在，请检查导入数据");
        }
        wmsInventory.setWarehouseId(wmsWarehouses.getId());

        //货主编码
        String ownerCode = wmsInventoryImport.getOwnerCode();
        //根据货主编码查询货主id
        LambdaQueryWrapper<WmsCargoOwners> queryWrapper2 = new LambdaQueryWrapper<WmsCargoOwners>()
                .eq(WmsCargoOwners::getOwnerCode, ownerCode);
        WmsCargoOwners wmsCargoOwners = wmsCargoOwnersService.getOne(queryWrapper2);
        if (wmsCargoOwners == null) {
            throw new RuntimeException("货主编码【" + ownerCode + "】不存在，请检查导入数据");
        }
        wmsInventory.setOwnerId(wmsCargoOwners.getId());

        //商品编码
        String productCode = wmsInventoryImport.getProductCode();
        //根据商品编码查询商品id
        LambdaQueryWrapper<WmsProducts> queryWrapper3 = new LambdaQueryWrapper<WmsProducts>()
                .eq(WmsProducts::getProductCode, productCode);
        WmsProducts wmsProducts = wmsProductsService.getOne(queryWrapper3);
        if (wmsProducts == null) {
            throw new RuntimeException("商品编码【" + productCode + "】不存在，请检查导入数据");
        }
        wmsInventory.setProductId(wmsProducts.getId());

        return wmsInventory;

    }
    }
