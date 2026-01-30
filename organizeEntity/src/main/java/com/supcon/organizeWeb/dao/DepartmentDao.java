package com.supcon.organizeWeb.dao;

import java.util.List;

import javax.servlet.http.HttpServletRequest;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import com.supcon.commonResource.LangHelper;
import com.supcon.commonResource.Dao.Impl.BaseDaoImpl;
import com.supcon.organizeEntity.Department;
 
@Component
public class DepartmentDao extends BaseDaoImpl<Department>{

	public static String RootId="root";
	 

}
