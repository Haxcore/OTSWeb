package com.supcon.commonResource.excel;

import java.net.URL;
import java.util.*;

import org.apache.poi.hssf.usermodel.HSSFClientAnchor;
import org.apache.poi.xssf.usermodel.XSSFClientAnchor;

import com.supcon.commonResource.excel.util.ExcelImageInput;
import com.supcon.commonResource.excel.util.FreemarkerInput;
import com.supcon.commonResource.excel.util.FreemarkerUtils;

public class ExportImageExcel {

	/**
	 * 导出带有图片的Excel示例,2003版xsl格式
	 */
	public void export2003(Map<String, Object> dataMap) {
		String imagePath = "";
		List<ExcelImageInput> excelImageInputs = new ArrayList<>();
		try {
			Enumeration<URL> urlEnumeration = this.getClass().getClassLoader().getResources("templates/image.png");
			URL url = urlEnumeration.nextElement();
			imagePath = url.getPath();
		} catch (Exception e) {
			e.printStackTrace();
		}
		// 若改变图片位置，修改后4个参数
		HSSFClientAnchor anchor = new HSSFClientAnchor(0, 0, 0, 0, (short) 16, 1, (short) 26, 27);
		ExcelImageInput excelImageInput = new ExcelImageInput(imagePath, 0, anchor);

		excelImageInputs.add(excelImageInput);
		FreemarkerInput freemarkerInput = new FreemarkerInput();
		freemarkerInput.setTemplateName("发票.ftl");
		freemarkerInput.setTemplateFilePath("");
		freemarkerInput.setDataMap(dataMap);
		freemarkerInput.setXmlTempFile("export/temp/");
		// 若导出不带图片的Excel，此参数为空即可
		freemarkerInput.setExcelImageInputs(excelImageInputs);
		freemarkerInput.setFileName("导出带图片Excel缓存文件");
		// 导出到项目所在目录下，export文件夹中
		FreemarkerUtils.exportImageExcel("export/带图片(2003版).xls", freemarkerInput);
	}

	/**
	 * 导出带有图片的Excel2007版，XLSX格式
	 */
	public static void export2007(Map<String, Object> dataMap,Map<Integer,List<Map<String,String>>> anchorListMap,String xmlTempDir,String tempFileName,
			String xmlTempFileName,String exportPath) {
		String imagePath = "";
		List<ExcelImageInput> excelImageInputs = new ArrayList<>();
//		try {
//			Enumeration<URL> urlEnumeration = this.getClass().getClassLoader().getResources("templates/image.png");
//			URL url = urlEnumeration.nextElement();
//			imagePath = url.getPath();
//		} catch (Exception e) {
//			e.printStackTrace();
//		}
//		// 若改变图片位置，修改后4个参数
//		XSSFClientAnchor anchor = new XSSFClientAnchor(0, 0, 0, 0, (short) 1, 4, (short) 2, 5);
//		ExcelImageInput excelImageInput = new ExcelImageInput(imagePath, 0, anchor);
//		excelImageInputs.add(excelImageInput);
		
		for(Integer index : anchorListMap.keySet()) {
			List<Map<String,String>>  sheetMapList =anchorListMap.get(index);
			
			for(Map<String,String> map :sheetMapList) {
				
				int col1 =Integer.valueOf(map.get("col1").toString());
				int row1 =Integer.valueOf(map.get("row1").toString());
				int col2 =Integer.valueOf(map.get("col2").toString());
				int row2 =Integer.valueOf(map.get("row2").toString());
				
				XSSFClientAnchor anchor = new XSSFClientAnchor(0, 0, 0, 0, (short)col1, row1, (short) col2, row2);//(short) 1, 4, (short) 2, 5
				ExcelImageInput excelImageInput = new ExcelImageInput(imagePath, index, anchor);
				excelImageInput.setImgPath(map.get("imgPath").toString());
				
				excelImageInputs.add(excelImageInput);
				
			}
			
		
		}
		
		
		
		
		FreemarkerInput freemarkerInput = new FreemarkerInput();
		freemarkerInput.setTemplateFilePath(xmlTempDir);
		freemarkerInput.setTemplateName(tempFileName);
		freemarkerInput.setDataMap(dataMap);
		freemarkerInput.setXmlTempFile(xmlTempDir);
		// 若导出不带图片的Excel，此参数为空即可
		freemarkerInput.setExcelImageInputs(excelImageInputs);
		freemarkerInput.setFileName(xmlTempFileName);
		// 导出到项目所在目录下，export文件夹中
		FreemarkerUtils.exportImageExcelNew(exportPath, freemarkerInput);
	}

}
