package com.supcon.commonResource;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.Map;
import org.apache.poi.hssf.usermodel.DVConstraint;
import org.apache.poi.hssf.usermodel.HSSFDataValidation;
import org.apache.poi.hssf.usermodel.HSSFSheet;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.poifs.filesystem.POIFSFileSystem;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.ClientAnchor;
import org.apache.poi.ss.usermodel.CreationHelper;
import org.apache.poi.ss.usermodel.DataValidation;
import org.apache.poi.ss.usermodel.DataValidationConstraint;
import org.apache.poi.ss.usermodel.DataValidationHelper;
import org.apache.poi.ss.usermodel.Drawing;
import org.apache.poi.ss.usermodel.Name;
import org.apache.poi.ss.usermodel.Picture;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.util.CellRangeAddressList;
import org.apache.poi.xssf.streaming.SXSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.util.IOUtils;



public class ExportExcelUtil {

	private final static String excel2003L =".xls";    //2003- 版本的excel
	private final static String excel2007U =".xlsx";   //2007+ 版本的excel

	/**
	 *(2003 xls后缀 导出)
	 *importFilePath:导出模板路径
	 *list:文件内容
	 *exportFilePath:处理文件的保存路径
	 */
	public static void createXLS(  String importFilePath,List<List<Object>> list ,String exportFilePath) throws IOException{
		try {
			//excel模板路径
			File fi=new File(importFilePath);
			POIFSFileSystem fs = new POIFSFileSystem(new FileInputStream(fi));
			//读取excel模板
			HSSFWorkbook wb = new HSSFWorkbook(fs);
			//读取了模板内所有sheet内容
			HSSFSheet sheet = wb.getSheetAt(0);
			//如果这行没有了，整个公式都不会有自动计算的效果的
			sheet.setForceFormulaRecalculation(true);
			//在相应的单元格进行赋值		
			int rowIndex=2,columnIndex=0;//默认从第二行第一列开始赋值
			CellStyle cellstyle=wb.createCellStyle();
			cellstyle.setAlignment(CellStyle.ALIGN_CENTER);//水平对齐
			cellstyle.setVerticalAlignment(CellStyle.VERTICAL_CENTER);//垂直对齐
			for(List<Object>li : list){
				if(sheet.getRow(rowIndex) == null){
					sheet.createRow(rowIndex);
				}
				Row row=sheet.getRow(rowIndex++);
				for(Object obj: li){		
					
					if(row.getCell(columnIndex) == null){
						row.createCell(columnIndex);
					}
					Cell cell=row.getCell(columnIndex++);
					cell.setCellType(Cell.CELL_TYPE_STRING);
					cell.setCellStyle(cellstyle);
					cell.setCellValue(obj.toString());
					if(obj == null)
					{
						continue;
					}
					
					if(!obj.toString().equals(""))//值为空则不设置改Cell的值
					  cell.setCellValue(obj.toString());
				}
				columnIndex=0;
			}			
			//修改模板内容导出新模板
			FileOutputStream out = new FileOutputStream(exportFilePath);
			wb.write(out);
			out.close();
		}catch (Exception e) {
			new Exception("EXCEL_2003_EXPORT_ERROR");
		}

	}

