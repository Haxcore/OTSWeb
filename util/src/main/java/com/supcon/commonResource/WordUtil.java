package com.supcon.commonResource;

import com.lowagie.text.BadElementException;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.Image;
import com.lowagie.text.Rectangle;
import com.lowagie.text.pdf.BaseFont;
import com.lowagie.text.pdf.PdfContentByte;
import com.lowagie.text.pdf.PdfGState;
import com.lowagie.text.pdf.PdfReader;
import com.lowagie.text.pdf.PdfStamper;
import com.lowagie.text.pdf.PdfWriter;
import com.supcon.commonResource.Entity.VideoProcessingThread;
import com.supcon.commonResource.util.OfficeToPdf;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.io.FileUtils;
import org.apache.poi.hslf.model.Slide;
import org.apache.poi.hslf.usermodel.SlideShow;
import org.apache.poi.hssf.converter.ExcelToHtmlConverter;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.hwpf.HWPFDocument;
import org.apache.poi.hwpf.converter.PicturesManager;
import org.apache.poi.hwpf.converter.WordToHtmlConverter;
import org.apache.poi.hwpf.usermodel.Picture;
import org.apache.poi.hwpf.usermodel.PictureType;
import org.apache.poi.xslf.usermodel.XMLSlideShow;
import org.apache.poi.xslf.usermodel.XSLFSlide;
import org.apache.poi.xwpf.converter.core.BasicURIResolver;
import org.apache.poi.xwpf.converter.core.FileImageExtractor;
import org.apache.poi.xwpf.converter.core.utils.StringUtils;
import org.apache.poi.xwpf.converter.pdf.PdfConverter;
import org.apache.poi.xwpf.converter.pdf.PdfOptions;
import org.apache.poi.xwpf.converter.xhtml.XHTMLConverter;
import org.apache.poi.xwpf.converter.xhtml.XHTMLOptions;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;
import org.apache.poi.xwpf.usermodel.XWPFRun;
import org.apache.poi.xwpf.usermodel.XWPFTable;
import org.apache.poi.xwpf.usermodel.XWPFTableCell;
import org.apache.poi.xwpf.usermodel.XWPFTableRow;
import org.bytedeco.ffmpeg.global.avcodec;
import org.bytedeco.javacv.FFmpegFrameGrabber;
import org.bytedeco.javacv.FFmpegFrameRecorder;
import org.bytedeco.javacv.Frame;
import org.bytedeco.javacv.Java2DFrameConverter;
import org.bytedeco.javacv.Java2DFrameUtils;
import org.docx4j.Docx4J;
import org.docx4j.openpackaging.packages.WordprocessingMLPackage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;
import org.w3c.dom.Document;

import javax.imageio.ImageIO;
import javax.servlet.http.HttpServletRequest;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.OutputKeys;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import java.awt.*;
import java.awt.geom.Rectangle2D;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
/**
 * @author liyiwei
 *
 */
@Component
public class WordUtil {
	
