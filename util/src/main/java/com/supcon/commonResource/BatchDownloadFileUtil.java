package com.supcon.commonResource;

import java.io.BufferedOutputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
 import java.util.List;
import java.util.UUID;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

 import org.slf4j.LoggerFactory;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
 
//批量下载文件工具类
public class BatchDownloadFileUtil {
	     
     // 将多个文件放到文件夹并压缩在浏览器下载
     public static void zipBatchFile( HttpServletResponse response,JSONArray  fileArr,String zipFileName){
 
         BufferedOutputStream bos = null ;
         FileInputStream in = null;
         ZipOutputStream out = null;
         try {
             bos = new BufferedOutputStream(response.getOutputStream());

             response.reset();
             response.setContentType("application/x-msdownload");
             response.setCharacterEncoding("utf-8");
             response.setHeader("Content-disposition", "attachment;filename=" + new String(zipFileName.getBytes("UTF-8"),"ISO-8859-1") + ".zip");

             out = new ZipOutputStream(bos);
             for(int  i =0 ; i< fileArr.size() ;i++) {
            	 JSONObject obj = fileArr.getJSONObject(i);
                 File  file = new File(obj.getString("path"));
                 if(!file.exists()){
                      continue;
                 }
                 ZipEntry zEntry = new ZipEntry(obj.getString("name"));
                 out.putNextEntry(zEntry);
                 in = new FileInputStream(file);
                 byte[] buffer = new byte[1024];
                 int read = 0;
                 while((read = in.read(buffer)) != -1){
                     out.write(buffer, 0, read);
                 }
             }
             out.close();
             bos.close();
          } catch (Exception e){
        	  e.printStackTrace();
        	  LoggerFactory.getLogger(BatchDownloadFileUtil.class).info("zipBatchFile err,"+e.getMessage()+"" + CommonHelper.getNew().toGMTString());

          }
     }
	
	
}
