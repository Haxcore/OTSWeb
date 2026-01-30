package com.supcon.mainFrame.server;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.locks.ReentrantLock;

import org.springframework.stereotype.Component;

import com.alibaba.fastjson.JSONArray;

@Component
public class CacheManger {

	private Map<String, JSONArray> userMenuMap = new HashMap<String, JSONArray>();
	
    private static ReentrantLock lock=new ReentrantLock();//保护userMenuMap的锁

	public void addUserMenu(String str, JSONArray  menu)
	{
		try {
    		lock.lock();
    		userMenuMap.put(str,  menu);
     	} catch (Exception e) {
    		e.printStackTrace();
    	} finally{
    		lock.unlock();
    	}
	}
	
	
	public void clear()
	{
		try {
    		lock.lock();
    		userMenuMap.clear();
     	} catch (Exception e) {
    		e.printStackTrace();
    	} finally{
    		lock.unlock();
    	}
	}
	
	public JSONArray getUserMenu(String user )
	{
		try {
			lock.lock();
			if(userMenuMap.containsKey(user))
			{
				return userMenuMap.get(user);
			}
			return null;
		} catch (Exception e) {
			e.printStackTrace();
		} finally{
			lock.unlock();
		}
		return null;
	}
}