	@Autowired
	OfficeToPdf officeToPdf;
	/**
	 * @param path 当前文件路径
	 * @param fileName 文件名不带后缀
	 * @param fullPath 全路径名称
	 * @param parseType 文件类型
	 * @return 
	 * @throws Throwable
	 */
	public void wordParsePDF(String path,String fileName,String fullPath,int parseType) throws Throwable{
		
		String transPath=path+"\\"+fileName;
		File file = new File(transPath);
		if (!file.exists()) {
			file.mkdir();
		}
		officeToPDF(transPath,fullPath);
	}
	public void wordParseHTML(String path,String fileName,String fullPath,int parseType) throws Throwable{
		
		String transPath=path+"\\"+fileName;
		File file = new File(transPath);
		if (!file.exists()) {
			file.mkdir();
		}
		if(parseType==0) {
			docToHtml(transPath,fullPath);
		}else if(parseType==1) {
			docxToHtml(transPath,fullPath);
		}else if(parseType==2) {
			excelToHtml(transPath,fullPath);
		}else if(parseType==3) {
			pptToImage(transPath,fullPath);
		}
	}
	/**
	 * @param path 当前文件路径
	 * @param fullPath 全路径名称
	 * @return 
	 * @throws Throwable
	 */
	public void officeToPDF(String path,String fillFullName)throws Throwable{
		
		officeToPdf.openOfficeToPDF(fillFullName, path+"\\"+"doc.pdf");
	}
    /**doc转html
     * @param path
     * @param file
     * @throws Throwable
     */
    private void docToHtml(String path,String fillFullName) throws Throwable {
    	  
    	  InputStream input = new FileInputStream(fillFullName);
    	  HWPFDocument wordDocument = new HWPFDocument(input);
    	  
    	  WordToHtmlConverter wordToHtmlConverter = new WordToHtmlConverter(
    	  DocumentBuilderFactory.newInstance().newDocumentBuilder().newDocument());
    	  String rId=UUID.randomUUID().toString();
    	  wordToHtmlConverter.setPicturesManager(new PicturesManager() {

			@Override
			public String savePicture(byte[] content, PictureType pictureType, String suggestedName, float widthInches,
					float heightInches) {
				// TODO Auto-generated method stub
				return rId+suggestedName;
			}
			
    	  });
    	  wordToHtmlConverter.processDocument(wordDocument);
    	  List pics = wordDocument.getPicturesTable().getAllPictures();
    	  if (pics != null) {
    	   for (int i = 0; i < pics.size(); i++) {
    	    Picture pic = (Picture) pics.get(i);
    	    try {
    	    	FileOutputStream fls=new FileOutputStream(path +"\\" + rId + pic.suggestFullFileName());
    	    	pic.writeImageContent(fls);
    	    	fls.flush();
    	    	fls.close();
    	    } catch (FileNotFoundException e) {
    	     e.printStackTrace();
    	    }
    	   }
    	  }
    	  Document htmlDocument = wordToHtmlConverter.getDocument();
    	  ByteArrayOutputStream outStream = new ByteArrayOutputStream();
    	  DOMSource domSource = new DOMSource(htmlDocument);
    	  StreamResult streamResult = new StreamResult(outStream);
    	  TransformerFactory tf = TransformerFactory.newInstance();
    	  Transformer serializer = tf.newTransformer();
    	  serializer.setOutputProperty(OutputKeys.ENCODING, "ISO-8859-1");
    	  serializer.setOutputProperty(OutputKeys.INDENT, "yes");
    	  serializer.setOutputProperty(OutputKeys.METHOD, "html");
    	  serializer.transform(domSource, streamResult);
    	  outStream.flush();
    	  outStream.close();
    	  String content = new String(outStream.toByteArray());
    	  FileUtils.writeStringToFile(new File(path,"doc.html"), content, "ISO-8859-1");
    	  wordConverterToPdf(new FileInputStream(fillFullName), new FileOutputStream(path+"\\"+"doc.pdf"), new HashMap<String, String>());
    	  doc4jDocToPDF(fillFullName,path+"\\"+"doc4jToPdf.pdf");
    	 }
    /**docx转html
     * @param path
     * @param file
     * @throws Throwable
     */
    private void docxToHtml(String path,String fillFullName) throws Throwable {
    	  
    	String fileOutName = path+"\\"+"doc.html";
		long startTime = System.currentTimeMillis();
		XWPFDocument document = new XWPFDocument(new FileInputStream(fillFullName));
		XHTMLOptions options = XHTMLOptions.create().indent(4);
		// 导出图片
		File imageFolder = new File(path);
		options.setExtractor(new FileImageExtractor(imageFolder));
		// URI resolver
		//options.URIResolver(new FileURIResolver(null));
		options.URIResolver(new BasicURIResolver("."));//相对路径当前目录
		File outFile = new File(fileOutName);
		//outFile.getParentFile().mkdirs();
		OutputStream out = new FileOutputStream(outFile);
		XHTMLConverter.getInstance().convert(document, out, options);
		System.out.println(System.currentTimeMillis() - startTime);
		officeToPdf.openOfficeToPDF(fillFullName, path+"\\"+"doc.pdf");
		//wordConverterToPdf(new FileInputStream(fillFullName), new FileOutputStream(path+"\\"+"doc.pdf"), new HashMap<String, String>());
		//doc4jDocToPDF(fillFullName,path+"\\"+"doc4jToPdf.pdf");
    }
    /**excel转html
     * @param path
     * @param file
     * @throws Throwable
     */
    private static void  excelToHtml(String path,String file) throws Throwable {
    	 InputStream input=new FileInputStream(file);
	   	 HSSFWorkbook excelBook=new HSSFWorkbook(input);
	   	 ExcelToHtmlConverter excelToHtmlConverter = new ExcelToHtmlConverter (DocumentBuilderFactory.newInstance().newDocumentBuilder().newDocument() );
	   	 excelToHtmlConverter.processWorkbook(excelBook);
	   	 List pics = excelBook.getAllPictures();
	        if (pics != null) {
	            for (int i = 0; i < pics.size(); i++) {
	                Picture pic = (Picture) pics.get (i);
	                try {
	                    pic.writeImageContent (new FileOutputStream (path + "\\" + pic.suggestFullFileName() ) );
	                } catch (FileNotFoundException e) {
	                    e.printStackTrace();
	                }
	            }
	        }
	        Document htmlDocument =excelToHtmlConverter.getDocument();
	        ByteArrayOutputStream outStream = new ByteArrayOutputStream();
	        DOMSource domSource = new DOMSource (htmlDocument);
	        StreamResult streamResult = new StreamResult (outStream);
	        TransformerFactory tf = TransformerFactory.newInstance();
	        Transformer serializer = tf.newTransformer();
	        serializer.setOutputProperty (OutputKeys.ENCODING, "ISO-8859-1");
	        serializer.setOutputProperty (OutputKeys.INDENT, "yes");
	        serializer.setOutputProperty (OutputKeys.METHOD, "html");
	        serializer.transform (domSource, streamResult);
	        outStream.close();
	
	        String content = new String (outStream.toByteArray() );
	
	        FileUtils.writeStringToFile(new File(path,"doc.html"), content, "ISO-8859-1");

  	 }

