package com.supcon.trainWeb.Entity;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.supcon.commonResource.CommonHelper;
import com.supcon.commonResource.Dao.Impl.BaseDaoNoGenericsImp;
import com.supcon.commonResource.GlobalInfo;
import com.supcon.commonResource.LangHelper;
import com.supcon.trainWeb.Entity.enumClass.CourseTaskType_enum;
import com.supcon.trainWeb.Server.CourseServer;
import org.hibernate.Session;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.OneToMany;
import javax.persistence.OrderColumn;
import javax.persistence.Table;
import javax.servlet.http.HttpServletRequest;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
@Entity 
@Table
public class CourseTaskVideo  extends CourseTaskBase{

	@Override
	public String getTypeText()
	{
		return ""+LangHelper.getMessage("videotask")+"";
	}
	public String getType()
	{
		return "videotask";
	}

	public CourseTaskVideo()
	{
		
		setCourseTaskType(CourseTaskType_enum.videotask);
		setCourseVideoItems(new ArrayList<CourseVideoItem>());
		setCourseTaskBases(new ArrayList<CourseTaskBase>());
	}

	@Column(nullable = true)
	private int fromSourceType;  //1：来自本地 //2来自培训资源//3来自其他课程
	
	@Column
	private int minviewTime;  //最少观察时间
	
	public int getMinviewTime() {
		return minviewTime;
	}

	public void setMinviewTime(int minviewTime) {
		this.minviewTime = minviewTime;
	}
	
	public int getFromSourceType() {
		return fromSourceType;
	}
	public void setFromSourceType(int fromSourceType) {
		this.fromSourceType = fromSourceType;
	}

	@Column
	private boolean bcanquicklylook;//是否允许快进
	
	@Column
	private String uploadFileName;
	
	@OneToMany(cascade=CascadeType.ALL,fetch = FetchType.LAZY)
	@JoinColumn(name="courseVideoItem")
	@OrderColumn(name="courseVideoItemId")  
	private List<CourseVideoItem>  courseVideoItems;
	
	@ManyToOne (fetch = FetchType.LAZY )// 删除时撤销所有的外键关联
	@JoinColumn(name = "resource_ID", nullable = true)
	private ResourceItem resourceItem;

	// 考生在线验证
	@Column
	private Boolean checkOnlinePermission;

	// 在线验证次数
	@Column
	private Integer checkOnlineTime;
	
	public ResourceItem getResourceItem() {
		return resourceItem;
	}
	public void setResourceItem(ResourceItem resourceItem) {
		this.resourceItem = resourceItem;
	}
		
	public List<CourseVideoItem> getCourseVideoItems() {
		return courseVideoItems;
	}
	public void setCourseVideoItems(List<CourseVideoItem> courseVideoItems) {
		this.courseVideoItems = courseVideoItems;
	}

	public Boolean getCheckOnlinePermission() {
		return checkOnlinePermission != null ? checkOnlinePermission : false;
	}

	public void setCheckOnlinePermission(Boolean checkOnlinePermission) {
		this.checkOnlinePermission = checkOnlinePermission;
	}

	public Integer getCheckOnlineTime() {
		return checkOnlineTime;
	}

	public void setCheckOnlineTime(Integer checkOnlineTime) {
		this.checkOnlineTime = checkOnlineTime;
	}