	/**
	 *(2003 xls后缀 导出)
	 *importFilePath:导出模板路径
	 *list:文件内容
	 *exportFilePath:处理文件的保存路径
	 */
	public static void createXLS(  String importFilePath,Map<Integer, List<List<Object>> > listmap ,String exportFilePath) throws IOException{
		try {
			//excel模板路径
			File fi=new File(importFilePath);
			POIFSFileSystem fs = new POIFSFileSystem(new FileInputStream(fi));
			//读取excel模板
			HSSFWorkbook wb = new HSSFWorkbook(fs);
			//读取了模板内所有sheet内容
			
			
			for(Map.Entry<Integer, List<List<Object>>> Siter : listmap.entrySet() )
			{
				HSSFSheet sheet = wb.getSheetAt(Siter.getKey());
				//如果这行没有了，整个公式都不会有自动计算的效果的
				sheet.setForceFormulaRecalculation(true);
				//在相应的单元格进行赋值		
				int rowIndex=2,columnIndex=0;//默认从第二行第一列开始赋值
				CellStyle cellstyle=wb.createCellStyle();
				cellstyle.setAlignment(CellStyle.ALIGN_CENTER);//水平对齐
				cellstyle.setVerticalAlignment(CellStyle.VERTICAL_CENTER);//垂直对齐
				for(List<Object>li : Siter.getValue()){
					if(sheet.getRow(rowIndex) == null){
						sheet.createRow(rowIndex);
					}
					Row row=sheet.getRow(rowIndex++);
					for(Object obj: li){		
						
						if(row.getCell(columnIndex) == null){
							row.createCell(columnIndex);
						}
						Cell cell=row.getCell(columnIndex++);
						cell.setCellType(Cell.CELL_TYPE_STRING);
						cell.setCellStyle(cellstyle);
						cell.setCellValue(obj.toString());
						if(obj == null)
						{
							continue;
						}
						
						if(!obj.toString().equals(""))//值为空则不设置改Cell的值
						  cell.setCellValue(obj.toString());
					}
					columnIndex=0;
				}			
			}
			
			
			//修改模板内容导出新模板
			FileOutputStream out = new FileOutputStream(exportFilePath);
			wb.write(out);
			out.close();
		}catch (Exception e) {
			new Exception("EXCEL_2003_EXPORT_ERROR");
		}

	}

	
	
	/**
	 *
	 *(2007 xlsx后缀 导出)
	 *importFilePath:导出模板路径
	 *list:文件内容
	 *exportFilePath:处理文件的保存路径
	 */
	public static void createXLSX( String importFilePath,List<List<Object>> list ,String exportFilePath) throws IOException{
		try {
			//excel模板路径
			File fi=new File(importFilePath);
			InputStream in = new FileInputStream(fi);
			//读取excel模板
			XSSFWorkbook wb = new XSSFWorkbook(in);
			//读取了模板内所有sheet内容
			XSSFSheet sheet = wb.getSheetAt(0);
			//如果这行没有了，整个公式都不会有自动计算的效果的
			sheet.setForceFormulaRecalculation(true);
			//在相应的单元格进行赋值		
			int rowIndex=2,columnIndex=0;//默认从第二行第一列开始赋值
			CellStyle cellstyle=wb.createCellStyle();
			cellstyle.setAlignment(CellStyle.ALIGN_LEFT);//左对齐
			cellstyle.setVerticalAlignment(CellStyle.VERTICAL_CENTER);//垂直对齐
			Drawing patriarch = sheet.createDrawingPatriarch();
			for(List<Object>li : list){
				if(sheet.getRow(rowIndex) == null){
					sheet.createRow(rowIndex);
				}
				Row row=sheet.getRow(rowIndex++);
				row.setHeight((short)(30*20));
				for (int i = 0; i < li.size(); i++) {
					
					Object obj=li.get(i);
					if(row.getCell(columnIndex) == null){
						row.createCell(columnIndex);
					}
					Cell cell=row.getCell(columnIndex++);
					
					cell.setCellStyle(cellstyle);
					if(obj == null)
					{
						continue;
					}
					if(InputStream.class.isAssignableFrom(obj.getClass())) {
						replaceImage(wb, sheet, cell, (InputStream)obj, columnIndex-1, rowIndex-1, 50);
					}else {
						cell.setCellType(Cell.CELL_TYPE_STRING);
						cell.setCellValue(obj.toString());
					}
				}
				columnIndex=0;
			}			
			//修改模板内容导出新模板
			FileOutputStream out = new FileOutputStream(exportFilePath);
			wb.write(out);
			out.close();
		}catch (Exception e) {
			new Exception("EXCEL_2007_EXPORT_ERROR");
		}
	}
	