    /**PPT转html
     * @param path
     * @param file
     * @return
     * @throws Throwable
     */
    private static void pptToImage(String path,String file) throws Throwable {

    	   long start = System.currentTimeMillis();
           File dirFile = new File(file);
           if(!dirFile.exists()){
               dirFile.mkdirs();
           }

           List<String> images = new LinkedList<String>();
           int isppt = checkFile(dirFile);
           if (isppt < 0) {
               System.out.println(" Not a ppt file ");
           }
           String imghtml="";
          
           try {
        	   FileOutputStream out=null;
               FileInputStream is = new FileInputStream(dirFile);
               Dimension pgsize = null;
               Object[] slide = null;

               if(isppt == 0) {
                   SlideShow ppt = new SlideShow(is);
                   is.close();
                   pgsize = ppt.getPageSize();
                   slide = ppt.getSlides();
               }else if(isppt == 1) {
                   XMLSlideShow xppt = new XMLSlideShow(is);
                   is.close();
                   pgsize = xppt.getPageSize();
                   slide = xppt.getSlides();
               }

               for (int i = 0; i < slide.length; i++) {
                   System.out.println("Processing Page " + (i+1) + "... ");
                   BufferedImage img = new BufferedImage(pgsize.width,
                           pgsize.height, BufferedImage.TYPE_INT_RGB);
                   Graphics2D graphics = img.createGraphics();
                   graphics.setPaint(Color.white);
                   graphics.fill(new Rectangle2D.Float(0, 0, pgsize.width,
                           pgsize.height));

                   if(isppt==0) {
                       Slide ss =  (Slide)slide[i];
                       ss.draw(graphics);
                   }else{
                       XSLFSlide xss =  (XSLFSlide)slide[i];
                       xss.draw(graphics);
                   }

                   String filename = (i + 1) + ".png";
                   File imgFile = new File(path,filename);
                   
                   images.add(imgFile.getAbsolutePath());
                   out = new FileOutputStream(imgFile);
                   javax.imageio.ImageIO.write(img, "png", out);//内部已经释放
                   imghtml+="<img src=\'"+imgFile.getName()+"\' style=\'width:1500px;height:830px;vertical-align:text-bottom;\'><br><br><br><br>";
                   graphics.dispose();
               }
			/*	//ppt转为html保存
			 * DOMSource domSource = new DOMSource(); StreamResult streamResult = new
			 * StreamResult(out); TransformerFactory tf = TransformerFactory.newInstance();
			 * Transformer serializer = tf.newTransformer();
			 * serializer.setOutputProperty(OutputKeys.ENCODING, "utf-8");
			 * serializer.setOutputProperty(OutputKeys.INDENT, "yes");
			 * serializer.setOutputProperty(OutputKeys.METHOD, "html");
			 * serializer.transform(domSource, streamResult); out.flush(); out.close();
			 * String
			 * ppthtml="<html><head><META http-equiv=\"Content-Type\" content=\"text/html; charset=utf-8\"></head><body>"
			 * +imghtml+"</body></html>"; FileUtils.writeStringToFile(new
			 * File(path,"doc.html"), ppthtml, "utf-8");
			 */
              toPdf(path, path);
           } catch (FileNotFoundException e) {
               System.out.println(e);
           } catch (IOException e) {
               e.printStackTrace();
           }
    }
    private static int checkFile(File file) {
        int isppt = -1;
        String filename = file.getName();
        String suffixname = null;
        if (filename != null && filename.indexOf(".") != -1) {
            suffixname = filename.substring(filename.indexOf("."));
            if (suffixname.equals(".ppt")) {
                isppt = 0;
            }else if (suffixname.equals(".pptx")) {
                isppt = 1;
            }
        }
        return isppt;
    }

