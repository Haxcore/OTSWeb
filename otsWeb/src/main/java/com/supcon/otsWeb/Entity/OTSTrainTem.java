package com.supcon.otsWeb.Entity;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.Inheritance;
import javax.persistence.InheritanceType;
import javax.persistence.JoinColumn;
import javax.persistence.JoinTable;
import javax.persistence.ManyToMany;
import javax.persistence.Table;
import javax.persistence.Transient;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.supcon.organizeEntity.Employee;
import org.apache.commons.lang3.StringUtils;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;
import org.hibernate.annotations.GenericGenerator;
import org.junit.Ignore;

import java.util.HashSet;
import java.util.Set;


@Entity
@Table
@Inheritance(strategy = InheritanceType.JOINED)
public class OTSTrainTem  implements Cloneable {

    public OTSTrainTem() {
        setEmployeeSet(new HashSet<>());
    }

    @Id
    @Column(name="id")
    @GeneratedValue(generator="uuid")
    @GenericGenerator(name="uuid", strategy="uuid")
    private String id;

    public String getId() {
        return id;
    }

    //任务类型
    @Column(name="categoryType")
    private String categoryType;
    public String getCategoryType(){
        return categoryType;
    }
    public void setCategoryType(String categoryType){
        this.categoryType = categoryType;
    }

    //名称
    @Column(name="name")
    private String name;
    public String getName(){
        return name;
    }
    public void setName(String name){
        this.name = name;
    }

    //加载工况
    @Column(name="is_loadgk")
    private Boolean isLoadgk;
    public Boolean getIsLoadgk(){
        return isLoadgk != null ? isLoadgk : false;
    }
    public void setIsLoadgk(Boolean loadgk){
        this.isLoadgk = loadgk;
    }

    //切换科目
    @Column(name="check_class")
    private Boolean checkClass;

    public Boolean getCheckClass(){
        return checkClass != null ? checkClass : false;
    }
    public void setCheckClass(Boolean isClass){
        this.checkClass = isClass;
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

    //OTS工程id
    @Column(name="ots_project")
    private String otsProject;

    public String getOtsProject(){
        return otsProject;
    }
    public void setOtsProject(String file){
        this.otsProject = file;
    }

    //OTS工程file_id
    @Transient
    private String otsFileId;

    public String getOtsFileId(){
        return otsFileId;
    }
    public void setOtsFileId(String file){
        this.otsFileId = file;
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
    @Transient
    private String projectDesc;

    public String getProjectDesc(){
        return projectDesc;
    }
    public void setProjectDesc(String file){
        this.projectDesc = file;
    }
    //工厂名称
    @Transient
    private String factory;

    public String getFactory(){
        return factory;
    }
    public void setFactory(String factory){
        this.factory = factory;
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


    //hmi工程名称
    @Transient
    private String hmiProjectName;

    public String getHmiProjectName(){
        return hmiProjectName;
    }
    public void setHmiProjectName(String file){
        this.hmiProjectName = file;
    }


    //是否有任务使用该工程
    @Column(name = "hasUsed")
    private Integer hasUsed;
    public Integer getHasUsed(){
        return hasUsed == null ? 0 : hasUsed;
    }
    public void setHasUsed(Integer name){
        this.hasUsed = name;
    }

    //考试时长
    @Column(name="examTime")
    private Integer examTime;
    public Integer getExamTime(){
        return examTime == null ? 0 : examTime;
    }
    public void setExamTime(Integer examTime){
        this.examTime = examTime;
    }
    //补考次数
    @Column(name="retakes")
    private Integer retakes;
    public Integer getRetakes(){
        return retakes == null ? 0 : retakes;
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

    //查看评分
    @Column(name="seeRate")
    private Boolean seeRate;
    public Boolean getSeeRate(){
        return seeRate != null ? seeRate : false;
    }
    public void setSeeRate(Boolean seeRate){
        this.seeRate = seeRate;
    }

    // 人员
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(name = "OTSTrainTem_Employee", joinColumns = {@JoinColumn(name = "OTSTrainTem_id")}, inverseJoinColumns = {@JoinColumn(name = "Employee_id")})
    @Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
    private Set<Employee> employeeSet;

    public Set<Employee> getEmployeeSet() {
        return employeeSet;
    }

    public void setEmployeeSet(Set<Employee> employeeSet) {
        this.employeeSet = employeeSet;
    }

    public JSONObject getJSONObject() {
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("id", this.getId());
        jsonObject.put("categoryType", StringUtils.isNotBlank(this.getCategoryType()) ? this.getCategoryType() : "");
        jsonObject.put("name", StringUtils.isNotBlank(this.getName()) ? this.getName() : "");
        jsonObject.put("isLoadgk", this.getIsLoadgk());
        jsonObject.put("checkClass", this.getCheckClass());
        jsonObject.put("subject", StringUtils.isNotBlank(this.getSubject()) ? this.getSubject() : "");
        jsonObject.put("subjectName", StringUtils.isNotBlank(this.getSubjectName()) ? this.getSubjectName() : "");
        jsonObject.put("otsProject", StringUtils.isNotBlank(this.getOtsProject()) ? this.getOtsProject() : "");
        jsonObject.put("otsFileId", StringUtils.isNotBlank(this.getOtsFileId()) ? this.getOtsFileId() : "");
        jsonObject.put("projectName", StringUtils.isNotBlank(this.getProjectName()) ? this.getProjectName() : "");
        jsonObject.put("projectDesc", StringUtils.isNotBlank(this.getProjectDesc()) ? this.getProjectDesc() : "");
        jsonObject.put("factory", StringUtils.isNotBlank(this.getFactory()) ? this.getFactory() : "");
        jsonObject.put("otsProjectName", StringUtils.isNotBlank(this.getOtsProjectName()) ? this.getOtsProjectName() : "");
        jsonObject.put("hmiProjectName", StringUtils.isNotBlank(this.getHmiProjectName()) ? this.getHmiProjectName() : "");
        jsonObject.put("hasUsed", this.getHasUsed());
        jsonObject.put("examTime", this.getExamTime());
        jsonObject.put("tipTime", this.getTipTime());
        jsonObject.put("seeRate", this.getSeeRate());
        jsonObject.put("retakes", this.getRetakes());
        JSONArray employeeSet = new JSONArray();
        for (Employee employee : this.getEmployeeSet()) {
            JSONObject employeeObj = new JSONObject();
            employeeObj.put("employeeId", employee.getId());
            employeeObj.put("employeeName", employee.getName());
            employeeSet.add(employeeObj);
        }
        jsonObject.put("employeeSet", employeeSet);

        return jsonObject;
    }

}
