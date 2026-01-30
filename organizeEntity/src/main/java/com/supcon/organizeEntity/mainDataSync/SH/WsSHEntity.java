package com.supcon.organizeEntity.mainDataSync.SH;

import com.supcon.commonResource.LangHelper;
import com.supcon.organizeEntity.Employee;
import com.supcon.organizeEntity.Employee.EmployeeSex;
import com.supcon.organizeEntity.EmployeeState;
import com.supcon.organizeEntity.mainDataSync.MainDataEmployeeInterface;

import java.sql.Date;

public class WsSHEntity implements MainDataEmployeeInterface{
    
    /**
     * 主数据id
     */
    private String id;
    /**
     * 数据状态
     */
    private String state;
    /**
     * 员工代码
     */
    private String employeecode;
    /**
     * 姓名
     */
    private String employeename;
    /**
     * 英文名
     */
    private String enname;
    /**
     * 性别
     */
    private String gender;
    /**
     * 民族
     */
    private String folk;
    /**
     * 户口所在地
     */
    private String nativeplace;
    /**
     * 出生日期
     */
    private Date birthday;
    /**
     * 政治面貌
     */
    private String politicalstatus;
    /**
     * 证件类型
     */
    private String certtype;
    /**
     * 证件号码
     */
    private String certnumber;
    /**
     * 所属单位
     */
    private String syscompanycode;
    /**
     * 所属部门
     */
    private String sysorgcode;
    /**
     * 所属党组织
     */
    private String remark5;
    /**
     * 职务岗位
     */
    private String post;
    /**
     * 职级
     */
    private String rank;
    /**
     * 人员类别
     */
    private String personnelcategory;
    /**
     * 入职日期
     */
    private Date joineddate;
    /**
     * 离职日期
     */
    private Date leavedate;
    /**
     * 第一学历
     */
    private String firstdegree;
    /**
     * 第一学历毕业院校
     */
    private String firstdegreegradcolleges;
    /**
     * 第一学历专业
     */
    private String firstdegreemajor;
    /**
     * 最高学历
     */
    private String highestdegree;
    /**
     * 最高学历毕业院校
     */
    private String highestdegreegradcolleges;
    /**
     * 最高学历专业
     */
    private String highestdegreemajor;
    /**
     * 专业职称1
     */
    private String proftechtitle1;
    /**
     * 职称级别1
     */
    private String proftechtitlelevel1;
    /**
     * 职称获取时间1
     */
    private Date proftechtitledate1;
    /**
     * 专业职称2
     */
    private String proftechtitle2;
    /**
     * 职称级别2
     */
    private String proftechtitlelevel2;
    /**
     * 职称获取时间2
     */
    private Date proftechtitledate2;
    /**
     * 专业职称3
     */
    private String proftechtitle3;
    /**
     * 职称级别3
     */
    private String proftechtitlelevel3;
    /**
     * 职称获取时间3
     */
    private Date proftechtitledate3;
    /**
     * 参加工作日期
     */
    private Date dateofworkstarting;
    /**
     * 档案号
     */
    private String archivesnumber;
    /**
     * 排序码
     */
    private String ordernumber;
    /**
     * 原工作单位
     */
    private String formerworkunit;
    /**
     * 家庭住址
     */
    private String homeaddr;
    /**
     * 办公电话
     */
    private String officetel;
    /**
     * 手机号码
     */
    private String mobile;
    /**
     * 电子邮件
     */
    private String email;
    /**
     * 紧急联系人
     */
    private String emergencycontact;
    /**
     * 紧急联系人手机号码
     */
    private String emergencycontactmobile;
    /**
     * 备注
     */
    private String remark;
    
    /**
     * esb唯一
     */
    private String uuid;
    
