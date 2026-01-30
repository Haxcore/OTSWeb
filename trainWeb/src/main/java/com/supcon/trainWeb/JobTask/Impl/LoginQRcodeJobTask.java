package com.supcon.trainWeb.JobTask.Impl;

import com.supcon.commonResource.GlobalInfo;
import com.supcon.commonResource.JobTask.JobTaskBase;
import com.supcon.commonResource.JobTask.enumClass.ScheduleEnum;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;

/**
 * 删除登录二维码
 */
public class LoginQRcodeJobTask extends JobTaskBase {

    private final Logger logger = LoggerFactory.getLogger(LoginQRcodeJobTask.class);

    // 调度方式
    @Override
    public ScheduleEnum getScheduleStyle() {
        return ScheduleEnum.one_week_schedule;
    }

    @Override
    public boolean run() {
        File file = new File(GlobalInfo.getUploadPath() + "/loginQRcode");
        if (file.isDirectory()) {
            File[] imgs = file.listFiles();
            if (imgs != null && imgs.length > 0) {
                for (File img : imgs) {
                    img.delete();
                    logger.info("Deleted file: " + img.getName());
                }
            } else {
                logger.info("No files exist in the folder.");
                return false;
            }
        } else {
            logger.error("File does not exist or is not a directory.");
            return false;
        }

        return false;
    }

}
