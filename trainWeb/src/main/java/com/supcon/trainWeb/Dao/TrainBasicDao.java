package com.supcon.trainWeb.Dao;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import javax.servlet.http.HttpServletRequest;

import org.apache.commons.lang3.StringUtils;
import org.hibernate.Session;
import org.hibernate.query.NativeQuery;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import com.alibaba.fastjson.JSONObject;
import com.supcon.commonResource.GlobalInfo;
import com.supcon.commonResource.Dao.Impl.BaseDaoNoGenericsImp;
import com.supcon.organizeEntity.Employee;
import com.supcon.trainWeb.Entity.Course;
import com.supcon.trainWeb.Entity.CourseMember;
import com.supcon.trainWeb.Entity.Examination;
import com.supcon.trainWeb.Entity.ExaminationMember;
import com.supcon.trainWeb.Entity.TrainBasic;

/**
 * @author liyiwei1
 * 考试、课程、班级、问卷等公共查询
 */
@Component
public class TrainBasicDao {

    @Autowired
    private BaseDaoNoGenericsImp dao;
    
    @Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
    public List<Course> queryMyCourse(String id)  {
        
        Employee employee=dao.findById(id,Employee.class);
        String depId=employee.getDepartment()!=null?employee.getDepartment().getId():"-1";
        String quartersId=employee.getQuarters()!=null?employee.getQuarters().getId():"-1";
        String sqlstr="from  CourseMember as Q where Q.owner.state=1 and  "
                + "( Q.quarters.id=?0 or Q.employee.id=?1 or Q.department.id=?2 or Q.visitor.id=?3 or Q.company.id=?4 )"
                + " order by Q.createtime desc";
        
        List<CourseMember> list = dao.findByHQL(dao.getSession(), sqlstr , CourseMember.class, quartersId,GlobalInfo.getUserInfo(),depId,GlobalInfo.getUserInfo(),depId);
        //重复课程过滤
        List<Course> ResultList = new ArrayList<Course>();
        
        ResultList=list.stream().map(x->x.getOwner()).distinct().collect(Collectors.toList());
        
        return ResultList;
    }
    @Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
    public List<Examination> queryMyExamination(String id)  {
       
        Employee employee=dao.findById(id,Employee.class);
        String depId=employee.getDepartment()!=null?employee.getDepartment().getId():"-1";
        String quartersId=employee.getQuarters()!=null?employee.getQuarters().getId():"-1";
        String sqlstr="from  ExaminationMember as Q where Q.examination.state=1 and  "
                + "( Q.quarters.id=?0 or Q.employee.id=?1 or Q.department.id=?2 or Q.visitor.id=?3 or Q.company.id=?4 )"
                + " order by Q.createtime desc";

        List<ExaminationMember> list = dao.findByHQL(dao.getSession(), sqlstr , ExaminationMember.class, quartersId,GlobalInfo.getUserInfo(),depId,GlobalInfo.getUserInfo(),depId);
        //重复课程过滤
        List<Examination> ResultList =  new ArrayList<Examination>();

        ResultList=list.stream().map(x->x.getExamination()).distinct().collect(Collectors.toList());
        
        return ResultList;
    }
    
    
    /**获取有错题的培训类（课程、考试）并分页
   	 * @param param 传参
   	 * @param type  答案类型（课程内或考试）
   	 * @param first 分页初始位置
   	 * @param maxResult 每页最大数量
   	 * @return
   	 */
   	@SuppressWarnings("unchecked")
   	public List<TrainBasic> getTrainBasicWithMistakeAnswer(JSONObject param,int type,int first,int maxResult) {
   		// 1. 获取Hibernate Session对象
   		Session session = dao.getSession();

   		// 2. 创建Native SQL Query实例
   		JSONObject currentParamObj = new JSONObject();
   		String target = "";
   		if(type == 1) {
   			target = "Select DISTINCT (T.id) ,T.createDate  from Examination T JOIN TRAINBASIC S on T.ID = S.ID JOIN  EXAMINATIONREPORT Q  ON T.id  =  Q.examination_id  ";
   		}else {
   			target = "Select DISTINCT( T.id ),T.CREATETIME  from Course T JOIN TRAINBASIC S on T.ID = S.ID JOIN  EXAMINATIONREPORT Q  ON T.id  =  Q.course_id  ";
   		}
   		
//   		String sqlQuery = target
//   				+ " JOIN  ANSWER a  ON  Q.id = a.examinationReport_id "
//   				+ " where  a.ISRIGHT = 0";
   		String sqlQuery=target + "where  Q.hasWrong = 1";

   		if(StringUtils.isNotBlank(param.getString("name"))) {
   			sqlQuery+=" AND T.name LIKE :name";
   			currentParamObj.put("name", "%"+param.getString("name")+"%");
   		}
   	 
   		if(StringUtils.isNotBlank(param.getString("code"))) {
   			sqlQuery+=" AND S.code LIKE :code";
   			currentParamObj.put("code", "%"+param.getString("code")+"%");
   		}
   		if(StringUtils.isNotBlank(param.getString("self"))) {
   			sqlQuery+=" AND Q.EMPLOYEE_ID=:userid";
   			currentParamObj.put("userid", param.getString("userid"));
   		}
   		
   		if(StringUtils.isNotBlank(param.getString("sourceType")) && !param.getString("sourceType").equals("-1")) {
   			sqlQuery+=" AND Q.sourceFromJSONStr LIKE :sourceType";
   			currentParamObj.put("sourceType", "%\"sourceType\":\""+param.getString("sourceType")+"\"%");
   		}
   		if(type == 1) {
   	   		sqlQuery += " order by T.createDate desc";
   		}else {
   	   		sqlQuery += " order by T.CREATETIME desc";
   		}
   		
   		NativeQuery<String[]> query = session.createSQLQuery(sqlQuery);

   		// 3.（可选）设置查询参数
   		for (String key : currentParamObj.keySet()) {
   			if(currentParamObj.get(key)!=null&&!currentParamObj.getString(key).isEmpty()) {
   				query.setParameter(key, currentParamObj.get(key));
   			}
   		}
   		//分页
   		query.setFirstResult(first); // 设置起始位置
   		query.setMaxResults(maxResult); // 设置每页显示的记录数
   		// 4. 执行查询并封装结果
   		List<String[]> results = query.list();
   		List<TrainBasic> res=new ArrayList<>();
   		for (Object[] id : results) {
   			if(id.length > 1){
   				TrainBasic an=dao.findById(session,(String)id[0],TrainBasic.class);
   				if(an != null){
   	   	   			res.add(an);
   				}
   			}	
   		}
   		return res;
   	}
   	