    public static void toPdf(String imageFolderPath, String pdfPath) {
		try {
			// 图片文件夹地址
			// String imageFolderPath = "D:/Demo/ceshi/";
			// 图片地址
			String imagePath = null;
			// PDF文件保存地址
			// String pdfPath = "D:/Demo/ceshi/hebing.pdf";
			// 输入流
			File pdfFile=new File(pdfPath,"doc.pdf");
			FileOutputStream fos = new FileOutputStream(pdfFile);
			// 创建文档
			com.lowagie.text.Document doc = new com.lowagie.text.Document(null, 0, 0, 0, 0);
			//doc.open();
			// 写入PDF文档
			PdfWriter.getInstance(doc, fos);
			// 读取图片流
			BufferedImage img = null;
			// 实例化图片
			Image image = null;
			// 获取图片文件夹对象
			File file = new File(imageFolderPath);
			File[] files = file.listFiles();
			// 循环获取图片文件夹内的图片
			for (File file1 : files) {
				if (file1.getName().endsWith(".png")
						|| file1.getName().endsWith(".jpg")
						|| file1.getName().endsWith(".gif")
						|| file1.getName().endsWith(".jpeg")
						|| file1.getName().endsWith(".tif")) {
					// System.out.println(file1.getName());
					imagePath = imageFolderPath + file1.getName();
					System.out.println(file1.getName());
					// 读取图片流
					img = javax.imageio.ImageIO.read(new File(imagePath));
					// 根据图片大小设置文档大小
					doc.setPageSize(new Rectangle(img.getWidth(), img
							.getHeight()));
					// 实例化图片
					image = Image.getInstance(imagePath);
					// 添加图片到文档
					doc.open();
					doc.add(image);
				}
			}
			// 关闭文档
			doc.close();
		} catch (IOException e) {
			e.printStackTrace();
		} catch (BadElementException e) {
			e.printStackTrace();
		} catch (DocumentException e) {
			e.printStackTrace();
		}
	}

