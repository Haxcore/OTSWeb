package com.supcon.trainWeb.JobTask.Impl;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.text.ParseException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.locks.ReentrantLock;

import org.hibernate.Session;
import org.hibernate.Transaction;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.supcon.TableObj.TableState;
import com.supcon.commonResource.CommonHelper;
import com.supcon.commonResource.LangHelper;
import com.supcon.commonResource.TableHelper;
import com.supcon.commonResource.Dao.Impl.BaseDaoNoGenericsImp;
import com.supcon.commonResource.JobTask.*;
import com.supcon.commonResource.JobTask.enumClass.ScheduleEnum;
import com.supcon.organizeEntity.Department;
import com.supcon.organizeEntity.Employee;
import com.supcon.organizeEntity.EmployeeState;
import com.supcon.trainWeb.Entity.Course;
import com.supcon.trainWeb.Entity.TrainClass;
import com.supcon.trainWeb.Entity.TrainPlan;

public class TrainPlanWarnJobTask extends JobTaskBase{

	public TrainPlanWarnJobTask(BaseDaoNoGenericsImp dao) {
		super(dao);
	}

	//调度方式,子类重写该方法
	@Override
	public ScheduleEnum getScheduleStyle(){//零点调度
		return ScheduleEnum.zeroschedule;
	}

