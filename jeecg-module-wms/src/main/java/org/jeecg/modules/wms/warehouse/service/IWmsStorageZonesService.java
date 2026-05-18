package org.jeecg.modules.wms.warehouse.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import org.jeecg.modules.wms.warehouse.entity.WmsStorageZones;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * @Description: 储区表
 * @Author: jeecg-boot
 * @Date:   2026-05-14
 * @Version: V1.0
 */
public interface IWmsStorageZonesService extends IService<WmsStorageZones> {
    /**
     * 分页查询库区信息
     */
    public IPage<WmsStorageZones> queryList(WmsStorageZones wmsStorageZones, Integer pageNo, Integer pageSize);


    /**
     * 启用储区
     */
    void enable(String id);

    /**
     * 禁用储区
     */
    void disable(String id);
}
