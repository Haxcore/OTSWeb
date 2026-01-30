package com.supcon.workflow.Entity;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.OneToMany;
import javax.persistence.Table;
import javax.persistence.Version;

import org.hibernate.annotations.GenericGenerator;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.supcon.commonResource.LangHelper;
 

@Entity
@Table
public class WFClass {
	public WFClass() {
		setChildClassSet(new HashSet<WFClass>());
		setWFSet(new HashSet<ActionStart>());

		setSystemitem(true);
	}

	public static String RootID="root";
	
	@Override
	public int hashCode() {// 注意，这里重写与否决定于结果

		return getId().hashCode();
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;

		WFClass other = (WFClass) obj;
		return (getId().equals(other.getId()));

	}

	public void getAllChild(List<ActionStart> oList) {
		// IEnumerable<ActionStart> oEnu = WFSet.Cast<ActionStart>();

		for (ActionStart oTemp : getWFSet()) {
			oList.add(oTemp);
		}

		for (WFClass oTemp : getChildClassSet()) {
			oTemp.getAllChild(oList);
		}
	}

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	@Column
	private boolean systemitem;
	@Id
	@Column(name = "id")
	@GeneratedValue(generator = "paymentableGenerator")
	@GenericGenerator(name = "paymentableGenerator", strategy = "assigned")
	private String id;
	@Version
	public int version;
	@Column
	private String name;
	
	@OneToMany(fetch = FetchType.LAZY) 
	@JoinColumn(name = "WFClassRefWFClass")
	private Set<WFClass> childClassSet;
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "oParentClass", nullable = true)
	private WFClass oParentClass;
	@OneToMany(fetch = FetchType.LAZY) 
	@JoinColumn(name = "WFClassRefActionStart")
	private Set<ActionStart> WFSet;

	public JSONObject getTree( ) {
		// TODO Auto-generated method stub
		
		JSONObject oRoot = new JSONObject();
		JSONObject metadata = new JSONObject();
		metadata.put("id", this.getId());
		
		JSONObject attr = new JSONObject();
		
	 
		attr.put("id", this.getId());
		
		oRoot.put("metadata", metadata);
		oRoot.put("attr", attr);
		
		
		JSONObject oData = new JSONObject();
		
		oData.put("title", LangHelper.getMessage( this.getName()));
		
		oRoot.put("data", oData);
		
		JSONArray oChildAry = new JSONArray();
		
		
		for(WFClass iter : this.getChildClassSet())
		{
			 
			oChildAry.add(iter.getTree() );
			
		}
		
		oRoot.put("children", oChildAry);
		return oRoot;
		 
		 
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public Set<WFClass> getChildClassSet() {
		return childClassSet;
	}

	public void setChildClassSet(Set<WFClass> childClassSet) {
		this.childClassSet = childClassSet;
	}

	public Set<ActionStart> getWFSet() {
		return WFSet;
	}

	public void setWFSet(Set<ActionStart> wFSet) {
		WFSet = wFSet;
	}

	public boolean isSystemitem() {
		return systemitem;
	}

	public void setSystemitem(boolean systemitem) {
		this.systemitem = systemitem;
	}

	public WFClass getoParentClass() {
		return oParentClass;
	}

	public void setoParentClass(WFClass oParentClass) {
		this.oParentClass = oParentClass;
	}
}
