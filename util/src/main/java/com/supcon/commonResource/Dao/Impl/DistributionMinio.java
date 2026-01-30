package com.supcon.commonResource.Dao.Impl;

import com.supcon.commonResource.Entity.MultipartFileParam;
import com.supcon.commonResource.GlobalInfo;
import io.minio.BucketExistsArgs;
import io.minio.ComposeObjectArgs;
import io.minio.ComposeSource;
import io.minio.DownloadObjectArgs;
import io.minio.ListObjectsArgs;
import io.minio.MakeBucketArgs;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import io.minio.RemoveObjectArgs;
import io.minio.Result;
import io.minio.errors.ErrorResponseException;
import io.minio.errors.InsufficientDataException;
import io.minio.errors.InternalException;
import io.minio.errors.InvalidBucketNameException;
import io.minio.errors.InvalidResponseException;
import io.minio.errors.RegionConflictException;
import io.minio.errors.ServerException;
import io.minio.errors.XmlParserException;
import io.minio.messages.Item;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
@Component
@Profile("minio")
public class DistributionMinio  extends DistributionLocal{

	 
	public DistributionMinio()
	{
		setMinioClient(null);
		minioServerIP = "";
		minioAdmin="";
		minioPassword="";
		minioOTSBucket = "otsweb";
		
	} 
    private String minioOTSBucket;
	private MinioClient minioClient;
 
	private String minioServerIP;
	private String minioAdmin;
	private String minioPassword;
	
	@Override
	
	public String uploadFileRandomAccessFile(MultipartFileParam param) throws IOException {
        String fileName = param.getFlag();
        String tempDirPath = GlobalInfo.getUploadPath()+"/temp/";
        String tempFileName = fileName + "_tmp_" + param.getIndex();
        File tmpDir = new File(tempDirPath);
        File tmpFile = new File(tempDirPath, tempFileName);
        if (!tmpDir.exists()) {
            tmpDir.mkdirs();
        }

        
        FileOutputStream  out =  new FileOutputStream(tmpFile);
        
        
        
        //写入该分片数据
        out.write(param.getFile().getBytes());
        // 释放
        out.close();
        
        
        this.uploadFile(tempDirPath +tempFileName);
        
        
        String strPath = tmpFile.getPath();
         tmpFile.delete();
        return strPath;
    }
	
