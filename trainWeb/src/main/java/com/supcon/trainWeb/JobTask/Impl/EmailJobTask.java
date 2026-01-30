package com.supcon.trainWeb.JobTask.Impl;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.locks.ReentrantLock;

import org.hibernate.Session;
import com.alibaba.fastjson.JSONObject;
import com.supcon.commonResource.CommonHelper;
import com.supcon.commonResource.LangHelper;
import com.supcon.commonResource.Dao.Impl.BaseDaoNoGenericsImp;
import com.supcon.commonResource.JobTask.*;
import com.supcon.commonResource.JobTask.enumClass.ScheduleEnum;
import com.supcon.organizeEntity.Department;
import com.supcon.organizeEntity.Employee;
import com.supcon.trainWeb.Entity.Course;
import com.supcon.trainWeb.Entity.Examination;
import com.supcon.trainWeb.Entity.Questionnaire;
import com.supcon.trainWeb.Entity.TrainClass;

/*
 * （课程、班级、问卷、考试）学习待办提醒（学员、上级负责人、管理员）
 * 前三天提醒，开始时间零点、开始时间前一天零点、开始时间前两天零点
 * */
public class EmailJobTask extends JobTaskBase{

	public EmailJobTask(BaseDaoNoGenericsImp dao) {
		super(dao);
	}

	private static  Map<String,List<Timestamp>> courseMapArray = new HashMap<String,List<Timestamp>>();//记录课程和下一次零点提醒的时间键值对的集合（开始前三天）
	private static Map<String,List<Timestamp>> trainClassMapArray = new HashMap<String,List<Timestamp>>();//记录班级和下一次零点提醒的时间键值对的集合（开始前三天）
	private static Map<String,List<Timestamp>> examMapArray = new HashMap<String,List<Timestamp>>();//记录考试和下一次零点提醒的时间键值对的集合（开始前三天）
	private static Map<String,List<Timestamp>> questionnaireMapArray = new HashMap<String,List<Timestamp>>();//记录问卷和下一次零点提醒的时间键值对的集合（开始前三天）
	
	private static ReentrantLock lock=new ReentrantLock();//保护锁

	//调度方式,子类重写该方法
	@Override
	public ScheduleEnum getScheduleStyle(){//零点调度
		return ScheduleEnum.zeroschedule;
	}

