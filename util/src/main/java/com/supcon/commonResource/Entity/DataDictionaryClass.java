package com.supcon.commonResource.Entity;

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
public class DataDictionaryClass {
	public DataDictionaryClass() {
		setChildClassSet(new HashSet<DataDictionaryClass>());
         setDictionarySet(new HashSet<DataDictionaryItem>());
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

		DataDictionaryClass other = (DataDictionaryClass) obj;
		return (getId().equals(other.getId()));

	}

	public void getAllChild(List<DataDictionaryItem> oList) {
		// IEnumerable<ActionStart> oEnu = WFSet.Cast<ActionStart>();

		for (DataDictionaryItem oTemp : DictionarySet) {
			if(!oTemp.isBeenDeleted())
			   oList.add(oTemp);
		}

		for (DataDictionaryClass oTemp : getChildClassSet()) {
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
	
	@OneToMany( fetch = FetchType.LAZY)
	@JoinColumn(name = "DataDictionaryClass")
	private Set<DataDictionaryClass> childClassSet;
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "oParentClass", nullable = true)
	private DataDictionaryClass oParentClass;
	public DataDictionaryClass getoParentClass() {
		return oParentClass;
	}

	public void setoParentClass(DataDictionaryClass oParentClass) {
		this.oParentClass = oParentClass;
	}

	@OneToMany( fetch = FetchType.LAZY)
	@JoinColumn(name = "DataDictionaryItem")

	private Set<DataDictionaryItem> DictionarySet;

	public Set<DataDictionaryItem> getDictionarySet() {
		return DictionarySet;
	}

	public void setDictionarySet(Set<DataDictionaryItem> dictionarySet) {
		DictionarySet = dictionarySet;
	}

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
		
		oData.put("title",  LangHelper.getMessage(this.getName()));
		
		oRoot.put("data", oData);
		
		JSONArray oChildAry = new JSONArray();
		
		
		for(DataDictionaryClass iter : this.getChildClassSet())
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

	public Set<DataDictionaryClass> getChildClassSet() {
		return childClassSet;
	}

	public void setChildClassSet(Set<DataDictionaryClass> childClassSet) {
		this.childClassSet = childClassSet;
	}

	public boolean isSystemitem() {
		return systemitem;
	}

	public void setSystemitem(boolean systemitem) {
		this.systemitem = systemitem;
	}
}
