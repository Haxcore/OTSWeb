package com.supcon.commonResource.util;

import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
@Component
public class RedisListUtil  extends RedisUtilBase {

	public RedisListUtil()
	{
		
	}
	//start, end 闭区间
	//*end, -1 代表最后一个元素， 
	public List<String> get(String key, int millisecond, RedisCallBackInterface callback)
	{
		
		List<String> strValue = this.getRedisTemplate().opsForList().range(key, 0, -1);
		if(strValue.size() == 0)
		{
			String strid = UUID.randomUUID().toString();
			
			if(this.lock(key, strid, 600000)) // 600s
			{
				
				
				 strValue = this.getRedisTemplate().opsForList().range(key, 0, -1);
				
				 if(strValue.size() > 0)
				 {
					 this.unlock(key,strid);
					 return strValue;
				 }
				 List<String> strTemp = (List<String>)callback.doQueryDB(this.getDao());
				 if(strTemp != null &&  !strTemp.isEmpty()) {
					this.getRedisTemplate().opsForList().leftPushAll(key,strTemp );
				 }
					
				if(millisecond != -1)
				{
					this.getRedisTemplate().expire(key, millisecond, TimeUnit.MILLISECONDS);
				}
				 
				this.unlock(key,strid);
				return strTemp;
			}
			
		}
		
		return strValue; 
 
	}
	//start, end 闭区间
	//*end, -1 代表最后一个元素， 
	public List<String> get(String key, RedisCallBackInterface callback)
	{
		
		return get(  key, -1,   callback);
 
	}
}
