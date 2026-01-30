package com.supcon.commonResource;

import freemarker.template.Configuration;
import freemarker.template.Template;
import freemarker.template.TemplateException;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.net.URI;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.FileSystem;
import java.nio.file.FileSystems;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.StandardCopyOption;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipException;
import java.util.zip.ZipFile;
import java.util.zip.ZipOutputStream;

/**
 * 
 * 导出word文件
 * */
public class ExportWordUtil {  

	private static Configuration configuration = null;  


	@SuppressWarnings("deprecation")
	public static Configuration getConfiguration(){
		if(configuration == null){
			configuration = new Configuration();  
		}
		return configuration;
	}

	public ExportWordUtil() {  
	}  
	/**
	 * Map<String,Object> dataMap:映射到ftl模板文件的键值对集合
	 * String templateFileDes：模板文件的目录
	 * String xmlName：xml模板文件路径
	 * String docxName：docx模板文件路径
	 * String tempPath：临时文件目录+文件名
	 * String fileNamePath:导出文件
	 * boolean needReplaceDocx：是否替换docx文件中的document.xml
	 * @throws IOException 
	 * @throws ZipException 
	 * */
	public static void createDoc(Map<String,Object> dataMap,String templateFileDes,String xmlName,String docxName,String tempPath,String fileNamePath,boolean needReplaceDocx) throws ZipException, IOException {  


		File sourceTemplateFile=new File(templateFileDes);
		if(!sourceTemplateFile.exists()){
			return;
		}
		try {
			getConfiguration().setDefaultEncoding("utf-8");  
			//设置模本装置方法和路径,FreeMarker支持多种模板装载方法。可以重servlet，classpath，数据库装载，  
			getConfiguration().setDirectoryForTemplateLoading(sourceTemplateFile);
			getConfiguration().setClassicCompatible(true);//解決空值异常的报错的问题
		} catch (IOException e2) {
			// TODO Auto-generated catch block
			e2.printStackTrace();
			return;
		}
		Template t=null;  
		try {  
			//test.ftl为要装载的模板  
			t = configuration.getTemplate(xmlName);  
		} catch (IOException e) {  
			e.printStackTrace();  
			return;
		}  
		//输出文档路径及名称  
		File outFile = new File(tempPath);
		if(!outFile.getParentFile().exists()){
			outFile.getParentFile().mkdirs();
		}
		
		Writer out = null;  
		FileOutputStream fos=null;  
		try {  
			fos = new FileOutputStream(outFile);  
			OutputStreamWriter oWriter = new OutputStreamWriter(fos,"UTF-8");  
			//这个地方对流的编码不可或缺，使用main（）单独调用时，应该可以，但是如果是web请求导出时导出后word文档就会打不开，并且报XML文件错误。主要是编码格式不正确，无法解析。
			out = new BufferedWriter(oWriter);   

			t.process(dataMap, out);  
			out.close();  
			fos.close();  
			
			if(needReplaceDocx ){
				outDocx(new File(tempPath),new File(templateFileDes+File.separator+docxName),fileNamePath);
			}

		} catch (TemplateException e) {  
			e.printStackTrace();  
		} catch (IOException e) {  
			e.printStackTrace();  
		}
	}

