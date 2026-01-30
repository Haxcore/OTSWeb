package com.supcon.commonResource.Dao.Impl;

import java.io.*;
import java.util.ArrayList;

import javax.servlet.http.HttpServletRequest;

import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import com.supcon.commonResource.Dao.DistributionBase;
import com.supcon.commonResource.Entity.MultipartFileParam;

@Component
@Profile("FTP")
public class DistributionFTP implements DistributionBase{

	public   void init()
	{
		
	}
	public String upload(File file,String path)
	{
		return "";
	}
	public String getPreViewUrl(HttpServletRequest request, String id)
	{
		return "";
	}
	@Override
	public void mergeTempFile(HttpServletRequest request,String path)
	{
		 
	}
	/**
	 * @return 返回一个用于下载的标识
	 */
	@Override
	public String upload(MultipartFile file) {
		
		return null;
	}
	@Override
	public void deleteFile(String filePath)
	{
		
	}
	@Override
	public File download(String id){
		
		return null;
	}
	@Override
	public String upload(MultipartFile file, String url) {
		// TODO Auto-generated method stub
		return null;
	}
	@Override
	public String fileUrl(String id)
	{
		return null;
	}
	@Override
	public void wordToPdf(String filePath, String string)
	{
		
	}
	@Override
	public void upZip(String filePath, String string)
	{
		
	}
	@Override
	public void getAllFileForScorm(String  filePath, ArrayList<String> fileList,String scormType)
	{
		
	}
	@Override
	public OutputStream getFileOutputStream(String filePath) throws IOException {
		// TODO Auto-generated method stub
		return null;
	}
	@Override
	public InputStream getFileInputStream(String path) throws IOException {
		// TODO Auto-generated method stub
		return null;
	}
	@Override
	public String upload(byte[] bytes, String path) throws IOException {
		// TODO Auto-generated method stub
		return null;
	}
	@Override
	public String getAbsolutePath(String path) {
		// TODO Auto-generated method stub
		return null;
	}
	@Override
	public String uploadFileRandomAccessFile(MultipartFileParam param) throws IOException {
		// TODO Auto-generated method stub
		return null;
	}
	@Override
	public File copyTmepFile(File toBeRenamed,   String path) throws IOException {
		// TODO Auto-generated method stub
		return null;
	}
	@Override
	public boolean uploadFile(String path) {
		// TODO Auto-generated method stub
		return false;
	}
	@Override
	public String upload(byte[] bytes, String path, String pattern) throws IOException {
		// TODO Auto-generated method stub
		return null;
	}
	@Override
	public String copyFile(String source, String dest) throws IOException {
		// TODO Auto-generated method stub
		return null;
	}
	@Override
	public String uploadbyte2File(byte[] bytes, String path, String name) {
		// TODO Auto-generated method stub
		return "";
	}
	@Override
	public String addWaterMarkPDFFile(String sourcePath, String destPath, String desc) {
		// TODO Auto-generated method stub
		return null;
	}
	
	@Override
	public String addVideoWatermarkFile(String sourcePath, String destPath, String desc) {
		// TODO Auto-generated method stub
		return null;
	}
	
	@Override
	public String addImgWatermarkFile(String sourcePath, String destPath, String desc) {
		// TODO Auto-generated method stub
		return null;
	}
	
	@Override
	public String compressImg(String sourcePath, String destPath) {
		// TODO Auto-generated method stub
		return null;
	}
}