	@Override
	public boolean run(){
		try (Session oSession = dao.openSession()) {
			//Transaction transaction = oSession.beginTransaction();

			Timestamp nowTS=new Timestamp(System.currentTimeMillis());//当前时间
			/*Timestamp zero=CommonHelper.getZeroTimeStamp(0);//当前时间的零点时间
	          if(nowTS.getTime() - zero.getTime() >1000){//未到零点不做计算,计算时考虑1秒误差
		          return false;
	         }*/
			
			Map<String,List<JSONObject>> empAddressMapArray = new HashMap<String,List<JSONObject>>();//以人员邮箱地址为单位，list记录各个邮箱地址需要放的邮件内容
			
			/***********************课程*******************/
			List<Course> courseList=	dao.findByHQL(oSession,"from Course as E  where E.isPart=0 and E.state=1",Course.class);//查询开放的课程
			
			for(Course member :courseList){
				if(member.getStartTime() !=null){

					Timestamp startTime=CommonHelper.getZeroTimeStamp(new Timestamp(member.getStartTime().getTime()),-1);//将开始时间的判断起始点修改为开始时间第二天零点
					if(nowTS.before(startTime)){//课程未开始
						Timestamp dayb1=CommonHelper.getZeroTimeStamp(startTime,1);//开始时间前1天零点零分零秒时间戳
						List<Timestamp>  ls=courseMapArray.get(member.getId()) != null ? (List<Timestamp>)courseMapArray.get(member.getId()) : new ArrayList<>();
						if(courseMapArray.containsKey(member.getId()) &&ls.size() >0 && dayb1.equals(ls.get(0)) ){//map中已记录该课程的时间,且开始时间未改动
							continue;
						}

						Timestamp dayb2=CommonHelper.getZeroTimeStamp(startTime,2);//开始时间前2天的零点零分零秒时间戳
						Timestamp dayb3=CommonHelper.getZeroTimeStamp(startTime,3);//开始时间前3天的零点零分零秒时间戳
						List<Timestamp> timeList=new ArrayList<>();
						timeList.add(dayb1);
						timeList.add(dayb2);
						timeList.add(dayb3);
						try {
							lock.lock();
							courseMapArray.put(member.getId(), timeList);
						} catch (Exception e) {
							e.printStackTrace();
						} finally{
							lock.unlock();
						}
					}else{//课程已经开始
						try {
							lock.lock();
							courseMapArray.put(member.getId(), new ArrayList<>());
						} catch (Exception e) {
							e.printStackTrace();
						} finally{
							lock.unlock();
						}
					}			 
				}
			}
			
			for(Object obj :courseMapArray.keySet()){
				List<Timestamp> li=(List<Timestamp>) courseMapArray.get(obj);
				for(int i=0;i<li.size();i++){
					if( li.get(i) != null &&  CommonHelper.getZeroTimeStamp(nowTS, 0).equals(li.get(i))){//每天零点执行一次，判断当前时间的零点是否等于前i+1天的时间零点的时间(nowTS.getTime() -li.get(i).getTime()) > 0 && (nowTS.getTime() -li.get(i).getTime()) <1000  精度过高时间可能会有延迟
						Course course=dao.findById(oSession,(String)obj, Course.class);
						//课程名称
						String name=course.getName();
						String date=CommonHelper.formatTimestamp(new Timestamp(course.getStartTime().getTime()), "yyyy/MM/dd");
						//课程内的所有学员邮箱
						//部门人数+人员，去除重复人员
//						List<Employee> courseMemberList=course.getEmployeeMemberList(oSession,dao,true);
//						Set<Employee> employeeSet=new HashSet<Employee>(courseMemberList);//记录所有成员的ID	
						Set<Employee> employeeSet=course.getAllValidEmployeeSet();

						
						//判断学员是否配置待办信息
						
						
						
						/*Set<String> employeeSet=new HashSet<String>();//记录所有成员的ID
						List<CourseMember> courseMemberList=course.getCourseMemberList();
						for(CourseMember member :courseMemberList){
							if(member.getEmployee() != null){//成员类型
								if( member.getEmployee().getnState().equals(EmployeeState.WORK)){//过滤离职状态成员
									employeeSet.add(member.getEmployee().getId());
								}
							}else{//部门类型
								//递归当前部门下的所有成员
								//findAllempInDep(member.getDepartment(),employeeSet);
								if(member.getDepartment() !=null){
									for(Employee emp : member.getDepartment().getEmployeeList()){
										if(emp != null && emp.getnState().equals(EmployeeState.WORK)){//过滤离职状态成员
											employeeSet.add(emp.getId());
										}
									}
								}
							}
						}*/

						//发送邮件到课程的管理员（包括课程创建人）
						Set<Employee> courseAdmin=new HashSet<Employee>();
						courseAdmin.add(course.getEmployee());//课程创建人
						for(Employee emp:course.getAdminSet()){//课程管理员
							courseAdmin.add(emp);
						}
						Set<String> sCourseAdminAddress=new HashSet<String>();
						for(Employee employee: courseAdmin){
							if(employee.getEmail() != null  && CommonHelper.isEmail(employee.getEmail())){
								sCourseAdminAddress.add(employee.getEmail());
							}
						}
						if(sCourseAdminAddress.size() >0 && course.getFixAdmin()!=null  && course.getFixAdmin() ){
							//CommonHelper.sendMsg2Email(sCourseAdminAddress,""+LangHelper.getLanguageByKey("auto_1698")+"", setHtmlContent(""+LangHelper.getLanguageByKey("4000_30")+"",name,date,i+1));
							for(String address: sCourseAdminAddress){
								if(!empAddressMapArray.containsKey(address)){//不包含该地址，则初始化list
									empAddressMapArray.put(address, new ArrayList<JSONObject>());
								}
								JSONObject jobj=new JSONObject();								
								jobj.put("type", ""+LangHelper.getLanguageByKey("4000_30")+"");
								jobj.put("name", course.getName());
								jobj.put("createTime",course.getCreateTime()!=null ?course.getCreateTime().toString():"");
								jobj.put("startTime",course.getStartTime()!=null ? (new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm")).format(course.getStartTime()):"");
								jobj.put("endTime",course.getEndTime()!=null ? (new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm")).format(course.getEndTime()):"");
								jobj.put("targetType",""+LangHelper.getLanguageByKey("auto_1699")+"");
								jobj.put("preDays",i);
								jobj.put("remark", course.getRemark());
													
								empAddressMapArray.get(address).add(jobj);
							}
							
							
						}
						

						Map<Department,Set<Employee>> depEmpMap = new HashMap<Department,Set<Employee>>();//课程下不同部门对应的学员集合

						//向所有学员发送邮件
						Set<String> sAddress=new HashSet<String>();
						for(Employee employee: employeeSet){
							if(employee.getEmail() != null  && CommonHelper.isEmail(employee.getEmail())){
								sAddress.add(employee.getEmail());
							}
							//发送邮件到课程的学员的上级
							if(depEmpMap.containsKey(employee.getDepartment())){
								Set<Employee> empSet=(Set<Employee>) depEmpMap.get(employee.getDepartment());
								empSet.add(employee);
								depEmpMap.put(employee.getDepartment(), empSet);
							}else{
								Set<Employee> eSet =new HashSet<Employee>();
								eSet.add(employee);
								depEmpMap.put(employee.getDepartment(),eSet);
							}
						}
						if(sAddress.size() >0 && course.getFixEmployee()!=null  && course.getFixEmployee()){
							//CommonHelper.sendMsg2Email(sAddress,""+LangHelper.getLanguageByKey("auto_1424")+"", setHtmlContent(""+LangHelper.getLanguageByKey("4000_30")+"",name,date,i+1));
							
							for(String address: sAddress){
								if(!empAddressMapArray.containsKey(address)){//不包含该地址，则初始化list
									empAddressMapArray.put(address, new ArrayList<JSONObject>());
								}
								JSONObject jobj=new JSONObject();								
								jobj.put("type", ""+LangHelper.getLanguageByKey("4000_30")+"");
								jobj.put("name", course.getName());
								jobj.put("createTime",course.getCreateTime()!=null ?course.getCreateTime().toString():"");
								jobj.put("startTime",course.getStartTime()!=null ? (new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm")).format(course.getStartTime()):"");
								jobj.put("endTime",course.getEndTime()!=null ? (new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm")).format(course.getEndTime()):"");
								jobj.put("targetType",""+LangHelper.getLanguageByKey("auto_1700")+"");
								jobj.put("preDays",i);
								jobj.put("remark", course.getRemark());
													
								empAddressMapArray.get(address).add(jobj);
							}
							
						}

						//遍历部门学员学员map
						Set<String> sDepAdminAddress=new HashSet<String>();//部门管理员邮箱地址
						for(Department dep : (Set<Department>)depEmpMap.keySet()){
							sDepAdminAddress=new HashSet<String>();
							List<Employee> depAdmin=dep.getPrimaryEmployee(oSession,dao); 
							for(Employee employee: depAdmin){
								if(employee.getEmail() != null  && CommonHelper.isEmail(employee.getEmail())){
									sDepAdminAddress.add(employee.getEmail());
								}
							}
						}
							/*Set<Employee> studentSet=depEmpMap.get(dep);
							String empUserStr="";//记录该课程下所有学员的名称
							for(Employee emp: studentSet){
								empUserStr+=emp.getName()+";";  
							}	*/	
						if(sDepAdminAddress.size() >0  && course.getFixEmpAdmin()!=null && course.getFixEmpAdmin()){
							//CommonHelper.sendMsg2Email(sDepAdminAddress,""+LangHelper.getLanguageByKey("auto_1701")+"", setHtmlContent(""+LangHelper.getLanguageByKey("4000_30")+"",name+"("+LangHelper.getLanguageByKey("auto_1702")+":"+empUserStr+")",date,i+1));
							for(String address: sDepAdminAddress){
								if(!empAddressMapArray.containsKey(address)){//不包含该地址，则初始化list
									empAddressMapArray.put(address, new ArrayList<JSONObject>());
								}
								JSONObject jobj=new JSONObject();								
								jobj.put("type", ""+LangHelper.getLanguageByKey("4000_30")+"");
								jobj.put("name", course.getName());
								jobj.put("createTime",course.getCreateTime()!=null ?course.getCreateTime().toString():"");
								jobj.put("startTime",course.getStartTime()!=null ? (new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm")).format(course.getStartTime()):"");
								jobj.put("endTime",course.getEndTime()!=null ? (new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm")).format(course.getEndTime()):"");
								jobj.put("targetType",""+LangHelper.getLanguageByKey("auto_1703")+"");
								jobj.put("preDays",i);
								jobj.put("remark", course.getRemark());

								empAddressMapArray.get(address).add(jobj);
							}

						}
					}
				}
			}
			
			/***********************班级*******************/
			List<TrainClass> trainClassList =  dao.findByHQL(oSession,"from TrainClass as E where E.state = 1",TrainClass.class);//查询开放的班级
			for(TrainClass member :trainClassList){
				if(member.getStartTime() !=null){

					Timestamp startTime=CommonHelper.getZeroTimeStamp(new Timestamp(member.getStartTime().getTime()),-1);//将开始时间的判断起始点修改为开始时间第二天零点
					if(nowTS.before(startTime)){//班级未开始
						Timestamp dayb1=CommonHelper.getZeroTimeStamp(startTime,1);//开始时间前1天零点零分零秒时间戳
						List<Timestamp>  ls=trainClassMapArray.get(member.getId()) != null ? (List<Timestamp>)trainClassMapArray.get(member.getId()) : new ArrayList<>();
						if(trainClassMapArray.containsKey(member.getId()) &&ls.size() >0 && dayb1.equals(ls.get(0)) ){
							continue;
						}

						Timestamp dayb2=CommonHelper.getZeroTimeStamp(startTime,2);//开始时间前2天的零点零分零秒时间戳
						Timestamp dayb3=CommonHelper.getZeroTimeStamp(startTime,3);//开始时间前3天的零点零分零秒时间戳
						List<Timestamp> timeList=new ArrayList<>();
						timeList.add(dayb1);
						timeList.add(dayb2);
						timeList.add(dayb3);
						try {
							lock.lock();
							trainClassMapArray.put(member.getId(), timeList);
						} catch (Exception e) {
							e.printStackTrace();
						} finally{
							lock.unlock();
						}
					}else{//班级已开始
						try {
							lock.lock();
							trainClassMapArray.put(member.getId(), new ArrayList<>());
						} catch (Exception e) {
							e.printStackTrace();
						} finally{
							lock.unlock();
						}
					}			 
				}
			}

			
			for(Object obj :trainClassMapArray.keySet()){
				List<Timestamp> li=(List<Timestamp>) trainClassMapArray.get(obj);
				for(int i=0;i<li.size();i++){
					if( li.get(i) != null &&  CommonHelper.getZeroTimeStamp(nowTS, 0).equals(li.get(i))){//每天零点执行一次，判断当前时间的零点是否等于前i+1天的时间零点的时间(nowTS.getTime() -li.get(i).getTime()) > 0 && (nowTS.getTime() -li.get(i).getTime()) <1000  精度过高时间可能会有延迟
						TrainClass trainClass=dao.findById(oSession,(String)obj, TrainClass.class);
						String name=trainClass.getName();
						String date=CommonHelper.formatTimestamp(trainClass.getStartTime(), "yyyy/MM/dd");
						//查询所有学员邮箱
						//部门人数+人员，去除重复人员
//						List<Employee> courseMemberList=trainClass.getEmployeeMemberList(oSession,dao,true);
//						Set<Employee> employeeSet=new HashSet<Employee>(courseMemberList);//记录所有成员的ID		
						Set<Employee> employeeSet=trainClass.getAllValidEmployeeSet();//记录所有成员的ID
						
						//发送邮件到班级的管理员（包括班级创建人）
						Set<Employee> trainClassAdmin=new HashSet<Employee>();
						trainClassAdmin.add(trainClass.getEmployee());//班级创建人
						for(Employee emp:trainClass.getAdminSet()){//班级管理员
							trainClassAdmin.add(emp);
						}
						Set<String> strainClassAdminAddress=new HashSet<String>();
						for(Employee employee: trainClassAdmin){
							if(employee.getEmail() != null  && CommonHelper.isEmail(employee.getEmail())){
								strainClassAdminAddress.add(employee.getEmail());
							}
						}
						if(strainClassAdminAddress.size() >0  && trainClass.getFixAdmin()!=null && trainClass.getFixAdmin()){
							//CommonHelper.sendMsg2Email(strainClassAdminAddress,""+LangHelper.getLanguageByKey("auto_1704")+"", setHtmlContent(""+LangHelper.getLanguageByKey("3000_78")+"",name,date,i+1));
							
							for(String address: strainClassAdminAddress){
								if(!empAddressMapArray.containsKey(address)){//不包含该地址，则初始化list
									empAddressMapArray.put(address, new ArrayList<JSONObject>());
								}
								JSONObject jobj=new JSONObject();								
								jobj.put("type", ""+LangHelper.getLanguageByKey("3000_78")+"");
								jobj.put("name", trainClass.getName());
								jobj.put("createTime",trainClass.getCreatertime()!=null ?trainClass.getCreatertime().toString():"");
								jobj.put("startTime",trainClass.getStartTime()!=null ? (new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm")).format(trainClass.getStartTime()):"");
								jobj.put("endTime",trainClass.getEndTime()!=null ? (new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm")).format(trainClass.getEndTime()):"");
								jobj.put("targetType",""+LangHelper.getLanguageByKey("auto_1705")+"");
								jobj.put("preDays",i);
								jobj.put("remark", trainClass.getRemark());
													
								empAddressMapArray.get(address).add(jobj);
							}
							
						}
						Map<Department,Set<Employee>> trainClassDepEmpMap = new HashMap<Department,Set<Employee>>();//班级部门下不同部门对应的学员集合

						
						
						//向所有学员发送邮件
						Set<String> sAddress=new HashSet<String>();
						for(Employee employee: employeeSet){
							if(employee.getEmail() != null  && CommonHelper.isEmail(employee.getEmail())){
								sAddress.add(employee.getEmail());
							}
							
							//发送邮件到课程的学员的上级
							if(trainClassDepEmpMap.containsKey(employee.getDepartment())){
								Set<Employee> empSet=(Set<Employee>) trainClassDepEmpMap.get(employee.getDepartment());
								empSet.add(employee);
								trainClassDepEmpMap.put(employee.getDepartment(), empSet);
							}else{
								Set<Employee> eSet =new HashSet<Employee>();
								eSet.add(employee);
								trainClassDepEmpMap.put(employee.getDepartment(),eSet);
							}
							
						}
						if(sAddress.size() >0 && trainClass.getFixEmployee()!=null  && trainClass.getFixEmployee()){
							//CommonHelper.sendMsg2Email(sAddress,""+LangHelper.getLanguageByKey("auto_1429")+"", setHtmlContent(""+LangHelper.getLanguageByKey("3000_78")+"",name,date,i+1));
							for(String address: sAddress){
								if(!empAddressMapArray.containsKey(address)){//不包含该地址，则初始化list
									empAddressMapArray.put(address, new ArrayList<JSONObject>());
								}
								JSONObject jobj=new JSONObject();								
								jobj.put("type", ""+LangHelper.getLanguageByKey("3000_78")+"");
								jobj.put("name", trainClass.getName());
								jobj.put("createTime",trainClass.getCreatertime()!=null ?trainClass.getCreatertime().toString():"");
								jobj.put("startTime",trainClass.getStartTime()!=null ? (new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm")).format(trainClass.getStartTime()):"");
								jobj.put("endTime",trainClass.getEndTime()!=null ? (new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm")).format(trainClass.getEndTime()):"");
								jobj.put("targetType",""+LangHelper.getLanguageByKey("auto_1706")+"");
								jobj.put("preDays",i);
								jobj.put("remark", trainClass.getRemark());
													
								empAddressMapArray.get(address).add(jobj);
							}
						}

						//遍历部门学员学员map
						Set<String> strainClassDepAdminAddress=new HashSet<String>();//部门管理员邮箱地址
						for(Department dep : (Set<Department>)trainClassDepEmpMap.keySet()){
							strainClassDepAdminAddress=new HashSet<String>();
							List<Employee> depAdmin=dep.getPrimaryEmployee(oSession,dao); 
							for(Employee employee: depAdmin){
								if(employee.getEmail() != null  && CommonHelper.isEmail(employee.getEmail())){
									strainClassDepAdminAddress.add(employee.getEmail());
								}
							}
						}
							/*Set<Employee> studentSet=trainClassDepEmpMap.get(dep);
							String empUserStr="";//记录该课程下所有学员的名称
							for(Employee emp: studentSet){
								empUserStr+=emp.getName()+";";  
							}*/		
						if(strainClassDepAdminAddress.size() >0 && trainClass.getFixEmpAdmin()!=null  && trainClass.getFixEmpAdmin()){
							//CommonHelper.sendMsg2Email(strainClassDepAdminAddress,""+LangHelper.getLanguageByKey("auto_1707")+"", setHtmlContent(""+LangHelper.getLanguageByKey("3000_78")+"",name+"("+LangHelper.getLanguageByKey("auto_1702")+":"+empUserStr+")",date,i+1));
							for(String address: strainClassDepAdminAddress){
								if(!empAddressMapArray.containsKey(address)){//不包含该地址，则初始化list
									empAddressMapArray.put(address, new ArrayList<JSONObject>());
								}
								JSONObject jobj=new JSONObject();								
								jobj.put("type", ""+LangHelper.getLanguageByKey("3000_78")+"");
								jobj.put("name", trainClass.getName());
								jobj.put("createTime",trainClass.getCreatertime()!=null ?trainClass.getCreatertime().toString():"");
								jobj.put("startTime",trainClass.getStartTime()!=null ? (new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm")).format(trainClass.getStartTime()):"");
								jobj.put("endTime",trainClass.getEndTime()!=null ? (new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm")).format(trainClass.getEndTime()):"");
								jobj.put("targetType",""+LangHelper.getLanguageByKey("auto_1703")+"");
								jobj.put("preDays",i);
								jobj.put("remark", trainClass.getRemark());

								empAddressMapArray.get(address).add(jobj);
							}
						}
						 
					}
				}
			}

			/***********************考试*******************/
			List<Examination> examinationList =  dao.findByHQL(oSession,"from Examination as E  where E.isPart = 0 and E.state = 1",Examination.class);//查询开放的考试
			for(Examination member :examinationList){
				if(member.getStartTime() !=null){

					Timestamp startTime=CommonHelper.getZeroTimeStamp(new Timestamp(member.getStartTime().getTime()),-1);//将开始时间的判断起始点修改为开始时间第二天零点
					if(nowTS.before(startTime)){//未开始
						Timestamp dayb1=CommonHelper.getZeroTimeStamp(startTime,1);//开始时间前1天零点零分零秒时间戳
						List<Timestamp>  ls=examMapArray.get(member.getId()) != null ? (List<Timestamp>)examMapArray.get(member.getId()) : new ArrayList<>();
						if(examMapArray.containsKey(member.getId()) &&ls.size() >0 && dayb1.equals(ls.get(0)) ){
							continue;
						}

						Timestamp dayb2=CommonHelper.getZeroTimeStamp(startTime,2);//开始时间前2天的零点零分零秒时间戳
						Timestamp dayb3=CommonHelper.getZeroTimeStamp(startTime,3);//开始时间前3天的零点零分零秒时间戳
						List<Timestamp> timeList=new ArrayList<>();
						timeList.add(dayb1);
						timeList.add(dayb2);
						timeList.add(dayb3);
						try {
							lock.lock();
							examMapArray.put(member.getId(), timeList);
						} catch (Exception e) {
							e.printStackTrace();
						} finally{
							lock.unlock();
						}
					}else{//班级已开始
						try {
							lock.lock();
							examMapArray.put(member.getId(), new ArrayList<>());
						} catch (Exception e) {
							e.printStackTrace();
						} finally{
							lock.unlock();
						}
					}			 
				}
			}

			for(Object obj :examMapArray.keySet()){
				List<Timestamp> li=(List<Timestamp>) examMapArray.get(obj);
				for(int i=0;i<li.size();i++){
					if( li.get(i) != null &&  CommonHelper.getZeroTimeStamp(nowTS, 0).equals(li.get(i))){//每天零点执行一次，判断当前时间的零点是否等于前i+1天的时间零点的时间(nowTS.getTime() -li.get(i).getTime()) > 0 && (nowTS.getTime() -li.get(i).getTime()) <1000  精度过高时间可能会有延迟
						Examination exam=dao.findById(oSession,(String)obj, Examination.class);
						String name=exam.getName();
						String date=CommonHelper.formatTimestamp(new Timestamp(exam.getStartTime().getTime()), "yyyy/MM/dd");
						//查询所有学员邮箱
						//部门人数+人员，去除重复人员
//						List<Employee> courseMemberList=exam.getEmployeeMemberList(oSession,dao,true);
//						Set<Employee> employeeSet=new HashSet<Employee>(courseMemberList);//记录所有成员的ID		
						Set<Employee> employeeSet=exam.getAllValidEmployeeSet();//记录所有成员的ID		
						
						//发送邮件到考试的管理员（包括考试创建人）
						Set<Employee> examAdmin=new HashSet<Employee>();
						examAdmin.add(exam.getCreator());//考试创建人
						for(Employee emp:exam.getAdminSet()){//考试管理员
							examAdmin.add(emp);
						}
						Set<String> sExamAdminAddress=new HashSet<String>();
						for(Employee employee: examAdmin){
							if(employee.getEmail() != null  && CommonHelper.isEmail(employee.getEmail())){
								sExamAdminAddress.add(employee.getEmail());
							}
						}
						if(sExamAdminAddress.size() >0 && exam.getFixAdmin()!=null  && exam.getFixAdmin()){
							//CommonHelper.sendMsg2Email(sExamAdminAddress,""+LangHelper.getLanguageByKey("auto_1708")+"", setHtmlContent(""+LangHelper.getLanguageByKey("examinationtask")+"",name,date,i+1));
							for(String address: sExamAdminAddress){
								if(!empAddressMapArray.containsKey(address)){//不包含该地址，则初始化list
									empAddressMapArray.put(address, new ArrayList<JSONObject>());
								}
								JSONObject jobj=new JSONObject();								
								jobj.put("type", ""+LangHelper.getLanguageByKey("examinationtask")+"");
								jobj.put("name", exam.getName());
								jobj.put("createTime",exam.getCreateDate()!=null ?exam.getCreateDate().toString():"");
								jobj.put("startTime",exam.getStartTime()!=null ? (new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm")).format(exam.getStartTime()):"");
								jobj.put("endTime",exam.getDeadline()!=null ? (new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm")).format(exam.getDeadline()):"");
								jobj.put("targetType",""+LangHelper.getLanguageByKey("auto_1709")+"");
								jobj.put("preDays",i);
								jobj.put("remark", exam.getProfile());
													
								empAddressMapArray.get(address).add(jobj);
							}
						}
						Map<Department,Set<Employee>>examDepEmpMap = new HashMap<Department,Set<Employee>>();//考试部门下不同部门对应的学员集合

						
						
						//向所有学员发送邮件
						Set<String> sAddress=new HashSet<String>();
						for(Employee employee: employeeSet){
							if(employee.getEmail() != null  && CommonHelper.isEmail(employee.getEmail())){
								sAddress.add(employee.getEmail());
							}
							
							//发送邮件到考试的学员的上级
							if(examDepEmpMap.containsKey(employee.getDepartment())){
								Set<Employee> empSet=(Set<Employee>) examDepEmpMap.get(employee.getDepartment());
								empSet.add(employee);
								examDepEmpMap.put(employee.getDepartment(), empSet);
							}else{
								Set<Employee> eSet =new HashSet<Employee>();
								eSet.add(employee);
								examDepEmpMap.put(employee.getDepartment(),eSet);
							}
						}
						if(sAddress.size() >0  && exam.getFixEmployee()!=null  && exam.getFixEmployee()){
							//CommonHelper.sendMsg2Email(sAddress,""+LangHelper.getLanguageByKey("auto_1427")+"", setHtmlContent(""+LangHelper.getLanguageByKey("examinationtask")+"",name,date,i+1));
							
							for(String address: sAddress){
								if(!empAddressMapArray.containsKey(address)){//不包含该地址，则初始化list
									empAddressMapArray.put(address, new ArrayList<JSONObject>());
								}
								JSONObject jobj=new JSONObject();								
								jobj.put("type", ""+LangHelper.getLanguageByKey("examinationtask")+"");
								jobj.put("name", exam.getName());
								jobj.put("createTime",exam.getCreateDate()!=null ?exam.getCreateDate().toString():"");
								jobj.put("startTime",exam.getStartTime()!=null ? (new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm")).format(exam.getStartTime()):"");
								jobj.put("endTime",exam.getDeadline()!=null ? (new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm")).format(exam.getDeadline()):"");
								jobj.put("targetType",""+LangHelper.getLanguageByKey("auto_1710")+"");
								jobj.put("preDays",i);
								jobj.put("remark", exam.getProfile());
													
								empAddressMapArray.get(address).add(jobj);
							}
						}
						//遍历考试部门学员map
						Set<String> sExamDepAdminAddress=new HashSet<String>();//考试管理员邮箱地址
						for(Department dep : (Set<Department>)examDepEmpMap.keySet()){
							sExamDepAdminAddress=new HashSet<String>();
							List<Employee> depAdmin=dep.getPrimaryEmployee(oSession,dao); 
							for(Employee employee: depAdmin){
								if(employee.getEmail() != null  && CommonHelper.isEmail(employee.getEmail())){
									sExamDepAdminAddress.add(employee.getEmail());
								}
							}
						}
							/*Set<Employee> studentSet=examDepEmpMap.get(dep);
							String empUserStr="";//记录该课程下所有学员的名称
							for(Employee emp: studentSet){
								empUserStr+=emp.getName()+";";  
							}	*/
						if(sExamDepAdminAddress.size() >0 && exam.getFixEmpAdmin()!=null  && exam.getFixEmpAdmin()){
							//CommonHelper.sendMsg2Email(sExamDepAdminAddress,""+LangHelper.getLanguageByKey("auto_1711")+"", setHtmlContent(""+LangHelper.getLanguageByKey("examinationtask")+"",name+"("+LangHelper.getLanguageByKey("auto_1702")+":"+empUserStr+")",date,i+1));
							for(String address: sExamDepAdminAddress){
								if(!empAddressMapArray.containsKey(address)){//不包含该地址，则初始化list
									empAddressMapArray.put(address, new ArrayList<JSONObject>());
								}
								JSONObject jobj=new JSONObject();								
								jobj.put("type", ""+LangHelper.getLanguageByKey("examinationtask")+"");
								jobj.put("name", exam.getName());
								jobj.put("createTime",exam.getCreateDate()!=null ?exam.getCreateDate().toString():"");
								jobj.put("startTime",exam.getStartTime()!=null ? (new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm")).format(exam.getStartTime()):"");
								jobj.put("endTime",exam.getDeadline()!=null ? (new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm")).format(exam.getDeadline()):"");
								jobj.put("targetType",""+LangHelper.getLanguageByKey("auto_1703")+"");
								jobj.put("preDays",i);
								jobj.put("remark",exam.getProfile() );

								empAddressMapArray.get(address).add(jobj);
							}
						}


					}
				}
			}

			/***********************问卷*******************/
			List<Questionnaire> questionnaireList =  dao.findByHQL(oSession,"from Questionnaire as E  where E.isPart=0 and E.state = 1",Questionnaire.class);//查询开放的问卷
			for(Questionnaire member :questionnaireList){
				if(member.getStartTime() !=null){

					Timestamp startTime=CommonHelper.getZeroTimeStamp(new Timestamp(member.getStartTime().getTime()),-1);//将开始时间的判断起始点修改为开始时间第二天零点
					if(nowTS.before(startTime)){//未开始
						Timestamp dayb1=CommonHelper.getZeroTimeStamp(startTime,1);//开始时间前1天零点零分零秒时间戳
						List<Timestamp>  ls=questionnaireMapArray.get(member.getId()) != null ? (List<Timestamp>)questionnaireMapArray.get(member.getId()) : new ArrayList<>();
						if(questionnaireMapArray.containsKey(member.getId()) &&ls.size() >0 && dayb1.equals(ls.get(0)) ){
							continue;
						}

						Timestamp dayb2=CommonHelper.getZeroTimeStamp(startTime,2);//开始时间前2天的零点零分零秒时间戳
						Timestamp dayb3=CommonHelper.getZeroTimeStamp(startTime,3);//开始时间前3天的零点零分零秒时间戳
						List<Timestamp> timeList=new ArrayList<>();
						timeList.add(dayb1);
						timeList.add(dayb2);
						timeList.add(dayb3);
						try {
							lock.lock();
							questionnaireMapArray.put(member.getId(), timeList);
						} catch (Exception e) {
							e.printStackTrace();
						} finally{
							lock.unlock();
						}
					}else{//班级已开始
						try {
							lock.lock();
							questionnaireMapArray.put(member.getId(), new ArrayList<>());
						} catch (Exception e) {
							e.printStackTrace();
						} finally{
							lock.unlock();
						}
					}			 
				}
			}

			for(Object obj :questionnaireMapArray.keySet()){
				List<Timestamp> li=(List<Timestamp>) questionnaireMapArray.get(obj);
				for(int i=0;i<li.size();i++){
					if( li.get(i) != null &&  CommonHelper.getZeroTimeStamp(nowTS, 0).equals(li.get(i))){//每天零点执行一次，判断当前时间的零点是否等于前i+1天的时间零点的时间(nowTS.getTime() -li.get(i).getTime()) > 0 && (nowTS.getTime() -li.get(i).getTime()) <1000  精度过高时间可能会有延迟
						Questionnaire questionnaire=dao.findById(oSession,(String)obj, Questionnaire.class);
						String name=questionnaire.getName();
						String date=CommonHelper.formatTimestamp(questionnaire.getStartTime(), "yyyy/MM/dd");
						//查询所有学员邮箱
						//部门人数+人员，去除重复人员
//						List<Employee> courseMemberList=questionnaire.getEmployeeMemberList(oSession,dao,true);
//						Set<Employee> employeeSet=new HashSet<Employee>(courseMemberList);//记录所有成员的ID	
						Set<Employee> employeeSet=questionnaire.getAllValidEmployeeSet();//记录所有成员的ID	
						
						//发送邮件到问卷的管理员（包括问卷创建人）
						Set<Employee> qAdmin=new HashSet<Employee>();
						qAdmin.add(questionnaire.getEmployee());//问卷创建人
						/*for(Employee emp:questionnaire.getAdminSet()){//问卷管理员
							qAdmin.add(emp);
						}*/
						Set<String> sQAdminAddress=new HashSet<String>();
						for(Employee employee: qAdmin){
							if(employee.getEmail() != null  && CommonHelper.isEmail(employee.getEmail())){
								sQAdminAddress.add(employee.getEmail());
							}
						}
						if(sQAdminAddress.size() >0  && questionnaire.getFixAdmin()!=null  && questionnaire.getFixAdmin()){
							//CommonHelper.sendMsg2Email(sQAdminAddress,""+LangHelper.getLanguageByKey("auto_1712")+"", setHtmlContent(""+LangHelper.getLanguageByKey("4000_00")+"",name,date,i+1));
							for(String address: sQAdminAddress){
								if(!empAddressMapArray.containsKey(address)){//不包含该地址，则初始化list
									empAddressMapArray.put(address, new ArrayList<JSONObject>());
								}
								JSONObject jobj=new JSONObject();								
								jobj.put("type", ""+LangHelper.getLanguageByKey("4000_00")+"");
								jobj.put("name", questionnaire.getName());
								jobj.put("createTime",questionnaire.getCreateTimeEx()!=null ? (new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm")).format(questionnaire.getCreateTimeEx()):"");
								jobj.put("startTime",questionnaire.getStartTime()!=null ? (new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm")).format(questionnaire.getStartTime()):"");
								jobj.put("endTime",questionnaire.getEndTime()!=null ? (new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm")).format(questionnaire.getEndTime()):"");
								jobj.put("targetType",""+LangHelper.getLanguageByKey("auto_1713")+"");
								jobj.put("preDays",i);
								jobj.put("remark", questionnaire.getRemark());
													
								empAddressMapArray.get(address).add(jobj);
							}
							
						}

						Map<Department,Set<Employee>>qDepEmpMap = new HashMap<Department,Set<Employee>>();//问卷部门下不同部门对应的学员集合
						
						//向所有学员发送邮件
						Set<String> sAddress=new HashSet<String>();
						for(Employee employee: employeeSet){
							if(employee.getEmail() != null  && CommonHelper.isEmail(employee.getEmail())){
								sAddress.add(employee.getEmail());
							}
							
							//发送邮件到问卷的学员的上级
							if(qDepEmpMap.containsKey(employee.getDepartment())){
								Set<Employee> empSet=(Set<Employee>) qDepEmpMap.get(employee.getDepartment());
								empSet.add(employee);
								qDepEmpMap.put(employee.getDepartment(), empSet);
							}else{
								Set<Employee> eSet =new HashSet<Employee>();
								eSet.add(employee);
								qDepEmpMap.put(employee.getDepartment(),eSet);
							}
							
						}
						if(sAddress.size() >0 && questionnaire.getFixEmployee()!=null && questionnaire.getFixEmployee()){
							//CommonHelper.sendMsg2Email(sAddress,""+LangHelper.getLanguageByKey("auto_1431")+"", setHtmlContent(""+LangHelper.getLanguageByKey("4000_00")+"",name,date,i+1));
							for(String address: sAddress){
								if(!empAddressMapArray.containsKey(address)){//不包含该地址，则初始化list
									empAddressMapArray.put(address, new ArrayList<JSONObject>());
								}
								JSONObject jobj=new JSONObject();								
								jobj.put("type", ""+LangHelper.getLanguageByKey("4000_00")+"");
								jobj.put("name", questionnaire.getName());
								jobj.put("createTime",questionnaire.getCreateTimeEx()!=null ? (new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm")).format(questionnaire.getCreateTimeEx()):"");//date后的时分秒自动清零无法获取
								jobj.put("startTime",questionnaire.getStartTime()!=null ? (new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm")).format(questionnaire.getStartTime()):"");
								jobj.put("endTime",questionnaire.getEndTime()!=null ? (new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm")).format(questionnaire.getEndTime()):"");
								jobj.put("targetType",""+LangHelper.getLanguageByKey("auto_1714")+"");
								jobj.put("preDays",i);
								jobj.put("remark", questionnaire.getRemark());
													
								empAddressMapArray.get(address).add(jobj);
							}
						}
						//遍历问卷部门学员map
						Set<String> sQDepAdminAddress=new HashSet<String>();//问卷管理员邮箱地址
						for(Department dep : (Set<Department>)qDepEmpMap.keySet()){
							sQDepAdminAddress=new HashSet<String>();
							List<Employee> depAdmin=dep.getPrimaryEmployee(oSession,dao); 
							for(Employee employee: depAdmin){
								if(employee.getEmail() != null  && CommonHelper.isEmail(employee.getEmail())){
									sQDepAdminAddress.add(employee.getEmail());
								}
							}
						}
							/*Set<Employee> studentSet=qDepEmpMap.get(dep);
							String empUserStr="";//记录该问卷下所有学员的名称
							for(Employee emp: studentSet){
								empUserStr+=emp.getName()+";";  
							}		*/
						if(sQDepAdminAddress.size() >0 && questionnaire.getFixEmpAdmin()!=null && questionnaire.getFixEmpAdmin()){
							//CommonHelper.sendMsg2Email(sQDepAdminAddress,""+LangHelper.getLanguageByKey("auto_1715")+"", setHtmlContent(""+LangHelper.getLanguageByKey("4000_00")+"",name+"("+LangHelper.getLanguageByKey("auto_1702")+":"+empUserStr+")",date,i+1));
							for(String address: sQDepAdminAddress){
								if(!empAddressMapArray.containsKey(address)){//不包含该地址，则初始化list
									empAddressMapArray.put(address, new ArrayList<JSONObject>());
								}
								JSONObject jobj=new JSONObject();								
								jobj.put("type", ""+LangHelper.getLanguageByKey("4000_00")+"");
								jobj.put("name", questionnaire.getName());
								jobj.put("createTime",questionnaire.getCreateTimeEx()!=null ? (new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm")).format(questionnaire.getCreateTimeEx()):"");
								jobj.put("startTime",questionnaire.getStartTime()!=null ? (new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm")).format(questionnaire.getStartTime()):"");
								jobj.put("endTime",questionnaire.getEndTime()!=null ? (new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm")).format(questionnaire.getEndTime()):"");
								jobj.put("targetType",""+LangHelper.getLanguageByKey("auto_1703")+"");
								jobj.put("preDays",i);
								jobj.put("remark", questionnaire.getRemark());

								empAddressMapArray.get(address).add(jobj);
							}
						}

					}
				}
			}	

			//遍历发送邮件
			for(String address: empAddressMapArray.keySet()){
				String htmlContent=CommonHelper.setStudyItemsHtmlContent(empAddressMapArray.get(address));
				Set<String> targetMailAddress=new HashSet<String>();
				targetMailAddress.add(address);
				CommonHelper.sendMsg2Email(targetMailAddress, ""+LangHelper.getLanguageByKey("auto_1716")+"", htmlContent);
			}			
			
			
		} catch (Exception ep) {
			ep.printStackTrace();
		}
		return false;

	}
	
	public String setHtmlContent(String title,String name,String date,int day){
	//	String str="<h3>"+LangHelper.getLanguageByKey("auto_1717")+""+title+""+LangHelper.getLanguageByKey("auto_1603")+"<b>"+name+ "</b>"+LangHelper.getLanguageByKey("auto_1718")+""+(day+1)+""+LangHelper.getLanguageByKey("auto_1719")+"<h3>";
		String htmlStr=
				"<p><span style='font-family:&quot;Microsoft YaHei UI&quot;font-size:15px;font-variant-numeric:normal;font-variant-east-asian:normal;line-height:22.5px;white-space:normal;widows:1;background-color:#FFFFFF;'>"+LangHelper.getLanguageByKey("auto_1720")+"</span></p>"
				+ "<p></p>"
				+ "<div style='font-family:&quot;Microsoft YaHei UI&quot;font-size:14px;font-variant-numeric:normal;font-variant-east-asian:normal;line-height:21px;white-space:normal;widows:1;background-color:#FFFFFF;'><span style='font-size:15px;background-color:rgba(0, 0, 0, 0);'>&nbsp; &nbsp; "+LangHelper.getLanguageByKey("auto_1721")+"</span><b style='color:#FF0000;font-size:19px;line-height:28.5px;background-color:transparent;'>"+name+" ("+date+")</b>"
				+"&nbsp;<span style='font-size:15px;'>"+LangHelper.getLanguageByKey("auto_1718")+"<strong><span style='font-size: 18px;'>"+day+"</span></strong>"+LangHelper.getLanguageByKey("auto_1719")+"</span></div>";
		return htmlStr;
	}

}
