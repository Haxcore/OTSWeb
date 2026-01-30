package com.supcon.organizeEntity;


import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.sql.Timestamp;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Set;

import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.OneToMany;
import javax.persistence.OrderColumn;
import javax.persistence.Table;
import javax.servlet.http.HttpServletRequest;

import org.hibernate.Session;
import org.hibernate.annotations.Cascade;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.supcon.Mediator.IMediator;
import com.supcon.TableObj.TableBasic;
import com.supcon.TableObj.TableFieldRole;
import com.supcon.commonResource.CommonHelper;
import com.supcon.commonResource.DataRow;
import com.supcon.commonResource.GlobalInfo;
import com.supcon.commonResource.LangHelper;
import com.supcon.commonResource.Dao.Impl.BaseDaoNoGenericsImp;
import com.supcon.commonResource.Entity.DataDictionaryItem;
import com.supcon.commonResource.Entity.enumClass.Boolean_Enum;
import com.supcon.commonResource.Entity.enumClass.FileDirectory_Enum;
import com.supcon.commonResource.Entity.enumClass.SystemCodeType_Enum;
import com.supcon.commonResource.util.DistributionBaseMgr;

@Entity
@Table
public class ApplyADITable extends TableBasic {
	public static String tableName = "ApplyADITable";

	public TableBasic copyInner() {
		return new ApplyADITable();
	}

	public ApplyADITable() {
		setDegreeList(new ArrayList<Degree>());
	}

	
	@OneToMany(fetch = FetchType.LAZY, targetEntity = Degree.class)
	@Cascade(value = org.hibernate.annotations.CascadeType.SAVE_UPDATE)
	@JoinColumn(name = "ApplyADITable")
	@OrderColumn(name = "ApplyADITableIndex")
	private List<Degree> degreeList;

	public List<Degree> getDegreeList() {
		return degreeList;
	}

	public void setDegreeList(List<Degree> degreeList) {
		this.degreeList = degreeList;
	}

	@Override
	public void setRowDataForList(DataRow oRow, HttpServletRequest request) {
		// TODO Auto-generated method stub

	}
	
	@Override
	public String getTableCanEditFieldJsonData() {
		// TODO Auto-generated method stub
		JSONArray ret =  new JSONArray();

		JSONObject temp = new JSONObject();

		temp.put("role", TableFieldRole.role_mulinput.toString());

		temp.put("ctrlid", "ApplyADI_TextBox_Reason");
		temp.put("name", "4000_44");
		temp.put("systemrequired","false");
		temp.put("required", "auto_1433") ;


		ret.add(temp);

		temp = new JSONObject();

		temp.put("role", TableFieldRole.role_jqgrid.toString());


		temp.put("ctrlid", "ApplyADI_listtable");
		temp.put("name",  "3000_151" );
		temp.put("systemrequired","true");
		temp.put("required", "0000_required" );


		ret.add(temp);

		return ret.toString();
	}
	
	
	@Override
	public void doCompile(Session session, BaseDaoNoGenericsImp dao) {
		
		//String realPath=GlobalInfo.getRequest().getServletContext().getRealPath("/");
		String realPath =  GlobalInfo.getUploadPath();//资源上传路径
		
		for (int i = 0; i < this.getDegreeList().size(); ++i) {
			Degree dg=this.getDegreeList().get(i);
			
			 //将学位信息添加到用户属性，证书文件路径修改为正是路径
			EmployeeCef eduCef=dg.getEmployeeEDUCef();
			if(eduCef != null){
				File source=new File(realPath,eduCef.getFilePath());
				//File destDir=new File(GlobalInfo.getUploadCefFilePath(GlobalInfo.getRequest()));
				String filePath="";
				try {
//					 filePath=CommonHelper.copyFile(source,realPath+"/"+FileDirectory_Enum.uploadCefFilePath);
					 filePath= DistributionBaseMgr.copyFile(eduCef.getFilePath(), FileDirectory_Enum.uploadCefFilePath.toString());
					 
					 
				} catch (IOException e) {
					// TODO Auto-generated catch block
					e.printStackTrace();
					continue;
				}
				int index=filePath.indexOf(FileDirectory_Enum.uploadCefFilePath.toString())-1;
				if(index >= 0){
					String newPath=filePath.substring(index);
					eduCef.setFilePath(newPath);

					dao.update(session,eduCef);
				}
			}		
			 //将学位信息添加到用户属性，证书文件路径修改为正是路径
			EmployeeCef acaCef=dg.getEmployeeACACef();
			if(acaCef != null){
				File source=new File(realPath,acaCef.getFilePath());
				//File destDir=new File(GlobalInfo.getUploadCefFilePath(GlobalInfo.getRequest()));
				String filePath="";
				try {
//					 filePath=CommonHelper.copyFile(source,realPath+"/"+FileDirectory_Enum.uploadCefFilePath);
					 filePath= DistributionBaseMgr.copyFile(acaCef.getFilePath(), FileDirectory_Enum.uploadCefFilePath.toString());
				} catch (IOException e) {
					// TODO Auto-generated catch block
					e.printStackTrace();
					continue;
				}
				int index=filePath.indexOf(FileDirectory_Enum.uploadCefFilePath.toString())-1;
				if(index >= 0){
					String newPath=filePath.substring(index);
					acaCef.setFilePath(newPath);
					dao.update(session,acaCef);
				}
	
				
			}	
		
			
			Employee emp=dg.getApplyEmployee();	
			emp.getDegreeSet().add(dg);
			dao.update(session, dg);	
			
			dao.update(session, emp);				
		}
	}

