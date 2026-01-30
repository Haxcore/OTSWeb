package com.supcon.remoteLogin.entity;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.Table;
import javax.persistence.Version;
import org.hibernate.annotations.GenericGenerator;

@Entity 
@Table(name="JumpServerNode")
public class JumpServerNode {

	@Id
	@Column(name="id")
	@GeneratedValue(generator = "paymentableGenerator" ) 
	@GenericGenerator(name = "paymentableGenerator", strategy = "assigned")
	private String id;

	@Version
	private int version; 
	
	@Column(name="code")
	private String code;

	@Column(name="name")
	private String name;

	@Column(name="remark")
	private String remark;
	
	@Column(name="rip")
	private String rip;
	
	@Column(name="rport")
	private String rport;
	
	
	//协议类型
	@Column(name="requestType"  )
	private	Integer  requestType;
	
	
	//web服务器对应的协议类型
	@Column(name="webRequestType"  )
	private	Integer  webRequestType;
	
	//web服务器对应的ip
	@Column(name="webRip")
	private String webRip;
	
	//web服务器对应的端口号
	@Column(name="webPort")
	private String webPort;
	
	
	public Integer getWebRequestType() {
		return webRequestType;
	}

	public void setWebRequestType(Integer webRequestType) {
		this.webRequestType = webRequestType;
	}

	public String getWebRip() {
		return webRip;
	}

	public void setWebRip(String webRip) {
		this.webRip = webRip;
	}

	public String getWebPort() {
		return webPort;
	}

	public void setWebPort(String webPort) {
		this.webPort = webPort;
	}

	public Integer getRequestType() {
		return requestType;
	}

	public void setRequestType(Integer requestType) {
		this.requestType = requestType;
	}

	public int getVersion() {
		return version;
	}

	public String getId() {
		return id; 
	}

	public void setId(String id) {
		this.id = id;
	}
	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}
 
	public String getRemark() {
		return remark;
	}

	public void setRemark(String remark) {
		this.remark = remark;
	}
	
	public String getRip() {
		return rip;
	}

	public void setRip(String rip) {
		this.rip = rip;
	}

	public String getRport() {
		return rport;
	}

	public void setRport(String rport) {
		this.rport = rport;
	}

	public void setVersion(int version) {
		this.version = version;
	}

	@Override
	public int hashCode() {//注意，这里重写与否决定于结果
		return id.hashCode();
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;

		JumpServerNode other = (JumpServerNode) obj;
		return	 (id.equals(other.getId()));

	}

	public String getCode() {
		return code;
	}

	public void setCode(String code) {
		this.code = code;
	}

}