	public static void createXLSX( String importFilePath, Map<Integer, List<List<Object>>> maplist ,String exportFilePath) throws IOException{
		try {
			//excel模板路径
			File fi=new File(importFilePath);
			InputStream in = new FileInputStream(fi);
			//读取excel模板
			XSSFWorkbook wb = new XSSFWorkbook(in);
			//读取了模板内所有sheet内容
			
			for(Map.Entry<Integer, List<List<Object>>>  iter : maplist.entrySet()){
				XSSFSheet sheet = wb.getSheetAt(iter.getKey());
				//如果这行没有了，整个公式都不会有自动计算的效果的
				sheet.setForceFormulaRecalculation(true);
								//在相应的单元格进行赋值		
				int rowIndex=2,columnIndex=0;//默认从第二行第一列开始赋值
				CellStyle cellstyle=wb.createCellStyle();
				cellstyle.setAlignment(CellStyle.ALIGN_LEFT);//左对齐
				cellstyle.setVerticalAlignment(CellStyle.VERTICAL_CENTER);//垂直对齐
				Drawing patriarch = sheet.createDrawingPatriarch();
				for(List<Object>li : iter.getValue()){
					if(sheet.getRow(rowIndex) == null){
						sheet.createRow(rowIndex);
					}
					Row row=sheet.getRow(rowIndex++);
					row.setHeight((short)(30*20));
					for (int i = 0; i < li.size(); i++) {
						
						Object obj=li.get(i);
						if(row.getCell(columnIndex) == null){
							row.createCell(columnIndex);
						}
						Cell cell=row.getCell(columnIndex++);
						
						cell.setCellStyle(cellstyle);
						if(obj == null)
						{
							continue;
						}
						if(InputStream.class.isAssignableFrom(obj.getClass())) {
							replaceImage(wb, sheet, cell, (InputStream)obj, columnIndex-1, rowIndex-1, 50);
						}else {
							cell.setCellType(Cell.CELL_TYPE_STRING);
							cell.setCellValue(obj.toString());
						}
					}
					columnIndex=0;
				}		
}
				
			//修改模板内容导出新模板
			FileOutputStream out = new FileOutputStream(exportFilePath);
			wb.write(out);
			out.close();
		}catch (Exception e) {
			new Exception("EXCEL_2007_EXPORT_ERROR");
		}
	}
	
	public static void createXLSX(String importFilePath,List<List<Object>> list ,String exportFilePath,int rowIndex) throws IOException{
		try {
			//excel模板路径
			File fi=new File(importFilePath);
			InputStream in = new FileInputStream(fi);
			//读取excel模板
			XSSFWorkbook wb = new XSSFWorkbook(in);
			//读取了模板内所有sheet内容
			XSSFSheet sheet = wb.getSheetAt(0);
			//如果这行没有了，整个公式都不会有自动计算的效果的
			sheet.setForceFormulaRecalculation(true);
			//在相应的单元格进行赋值		
			int columnIndex=0;//从第1行第1列开始赋值
			CellStyle cellstyle=wb.createCellStyle();
			cellstyle.setAlignment(CellStyle.ALIGN_CENTER);//水平对齐
			cellstyle.setVerticalAlignment(CellStyle.VERTICAL_CENTER);//垂直对齐
			for(List<Object>li : list){
				if(sheet.getRow(rowIndex) == null){
					sheet.createRow(rowIndex);
				}
				Row row=sheet.getRow(rowIndex++);
				for(Object obj: li){	
					
					if(row.getCell(columnIndex) == null){
						row.createCell(columnIndex);
					}
					Cell cell=row.getCell(columnIndex++);
					cell.setCellType(Cell.CELL_TYPE_STRING);
					cell.setCellStyle(cellstyle);
					if(obj == null)
					{
						continue;
					}
					cell.setCellValue(obj.toString());
				}
				columnIndex=0;
			}			
			//修改模板内容导出新模板
			FileOutputStream out = new FileOutputStream(exportFilePath);
			wb.write(out);
			out.close();
		}catch (Exception e) {
			new Exception("EXCEL_2007_EXPORT_ERROR");
		}
	}
	
