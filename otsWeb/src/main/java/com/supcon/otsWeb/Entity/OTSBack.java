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
public class OTSBack implements Cloneable{
    @Id
	@Column(name="id")
	@GeneratedValue(generator="uuid")
	@GenericGenerator(name="uuid", strategy="uuid")
	private String id;

    public String getId() {
		return id;
	}

    @Column(name="update_time")
    private String updateName;
    public String getUpdateTime(){
        return this.updateName;
    }
    public void setUpdateTime(String time){
        this.updateName = time;
    }

    @Column(name="file_name")
    private String fileName;
    public String getFileName(){
        return this.fileName;
    }
    public void setFileName(String data){
        this.fileName = data;
    }

    @Column(name="file_id")
    private String fileId;
    public String getFileId(){
        return this.fileId;
    }
    public void setFileId(String data){
        this.fileId = data;
    }
}