	public void init()
	{

		if(minioServerIP.isEmpty() || minioPassword.isEmpty()||minioAdmin.isEmpty())
		{
			return;
		}
		setMinioClient(MinioClient.builder().endpoint(minioServerIP).credentials(minioAdmin, minioPassword).build());
		 
		 
			try {
				if(!this.getMinioClient().bucketExists(BucketExistsArgs.builder().bucket( "otsweb").build()))
				{
					this.getMinioClient().makeBucket( MakeBucketArgs.builder().bucket("otsweb").build());
				}
			} catch (InvalidKeyException | ErrorResponseException | IllegalArgumentException | InsufficientDataException
					| InternalException | InvalidBucketNameException | InvalidResponseException
					| NoSuchAlgorithmException | ServerException | XmlParserException | RegionConflictException
					| IOException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
		 
		
	}
	@Value("${minioServerIP}")
	public   void setMinioServerIP(String param)  {
		 
		this.minioServerIP = param;
		init();
	}
	
	 
	public String getFileContentType(String strFile)
	{
		if(strFile.lastIndexOf(".") < 0)
		{
			return null;
		}
		String strlast =strFile.substring(strFile.lastIndexOf(".")); 
		if(strlast.equals(".png"))
		{
			return "image/png";
		}
		if(strlast.equals(".jfjf")||
				strlast.equals(".jpe")||strlast.equals(".jpeg")||strlast.equals(".jpg"))
		{
			return "image/jpeg";
		}
		if(strlast.equals(".mp3") )
		{
			return "audio/mp3";
		}
		if(strlast.equals(".pdf") )
		{
			return "application/pdf";
		}
		if(strlast.equals(".avi") )
		{
			return "video/avi";
		}
		if(strlast.equals(".avi") )
		{
			return "video/avi";
		}
		if(strlast.equals(".mp4")|| strlast.equals(".mov"))
		{
			return "video/mpeg4";
		}
		
		return null;
		
	}
	 
	 
	
	 
	@Override
	public void deleteFile(String filePath) {
		// TODO Auto-generated method stub
		
		super.deleteFile(filePath);
		
		 
			deleteMinioFile(filePath);
		 
	}

	private void deleteMinioFile(String filePath) {
		try {
			this.minioClient.removeObject(
			         RemoveObjectArgs.builder().bucket(minioOTSBucket).object(filePath) 
			                 
			                 .build());
		} catch (InvalidKeyException | ErrorResponseException | IllegalArgumentException | InsufficientDataException
				| InternalException | InvalidBucketNameException | InvalidResponseException
				| NoSuchAlgorithmException | ServerException | XmlParserException | IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}

	 
	 
 

	public MinioClient getMinioClient() {
		return minioClient;
	}


	public void setMinioClient(MinioClient minioClient) {
		this.minioClient = minioClient;
	}


	@Override
	public void wordToPdf(String filePath, String pdfFilePath) {
		
		if(downloadFile(filePath))
		{
		
			super.wordToPdf(filePath, pdfFilePath);
			
			this.uploadFile(pdfFilePath);
		}
		
			
 
	}

	@Override
	public void upZip(String srcfilePath, String decfilePath)
	{
		if(this.downloadFile(srcfilePath))
		{
			 super.upZip(srcfilePath, decfilePath);
		}
		 
	
	}
	
	
	@Override
	public String fileUrl(String id)
	{
		//this.downloadFile(id);
		
		return   GlobalInfo.getResourceUrl()+id; 
	}
	
	
	@Override
	public OutputStream getFileOutputStream(String path) throws IOException {
		String filePath =  GlobalInfo.getUploadPath() + path.substring(0,path.lastIndexOf("/"));
		File fileDirectory = new File(filePath);
		
		if (!fileDirectory.exists()) {
			 
				fileDirectory.mkdirs();
		}
		
		if(this.downloadFile(path))
		{
			return super.getFileOutputStream(path);
		}
		return null;
	}
	
	@Override
	public InputStream getFileInputStream(String path) throws IOException {
		int lastIndex=path.lastIndexOf("/")!=-1?path.lastIndexOf("/"):path.lastIndexOf("\\");
		
		String filePath =  GlobalInfo.getUploadPath() + path.substring(0,lastIndex);
		
		File fileDirectory = new File(filePath);
		
		if (!fileDirectory.exists()) {

			fileDirectory.mkdirs();
		}
		if(this.downloadFile(path))
		{
			return super.getFileInputStream(path);
		}
		return null;
	}
	@Override
	public String upload(byte[] bytes,String path) throws IOException {
		String strPath = super.upload(bytes, path);
		
		if(strPath != null)
		{
			if(this.uploadFile(strPath))
			{
				return strPath;
			}
		}
		return null;
	}
	
	@Override
	public String upload(byte[] bytes, String path, String pattern) throws IOException {
		String strPath = super.upload(bytes, path,pattern);

		if(strPath != null)
		{
			if(this.uploadFile(strPath))
			{
				return strPath;
			}
		}
		return null;
	}
	
	
	@Override
	public String getAbsolutePath(String path) {
		
		if(this.downloadFile(path)) {
	
			return super.getAbsolutePath(path);
		}
		
		
		return "";
	}
	@Override
	public String getPreViewUrl(HttpServletRequest request, String id)
	{
		if(this.downloadFile( id)) {
			
			return super.getPreViewUrl(request,id);
		}
		return "";
	}
	
	public String upload(File file,String path)
	{
		if(  this.uploadFile(path) )
		{
			return path;
		}
		 
		return "";
	}
	
	@Override
	public String upload(MultipartFile stream, String path) throws IllegalStateException, IOException 
	{
	String strfile =	super.upload(stream, path);
	
	if(this.uploadFile(strfile))
	{
		return strfile;
	}
	return "";
		
	}
	
		
	public String getMinioServerIP() {
		return minioServerIP;
	}
	@Override
	public File download(String id){
		if(this.downloadFile(id))
		{
			return super.download(id);
		}
		return null;
	}
	public boolean downloadFile(String path) {
		// TODO Auto-generated method stub
		 
			if(path==null||path.isEmpty()) {
				return true;
			}
		
			String strPath = "";
			
			path = path.replace("\\", "/");
			
			if(path.indexOf("//") == 0)
			{
				strPath = GlobalInfo.getUploadPath() + "//" + path ;
			}
			else
			{
				strPath = GlobalInfo.getUploadPath() +   path ;
			}
			
			int lastIndex=path.lastIndexOf("/")!=-1?path.lastIndexOf("/"):path.lastIndexOf("\\");
			
			String filePath =  GlobalInfo.getUploadPath() +  path.substring(0, lastIndex);
			
			File fileDirectory = new File(filePath);
			
			if (!fileDirectory.exists()) { 
					fileDirectory.mkdirs(); 
			}
			
			
			 File file = new File(strPath);
			 if(file.exists())
			 {
				 return true;
			 }
			try {
				this.minioClient.downloadObject(
				        DownloadObjectArgs.builder()
				        .bucket(minioOTSBucket)
				        .object(path)
				        .filename(strPath)
				        .build());
			} catch (InvalidKeyException | ErrorResponseException | IllegalArgumentException | InsufficientDataException
					| InternalException | InvalidBucketNameException | InvalidResponseException
					| NoSuchAlgorithmException | ServerException | XmlParserException | IOException e) {
				// TODO Auto-generated catch block
			//	e.printStackTrace();
				return false;
			}
			 
			 
			 
			 return true;
			 
		 
		
		
	 
	}

    
    public   List<String> listObjectNames(String bucketName,String prefix,Boolean sort){
        ListObjectsArgs listObjectsArgs;
        if(null == prefix){
            listObjectsArgs = ListObjectsArgs.builder()
                    .bucket(bucketName)
                    .recursive(true)
                    .build();
        }else {
            listObjectsArgs = ListObjectsArgs.builder()
                    .bucket(bucketName)
                    .prefix(prefix)
                    .recursive(true)
                    .build();
        }
        Iterable<Result<Item>> chunks = minioClient.listObjects(listObjectsArgs);
        List<String> chunkPaths = new ArrayList<>();
        for (Result<Item> item : chunks){
             
				try {
					chunkPaths.add(item.get().objectName());
				} catch (InvalidKeyException | ErrorResponseException | IllegalArgumentException
						| InsufficientDataException | InternalException | InvalidBucketNameException
						| InvalidResponseException | NoSuchAlgorithmException | ServerException | XmlParserException
						| IOException e) {
					// TODO Auto-generated catch block
					e.printStackTrace();
				}
			 
        }
        if (sort){
        	chunkPaths.sort(new Comparator<String>() {
				@Override
				public int compare(String o1, String o2) {
					 String [] t1 =	o1.split("_tmp_");
	        		 String [] t2 =	o2.split("_tmp_");
	        			
	        		 return Integer.valueOf( t1[1]).compareTo(Integer.valueOf( t2[1]));	
	        		 }
        	}
				);
        	return chunkPaths;
        
            
        }
        return chunkPaths;
    }

    
	@Override
	public void mergeTempFile(HttpServletRequest request,String path)
	{
		List<String>  fileList = listObjectNames(this.minioOTSBucket,  "/temp/"+ request.getParameter("flag")+"_tmp_"  ,true);
		
		 List<ComposeSource> sourceObjectList = new ArrayList<>();
		  
		  for(String iter : fileList)
		  {
			 
			  
			  String tempPath = iter;
			  
			  io.minio.PutObjectArgs.Builder iterTemp =  PutObjectArgs.builder().bucket(this.minioOTSBucket).object(tempPath);    	 
		    	 String itercontentType = this.getFileContentType(path);
		    	 if(itercontentType != null)
		    	 {
		    		 iterTemp.contentType(itercontentType);
		    	 }
		    	  
			  sourceObjectList.add( ComposeSource.builder().bucket(this.minioOTSBucket).object(tempPath).build() );
			  
		  }
		  
		  try {
			this.minioClient.composeObject(ComposeObjectArgs.builder().bucket(this.minioOTSBucket).object(path)
					.sources(sourceObjectList).build() );
			
			  for(String iter : fileList)
			  {
				  this.deleteMinioFile(iter);
			  }
			
		} catch (InvalidKeyException | ErrorResponseException | IllegalArgumentException | InsufficientDataException
				| InternalException | InvalidBucketNameException | InvalidResponseException | NoSuchAlgorithmException
				| ServerException | XmlParserException | IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		  
		   
		  
	}
	@Override
	public boolean uploadFile(String path) {
		try {
			io.minio.PutObjectArgs.Builder temp =  null;
			String filePath = "";
			
			path = path.replace("\\", "/");
			if(path.indexOf(GlobalInfo.getUploadPath().replace("\\", "/")) >= 0) {
				filePath = path;
				path = path.replace(GlobalInfo.getUploadPath().replace("\\", "/"), "");
			} else {
				filePath = GlobalInfo.getUploadPath() + "//"  +path;
			}
			
			temp =  PutObjectArgs.builder().bucket(this.minioOTSBucket).object(path);
	    	String contentType = this.getFileContentType(path);
	    	if(contentType != null) {
	    		temp.contentType(contentType);
	    	}
	    	temp.contentType("video/mpeg4");

			File newFile = new File(filePath);
			FileInputStream os = new FileInputStream(newFile);
			this.minioClient.putObject(
					 temp.stream(os,  -1, 104857600).build());
			os.close();

			return true;
		} catch (InvalidKeyException | ErrorResponseException | IllegalArgumentException | InsufficientDataException
				| InternalException | InvalidBucketNameException | InvalidResponseException
				| NoSuchAlgorithmException | ServerException | IOException| XmlParserException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		return false;
	}

	public String getMinioAdmin() {
		return minioAdmin;
	}


	@Value("${minioAdmin}")

	public void setMinioAdmin(String minioAdmin) {
		this.minioAdmin = minioAdmin;
		init();
	}




	public String getMinioPassword() {
		return minioPassword;
	}



	@Value("${minioPassword}")
	public void setMinioPassword(String minioPassword) {
		this.minioPassword = minioPassword;
		init();
	}

 
	 public File copyTmepFile(File toBeRenamed, String path) throws IOException {
		 File file = super.copyTmepFile(toBeRenamed, path);
		 
		 
		 this.uploadFile(path);
		 return file;
		 
		 
	 }
	@Override
	public String uploadbyte2File(byte[] buf, String filePath, String fileName) {
		// TODO Auto-generated method stub
		String path=super.uploadbyte2File(buf, filePath, fileName);
		if(this.uploadFile(path))
		{
			return path;
		}
		return "";
	}

	@Override
	public String addWaterMarkPDFFile(String sourcePath, String destPath, String desc) {
		if(downloadFile(sourcePath))
		{
			super.addWaterMarkPDFFile(sourcePath, destPath,desc);
			this.uploadFile(destPath);
		}
		return null; 
	}
	
	@Override
	public String addVideoWatermarkFile(String sourcePath, String destPath, String desc) {
		if(downloadFile(sourcePath))
		{
			super.addVideoWatermarkFile(sourcePath, destPath,desc);
			this.uploadFile(destPath);
		}
		return null;
	}
	
	@Override
	public String addImgWatermarkFile(String sourcePath, String destPath, String desc) {
		if(downloadFile(sourcePath))
		{
			super.addImgWatermarkFile(sourcePath, destPath,desc);
			this.uploadFile(destPath);
		}
		return null;
	}
	
	@Override
	public String compressImg(String sourcePath, String destPath) {
		if(downloadFile(sourcePath))
		{
			super.compressImg(sourcePath, destPath);
			this.uploadFile(destPath);
		}
		return null;
	}
	
	
}