	@Override
	public void init(Session session, BaseDaoNoGenericsImp dao, Map<String, String[]> param) {

		for (int i = 0; i < getDegreeList().size(); ++i) {//删除原来的学位信息集合
			EmployeeCef acaCef=getDegreeList().get(i).getEmployeeACACef();
			if(acaCef != null){//删除证书文件
				//acaCef.deleteStorageFile();
				acaCef=null;
			}
			dao.delete(session, getDegreeList().get(i));
		}
	
		getDegreeList().clear();

		JSONArray ary = CommonHelper.getParam(param, "items") != null ?   JSONArray.parseArray(CommonHelper.getParam(param, "items")) : new JSONArray();

		for (int i = 0; i < ary.size(); ++i) {
			JSONObject item = ary.getJSONObject(i);

			Degree plan = new Degree();
			plan.setApplyEmployee(dao.findById(session,item.getString("applyUserId"), Employee.class));

			try {
				plan.setAdminssionTime(CommonHelper.PaserToTimestammp(item.getString("adminssionTime"), "yyyy-M-d"));
			} catch (ParseException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}

			try {
				plan.setGraduationTime(CommonHelper.PaserToTimestammp(item.getString("graduationTime"), "yyyy-M-d"));
			} catch (ParseException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}


			plan.setGraduationSchool( item.getString("school"));

			plan.setProfessionalTypeDicItem(dao.findById(session, item.getString("professionalType"),DataDictionaryItem.class));

			if(item.getString("major") != null && ! item.getString("major").equals("")){
				plan.setMajor( item.getString("major"));
			}

			plan.setEducationDicItem(dao.findById(session, item.getString("education"),DataDictionaryItem.class));

			plan.setIsHigestEDU( item.getString("isHigestEDU").equals("")? Boolean_Enum.NULL: (item.getString("isHigestEDU").equals("0")?  Boolean_Enum.FALSE: Boolean_Enum.TRUE));

			if(item.getString("EDUCNumber") != null && ! item.getString("EDUCNumber").equals("")){
				plan.setEducationCNumber(item.getString("EDUCNumber"));
			}

			if(item.getString("degree") != null && ! item.getString("degree").equals("")){
				plan.setDegreeDicItem(dao.findById(session, item.getString("degree"),DataDictionaryItem.class));
			}

			plan.setIsHighestACA( item.getString("isHighestACA").equals("")? Boolean_Enum.NULL: (item.getString("isHighestACA").equals("0")?  Boolean_Enum.FALSE: Boolean_Enum.TRUE));

			if(item.getString("ACACNumber") != null && ! item.getString("ACACNumber").equals("")){
				plan.setAcaCNumber(item.getString("ACACNumber"));
			}

			if(item.getString("learningStyle") != null && ! item.getString("learningStyle").equals("")){
				plan.setLearningStyle(item.getString("learningStyle"));
			}else{
				plan.setLearningStyle("");
			}

			if(item.getString("EDUFileID") != null && ! item.getString("EDUFileID").equals("")){
				plan.setEmployeeEDUCef(dao.findById(session,item.getString("EDUFileID"), EmployeeCef.class));
			}else{
				plan.setEmployeeEDUCef(null);
			}

			if(item.getString("ACAFileID") != null && ! item.getString("ACAFileID").equals("")){
				plan.setEmployeeACACef(dao.findById(session,item.getString("ACAFileID"), EmployeeCef.class));
			}else{
				plan.setEmployeeACACef(null);
			} 
			plan.setTable(this);
			
			dao.save(session, plan);//关键一步，保存数据
			getDegreeList().add(plan);
		}

     }

