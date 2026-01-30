package com.supcon.trainWeb.Dao;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.supcon.commonResource.Dao.Impl.BaseDaoNoGenericsImp;
import com.supcon.commonResource.TableHelper;
import com.supcon.commonResource.util.RedisKeyFactory;
import com.supcon.commonResource.util.RedisListUtil;
import com.supcon.commonResource.util.RedisSetUtil;
import com.supcon.commonResource.util.RedisStringUtil;
import com.supcon.commonResource.util.RedisUtilBase;
import com.supcon.trainWeb.Entity.Question;
import com.supcon.trainWeb.Entity.QuestionRepository;
import org.apache.commons.lang3.StringUtils;
import org.hibernate.Session;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import javax.servlet.http.HttpServletRequest;
import java.util.ArrayList;
import java.util.List;

@Repository
public class PracticeDao{

	public PracticeDao() {
		
	}
	@Autowired
	private BaseDaoNoGenericsImp dao;
	@Autowired
	private RedisSetUtil redisSetUtil;
	//获取当前用户收藏题库列表
//	public List<QuestionRepository> getListByUserId(String userId){
//		
//		List<QuestionRepository> qr=dao.findByHQL(dao.getSession(),"from QuestionRepository where employee.id=?0",QuestionRepository.class,userId);
//		
//		return qr;
//	}
	//获取收藏的题库
	public Integer getCollectQuestionResByUserId(String userID,HttpServletRequest request, List<QuestionRepository> qrList){
		Integer nTotalCount = 0;
		
//		int nStartIndex = TableHelper.parseStartIndex(request);
//		int nRowsCount = TableHelper.parseRows(request);
		int nRowsCount = request.getParameter("pageSize") != null ?  Integer.parseInt(request.getParameter("pageSize")) : 
			(request.getParameter("rows") != null ?  Integer.parseInt(request.getParameter("rows")) :999);
		
		int nStartIndex = request.getParameter("current") != null   ? (Integer.parseInt(request.getParameter("current")) - 1) *nRowsCount: 
			(request.getParameter("page") != null ? (Integer.parseInt(request.getParameter("page")) - 1)*nRowsCount : 0);


		List<String> oFitlerList = new ArrayList<String>();
		oFitlerList.add("Q. employee.id=\'"+userID+"\'");
		
		String filterName=request.getParameter("name");
		if (StringUtils.isNotBlank(filterName)) {
			oFitlerList.add("(  (Q.name is  not null and Q.name like \'%"+filterName+"%\' ) or (Q.name is  null and Q.comm.name like \'%"+filterName+"%\' ) )");
		}
		
		String order="order by Q.updateTime desc ";
		 List<QuestionRepository> qrSource=dao.findByHQL(dao.getSession(),"from QuestionRepository  as Q "+TableHelper.buildfilter(oFitlerList, true) + order,QuestionRepository.class,nStartIndex,nRowsCount);
		 for(QuestionRepository qr :  qrSource ){
			 qrList.add(qr);
		 }
		 
		 nTotalCount = Integer.parseInt(dao.findCountByHQL("select count(*) from QuestionRepository  as Q "+TableHelper.buildfilter(oFitlerList, true)).toString());

		 
		return nTotalCount;
	}
	
