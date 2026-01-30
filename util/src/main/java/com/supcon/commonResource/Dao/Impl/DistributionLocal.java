package com.supcon.commonResource.Dao.Impl;

import java.awt.Graphics;
import java.awt.GraphicsConfiguration;
import java.awt.GraphicsDevice;
import java.awt.GraphicsEnvironment;
import java.awt.HeadlessException;
import java.awt.Image;
import java.awt.Transparency;
import java.awt.image.BufferedImage;
import java.io.BufferedOutputStream;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.RandomAccessFile;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import javax.imageio.ImageIO;
import javax.imageio.ImageWriter;
import javax.servlet.http.HttpServletRequest;
import javax.swing.ImageIcon;

import org.apache.commons.io.FileUtils;
import org.apache.http.HttpRequest;
import org.apache.xmlgraphics.image.loader.impl.imageio.ImageIOUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;
import com.supcon.commonResource.CommonHelper;
import com.supcon.commonResource.GlobalInfo;
import com.supcon.commonResource.WordUtil;
import com.supcon.commonResource.Dao.DistributionBase;
import com.supcon.commonResource.Entity.MultipartFileParam;
import com.supcon.commonResource.util.DistributionBaseMgr;
import com.supcon.commonResource.util.OfficeToPdf;
 

 
@Component
@Profile("local")
public class DistributionLocal implements DistributionBase{
	public   void init()
	{
		
	}
	@Override
	public boolean uploadFile(String path)
	{
		return true;
	}
	  
	  
	@Override
	public void mergeTempFile(HttpServletRequest request,String path) throws IOException
	{
		 String fileName = request.getParameter("name");
	     String tempDirPath = GlobalInfo.getUploadPath();
	     String tempFileName =  request.getParameter("flag") + "_tmp";
	     File tmpFile = new File(tempDirPath, tempFileName);
	     //全部完成后修改临时文件名称
		   copyTmepFile(tmpFile,  path);
	}
	/**
	 * @return 返回一个用于下载的标识，或者路径地址
	 */
	@Override
	public String upload(MultipartFile file) {
		
		return null;
	}
	public String upload(File file,String path)
	{
		return "";
	}
	@Override
	public String fileUrl(String id)
	{
		return   GlobalInfo.getResourceUrl()+id; 
	}
	
	 
	
	@Autowired
	private OfficeToPdf officeToPdf;
	
	@Override
	public void deleteFile(String filePath)
	{
		File oFile = new File(GlobalInfo.getUploadPath() +filePath);
		
		try
		{
			if(oFile.isFile())
			{
				oFile.delete();
			}
			else if(oFile.isDirectory())
			{
				CommonHelper.deleteFolder(oFile);
				oFile.delete();
			}	
		}
		catch(Exception e)
		{
			
		}
		
	}
	
	
	@Override
	public void wordToPdf(String filePath, String pdfFilePath) {
		officeToPdf.openOfficeToPDF(GlobalInfo.getUploadPath() + filePath, 
				GlobalInfo.getUploadPath()+pdfFilePath);
	}
	 
	@Override
	public File download(String id){
		
		String filePath =  GlobalInfo.getUploadPath();
		
		File file = new File(filePath,id);
		return file;
	}
	@Override
	public void upZip(String srcfilePath, String decfilePath)
	{
		File file = new File(GlobalInfo.getUploadPath() +decfilePath);
		
		if(file.exists())
		{
			return;
		}
		CommonHelper.unZip(new File(GlobalInfo.getUploadPath() +srcfilePath)  ,GlobalInfo.getUploadPath() +  decfilePath );
	
	}
	
