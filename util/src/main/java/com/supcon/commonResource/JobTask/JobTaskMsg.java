package com.supcon.commonResource.JobTask;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Timer;
import java.util.TimerTask;
import java.util.concurrent.locks.ReentrantLock;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

public class JobTaskMsg {

	private static volatile List<JobTaskBase> taskList = new ArrayList<JobTaskBase>();

	private static  JobTaskMsg cm = new JobTaskMsg();//懒汉模式
	private static ReentrantLock lock=new ReentrantLock();//保护cacheMap的锁

	public JobTaskMsg(){
	}

	public static JobTaskMsg getInstance() {
		return cm;
	}


	public boolean addJobTask(JobTaskBase r){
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

	public boolean delJobTask(JobTaskBase r){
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

	
	public void startTask(){
		Timer timer = new Timer();
		timer.schedule(new Task(), 1*1000,1*1000);//1秒钟执行一次
	}

	public class Task extends TimerTask {
		public void run(){
			Iterator<JobTaskBase> it=taskList.iterator();
			while(it.hasNext()){
				JobTaskBase rr= it.next();
				if(rr.startSchedule()){
					//it.remove();
					delJobTask(rr);
				}
			}
		}
	}
	
}