    /** 
     * 将word文档， 转换成pdf, 中间替换掉变量 
     * @param source 源为word文档， 必须为docx文档 
     * @param target 目标输出 
     * @param params 需要替换的变量 
     * @throws Exception 
     */  
    public static void wordConverterToPdf(InputStream source,  
            OutputStream target, Map<String, String> params) throws Exception {  
    	

    	
        wordConverterToPdf(source, target, PdfOptions.create(), params);      
    }  
   
    /** 
     * 将word文档， 转换成pdf, 中间替换掉变量 
     * @param source 源为word文档， 必须为docx文档 
     * @param target 目标输出 
     * @param params 需要替换的变量 
     * @param options PdfOptions.create().fontEncoding( "windows-1250" ) 或者其他 
     * @throws Exception 
     */  
    public static void wordConverterToPdf(InputStream source, OutputStream target,   
            PdfOptions options,  
            Map<String, String> params) throws Exception {  
         XWPFDocument doc = new XWPFDocument(source);  
         paragraphReplace(doc.getParagraphs(), params);  
         for (XWPFTable table : doc.getTables()) {  
           for (XWPFTableRow row : table.getRows()) {  
               for (XWPFTableCell cell : row.getTableCells()) {  
                   paragraphReplace(cell.getParagraphs(), params);  
               }  
           }  
       }  
       BaseFont.createFont("C:\\Windows\\Fonts\\simsun.ttc,1", BaseFont.IDENTITY_H, BaseFont.EMBEDDED);//1 不能省略
       options.fontEncoding("simsun.ttc,1");

       PdfConverter.getInstance().convert(doc, target, options);  
    }  
       
    /** 替换段落中内容 */  
    private static void paragraphReplace(List<XWPFParagraph> paragraphs, Map<String, String> params) {  
        if (MapUtils.isNotEmpty(params)) {  
            for (XWPFParagraph p : paragraphs){  
                for (XWPFRun r : p.getRuns()){  
                    String content = r.getText(r.getTextPosition());  
                    if(StringUtils.isNotEmpty(content) && params.containsKey(content)) {  
                        r.setText(params.get(content), 0);  
                    }  
                }  
            }  
        }  
    }  
    public static void doc4jDocToPDF(String docPath,String pdfPath) throws Exception {  
        
    	  InputStream docxStream = new FileInputStream(docPath);
          WordprocessingMLPackage wordMLPackage = WordprocessingMLPackage.load(docxStream);
          FileOutputStream fileOutputStream = new FileOutputStream(pdfPath);
          Docx4J.toPDF(wordMLPackage, fileOutputStream);
          
          fileOutputStream.flush();
          fileOutputStream.close();
    }  
    public String createPath(String path,String pathName) {
		// 设置文件上传路径（临时目录）
		String filePath = path;
		// 判断并创建上传用的文件夹
		File file = new File(filePath);
		if (!file.exists()) {
			file.mkdir();
		}
		// 重新设置文件名为 UUID，以确保唯一
		String strFile = filePath +File.separator+pathName;
		file = new File(strFile);
		if (!file.exists()) {
			file.mkdir();
		}
    	return strFile;
    	
    }
    public File createFile(MultipartFile docFile,HttpServletRequest request,String pathName) {
    	
		// 获取上传的原始文件名
		String fileName = docFile.getOriginalFilename();
		// 设置文件上传根路径（临时目录）
		String repositoryPath =  GlobalInfo.getResourceUrl();
		 
		String path=createPath(repositoryPath,pathName);
		// 获取文件后缀
		String fileSuffix = fileName.substring(fileName.lastIndexOf("."), fileName.length());
		//文件名称
		String  name = UUID.randomUUID().toString();
		// 重新设置文件名为 UUID，以确保唯一
		File file = new File(path,  name+ fileSuffix);
    	return file;
    }
    
