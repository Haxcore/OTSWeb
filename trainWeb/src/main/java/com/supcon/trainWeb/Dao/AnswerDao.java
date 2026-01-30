package com.supcon.trainWeb.Dao;

import com.alibaba.fastjson.JSONObject;
import com.supcon.commonResource.Dao.Impl.BaseDaoImpl;
import com.supcon.trainWeb.Entity.Answer;
import org.apache.maven.shared.utils.StringUtils;
import org.hibernate.Session;
import org.hibernate.query.NativeQuery;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

 
@Component
public class AnswerDao extends BaseDaoImpl<Answer>{

	/**获取考试内所有错题并分页
	 * @param param 传参
	 * @param type  答案类型（课程内或考试）
	 * @param first 分页初始位置
	 * @param maxResult 每页最大数量
	 * @return
	 */
	@SuppressWarnings("unchecked")
	public List<Answer> getMistakeAnswerByParent(JSONObject param,int type,int first,int maxResult) {
		// 1. 获取Hibernate Session对象
		Session session = this.getSession();

		// 2. 创建Native SQL Query实例
		String sqlQuery ="SELECT a.ID FROM ANSWER a JOIN EXAMINATIONREPORT er ON a.EXAMINATIONREPORT_ID = er.ID WHERE a.ISRIGHT = 0";
		if(type==1) {
			sqlQuery+=" AND er.EXAMINATION_ID =:ownerId";
		}else {
			sqlQuery+=" AND er.COURSE_ID=:ownerId";
		}

		JSONObject fillterObj =new JSONObject();
		if(param.get("questionDesc")!=null&&StringUtils.isNotBlank(param.getString("questionDesc"))) {
			sqlQuery+=" AND a.questionTitleForsearchEx LIKE :questionDesc";
			fillterObj.put("questionDesc", "%"+param.getString("questionDesc")+"%");
		}
		
//		if(param.get("questionDesc")!=null&&StringUtils.isNotBlank(param.getString("questionDesc"))) {
//			sqlQuery+=" AND questionDesc LIKE :questionDesc";
//			param.put("questionDesc", "%"+param.getString("questionDesc")+"%");
//		}
		
		if(param.get("code")!=null&&StringUtils.isNotBlank(param.getString("code"))) {
			sqlQuery+=" AND a.questionCode LIKE :code";
			fillterObj.put("code", "%"+param.getString("code")+"%");
		}
		
		if(param.get("self")!=null&&StringUtils.isNotBlank(param.getString("self"))) {
			sqlQuery+=" AND er.EMPLOYEE_ID=:userid";
			fillterObj.put("userid", param.getString("userid"));

		}
		if(param.get("ownerId")!=null&&StringUtils.isNotBlank(param.getString("ownerId"))) {
 			fillterObj.put("ownerId", param.getString("ownerId"));

		}
//		
//		if(param.get("tag")!=null&&StringUtils.isNotBlank(param.getString("tag"))) {
//			sqlQuery+=" AND d.id=:tag";
//		}
		
//		if(param.get("ename")!=null) {
//			sqlQuery+=" AND or.name LIKE :ename";
//			param.put("ename", "%"+param.getString("ename")+"%");
//		}
		
		String order = "";
		String sidx = param.getString("sidx");
		String sord = param.getString("sord");
		if(StringUtils.isNotBlank(sidx) && StringUtils.isNotBlank(sord)){
			if(sidx.equals("code")) {
				order = " order by a.questionCode "+ sord;
			}else if(sidx.equals("name")) {
				order = " order by a.questionTitleForsearchEx "+ sord;
			} 		 
		}
		
		
 		
		
		 
		NativeQuery<String> query = session.createSQLQuery(sqlQuery+order);

		// 3.（可选）设置查询参数
		for (String key : fillterObj.keySet()) {
			if(fillterObj.get(key)!=null&&!fillterObj.getString(key).isEmpty()) {
				query.setParameter(key, fillterObj.get(key));
			}
		}
		//分页
		query.setFirstResult(first); // 设置起始位置
		query.setMaxResults(maxResult); // 设置每页显示的记录数
		// 4. 执行查询并封装结果
		List<String> results = query.list();
		List<Answer> res=new ArrayList<>();
		for (String id : results) {
			
			Answer an=findById(id);
			
			res.add(an);
		}
		return res;
	}
	@SuppressWarnings("unchecked")
	public Integer getMistakeAnswerCountByParent(JSONObject param,int type) {
		// 1. 获取Hibernate Session对象
		Session session = this.getSession();

		// 2. 创建Native SQL Query实例
		String sqlQuery ="SELECT Count(*) FROM ANSWER a JOIN EXAMINATIONREPORT er ON a.EXAMINATIONREPORT_ID = er.ID WHERE a.ISRIGHT = 0";
		if(type==1) {
			sqlQuery+=" AND er.EXAMINATION_ID =:ownerId";
		}else {
			sqlQuery+=" AND er.COURSE_ID=:ownerId";
		}

		JSONObject fillterObj =new JSONObject();
		if(param.get("questionDesc")!=null&&StringUtils.isNotBlank(param.getString("questionDesc"))) {
			sqlQuery+=" AND a.questionTitleForsearchEx LIKE :questionDesc";
			fillterObj.put("questionDesc", "%"+param.getString("questionDesc")+"%");
		}
		
//		if(param.get("questionDesc")!=null&&StringUtils.isNotBlank(param.getString("questionDesc"))) {
//			sqlQuery+=" AND questionDesc LIKE :questionDesc";
//			param.put("questionDesc", "%"+param.getString("questionDesc")+"%");
//		}
		
		if(param.get("code")!=null&&StringUtils.isNotBlank(param.getString("code"))) {
			sqlQuery+=" AND a.questionCode LIKE :code";
			fillterObj.put("code", "%"+param.getString("code")+"%");
		}
		
		if(param.get("self")!=null&&StringUtils.isNotBlank(param.getString("self"))) {
			sqlQuery+=" AND er.EMPLOYEE_ID=:userid";
			fillterObj.put("userid", param.getString("userid"));

		}
		if(param.get("ownerId")!=null&&StringUtils.isNotBlank(param.getString("ownerId"))) {
 			fillterObj.put("ownerId", param.getString("ownerId"));
		}
//		
//		if(param.get("tag")!=null&&StringUtils.isNotBlank(param.getString("tag"))) {
//			sqlQuery+=" AND d.id=:tag";
//		}
		
//		if(param.get("ename")!=null) {
//			sqlQuery+=" AND or.name LIKE :ename";
//			param.put("ename", "%"+param.getString("ename")+"%");
//		}
		 
		NativeQuery<Integer> query = session.createSQLQuery(sqlQuery);

		// 3.（可选）设置查询参数
		for (String key : fillterObj.keySet()) {
			if(fillterObj.get(key)!=null&&!fillterObj.getString(key).isEmpty()) {
				query.setParameter(key, fillterObj.get(key));
			}
		}
		// 4. 执行查询并封装结果
		Integer results = query.getSingleResult();
		
		return results;
	}

}
