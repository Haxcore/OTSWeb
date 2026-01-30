package com.supcon.trainWeb.JobTask.Impl;

import com.supcon.Mediator.IMediator;
import com.supcon.commonResource.CommonHelper;
import com.supcon.commonResource.Dao.Impl.BaseDaoNoGenericsImp;
import com.supcon.commonResource.JobTask.JobTaskBase;
import com.supcon.commonResource.JobTask.enumClass.ScheduleEnum;
import com.supcon.trainWeb.Entity.Examination;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.Duration;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * 每天零点删除没有创建完成的简易考试
 */
public class DeleteEasyExamJobTask extends JobTaskBase {

    public static final Logger LOGGER = LogManager.getLogger(DeleteEasyExamJobTask.class);

    public DeleteEasyExamJobTask(BaseDaoNoGenericsImp dao) {
        super(dao);
    }

    @Autowired
    public IMediator mediator;

    // 调度方式，子类重写该方法
    @Override
    public ScheduleEnum getScheduleStyle() {
        return ScheduleEnum.zeroschedule;
    }

    private static volatile boolean state = false;

    public static synchronized  boolean getState() {
        return state;
    }

    public static synchronized  void setState(boolean param) {
        state= param;
    }

    @Override
    public boolean run() {
        try (Session session = dao.openSession()) {
            Transaction transaction = session.beginTransaction();
            // 简易考试且未创建完成
            // 判断创建时间与当前时间是否间隔两小时以上
            List<Examination> examinationList = dao.findByHQL(session, "from Examination as E where E.isEasyTrainBasic = 0", Examination.class);
            Date currentTime = new Date();
            for (Examination examination : examinationList) {
                // MySQL获取当前时间可能与系统时间不同
                Date createTime = examination.getCreateDate();
                // 当前时间 - 创建时间
                Duration duration = Duration.between(createTime.toInstant(), currentTime.toInstant());
                if (duration.toHours() < 2) {
                    continue;
                }
                examination.forceDelete(session, dao, mediator);
                dao.delete(session, examination);
            }
            try {
                transaction.commit();
                LOGGER.info("DeleteEasyExamJobTask at:" + CommonHelper.currentFormatTime(null) + " succeed! ");
            } catch (Exception e) {
                LOGGER.error("DeleteEasyExamJobTask at:" + CommonHelper.currentFormatTime(null) + "failed, exception is " + e.getMessage());
                transaction.rollback();
            }

        } catch (Exception e) {
            e.printStackTrace();
            LOGGER.error(e.getMessage());
        }

        return false;
    }

}