	/**
	 *(2003 xls后缀 导出)
	 *importFilePath:导出模板路径
	 *list:数据源,position:作用单元格位置
	 *exportFilePath:处理文件的保存路径
	 */
	public static void createXLSDataDownBox(String importFilePath,List<List<String>> list,List<Map> position ,String exportFilePath) throws IOException{
		try {
			//excel模板路径
			File fi=new File(importFilePath);
			POIFSFileSystem fs = new POIFSFileSystem(new FileInputStream(fi));
			//读取excel模板
			HSSFWorkbook wb = new HSSFWorkbook(fs);
			//读取了模板内所有sheet内容
			HSSFSheet sheet = wb.getSheetAt(0);
			int index=0;
			for (List<String> dataSource : list) {
				Map pos=position.get(index);
				 createDropDownListWithHiddenSheet(sheet, Integer.parseInt(pos.get("firstRow").toString()),
						 Integer.parseInt(pos.get("firstCol").toString()) , Integer.parseInt( pos.get("endRow").toString()) ,
						 Integer.parseInt(pos.get("endCol").toString()) , dataSource.toArray(new String[dataSource.size()]),
						 wb,
                         "hidddenSheet");
				
				index++;
			}
			
			//修改模板内容导出新模板
			FileOutputStream out = new FileOutputStream(exportFilePath);
			wb.write(out);
			out.close();
		}catch (Exception e) {
			new Exception("EXCEL_2003_EXPORT_ERROR");
			System.out.println(e.toString());
		}

	}

	
	/**
	 *
	 *(2007 xlsx后缀 导出)
	 *importFilePath:导出模板路径
	 *list:数据源,position:作用单元格位置
	 *exportFilePath:处理文件的保存路径
	 */
	public static void createXLSXDataDownBox(String importFilePath,List<List<String>> list,List <Map> position ,String exportFilePath) throws IOException{
		try {
			//excel模板路径
			File fi=new File(importFilePath);
			InputStream in = new FileInputStream(fi);
			//读取excel模板
			XSSFWorkbook wb = new XSSFWorkbook(in);
			//读取了模板内所有sheet内容
			XSSFSheet sheet = wb.getSheetAt(0);
			int index=0;
			for (List<String> dataSource : list) {
				Map pos=position.get(index);
				 createDropDownListWithHiddenSheet(sheet, Integer.parseInt(pos.get("firstRow").toString()),
						 Integer.parseInt(pos.get("firstCol").toString()) , Integer.parseInt( pos.get("endRow").toString()) ,
						 Integer.parseInt(pos.get("endCol").toString()) , dataSource.toArray(new String[dataSource.size()]),
						 wb,
                         "hidddenSheet");//index：将数据源隐藏到第index+1列
				
				index++;
			}	
			
			//修改模板内容导出新模板
			FileOutputStream out = new FileOutputStream(exportFilePath);
			wb.write(out);
			out.close();
		}catch (Exception e) {
			new Exception("EXCEL_2007_EXPORT_ERROR");
		}
	}

	
	
	/**
	 * 读取导出模板，并将数据保存到目标文件
	 *importFilePath:导出模板路径
	 *list:文件内容
	 *exportFilePath:处理文件的保存路径
	 */
	public static  void readTempleAndSave( String importFilePath,List<List<Object>> list ,String exportFilePath) throws IOException {
		File file=new File(importFilePath);
		String fileName = file.getName();
		String fileType = fileName.substring(fileName.lastIndexOf("."));
		if(excel2003L.equals(fileType)){
			createXLS(  importFilePath, list, exportFilePath); //2003-
		}else if(excel2007U.equals(fileType)){
			createXLSX(importFilePath,list,exportFilePath);  //2007+
		}else{
			new Exception("EXCEL_PARSE_ERROR");
		}
	}
	
	/**
	 * 读取导出模板，并将数据保存到目标文件
	 *importFilePath:导出模板路径
	 *list:文件内容
	 *exportFilePath:处理文件的保存路径
	 */
	public static  void readTempleAndSave( String importFilePath,Map<Integer, List<List<Object>> >list ,String exportFilePath) throws IOException {
		File file=new File(importFilePath);
		String fileName = file.getName();
		String fileType = fileName.substring(fileName.lastIndexOf("."));
		if(excel2003L.equals(fileType)){
			createXLS(  importFilePath, list, exportFilePath); //2003-
		}else if(excel2007U.equals(fileType)){
			createXLSX(importFilePath,list,exportFilePath);  //2007+
		}else{
			new Exception("EXCEL_PARSE_ERROR");
		}
	}
	
