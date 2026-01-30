package com.supcon.commonResource.JobTask.mail;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.locks.ReentrantLock;

import com.supcon.commonResource.Dao.Impl.BaseDaoNoGenericsImp;
import com.supcon.commonResource.Entity.EmailEntity;
import com.supcon.commonResource.JobTask.JobTaskBase;
import com.supcon.commonResource.JobTask.enumClass.ScheduleEnum;

public class SendEmailJobTask extends JobTaskBase{

	public SendEmailJobTask() {
	}
	//调度方式,子类重写该方法
	@Override
	public ScheduleEnum getScheduleStyle(){//零点调度
		return ScheduleEnum.sendmailschedule;
	}

	private static volatile List<EmailEntity> taskList = new ArrayList<EmailEntity>();

	private static  SendEmailJobTask cm = new SendEmailJobTask();//懒汉模式
	private static ReentrantLock lock=new ReentrantLock();//保护cacheMap的锁


	public static SendEmailJobTask getInstance() {
		return cm;
	}

	public boolean addEmailEntity(EmailEntity r){
		boolean flag = false;
		try {
			lock.lock();
			taskList.add(r);
			flag = true;
		} catch (Exception e) {
			e.printStackTrace();
		} finally{
			lock.unlock();
		}
		return flag;
	}

	public boolean delEmailEntity(EmailEntity r){
		boolean flag = false;
		try {
			lock.lock();
			taskList.remove(r);
			flag = true;
		} catch (Exception e) {
			e.printStackTrace();
		} finally{
			lock.unlock();
		}
		return flag;
	}

	@Override
	public boolean run(){
		if(taskList != null &&taskList.size() >0){
			EmailEntity entity=(EmailEntity) taskList.get(0);//发送集合中的第一份邮件
			if(entity != null ){
				if(JavaEmailSender.sendema(entity)){//发送成功，删除任务队列中的邮件类
					taskList.remove(entity);
				}else if(entity.getFailureSendTimes() >5 ){//发送失败，判断失败次数，若次数大于5，则认为目标邮件地址无法接受邮件删除该邮件类
					taskList.remove(entity);
				}
			}
		}   
		return false;//常驻任务
	}
}
