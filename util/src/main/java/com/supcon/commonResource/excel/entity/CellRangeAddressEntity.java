package com.supcon.commonResource.excel.entity;

import org.apache.poi.ss.util.CellRangeAddress;
import java.util.List;

/**
 * @author chenzhuo
 * @project freemarker-excel
 * @description: 合并单元格信息
 * @create 20220322
 */

public class CellRangeAddressEntity {

	private CellRangeAddress cellRangeAddress;

	private List<Style.Border> borders;

	public CellRangeAddress getCellRangeAddress() {
		return cellRangeAddress;
	}

	public void setCellRangeAddress(CellRangeAddress cellRangeAddress) {
		this.cellRangeAddress = cellRangeAddress;
	}

	public List<Style.Border> getBorders() {
		return borders;
	}

	public void setBorders(List<Style.Border> borders) {
		this.borders = borders;
	}
	
	

}
