package com.supcon.otsWeb.Entity;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.Inheritance;
import javax.persistence.InheritanceType;
import javax.persistence.Table;

import org.hibernate.annotations.GenericGenerator;


@Entity
@Table
@Inheritance(strategy = InheritanceType.JOINED)
public class OTSSoftware implements Cloneable {
    @Id
	@Column(name="id")
	@GeneratedValue(generator="uuid")
	@GenericGenerator(name="uuid", strategy="uuid")
	private String id;

    public String getId() {
		return id;
	}


    // 文件名
	@Column(name = "soft_name")
	private String softName;

    public String getSoftName(){
        return softName;
    }
    public void setSoftName(String name){
        this.softName = name;
    }

    // 上传时间
	@Column(name = "update_time")
	private String updateTime;

    public String getUpdateTime(){
        return updateTime;
    }
    public void setUpdateTime(String name){
        this.updateTime = name;
    }


    //类型OTS,HMI
    @Column(name = "soft_type")
	private String softType;

    public String getSoftType(){
        return softType;
    }
    public void setSoftType(String type){
        this.softType = type;
    }

    //minio文件id
    @Column(name = "soft_id")
	private String softId;

    public String getSoftId(){
        return softId;
    }
    public void setSoftId(String type){
        this.softId = type;
    }
}
