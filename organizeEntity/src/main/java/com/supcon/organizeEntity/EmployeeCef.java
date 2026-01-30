package com.supcon.organizeEntity;

import java.io.File;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.Table;
import javax.persistence.Version;
import javax.servlet.http.HttpServletRequest;

import org.hibernate.annotations.GenericGenerator;
import org.hibernate.annotations.Proxy;

import com.supcon.commonResource.util.DistributionBaseMgr;

//证书文件类
@Entity 
@Table
@Proxy(lazy = false)
public class EmployeeCef {

	public EmployeeCef()
	{

	}


	@Id
	@Column(name = "id")
	@GeneratedValue(generator = "uuid")
	@GenericGenerator(name = "uuid", strategy = "uuid")
	private String id;//文件ID

	@Column 
	private int cefType;  //证书类型，0：学历证书，1：学位证书，2：荣誉证书，3：?，4：职称证书，5：职业资格证书
	
	@Column
	private String filePath;//相对路径

	@Column
	private String uploadFileName;//文件名
	
	@Column
	private String  UUIDFileName;//文件名的实际存储名称
	
	@Version
	private int version;
	
	public int getVersion() {
		return version;
	}

	public void setVersion(int version) {
		this.version = version;
	}

	public String getUUIDFileName() {
		return UUIDFileName;
	}

	public void setUUIDFileName(String uUIDFileName) {
		UUIDFileName = uUIDFileName;
	}

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public int getCefType() {
		return cefType;
	}

	public void setCefType(int cefType) {
		this.cefType = cefType;
	}

	public String getFilePath() {
		return filePath;
	}

	public void setFilePath(String filePath) {
		this.filePath = filePath;
	}

	public String getUploadFileName() {
		return uploadFileName;
	}

	public void setUploadFileName(String uploadFileName) {
		this.uploadFileName = uploadFileName;
	}
	
	//删除存储的文件
	public void deleteStorageFile(HttpServletRequest request){
		try{
			//File destFile = new File(request.getServletContext().getRealPath("/"),this.getFilePath());
			File destFile =DistributionBaseMgr.download(this.getFilePath()); 
			//File destFile = new File(this.getFilePath());
			if(destFile != null && destFile.exists()){
				destFile.delete();
			}
		}catch(Exception e){
			e.printStackTrace();
		}	
	}

}

