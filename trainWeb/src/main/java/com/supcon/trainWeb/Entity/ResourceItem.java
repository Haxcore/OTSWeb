package com.supcon.trainWeb.Entity;

import com.supcon.TableObj.TableBasic;
import com.supcon.commonResource.CommonHelper;
import com.supcon.commonResource.Dao.BaseDaoNoGenerics;
import com.supcon.commonResource.Entity.enumClass.SystemCodeType_Enum;
import com.supcon.commonResource.GlobalInfo;
import com.supcon.commonResource.LangHelper;
import com.supcon.commonResource.util.DistributionBaseMgr;
import com.supcon.commonResource.util.RedisStringUtil;
import com.supcon.organizeEntity.Employee;
import org.hibernate.Session;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;
import org.hibernate.annotations.Cascade;
import org.hibernate.annotations.GenericGenerator;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.Lob;
import javax.persistence.ManyToOne;
import javax.persistence.OneToMany;
import javax.persistence.Table;
import javax.persistence.Version;
import java.io.File;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

 

@Entity 
@Table  
public class ResourceItem  implements Cloneable {

	@Id
	@Column(name="id")
	 
	@GeneratedValue(generator="uuid")
	@GenericGenerator(name="uuid", strategy="uuid")
	private String id;

	@Version
	private int version; 

	public int getVersion() {
		return version;
	}
	@Column(name="code")
	private String code;
	
	
	public void UpdateCode(Session session,BaseDaoNoGenerics  dao,RedisStringUtil redisStringUtil,String type)
	{
		if(code == null || code.isEmpty())
		{
			int nCount =   Integer.valueOf(	dao.findCountByHQL(session,"select count(*) from ResourceItem",null).toString());
			
			SystemCodeType_Enum enumSystem=SystemCodeType_Enum.Resource_library_Code;
			
			if(type.equals("7")) {//资源库
				enumSystem=SystemCodeType_Enum.Resource_library_Code;
				
			}else if(type.equals("8")) {//课件库
				enumSystem=SystemCodeType_Enum.Courseware_library_Code;
				
			}else if(type.equals("9")) {//资源库
				enumSystem=SystemCodeType_Enum.Video_library_Code;
				
			}else if(type.equals("10")) {//图书库
				enumSystem=SystemCodeType_Enum.Book_library_Code;
				
			}
			
			
			Map<String,String> map=new HashMap<String,String> ();
			map.put("no",String.valueOf(nCount));		
			
			String codeFormat=CommonHelper.getCodeFormat(redisStringUtil, enumSystem,map,dao,session) ;
			
			while(	 Integer.valueOf(	dao.findCountByHQL(session,"select count(*) from ResourceItem as R where R.code=\'"+   codeFormat +"\'"  ,null).toString()) > 0)
			{
				nCount++;
				map.put("no",String.valueOf(nCount));
				codeFormat=CommonHelper.getCodeFormat(redisStringUtil, enumSystem,map,dao,session) ;
			}
		
			//code = "R" + String.valueOf(nCount);
			code=codeFormat;
				
		}
	}
	public void setVersion(int version) {
		this.version = version;
	}
	
	public String getId() {
		return id; 
	}
	 
	public void setId(String id) {
		this.id = id;
	}
	public String getName() {
		return name;
	}
	public void setName(String name) {
		this.name = name;
	}
	@Column(name="name")
	private String name;

	
	@Column 
	private Integer viewCount; //点击次数
	@Column 
	private Integer collectCount; //收藏次数
	
	
	@Column
	private String filePath;
	
	
	@Lob
	@Column(name="perViewfile")
	private String perViewfilePath;
	
	@Column
	private String downloadPath;
	
	@Column
	private String fileName;
	
	@Column
	private String fileID;
	
	@Column(name="recoursemarkex")
	@Lob
	private String remark;
	
	@Column
	private String outurl;
	
	@Column
	private Timestamp updateTime;
	
	@Column
	private String resourceType;
	
