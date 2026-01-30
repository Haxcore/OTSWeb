package com.supcon.authorityWeb.cache;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.locks.ReentrantLock;

/**
 * 缓存管理类
 * 
 * @author chenzhuo
 * 
 */
public class CacheMgr {

    @SuppressWarnings("rawtypes")
	private static volatile Map cacheMap = new HashMap();
    private static  CacheMgr cm = new CacheMgr();//懒汉模式
    private static ReentrantLock lock=new ReentrantLock();//保护cacheMap的锁

    // 构造方法
    private CacheMgr() {
    }

    public static CacheMgr getInstance() {
    	/*if (cm == null) {
    		lock.lock();
    		if (cm == null) {			
    			cm = new CacheMgr();
    		}
    		lock.unlock();
    	}*/
    	return cm;
    }

    /**
     * 增加缓存
     * 
     * @param key
     * @param value
     * @param ccm
     * 缓存对象
     * @return
     */
    @SuppressWarnings("unchecked")
    public boolean addCache(Object key, Object value) {		
    	boolean flag = false;
    	try {
    		lock.lock();
    		cacheMap.put(key, value);
    		flag = true;
    	} catch (Exception e) {
    		e.printStackTrace();
    	} finally{
    		lock.unlock();
    	}
    	return flag;
    }

    /**
     * 获取缓存实体
     */
    public Object getValue(String key) {

    	try {
    		lock.lock();
    		Object ob = cacheMap.get(key);
    		if (ob != null) {
    			return ob;
    		} else {
    			return null;
    		}
    	} catch (Exception e) {
    		e.printStackTrace();
    	} finally{
    		lock.unlock();
    	}
    	return null;


    }

    /**
     * 获取缓存数据的数量
     * 
     * @return
     */
    public int getSize() {
        return cacheMap.size();
    }

    /**
     * 删除缓存
     * 
     * @param key
     * @return
     */
    public boolean removeCache(Object key) {
    	boolean flag = false;
    	try {
    		lock.lock();
    		cacheMap.remove(key);
    		flag = true;
    	} catch (Exception e) {
    		e.printStackTrace();
    	} finally{
    		lock.unlock();
    	}
    	return flag;
    }
    
    /**
     * 清空缓存容器
     * 
     * @return
     */
    public boolean clearAll() {
    	boolean flag = false;
    	try {
    		lock.lock();
    		cacheMap.clear();
    		flag = true;
    	} catch (Exception e) {
    		e.printStackTrace();
    	} finally{
    		lock.unlock();
    	}
    	return flag;
    }

}