	/**
	 * 读取导出模板，并将数据保存到目标文件
	 *importFilePath:导出模板路径
	 *list:文件内容
	 *exportFilePath:处理文件的保存路径
	 */
	public static  void readTempleAndSave(String importFilePath,List<List<Object>> list ,String exportFilePath,int rowIndex) throws IOException {
		File file=new File(importFilePath);
		String fileName = file.getName();
		String fileType = fileName.substring(fileName.lastIndexOf("."));
		if(excel2003L.equals(fileType)){
			createXLS(  importFilePath, list, exportFilePath); //2003-
		}else if(excel2007U.equals(fileType)){
			createXLSX(importFilePath,list,exportFilePath,rowIndex);  //2007+
		}else{
			new Exception("EXCEL_PARSE_ERROR");
		}
	}
	
	/**
	 * 读取导入模板，创建隐藏sheet添加数据源链接到对应的单元格制作下拉框，并将数据保存到目标文件
	 *importFilePath:导入模板路径
	 *list:数据源集合
	 *position:制定下拉框的位置的集合
	 *exportFilePath:处理文件的保存路径
	 */
	public static  void readImpTempleAddDownBox(String importFilePath,List<List<String>> list,List<Map> position ,String exportFilePath) throws IOException {
		
		File file=new File(importFilePath);
		String fileName = file.getName();
		String fileType = fileName.substring(fileName.lastIndexOf("."));
		if(excel2003L.equals(fileType)){
			createXLSDataDownBox(importFilePath, list, position,exportFilePath);  //2003
		}else if(excel2007U.equals(fileType)){
			createXLSXDataDownBox(importFilePath, list, position,exportFilePath);  //2007+
		}else{
			new Exception("EXCEL_PARSE_ERROR");
		}		
	}
	