    public String getUuid() {
		return uuid;
	}
	public void setUuid(String uuid) {
		this.uuid = uuid;
	}
	public String getId() {
        return id;
    }
    public void setId(String id) {
        this.id = id;
    }
    public String getState() {
        return state;
    }
    public void setState(String state) {
        this.state = state;
    }
    public String getEmployeecode() {
        return employeecode;
    }
    public void setEmployeecode(String employeecode) {
        this.employeecode = employeecode;
    }
    public String getEmployeename() {
        return employeename;
    }
    public void setEmployeename(String employeename) {
        this.employeename = employeename;
    }
    public String getEnname() {
        return enname;
    }
    public void setEnname(String enname) {
        this.enname = enname;
    }
    public String getGender() {
        return gender;
    }
    public void setGender(String gender) {
        this.gender = gender;
    }
    public String getFolk() {
        return folk;
    }
    public void setFolk(String folk) {
        this.folk = folk;
    }
    public String getNativeplace() {
        return nativeplace;
    }
    public void setNativeplace(String nativeplace) {
        this.nativeplace = nativeplace;
    }
    public Date getBirthday() {
        return birthday;
    }
    public void setBirthday(Date birthday) {
        this.birthday = birthday;
    }
    public String getPoliticalstatus() {
        return politicalstatus;
    }
    public void setPoliticalstatus(String politicalstatus) {
        this.politicalstatus = politicalstatus;
    }
    public String getCerttype() {
        return certtype;
    }
    public void setCerttype(String certtype) {
        this.certtype = certtype;
    }
    public String getCertnumber() {
        return certnumber;
    }
    public void setCertnumber(String certnumber) {
        this.certnumber = certnumber;
    }
    public String getSyscompanycode() {
        return syscompanycode;
    }
    public void setSyscompanycode(String syscompanycode) {
        this.syscompanycode = syscompanycode;
    }
    public String getSysorgcode() {
        return sysorgcode;
    }
    public void setSysorgcode(String sysorgcode) {
        this.sysorgcode = sysorgcode;
    }
    public String getRemark5() {
        return remark5;
    }
    public void setRemark5(String remark5) {
        this.remark5 = remark5;
    }
    public String getPost() {
        return post;
    }
    public void setPost(String post) {
        this.post = post;
    }
    public String getRank() {
        return rank;
    }
    public void setRank(String rank) {
        this.rank = rank;
    }
    public String getPersonnelcategory() {
        return personnelcategory;
    }
    public void setPersonnelcategory(String personnelcategory) {
        this.personnelcategory = personnelcategory;
    }
    public Date getJoineddate() {
        return joineddate;
    }
    public void setJoineddate(Date joineddate) {
        this.joineddate = joineddate;
    }
    public Date getLeavedate() {
        return leavedate;
    }
    public void setLeavedate(Date leavedate) {
        this.leavedate = leavedate;
    }
    public String getFirstdegree() {
        return firstdegree;
    }
    public void setFirstdegree(String firstdegree) {
        this.firstdegree = firstdegree;
    }
    public String getFirstdegreegradcolleges() {
        return firstdegreegradcolleges;
    }
    public void setFirstdegreegradcolleges(String firstdegreegradcolleges) {
        this.firstdegreegradcolleges = firstdegreegradcolleges;
    }
    public String getFirstdegreemajor() {
        return firstdegreemajor;
    }
    public void setFirstdegreemajor(String firstdegreemajor) {
        this.firstdegreemajor = firstdegreemajor;
    }
    public String getHighestdegree() {
        return highestdegree;
    }
    public void setHighestdegree(String highestdegree) {
        this.highestdegree = highestdegree;
    }
    public String getHighestdegreegradcolleges() {
        return highestdegreegradcolleges;
    }
    public void setHighestdegreegradcolleges(String highestdegreegradcolleges) {
        this.highestdegreegradcolleges = highestdegreegradcolleges;
    }
    public String getHighestdegreemajor() {
        return highestdegreemajor;
    }
    public void setHighestdegreemajor(String highestdegreemajor) {
        this.highestdegreemajor = highestdegreemajor;
    }
    public String getProftechtitle1() {
        return proftechtitle1;
    }
    public void setProftechtitle1(String proftechtitle1) {
        this.proftechtitle1 = proftechtitle1;
    }
    public String getProftechtitlelevel1() {
        return proftechtitlelevel1;
    }
    public void setProftechtitlelevel1(String proftechtitlelevel1) {
        this.proftechtitlelevel1 = proftechtitlelevel1;
    }
    public Date getProftechtitledate1() {
        return proftechtitledate1;
    }
    public void setProftechtitledate1(Date proftechtitledate1) {
        this.proftechtitledate1 = proftechtitledate1;
    }
    public String getProftechtitle2() {
        return proftechtitle2;
    }
    public void setProftechtitle2(String proftechtitle2) {
        this.proftechtitle2 = proftechtitle2;
    }
    public String getProftechtitlelevel2() {
        return proftechtitlelevel2;
    }
    public void setProftechtitlelevel2(String proftechtitlelevel2) {
        this.proftechtitlelevel2 = proftechtitlelevel2;
    }
    public Date getProftechtitledate2() {
        return proftechtitledate2;
    }
    public void setProftechtitledate2(Date proftechtitledate2) {
        this.proftechtitledate2 = proftechtitledate2;
    }
    public String getProftechtitle3() {
        return proftechtitle3;
    }
    public void setProftechtitle3(String proftechtitle3) {
        this.proftechtitle3 = proftechtitle3;
    }
    public String getProftechtitlelevel3() {
        return proftechtitlelevel3;
    }
    public void setProftechtitlelevel3(String proftechtitlelevel3) {
        this.proftechtitlelevel3 = proftechtitlelevel3;
    }
    public Date getProftechtitledate3() {
        return proftechtitledate3;
    }
    public void setProftechtitledate3(Date proftechtitledate3) {
        this.proftechtitledate3 = proftechtitledate3;
    }
    public Date getDateofworkstarting() {
        return dateofworkstarting;
    }
    public void setDateofworkstarting(Date dateofworkstarting) {
        this.dateofworkstarting = dateofworkstarting;
    }
    public String getArchivesnumber() {
        return archivesnumber;
    }
    public void setArchivesnumber(String archivesnumber) {
        this.archivesnumber = archivesnumber;
    }
    public String getOrdernumber() {
        return ordernumber;
    }
    public void setOrdernumber(String ordernumber) {
        this.ordernumber = ordernumber;
    }
    public String getFormerworkunit() {
        return formerworkunit;
    }
    public void setFormerworkunit(String formerworkunit) {
        this.formerworkunit = formerworkunit;
    }
    public String getHomeaddr() {
        return homeaddr;
    }
    public void setHomeaddr(String homeaddr) {
        this.homeaddr = homeaddr;
    }
    public String getOfficetel() {
        return officetel;
    }
    public void setOfficetel(String officetel) {
        this.officetel = officetel;
    }
    public String getMobile() {
        return mobile;
    }
    public void setMobile(String mobile) {
        this.mobile = mobile;
    }
    public String getEmail() {
        return email;
    }
    public void setEmail(String email) {
        this.email = email;
    }
    public String getEmergencycontact() {
        return emergencycontact;
    }
    public void setEmergencycontact(String emergencycontact) {
        this.emergencycontact = emergencycontact;
    }
    public String getEmergencycontactmobile() {
        return emergencycontactmobile;
    }
    public void setEmergencycontactmobile(String emergencycontactmobile) {
        this.emergencycontactmobile = emergencycontactmobile;
    }
    public String getRemark() {
        return remark;
    }
    public void setRemark(String remark) {
        this.remark = remark;
    }
    
