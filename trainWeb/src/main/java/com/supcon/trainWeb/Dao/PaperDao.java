package com.supcon.trainWeb.Dao;


import com.supcon.commonResource.Dao.Impl.BaseDaoNoGenericsImp;
import com.supcon.trainWeb.Entity.ExaminationPaper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import javax.servlet.http.HttpServletRequest;
import java.util.List;
 

 
@Repository
public class PaperDao{

	@Autowired
	private BaseDaoNoGenericsImp dao;
	
	public int queryPapersRepository(int row,int start,List<ExaminationPaper> papers, HttpServletRequest request) {
		
		String typeId=request.getParameter("typeId")!=null&&request.getParameter("typeId").isEmpty()?null:request.getParameter("typeId");
		String name=request.getParameter("paperName")!=null&&request.getParameter("paperName").isEmpty()?null:request.getParameter("paperName");	
		String code=request.getParameter("paperCode")!=null&&request.getParameter("paperCode").isEmpty()?null:request.getParameter("paperCode");

		
		String order = "";
		if(request.getParameter("sidx")!=null) {
			if(request.getParameter("sidx").equals("name")) {
				order=" order by name " + request.getParameter("sord").toString();
			}else if(request.getParameter("sidx").equals("createtime")) {
				order=" order by createTime " + request.getParameter("sord").toString();
			}else if(request.getParameter("sidx").equals("code")) {
				order=" order by code " + request.getParameter("sord").toString();
			} else if (request.getParameter("sidx").equals("create")) {
				order = " order by creater.userName " + request.getParameter("sord");
			}

		}
		String hql="from ExaminationPaper where templateFlag is not null and templateFlag=true"
		+(typeId==null?"":" and paperCommType.id=?0")
		+(name==null?"":" and name like \'%"+name+"%\'")
		+(code==null?"":" and code like \'%"+code+"%\'");
		
		papers.addAll(dao.findPartPageByHQL(dao.getSession(),hql+order,ExaminationPaper.class,start,row,typeId));
		
		Object obj=dao.findCountByHQL(dao.getSession(),"select count(*) "+hql,typeId);
		
		int total=Integer.parseInt(obj.toString());
		
		return total;
	}
}
