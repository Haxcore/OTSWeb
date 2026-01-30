package com.supcon.authorityWeb.Dao;

import java.util.List;

import com.supcon.authorityObj.Entity.AuthorityItem;
import com.supcon.commonResource.Dao.BaseDao;

public interface AuthorityItemDao extends BaseDao<AuthorityItem> {

	List queryByHql();
	 List findAllAuthorityItemCode(String hql);
}
