package com.supcon.trainWeb.Entity;

import java.util.UUID;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;

//线下任务答案的附件
@Entity
public class CourseOfflineAnswerAttach {
	@Id
	private String id;
	
	@Column
	private String attachmentPath;
	
	@Column
	private String attachmentName;
 
	public String getId() {
		return id;
	}
	public void setId(String id) {
		this.id = id;
	}
	
	public String getAttachmentPath() {
		return attachmentPath;
	}
	public void setAttachmentPath(String attachmentPath) {
		this.attachmentPath = attachmentPath;
	}
	public String getAttachmentName() {
		return attachmentName;
	}
	public void setAttachmentName(String attachmentName) {
		this.attachmentName = attachmentName;
	}
	
	public CourseOfflineAnswerAttach() {
		setId(UUID.randomUUID().toString());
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
		 CourseOfflineAnswerAttach other = (CourseOfflineAnswerAttach) obj;
		 return	 (id.equals(other.getId())); 
	}
	 
	
}