	//获取当前题库的所有题目集合
	public List<Question> getListQuestionByComm(String comm){
		
		
		List<Question> qs=dao.findByHQL(dao.getSession(), "from Question where questionType_Enum=1 and questionCommType.id=?0 and hasRefOtherQuestion=0", Question.class, comm);
		
		return qs;
	};
	//获取当前题库的所有题目集合-缓存版
	public List<Question> getRedisListQuestionByComm(String comm,RedisListUtil redisListUtil){
		
		//当前集合key值
		String key = RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB,QuestionRepository.class.getSimpleName()
					,  comm+ "_QuestionList" );
		
		
		//计分题库关联key值--计分题库更新会删除该缓存
		this.redisSetUtil.createRefKey(RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB, Question.class.getName(), 
				"QuestionRepository" + comm), 
				key);
		
		List<String> qlist=redisListUtil.get(key
				,  (dao)->{
					List<Question> qs=dao.findByHQL(dao.getSession(), "from Question where questionType_Enum=1 and questionCommType.id=?0 and hasRefOtherQuestion=0", Question.class, comm);
					
					List<String> list = new ArrayList<String>();
					
					for(Question iter : qs)
					{
						JSONObject respon=iter.getJsonData();
						if(respon.containsKey("valid")){
							continue;
						}
						list.add(respon.toJSONString());
					}
					return list;
					
				});
		//缓存json字符串转换为题目对象集合
		List<Question> questionList = new ArrayList<Question>();
		for(String iter : qlist)
		{
			JSONObject temp = JSON.parseObject(iter);
			
			questionList.add(  Question.createFromJsonData(temp) );
		}
		
		return questionList;
	};
	//获取当前类型题库题目集合
	public List<Question> getListQuestionByCommPagination(String comm,int row,int page){
		
		List<Question> qs=dao.findPartPageByHQL(dao.getSession(), "from Question where questionType_Enum=1 and questionCommType.id=?0 and hasRefOtherQuestion=0",Question.class,page,row, comm);
		
		return qs;
	};
	//获取题库题目数量
	public Long getQuestionCountByComm(String comm) {
		
		String strKey = RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB, Question.class.getName(),"getQuestionCountByComm"+   comm);
		
		Long ret = Long.valueOf( redisStringUtil.get(strKey, RedisUtilBase.ONEWEEK,
				(dao)->{
					
					long qs=(long)dao.findCountByHQL(dao.getSession(), "select count(*) from Question where questionType_Enum=1 and questionCommType.id=?0 and hasRefOtherQuestion=0", comm);
					return String.valueOf(qs);// qs.toString();
					
				}
				));
		
		
		redisSetUtil.createRefKey(RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB, Question.class.getName(), "QuestionRepository"+comm), 
				strKey);
		
		
		return ret;
	}
	@Autowired
	private RedisStringUtil redisStringUtil;
	
	//获取题库收藏状态
	public boolean getCollectionStatus(String comm,String eid) {
	
		String strKey = RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB, QuestionRepository.class.getName(),"getCollectionStatus"+ comm+eid);
		
		boolean ret = "1".equals(	redisStringUtil.get(strKey, RedisUtilBase.ONEWEEK,
				(dao)->{
					
					long count=(long)dao.findCountByHQL(dao.getSession(), "select count(*) from QuestionRepository where comm.id=?0 and employee.id=?1", comm,eid);
					
					if(count>0) {
						return "1";
					}
					return "0";
					
				}
				));
		
		
		redisSetUtil.createRefKey(RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB, QuestionRepository.class.getName(), comm+eid), 
				strKey);
		return ret;
	
		 
	}
 

	public QuestionRepository getQRepositoryByComm(String userId,String comm) {
		
		 
		return getQRepositoryByComm(dao.getSession(),userId,comm);
	}
	
	public QuestionRepository getQRepositoryByComm(Session session, String userId,String comm) {
		
		//QuestionRepository qr=dao.findByPrimaryParamater(dao.getSession(),"from QuestionRepository where employee.id=?0 and comm.id=?1",QuestionRepository.class,userId,comm);
		
		List<QuestionRepository> list = dao.findByHQL(session,"from QuestionRepository where employee.id=?0 and comm.id=?1",QuestionRepository.class,userId,comm);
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
	
	//获取收藏题库的收藏人数
	public long getCollectionNum(String comm) {
		long count=(long)dao.findCountByHQL(dao.getSession(), "select count(*) from QuestionRepository where comm.id=?0 and employee.id !=null ", comm);
		return count;
	}
	public QuestionRepository findQRepositoryById(String qid, String userId) {
		
		QuestionRepository qr=dao.findById(qid, QuestionRepository.class);
		if(qr==null) {
			qr=getQRepositoryByComm(userId, qid);
		}
		return qr;
	}
	
	public QuestionRepository findQRepositoryById(Session session, String qid, String userId) {
		
		QuestionRepository qr=dao.findById(session,qid, QuestionRepository.class);
		if(qr==null) {
			qr=getQRepositoryByComm(session,userId, qid);
		}
		return qr;
	}
	
	//获取当前类型题库题目不同类型题目的集合
	public List<Question> getListTargetTypeQuestionByComm(String comm,String questionType){

		List<Question> qs=dao.findByHQL(dao.getSession(), "from Question as Q where Q.questionType_Enum=1  and Q.hasRefOtherQuestion=0 and Q.questionCommType.id=\'"+comm+"\' and Q.class="+questionType+"", Question.class);

		return qs;
	}
	public RedisStringUtil getRedisStringUtil() {
		return redisStringUtil;
	}
	public void setRedisStringUtil(RedisStringUtil redisStringUtil) {
		this.redisStringUtil = redisStringUtil;
	}
}
