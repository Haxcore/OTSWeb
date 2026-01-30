package com.supcon.organizeEntity.mainDataSync.HSGY;

import com.supcon.organizeEntity.mainDataSync.MainDataPostInterface;

public class WsHSGYPost implements MainDataPostInterface{

    /**
     * 单位代码
     */
    private String postcode;
    /**
     * 单位全称
     */
    private String postname;
    /**
     * 所属部门
     */
    private String deptcode;
    
	public String getPostcode() {
		return postcode;
	}
	public void setPostcode(String postcode) {
		this.postcode = postcode;
	}
	public String getPostname() {
		return postname;
	}
	public void setPostname(String postname) {
		this.postname = postname;
	}
	public String getDeptcode() {
		return deptcode;
	}
	public void setDeptcode(String deptcode) {
		this.deptcode = deptcode;
	}
	@Override
	public String getCode() {
		
		return postcode;
	}
	@Override
	public String getName() {
		
		return postname;
	}
	@Override
	public String getDeptCode() {
		
		return deptcode;
	}
	private String uuid;
	@Override
	public String getUUID() {
		return uuid;
	}

	public void setUUID(String uuid) {
		this.uuid = uuid;
	}
    
    
}
