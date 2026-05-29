package org.jeecg.modules.wms.wave.strategy;

import lombok.RequiredArgsConstructor;
import org.jeecg.modules.wms.outorder.entity.WmsOutOrders;
import org.jeecg.modules.wms.outorder.entity.WmsOutOrdersAllocation;
import org.jeecg.modules.wms.outorder.entity.WmsOutOrdersItems;
import org.jeecg.modules.wms.outorder.service.IWmsOutOrdersItemsService;
import org.jeecg.modules.wms.wave.entity.WmsWaveStrategy;
import org.jeecg.modules.wms.wave.service.IWaveStrategyService;
import org.jeecg.modules.wms.wave.service.IWmsWaveMasterService;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 单品单件波次策略 - SISQ
 * 条件：订单中只有一个SKU，且总数量为1
 */
@Component
@RequiredArgsConstructor
public class SISQWaveStrategy extends IWaveStrategy {

    private final IWmsWaveMasterService wmsWaveMasterService;

    private final IWaveStrategyService waveStrategyService;

    private final IWmsOutOrdersItemsService wmsOutOrdersItemsService;

    @Override
    public void process(List<WmsOutOrders> orders, Map<String, List<WmsOutOrdersAllocation>> allocationsMap) {

        //包裹策略为STANDARD_STRATEGY
        String shipmentStrategy = "STANDARD_STRATEGY";
        //筛选满足条件的订单
        List<WmsOutOrders> matchorders = orders.stream().filter(order -> order.getTotalSku() == 1 && order.getTotalQuantity() == 1).collect(Collectors.toList());
        //如果满足条件的订单为空，则返回
        if(matchorders.isEmpty()){
            return;
        }

        //从波次策略表中查最小订单数
        WmsWaveStrategy waveStrategy = waveStrategyService.getStrategyByCode("SISQ");
        Integer minOrderCount = waveStrategy.getMinOrderCount();
        //从matchorders中提取出出库单id
        List<String> outOrderIds = matchorders.stream().map(WmsOutOrders::getId).collect(Collectors.toList());
        //根据出库单id查询出库单明细
        List<WmsOutOrdersItems> wmsOutOrdersItems = wmsOutOrdersItemsService.selectByOrderIds(outOrderIds);
        //将wmsOutOrdersItems中的skuid赋值到matchorders中
        matchorders.forEach(order -> {
            //找到和出库单匹配的出库单明细，从中获取到该明细的商品id
            WmsOutOrdersItems wmsOutOrdersItems1 = wmsOutOrdersItems.stream().filter(item -> item.getOrderId().equals(order.getId())).findFirst().orElse(null);
            order.setSkuId(wmsOutOrdersItems1.getSkuId());
        });
        //对matchorders按商品进行分组
        Map<String, List<WmsOutOrders>> collect = matchorders.stream().collect(Collectors.groupingBy(WmsOutOrders::getSkuId));
        List<WmsOutOrders> wmsOutOrders = new ArrayList<>();
        //遍历
        for (Map.Entry<String, List<WmsOutOrders>> entry : collect.entrySet()) {
            String skuid = entry.getKey();//商品id
            List<WmsOutOrders> skuOrders = entry.getValue();//该商品的出库单列表(一个商品可能有多个出库单，所以是list集合)
            //如果达到最小订单数，才创建波次
            if(skuOrders.size() > minOrderCount){
                //创建波次
                wmsWaveMasterService.addWave(skuOrders,getStrategyType(),shipmentStrategy);
                wmsOutOrders.addAll(skuOrders);
            }
        }
        //剩余的订单
        List<WmsOutOrders> collect1 = orders.stream().filter(order -> !wmsOutOrders.contains(order)).collect(Collectors.toList());
        //执行下一个
        processNext(collect1, allocationsMap);



    }



    @Override
    public String getStrategyType() {
        return "SISQ";
    }

    @Override
    public int getPriority() {
        return 1;
    }
}