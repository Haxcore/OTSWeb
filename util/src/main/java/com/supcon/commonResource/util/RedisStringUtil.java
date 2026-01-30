package com.supcon.commonResource.util;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.hibernate.Session;
import org.springframework.data.redis.support.atomic.RedisAtomicLong;
import org.springframework.stereotype.Component;

import com.supcon.commonResource.Dao.BaseDaoNoGenerics;
import com.supcon.commonResource.Dao.Impl.BaseDaoNoGenericsImp;

@Component
public class RedisStringUtil extends RedisUtilBase {
	
	
	public static final Logger LOGGER = LogManager.getLogger(RedisStringUtil.class);

	//字符串是整型时，支持自增	
	public long incrementAndGet(String key)
	{
		RedisAtomicLong  counter = new RedisAtomicLong(key, this.getRedisTemplate().getConnectionFactory());
		
		return counter.incrementAndGet();
	}
	
	public long decrementAndGet(String key)
	{
		boolean isExist = getRedisTemplate().hasKey(key);//判断键是否存在
		
		if(!isExist) {
			return -1;
		}
		
		RedisAtomicLong  counter = new RedisAtomicLong(key, this.getRedisTemplate().getConnectionFactory());
		
		return counter.decrementAndGet();
	}
	
	public void set(String key, String value)
	{
		try{
			this.getRedisTemplate().opsForValue().set(key, value);
		}catch(Exception ex){
			LOGGER.error("RedisStringUtil set error ,the key is "+key +",value is "+value);
		}
	}
	public void set(String key, String value, long millisecond)
	{
		this.getRedisTemplate().opsForValue().set(key, value, millisecond, TimeUnit.MILLISECONDS);
	}
	public String get(String key,   RedisCallBackInterface callback)
	{
		return key != null ? this.get(key, -1, callback) : null; 
	}
	public String get(String key)
	{
		try{
		return key != null ?  this.getRedisTemplate().opsForValue().get(key) : null;
		}catch(Exception ex){
			ex.printStackTrace();
			LOGGER.error("RedisStringUtil get error ,the key is "+key +",exception message is "+ex.getMessage());
		}
		return "";
	}
	
	//获取指定格式胡所有key
	public Set<String> getPatternAllKeys(String key)
	{
		return key != null ?  this.getRedisTemplate().keys(key) : new HashSet<String>();
	}
	
	public String get(String key, long millisecond, RedisCallBackInterface callback)
	{
		
		if(key == null) {
			return null;
		}
		
		String strValue = this.getRedisTemplate().opsForValue().get(key);
		if(strValue == null)
		{
			String strid = UUID.randomUUID().toString();
			
			if(this.lock(key,strid, 600000)) //600s
			{
				
				 strValue = this.getRedisTemplate().opsForValue().get(key);
				
				 if(strValue != null)
				 {
					 this.unlock(key,strid);
					 return strValue;
				 }
				String strTemp = String.valueOf(  callback.doQueryDB(this.getDao()));
				
				if(millisecond != -1)
				{
					this.set(key, strTemp, millisecond );
				}
				else
				{
					this.set(key, strTemp);
				}
				this.unlock(key,strid);
				return strTemp;
			}
			
		}
		 
		
		return strValue;
	}
	
	public String get(String key, long millisecond, RedisCallBackParamsInterface callback,BaseDaoNoGenerics dao,Session session)
	{
		if(key == null) {
			return null;
		}
		
		String strValue = this.getRedisTemplate().opsForValue().get(key);
		if(strValue == null)
		{
			String strid = UUID.randomUUID().toString();
			
			if(this.lock(key,strid, 600000)) //600s
			{
				
				 strValue = this.getRedisTemplate().opsForValue().get(key);
				
				 if(strValue != null)
				 {
					 this.unlock(key,strid);
					 return strValue;
				 }
				 
				 BaseDaoNoGenerics idao=dao;
				 Session isession = session;
				 if(idao == null) {
					 idao=this.getDao();
				 }
				 
				 if(isession == null) {
					 isession=((BaseDaoNoGenericsImp )idao).getSession();
				 }
				 
				String strTemp =String.valueOf(  callback.doQueryDB(idao,isession));
				
				if(millisecond != -1)
				{
					this.set(key, strTemp, millisecond );
				}
				else
				{
					this.set(key, strTemp);
				}
				this.unlock(key,strid);
				return strTemp;
			}
			
		}
		 
		
		return strValue;
	}

	
}