	@Override
	public void getAllFileForScorm(String  filePath, ArrayList<String> fileList,String scormType)
	{
	 
	
		CommonHelper.getAllFile(fileList,  GlobalInfo.getUploadPath() +filePath , scormType);
		
		for(int i=0; i<fileList.size(); ++i)
		{
			fileList.set(i,  (fileList.get(i).toString()).replace(GlobalInfo.getUploadPath(), "") );
		}
	}
	@Override
	public String getPreViewUrl(HttpServletRequest request, String id)
	{
		String requestUrl = CommonHelper.getServerScheme(request) //当前链接使用的协议
				+"://" + request.getServerName()//服务器地址 
				+ ":" + CommonHelper.getServerPort(request) //端口号 
				+ request.getContextPath() //应用名称，如果应用名称为
				; //请求参数	        
		//String  str1 =   requestUrl + "\\"+ iter.getHeadportraitUrlServerPath(); 
		String  str1=  requestUrl + "/CommonResource/downTrainHeadFile?imgUrl="+id;
		File file =  download(id);
		if(file != null && file.exists()){//判断文件是否存在
			return str1;
				
		}
		return "";
	}
	@Override
	public String upload(MultipartFile stream, String path) throws IllegalStateException, IOException {
		//<Context path="/mainFrame/source" docBase="E:\out" debug="0" reloadable="true"></Context>本地tomcat server.xml host节点中添加
		int lastIndex=path.lastIndexOf("/")!=-1?path.lastIndexOf("/"):path.lastIndexOf("\\");
		
		String filePath =  GlobalInfo.getUploadPath() +  path.substring(0, lastIndex);
		
		File fileDirectory = new File(filePath);
		
		if (!fileDirectory.exists()) {
			 
				fileDirectory.mkdirs();
			 
		}
		
		 
		File cfile=new File( GlobalInfo.getUploadPath() +  path);

		InputStream input=stream.getInputStream();
		FileOutputStream  out =  new FileOutputStream(cfile);
		if(input instanceof ByteArrayInputStream&&stream.getSize()==0) {
			
			out.close();
			return path;
		}
		FileInputStream  in = (FileInputStream) stream.getInputStream();
		
         try {
             FileChannel fcIn = in.getChannel();  
             FileChannel fcOut = out.getChannel();  
             ByteBuffer buffer = ByteBuffer.allocate(1024);  
             while (true) {  
                 buffer.clear();  
                 int r = fcIn.read(buffer);  
                 if (r == -1) {  
                     break;  
                 }  
                 buffer.flip();  
                 fcOut.write(buffer);  
             }   
         } catch (Exception e) {
             // TODO: handle exception
             e.printStackTrace();
         } finally {
             in.close();
             out.close();
         }
		
		return path;
	}
	@Override
	public OutputStream getFileOutputStream(String path) throws IOException {
		String filePath =  GlobalInfo.getUploadPath() + path.substring(0,path.lastIndexOf("/"));
		File fileDirectory = new File(filePath);
		
		if (!fileDirectory.exists()) {
			 
				fileDirectory.mkdirs();
		}
		OutputStream stream = new FileOutputStream(GlobalInfo.getUploadPath() +  path);

		return stream;
	}
	@Override
	public InputStream getFileInputStream(String path) throws IOException {
		
		int lastIndex=path.lastIndexOf("/")!=-1?path.lastIndexOf("/"):path.lastIndexOf("\\");
		
		String filePath =  GlobalInfo.getUploadPath() + path.substring(0,lastIndex);
		
		File fileDirectory = new File(filePath);
		
		if (!fileDirectory.exists()) {

			fileDirectory.mkdirs();
		}
		
		File exfile = new File(GlobalInfo.getUploadPath() +  path);
		if (exfile.exists()){
			InputStream instream=new FileInputStream(GlobalInfo.getUploadPath() +  path);
			return instream;
		}else{
			return null;
		}
	}
	public OfficeToPdf getOfficeToPdf() {
		return officeToPdf;
	}

	public void setOfficeToPdf(OfficeToPdf officeToPdf) {
		this.officeToPdf = officeToPdf;
	}

