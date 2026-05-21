package org.jeecg.modules.wms.inventory.excel;


import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.util.Date;

@Getter
@Setter
@EqualsAndHashCode
public class WmsInventoryImport implements Serializable {

    @ExcelProperty("储位编码")
    private String locationCode;
    @ExcelProperty("批号")
    private String batchNumber;
    @ExcelProperty("保质期到期日")
    private Date expiryDate;
    @ExcelProperty("数量")
    private Integer stockQuantity;




    @ExcelProperty("仓库名称")
    private String warehouseName;
    @ExcelProperty("货主编码")
    private String ownerCode;
    @ExcelProperty("货主")
    private String ownerName;
    @ExcelProperty("商品编码")
    private String productCode;
    @ExcelProperty("商品名称")
    private String productName;
}