    /**
     * PDF添加水印
     * @param inputFile
     * @param outputFile
     * @param text
     */
    public static void pdfAddWatermark(String inputFile, String outputFile, String text) {
    	try {
    		// 水印的高和宽
            int textH = 60;
            int textW = 150;
            // 间隔距离
            int interval = 30;
    		// 源文件
        	PdfReader reader = new PdfReader(inputFile);
        	// 目标文件
        	PdfStamper stamper = new PdfStamper(reader, new FileOutputStream(outputFile));
        	BaseFont font = BaseFont.createFont("STSong-Light", "UniGB-UCS2-H", BaseFont.EMBEDDED);
        	PdfGState gs = new PdfGState();
        	gs.setFillOpacity(0.15f);    // 透明度
            gs.setStrokeOpacity(0.4f);    // 平铺
        	// PDF总页数
        	int total = reader.getNumberOfPages() + 1;
        	
        	// 循环对每页插入水印
        	PdfContentByte content;
        	// 可添加多个水印
            Rectangle pageRect = null;
        	for (int i = 1; i < total; i++) {
        		pageRect = reader.getPageSizeWithRotation(i);
        		// 在内容上方加水印
        		content = stamper.getOverContent(i);
        		// 在内容下方加水印
//                content = stamper.getUnderContent(i);
        		// 文字水印
        		if (StringUtils.isNotEmpty(text)) {
        			content.saveState();
        			content.setGState(gs);
        			content.beginText();
        			content.setFontAndSize(font, 12);
                    // 水印文字30度角倾斜
                    for (int height = interval + textH; height < pageRect.getHeight(); height = height + textH * 3) {
                        for (int width = interval + textW; width < pageRect.getWidth() + textW; width = width + textW * 2) {
                        	content.showTextAligned(Element.ALIGN_LEFT, text, width - textW, height - textH, 30);
                        }
                    }
                    // 添加水印文字
                    content.endText();
        		}
        	}
        	stamper.close();
        	reader.close();
    	} catch (Exception e) {
    		e.printStackTrace();
    	}
    }
    