	/**
	 * 读取导出模板，并将数据保存到目标文件
	 *importFilePath:导出模板路径
	 *list:文件内容
	 *exportFilePath:处理文件的保存路径
	 */
	public static  void readTempleAndSave_Attahment(String importFilePath,List<List<Object>> list ,String exportFilePath) throws IOException {

		createXLSX_Attahment(importFilePath, list, exportFilePath);
	}
	/**
	 *
	 *(2007 xlsx后缀 导出)
	 *importFilePath:导出模板路径
	 *list:文件内容
	 *exportFilePath:处理文件的保存路径
	 */
	public static void createXLSX_Attahment(String importFilePath,List<List<Object>> list ,String exportFilePath) throws IOException{
		try {
			//excel模板路径
			File fi=new File(importFilePath);
			InputStream in = new FileInputStream(fi);
			//读取excel模板
			XSSFWorkbook wb = new XSSFWorkbook(in);
			//读取了模板内所有sheet内容
			XSSFSheet sheet = wb.getSheetAt(0);
			//如果这行没有了，整个公式都不会有自动计算的效果的
			sheet.setForceFormulaRecalculation(true);
			//在相应的单元格进行赋值		
			int rowIndex=2,columnIndex=0;//默认从第二行第一列开始赋值
			CellStyle cellstyle=wb.createCellStyle();
			cellstyle.setAlignment(CellStyle.ALIGN_CENTER);//水平对齐
			cellstyle.setVerticalAlignment(CellStyle.VERTICAL_CENTER);//垂直对齐
			cellstyle.setAlignment(CellStyle.ALIGN_CENTER_SELECTION);
			//cellstyle.setShrinkToFit(true);
			for(List<Object> li : list){
				if(sheet.getRow(rowIndex) == null){
					sheet.createRow(rowIndex);
				}
				Row row=sheet.getRow(rowIndex);
				Short rowHeight=1500;
				row.setHeight(rowHeight);
				for(Object obj: li){					
					if(row.getCell(columnIndex) == null){
						row.createCell(columnIndex);
					}
					if(columnIndex==li.size()-1) {
						if(obj!=null && !obj.toString().isEmpty()) {
							Cell cell=row.getCell(columnIndex++);
							replaceImage(wb, sheet, cell, (InputStream)obj, li.size()-1, rowIndex, 50);
							/*
							 * int pictureIdx = wb.addPicture((InputStream)obj, Workbook.PICTURE_TYPE_PNG);
							 * CreationHelper helper = wb.getCreationHelper(); Drawing drawing =
							 * sheet.createDrawingPatriarch(); ClientAnchor anchor =
							 * helper.createClientAnchor();
							 * 
							 * // 图片插入该行最后一列 anchor.setCol1(li.size()-1); anchor.setRow1(rowIndex); // 插入图片
							 * Picture pict = drawing.createPicture(anchor, pictureIdx); pict.resize();
							 */
						}
					}else {
						Cell cell=row.getCell(columnIndex++);
						cell.setCellType(Cell.CELL_TYPE_STRING);
						cell.setCellStyle(cellstyle);
						cell.setCellValue(obj !=null ? obj.toString():"");
					}
				}
				rowIndex++;
				columnIndex=0;
			}			
			//修改模板内容导出新模板
			FileOutputStream out = new FileOutputStream(exportFilePath);
			wb.write(out);
			wb.close();
			out.close();
		}catch (Exception e) {
			new Exception("EXCEL_2007_EXPORT_ERROR");
		}
	}
	/**
	 * 替换图片
	 * @param book	当前文档操作类
	 * @param sheet 当前sheet
	 * @param cell  当前单元格
	 * @param jdImagePath
	 * @param jdcol 当前列
	 * @param jdrow	当前行
	 * @param width 指定长度
	 * @return
	 * @throws Exception
	 */
	public static Workbook replaceImage(Workbook book, Sheet sheet, Cell cell, InputStream jdImagePath, int jdcol, int jdrow, double width) throws Exception {
    	InputStream jdis;
    	byte[] jdbytes = null;
		try {
			jdis = jdImagePath;//new FileInputStream(jdImagePath);
			jdbytes = IOUtils.toByteArray(jdis);
		} catch (Exception e) {
			e.printStackTrace();
		}
    	CreationHelper helper = book.getCreationHelper();  
    	Drawing drawing  = null;
    	if (sheet instanceof XSSFSheet) {
    		XSSFSheet xSSFSheet = (XSSFSheet)sheet;
    		drawing = xSSFSheet.createDrawingPatriarch();
    	} else if (sheet instanceof HSSFSheet) {
    		HSSFSheet hSSFSheet = (HSSFSheet)sheet;
    		drawing = hSSFSheet.getDrawingPatriarch();
    	}
    	if (drawing == null) {
    		drawing = sheet.createDrawingPatriarch(); 
    	}
    	// 图片插入坐标  
    	if (-1 != jdcol && -1 != jdrow) {
    		int jdpictureIdx = book.addPicture(jdbytes, Workbook.PICTURE_TYPE_JPEG);// 根据需要调整参数，如果是PNG，就改为 Workbook.PICTURE_TYPE_PNG
    		ClientAnchor jdanchor = helper.createClientAnchor();  
	    	jdanchor.setCol1(jdcol);
	    	jdanchor.setRow1(jdrow);
	    /*	// 获取原图片的宽度和高度，单位都是像素
	    	File file=new File("D:\\Resource\\resource\\8\\2.jpg");
	    	BufferedImage sourceImg = ImageIO.read(file);
	    	double imageWidth = sourceImg.getWidth();
	    	double imageHeight = sourceImg.getHeight();
	    	// 获取单元格宽度和高度，单位都是像素
	    	double cellWidth = sheet.getColumnWidthInPixels(cell.getColumnIndex());
	    	double cellHeight = cell.getRow().getHeightInPoints() / 72 * 96;// getHeightInPoints()方法获取的是点（磅），就是excel设置的行高，1英寸有72磅，一般显示屏一英寸是96个像素
	    	// 插入图片，如果原图宽度大于最终要求的图片宽度，就按比例缩小，否则展示原图
	    	Picture pict = drawing.createPicture(jdanchor, jdpictureIdx);
	    	if (imageWidth > width) {
	    		double scaleX = 0.9;//width / cellWidth;// 最终图片大小与单元格宽度的比例
	    		// 最终图片大小与单元格高度的比例
	    		// ( imageHeight / imageWidth ) 是原图高于宽的比值，则 ( width * ( imageHeight / imageWidth ) ) 就是最终图片高的比值，
	    		// 那 ( width * ( imageHeight / imageWidth ) ) / cellHeight 就是所需比例了
		    	double scaleY =0.9;// ( width * ( imageHeight / imageWidth ) ) / cellHeight;
	    		pict.resize(scaleX, scaleY);
	    	} else {
	    		pict.resize();
	    	}*/
	    	Picture pict = drawing.createPicture(jdanchor, jdpictureIdx);
	    	pict.resize(1, 1);//默认比例为0.9
	    	jdImagePath.close();
    	}
    	return book;
    }
	
