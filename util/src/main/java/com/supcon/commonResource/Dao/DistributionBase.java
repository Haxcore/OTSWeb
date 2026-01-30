package com.supcon.commonResource.Dao;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.ArrayList;

import javax.servlet.http.HttpServletRequest;

import org.apache.http.HttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import com.supcon.commonResource.Entity.MultipartFileParam;
 

/**
 * 	自定义IO类
 *
 */
@Component
public interface DistributionBase {

	 
	public boolean uploadFile(String path);
	 
	
	/**
	 * @return 返回一个用于下载的标识
	 */
	public String upload(MultipartFile file);
	public String upload(File file,String path);
	 
	public String upload(MultipartFile file,String path) throws IllegalStateException, IOException;
	public String upload(byte[] bytes, String path) throws IOException;
	public String upload(byte[] bytes, String path ,String pattern) throws IOException;
	public File download(String path);
	public String fileUrl(String path);
	public void wordToPdf(String filePath, String pdfFilePath);
	public void upZip(String filePath, String string);
	public void getAllFileForScorm(String filePath, ArrayList<String> fileList, String scormType);
	public void deleteFile(String filePath);
	public OutputStream getFileOutputStream(String filePath) throws IOException ;
	public InputStream getFileInputStream(String path) throws IOException;
	public String getAbsolutePath(String path);
	public String uploadFileRandomAccessFile(MultipartFileParam param) throws IOException ;
	public File copyTmepFile(File toBeRenamed,  String path) throws IOException;
	public String getPreViewUrl(HttpServletRequest request, String id);
	public void mergeTempFile(HttpServletRequest request,String path) throws IOException;
	public String  copyFile(String source,String dest) throws IOException;

	public String uploadbyte2File(byte[] bytes, String path,String name);
	public String addWaterMarkPDFFile(String sourcePath,String destPath,String desc);
	public String addVideoWatermarkFile(String sourcePath, String destPath, String desc);
	public String addImgWatermarkFile(String filePath, String destPath, String desc);
	public String compressImg(String filePath, String destPath);
 
}