    /**获取有错题的培训类（课程、考试）并分页
   	 * @param param 传参
   	 * @param type  答案类型（课程内或考试）
   	 * @param first 分页初始位置
   	 * @param maxResult 每页最大数量
   	 * @return
   	 */
   	@SuppressWarnings("unchecked")
   	public Integer getTrainBasicWithMistakeAnswerCount(JSONObject param,int type) {
   		// 1. 获取Hibernate Session对象
   		Session session = dao.getSession();
   		JSONObject currentParamObj = new JSONObject();
   		// 2. 创建Native SQL Query实例
   		String target = "";
   		if(type == 1) {
   			target = " Select Count(DISTINCT T.id) from Examination T JOIN TRAINBASIC S on T.ID = S.ID JOIN  EXAMINATIONREPORT Q  ON T.id  =  Q.examination_id  ";
   		}else {
   			target = " Select Count(DISTINCT T.id) from Course T JOIN TRAINBASIC S on T.ID = S.ID JOIN  EXAMINATIONREPORT Q  ON T.id  =  Q.course_id  ";
   		}
   		
//   		String sqlQuery ="Select Count(DISTINCT T.id) "
//   				+ target
//   				+ " JOIN  ANSWER a  ON  Q.id = a.examinationReport_id "
//   				+ " where  a.ISRIGHT = 0";
   		String sqlQuery=target+"where  Q.hasWrong = 1";

   		if(StringUtils.isNotBlank(param.getString("name"))) {
   			sqlQuery+=" AND T.name LIKE :name";
   			currentParamObj.put("name", "%"+param.getString("name")+"%");
   		}
   	 
   		if(StringUtils.isNotBlank(param.getString("code"))) {
   			sqlQuery+=" AND S.code LIKE :code";
   			currentParamObj.put("code", "%"+param.getString("code")+"%");
   		}
   		if(StringUtils.isNotBlank(param.getString("self"))) {
   			sqlQuery+=" AND Q.EMPLOYEE_ID=:userid";
   			currentParamObj.put("userid", param.getString("userid"));
   		}
		if(StringUtils.isNotBlank(param.getString("sourceType")) && !param.getString("sourceType").equals("-1")) {
   			sqlQuery+=" AND Q.sourceFromJSONStr LIKE :sourceType";
   			currentParamObj.put("sourceType", "%\"sourceType\":\""+param.getString("sourceType")+"\"%");
   		}
   		
   		NativeQuery<Integer> query = session.createSQLQuery(sqlQuery);

   		// 3.（可选）设置查询参数
   		for (String key : currentParamObj.keySet()) {
   			if(currentParamObj.get(key)!=null&&!currentParamObj.getString(key).isEmpty()) {
   				query.setParameter(key, currentParamObj.get(key));
   			}
   		}
   		// 4. 执行查询并封装结果
   		Integer results = query.getSingleResult();
   		return results;
   	}
   	
    
}
