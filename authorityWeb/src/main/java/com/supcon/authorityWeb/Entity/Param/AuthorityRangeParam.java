package com.supcon.authorityWeb.Entity.Param;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.ManyToMany;
import javax.persistence.Table;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.supcon.authorityObj.Entity.AuthorityParam;
import com.supcon.organizeEntity.Department;

@Entity
@Table
public class AuthorityRangeParam extends AuthorityParam{

	@Override
	public void parseJSONObject(JSONObject paramObject) {
		
		
	}
	@Override
	public JSONObject getJSONObject() {
		JSONObject res=new JSONObject();
		res.put("self", getDirectRangeSignal());
		res.put("join", getJoined());
		if(!getDirectRangeSignal()) {
			Set<String> names=getDeparts().stream().map(Department::getName).collect(Collectors.toSet());
			Set<String> ids=getDeparts().stream().map(Department::getId).collect(Collectors.toSet());
			JSONObject depart=new JSONObject();
			depart.put("names", String.join(",", names));
			depart.put("ids", ids);
			res.put("depart",depart);
		}
		return res;
	}
	public Set<Department> getRange(){
		Set<Department> deSet=new HashSet<Department>();
		//非本部门指定则返回部门范围集合
		if(!getDirectRangeSignal()) {
			if(getJoined()) {
				List<Department> deList=new ArrayList<Department>();
				for (Department de : getDeparts()) {
					
					de.getAllChildrenList(deList);
				}	
				deSet.addAll(deList);
			}
		}
		return deSet;
	}
	@ManyToMany
	private Set<Department> departs;
	
	@Column
	private Boolean directRangeSignal;
	
	@Column
	private Boolean joined;
	
	public Boolean getJoined() {
		return joined;
	}
	public void setJoined(Boolean joined) {
		this.joined = joined;
	}
	public Set<Department> getDeparts() {
		return departs;
	}
	public void setDeparts(Set<Department> departs) {
		this.departs = departs;
	}
	public Boolean getDirectRangeSignal() {
		return directRangeSignal;
	}
	public void setDirectRangeSignal(Boolean directRangeSignal) {
		this.directRangeSignal = directRangeSignal;
	}
	
	
	
}
