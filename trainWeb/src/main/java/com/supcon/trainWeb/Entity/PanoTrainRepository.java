package com.supcon.trainWeb.Entity;

import java.text.SimpleDateFormat;
import java.util.UUID;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.Lob;
import javax.persistence.ManyToOne;
import javax.persistence.Table;
import com.supcon.organizeEntity.Employee;

/*人员学习的全景培训类
 * @author chenzhuo
 * @date 20230423
 */
@Entity 
@Table
public class PanoTrainRepository {
	
	public PanoTrainRepository() {
		setId(UUID.randomUUID().toString());
	}

	//主键id
	@Id
	@Column
	private String id;

	//题库名称
	@Column
	private String name;
	
	//更新时间
	@Column
	private long updateTime;
	
	//简介
	@Lob
	@Column(name="profile" ) //大字段问题
	private String profile;
	
	//用户
	@ManyToOne(fetch=FetchType.LAZY)
    @JoinColumn(name="userId")
	private Employee employee;
	
	@ManyToOne(fetch=FetchType.LAZY)
    @JoinColumn(name="panoTrainid")
	private PanoramicTrain panoramicTrain;
	
	@Column
	private	String imgServerPath;//图片保存在服务器的相对路径
	
	public String getId() {
		return id;
	}
	
	public void setId(String id) {
		this.id = id;
	}

	public String getName() {
		return this.name==null || this.name.isEmpty() ? this.getPanoramicTrain().getName() : this.name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public long getUpdateTime() {
		return updateTime;
	}

	public void setUpdateTime(long updateTime) {
		this.updateTime = updateTime;
	}

	public String getProfile() {
		return profile;
	}

	public void setProfile(String profile) {
		this.profile = profile;
	}

	public Employee getEmployee() {
		return employee;
	}

	public void setEmployee(Employee employee) {
		this.employee = employee;
	}

	public String getImgServerPath() {
		return imgServerPath;
	}

	public void setImgServerPath(String imgServerPath) {
		this.imgServerPath = imgServerPath;
	}


	public PanoramicTrain getPanoramicTrain() {
		return panoramicTrain;
	}

	public void setPanoramicTrain(PanoramicTrain panoramicTrain) {
		this.panoramicTrain = panoramicTrain;
	}

	//获取更新时间的String 类型 
	public String getUpdateTimeFormat(){
		SimpleDateFormat dFormat=new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
		return dFormat.format(updateTime) ;
	}
 
}