	/**
     * 隐藏Sheet方式创建下拉框(单元格下拉框数据大于255字节时使用)
     *
     * @param sheet  需要添加下拉框的Sheet
     * @param firstRow 起始行
     * @param firstCol 其实列
     * @param endRow   终止行
     * @param endCol   终止列
     * @param dataArray  下拉框数组
     * @param wbCreat    所在excel的WorkBook，用于创建隐藏Sheet
     * @param hidddenSheetName    隐藏Sheet的名称
     * @return
     */
    public static void createDropDownListWithHiddenSheet(Sheet sheet, int firstRow,
                                                  int firstCol, int endRow,
                                                  int endCol, String[] dataArray,
                                                  Workbook wbCreat,
                                                  String hidddenSheetName) {

    	//判断sheet名称是否存在，存在则重新命名
    	   Sheet hidden=null;
    	   
    	  /* if(wbCreat.getNumberOfSheets() >1){
    		   //判断是否有命名的sheet
    		   boolean hasSameSheet=false;
    		   for(int j=1;j<wbCreat.getNumberOfSheets();j++){
    			   if(wbCreat.getSheetName(j).equals(hidddenSheetName)){
    				   hasSameSheet=true;
    				   hidden=wbCreat.getSheetAt(j);
    				   break;
    			   }
    		   }	  
    		   if(!hasSameSheet){  		
    			   hidden = wbCreat.createSheet(hidddenSheetName);
    		   }
    	   }else{
        	  hidden = wbCreat.createSheet(hidddenSheetName);
          }*/
    	  hidddenSheetName =hidddenSheetName+"_"+wbCreat.getNumberOfSheets();//构造sheet名称
    	   hidden = wbCreat.createSheet(hidddenSheetName);
    	   
     
        
        Cell cell = null;
        for (int i = 0, length = dataArray.length; i < length; i++) {
            String name = dataArray[i];
            Row row = hidden.createRow(i);
            cell = row.createCell(0);
            cell.setCellValue(name);
        }
        Name namedCell=null;
	    namedCell = wbCreat.createName();
	    namedCell.setNameName(hidddenSheetName);
       
        
        namedCell.setRefersToFormula(hidddenSheetName + "!$A$1:$A$" + dataArray.length);
        //sheet设置为隐藏
        wbCreat.setSheetHidden(wbCreat.getSheetIndex(hidden), true);
        //加载数据,将名称为hidden的
        DataValidationConstraint constraint = null;
        // 设置数据有效性加载在哪个单元格上,四个参数分别是：起始行、终止行、起始列、终止列
        CellRangeAddressList addressList = new CellRangeAddressList(firstRow, endRow, firstCol,
                endCol);
        // 创建 DataValidation
        DataValidation validation = null;
        if (sheet instanceof XSSFSheet || sheet instanceof SXSSFSheet) {
            DataValidationHelper dvHelper = sheet.getDataValidationHelper();
            constraint = dvHelper.createFormulaListConstraint(hidddenSheetName);
            validation = dvHelper.createValidation(constraint, addressList);
        } else {
            constraint = DVConstraint.createFormulaListConstraint(hidddenSheetName);
            validation = new HSSFDataValidation(addressList, constraint);
        }
        if (validation instanceof HSSFDataValidation ) {
            validation .setSuppressDropDownArrow(false);
        } else {
            validation .setSuppressDropDownArrow(true);
            validation .setShowErrorBox(true);
        }
        sheet.addValidationData(validation);
    }
    
    
	/**
	 *
	 *importFilePath:导出模板路径
	 *list:数据源,position:作用单元格位置
	 *exportFilePath:处理文件的保存路径
	 */
	public static void createXLSXDataAddData(	String fileType,String importFilePath, Map<Integer,  List<List<Object> >> dataSourceMap,	String exportFilePath) throws IOException{
		try {
				
			//excel模板路径
			File fi=new File(importFilePath);
			Sheet sheet=null;
			Workbook wb=null;
			if(excel2003L.equals(fileType)){
				POIFSFileSystem fs = new POIFSFileSystem(new FileInputStream(fi));
 				 wb = new HSSFWorkbook(fs);				 
			}else if(excel2007U.equals(fileType)){
  				wb = new XSSFWorkbook(new FileInputStream(fi));
			}else{
				new Exception("EXCEL_PARSE_ERROR");
			}		
			
			for(Integer sheetIndex : dataSourceMap.keySet()) {

				//读取了模板内所有sheet内容
				sheet = wb.getSheetAt(sheetIndex);

				dataSourceMap.get(sheetIndex);

				//在相应的单元格进行赋值		
				int rowIndex=2,columnIndex=0;//默认从第二行第一列开始赋值
				CellStyle cellstyle=wb.createCellStyle();
				cellstyle.setAlignment(CellStyle.ALIGN_LEFT);//左对齐
				cellstyle.setVerticalAlignment(CellStyle.VERTICAL_CENTER);//垂直对齐

				for(List<Object>li :  dataSourceMap.get(sheetIndex)) {
					if(sheet.getRow(rowIndex) == null){
						sheet.createRow(rowIndex);
					}
					Row row=sheet.getRow(rowIndex++);
					row.setHeight((short)(30*20));
					for (int i = 0; i < li.size(); i++) {

						Object obj=li.get(i);
						if(row.getCell(columnIndex) == null){
							row.createCell(columnIndex);
						}
						Cell cell=row.getCell(columnIndex++);

						cell.setCellStyle(cellstyle);
						if(obj == null)
						{
							continue;
						}
						if(InputStream.class.isAssignableFrom(obj.getClass())) {
							replaceImage(wb, sheet, cell, (InputStream)obj, columnIndex-1, rowIndex-1, 50);
						}else {
							cell.setCellType(Cell.CELL_TYPE_STRING);
							cell.setCellValue(obj.toString());
						}
					}
					columnIndex=0;

				}	

			}
			
			File destFile = new File(exportFilePath);
			if(destFile.getParentFile()!= null && !destFile.getParentFile().exists()) {
				destFile.getParentFile().mkdirs();
			}
			
			
			//修改模板内容导出新模板
			FileOutputStream out = new FileOutputStream(destFile);
			wb.write(out);
			out.close();
		}catch (Exception e) {
			new Exception("EXCEL_XPORT_ERROR");
		}
	}
    
	/**
	 * 读取导入模板，同时将数据写入到指定位置的sheet页中，并将数据保存到目标文件
	 *importFilePath:导入模板路径
	 *dataSourceMap:数据源集合
 	 *exportFilePath:处理文件的保存路径
	 * @throws IOException 
	 */

	public static void readImpTempleAddData(String importFilePath, Map<Integer, List<List<Object>>> dataSourceMap,	String exportFilePath) throws IOException {			
			File file=new File(importFilePath);
			String fileName = file.getName();
			String fileType = fileName.substring(fileName.lastIndexOf("."));
			createXLSXDataAddData(fileType , importFilePath, dataSourceMap, exportFilePath);
	 
	}

   
}
