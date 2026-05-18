package org.jeecg.modules.wms.goods.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.PageDTO;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import org.jeecg.common.exception.JeecgBootException;
import org.jeecg.common.util.RedisUtil;
import org.jeecg.modules.wms.WarehouseDictEnum;
import org.jeecg.modules.wms.goods.entity.WmsCargoOwners;
import org.jeecg.modules.wms.goods.entity.WmsProductCategories;
import org.jeecg.modules.wms.goods.entity.WmsProducts;
import org.jeecg.modules.wms.goods.mapper.WmsCargoOwnersMapper;
import org.jeecg.modules.wms.goods.mapper.WmsProductsMapper;
import org.jeecg.modules.wms.goods.service.IWmsProductCategoriesService;
import org.jeecg.modules.wms.goods.service.IWmsProductsService;
import org.jeecg.modules.wms.warehouse.entity.WmsWarehouses;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import java.util.List;

/**
 * @Description: 商品信息表
 * @Author: jeecg-boot
 * @Date:   2026-05-16
 * @Version: V1.0
 */
@Service
public class WmsProductsServiceImpl extends ServiceImpl<WmsProductsMapper, WmsProducts> implements IWmsProductsService {

    @Autowired
    private WmsCargoOwnersMapper wmsCargoOwnersMapper;

    @Autowired
    private IWmsProductCategoriesService wmsProductCategoriesService;

    @Autowired
    private RedisUtil redisUtil;

    /**
     * 添加
     * @param wmsProducts
     */
    @Override
    public void add(WmsProducts wmsProducts) {

        //检验 货主id+商品编码 组合唯一性
        LambdaQueryWrapper<WmsProducts> ownerIdAndProductCodeQuery = new LambdaQueryWrapper<WmsProducts>()
                .eq(WmsProducts::getOwnerId, wmsProducts.getOwnerId())
                .eq(WmsProducts::getProductCode, wmsProducts.getProductCode());
        if(count(ownerIdAndProductCodeQuery) > 0){
            throw new JeecgBootException("货主id+商品编码组合已存在");
        }
        //检验商品条码唯一性
        LambdaQueryWrapper<WmsProducts> productBarcodeQuery = new LambdaQueryWrapper<WmsProducts>()
                .eq(WmsProducts::getProductBarcode, wmsProducts.getProductBarcode());
        if(count(productBarcodeQuery) > 0){
            throw new JeecgBootException("商品条码已存在");
        }
        //商品条码自动生成
        String barcode = generateProductBarcode(wmsProducts.getOwnerId(), wmsProducts.getCategoryId());
        wmsProducts.setProductBarcode(barcode);

        save(wmsProducts);
    }



    /**
     * 生成商品条码
     * 规则：6位货主编码 + 商品类别编码(实际位数) + 6位序号
     * 序号按货主ID+分类ID组合分别计数
     *
     * @param ownerId 货主ID
     * @param categoryId 分类ID
     * @return 生成的商品条码
     */
    private String generateProductBarcode(String ownerId, String categoryId) {
        // 查询货主编码
        if(ownerId == null || ownerId.isEmpty()) {
            throw new JeecgBootException("货主ID不能为空");
        }
        WmsCargoOwners cargoOwner = wmsCargoOwnersMapper.selectById(ownerId);
        if(cargoOwner == null) {
            throw new JeecgBootException("货主不存在");
        }
        String ownerCode = cargoOwner.getOwnerCode();

        // 查询分类编码
        if(categoryId == null || categoryId.isEmpty()) {
            throw new JeecgBootException("分类ID不能为空");
        }
        WmsProductCategories category = wmsProductCategoriesService.getById(categoryId);
        if(category == null) {
            throw new JeecgBootException("商品分类不存在");
        }
        String categoryCode = category.getCategoryCode();

        // 生成序号（按货主ID+分类ID组合分别计数）
        String redisKey = "WMS_PRODUCT_BARCODE_SEQ:" + ownerId + ":" + categoryId;
        long sequence;
        try {
            sequence = redisUtil.incr(redisKey, 1);
        } catch (Exception e) {
            throw new JeecgBootException("生成商品条码序号失败");
        }

        // 拼接条码：货主编码 + 分类编码 + 6位序号
        return ownerCode + categoryCode + String.format("%06d", sequence);
    }



    /**
     * 编辑
     * @param wmsProducts
     */
    @Override
    public void edit(WmsProducts wmsProducts) {
        //检验 货主id+商品编码 组合唯一性
        LambdaQueryWrapper<WmsProducts> ownerIdAndProductCodeQuery = new LambdaQueryWrapper<WmsProducts>()
                .eq(WmsProducts::getOwnerId, wmsProducts.getOwnerId())
                .eq(WmsProducts::getProductCode, wmsProducts.getProductCode())
                .ne(wmsProducts.getId() != null,WmsProducts::getId, wmsProducts.getId());


        if(count(ownerIdAndProductCodeQuery) > 0){
            throw new JeecgBootException("货主id+商品编码组合已存在");
        }
        //检验商品条码唯一性
        LambdaQueryWrapper<WmsProducts> productBarcodeQuery = new LambdaQueryWrapper<WmsProducts>()
                .eq(WmsProducts::getProductBarcode, wmsProducts.getProductBarcode())
                .ne(wmsProducts.getId() != null,WmsProducts::getId, wmsProducts.getId());

        if(count(productBarcodeQuery) > 0){
            throw new JeecgBootException("商品条码已存在");
        }
        updateById(wmsProducts);
    }


    /**
     * 查询列表
     * @param wmsProducts
     * @param pageNo
     * @param pageSize
     * @return
     */
    @Override
    public IPage<WmsProducts> queryPageList(WmsProducts wmsProducts, Integer pageNo, Integer pageSize) {
        //开始分页
        Page<Object> page = PageHelper.startPage(pageNo, pageSize);

        List<WmsProducts> list = baseMapper.queryPageList(wmsProducts);

        PageDTO<WmsProducts> productsPageDTO = new PageDTO<>();
        productsPageDTO.setRecords(list);
        productsPageDTO.setTotal(page.getTotal());//总记录数
        productsPageDTO.setPages(page.getPages());//总页数
        productsPageDTO.setCurrent(page.getPageNum());//当前页
        productsPageDTO.setSize(page.getPageSize());//每页记录数

        return productsPageDTO;
    }

}
