package com.supcon.organizeEntity.mainDataSync.HSGY;

import java.sql.Date;

import com.supcon.organizeEntity.Employee;
import com.supcon.organizeEntity.Employee.EmployeeSex;
import com.supcon.organizeEntity.EmployeeState;
import com.supcon.organizeEntity.mainDataSync.MainDataEmployeeInterface;

public class WsHSGYEntity implements MainDataEmployeeInterface{
    
    /**
     * 编码
     */
    private String code;
    /**
     * 名称
     */
    private String name;
    /**
     * 状态
     */
    private boolean status;
    /**
     * 姓名简拼
     */
    private String shortname;
    /**
     * 证件类型
     */
    private String idtype;
    /**
     * 证件号码
     */
    private String id;
    /**
     * 性别
     */
    private String sex;
    /**
     * 出生日期
     */
    private Date birthdate;
    /**
     * 参加工作日期
     */
    private Date joinworkdate;
    /**
     * 手机
     */
    private String mobile;
    /**
     * 籍贯
     */
    private String nativeplace;

    /**
     * 邮件
     */
    private String email;
    
    /**
     * 部门编码
     */
    private String deptcode;
    
    /**
     * 部门编码
     */
    private String postcode;
    
    /**
     * 员工号
     */
    private String clerkcode;

	private String uuid;
    
    
    

    public String getName() {
		return name;
	}
	public void setName(String name) {
		this.name = name;
	}
	public String getShortname() {
		return shortname;
	}
	public void setShortname(String shortname) {
		this.shortname = shortname;
	}
	public String getIdtype() {
		return idtype;
	}
	public void setIdtype(String idtype) {
		this.idtype = idtype;
	}
	public String getId() {
		return id;
	}
	public void setId(String id) {
		this.id = id;
	}
	public String getSex() {
		return sex;
	}
	public void setSex(String sex) {
		this.sex = sex;
	}
	public Date getBirthdate() {
		return birthdate;
	}
	public void setBirthdate(Date birthdate) {
		this.birthdate = birthdate;
	}
	public Date getJoinworkdate() {
		return joinworkdate;
	}
	public void setJoinworkdate(Date joinworkdate) {
		this.joinworkdate = joinworkdate;
	}
	public String getMobile() {
		return mobile;
	}
	public void setMobile(String mobile) {
		this.mobile = mobile;
	}
	public String getNativeplace() {
		return nativeplace;
	}
	public void setNativeplace(String nativeplace) {
		this.nativeplace = nativeplace;
	}
	public String getEmail() {
		return email;
	}
	public void setEmail(String email) {
		this.email = email;
	}
	public String getDeptcode() {
		return deptcode;
	}
	public void setDeptcode(String deptcode) {
		this.deptcode = deptcode;
	}
	public String getPostcode() {
		return postcode;
	}
	public void setPostcode(String postcode) {
		this.postcode = postcode;
	}
	public void setCode(String code) {
		this.code = code;
	}
	public boolean isStatus() {
		return status;
	}
	public void setStatus(boolean status) {
		this.status = status;
	}	
	public String getClerkcode() {
		return clerkcode;
	}
	public void setClerkcode(String clerkcode) {
		this.clerkcode = clerkcode;
	}
	@Override
    public Employee createEmployee(Employee e) {
        
    	if(e==null) {
    		
        	e=new Employee();
    	}
        //内部系统为uuid自增，这里不使用外部id
        e.setName(this.name);
        
        e.setUserName(this.code);
        
        e.setPassword("123456");
        
        e.setCode(this.code);
        
        e.setBirthDate(this.birthdate);
        
        e.setCreateTime(System.currentTimeMillis());
        
        e.setnSex(EmployeeSex.MAN);
        
        if(this.sex!=null) {
            if(this.sex=="1")
                e.setnSex(EmployeeSex.MAN);
            else
                e.setnSex(EmployeeSex.WOMAN);
        }
        
        e.setEmail(this.email);
        
        e.setPhone(this.mobile);
        
        e.setEnterWorkDate(this.joinworkdate);
        
        e.setnState(status?EmployeeState.WORK:EmployeeState.LEAVE);
        
        e.setClerkcode(this.clerkcode);
        
        return e;
    }
	@Override
	public String getDepartCode() {
		// TODO Auto-generated method stub
		return deptcode;
	}

	@Override
	public String getPostCode() {
		// TODO Auto-generated method stub
		return postcode;
	}
	@Override
	public String getCode() {
		// TODO Auto-generated method stub
		return code;
	}
	@Override
	public Boolean get_status() {
		
		return status;
	}
	@Override
	public String getUUID() {
		return uuid;
	}

	public void setUUID(String uuid) {
		this.uuid = uuid;
	}
}