    /**
     * 图片添加水印
     * @param inputFile
     * @param outputFile
     * @param text
     */
    public static void imgAddWatermark(String inputFile, String outputFile, String text) {
    	InputStream is = null;
    	OutputStream os = null;
    	try {
    		// 间隔距离
            int xInterval = 300;
            int yInterval = 200;
    		java.awt.Font font = new java.awt.Font("STSong-Light", Font.BOLD, 32);
    		BufferedImage buffImg = ImageIO.read(new File(inputFile));
    		Graphics2D graphics = buffImg.createGraphics();
    		int stringWidth = graphics.getFontMetrics(graphics.getFont()).charsWidth(text.toCharArray(), 0, text.length());
    		// 设置对线段的锯齿状边缘处理
    		graphics.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
    		graphics.drawImage(buffImg.getScaledInstance(buffImg.getWidth(), buffImg.getHeight(), buffImg.SCALE_SMOOTH), 0, 0, null);
    		graphics.rotate(Math.toRadians(330), (double) buffImg.getWidth() / 2, (double) buffImg.getHeight() / 2);
    		graphics.setFont(font);
    		graphics.setColor(Color.LIGHT_GRAY);
    		graphics.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.5F));    // 透明度
    		for (int x = -buffImg.getHeight() / 2; x < buffImg.getWidth() + buffImg.getHeight() / 2; x += stringWidth + xInterval) {
    			for (int y = -buffImg.getWidth() / 2; y < buffImg.getHeight() + buffImg.getWidth() / 2; y += yInterval) {
    				graphics.drawString(text, x, y);
    			}
    		}
    		graphics.dispose();
    		os = new FileOutputStream(outputFile);
    		ImageIO.write(buffImg, "png", os);
    	} catch (Exception e) {
    		e.printStackTrace();
    	} finally {
    		try {
    			if (is != null) {
    				is.close();
    			}
    		} catch (Exception e) {
    			e.printStackTrace();
    		}
    		try {
    			if (os != null) {
    				os.close();
    			}
    		} catch (Exception e) {
    			e.printStackTrace();
    		}
    	}
    }
    
    /**
     * 视频添加水印
     * @param inputFile
     * @param outputFile
     * @param text
     */
    public static void videoAddWatermark(String inputFile, String outputFile, String text) {
    	try {
            // 间隔距离
            int xInterval = 200;
            int yInterval = 200;
    		File file = new File(inputFile);
    		// 抓取视频资源
    		// 输入
    		FFmpegFrameGrabber frameGrabber = new FFmpegFrameGrabber(file);
    		Frame frame = null;
    		java.awt.Font font = new java.awt.Font("STSong-Light", Font.BOLD, 20);
    		
    		frameGrabber.start();
    		// 输出
    		FFmpegFrameRecorder recorder = new FFmpegFrameRecorder(outputFile, frameGrabber.getImageWidth(), frameGrabber.getImageHeight());
    		// 视频相关配置
    		recorder.setFormat("mp4");
    		recorder.setFrameRate(frameGrabber.getFrameRate());
    		recorder.setTimestamp(frameGrabber.getTimestamp());
    		recorder.setVideoBitrate(frameGrabber.getVideoBitrate());
    		recorder.setVideoCodec(frameGrabber.getVideoCodec());
    		// 音频相关配置
    		recorder.setSampleRate(frameGrabber.getSampleRate());
//    		recorder.setAudioBitrate(frameGrabber.getAudioBitrate());
    		recorder.setAudioChannels(1);
    		recorder.setAudioCodec(avcodec.AV_CODEC_ID_MP3);
    		recorder.start();
    		
    		Java2DFrameConverter converter = new Java2DFrameConverter();
    		int index = 0;
    		while ((frame = frameGrabber.grabFrame()) != null) {
    			// 判断图片帧
    			if (frame.image != null) {
    				BufferedImage buffImg = converter.convert(frame);
    				// 画笔对象
    				Graphics2D graphics = buffImg.createGraphics();
    				graphics.setColor(Color.LIGHT_GRAY);
    				graphics.setFont(font);
    				graphics.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.5F));    // 透明度
    				graphics.rotate(Math.toRadians(330), (double) buffImg.getWidth() / 2, (double) buffImg.getHeight() / 2);
    				int stringWidth = graphics.getFontMetrics(graphics.getFont()).charsWidth(text.toCharArray(), 0, text.length());
    				for (int x = -buffImg.getHeight() / 2; x < buffImg.getWidth() + buffImg.getHeight() / 2; x += stringWidth + xInterval) {
    					for (int y = -buffImg.getWidth() / 2; y < buffImg.getHeight() + buffImg.getWidth() / 2; y += yInterval) {
    						graphics.drawString(text, x, y);
    					}
    				}
    				graphics.dispose();
    				Frame newFrame = Java2DFrameUtils.toFrame(buffImg);
    				recorder.record(newFrame);
    			}
    			// 设置音频
    			if (frame.samples != null) {
    				recorder.recordSamples(frame.sampleRate, frame.audioChannels, frame.samples);
    			}
//    			System.out.println(LangHelper.getMessage("x_0177") + "=" + index);
    			index++;
    		}
    		System.out.println(LangHelper.getMessage("x_0186"));
    		frameGrabber.close();
    		recorder.close();
    		converter.close();
    	} catch (Exception e) {
    		e.printStackTrace();
    	}
    }
    
    public static void videoAddWatermark1(String inputFile, String outputFile, String text) {
    	File file = new File(inputFile);
    	FFmpegFrameGrabber grabber = new FFmpegFrameGrabber(file);
    	int num = 10;    // 开启10个线程
    	List<VideoProcessingThread> threads = new ArrayList<>();
    	try {
    		grabber.start();
    		int totalFrames = 0;    // getLengthInFrames()、getLengthInAudioFrames()、getLengthInVideoFrames()方法可能会丢帧
    		while (grabber.grabFrame() != null) {
    			totalFrames++;
    		}

        	int framesPerThread = totalFrames / num;    // 每个线程多少帧
    		for (int i = 0; i < num; i++) {
    			File tempFile = File.createTempFile("prefix-" + i, ".mp4");
        		int startFrame = i * framesPerThread;
        		int endFrame = i == num - 1 ? totalFrames : (i + 1) * framesPerThread - 1;
        		VideoProcessingThread thread = new VideoProcessingThread(inputFile, tempFile.getAbsolutePath(), text);
        		thread.setStartFrame(startFrame);
        		thread.setEndFrame(endFrame);
        		thread.start();
        		threads.add(thread);
        		// JVM关闭时删除临时文件
        		tempFile.deleteOnExit();
        	}
            // 等待所有线程完成
            for (VideoProcessingThread thread : threads) {
                try {
                    thread.join();
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }
            mergeResults(threads, outputFile, grabber);
    	} catch (Exception e) {
    		e.printStackTrace();
    	}
    }
    
    private static void mergeResults(List<VideoProcessingThread> threads, String outputFile, FFmpegFrameGrabber grabber) {
        // 合并操作代码
    	Frame frame = null;
    	try {
    		FFmpegFrameRecorder recorder = new FFmpegFrameRecorder(outputFile, grabber.getImageWidth(), grabber.getImageHeight());
    		recorder.setFormat("mp4");
    		recorder.setFrameRate(grabber.getFrameRate());
    		recorder.setTimestamp(grabber.getTimestamp());
    		recorder.setVideoBitrate(grabber.getVideoBitrate());
    		recorder.setVideoCodec(grabber.getVideoCodec());
    		// 音频相关配置
    		recorder.setSampleRate(grabber.getSampleRate());
//    		recorder.setAudioBitrate(grabber.getAudioBitrate());
    		recorder.setAudioChannels(1);
    		recorder.setAudioCodec(avcodec.AV_CODEC_ID_MP3);
        	recorder.start();
    		for (VideoProcessingThread thread : threads) {
        		File file = new File(thread.getOutputFile());
        		FFmpegFrameGrabber tempGrabber = new FFmpegFrameGrabber(file);
        		tempGrabber.start();
        		while ((frame = tempGrabber.grabFrame()) != null) {
        			// 设置音频
        			if (frame.samples != null) {
        				recorder.recordSamples(frame.sampleRate, frame.audioChannels, frame.samples);
        			}
        			recorder.record(frame);
        		}
        		tempGrabber.close();
    		}
    		grabber.close();
    		recorder.close();
    	} catch (Exception e) {
    		e.printStackTrace();
    	}
    }
    
    /**
     * 图片压缩
     * @param inputFile
     * @param outputFile
     */
    public static void compressImg(String inputFile, String outputFile) {
    	try {
			BufferedImage buffImg = ImageIO.read(new File(inputFile));
//			Image image = buffImg.getScaledInstance(buffImg.getWidth(), buffImg.getHeight(), Image.SCALE_SMOOTH);
			Graphics2D graphics = buffImg.createGraphics();
			graphics.setColor(Color.LIGHT_GRAY);
			graphics.drawImage(buffImg.getScaledInstance(buffImg.getWidth(), buffImg.getHeight(), buffImg.SCALE_SMOOTH), 0, 0, null);
			graphics.dispose();
			ImageIO.write(buffImg, "jpg", new FileOutputStream(outputFile));
			// 删除源文件
		} catch (IOException e) {
			e.printStackTrace();
		}
    }

	/**
	 * 生成临时文件
	 * @param multipartFile
	 * @return
	 */
	public static File generateTempFile(MultipartFile multipartFile) {
		File file = null;
		try {
			String originalFilename = multipartFile.getOriginalFilename();
			String[] fileName = originalFilename.split("\\.");
			file = File.createTempFile(fileName[0] + "_temp", "." + fileName[1]);
			multipartFile.transferTo(file);
			file.deleteOnExit();
		} catch (Exception e) {
			System.out.println("生成临时文件失败");
		}

		return file;
	}

	/**
	 * 生成临时文件列表
	 * @param multipartFiles
	 * @return
	 */
	public static List<File> generateTempFileList(MultipartFile[] multipartFiles) {
		List<File> fileList = new ArrayList<>();
		for (MultipartFile multipartFile : multipartFiles) {
			fileList.add(generateTempFile(multipartFile));
		}

		return fileList;
	}
    
}
