package com.supcon.commonResource.Entity;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

public class RequestResultMap {
	static	public Map<String, String > resultDic  = new HashMap<String, String>();
    static  public Lock lock = new ReentrantLock();   
    
    static public void updateResult(String key, String value)
    {
    	lock.lock();
    	
    	resultDic.put(key, value);
    	
    	lock.unlock();
    }
    
    
    static public void createtResult(String key)
    {
    	lock.lock();
    	
    	resultDic.put(key, "");
    	
    	lock.unlock();
    }
    
    static public String getResult(String key)
    {
    	String ret = "";
    	lock.lock();
    	
    	ret =	resultDic.get(key);
    	resultDic.remove(key);
    	
    	lock.unlock();
    	
    	return ret;
    }
}
