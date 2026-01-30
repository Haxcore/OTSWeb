package com.supcon.commonResource.util;
//DistributionBase管理类

import java.io.File;
import java.io.IOException;
import java.io.InputStream;

import javax.servlet.http.HttpServletRequest;

import org.apache.http.HttpRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import com.supcon.commonResource.Dao.DistributionBase;
@Component
public class DistributionBaseMgr {

	public static DistributionBase distributionBase;//直接使用注解会报错
	
	@Autowired
	private DistributionBaseMgr(DistributionBase distributionBase){
		this.distributionBase = distributionBase;
	}

	public static String upload(MultipartFile file){
		return distributionBase.upload(file);
	}
	public static File download(String id){
		return distributionBase.download(id);
	}
	public static String getPreViewUrl(HttpServletRequest request, String id)
	{
		return distributionBase.getPreViewUrl(request ,id);
	}
	public static String upload(MultipartFile file,String path) throws IllegalStateException, IOException{
		return distributionBase.upload(file, path);
	}
	
	public static String upload(byte[] bytes,String path) throws IOException{
		return distributionBase.upload(bytes, path);
	}
	public static String uploadbyte2File(byte[] bytes,String path,String name) throws IOException{
		return distributionBase.uploadbyte2File(bytes, path,name);
	}
	public static String upload(File file,String path) throws IOException{
		return distributionBase.upload(file, path);
	}
	
	public static InputStream getFileInputStream(String filePath) throws IOException{
		return distributionBase.getFileInputStream(filePath);
	}
	
	public static String getAbsolutePath(String filePath) throws IOException{
		return distributionBase.getAbsolutePath(filePath);
	}
	

	public static void deleteFile(String filePath)
	{
		  distributionBase.deleteFile(filePath);
	}
	
	public static String copyFile(String filePath,String destPath) throws IOException{
		return distributionBase.copyFile(filePath,destPath);
	}
	
	public static void wordToPdf(String filePath,String destPath) {
		 distributionBase.wordToPdf(filePath,destPath);
	}
	
	public static void addWaterMarkPDFFile(String filePath,String destPath,String desc) {
		 distributionBase.addWaterMarkPDFFile(filePath,destPath,desc);
	}
	
	public static void addVideoWatermarkFile(String filePath, String destPath, String desc) {
		distributionBase.addVideoWatermarkFile(filePath, destPath, desc);
	}
	
	public static void addImgWatermarkFile(String filePath, String destPath, String desc) {
		distributionBase.addImgWatermarkFile(filePath, destPath, desc);
	}
	
	public static void compressImg(String filePath, String destPath) {
		distributionBase.compressImg(filePath, destPath);
	}
	
}
