package com.supcon.trainWeb.Entity;

import java.sql.Timestamp;
import java.util.UUID;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.Lob;
import javax.persistence.ManyToOne;
import javax.persistence.Table;
import javax.persistence.Version;
import org.hibernate.annotations.GenericGenerator;

import com.supcon.commonResource.CommonHelper;
import com.supcon.organizeEntity.Employee;
  
/*
 * 
 * 线下任务资料类
 * */
@Entity 
@Table
public class CourseOffineTaskResource implements Cloneable {
	
	public CourseOffineTaskResource() {
		setId(UUID.randomUUID().toString());
	}
 	
	@Id
	@Column(name = "id")
	@GeneratedValue(generator = "uuid")
	@GenericGenerator(name = "uuid", strategy = "uuid")
	private String id;

	@Version
	private int version;

	@Column(name = "createTime", nullable = true)
	private Timestamp createTime;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "creator", nullable = true)
	private Employee creator;
		
	@Column
	private String title;//标题

	@Lob
	private String profile; //备注	
	
	@Column(nullable = true)
	private int fromSourceType;  //1：来自本地 //2来自培训资源//3来自其他课程
 
	@Column
	private String uploadFileName;//上传资料文件名
	
	@Lob
	@Column(name="filePathEx")
	private String filePath;//相对路径	
	
	@Lob
	@Column(name="previewFilePathEx")
	private String previewFilePath;//相对路径	
	
	@ManyToOne (fetch = FetchType.LAZY )// 删除时撤销所有的外键关联
	@JoinColumn(name = "resource_ID", nullable = true)
	private ResourceItem resourceItem;//对应的内部培训资源
	
	@ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name="OfflineResourceID")
	private CourseTaskOffline owner;//对应线下任务 
	
	@Column
	private String resourceType;//上传资料文件类型
	
	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public int getVersion() {
		return version;
	}

	 
	public void setVersion(int version) {
		this.version = version;
	}

	@Override
	public int hashCode() {// 注意，这里重写与否决定于结果
		return id.hashCode();
	}
	
	
	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;

		CourseOffineTaskResource other = (CourseOffineTaskResource) obj;
		return (id.equals(other.getId()));

	}	

	public String getTitle() {
		return title;
	}

	public void setTitle(String title) {
		this.title = title;
	}
   
	public String getProfile() {
		return profile;
	}
	public void setProfile(String profile) {
		this.profile = profile;
	}

	public String getFilePath() {
		return filePath;
	}

	public void setFilePath(String filePath) {
		this.filePath = filePath;
	}

	public Timestamp getCreateTime() {
		return createTime;
	}

	public void setCreateTime(Timestamp createTime) {
		this.createTime = createTime;
	}

	public Employee getCreator() {
		return creator;
	}

	public void setCreator(Employee creator) {
		this.creator = creator;
	}
  
	public int getFromSourceType() {
		return fromSourceType;
	}
	public void setFromSourceType(int fromSourceType) {
		this.fromSourceType = fromSourceType;
	}
	
	public ResourceItem getResourceItem() {
		return resourceItem;
	}
	public void setResourceItem(ResourceItem resourceItem) {
		this.resourceItem = resourceItem;
	}

	public String getUploadFileName() {
		return uploadFileName;
	}
	public void setUploadFileName(String uploadFileName) {
		this.uploadFileName = uploadFileName;
	}
	
	public CourseTaskOffline getOwner() {
		return owner;
	}

	public void setOwner(CourseTaskOffline owner) {
		this.owner = owner;
	}

	public String getResourceType() {
		return resourceType;
	}

	public void setResourceType(String resourceType) {
		this.resourceType = resourceType;
	}

	public String getPreviewFilePath() {
		return previewFilePath;
	}

	public void setPreviewFilePath(String previewFilePath) {
		this.previewFilePath = previewFilePath;
	}

	@Override
	public CourseOffineTaskResource clone() throws CloneNotSupportedException {
		CourseOffineTaskResource e = (CourseOffineTaskResource) super.clone();
		e.setId(null);
		e.setOwner(null);
		return e;
	}
	
	public CourseOffineTaskResource getClone() throws Exception{
		CourseOffineTaskResource newItem = (CourseOffineTaskResource) CommonHelper.CloneObject(this);
		newItem.setId(UUID.randomUUID().toString());
		return newItem;
		
	}
	
}

 
