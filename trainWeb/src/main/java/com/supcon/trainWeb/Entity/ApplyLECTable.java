package com.supcon.trainWeb.Entity;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.supcon.Mediator.IMediator;
import com.supcon.TableObj.TableBasic;
import com.supcon.TableObj.TableFieldRole;
import com.supcon.commonResource.CommonHelper;
import com.supcon.commonResource.Dao.Impl.BaseDaoNoGenericsImp;
import com.supcon.commonResource.DataRow;
import com.supcon.commonResource.Entity.CommTree;
import com.supcon.commonResource.Entity.GlobleCodeMsg;
import com.supcon.commonResource.Entity.enumClass.SystemCodeType_Enum;
import com.supcon.commonResource.GlobalInfo;
import com.supcon.commonResource.LangHelper;
import com.supcon.commonResource.util.DistributionBaseMgr;
import com.supcon.commonResource.util.RedisKeyFactory;
import com.supcon.commonResource.util.RedisStringUtil;
import com.supcon.organizeEntity.Employee;
import org.hibernate.Session;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;
import javax.servlet.http.HttpServletRequest;
import java.io.File;
import java.io.IOException;
import java.sql.Timestamp;
import java.text.ParseException;
import java.util.ArrayList;
import java.util.Map;
import java.util.UUID;

@Entity
@Table
public class ApplyLECTable extends TableBasic {
	public static String tableName = "ApplyLECTable";

	public TableBasic copyInner() {
		return new ApplyLECTable();
	}

