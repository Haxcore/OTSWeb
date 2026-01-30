package com.supcon.trainWeb.Server;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.nio.MappedByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.AccessController;
import java.security.MessageDigest;
import java.security.PrivilegedAction;

import javax.servlet.http.HttpServletRequest;

import org.apache.commons.io.FileUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.FileSystemUtils;

import com.supcon.commonResource.GlobalInfo;
import com.supcon.commonResource.LangHelper;
import com.supcon.commonResource.Dao.DistributionBase;
import com.supcon.commonResource.Entity.MultipartFileParam;

import java.io.FileInputStream;
import java.lang.reflect.Method;
import java.math.BigInteger;

@Service
public class StorageService{

    private final Logger logger = LoggerFactory.getLogger(StorageService.class);//褰撳墠鏃犳晥涓嶇煡涓哄暐
    // 淇濆瓨鏂囦欢鐨勬牴鐩綍
    private Path rootPaht;

	@Autowired
    private	DistributionBase distributionBase;

    //杩欎釜蹇呴』涓庡墠绔瀹氱殑鍊间竴鑷�
    @Value("${chunkSize}")
    private long CHUNK_SIZE;

    @Value("${localPath}") 
    private String finalDirPath;

    @Autowired
    public StorageService(@Value("${localPath}")  String location) {
        this.rootPaht = Paths.get(location);
    }

    public void deleteAll() {
        logger.info(""+LangHelper.getMessage("auto_1915")+"start");
        
        FileSystemUtils.deleteRecursively(rootPaht.toFile());

        logger.info(""+LangHelper.getMessage("auto_1915")+"end");
    }

    public void init() {
        try {
            Files.createDirectory(rootPaht);
        } catch (FileAlreadyExistsException e) {
            logger.error(""+LangHelper.getMessage("auto_1916")+"");
        } catch (IOException e) {
            logger.error(""+LangHelper.getMessage("auto_1917")+"root"+LangHelper.getMessage("auto_1918")+"", e);
        }
    }

    public String uploadFileRandomAccessFile(MultipartFileParam param) throws IOException {
    	
    	return distributionBase.uploadFileRandomAccessFile(param);
    }

    public void uploadFileByMappedByteBuffer(MultipartFileParam param) throws IOException {
        String fileName = param.getName();
        String uploadDirPath = finalDirPath +"//"+param.getFlag();
        String tempFileName = fileName + "_tmp";
        File tmpDir = new File(uploadDirPath);
        File tmpFile = new File(uploadDirPath, tempFileName);
        if (!tmpDir.exists()) {
            tmpDir.mkdirs();
        }
        //璇诲啓妯″紡
        //读写模式
        try (RandomAccessFile tempRaf = new RandomAccessFile(tmpFile, "rw");
             FileChannel fileChannel = tempRaf.getChannel()) {

            // 计算写入偏移量
            long offset = param.getChunkSize() * param.getIndex();
            byte[] fileData = param.getFile().getBytes();

            // 映射文件
            MappedByteBuffer mappedByteBuffer = fileChannel.map(FileChannel.MapMode.READ_WRITE, offset, fileData.length);

            // 写入数据
            mappedByteBuffer.put(fileData);

            // 强制将数据写入文件系统
            mappedByteBuffer.force();
        }
    }
    /**
     * 鏂囦欢閲嶅懡鍚嶆嫹璐�
     *
     * @param toBeRenamed   灏嗚淇敼鍚嶅瓧鐨勬枃浠�
     * @param toFileNewName 鏂扮殑鍚嶅瓧
     * @return
     * @throws IOException 
     */
    public File copyTmepFile(File toBeRenamed,  String path) throws IOException {
        //妫�鏌ヨ閲嶅懡鍚嶇殑鏂囦欢鏄惁瀛樺湪锛屾槸鍚︽槸鏂囦欢
    	return distributionBase.copyTmepFile(toBeRenamed,   path);
    }
    public String getFileMD5(File file) throws FileNotFoundException {
        String value = null;
        FileInputStream in = new FileInputStream(file);
        MappedByteBuffer byteBuffer = null;
        try {
            byteBuffer = in.getChannel().map(FileChannel.MapMode.READ_ONLY, 0, file.length());
            MessageDigest md5 = MessageDigest.getInstance("MD5");
            md5.update(byteBuffer);
            BigInteger bi = new BigInteger(1, md5.digest());
            value = bi.toString(16);
            if (value.length() < 32) {
                value = "0" + value;
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (null != in) {
                try {
                    in.getChannel().close();
                    in.close();
                } catch (IOException e) {
                    logger.error("get file md5 error!!!", e);
                }
            }
            if (null != byteBuffer) {
                freedMappedByteBuffer(byteBuffer);
            }
        }
        return value;
    }

    /**
     * 鍦∕appedByteBuffer閲婃斁鍚庡啀瀵瑰畠杩涜璇绘搷浣滅殑璇濆氨浼氬紩鍙慾vm crash锛屽湪骞跺彂鎯呭喌涓嬪緢瀹规槗鍙戠敓
     * 姝ｅ湪閲婃斁鏃跺彟涓�涓嚎绋嬫寮�濮嬭鍙栵紝浜庢槸crash灏卞彂鐢熶簡銆傛墍浠ヤ负浜嗙郴缁熺ǔ瀹氭�ч噴鏀惧墠涓�鑸渶瑕佹 鏌ユ槸鍚﹁繕鏈夌嚎绋嬪湪璇绘垨鍐�
     *
     * @param mappedByteBuffer
     */
    public void freedMappedByteBuffer(final MappedByteBuffer mappedByteBuffer) {
//        try {
//            if (mappedByteBuffer == null) {
//                return;
//            }
//
//            mappedByteBuffer.force();
//            AccessController.doPrivileged(new PrivilegedAction<Object>() {
//                @Override
//                public Object run() {
//                    try {
//                        Method getCleanerMethod = mappedByteBuffer.getClass().getMethod("cleaner", new Class[0]);
//                        getCleanerMethod.setAccessible(true);
//                        sun.misc.Cleaner cleaner = (sun.misc.Cleaner) getCleanerMethod.invoke(mappedByteBuffer,
//                                new Object[0]);
//                        cleaner.clean();
//                    } catch (Exception e) {
//                        logger.error("clean MappedByteBuffer error!!!", e);
//                    }
//                    logger.info("clean MappedByteBuffer completed!!!");
//                    return null;
//                }
//            });
//
//        } catch (Exception e) {
//            e.printStackTrace();
//        }
    }

	public File mergeTempFile(HttpServletRequest request,String path) throws IOException {
		 String fileName = request.getParameter("name");
	     String tempDirPath = finalDirPath;
	     String tempFileName =  request.getParameter("flag") + "_tmp";
	     File tmpFile = new File(tempDirPath, tempFileName);
	     //鍏ㄩ儴瀹屾垚鍚庝慨鏀逛复鏃舵枃浠跺悕绉�
		 return copyTmepFile(tmpFile,  path);
	}

}
