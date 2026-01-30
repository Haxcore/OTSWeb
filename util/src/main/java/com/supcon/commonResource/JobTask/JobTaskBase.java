package com.supcon.commonResource.JobTask;

import com.supcon.commonResource.CommonHelper;
import com.supcon.commonResource.Dao.Impl.BaseDaoNoGenericsImp;
import com.supcon.commonResource.JobTask.enumClass.ScheduleEnum;
import com.supcon.commonResource.util.RedisStringUtil;

import java.sql.Timestamp;
import java.util.ResourceBundle;


public class JobTaskBase {

	public BaseDaoNoGenericsImp dao;
	public JobTaskBase(BaseDaoNoGenericsImp dao){
		this.dao=dao;
	}
	public JobTaskBase(){
	}
	public RedisStringUtil redisStringUtil;
	public JobTaskBase(RedisStringUtil redisStringUtil) {
		this.redisStringUtil = redisStringUtil;
	}


	//调度方式,子类重写该方法
	protected ScheduleEnum getScheduleStyle(){
		return null;
	}

	private Timestamp next=null;//设置下次执行该任务时的时间

	
	private ResourceBundle bundle=ResourceBundle.getBundle("config");//配置文件名
	private String sendDelay= bundle.getString("email.sendDelay");
	private long delay=(sendDelay != null && !sendDelay.isEmpty()) ? Long.parseLong(sendDelay): 60000;			
	
	//开始调度
	public boolean startSchedule(){	
		if(next == null){
			switch(getScheduleStyle()){
				case zeroschedule : {//零点调度
					next=CommonHelper.getZeroTimeStamp(-1);//当前时间的第二天零点零分零秒时间
					break;
				}
				case sendmailschedule : {//邮件发送定时调度
					next=new Timestamp(System.currentTimeMillis()+delay);//当前时间加上定时秒
					break;
				}
				case fiveschedule : {//五秒调度
					next=new Timestamp(System.currentTimeMillis()+5000);//当前时间加上定时秒
					break;
				}
				case one_minute_schedule : {    // 1分钟调度
					next = new Timestamp(System.currentTimeMillis() + 60 * 1000);
					break;
				}
				case five_minutes_schedule : {//5分钟调度
					next=new Timestamp(System.currentTimeMillis()+5*60*1000);//当前时间加上定时秒
					break;
				}
				case ten_minutes_schedule : {//十分钟调度
					next=new Timestamp(System.currentTimeMillis()+10*60*1000);//当前时间加上定时秒
					break;
				}
				case twenty_minutes_schedule : {//二十分钟调度
					next=new Timestamp(System.currentTimeMillis()+20*60*1000);//当前时间加上定时秒
					break;
				}
				case thirty_minutes_schedule : {//30分钟调度
					next=new Timestamp(System.currentTimeMillis()+30*60*1000);//当前时间加上定时秒
					break;
				}
				case one_week_schedule: {    // 每周调度
					next = new Timestamp(System.currentTimeMillis() + 7 * 24 * 60 * 60 * 1000);
					break;
				}
				case one_hour_schedule: {    // 一小时调度
					next = new Timestamp(System.currentTimeMillis() +  60 * 60 * 1000);
					break;
				}
				case three_hours_schedule: {    // 三小时调度
					next = new Timestamp(System.currentTimeMillis() + 3* 60 * 60 * 1000);
					break;
				}
				default: break;
			}
			return false;
		}else{//时间不为空，则判断是否到达调度时间
			Timestamp nowTS=new Timestamp(System.currentTimeMillis());//当前时间
			/*long differ=nowTS.getTime() - next.getTime();
			if(differ >= 0 && differ<1000){*///时间可能恰好00:00:00.000,允许1秒内的误差
			if(nowTS.equals(next) || nowTS.after(next)){//当前时间等于或晚于下一步调度的时间，则开始执行该任务
				//设置下一步的调度时间
				switch(getScheduleStyle()){
					case zeroschedule : {//零点调度
						next=CommonHelper.getZeroTimeStamp(next,-1);//当前next时间的第二天零点零分零秒时间
						break;
					}
					case sendmailschedule : {//邮件发送定时调度
						next=new Timestamp(next.getTime()+delay);//当前时间加上定时秒
						break;
					}
					case fiveschedule : {//五秒调度
						next=new Timestamp(next.getTime()+5000);//当前时间加上定时秒
						break;
					}
					case one_minute_schedule : {    // 1分钟调度
						next = new Timestamp(System.currentTimeMillis() + 60 * 1000);
						break;
					}
					case five_minutes_schedule : {//5分钟调度
						next=new Timestamp(next.getTime()+5*60*1000);//当前时间加上定时秒
						break;
					}
					case ten_minutes_schedule : {//十分钟调度
						next=new Timestamp(next.getTime()+10*60*1000);//当前时间加上定时秒
						break;
					}
					case twenty_minutes_schedule : {//二十分钟调度
						next=new Timestamp(next.getTime()+20*60*1000);//当前时间加上定时秒
						break;
					}
					case thirty_minutes_schedule : {//30分钟调度
						next=new Timestamp(next.getTime()+30*60*1000);//当前时间加上定时秒
						break;
					}
					case one_week_schedule: {    // 每周调度
						next = new Timestamp(next.getTime() + 7 * 24 * 60 * 60 * 1000);
						break;
					}
					case one_hour_schedule: {    // 1小时调度
						next = new Timestamp(next.getTime() +  60 * 60 * 1000);
						break;
					}
					case three_hours_schedule: {    // 三小时调度
						next = new Timestamp(next.getTime() + 3* 60 * 60 * 1000);
						break;
					}
					default: break;
				}
				boolean ret =false;
				try
				{
					ret = run();
				}
				catch(Exception ep)
				{
					ep.printStackTrace();
				}
				return ret;
			}else{//未达到调度时间
				return false;
			}
		}
	}

	//执行线程方法，子类重写该方法
	protected boolean run(){		
		return false;
	}

}