	/**
	 *image.read读取图片，图片有一层红色图层
	 */
	@Override
	public String upload(byte[] bytes,String path) throws IOException {
		ByteArrayInputStream bais = new ByteArrayInputStream(bytes);  
        BufferedImage bi1 =toBufferedImage(new ImageIcon(bytes).getImage());//.read(bais);
        int lastIndex=path.lastIndexOf("/")!=-1?path.lastIndexOf("/"):path.lastIndexOf("\\");
		String filePath =  GlobalInfo.getUploadPath() +  path.substring(0, lastIndex);
		
		File fileDirectory = new File(filePath);
		
		if (!fileDirectory.exists()) {
			 
				fileDirectory.mkdirs();
		}
		File cfile=new File( GlobalInfo.getUploadPath() +  path+".jpg");
		cfile.createNewFile();
		boolean saveImg=ImageIO.write(bi1, "jpg", cfile);
		if(saveImg) {
			
			return path+".jpg";
		}
		return null;
	}
    /**
     * byte 转file
     */
    public String uploadbyte2File(byte[] buf, String filePath, String fileName){
        BufferedOutputStream bos = null;
        FileOutputStream fos = null;
        File file = null;
        try{
            File dir = new File(GlobalInfo.getUploadPath() + File.separator + filePath);
            if (!dir.exists()){
                dir.mkdirs();
            }
            file = new File(GlobalInfo.getUploadPath() + File.separator +  filePath + File.separator + fileName);
            fos = new FileOutputStream(file);
            bos = new BufferedOutputStream(fos);
            bos.write(buf);
        }catch (Exception e){
            e.printStackTrace();
        }
        finally{
            if (bos != null){
                try{
                    bos.close();
                }catch (IOException e){
                    e.printStackTrace();
                }
            }
            if (fos != null){
                try{
                    fos.close();
                }catch (IOException e){
                    e.printStackTrace();
                }
            }
        }
        return filePath + File.separator + fileName;
    }
	@Override
	public String getAbsolutePath(String path) {
		
		String absolutePath = GlobalInfo.getUploadPath() +  path;
		
		return absolutePath;
	}
	/**
     * 将image对象 转成 BufferedImage
     * @param image
     * @return
     */
    private BufferedImage toBufferedImage(Image image) {
        if (image instanceof BufferedImage) {
            return (BufferedImage) image;
        }
        image = new ImageIcon(image).getImage();
        BufferedImage bimage = null;
        GraphicsEnvironment ge = GraphicsEnvironment.getLocalGraphicsEnvironment();
        
        int w= image.getWidth(null) < 0 ? 500 : image.getWidth(null);
        int h= image.getHeight(null) < 0 ? 300 : image.getHeight(null);
        
        try {
            int transparency =  image.getWidth(null) < 0 ?  Transparency.BITMASK :Transparency.OPAQUE;
            GraphicsDevice gs = ge.getDefaultScreenDevice();
            GraphicsConfiguration gc = gs.getDefaultConfiguration();
            bimage = gc.createCompatibleImage( w,h, transparency);
        } catch (HeadlessException e) {
            //........
        }

       if (bimage == null) {
            int type = BufferedImage.TYPE_INT_RGB;
            bimage = new BufferedImage(w,h,type);
        }
        Graphics g = bimage.createGraphics();        
       g.drawImage(image, 0, 0, null);
        g.dispose();

       return bimage;

   }
    /**
     * 文件重命名拷贝
     *
     * @param toBeRenamed   将要修改名字的文件
     * @param toFileNewName 新的名字
     * @return
     * @throws IOException 
     */
    public File copyTmepFile(File toBeRenamed, String path) throws IOException {
        //检查要重命名的文件是否存在，是否是文件
        if (!toBeRenamed.exists() || toBeRenamed.isDirectory()) {
           
            return null;
        }
        int lastIndex=path.lastIndexOf("/")!=-1?path.lastIndexOf("/"):path.lastIndexOf("\\");
		
		String filePath = GlobalInfo.getUploadPath() + "//" + path.substring(0, lastIndex);
		
		File fileDirectory = new File(filePath);
		
		if (!fileDirectory.exists()) {
			 
				fileDirectory.mkdirs();
			 
		}
        File newFile = new File(GlobalInfo.getUploadPath() + "//"  +path);

        //修改文件名
        FileUtils.copyFile(toBeRenamed, newFile);
        toBeRenamed.delete();
        //toBeRenamed.renameTo(newFile);
        return newFile;
    }
    public String uploadFileRandomAccessFile(MultipartFileParam param) throws IOException {
        String fileName = param.getFlag();
        String tempDirPath = GlobalInfo.getUploadPath();
        String tempFileName = fileName + "_tmp";
        File tmpDir = new File(tempDirPath);
        File tmpFile = new File(tempDirPath, tempFileName);
        if (!tmpDir.exists()) {
            tmpDir.mkdirs();
        }

        RandomAccessFile accessTmpFile = new RandomAccessFile(tmpFile, "rw");
        long offset = param.getChunkSize() * param.getIndex();
        //定位到该分片的偏移量
        accessTmpFile.seek(offset);
        //写入该分片数据
        accessTmpFile.write(param.getFile().getBytes());
        // 释放
        accessTmpFile.close();
        
        return tmpFile.getPath();
    }
    //保存特定格式的图片
	@Override
	public String upload(byte[] bytes, String path, String pattern) throws IOException {
		ByteArrayInputStream bais = new ByteArrayInputStream(bytes);  
        BufferedImage bi1 =toBufferedImage(new ImageIcon(bytes).getImage());//.read(bais);
        int lastIndex=path.lastIndexOf("/")!=-1?path.lastIndexOf("/"):path.lastIndexOf("\\");
		String filePath =  GlobalInfo.getUploadPath() +  path.substring(0, lastIndex);
		
		File fileDirectory = new File(filePath);
		
		if (!fileDirectory.exists()) {
			 
				fileDirectory.mkdirs();
		}
		File cfile=new File( GlobalInfo.getUploadPath() +  path+"."+pattern);
		cfile.createNewFile();
		boolean saveImg=ImageIO.write(bi1, pattern, cfile);
		if(saveImg) {
			
			return path+"."+pattern;
		}
		return null;
	}
	
