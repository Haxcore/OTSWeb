package com.supcon.organizeWeb.JobTask.Impl;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.locks.ReentrantLock;

import com.alibaba.fastjson.JSONArray;
import com.sinopec.siam.provisioning.entity.EventType;

import com.supcon.commonResource.JobTask.JobTaskBase;
import com.supcon.commonResource.JobTask.enumClass.ScheduleEnum;

public class YSYBatchSysnUserTask extends JobTaskBase{

	public YSYBatchSysnUserTask() {
	}
	//调度方式,子类重写该方法
	@Override
	public ScheduleEnum getScheduleStyle(){
		return ScheduleEnum.five_minutes_schedule;
	}

	private static volatile Map<String,JSONArray> taskList = new HashMap<String,JSONArray>();

	private static  YSYBatchSysnUserTask cm = new YSYBatchSysnUserTask();//懒汉模式
	private static ReentrantLock lock=new ReentrantLock();//保护cacheMap的锁


	public static YSYBatchSysnUserTask getInstance() {
		return cm;
	}

	public boolean addTask(JSONArray r){
		boolean flag = false;
		try {
			lock.lock();
			taskList.put(UUID.randomUUID().toString(),r);
			flag = true;
		} catch (Exception e) {
			e.printStackTrace();
		} finally{
			lock.unlock();
		}
		return flag;
	}

	public boolean delTask(String rkey){
		boolean flag = false;
		try {
			lock.lock();
			for(String key : taskList.keySet()) {
				if(key.equals(rkey)) {
					taskList.remove(rkey);
					break;
				}	
			}
			 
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

			for(String key : taskList.keySet()) {
				JSONArray userArray = taskList.get(key);

				YSYSynOrgTask.getInstance().processOrgResponse(userArray.toJSONString(),EventType.ACCOUNT_MODIFIED.toString());

				delTask(key);

				break;
			}

		}   
		return false;//常驻任务
	}
}
