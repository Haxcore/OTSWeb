package com.supcon.commonResource.util;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import org.springframework.stereotype.Component;
@Component
public class RedisMapUtil extends RedisUtilBase {

	public boolean setKey(String key,  Map<Object, Object> mapValue )
	{
		 return this.setKey(key, mapValue, -1);
	}
	public Map<Object, Object> getHashMap(String key)
	{
		return  this.getRedisTemplate().opsForHash().entries(key);
	}
	public boolean setKey(String key,  Map<Object, Object> mapValue, long timeOut )
	{
		try
		{
			this.getRedisTemplate().opsForHash().putAll(key, mapValue);
	 
			if(timeOut != -1)
			{
				this.getRedisTemplate().expire(key, timeOut, TimeUnit.MILLISECONDS);
			}
			return true;
		}
		catch(Exception e)
		{
			return false;
		}
	}
	
}