	@Override
	public String  copyFile(String source,String destDir) throws IOException{
		
        String filePath =  GlobalInfo.getUploadPath();
		File sourcefile = new File(filePath,source);
		
		if(!sourcefile.exists()) {
			return "";
		}
		File destFile= copyTmepFile(sourcefile,destDir+"//"+sourcefile.getName());
		
		return destFile.getPath();

 
	}
	@Override
	public String addWaterMarkPDFFile(String sourcePath, String destPath, String desc) {
		String absoluteSourcePath = GlobalInfo.getUploadPath() + "//" + sourcePath;
		String absoluteDestPath = GlobalInfo.getUploadPath() + "//" + destPath;
		WordUtil.pdfAddWatermark(absoluteSourcePath, absoluteDestPath, desc);
		return null;
	}
	
	@Override
	public String addVideoWatermarkFile(String sourcePath, String destPath, String desc) {
		String absoluteSourcePath = GlobalInfo.getUploadPath() + "//" + sourcePath;
		String absoluteDestPath = GlobalInfo.getUploadPath() + "//" + destPath;
		WordUtil.videoAddWatermark(absoluteSourcePath, absoluteDestPath, desc);
		return null;
	}
	
	@Override
	public String addImgWatermarkFile(String sourcePath, String destPath, String desc) {
		String absoluteSourcePath = GlobalInfo.getUploadPath() + "//" + sourcePath;
		String absoluteDestPath = GlobalInfo.getUploadPath() + "//" + destPath;
		WordUtil.imgAddWatermark(absoluteSourcePath, absoluteDestPath, desc);
		return null;
	}
	
	@Override
	public String compressImg(String sourcePath, String destPath) {
		String absoluteSourcePath = GlobalInfo.getUploadPath() + "//" + sourcePath;
		String absoluteDestPath = GlobalInfo.getUploadPath() + "//" + destPath;
		WordUtil.compressImg(absoluteSourcePath, absoluteDestPath);
		return null;
	}
	
}