	public JSONObject getTableDetail(IMediator mediator, BaseDaoNoGenericsImp dao, Map<String, String[]> param) {

		JSONObject ret = new JSONObject();

		JSONArray items = new JSONArray();
		for (int i = 0; i < this.getDegreeList().size(); ++i) {
			JSONObject item = new JSONObject();
			items.add(item);	
						
			item.put("id", this.getDegreeList().get(i).getId());
			item.put("applyUserName", this.getDegreeList().get(i).getApplyEmployee().getName());
			item.put("applyUserId", this.getDegreeList().get(i).getApplyEmployee().getId());
			item.put("adminssionTime", new SimpleDateFormat("yyyy-M-d").format(this.getDegreeList().get(i).getAdminssionTime()));
			item.put("graduationTime", new SimpleDateFormat("yyyy-M-d").format(this.getDegreeList().get(i).getGraduationTime()));
			item.put("school", this.getDegreeList().get(i).getGraduationSchool());
			item.put("professionalType",this.getDegreeList().get(i).getProfessionalTypeDicItem() == null ? "": this.getDegreeList().get(i).getProfessionalTypeDicItem().getId());
			item.put("professionalTypeValue", this.getDegreeList().get(i).getProfessionalTypeDicItem() == null ? "": CommonHelper.getDictionItemNameByID(GlobalInfo.getRequest(),dao,this.getDegreeList().get(i).getProfessionalTypeDicItem().getId()));
			item.put("major",  this.getDegreeList().get(i).getMajor() != null ?  this.getDegreeList().get(i).getMajor() :"" );
			item.put("education", this.getDegreeList().get(i).getEducationDicItem() == null ? "": this.getDegreeList().get(i).getEducationDicItem().getId());
			item.put("educationValue",this.getDegreeList().get(i).getEducationDicItem() == null ? "": CommonHelper.getDictionItemNameByID(GlobalInfo.getRequest(),dao,this.getDegreeList().get(i).getEducationDicItem().getId()));
			item.put("isHigestEDU", this.getDegreeList().get(i).getIsHigestEDU().equals(Boolean_Enum.NULL)? "":(this.getDegreeList().get(i).getIsHigestEDU().equals(Boolean_Enum.FALSE)? "0": "1"));			
			item.put("EDUCNumber",  this.getDegreeList().get(i).getEducationCNumber() != null ?  this.getDegreeList().get(i).getEducationCNumber() :"" );
			item.put("degree",  this.getDegreeList().get(i).getDegreeDicItem() != null ?  this.getDegreeList().get(i).getDegreeDicItem().getId() :"");
			item.put("degreeValue", this.getDegreeList().get(i).getDegreeDicItem() != null ? CommonHelper.getDictionItemNameByID(GlobalInfo.getRequest(),dao,this.getDegreeList().get(i).getDegreeDicItem().getId()) :"");
			item.put("isHighestACA", this.getDegreeList().get(i).getIsHighestACA().equals(Boolean_Enum.NULL)? "":(this.getDegreeList().get(i).getIsHighestACA().equals(Boolean_Enum.FALSE)? "0": "1"));			
			item.put("ACACNumber",  this.getDegreeList().get(i).getAcaCNumber() != null ?  this.getDegreeList().get(i).getAcaCNumber() :"" );
			item.put("learningStyle",  this.getDegreeList().get(i).getLearningStyle() != null ?  this.getDegreeList().get(i).getLearningStyle() :"" );
			
			EmployeeCef eduFileCef=this.getDegreeList().get(i).getEmployeeEDUCef();
			EmployeeCef acaFileCef=this.getDegreeList().get(i).getEmployeeACACef();		
			item.put("EDUFileID",  eduFileCef != null ?  eduFileCef.getId() :"" );
			item.put("EDUFileName",  eduFileCef != null ?  eduFileCef.getUploadFileName() :"" );
			item.put("EDUFiled", eduFileCef != null ?  createHtmlElement(eduFileCef.getId(),eduFileCef.getUploadFileName()):"" );
			
			item.put("ACAFileID",  acaFileCef != null ?  acaFileCef.getId() :"" );
			item.put("ACAFileName", acaFileCef != null ? acaFileCef.getUploadFileName() :"" );
			item.put("ACAFiled", acaFileCef != null ?  createHtmlElement(acaFileCef.getId(),acaFileCef.getUploadFileName()):"" );
		
		}

		ret.put("items", items);
		ret.put("remark", getRemark());

		getTableCommParam(mediator, dao, ret);

		return ret;
		
	}
	
	private String createHtmlElement(String fileID,String fileName){
		String down = "onclick=downCefFile(this)";
		String op = "<a href='javascript:void(0)' style='color: #803232; cursor: auto;' title='"+ fileName+ "' fileID='"+ fileID+ "'  "+ down+ ">"+ fileName + "</a>";
		return op;
	}
	
	@Override
	public SystemCodeType_Enum getTableCodeType() {
		return SystemCodeType_Enum.Academic_degree_Code;
	}
	
}