	@Override
	public boolean run(){
		try (Session oSession = dao.openSession()) {

			Timestamp nowTS=new Timestamp(System.currentTimeMillis());//当前时间
			List<String> oFitlerList = new ArrayList<String>();
			oFitlerList.add(" Q.class= TrainPlan  ");
			oFitlerList.add("Q.table.state  =" +  String.valueOf( TableState.OK.value ));
			List<TrainPlan> oTrainGoalList = dao.findByHQL(oSession,"from TrainPlan as Q " + TableHelper.buildfilter(oFitlerList, true)  ,TrainPlan.class);

			Map<String,JSONArray> trainPlanWarnMapArray = new HashMap<String,JSONArray>();//记录需要预警的培训计划，JSONArray（type：notImplement，培训计划未实施，course/trainclass：课程/班级未关闭,targetID:培训计划/课程/班级id）
			
			Map<String,List<JSONObject>> empAddressMapArray = new HashMap<String,List<JSONObject>>();//以邮箱地址为单位，list记录各个邮箱地址需要放的邮件内容
			
			
			for (int i = 0;  i < oTrainGoalList.size(); ++i) {	
				TrainPlan iter=oTrainGoalList.get(i);
				 
              //培训计划结束时间的当天零点进行预警，预警类型：未实施，则通知计划负责人；已实施但有逾期，则通知课程或班级对应的管理员
					
				JSONArray jArray=new JSONArray();
				
				Timestamp endBfOneDayZeroTime= iter.getEnd()!= null ? CommonHelper.getZeroTimeStamp(CommonHelper.getMonthZeroTimeStamp(iter.getEnd(),1,-1), 1):null;//结束时间的前一天零点时间

				boolean timeBfOneDay=endBfOneDayZeroTime == null ? false :  endBfOneDayZeroTime.getTime()  <= nowTS.getTime() &&  nowTS.getTime()<CommonHelper.getMonthZeroTimeStamp(iter.getEnd(),1,-1).getTime() ;//判断结束时间的是否达到判断范围[前一天零点,结束时间)

				Timestamp endAfOneDayZeroTime= iter.getEnd()!= null ? CommonHelper.getZeroTimeStamp(CommonHelper.getMonthZeroTimeStamp(iter.getEnd(),1,-1), -1):null;//结束时间的后一天零点时间
				Timestamp endAfTwoDaysZeroTime= iter.getEnd()!= null ? CommonHelper.getZeroTimeStamp(CommonHelper.getMonthZeroTimeStamp(iter.getEnd(),1,-1), -2):null;//结束时间的后两天零点时间
				
				boolean timeAfOneDay=endAfOneDayZeroTime == null ? false :  endAfOneDayZeroTime.getTime()  <= nowTS.getTime() &&  nowTS.getTime()< endAfTwoDaysZeroTime.getTime();//当前时间是否达到判断范围[后一天零点,后两天零点)
				
	            if(!timeBfOneDay  &&  !timeAfOneDay){//未到[前一天零点,结束时间)和[结束时间后一天零点,结束时间后两天零点)范围内
	            	continue;
	            }
			
			
				if(iter.getAllCourseSet().size() == 0 && iter.getAllTrainClassSet().size() == 0){//未实施
					
					JSONObject object=new JSONObject();
					object.put("type", "notImplement");//未实施
					object.put("targetID", iter.getId());//培训计划ID
					
					 if(timeBfOneDay){//到达[前一天零点,结束时间)范围内
						 object.put("enterTimeType", "before");//时间到达类型（before:前一天，after:后一天）
			         }else if(timeAfOneDay){//达到[结束时间后一天零点,结束时间后两天零点)
			        	 object.put("enterTimeType", "after");//时间到达类型（before:前一天，after:后一天）
			         }
					
					jArray.add(object);			
				}
 
				//判断对应的课程或班级是否关闭
				for(Course course : iter.getAllCourseSet()){

					if(!course.getIsClose()){//课程未关闭
						JSONObject object=new JSONObject();
						object.put("type", "course");//未关闭
						object.put("targetID", course.getId());//课程ID
						 if(timeBfOneDay){//到达[前一天零点,结束时间)范围内
							 object.put("enterTimeType", "before");//时间到达类型（before:前一天，after:后一天）
				         }else if(timeAfOneDay){//达到[结束时间后一天零点,结束时间后两天零点)
				        	 object.put("enterTimeType", "after");//时间到达类型（before:前一天，after:后一天）
				         }
						jArray.add(object);	
						
					}
					
				}

				for(TrainClass trainclass : iter.getAllTrainClassSet()){
					if(!trainclass.getIsClose()){//班级未关闭
						JSONObject object=new JSONObject();
						object.put("type", "trainclass");//未关闭
						object.put("targetID", trainclass.getId());//课程ID
						 if(timeBfOneDay){//到达[前一天零点,结束时间)范围内
							 object.put("enterTimeType", "before");//时间到达类型（before:前一天，after:后一天）
				         }else if(timeAfOneDay){//达到[结束时间后一天零点,结束时间后两天零点)
				        	 object.put("enterTimeType", "after");//时间到达类型（before:前一天，after:后一天）
				         }
						jArray.add(object);		
					}		
				}
				trainPlanWarnMapArray.put(iter.getId(), jArray);			
			}
			
			//遍历进行预警
			for(Object obj :trainPlanWarnMapArray.keySet()){
				JSONArray   gArray=(JSONArray) trainPlanWarnMapArray.get(obj);
				TrainPlan tp=dao.findById(oSession,obj.toString(), TrainPlan.class);
				
				for(int index=0;index< gArray.size();index++){
					JSONObject jon=gArray.getJSONObject(index);
					String overTimeStr=jon.get("enterTimeType") != null ?( jon.getString("enterTimeType").equals("before") ? ""+LangHelper.getLanguageByKey("auto_677")+"": ""+LangHelper.getLanguageByKey("auto_676")+"") : "";//前一天所逾期为否，后一天逾期为是						
					
					if(jon.getString("type").equals("notImplement")){//培训计划未实施，通知计划负责人

						Set<String> sAddress=new HashSet<String>();
						for(Employee employee: tp.getSupervisorSet()){
							if(employee.getEmail() != null  && CommonHelper.isEmail(employee.getEmail())){
								sAddress.add(employee.getEmail());
							}
						}
					

						for(String address: sAddress){
							if(!empAddressMapArray.containsKey(address)){//不包含该地址，则初始化list
								empAddressMapArray.put(address, new ArrayList<JSONObject>());
							}
							JSONObject jobj=new JSONObject();
							jobj.put("planName", tp.getName());
							jobj.put("start",tp.getStart()!=null ?CommonHelper.formatTimestamp( tp.getStart(), "yyyy-MM"):"");
							jobj.put("end",tp.getEnd()!=null ?CommonHelper.formatTimestamp( tp.getEnd(), "yyyy-MM"):"");
							jobj.put("overTime",""+LangHelper.getLanguageByKey("auto_677")+"");
							jobj.put("state",""+LangHelper.getLanguageByKey("auto_1722")+"");
							jobj.put("detail",""+LangHelper.getLanguageByKey("auto_1723")+"");
												
							empAddressMapArray.get(address).add(jobj);
						}


					}else if(jon.getString("type").equals("course")){//课程未关闭，通知课程管理员和计划负责人
						Course course=dao.findById(oSession, jon.getString("targetID"), Course.class);						
						
						Set<String> sAddress=new HashSet<String>();
						
						if(course.getEmployee().getEmail() != null  && CommonHelper.isEmail(course.getEmployee().getEmail())){//课程创建人
							sAddress.add(course.getEmployee().getEmail());
						}
						for(Employee employee: tp.getSupervisorSet()){
							if(employee.getEmail() != null  && CommonHelper.isEmail(employee.getEmail())){
								sAddress.add(employee.getEmail());
							}
						}
						
						for(Employee employee: course.getAdminSet()){//课程管理员
							if(employee.getEmail() != null  && CommonHelper.isEmail(employee.getEmail())){
								sAddress.add(employee.getEmail());
							}
						}
		
						
						for(String address: sAddress){
							if(!empAddressMapArray.containsKey(address)){//不包含该地址，则初始化list
								empAddressMapArray.put(address, new ArrayList<JSONObject>());
							}
							JSONObject jobj=new JSONObject();
							jobj.put("planName", tp.getName());
							jobj.put("start",tp.getStart()!=null ?CommonHelper.formatTimestamp( tp.getStart(), "yyyy-MM"):"");
							jobj.put("end",tp.getEnd()!=null ?CommonHelper.formatTimestamp( tp.getEnd(), "yyyy-MM"):"");
							jobj.put("overTime",overTimeStr);
							jobj.put("state",""+LangHelper.getLanguageByKey("auto_1724")+"");
							jobj.put("detail",""+LangHelper.getLanguageByKey("4000_30")+"("+course.getName()+")"+LangHelper.getLanguageByKey("auto_1725")+"");
							empAddressMapArray.get(address).add(jobj);							
						}

					}else if(jon.getString("type").equals("trainclass")){//班级未关闭，通知班级管理员和计划负责人
						TrainClass trainclass=dao.findById(oSession, jon.getString("targetID"), TrainClass.class);
						Set<String> sAddress=new HashSet<String>();
						
						if(trainclass.getEmployee().getEmail() != null  && CommonHelper.isEmail(trainclass.getEmployee().getEmail())){//班级创建人
							sAddress.add(trainclass.getEmployee().getEmail());
						}				
						for(Employee employee: tp.getSupervisorSet()){//计划负责人
							if(employee.getEmail() != null  && CommonHelper.isEmail(employee.getEmail())){
								sAddress.add(employee.getEmail());
							}
						}
						
						for(Employee employee: trainclass.getAdminSet()){//班级管理员
							if(employee.getEmail() != null  && CommonHelper.isEmail(employee.getEmail())){
								sAddress.add(employee.getEmail());
							}
						}
						
						for(String address: sAddress){
							if(!empAddressMapArray.containsKey(address)){//不包含该地址，则初始化list
								empAddressMapArray.put(address, new ArrayList<JSONObject>());
							}
							JSONObject jobj=new JSONObject();
							jobj.put("planName", tp.getName());
							jobj.put("start",tp.getStart()!=null ?CommonHelper.formatTimestamp( tp.getStart(), "yyyy-MM"):"");
							jobj.put("end",tp.getEnd()!=null ?CommonHelper.formatTimestamp( tp.getEnd(), "yyyy-MM"):"");
							jobj.put("overTime",overTimeStr);
							jobj.put("state",""+LangHelper.getLanguageByKey("auto_1724")+"");
							jobj.put("detail",""+LangHelper.getLanguageByKey("3000_78")+"("+trainclass.getName()+")"+LangHelper.getLanguageByKey("auto_1725")+"");
							empAddressMapArray.get(address).add(jobj);
						}
					}

				}
			}	
			if(!empAddressMapArray.isEmpty()){
				for(String address: empAddressMapArray.keySet()){
					String htmlContent=CommonHelper.setTrainPlanWarnHtmlContent(empAddressMapArray.get(address));
					Set<String> targetMailAddress=new HashSet<String>();
					targetMailAddress.add(address);
					CommonHelper.sendMsg2Email(targetMailAddress, ""+LangHelper.getLanguageByKey("auto_1726")+"", htmlContent);
				}
			}
			
		} catch (Exception ep) {
			ep.printStackTrace();
		}
		return false;

	}
	
}