    @Override
    public Employee createEmployee(Employee e) {
        
    	if(e==null) {
    		
    		e=new Employee();
    	}
        //内部系统为uuid自增，这里不使用外部id
        //e.setId(this.getId());
        
        e.setName(this.getEmployeename());
        
        e.setUserName(this.getEmployeecode());
        
        e.setPassword(this.getEmployeecode());
        
        e.setCode(this.getEmployeecode());
        
        e.setBirthDate(this.getBirthday());
        
        e.setCreateTime(System.currentTimeMillis());
        
        e.setnSex(EmployeeSex.MAN);
        
        if(this.getGender()!=null) {
            if(getGender().equals(LangHelper.getMessage("1000_man")))
                e.setnSex(EmployeeSex.MAN);
            else
                e.setnSex(EmployeeSex.WOMAN);
        }
        
        e.setEmail(this.getEmail());
        
        e.setPhone(this.getMobile());
        
        e.setnState( EmployeeState.WORK);
        
        e.setEnterWorkDate(this.getDateofworkstarting());
        
        return e;
    }
	@Override
	public String getCode() {
		// TODO Auto-generated method stub
		return this.employeecode;
	}
	@Override
	public String getDepartCode() {
		// TODO Auto-generated method stub
		return this.sysorgcode;
	}
	@Override
	public String getPostCode() {
		// TODO Auto-generated method stub
		return this.post;
	}
	@Override
	public Boolean get_status() {
		// TODO Auto-generated method stub
		return state=="0";
	}
    
    
    
}
