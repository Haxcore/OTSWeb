package com.supcon.commonResource.util;

import org.springframework.stereotype.Component;

@Component
public class RedisSetUtil extends RedisUtilBase{
	
	public void put(String key, String value )
	{
		this.getRedisTemplate().opsForSet().add(key, value);
	}

}
