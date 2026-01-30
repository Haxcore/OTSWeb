package com.supcon.commonResource.util;

import org.hibernate.Session;
import com.supcon.commonResource.Dao.BaseDaoNoGenerics;

public interface RedisCallBackParamsInterface {

	Object doQueryDB(BaseDaoNoGenerics dao,Session session);
	 
}
