package com.supcon.trainWeb.Dao;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.supcon.commonResource.Dao.Impl.BaseDaoImpl;
import com.supcon.commonResource.Dao.Impl.BaseDaoNoGenericsImp;
import com.supcon.trainWeb.Entity.PanoTrainRepository;
import com.supcon.trainWeb.Entity.PanoramicTrain;

@Component
public class PanoramicTrainDao extends BaseDaoImpl<PanoramicTrain> {
	
	
	@Autowired
	private BaseDaoNoGenericsImp dao;
	
	//查询指定人员和指定培训id的培训列表
	public PanoTrainRepository getPanoTrainRepository(String userId,String pid) {

		List<PanoTrainRepository> list = dao.findByHQL(dao.getSession(),"from PanoTrainRepository where employee.id=?0 and panoramicTrain.id=?1",PanoTrainRepository.class,userId,pid);
		//数据库中存在多个，此处过滤掉
		if(list.size() > 1)
		{
			for(int i=1; i<list.size(); ++i)
			{
				dao.delete(	list.get(i));
			}

		}
		if(list.size() == 0)
		{
			return null;
		}
		return list.get(0);
	}
	
	//获取当前用户收藏培训列表
	public List<PanoTrainRepository> getListByUserId(String userId){
		
		List<PanoTrainRepository> qr=dao.findByHQL(dao.getSession(),"from PanoTrainRepository where employee.id=?0 and panoramicTrain.state = 1",PanoTrainRepository.class,userId);
		
		return qr;
	}
	
	//获取题库收藏状态
	public boolean getCollectionStatus(String pid,String eid) {
		long count=(long)dao.findCountByHQL(dao.getSession(), "select count(*) from PanoTrainRepository where panoramicTrain.id=?0 and employee.id=?1", pid,eid);
		if(count>0) {
			return true;
		}
		return false;
	}
	
	

}
