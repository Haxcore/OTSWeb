package com.supcon.commonResource;

import org.apache.commons.lang3.StringUtils;
import org.apache.poi.POIXMLDocumentPart;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.DateUtil;
import org.apache.poi.ss.usermodel.PictureData;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFClientAnchor;
import org.apache.poi.xssf.usermodel.XSSFDrawing;
import org.apache.poi.xssf.usermodel.XSSFPicture;
import org.apache.poi.xssf.usermodel.XSSFShape;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.openxmlformats.schemas.drawingml.x2006.spreadsheetDrawing.CTMarker;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ImportExcelUtil {
	private final static String excel2003L =".xls";    //2003- 版本的excel
	private final static String excel2007U =".xlsx";   //2007+ 版本的excel
	
	
	/**
	 * Excel导入
	 */
	public static  List<List<Object>> getBankListByExcel(int sheetIndex,InputStream in, String fileName) throws Exception{
		List<List<Object>> list = null;
		//创建Excel工作薄
		Workbook work = getWorkbook(in,fileName);
		if(null == work){
			throw new Exception(""+LangHelper.getMessage("4000_11")+"Excel"+LangHelper.getMessage("auto_674")+"");
		}
		Sheet sheet = null;
		Row row = null;
		Cell cell = null;
		list = new ArrayList<List<Object>>();

		sheet = work.getSheetAt(sheetIndex);
		if(sheet==null){
			return list;
		}
		//遍历当前sheet中的所有行
		//包涵头部，所以要小于等于最后一列数,这里也可以在初始值加上头部行数，以便跳过头部			
		for (int j = sheet.getFirstRowNum()+2; j <= sheet.getLastRowNum(); j++) {//跳过前两行
			//读取一行
			row = sheet.getRow(j);
			//去掉空行和表头
			/*if(row==null||row.getFirstCellNum()==j){
					continue;
					}*/
			if(row==null){
				continue;
			}
			//遍历所有的列
			List<Object> li = new ArrayList<Object>();


			for (int y = 0; y < row.getLastCellNum(); y++) {//从第1列开始读取
				cell = row.getCell(y);
				li.add(getCellValue(cell));
			}
			for(Object o: li){//不存空行
				if(!o.equals("") && !o.toString().trim().isEmpty()){//所有元素都不为空或空格，则认为不是空行
					list.add(li);
					break;
				}
			}		
		}

		return list;
	}
	
	
	/**
	 * Excel导入
	 */
	public static  List<List<Object>> getBankListByExcel(InputStream in, String fileName) throws Exception{
		List<List<Object>> list = null;
		//创建Excel工作薄
		Workbook work = getWorkbook(in,fileName);
		if(null == work){
			throw new Exception(""+LangHelper.getMessage("4000_11")+"Excel"+LangHelper.getMessage("auto_674")+"");
		}
		Sheet sheet = null;
		Row row = null;
		Cell cell = null;
		list = new ArrayList<List<Object>>();
		//遍历Excel中所有的sheet
		for (int i = 0; i < work.getNumberOfSheets(); i++) {
			sheet = work.getSheetAt(i);
			if(sheet==null){continue;}
			//遍历当前sheet中的所有行
			//包涵头部，所以要小于等于最后一列数,这里也可以在初始值加上头部行数，以便跳过头部			
			for (int j = sheet.getFirstRowNum()+2; j <= sheet.getLastRowNum(); j++) {//跳过前两行
				//读取一行
				row = sheet.getRow(j);
				//去掉空行和表头
				/*if(row==null||row.getFirstCellNum()==j){
					continue;
					}*/
				if(row==null){
					continue;
				}
				//遍历所有的列
				List<Object> li = new ArrayList<Object>();
				
				
				for (int y = 0; y < row.getLastCellNum(); y++) {//从第1列开始读取
					cell = row.getCell(y);
					li.add(getCellValue(cell));
				}
				for(Object o: li){//不存空行
					if(!o.equals("") && !o.toString().trim().isEmpty()){//所有元素都不为空或空格，则认为不是空行
						list.add(li);
						break;
					}
				}		
			}
		}
		return list;
	}
	/**
	 * Excel导入
	 * dataColumNum:数据列的列数
	 * imgageColumNum:图片列所在的列，从1开始标识
	 */
	public static  List<List<Object>> getBankListByExcel_Attachment(InputStream in, String fileName,int dataColumNum,int imgageColumNum) throws Exception{
		List<List<Object>> list = null;
		//创建Excel工作薄
		Workbook work = getWorkbook(in,fileName);
		if(null == work){
			throw new Exception(""+LangHelper.getMessage("4000_11")+"Excel"+LangHelper.getMessage("auto_674")+"");
		}
		Sheet sheet = null;
		Row row = null;
		Cell cell = null;
		list = new ArrayList<List<Object>>();
		//List pics = work.getAllPictures();
		//遍历Excel中所有的sheet
		for (int i = 0; i < work.getNumberOfSheets(); i++) {
			sheet = work.getSheetAt(i);
			Map<String, PictureData> pictures=getPictures((XSSFSheet)sheet);
			if(sheet==null){continue;}
			//遍历当前sheet中的所有行
			//包涵头部，所以要小于等于最后一列数,这里也可以在初始值加上头部行数，以便跳过头部			
			for (int j = sheet.getFirstRowNum()+2; j <= sheet.getLastRowNum(); j++) {//跳过前两行
				//读取一行
				row = sheet.getRow(j);
				//去掉空行和表头
				/*if(row==null||row.getFirstCellNum()==j){
					continue;
					}*/
				if(row==null){
					continue;
				}
				//遍历所有的列
				List<Object> li = new ArrayList<Object>();
				
				
				for (int y = 0; y< dataColumNum; y++) {//从第1列开始读取
					cell = y <= row.getLastCellNum() ? row.getCell(y) : null; //row.getLastCellNum()获取的列数可能小于实际的数据列数
					li.add(getCellValue(cell)); 
				}
				
				int maxColumn=30;
				
				for(int colum=dataColumNum ;colum<= maxColumn;colum++) {
					
					cell = colum <= row.getLastCellNum() ? row.getCell(colum) : null;
					
 					//判断pictures的keys是否判断当前的行列索引，如果包含，则说明这个单元格为图片，否则认为时字符串
					if(pictures.keySet() != null && pictures.keySet().contains(j+"-"+colum)) {
 						
						for (String key : pictures.keySet()) {
							String formStr=j+"-"+colum;
							if( key.equals(formStr)) {
//								if( row.getLastCellNum() <= imgageColumNum){
//									li.add(imgageColumNum, pictures.get(key).getData());
//								}else{
//									li.set(imgageColumNum, pictures.get(key).getData());
//								}
								li.add(colum, pictures.get(key).getData());
								break;
							}
						}		
					}else {
					    li.add(colum,getCellValue(cell)); 
					}
					
					
					
				}
				
				
				
				/*
				 * if (pics != null) { Picture pic = (Picture) pics.get
				 * (row.getLastCellNum()-1); //写入图片文件保存在本地中 li.add(pic); }
				 */
				for(Object o: li){//不存空行
					if(!o.equals("") && !o.toString().trim().isEmpty()){//所有元素都不为空或空格，则认为不是空行
						list.add(li);
						break;
					}
				}		
			}
		}
		return list;
	}
	
	public static int getLastRowNum(Sheet sheet) {
		int lastRowIndex = sheet.getLastRowNum();
		for (int i = lastRowIndex; i >= 3; i--) {
			Row row = sheet.getRow(i);
			Cell cell = row.getCell(9);
			if (cell != null) {
				lastRowIndex = i;
				break;
			}
		}
		return lastRowIndex;
	}
	
	/**
	 * 合盛硅业模板解析
	 * @param filePath
	 * @param fileName
	 * @param dataColumnNum
	 * @return
	 */
	public static LinkedHashMap<String, Object> importQuestionData(InputStream inputStream, String filePath, String fileName, int dataColumnNum) {
		LinkedHashMap<String, Object> map = new LinkedHashMap<>();
		try {
			Workbook workbook = getWorkbook(inputStream, fileName);
			String sheetName = "";
			String questionType = "";
			String templateFilePath = CommonHelper.getTemplateDirType("question_score_import.xlsx", "");    // 得到模板文件所在位置
			FileInputStream templateFileStream = new FileInputStream(new File(templateFilePath, "question_score_import.xlsx"));
			Workbook templateWorkbook = getWorkbook(templateFileStream, "question_score_import.xlsx");
			Sheet templateSheet = templateWorkbook.getSheetAt(0);
			int rowNum = 1;
			Comparator<Cell> comparator = new Comparator<Cell>() {
				@Override
				public int compare(Cell c1, Cell c2) {
					return c1.getColumnIndex() - c2.getColumnIndex();
				}
			};
			// 遍历所有sheet页
			for (int i = 0; i < workbook.getNumberOfSheets(); i++) {
				Sheet sheet = workbook.getSheetAt(i);
				sheetName = sheet.getSheetName();
				List<List<Object>> list = new ArrayList<>();
				// 遍历所有行
				for (int j = sheet.getFirstRowNum() + 3; j <= getLastRowNum(sheet); j++) {
					Row row = sheet.getRow(j);
					Row templateRow = templateSheet.createRow(++rowNum);
					if (row == null) {
						continue;
					}
					questionType = row.getCell(1).getStringCellValue();
					// 遍历所有列
					List<Object> cols = new ArrayList<>();
					List<Cell> cells = new ArrayList<>();
					for (int k = 0; k < dataColumnNum; k++) {
						Cell cell = row.getCell(k);
						Cell templateCell = null;
						if (k == 0) {
							templateCell = templateRow.createCell(6);
							templateCell.setCellValue(cell != null ? getCellValue(cell).toString() : "");
						}
						if (k == 1) {
							templateCell = templateRow.createCell(1);
							templateCell.setCellValue(questionType.equals("填空题") ? "简单填空题" : (cell != null ? cell.getStringCellValue() : ""));
						}
						if (k == 2) {
							templateCell = templateRow.createCell(9);
							// 答案类型为简单类型
							if (questionType.equals("单选题") || questionType.equals("多选题") || questionType.equals("判断题")) {
								templateCell.setCellValue("简单类型");
							} else {
								templateCell.setCellValue("");
							}
						}
						if (k == 3) {
							templateCell = templateRow.createCell(7);
							if (row.getCell(2).getStringCellValue().equals("是")) {
								templateCell.setCellValue(cell != null ? getCellValue(cell).toString() : "0");
							} else {
								templateCell.setCellValue("0");
							}
						}
						if (k == 4) {
							templateCell = templateRow.createCell(12);
							if (questionType.equals("多选题")) {
								// 多选题全选得分
								templateCell.setCellValue("全选得分");
							}
						}
						if (k == 5) {
							templateCell = templateRow.createCell(2);
							templateCell.setCellValue("");
						}
						if (k == 6) {
							templateCell = templateRow.createCell(4);
							String difficulty = cell != null ? cell.getStringCellValue() : "无";
							if (difficulty.equals("无") || difficulty.equals("易")) {
								templateCell.setCellValue("简单");
							} else if (difficulty.equals("较易") || difficulty.equals("中等")) {
								templateCell.setCellValue("一般");
							} else if (difficulty.equals("较难") || difficulty.equals("难")) {
								templateCell.setCellValue("困难");
							}
						}
						if (k == 7) {
							templateCell = templateRow.createCell(0);
							templateCell.setCellValue("");
						}
						if (k == 8) {
							templateCell = templateRow.createCell(5);
							String tag = cell != null ? cell.getStringCellValue() : "";
							if (StringUtils.isNotBlank(tag)) {
								// 标签中的","替换为"#"
								templateCell.setCellValue(tag.replace(",", "#"));
							} else {
								templateCell.setCellValue("化学");
							}
						}
						if (k == 9) {
							templateCell = templateRow.createCell(3);
							if (questionType.equals("填空题")) {
								// 题干中的[[]]替换为{{}}
								templateCell.setCellValue(cell != null ? cell.getStringCellValue().replace("[[", "{{").replace("]]", "}}") : "");
							} else {
								templateCell.setCellValue(cell != null ? cell.getStringCellValue() : "");
							}
						}
						if (k == 10) {
							templateCell = templateRow.createCell(15);
							templateCell.setCellValue(cell != null ? cell.getStringCellValue() : "");
						}
						if (k == 11) {
							templateCell = templateRow.createCell(10);
							if (questionType.equals("判断题")) {
								templateCell.setCellValue(cell != null && StringUtils.isNotBlank(getCellValue(cell).toString()) ? (cell.getStringCellValue().equals("A") ? "正确" : "错误") : "");
							} else if(!questionType.equals("填空题") && !questionType.equals("问答题")) {
								// 填空题和问答题不填
								templateCell.setCellValue(cell != null ? cell.getStringCellValue() : "");
							}
						}
						if (k == 12) {
							templateCell = templateRow.createCell(16);
							templateCell.setCellValue(cell != null ? cell.getStringCellValue() : "");
						}
						if (k == 13) {
							templateCell = templateRow.createCell(24);
							templateCell.setCellValue("");
						}
						if (k == 14) {
							templateCell = templateRow.createCell(17);
							templateCell.setCellValue(cell != null ? cell.getStringCellValue() : "");
						}
						if (k == 15) {
							templateCell = templateRow.createCell(8);
							templateCell.setCellValue("");
						}
						if (k == 16) {
							templateCell = templateRow.createCell(18);
							templateCell.setCellValue(cell != null ? cell.getStringCellValue() : "");
						}
						if (k == 17) {
							templateCell = templateRow.createCell(11);
							templateCell.setCellValue("");
						}
						if (k == 18) {
							templateCell = templateRow.createCell(19);
							templateCell.setCellValue(cell != null ? cell.getStringCellValue() : "");
						}
						if (k == 19) {
							templateCell = templateRow.createCell(13);
							templateCell.setCellValue("");
						}
						if (k == 20) {
							templateCell = templateRow.createCell(20);
							templateCell.setCellValue(cell != null ? cell.getStringCellValue() : "");
						}
						if (k == 21) {
							templateCell = templateRow.createCell(14);
							if (questionType.equals("问答题")) {
								templateCell.setCellValue(StringUtils.isNotBlank(row.getCell(11).getStringCellValue()) ? "正确答案：" + row.getCell(11).getStringCellValue() : "");
							} else {
								templateCell.setCellValue("");
							}
						}
						if (k == 22) {
							templateCell = templateRow.createCell(21);
							templateCell.setCellValue(cell != null ? cell.getStringCellValue() : "");
						}
						if (k == 23) {
							templateCell = templateRow.createCell(25);
							templateCell.setCellValue("");
						}
						if (k == 24) {
							templateCell = templateRow.createCell(22);
							templateCell.setCellValue(cell != null ? cell.getStringCellValue() : "");
						}
						if (k == 25) {
							templateCell = templateRow.createCell(26);
							templateCell.setCellValue("");
						}
						if (k == 26) {
							templateCell = templateRow.createCell(23);
							templateCell.setCellValue(cell != null ? cell.getStringCellValue() : "");
						}
						cells.add(templateCell);
					}
					cells.sort(comparator);
					for (int k = 0; k < cells.size(); k++) {
						cols.add(getCellValue(cells.get(k)));
					}
					// 过滤空行
					for (Object col : cols) {
						if (StringUtils.isNotBlank(col.toString())) {
							list.add(cols);
							break;
						}
					}
				}
				map.put(sheetName, list);
			}
			FileOutputStream templateOut = new FileOutputStream(new File(filePath, "template_" + fileName));
			templateWorkbook.write(templateOut);
			templateOut.close();
			templateFileStream.close();
			workbook.close();
			templateWorkbook.close();
		} catch (Exception e) {
			e.printStackTrace();
		}
		return map;
	}
	
	/**
	 * 判断是新模板还是旧模板
	 * @param inputStream
	 * @param fileName
	 * @return
	 */
	public static boolean isNewTemplate(FileInputStream inputStream, String fileName) {
		Workbook workbook = null;
		try {
			workbook = getWorkbook(inputStream, fileName);
		} catch (Exception e) {
			e.printStackTrace();
		}
		if (workbook == null) {
			return false;
		}
		String content = getCellValue(workbook.getSheetAt(0).getRow(2).getCell(0)).toString();
		return content.equals("归属目录") ? true : false;
	}
	
	/**
	   * 获取图片和位置 (xlsx)
	   * @param sheet
	   * @return
	   * @throws IOException
	   */
	  public static Map<String, PictureData> getPictures (XSSFSheet sheet) throws IOException {
	      Map<String, PictureData> map = new HashMap<String, PictureData>();
	      List<POIXMLDocumentPart> list = sheet.getRelations();
	      for (POIXMLDocumentPart part : list) {
	          if (part instanceof XSSFDrawing) {
	              XSSFDrawing drawing = (XSSFDrawing) part;
	              List<XSSFShape> shapes = drawing.getShapes();
	              for (XSSFShape shape : shapes) {
	                  XSSFPicture picture = (XSSFPicture) shape;
	                  XSSFClientAnchor anchor = picture.getPreferredSize();
	                  CTMarker marker = anchor.getFrom();
	                  String key =marker.getRow() + "-" + marker.getCol();// marker.getRow();//marker.getRow() + "-" + marker.getCol();
	                  map.put(key, picture.getPictureData());
	              }
	          }
	      }
	      return map;
	  }
	/**
	 * 描述：根据文件后缀，自适应上传文件的版本
	 */
	public static  Workbook getWorkbook(InputStream inStr,String fileName) throws Exception{
		Workbook wb = null;
		String fileType = fileName.substring(fileName.lastIndexOf("."));
		if(excel2003L.equals(fileType)){
			wb = new HSSFWorkbook(inStr);  //2003-
		}else if(excel2007U.equals(fileType)){
			wb = new XSSFWorkbook(inStr);  //2007+
		}else{
			/*			throw new CustomErrorException(ErrorCodes.EXCEL_PARSE_ERROR);*/
			new Exception("EXCEL_PARSE_ERROR");
		}
		return wb;
	}
	/**
	 * 描述：对表格中数值进行格式化
	 */
	public static  Object getCellValue(Cell cell){
		Object value = null;
		if(cell == null){
			value="";
			return value;
		}
		DecimalFormat df = new DecimalFormat("0");  //格式化字符类型的数字
		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-M-d");  //日期格式化
		DecimalFormat df2 = new DecimalFormat("0.00");  //格式化数字		
		DecimalFormat dfs = new DecimalFormat("0");
 		switch (cell.getCellType()) {
		case Cell.CELL_TYPE_STRING:
			value = cell.getRichStringCellValue().getString();
			break;
		case Cell.CELL_TYPE_NUMERIC:
			 if("General".equals(cell.getCellStyle().getDataFormatString())){//对数值型的单元格不做处理。数值型的单元格可能是编码，而编码不能限定保留小数位数
				/*value = df.format(cell.getNumericCellValue());*/
				 /*小数被取整的问题*/
			  /* Long longVal=Math.round(cell.getNumericCellValue());
			   Double doubleVal=cell.getNumericCellValue();
			   if(Double.parseDouble(longVal+".0") == doubleVal){//判断是否含有小数位.0
				   value=longVal;//保存为整数				   
			   }else{
				   value=df2.format(doubleVal);//保留两位小数
			   }	*/
				cell.setCellType(Cell.CELL_TYPE_STRING);//先转化为字符型
			    value=cell.getRichStringCellValue().getString();
			}else if("m/d/yy".equals(cell.getCellStyle().getDataFormatString())){
				value = sdf.format(cell.getDateCellValue());
			}else{
			    String formatStr=cell.getCellStyle().getDataFormatString();
 				short format =cell.getCellStyle().getDataFormat();
				//SimpleDateFormat timeSdf=null;//时间格式
				SimpleDateFormat dateSdf=null;//日期格式
				
				boolean isPercentNumber=false;//标识是否为百分数
				
				 if(formatStr != null && formatStr.indexOf("%") != -1){//百分数
					 isPercentNumber=true;
				 }else {
					 if(YMDArray.contains(formatStr)){ //判断是否为年月日格式
						 dateSdf=new SimpleDateFormat("yyyy-MM-dd");
					 }else if(format ==57  || YMArray.contains(formatStr)){// //判断是否为年月格式
						 dateSdf=new SimpleDateFormat("yyyy-MM");
					 }else if(format == 58 || MDArray.contains(formatStr)){// //判断是否为月日格式
						 dateSdf=new SimpleDateFormat("MM-dd");
					 }else if(YMDHMArray.contains(formatStr)){// //判断是否为年月日时分格式
						 dateSdf=new SimpleDateFormat("yyyy-MM-dd HH:mm");
					 }else if(YMDHMSArray.contains(formatStr)){// //判断是否为年月日时分秒格式
						 dateSdf=new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
					 }else if(HMArray.contains(formatStr)){// //判断是否为时分格式
						 dateSdf=new SimpleDateFormat("HH"+LangHelper.getMessage("auto_2365")+"mm"+LangHelper.getMessage("z_0073"));
					 }else if(HMSArray.contains(formatStr)){// //判断是否为时分秒格式
						 dateSdf=new SimpleDateFormat("HH:mm:ss");
					 }else if(MSArray.contains(formatStr)){// //判断是否为分秒格式
						 dateSdf=new SimpleDateFormat("mm"+LangHelper.getMessage("z_0073")+"ss"+LangHelper.getMessage("z_0074"));
					 }
				 }
		 				 
				if(dateSdf !=null){
					double va=cell.getNumericCellValue();
					Date date=DateUtil.getJavaDate(va);//时间日期统一用这个方式格式化
					value=dateSdf.format(date);
				}else if(isPercentNumber){//包含%,处理百分数
					String v=String.valueOf(cell.getNumericCellValue()*100);
					value=(v.endsWith(".0") ?   v.substring(0,v.length()-2)  :  v )  +"%";		
				}else{
					cell.setCellType(Cell.CELL_TYPE_STRING);
					value=cell.getRichStringCellValue().getString();
				}
			}
			break;
		case Cell.CELL_TYPE_BOOLEAN:
			value = cell.getBooleanCellValue();
			break;
		case Cell.CELL_TYPE_BLANK:
			value = "";
			break;
		default:
			value = "";//其余情况设置为空值
			break;
		}
		return value;
	}
	
	//年月日
	private static List<String> YMDArray = new ArrayList<>(Arrays.asList("yyyy\\-mm\\-dd","yyyy\\-m\\-d","yyyy/mm/dd","m/d/yy","yyyy\"年\"mm\"月\"dd\"日\"","reserved-0x1f","yyyy\"年\"m\"月\"d\"日\";@","yyyy/m/d;@","[DBNum1][$-804]yyyy\"年\"m\"月\"d\"日\";@"));
	//年月 57=>null
	private static List<String> YMArray =  new ArrayList<>(Arrays.asList("yyyy\\-mm","yyyy\\-m","yyyy/mm","yyyy/m","yyyy\"年\"mm\"月\"","yyyy\"年\"m\"月\";@","[DBNum1][$-804]yyyy\"年\"m\"月\";@"));
	//月日 58=>null
	private static List<String> MDArray =  new ArrayList<>(Arrays.asList("mm\\-dd","m\\-d","mm/dd","m/d","mm\"月\"dd\"日\"","m\"月\"d\"日\";@","[DBNum1][$-804]m\"月\"d\"日\";@"));
	//年月日时分
	private static List<String> YMDHMArray =  new ArrayList<>(Arrays.asList("yyyy\\-mm\\-dd\\ h:mm","yyyy\\-m\\-d\\ h:mm","yyyy/mm/dd\\ h:mm","m/d/yy h:mm","yyyy\"年\"mm\"月\"dd\"日\"\\ h\"时\"mm\"分\"","yyyy\"年\"m\"月\"d\"日\"\\ h\"时\"mm\"分\"","yyyy/m/d\\ h:mm;@"));
	//年月日时分秒
	private static List<String> YMDHMSArray =  new ArrayList<>(Arrays.asList("yyyy\\-mm\\-dd\\ h:mm:ss","yyyy\\-m\\-d\\ h:mm:ss","yyyy/mm/dd\\ h:mm:ss","yyyy/m/d\\ h:mm:ss","yyyy\"年\"mm\"月\"dd\"日\"\\ h\"时\"mm\"分\"ss\"秒\"","yyyy\"年\"m\"月\"d\"日\"\\ h\"时\"mm\"分\"ss\"秒\""));
	//时分
	private static List<String> HMArray =  new ArrayList<>(Arrays.asList("h:mm","reserved-0x20","h\"时\"mm\"分\";@","h:mm;@","[DBNum1][$-804]h\"时\"mm\"分\";@"));
	//时分秒
	private static List<String> HMSArray =  new ArrayList<>(Arrays.asList("h:mm:ss","reserved-0x21","h\"时\"mm\"分\"ss\"秒\";@","h:mm:ss;@"));
	//分秒
	private static List<String> MSArray =  new ArrayList<>(Arrays.asList("mm:ss","mm\"分\"ss\"秒\""));
	
	
	public static void main(String[] args){
		
		//读取Excel文件
		String filePath="C:\\Users\\user\\Desktop\\格式.xlsx";
		String fileName="test.xlsx";
		List<List<Object>> list;
		try {
			FileInputStream inputStream = new FileInputStream(new File(filePath));
			list = ImportExcelUtil.getBankListByExcel(inputStream,fileName);
			List<Object> spods=list.get(0);
			for(Object str : spods){
				System.out.println(str);
			}
	
			
 		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}

		 	
	}
	
	
}
