package com.supcon.commonResource.util;

import com.sun.star.document.UpdateDocMode;
import com.supcon.commonResource.GlobalInfo;
import org.apache.commons.lang3.StringUtils;
import org.artofsolving.jodconverter.OfficeDocumentConverter;
import org.artofsolving.jodconverter.office.DefaultOfficeManagerConfiguration;
import org.artofsolving.jodconverter.office.OfficeManager;
import org.artofsolving.jodconverter.office.OfficeUtils;
import org.artofsolving.jodconverter.util.PlatformUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import javax.annotation.PreDestroy;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.Charset;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;

/**
 * 创建文件转换器
 *
 */
@Component
public class ConverterUtils {

    private final Logger logger = LoggerFactory.getLogger(ConverterUtils.class);

//    @Value("${office.home}")
//    String officeHome;
//    OpenOfficeConnection connection;
    OfficeManager officeManager;

    @Autowired
    public GlobalInfo globalInfo;
    
    @PostConstruct
    public void initOfficeManager() throws IOException {

    	try {
            //获取配置文件中的端口号
            int port=globalInfo.getOfficeConvertPort();

            File file=new File(ConverterUtils.class.getResource("").getPath());

            String defaultPath=file.getPath().substring(0, file.getPath().indexOf(File.separator+"WEB-INF"));

            String officeHome = OfficeUtils.getDefaultOfficeHome(defaultPath).getAbsolutePath();
            if (StringUtils.isBlank(officeHome)) {
                throw new RuntimeException("Office components are not found, please confirm whether the 'office.home' configuration is wrong");
            }
            //关闭可能存在的重命名进程
            if (PlatformUtils.isWindows()) {
                boolean killOffice = killProcess("soffice.bin");
                if (killOffice) {
                    logger.warn("A running office process is detected and the process has been automatically terminated");
                }
            }
            try {
                DefaultOfficeManagerConfiguration configuration = new DefaultOfficeManagerConfiguration();

                //设置服务名
                configuration.setOfficeHome(officeHome);
                //设置端口号
                configuration.setPortNumber(port);
                // 设置任务执行超时为5分钟
                configuration.setTaskExecutionTimeout(1000 * 60 * 5L);
                // 设置任务队列超时为24小时
                //configuration.setTaskQueueTimeout(1000 * 60 * 60 * 24L);
                officeManager = configuration.buildOfficeManager();
                officeManager.start();
            } catch (Exception e) {
                logger.error("Failed to start the office component, please check whether the office component is available");
                //throw e;//暂时无法解决linux上soffice进程关闭不掉的问题
            }
        } catch (Exception e) {
            throw new RuntimeException("Office components are not found, please confirm whether the 'office.home' configuration is wrong");
        }
    }

    public OfficeDocumentConverter getDocumentConverter() {
        OfficeDocumentConverter converter = new OfficeDocumentConverter(officeManager, new ControlDocumentFormatRegistry());
        converter.setDefaultLoadProperties(getLoadProperties());
        return converter;
    }

    private Map<String,?> getLoadProperties() {
        Map<String,Object> loadProperties = new HashMap<>(10);
        loadProperties.put("Hidden", true);
        loadProperties.put("ReadOnly", true);
        loadProperties.put("UpdateDocMode", UpdateDocMode.QUIET_UPDATE);
        loadProperties.put("CharacterSet", Charset.forName("UTF-8").name());
        return loadProperties;
    }

    private boolean killProcess(String processName) {
        boolean flag = false;
        Properties props = System.getProperties();
        try {
            if (props.getProperty("os.name").toLowerCase().contains("windows")) {
                Process p = Runtime.getRuntime().exec("cmd /c tasklist ");
                ByteArrayOutputStream baos = new ByteArrayOutputStream();
                InputStream os = p.getInputStream();
                byte b[] = new byte[256];
                while (os.read(b) > 0) {
                    baos.write(b);
                }
                String s = baos.toString();
                if (s.indexOf(processName) >= 0) {
                    Runtime.getRuntime().exec("taskkill /im " + processName + " /f");
                    flag = true;
                } else {
                    flag = false;
                }
            } else {
                Process p = Runtime.getRuntime().exec(new String[]{"sh","-c","ps -ef | grep " + processName});
                ByteArrayOutputStream baos = new ByteArrayOutputStream();
                InputStream os = p.getInputStream();
                byte b[] = new byte[256];
                while (os.read(b) > 0) {
                    baos.write(b);
                }
                String s = baos.toString();
                if (StringUtils.ordinalIndexOf(s, processName, 3) > 0) {
                    String[] cmd ={"sh","-c","kill -15 `ps -ef|grep " + processName + "|awk 'NR==1{print $2}'`"};
                    Runtime.getRuntime().exec(cmd);
                    flag = true;
                } else {
                    flag = false;
                }
            }
        } catch (IOException e) {
            logger.error("Detect abnormal office process", e);
        }
        return flag;
    }
    //关闭spring容器后调用方法
    @PreDestroy 
    public void destroyOfficeManager(){
        if (null != officeManager && officeManager.isRunning()) {
            officeManager.stop();
        }
    }

}
