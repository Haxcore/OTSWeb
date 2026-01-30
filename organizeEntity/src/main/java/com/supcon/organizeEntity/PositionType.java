package com.supcon.organizeEntity;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.OneToMany;
import javax.persistence.OrderColumn;
import javax.persistence.Table;
import javax.persistence.Version;

import org.hibernate.annotations.GenericGenerator;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.supcon.commonResource.LangHelper;

 
@Entity 
@Table
public class PositionType {
	public PositionType() {
		setCode("");
		setId(UUID.randomUUID().toString());
		setChildtypeset(new ArrayList<PositionType>());
		setItemSet(new HashSet<PositionItem>());

	}
	 public static String RootId = "Root";
	public void GetAllQuarters(List<Quarters> oList) {

		for (PositionItem oTemp : getItemSet()) {
			oTemp.GetAllQuarters(oList);
		}

		for (PositionType oTemp : getChildtypeset()) {
			oTemp.GetAllQuarters(oList);
		}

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
	 
		PositionType other = (PositionType) obj;
		 return	 (id.equals(other.getId()));
		 
	}

	
	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	@Id
	@Column(name = "id")
	@GeneratedValue(generator = "paymentableGenerator")
	@GenericGenerator(name = "paymentableGenerator", strategy = "assigned")
	private String id;

	@Version
	private int version;
	@Column
	private String name;
	@Column
	private String typedesc;
	@OneToMany( fetch = FetchType.LAZY)
	@JoinColumn(name = "PositionTypeRefItemSet")
	@OrderColumn(name = "PositionTypeRefItemSetIndex")
	private Set<PositionItem> ItemSet;

	/**
	 * 职务子节点
	 */
	@OneToMany( fetch = FetchType.LAZY)
	@JoinColumn(name = "oParent")
	@OrderColumn(name = "PositionTypeIndex")
	private List<PositionType> childtypeset;

	@ManyToOne(fetch = FetchType.LAZY, optional = true)
	@JoinColumn(name = "oParent", nullable = true)
	private PositionType oParent;

	@Column
	private String code;
	public JSONObject getTree() {
		// TODO Auto-generated method stub

		JSONObject oNode = new JSONObject();
         oNode.put("metadata", new JSONObject());
         oNode.getJSONObject("metadata").put("id",getId())  ;
        
         oNode.put("attr", new JSONObject());
         oNode.getJSONObject("attr").put("id", getId());
         oNode.getJSONObject("attr").put("notetype", "type");

         oNode.put("data", new JSONObject());
         
         oNode.getJSONObject("data").put("title", getCode()+":"+ LangHelper.getMessage( getName()));
         
          
         JSONArray oChildAry = new JSONArray();
 
         
         for (PositionType Temp : getChildtypeset())
         { 
        		oChildAry.add(Temp.getTree() ); 
         } 
         
         if(getItemSet()!=null&&getItemSet().size()>0) {
        	 
        	List<PositionItem> items=getItemSet().stream().sorted(Comparator.comparing(PositionItem::getCode)).collect(Collectors.toList());
	    	for (PositionItem oItemTemp : items){
	      
	            oChildAry.add(oItemTemp.getTreeJson());
	        }
         }
         

         oNode.put("children", oChildAry);
		return oNode;
         
         
         
	}

	public Set<PositionItem> getItemSet() {
		return ItemSet;
	}

	public void setItemSet(Set<PositionItem> itemSet) {
		ItemSet = itemSet;
	}

	public String getCode() {
		return code;
	}

	public void setCode(String code) {
		this.code = code;
	}

	public String getTypedesc() {
		return typedesc;
	}

	public void setTypedesc(String typedesc) {
		this.typedesc = typedesc;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public List<PositionType> getChildtypeset() {
		return childtypeset;
	}

	public void setChildtypeset(List<PositionType> childtypeset) {
		this.childtypeset = childtypeset;
	}

	public PositionType getoParent() {
		return oParent;
	}

	public void setoParent(PositionType oParent) {
		this.oParent = oParent;
	}

	public int getVersion() {
		return version;
	}

	public void setVersion(int version) {
		this.version = version;
	}
}
