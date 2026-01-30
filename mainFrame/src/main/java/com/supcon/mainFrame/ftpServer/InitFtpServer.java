package com.supcon.mainFrame.ftpServer;
import javax.annotation.PostConstruct;

import org.apache.ftpserver.FtpServer;
import org.apache.ftpserver.ftplet.FtpException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

/**
 * 初始化ftp服务器
 */
@Component
public class InitFtpServer{

    public static final Logger log = LoggerFactory.getLogger(InitFtpServer.class);

    @Autowired
    private FtpServer server;

    @PostConstruct
    public void run() throws Exception {
        try {
            server.start();
            log.info("OTSFtp: ftp server start success ");
        } catch (FtpException e) {
            e.printStackTrace();
            log.error("OTSFtp: ftp server start error {}", e);

        }
    }
}
