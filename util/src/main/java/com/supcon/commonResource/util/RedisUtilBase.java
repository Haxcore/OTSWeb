package com.supcon.commonResource.util;

import java.io.IOException;
import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.Cursor;
import org.springframework.data.redis.core.RedisCallback;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ScanOptions;
import org.springframework.stereotype.Component;

import com.supcon.commonResource.GlobalInfo;
import com.supcon.commonResource.Dao.Impl.BaseDaoNoGenericsImp;

@Component
public class RedisUtilBase {
	static public long ONEMINUTE=1000L*60;
	static public long ONEWEEK=1000L*60*60*24*7;
	static public long TEN_ONEDAY=1000L*60*60*24*10; //10天
	static public long ONEDAY=1000L*60*60*24;
	static public long THREEDAY=3000L*60*60*24;
	static public long ONE_MONTH=1000L*60*60*24*30; //30天
		
	@Autowired
	private RedisTemplate<String, String> redisTemplate;
	public RedisTemplate<String, String> getRedisTemplate() {
		return redisTemplate;
	}

	//创建键关联，key，关联refKey, 当refKey更新时，删除key，key相当于是value
	public void createRefKey(String refkey, String key)
	{
		redisTemplate.opsForSet().add(refkey, 
				key);
	}
	@Autowired
	private BaseDaoNoGenericsImp dao;
	public void setRedisTemplate(RedisTemplate<String, String> redisTemplate) {
		this.redisTemplate = redisTemplate;
	}
	public void delete (String key)
	{
		this.redisTemplate.delete(key);
	}

	public void deleteRefKey(String key)
	{
		for(String iter : this.redisTemplate.opsForSet().members(key))
		{
			redisTemplate.delete(iter);
		}
		this.redisTemplate.delete(key);
	}
	public void deleteByPrex(String model, String pattern)
	{
		 
		for(String iter : this.redisTemplate.keys(GlobalInfo.getAppID() +"_"+ model +"_" + pattern))
		{
			this.redisTemplate.delete(iter);
		}
	
	}
	public boolean lock(String strKey, String requiredid, long millisecond) 
	{
		String strLockKey = strKey +"_lock";
		 
		
		for(;;)
		{
			Boolean ret = this.redisTemplate.opsForValue().setIfAbsent(strLockKey, requiredid, millisecond, TimeUnit.MILLISECONDS);
		
			if(ret)
			{
				return true;
			}

			try {
				Thread.sleep(10);
			} catch (InterruptedException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			} 
			
		}
	}
	
	public void unlock(String strKey,String requiredid)
	{	
		String strLockKey = strKey +"_lock";
		if(requiredid.equals( 	this.redisTemplate.opsForValue().get(strLockKey)))
		{
		
			this.redisTemplate.delete(strLockKey);
		}
	}
	public BaseDaoNoGenericsImp getDao() {
		return dao;
	}
	public void setDao(BaseDaoNoGenericsImp dao) {
		this.dao = dao;
	}
	
	public boolean hasKey(String key) {
		return  key == null ? false : this.redisTemplate.hasKey(key);
	}
	
   //获取key关联键的set集合
	public Set<String> getRefKey(String key)
	{
		return this.redisTemplate.opsForSet().members(key);
	}
	
	//删除在 Redis 中的 Set（集合）中移除指定的成员
	public void deleteSetKey(String strKey,String key)
	{
		this.redisTemplate.opsForSet().remove(strKey, key);
	}
	
	
	//分页查询，以避免一次性返回过多数据导致的性能问题或内存过载
	public Set<String> getPaginatedKeys(String pattern, int pageSize, int pageNumber) {

		Set<String> keys = new HashSet<String>();
		int currentIndex = 0; // 当前索引，用于记录扫描到的总键的数量
		int totalKeys = 0; // 记录总键的数量

		// 生成扫描选项
		ScanOptions options = ScanOptions.scanOptions()
				.match(pattern) // 匹配模式
				.count(pageSize) // 一次获取的数量
				.build();

		// 执行 SCAN 命令
		Cursor<byte[]> cursor = redisTemplate.execute((RedisCallback<Cursor<byte[]>>) connection -> connection.scan(options));
		if (cursor != null) {
			// 首先遍历获取总键数量
			while (cursor.hasNext()) {
				cursor.next();
				totalKeys++;
			}
			try {
				cursor.close();
			} catch (IOException e1) {
				// TODO Auto-generated catch block
				e1.printStackTrace();
			} // 关闭 Cursor

			// 计算最大页码
			int maxPageNumber = (int) Math.ceil((double) totalKeys / pageSize);

			// 如果请求的页码超过最大页码，直接返回空列表
			if (pageNumber > maxPageNumber) {
				return keys; // 直接返回一个空的键列表
			}

			// 重新打开一个 Cursor 进行实际的数据提取
			cursor = redisTemplate.execute((RedisCallback<Cursor<byte[]>>) connection -> connection.scan(options));
			// 开始提取数据
			while (cursor.hasNext()) {
				byte[] nextKey = cursor.next();
				String key = (String) redisTemplate.getValueSerializer().deserialize(nextKey);

				if (key != null) {
					// 如果当前索引在目标页码范围内，添加到结果中
					if (currentIndex >= (pageNumber - 1) * pageSize && currentIndex < pageNumber * pageSize) {
						keys.add(key);
					}

					// 更新当前索引
					currentIndex++;

					// 如果已经获取到想要的页码的数据，退出循环
					if (keys.size() >= pageSize) {
						break; // 已经获取到当前页的所有数据，跳出
					}
				}
			}
			try {
				cursor.close();
			} catch (IOException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			} // 关闭 Cursor
		}

		return keys; // 返回获取的当前页数据
	}
}
