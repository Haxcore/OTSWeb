package com.supcon.otsWeb.Entity;

import javax.persistence.*;

import org.hibernate.annotations.GenericGenerator;


@Entity
@Table
@Inheritance(strategy = InheritanceType.JOINED)
public class SimilarTask  implements Cloneable {

    @Id
    @Column(name="id")
    @GeneratedValue(generator="uuid")
    @GenericGenerator(name="uuid", strategy="uuid")
    private String id;

    public String getId() {
        return id;
    }

    //名称
    @Column(name = "name")
    private String name;
    public String getName(){
        return name;
    }
    public void setName(String data){
        this.name = data;
    }


    @Column(name = "task_num")
    private String taskNum;
    public String getTaskNum(){
        return taskNum;
    }
    public void setTaskNum(String data){
        this.taskNum = data;
    }
    @Column(name = "update_time")
    private String updateTime;
    public String getUpdateTime(){
        return updateTime;
    }
    public void setUpdateTime(String time){
        this.updateTime = time;
    }

    //OTS模板id
    @Column(name = "template_id")
    private String templateId;

    public String getTemplateId(){
        return templateId;
    }
    public void setTemplateId(String time){
        this.templateId = time;
    }

    //OTS模板名称
    @Column(name = "templateName")
    private String templateName;

    public String getTemplateName(){
        return templateName;
    }
    public void setTemplateName(String time){
        this.templateName = time;
    }

    //是否加载工况
    @Column(name="canLoadSnapshot")
    private Boolean canLoadSnapshot;

    public Boolean getCanLoadSnapshot(){
        return canLoadSnapshot;
    }
    public void setCanLoadSnapshot(Boolean file){
        this.canLoadSnapshot = file;
    }

    //科目
    @Column(name="subject")
    private String subject;
    public String getSubject(){
        return subject;
    }
    public void setSubject(String file){
        this.subject = file;
    }
    @Column(name="subjectName")
    private String subjectName;
    public String getSubjectName(){
        return subjectName;
    }
    public void setSubjectName(String subjectName){
        this.subjectName = subjectName;
    }

    //任务类型
    @Column(name="categoryType")
    private String categoryType;
    public String getCategoryType(){
        return categoryType;
    }
    public void setCategoryType(String file){
        this.categoryType = file;
    }

    //学员名称
    @Lob
    private String employeeNames;
    public String getEmployeeNames(){
        return employeeNames;
    }
    public void setEmployeeNames(String employeeIds){
        this.employeeNames = employeeIds;
    }

    //考试时长
    @Column(name = "examTime")
    private Integer examTime;
    public Integer getExamTime(){
        return examTime;
    }
    public void setExamTime(Integer examTime){
        this.examTime = examTime;
    }
    //补考次数
    @Column(name = "retakes")
    private Integer retakes;
    public Integer getRetakes(){
        return retakes;
    }
    public void setRetakes(Integer retakes){
        this.retakes = retakes;
    }
    //结束前提醒时间
    @Column(name="tipTime")
    private Integer tipTime;
    public Integer getTipTime(){
        return tipTime == null ? 0 : tipTime;
    }
    public void setTipTime(Integer tipTime){
        this.tipTime = tipTime;
    }


    //是否切换科目
    @Column(name="canChangeKM")
    private Boolean canChangeKM;

    public Boolean getCanChangeKM(){
        return canChangeKM;
    }
    public void setCanChangeKM(Boolean file){
        this.canChangeKM = file;
    }

    //查看评分
    @Column(name="seeRate")
    private Boolean seeRate;
    public Boolean getSeeRate(){
        return seeRate;
    }
    public void setSeeRate(Boolean seeRate){
        this.seeRate = seeRate;
    }
    //工厂名

    @Transient
    private String factory;

    public String getFactory(){
        return factory;
    }
    public void setFactory(String file){
        this.factory = file;
    }

    //工程名
    @Transient
    private String projectName;

    public String getProjectName(){
        return projectName;
    }
    public void setProjectName(String file){
        this.projectName = file;
    }


    //工程描述
    @Column(name = "projectDesc")
    private String projectDesc;

    public String getProjectDesc(){
        return projectDesc;
    }
    public void setProjectDesc(String file){
        this.projectDesc = file;
    }



    // OTS工程名
    @Transient
    private String otsProjectName;

    public String getOtsProjectName(){
        return otsProjectName;
    }
    public void setOtsProjectName(String file){
        this.otsProjectName = file;
    }

    //OTS工程id
    @Column(name = "otsProjectId")
    private String otsProjectId;

    public String getOtsProjectId(){
        return otsProjectId;
    }
    public void setOtsProjectId(String otsProjectId){
        this.otsProjectId = otsProjectId;
    }

    //hmi工程名称
    @Transient
    private String hmiProjectName;

    public String getHmiProjectName(){
        return hmiProjectName;
    }
    public void setHmiProjectName(String file){
        this.hmiProjectName = file;
    }


    //考试截止时间
    @Column(name = "stopTime")
    private String stopTime;

    public String getStopTime(){
        return stopTime;
    }
    public void setStopTime(String stopTime){
        this.stopTime = stopTime;
    }

    //场次
    @Column(name = "Sessions")
    private String Sessions;
    public String getSessions(){
        return Sessions;
    }
    public void setSessions(String Sessions){
        this.Sessions = Sessions;
    }
}