	@Column(nullable = true)
	private Integer quoteCount;
	
	
	public int getQuoteCount() {
		return quoteCount!=null?quoteCount:0;
	}
	public void setQuoteCount(Integer quoteCount) {
		
		this.quoteCount = quoteCount;
	}
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "ApplyVideoTable", nullable = true)
	private TableBasic table;

	public TableBasic getTable() {
		return table;
	}

	public void setTable(TableBasic table) {
		this.table = table;
	}
	
	
	@Override
	public int hashCode() {//注意，这里重写与否决定于结果
	   
		return id.hashCode();
	}
 
 
	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
	 
		ResourceItem other = (ResourceItem) obj;
		 return	 (id.equals(other.getId()));
		 
	}
	@ManyToOne(fetch=FetchType.LAZY)//删除时撤销所有的外键关联
    @JoinColumn(name="employee_ID",nullable=true)
	private Employee employee;
	
	@ManyToOne(fetch=FetchType.LAZY)//删除时撤销所有的外键关联
    @JoinColumn(name="ResourceNode_ID",nullable=true)
	private ResourceNode owner;
	
	public String getCode() {
		return code;
	}

	public void setCode(String code) {
		this.code = code;
	}

	public String getFileName() {
		return fileName;
	}

	public void setFileName(String fileName) {
		this.fileName = fileName;
	}

	public String getFileID() {
		return fileID;
	}

	public void setFileID(String fileID) {
		this.fileID = fileID;
	}

	public String getFilePath() {
		return filePath;
	}

	public void setFilePath(String filePath) {
		this.filePath = filePath;
	}

	public ResourceNode getOwner() {
		return owner;
	}

	public void setOwner(ResourceNode owner) {
		this.owner = owner;
	}

	public String getRemark() {
		return remark;
	}

	public void setRemark(String remark) {
		this.remark = remark;
	}

	public Employee getEmployee() {
		return employee;
	}

	public void setEmployee(Employee employee) {
		this.employee = employee;
	}

	public Timestamp getUpdateTime() {
		return updateTime;
	}

	public void setUpdateTime(Timestamp updateTime) {
		this.updateTime = updateTime;
	}
	

	
	@OneToMany(fetch = FetchType.LAZY, targetEntity=ResourceItemCollectLog.class)
	@JoinColumn(name="ResourceItem_ID") 
	@Cascade(value=org.hibernate.annotations.CascadeType.SAVE_UPDATE)
	@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
	private Map<String, ResourceItemCollectLog> colectionMap;//收藏的记录
	
	@Column
	@OneToMany(fetch = FetchType.LAZY)
	@JoinColumn(name = "ResourceItemid")
 	private List<ResourceItem> histoyResourceItems;//历史版本
	
	// 删除标志位
	@Column
	private Boolean isDel;

	
	public ResourceItem()
	{
		setColectionMap(new HashMap<String, ResourceItemCollectLog>());
		setHistoyResourceItems(new ArrayList<ResourceItem>());
	}

	public Map<String, ResourceItemCollectLog> getColectionMap() {
		return colectionMap;
	}

	public void setColectionMap(Map<String, ResourceItemCollectLog> colectionMap) {
		this.colectionMap = colectionMap;
	}

	public String getResourceType() {
		return resourceType;
	}
	public String getResourceTypeText() {
		
		if(resourceType == null)
		{
			return "";
		}
		switch(resourceType)
		{
		case "1": return "scorm"+LangHelper.getMessage("z_0002")+"";//scorm课件
		case "2": return "word";
		case "3": return "excel";
		case "4": return "pdf";
		case "5": return ""+LangHelper.getMessage("z_0028")+"";//视频
		case "6": return ""+LangHelper.getMessage("z_0029")+"";//图片
		case "7": return "ppt";
		case "8": return ""+LangHelper.getMessage("z_0003")+"scorm"+LangHelper.getMessage("z_0002")+"";//外部scorm课件
		}
		return "";
	}
	
	public String getResourceTypeWaterMarkUrl(String decs) {
		
		boolean needAddWaterMark=false;
	    List<String> targetList=Arrays.asList(new String[] {"2","3","4","7"});//pdf文件的水印
		if(this.getResourceType() != null && targetList.contains(this.getResourceType())){
			needAddWaterMark=true;
		}
		
		if(needAddWaterMark) {
			String sourcePath = this.getPerViewfilePath();
			String destPath = this.getPerViewfilePath()+"_Watermark_" + GlobalInfo.getUserInfo() + "_.pdf";
			File sourceFile=new File(DistributionBaseMgr.download("").getPath(),sourcePath);
			File destFile=new File(DistributionBaseMgr.download("").getPath(),destPath);
			if(sourceFile.exists()){
				if(!destFile.exists()) {
					DistributionBaseMgr.addWaterMarkPDFFile(sourcePath, destPath, decs);
				}
				return destPath;
			}
			return this.getPerViewfilePath();
		}
		
		return this.getPerViewfilePath();
	}

	/**
	 * 判断所属知识库
	 * @return
	 */
	public String getResourceNodeText() {
		String str = "";
        if (this.getOwner() != null) {
			switch (this.getOwner().getId()) {
				case "7":
					// 资源库
					str = LangHelper.getMessage("4000_45_page");
					break;
				case "8":
					// 课件库
					str = LangHelper.getMessage("4000_46_page");
					break;
				case "9":
					// 视频库
					str = LangHelper.getMessage("4000_47_page");
					break;
				case "10":
					// 图书库
					str = LangHelper.getMessage("4000_48_page");
					break;
			}
		}

		return str;
	}
	
	public void setResourceType(String resourceType) {
		this.resourceType = resourceType;
	}

	public String getPerViewfilePath() {
		return perViewfilePath;
	}

	public void setPerViewfilePath(String perViewfilePath) {
		this.perViewfilePath = perViewfilePath;
	}
	
	public String getDownloadPath() {
		return downloadPath;
	}
	public void setDownloadPath(String downloadPath) {
		this.downloadPath = downloadPath;
	}
	public String getOuturl() {
		return outurl;
	}
	public void setOuturl(String outurl) {
		this.outurl = outurl;
	}
	public Integer getViewCount() {
		if(viewCount == null )
		{
			return 0;
		}
		return viewCount;
	}
	public void setViewCount(Integer viewCount) {
		this.viewCount = viewCount;
	}
	public Integer getCollectCount() {
		if(collectCount == null )
		{
			return 0;
		}
		
		return collectCount;
	}
	public void setCollectCount(Integer collectCount) {
		this.collectCount = collectCount;
	}
	public List<ResourceItem> getHistoyResourceItems() {
		return histoyResourceItems;
	}
	public void setHistoyResourceItems(List<ResourceItem> histoyResourceItems) {
		this.histoyResourceItems = histoyResourceItems;
	}
	
	public Boolean getIsDel() {
		return isDel;
	}
	public void setIsDel(Boolean isDel) {
		this.isDel = isDel;
	}
	
	@Override
	public ResourceItem clone() throws CloneNotSupportedException {
		ResourceItem e = (ResourceItem) super.clone();
		e.setId(null);
		e.setColectionMap(new HashMap<String, ResourceItemCollectLog>());
		e.setHistoyResourceItems(new ArrayList<ResourceItem>());
		e.setOwner(null);
		return e;
	}
	
	public void clone(ResourceItem target) throws CloneNotSupportedException {
		ResourceItem e = target.clone();
		this.setCode(e.getCode());
		this.setName(e.getName());
		this.setCollectCount(e.getCollectCount());
		this.setEmployee(e.getEmployee());
		this.setFileID(e.getFileID());
		this.setFileName(e.getFileName());
		this.setFilePath(e.getFilePath());
		this.setOuturl(e.getOuturl());
		this.setOwner(null);
		this.setPerViewfilePath(e.getPerViewfilePath());
		this.setDownloadPath(e.getDownloadPath());
		this.setQuoteCount(e.getQuoteCount());
		this.setRemark(e.getRemark());
		this.setResourceType(e.getResourceType());
		this.setTable(e.getTable());
		this.setUpdateTime(e.getUpdateTime());
		this.setVersion(e.getVersion());
		this.setViewCount(e.getViewCount());
		this.setHistoyResourceItems(new ArrayList<ResourceItem>() );
		this.setColectionMap(new HashMap<String, ResourceItemCollectLog>());
		this.setIsDel(e.getIsDel());
	}
	
}
