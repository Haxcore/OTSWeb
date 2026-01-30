package com.supcon.commonResource.util;

import java.util.Timer;
import java.util.TimerTask;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.supcon.commonResource.Dao.Impl.BaseDaoNoGenericsImp;

/**
 * 
 * @author chenzhuo
 * @apiNote 自定义的轮询任务类
 */
@Component
public class ScheduledTask {
	
	@Autowired
	private static BaseDaoNoGenericsImp dao;
	
	public BaseDaoNoGenericsImp getDao() {
		return dao;
	}
	public void setDao(BaseDaoNoGenericsImp dao) {
		this.dao = dao;
	}
	
	
	public interface CallBackInterface {
		boolean  doQueryDB(BaseDaoNoGenericsImp dao);		 
	}
	
	/**
	 * 
	 * @param callBack 定时执行的任务
	 * @param times 查询的次数
	 * @param period 每period秒查询一次
	 */
	public void runTask(CallBackInterface callBack,int times,int period ) {
 				
		Timer timer = new Timer();
		// 安排一个定时任务
		timer.schedule(new TimerTask() {
			
			int t=0;
		    public void run() {		    	
		    	if(++t > times) {
		    		// 取消定时任务
		    		timer.cancel();
		    		return;
		    	}
		    	
		    	// 任务代码
		    	boolean result =callBack.doQueryDB(dao);
		    	if(result) {//执行成功，结束任务
		    		timer.cancel();
		    		return;
		    	}
		    	
		    }
		}, 0,period*1000); // 每隔3秒执行一次任务
	}
	
	/**
	 * 
	 * @param callBack 定时执行的任务
	 * @param times 查询的次数
	 * @param period 每period秒查询一次
	 */
	public  void runOrderTask(CallBackInterface callBack,int times,int period ) {
 				
		ScheduledExecutorService executor = Executors.newSingleThreadScheduledExecutor();
        Object lock = new Object();

        Runnable task = new Runnable() {
            int t = 0;

            public void run() {
             synchronized (lock)
                {
                    if (++t > times) {
                        // 取消定时任务
                        executor.shutdownNow();
                        return;
                    }

                    // 任务代码
                    boolean result = callBack.doQueryDB(dao);
                    if (result) {// 执行成功，结束任务
                        executor.shutdownNow();
                        return;
                    }
                }
            }
        };
       // 每次调用创建一个新的 ScheduledExecutorService 实例，并将任务(task)提交给该实例执行。这样，每个请求都会拥有自己的单独线程池和任务，彼此之间不会相互干扰。
        executor.scheduleAtFixedRate(task, 0, period, TimeUnit.SECONDS);
	}


//	public static void main(String[] args) {
//	new ScheduledTask().runOrderTask((param)->{
//	    	System.out.println(System.currentTimeMillis());
//	    	return false;
//		},6,1);
//		 
//		System.out.println("over");
//	}

}