	public ApplyLECTable() {
	}


	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "lecturecourse", nullable = true)
	private Course course;


	public Course getCourse() {
		return course;
	}

	public void setCourse(Course course) {
		this.course = course;
	}

	@Column
	private	String  source; //记录课程来源，addCourse新建课程，chooseCourse选择已有课程

	public String getSource() {
		return source;
	}

	public void setSource(String source) {
		this.source = source;
	}

	@Column
	private	String  copyCourseId; //记录复制课程ID

	public String getCopyCourseId() {
		return copyCourseId;
	}

	public void setCopyCourseId(String copyCourseId) {
		this.copyCourseId = copyCourseId;
	}

	@Override
	public String getTableCanEditFieldJsonData() {
		// TODO Auto-generated method stub
		JSONArray ret =  new JSONArray();		

		JSONObject temp = new JSONObject();
		temp = new JSONObject();
		temp.put("role", TableFieldRole.role_listbutton.toString());
		temp.put("ctrlid", "selectAddOrChoose");
		temp.put("name", "auto_1658");
		temp.put("systemrequired","true");
		temp.put("required","0000_required");
		ret.add(temp);


		temp = new JSONObject();
		temp.put("role", TableFieldRole.role_applyTeacher.toString());
		temp.put("ctrlid", "editLecturer");
		temp.put("name",  "auto_1659" );
		temp.put("systemrequired","true");
		temp.put("required","0000_required");
		ret.add(temp);
		
		temp = new JSONObject();
		temp.put("role", TableFieldRole.role_applyLecCourse.toString());
		temp.put("ctrlid", "courseCnane");
		temp.put("name",  "4000_30" );
		temp.put("systemrequired","false");
		temp.put("required","0000_required");
		ret.add(temp);
		
		
		/*temp = new JSONObject();
		temp.put("role", TableFieldRole.role_applyLecCourse.toString());
		temp.put("ctrlid", "chooseC");
		temp.put("name",  "auto_1660" );
		temp.put("systemrequired","true");
		temp.put("required", "0000_required" );
		ret.add(temp);*/
		
		temp = new JSONObject();
		temp.put("role", TableFieldRole.role_mulinput.toString());
		temp.put("ctrlid", "editQuestionnaireDlg_remark");
		temp.put("name", "auto_1661");
		temp.put("systemrequired","false");
		temp.put("required","auto_1433");
		ret.add(temp);
		
		temp = new JSONObject();
		temp.put("role", TableFieldRole.role_mulinput.toString());
		temp.put("ctrlid", "editQuestionnaireDlg_goal");
		temp.put("name", "0000_5");
		temp.put("systemrequired","false");
		temp.put("required","auto_1433");
		ret.add(temp);
		
		temp = new JSONObject();
		temp.put("role", TableFieldRole.role_applyLecCourseImg.toString());
		temp.put("ctrlid", "editEmployeeDlg_photo");
		temp.put("name", "auto_1662");
		temp.put("systemrequired","false");
		temp.put("required","auto_1433");
		ret.add(temp);
		
		temp = new JSONObject();
		temp.put("role", TableFieldRole.role_applyLecCourseType.toString());
		temp.put("ctrlid", "editQuestionnaireDlg_type");
		temp.put("name", "4000_02");
		temp.put("systemrequired","true");
		temp.put("required","0000_required");
		ret.add(temp);
		

		temp = new JSONObject();
		temp.put("role", TableFieldRole.role_singleinput.toString());
		temp.put("ctrlid", "editQuestionnaireDlg_score");
		temp.put("name", "4000_31");
		temp.put("systemrequired","false");
		temp.put("required","auto_1433");
		ret.add(temp);
		
		temp = new JSONObject();
		temp.put("role", TableFieldRole.role_listbutton.toString());
		temp.put("ctrlid", "editQuestionnaireDlg_isOpen");
		temp.put("name", "auto_1663");
		temp.put("systemrequired","false");
		temp.put("required","auto_1433");
		ret.add(temp);
		
		temp = new JSONObject();
		temp.put("role", TableFieldRole.role_applyLecCourseWf.toString());
		temp.put("ctrlid", "editQuestionnaireDlg_wf");
		temp.put("name", "auto_1664");
		temp.put("systemrequired","true");
		temp.put("required","0000_required");
		ret.add(temp);
		
		temp = new JSONObject();
		temp.put("role", TableFieldRole.role_applyLecCoursePlan.toString());
		temp.put("ctrlid", "editQuestionnaireDlg_plan");
		temp.put("name", "auto_652");
		temp.put("systemrequired","false");
		temp.put("required","auto_1433");
		ret.add(temp);
		
		temp = new JSONObject();
		temp.put("role", TableFieldRole.role_datetime.toString());
		temp.put("ctrlid", "editQuestionnaireDlg_starttime_course");
		temp.put("name", "0000_starttime");
		temp.put("systemrequired","false");
		temp.put("required","auto_1433");
		ret.add(temp);

		temp = new JSONObject();
		temp.put("role", TableFieldRole.role_datetime.toString());
		temp.put("ctrlid", "editQuestionnaireDlg_endtime_course");
		temp.put("name", "0000_endtime");
		temp.put("systemrequired","false");
		temp.put("required","auto_1433");
		ret.add(temp);
		
		temp = new JSONObject();
		temp.put("role", TableFieldRole.role_listbutton.toString());
		temp.put("ctrlid", "editQuestionnaireDlg_isCommon");
		temp.put("name", "z_0072");
		temp.put("systemrequired","false");
		temp.put("required","auto_1433");
		ret.add(temp);
		
		temp = new JSONObject();
		temp.put("role", TableFieldRole.role_mulinput.toString());
		temp.put("ctrlid", "ApplyLEC_TextBox_Reason");
		temp.put("name", "4000_44");
		temp.put("systemrequired","false");
		temp.put("required","auto_1433");
		ret.add(temp);
		
		return ret.toString();
	}
	
	
	@Override
	public void setRowDataForList(DataRow oRow, HttpServletRequest request) {
	}


	@Override
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public void doCompile(Session session, BaseDaoNoGenericsImp dao) {
		if(course != null){

			if( source != null && !source.isEmpty() && source.equals("chooseCourse") && copyCourseId != null &&  !copyCourseId.isEmpty()){//复制课程
				Course copycourse=dao.findById(session,copyCourseId,Course.class);	
				if( copycourse != null){
					JSONObject object = null;
					//删除前构造JSON对象，用于将更新复制后的对象
					object=getJsonObjetFromCourse(course);	
					course.setTable(null);
					dao.delete(session, course);
					course=null;
					try {
						course=copycourse.copy(session,dao, false);//复制课程
						updateCourse(dao, object, course, session, false,true);//更新复制后的课程对象
					} catch (Exception e) {
						// TODO Auto-generated catch block
						e.printStackTrace();
					}				 
				}
			}			
        	course.setCreateTime(new Timestamp(System.currentTimeMillis()));
			course.setPart(false);
			dao.update(session, course);

			//将课程添加到培训计划中
			if(course.getTrainPlan() != null){
				TrainPlan tp=dao.findById(session,course.getTrainPlan().getId(), TrainPlan.class);
				tp.getCourseSet().add(course);
				dao.update(session,tp);
			}

			for(Lecturer lecturer : course.getLecturerList()){
				if(lecturer != null){
					lecturer.getCourseList().add(course);
					dao.update(session,lecturer);
				}
			}
			RedisStringUtil redisStringUtil = GlobleCodeMsg.getInstance().getRedisStringUtil();
			redisStringUtil.deleteRefKey(RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB, Lecturer.class.getSimpleName()));
		}
	}

	@Override
	public void init(Session session, BaseDaoNoGenericsImp dao, Map<String, String[]> param) {
		source="";
		copyCourseId="";

		if(CommonHelper.getParam(param, "items") == null) {
			return;
		}
		
		JSONObject object = JSONObject.parseObject(CommonHelper.getParam(param, "items"));

		source=object.getString("source");		
		if(source != null  && source.equals("chooseCourse")){//来源为已有课程
			copyCourseId=object.getString("courseid");//待复制课程ID
		}

		boolean fromDelObj=false;
		if(course != null){
			//上传新文件时删除原来路径下的文件，路径下的文件若存在则删除
			if(course.getImgServerPath() != null && !course.getImgServerPath().isEmpty() && object.getString("imgurl") !=null && !object.getString("imgurl").isEmpty()){
				File sourceFile=new File(DistributionBaseMgr.download("").getPath(),course.getImgServerPath());
				if(sourceFile.exists()){
					sourceFile.delete();
				}	
			}
			if(course.getImgServerPath() == null || course.getImgServerPath().isEmpty() ){//原课程没有图像,则需要复制图像
				fromDelObj=false;
			}else if( object.getString("filePath") !=null && !object.getString("filePath").isEmpty() && !course.getImgServerPath().equals(object.getString("filePath"))){//原课程有图像,图像路径和传进来的图像路径不一样，则需要先删除图像，然后复制现图像				
				File sourceFile=new File(DistributionBaseMgr.download("").getPath(),course.getImgServerPath());
				if(sourceFile.exists()){
					sourceFile.delete();
				}	
				fromDelObj=false;			
			}else{//原课程有图像,图像路径和传进来的图像路径一样,直接复制文件路径
				fromDelObj=true;			
			}
			
			dao.delete(session, course);
			course=null;
			
		}

		course = new Course();//新建课程
		course.setCode(   GlobleCodeMsg.getInstance().getMaxCourseStr(dao,session) );
		
		course.setId(UUID.randomUUID().toString());			
		updateCourse(dao,object,course,session,false,fromDelObj);

	}

	public JSONObject getTableDetail(IMediator mediator, BaseDaoNoGenericsImp dao, Map<String, String[]> param) {

		JSONObject ret = new JSONObject();

		JSONObject object=new JSONObject();
		String lecturerids="";
		String lecturer="";
		object.put("source", source);			
		for(Lecturer Liter : course.getLecturerList())
		{
			if(lecturer.equals(""))
			{
				//lecturer = Liter.getAlias()+(Liter.getLecturerType()!=LecturerType_Enum.内部讲师?"":MessageFormat.format("({0})",Liter.getInnerLecturer().getName()));// 根据存储的资源文件key获取
				lecturer = Liter.getAlias();// 根据存储的资源文件key获取

				lecturerids = Liter.getId();
			}
			else
			{
				lecturerids+="##"+  Liter.getId();
				//lecturer +=","+ Liter.getAlias()+(Liter.getLecturerType()!=LecturerType_Enum.内部讲师?"":MessageFormat.format("({0})",Liter.getInnerLecturer().getName()));// 根据存储的资源文件key获取
				lecturer +=","+ Liter.getAlias();// 根据存储的资源文件key获取

			}
		}
		object.put("lecturers", lecturer);
		object.put("lecturerids", lecturerids);

		object.put("coursename", course.getName());
		object.put("courseid", copyCourseId);
		object.put("remark", course.getRemark());
		object.put("goal", course.getGoal());

		if (course.getImgServerPath() != null) {

		//	String requestUrl = CommonHelper.getServerScheme(GlobalInfo.getRequest()) //当前链接使用的协议
			//		+"://" + GlobalInfo.getRequest().getServerName()//服务器地址 
			//		+ ":" + CommonHelper.getServerPort(GlobalInfo.getRequest()) //端口号 
			//		+ GlobalInfo.getRequest().getContextPath() //应用名称，如果应用名称为
			//		; //请求参数	        
			//String  str=  requestUrl + "/CommonResource/downTrainHeadFile?imgUrl="+course.getImgServerPath(); 
			
			String  str=  DistributionBaseMgr.getPreViewUrl(GlobalInfo.getRequest(), course.getImgServerPath());
			
			object.put("imgurl",  str); 
			
			
			object.put("filePath",  course.getImgServerPath());  
			
			
		}else{
			object.put("imgurl", "");
			object.put("filePath", "");
		}
		if(course.getType() != null)
		{
			object.put("type", course.getType().getName());
			object.put("typeid", course.getType().getId());
		}
		object.put("score", course.getScore());		
		object.put("isopen", course.isOpen()?"1":"0");
		object.put("isCommon", course.getIsCommon() !=null && course.getIsCommon() ?"1":"0");

		if(course.getWfid() == null || course.getWfid().isEmpty()){
			object.put("wf", "");
			object.put("wfid", "");
		}else{

			/*ActionStart start = dao.findById(course.getWfid(), ActionStart.class);
			return LangHelper.getMessage(start.name) + " ("+LangHelper.getMessage("auto_1219")+":"  + start.getWfVersion()+")";*/

			object.put("wf", LangHelper.getMessage(mediator.getWorkFlowNameById(course.getWfid()))); 
			object.put("wfid",  course.getWfid());
		}

		if (course.getTrainPlan() != null) {
			object.put("plan", course.getTrainPlan().getName());
			object.put("planid", course.getTrainPlan().getId());
		}

		object.put("starttime", course.getStartTime() == null?"":course.getStartTime().toString() );
		object.put("endtime", course.getEndTime() == null?"": course.getEndTime().toString());
 
		ret.put("items", object);
		ret.put("remark", getRemark());


		getTableCommParam(mediator, dao, ret);

		return ret;
	}

	/*
	 * BaseDaoNoGenericsImp dao:数据操作的dao
	 * JSONObject object:带有参数的json对象
	 * Course course：待操作的课程
	 * Session session:当前的session会话
	 * boolean updateCourse:是否更新课程，true:更新，false:保存
	 * boolean delCourse：是否来自于待删除的课程对象，true:复制课程图像时直接复制图像路径，false:复制课程图像时复制图像文件
	 * 
	 * */
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public void updateCourse(BaseDaoNoGenericsImp dao,JSONObject object,Course course,Session session ,boolean updateCourse,boolean delCourse){

		course.setTable(this);
		course.setName(object.getString("coursename"));
		course.setRemark(object.getString("remark"));
		course.setGoal(object.getString("goal"));
		course.setOpen(object.getString("isopen").toString().equals("1") || object.getString("isopen").toString().equals("true"));
		course.setIsCommon(object.get("isCommon") !=null && (object.getString("isCommon").toString().equals("1") || object.getString("isCommon").toString().equals("true")));		

		course.setWfid(object.getString("wfid"));
		if (object.getString("score") != null  && !object.getString("score").trim().isEmpty() ) {
			try {
				course.setScore(Double.parseDouble(object.getString("score")));
			} catch (Exception e) {

			}
		}else{
			course.setScore(0);
		}
		course.setEmployee(dao.findById(session,this.getCreateTableEmployeeID(),Employee.class));
		course.setType(dao.findById( session, object.getString("typeid") , CommTree.class));

		if (object.getString("starttime") != null && !object.getString("starttime").trim().isEmpty() ) {
			try {
				course.setStartTime(CommonHelper.Paser((String) object.getString("starttime"), "yyyy-MM-dd HH:mm"));
			} catch (ParseException e1) {
				// TODO Auto-generated catch block
			}
		}else{
			course.setStartTime(null);
		}

		if (object.getString("endtime") != null && !object.getString("endtime").trim().isEmpty()) {
			try {
				course.setEndTime(CommonHelper.Paser((String) object.getString("endtime"), "yyyy-MM-dd HH:mm"));
			} catch (ParseException e) {
				// TODO Auto-generated catch block
			}
		}else{
			course.setEndTime(null);
		}	

		if(object.getString("imgurl") !=null && !object.getString("imgurl").isEmpty()) {//上传的图片文件路径
			course.setImgServerPath(object.getString("imgurl"));//获取当前文件路径在工程下的相对路径
		}else if(/*source != null  && source.equals("chooseCourse") &&*/ object.getString("filePath") !=null && !object.getString("filePath").isEmpty()){//选择已有课程，则复制已有课程的图像文件
			//object.getString("filePath")所对应的图像文件路径可能是1：复制的文件课程图像，这种情况下需要复制图像文件；2：待删除课程（也就是同意或者不同意表单时）的图像，这种情况下不需要复制图像后在删除文件，直接复制文件即可（因为原文件对应的对象已删除）	
			if(!delCourse){	//复制图像文件，防止两个对象共用一个文件,需要复制图像文件
				String newPath;
				try {
					newPath = CommonHelper.copyFileInSameDir(DistributionBaseMgr.download(object.getString("filePath")));
					course.setImgServerPath(newPath.replace(DistributionBaseMgr.download("").getPath(), "").replaceAll("\\\\", "/"));
				} catch (IOException e) {
					// TODO Auto-generated catch block
					e.printStackTrace();
				}
			}else{//文件对象已删除，这里不用复制文件后再删除该文件，直接复制文件路径		
				course.setImgServerPath(object.getString("filePath"));
			}
		}

		if(object.getString("planid") != null && !object.getString("planid").isEmpty())
		{//申请通过时将课程添加到计划对象中
			//dao.save(course);
			TrainPlan tp=dao.findById(session,object.getString("planid"), TrainPlan.class);
			course.setTrainPlan(tp);
			//tp.getCourseSet().add(course);
			//dao.update(tp);
		}

		if (object.getString("lecturerids") != null) {
			String[] jsonArray=object.getString("lecturerids").split("##");
			course.setLecturerList(new ArrayList<Lecturer>());
			//List<Lecturer> lecturerList=course.getLecturerList();
			for (int i = 0; i < jsonArray.length; i++) {
				if(jsonArray[i].isEmpty())
				{
					continue;
				}
				String id=jsonArray[i];
				Lecturer lecturer=dao.findById(session,id,Lecturer.class);
				if(lecturer != null){
					course.getLecturerList().add(lecturer);////申请通过时将课程添加到讲师对象中
				}
			}
		}
		course.setPart(true);
		course.setState(TrainState.nopublish);
		if(updateCourse){
			dao.update(session, course);
		}else{
			dao.save(session, course);
		}
	}

	//将待复制的课程对象中属性保存待JSONObject中
	public JSONObject getJsonObjetFromCourse(Course course){
		JSONObject object =new JSONObject();
		String lecids="";
		for(Lecturer  lec : course.getLecturerList()){
			lecids += lec.getId()+"##";
		}
		object.put("lecturerids", lecids);
		object.put("coursename", course.getName());
		object.put("remark", course.getRemark());
		object.put("goal", course.getGoal());
		object.put("imgurl", "");
		object.put("filePath", course.getImgServerPath() == null ? "" : course.getImgServerPath());
		object.put("typeid", course.getType().getId());
		object.put("score", course.getScore());
		object.put("isopen", course.isOpen());
		object.put("isCommon", course.getIsCommon() !=null && course.getIsCommon());
		object.put("wfid", course.getWfid());
		object.put("planid", course.getTrainPlan() == null ? "":course.getTrainPlan().getId());
		object.put("starttime", course.getStartTime() == null ? "" : course.getStartTime().toString());
		object.put("endtime", course.getEndTime() == null ? "" : course.getEndTime().toString());
		return object;
	}
	
	
	@Override
	public SystemCodeType_Enum getTableCodeType() {
		return SystemCodeType_Enum.Teaching_application_Code;
	}

}
