package org.jeecg.modules.wms.wave.mapper;

import java.util.List;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.annotations.Param;
import org.jeecg.modules.wms.wave.entity.WmsWaveSkuSummary;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
 * @Description: 波次拣货明细表
 * @Author: jeecg-boot
 * @Date:   2025-06-05
 * @Version: V1.0
 */
public interface WmsWaveSkuSummaryMapper extends BaseMapper<WmsWaveSkuSummary> {

    /**
     * 分页查询波次拣货明细（含波次单信息）
     */
    IPage<WmsWaveSkuSummary> selectWaveSkuSummaryPage(
            Page<WmsWaveSkuSummary> page,
            @Param("queryWrapper") QueryWrapper<WmsWaveSkuSummary> queryWrapper,
            @Param("lambdaQueryWrapper") LambdaQueryWrapper<WmsWaveSkuSummary> lambdaQueryWrapper
    );
}