	@Override
	public CourseTaskAnswerBase createAnswer(Map<String, String[]> request,BaseDaoNoGenericsImp baseDao,Session session) {
		// TODO Auto-generated method stub
		CouserVideoAnswer couserScormAnswer = new CouserVideoAnswer();
		couserScormAnswer.setCourseTask(this);
		couserScormAnswer.setProcess(100);
		
		couserScormAnswer.setVideoItem(CommonHelper.getParam(request,"itemId"));
		
		return couserScormAnswer;
	}
	@Override
	public CourseTaskAnswerBase createAnswer(Map<String, String[]> request, CourseServer courseServer, JSONObject temp ,Session session) throws Exception {
		
		return createAnswer(request, courseServer.getDao(),session);
	}
	
	
	@Override
	public void getJsonData(JSONObject temp ,HttpServletRequest request) {
		// TODO Auto-generated method stub
	 	 
		super.getJsonData(temp, request);
		
		temp.put("fileName","");
		temp.put("otherId", "");
        temp.put("otherName", "");	
		temp.put("filePath", this.getFilePath());
		
		temp.put("finishtype",this.getFinishtype());
		temp.put("bcanquicklylook", this.isBcanquicklylook()?"true":"false");
		temp.put("fromtype", this.getFromSourceType());
		temp.put("minviewTime",this.getMinviewTime());

//		String requestUrl = CommonHelper.getServerScheme(request) //当前链接使用的协议
//					+"://" + request.getServerName()//服务器地址
//					+ ":" + CommonHelper.getServerPort(request) //端口号
//					//+ request.getContextPath()//+"/"+"source" //应用名称，如果应用名称为
//				  ; //请求参数

		// 代理后拿不到真实的端口(31501)，改为相对路径预览
		String str1 = "";
		if(this.getFilePath() != null && !this.getFilePath().isEmpty()) {
			str1 = GlobalInfo.getResourceUrl() + this.getFilePath();
		}

		temp.put("minviewtime", this.getMinviewTime());
		temp.put("finishtype", this.getFinishtype());
		/*  if(this.getFromSourceType()==2) {
			  temp.put("otherId", "");
			  temp.put("otherName", this.getUploadFileName());
		  }else {
			  temp.put("fileName",this.getUploadFileName());
		}*/
		JSONArray arrJson=new JSONArray();
		if(this.getUploadFileName() != null && !this.getUploadFileName().isEmpty() && ( this.getCourseVideoItems() == null ||  this.getCourseVideoItems().size() == 0)){//兼容旧数据

			if(this.getFromSourceType()==2) {
				temp.put("otherId", "");
				temp.put("otherName", this.getUploadFileName());
			} else {
				temp.put("fileName",this.getUploadFileName());
			}

			JSONObject object= new JSONObject();

			if(this.getFromSourceType()==2) {
				object.put("otherId", "");
				object.put("otherName", this.getUploadFileName());
			}else {
				object.put("fileName",this.getUploadFileName());
			}
			object.put("fileName",this.getUploadFileName());
			object.put("filePath", this.getFilePath());
			object.put("id",UUID.randomUUID().toString().replace("-", "") );
			arrJson.add(object);
		}

		String itemId =request.getParameter("itemId");


		if(this.getCourseVideoItems() != null && this.getCourseVideoItems().size() > 0 ){

			for(CourseVideoItem item : this.getCourseVideoItems()){

				if(itemId != null && !itemId.isEmpty() && itemId.equals(item.getId())){

					if(this.getFromSourceType()==2) {

						temp.put("otherId", "");
						temp.put("otherName", item.getUploadFileName());
					}else {

						temp.put("fileName",item.getUploadFileName());
					}
					temp.put("filePath", item.getUrlServerPath());

					str1 = GlobalInfo.getResourceUrl() + item.getUrlServerPath();
				}



				JSONObject object= new JSONObject();


				object.put("otherName", item.getUploadFileName());

				object.put("fileName",item.getUploadFileName());

				object.put("filename",item.getUploadFileName());


				if(item.getLecturer() != null){
					object.put("lectureid",item.getLecturer().getId());
					object.put("lectureName",item.getLecturer().getName());
				}
				object.put("filePath", item.getUrlServerPath());

				object.put("id",item.getId() );
				arrJson.add(object);
			}

		}
		temp.put("fileList",arrJson);
		temp.put("url", str1);
		temp.put("checkOnlinePermission", this.getCheckOnlinePermission());
		temp.put("checkOnlineTime", this.getCheckOnlineTime() != null ? this.getCheckOnlineTime() : 0);

	}
	public boolean isBcanquicklylook() {
		return bcanquicklylook;
	}
	public void setBcanquicklylook(boolean bcanquicklylook) {
		this.bcanquicklylook = bcanquicklylook;
	}
	public String getUploadFileName() {
		return uploadFileName;
	}
	public void setUploadFileName(String uploadFileName) {
		this.uploadFileName = uploadFileName;
	}
	@Override
	public CourseTaskVideo clone() throws CloneNotSupportedException {
		
		CourseTaskVideo c_courseTaskWord=(CourseTaskVideo)(super.clone());
		c_courseTaskWord.setCourseTaskBases(new ArrayList<CourseTaskBase>());
		c_courseTaskWord.setOwner(null);
		c_courseTaskWord.setCourseVideoItems(new ArrayList<CourseVideoItem>());
		
		if(this.getCourseVideoItems() != null){
			for(CourseVideoItem item : this.getCourseVideoItems()){
				try {
					c_courseTaskWord.getCourseVideoItems().add(item.getClone());
				} catch (Exception e) {
 					e.printStackTrace();
				}
			}
		}
		
		

	 
		return c_courseTaskWord;
	}
	@Override
	public Float getClassHour() {
		
		return getMinviewTime()+0f;
	}
	
	@Override
	public Double getMemberTaskScore(CourseMemberAnswer courseMemberAnswer) {
		if(this.getRefTask() != null)
		{
			return this.getRefTask().getMemberTaskScore(courseMemberAnswer);
		}
		return null;
	}
}

 