	/**
	 * 功能：将docx模板中的document.xml替换为生成的xml文件，再新建一个新的docx文件
	 * @param documentFile  动态生成数据的docunment.xml文件
	 * @param docxFile docx的模板文件
	 * @param toFilePath 需要导出的文件路径+文件名
	 * @throws ZipException
	 * @throws IOException
	 */
	public  static void outDocx(File documentFile,File docxFile,String toFilePath) throws ZipException, IOException {


		if(!documentFile.exists()){
			return;
		}

		try {

			if(!docxFile.exists()){
				return;
			}

			ZipFile zipFile = new ZipFile(docxFile); 

			Enumeration<? extends ZipEntry> zipEntrys = zipFile.entries();
			ZipOutputStream zipout = new ZipOutputStream(new FileOutputStream(toFilePath));
			int len=-1;
			byte[] buffer=new byte[1024];
			while(zipEntrys.hasMoreElements()) {
				ZipEntry next = zipEntrys.nextElement();
				InputStream is = zipFile.getInputStream(next);
				//把输入流的文件传到输出流中 如果是word/document.xml由我们输入
				zipout.putNextEntry(new ZipEntry(next.toString()));
				if("word/document.xml".equals(next.toString())){
					//InputStream in = new FileInputStream(new File(XmlToDocx.class.getClassLoader().getResource("").toURI().getPath()+"template/test.xml"));
					InputStream in = new FileInputStream(documentFile);
					while((len = in.read(buffer))!=-1){
						zipout.write(buffer,0,len);
					}
					in.close();
				}else {
					while((len = is.read(buffer))!=-1){
						zipout.write(buffer,0,len);
					}
					is.close();
				} 
			} 
			zipFile.close();
			zipout.close(); 
		} catch (FileNotFoundException e) {
			e.printStackTrace();
		}
	}
	public static void createDoc(Map<String,Object> dataMap,String templateFileDes,String xmlName,String docxName,String tempPath,String fileNamePath,Map<String,String> paths) throws ZipException, IOException {  


		File sourceTemplateFile=new File(templateFileDes);
		if(!sourceTemplateFile.exists()){
			return;
		}
		try {
			getConfiguration().setDefaultEncoding("utf-8");  
			//设置模本装置方法和路径,FreeMarker支持多种模板装载方法。可以重servlet，classpath，数据库装载，  
			getConfiguration().setDirectoryForTemplateLoading(sourceTemplateFile);
			getConfiguration().setClassicCompatible(true);//解決空值异常的报错的问题
		} catch (IOException e2) {
			// TODO Auto-generated catch block
			e2.printStackTrace();
			return;
		}
		Template t=null;  
		try {  
			//test.ftl为要装载的模板  
			t = configuration.getTemplate(xmlName);  
		} catch (IOException e) {  
			e.printStackTrace();  
			return;
		}  
		//输出文档路径及名称  
		File outFile = new File(tempPath);
		if(!outFile.getParentFile().exists()){
			outFile.getParentFile().mkdirs();
		}
		
		Writer out = null;  
		FileOutputStream fos=null;  
		try {  
			fos = new FileOutputStream(outFile);  
			OutputStreamWriter oWriter = new OutputStreamWriter(fos,"UTF-8");  
			//这个地方对流的编码不可或缺，使用main（）单独调用时，应该可以，但是如果是web请求导出时导出后word文档就会打不开，并且包XML文件错误。主要是编码格式不正确，无法解析。  
			//out = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(outFile)));  
			out = new BufferedWriter(oWriter);   

			t.process(dataMap, out);  
			out.close();  
			fos.close();  
			
			outFileToDocx(new File(tempPath),new File(templateFileDes+File.separator+docxName),fileNamePath,paths);

		} catch (TemplateException e) {  
			e.printStackTrace();  
		} catch (IOException e) {  
			e.printStackTrace();  
		}
	}
	public  static void outFileToDocx(File documentFile,File docxFile,String toFilePath,Map<String,String> filePaths) throws ZipException, IOException {

		if(!documentFile.exists()){
			return;
		}

		try {

			if(!docxFile.exists()){
				return;
			}

			ZipFile zipFile = new ZipFile(docxFile); 

			Enumeration<? extends ZipEntry> zipEntrys = zipFile.entries();
			ZipOutputStream zipout = new ZipOutputStream(new FileOutputStream(toFilePath));
			int len=-1;
			byte[] buffer=new byte[1024];
			//复制文件
			while(zipEntrys.hasMoreElements()) {
				ZipEntry next = zipEntrys.nextElement();
				InputStream is = zipFile.getInputStream(next);
				//把输入流的文件传到输出流中 如果是word/document.xml由我们输入
				zipout.putNextEntry(new ZipEntry(next.toString()));
				if("word/document.xml".equals(next.toString())){
					//InputStream in = new FileInputStream(new File(XmlToDocx.class.getClassLoader().getResource("").toURI().getPath()+"template/test.xml"));
					InputStream in = new FileInputStream(documentFile);
					while((len = in.read(buffer))!=-1){
						zipout.write(buffer,0,len);
					}
					in.close();
				}else {
					while((len = is.read(buffer))!=-1){
						zipout.write(buffer,0,len);
					}
					is.close();
				} 
			} 
			zipFile.close();
			zipout.close(); 
			if(filePaths.size()>0) {
				for (String path : filePaths.keySet()) {
	
					addFile(toFilePath, path,filePaths.get(path));
				}
			}
		} catch (FileNotFoundException e) {
			e.printStackTrace();
		}
	}
	/**
	 * 在zip文件中添加新文件, 如果已经存在则不会有效果
	 *
	 * @param zipFilePathStr    zip文件存储路径
	 * @param appendFilePathStr 待添加文件路径
	 */
	public static void addFile(String zipFilePathStr, String appendFilePathStr ,String rePlaceName) throws IOException {
		Path zipPath = Paths.get(zipFilePathStr);
		Path appendFilePath = Paths.get(appendFilePathStr);
		URI uri = URI.create("jar:file:" + zipPath.toUri().getPath());

		try (FileSystem zipFileSystem = FileSystems.newFileSystem(uri, new HashMap<>())) {
			Path root = zipFileSystem.getPath("/");
			Path dest = zipFileSystem.getPath(root.toString(), "word//media//"+rePlaceName+".png");
			if (!Files.isDirectory(appendFilePath)) {
				Files.copy(appendFilePath, dest, StandardCopyOption.COPY_ATTRIBUTES);
			} else {
				Files.walkFileTree(appendFilePath, new SimpleFileVisitor<Path>() {
					private String dirRoot = null;

					@Override
					public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) throws IOException {
						final Path dest;
						if (dirRoot != null) {
							dest = zipFileSystem.getPath(root.toString(), dirRoot, File.separator, subAfter(file.toString(), dirRoot, false));
						} else {
							dest = zipFileSystem.getPath(root.toString(), file.toString());
						}
						Files.copy(file, dest, StandardCopyOption.COPY_ATTRIBUTES);
						return FileVisitResult.CONTINUE;
					}

					@Override
					public FileVisitResult preVisitDirectory(Path dir, BasicFileAttributes attrs) throws IOException {
						final Path dirToCreate;
						if (dirRoot == null) {
							dirToCreate = zipFileSystem.getPath(root.toString(), dir.getFileName().toString());
							dirRoot = dir.getFileName().toString();
						} else {
							dirToCreate = zipFileSystem.getPath(root.toString(), dirRoot, File.separator, subAfter(dir.toString(), dirRoot, false));
						}
						if (Files.notExists(dirToCreate)) {
							Files.createDirectories(dirToCreate);
						}
						return FileVisitResult.CONTINUE;
					}
				});
			}
		} catch (FileAlreadyExistsException ignored) {
			// 文件已存在, 跳过
		}
	}
	public static String subAfter(CharSequence string, CharSequence separator, boolean isLastSeparator) {
		if(string ==null) {
			return "";
		}
		if (separator == null) {
			return "";
		}
		final String str = string.toString();
		final String sep = separator.toString();
		final int pos = isLastSeparator ? str.lastIndexOf(sep) : str.indexOf(sep);
		if (-1 == pos || (string.length() - 1) == pos) {
			return "";
		}
		return str.substring(pos + separator.length());
	}
}