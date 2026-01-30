package com.supcon.commonResource.util;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;


@Component
public class SessionManagerRedisImpl implements SessionManager {

    private static final String SESSION_PREFIX = "SessionManagerRedisImpl:";

    @Autowired
    private RedisStringUtil redisStringUtil;

    
    public RedisStringUtil getRedisStringUtil() {
		return redisStringUtil;
	}

    public void setRedisStringUtil(RedisStringUtil redisStringUtil) {
		this.redisStringUtil = redisStringUtil;
	}

	@Override
    public synchronized void addSession(String username) {
        String key = getSessionKey(username);
        String value = getRedisStringUtil().get(key);
        Integer sessionCount = StringUtils.isNotBlank(value) ? Integer.parseInt(value) : null;
        if (sessionCount != null) {
        	getRedisStringUtil().incrementAndGet(key);
        } else {
        	getRedisStringUtil().set(key, "1",RedisUtilBase.ONEMINUTE);
        }
    }

    @Override
    public synchronized void removeSession(String username) {
        String key = getSessionKey(username);
        String value = getRedisStringUtil().get(key);
        Integer sessionCount = StringUtils.isNotBlank(value) ? Integer.parseInt(value) : null;
        if (sessionCount != null && sessionCount > 0) {
        	getRedisStringUtil().decrementAndGet(key);
        }
    }

    @Override
    public synchronized boolean isSessionActive(String username) {
        String key = getSessionKey(username);
        String value = getRedisStringUtil().get(key);
        Integer sessionCount = StringUtils.isNotBlank(value) ? Integer.parseInt(value) : null;
        return sessionCount != null && sessionCount > 0;
    }

    @Override
    public synchronized int getActiveSessionCount(String username) {
        String key = getSessionKey(username);
        String value = getRedisStringUtil().get(key);
        Integer sessionCount = StringUtils.isNotBlank(value) ? Integer.parseInt(value) : null;
        return sessionCount != null ? sessionCount : 0;
    }

    private String getSessionKey(String username) {
        return SESSION_PREFIX + username;
    }
}
