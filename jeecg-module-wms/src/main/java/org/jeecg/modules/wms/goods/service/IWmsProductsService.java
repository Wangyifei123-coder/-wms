package org.jeecg.modules.wms.goods.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import org.jeecg.modules.wms.goods.entity.WmsProducts;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * @Description: 商品信息表
 * @Author: jeecg-boot
 * @Date:   2026-05-16
 * @Version: V1.0
 */
public interface IWmsProductsService extends IService<WmsProducts> {


    /**
     * 添加
     * @param wmsProducts
     */
    void add(WmsProducts wmsProducts);


    /**
     * 编辑
     * @param wmsProducts
     */
    void edit(WmsProducts wmsProducts);

    /**
     * 查询列表
     * @param wmsProducts
     * @param pageNo
     * @param pageSize
     * @return
     */
    IPage<WmsProducts> queryPageList(WmsProducts wmsProducts, Integer pageNo, Integer pageSize);
}
