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
 * 考试抓拍类
 * */
@Entity 
@Table
public class SnapExamination {
	
	public SnapExamination() {
		setId(UUID.randomUUID().toString());
		setCreateTime(CommonHelper.getNew());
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
 
	@Column
	private String uploadFileName;//文件名
	
	@Lob
	@Column(name="filePathEx")
	private String filePath;//相对路径	
	 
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

		SnapExamination other = (SnapExamination) obj;
		return (id.equals(other.getId()));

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

	public String getUploadFileName() {
		return uploadFileName;
	}
	public void setUploadFileName(String uploadFileName) {
		this.uploadFileName = uploadFileName;
	}
	
}

 
