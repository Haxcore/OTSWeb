package com.supcon.otsWeb.Entity;

import javax.persistence.*;

import com.supcon.organizeEntity.Employee;
import org.apache.catalina.User;
import org.hibernate.annotations.GenericGenerator;

import java.lang.reflect.Array;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;


@Entity
@Table
@Inheritance(strategy = InheritanceType.JOINED)
public class OTSObject  implements Cloneable {
    @Id
    @Column(name="id")
    @GeneratedValue(generator="uuid")
    @GenericGenerator(name="uuid", strategy="uuid")
    private String id;

    public String getId() {
        return id;
    }
    // 文件Id
    @Column(name = "file_id")
    private String fileId;



    public String getFileId() {
        return fileId;
    }

    public void setFileId(String fileId) {
        this.fileId = fileId;
    }


    @Column(name = "file_name")
    private String fileName;

    public String getFileName(){
        return fileName;
    }
    public void setFileName(String name){
        this.fileName = name;
    }

    @Column(name = "update_time")
    private String updateTime;
    public String getUpdateTime(){
        return updateTime;
    }
    public void setUpdateTime(String time){
        this.updateTime = time;
    }

    //工厂名称
    @Column(name = "factory_name")
    private String factoryName;
    public String getFactoryName(){
        return factoryName;
    }
    public void setFactoryName(String data){
        this.factoryName = data;
    }

    //工程名称
    @Column(name = "project_name")
    private String projectName;
    public String getProjectName(){
        return projectName;
    }
    public void setProjectName(String time){
        this.projectName = time;
    }
    //工程描述
    @Column(name = "project_desc")
    private String projectDesc;
    public String getProjectDesc(){
        return projectDesc;
    }
    public void setProjectDesc(String time){
        this.projectDesc = time;
    }


    //OTS工程名称
    @Column(name = "ots_name")
    private String otsName;
    public String getOtsName(){
        return otsName;
    }
    public void setOtsName(String time){
        this.otsName = time;
    }

    //hmi工程名称
    @Column(name = "hmi_name")
    private String hmiName;
    public String getHmiName(){
        return hmiName;
    }
    public void setHmiName(String time){
        this.hmiName = time;
    }


    //是否有模板使用该工程
    @Column(name = "hasUsed")
    private Integer hasUsed;

    public Integer getHasUsed() {
        return hasUsed;
    }

    public void setHasUsed(Integer hasUsed) {
        this.hasUsed = hasUsed;
    }

    //科目列表
    @ElementCollection
    @CollectionTable(name = "subject_list", joinColumns = @JoinColumn(name = "entity_id"))
    @Column(name = "subject")
    private List<String> subjectList;
    public List<String> getSubjectList() {
        return subjectList;
    }

    public void setSubjectList(List<String> list) {
        this.subjectList = list;
    }

    //科目列表
    @Lob
    @Column(name = "subjectTree")
    private String subjectTree; // 使用 BLOB 存储

    public String getSubjectTree() {
        return subjectTree;
    }

    public void setSubjectTree(String subjectTree) {
        this.subjectTree = subjectTree;
    }
}
