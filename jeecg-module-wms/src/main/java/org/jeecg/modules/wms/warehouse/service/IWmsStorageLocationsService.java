package org.jeecg.modules.wms.warehouse.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import org.jeecg.modules.wms.warehouse.entity.WmsStorageLocations;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * @Description: 储位表
 * @Author: jeecg-boot
 * @Date:   2026-05-14
 * @Version: V1.0
 */
public interface IWmsStorageLocationsService extends IService<WmsStorageLocations> {


    /**
     * 查询列表
     * @param wmsStorageLocations
     * @param pageNo
     * @param pageSize
     * @return
     */
    IPage<WmsStorageLocations> queryList(WmsStorageLocations wmsStorageLocations, Integer pageNo, Integer pageSize);


    /**
     * 修改
     * @param wmsStorageLocations
     */
    void edit(WmsStorageLocations wmsStorageLocations);

    /**
     * 启用储位
     */
    void enable(String id);

    /**
     * 禁用储位
     */
    void disable(String id);

}
