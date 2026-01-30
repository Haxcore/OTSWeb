package com.supcon.commonResource.util;

import com.supcon.commonResource.Dao.Impl.BaseDaoNoGenericsImp;

public interface RedisCallBackInterface {

	Object doQueryDB(BaseDaoNoGenericsImp dao);
		 
}
