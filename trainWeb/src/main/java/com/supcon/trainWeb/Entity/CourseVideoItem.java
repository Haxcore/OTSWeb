package com.supcon.trainWeb.Entity;

import java.util.UUID;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;

import com.supcon.commonResource.CommonHelper;

//课程视频任务项
@Entity
public class CourseVideoItem {
	@Id
	private String id;
  	
	@Column
	private String uploadFileName;
	
	@Column
	private String urlServerPath;
	
	@ManyToOne(fetch = FetchType.LAZY )
    @JoinColumn(name="videoItemId")
	private Lecturer lecturer;
	
  
	public String getUrlServerPath() {
		return urlServerPath;
	}
	public void setUrlServerPath(String urlServerPath) {
		this.urlServerPath = urlServerPath;
	}
	public String getId() {
		return id;
	}
	public void setId(String id) {
		this.id = id;
	}	
	
	public String getUploadFileName() {
		return uploadFileName;
	}
	public void setUploadFileName(String uploadFileName) {
		this.uploadFileName = uploadFileName;
	}
	public Lecturer getLecturer() {
		return lecturer;
	}
	public void setLecturer(Lecturer lecturer) {
		this.lecturer = lecturer;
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
		 CourseVideoItem other = (CourseVideoItem) obj;
		 return	 (id.equals(other.getId())); 
	}
	
	public CourseVideoItem getClone() throws Exception{
		CourseVideoItem newItem = (CourseVideoItem) CommonHelper.CloneObject(this);
		newItem.setId(UUID.randomUUID().toString());
		return newItem;
		
	}
	 
	
}
