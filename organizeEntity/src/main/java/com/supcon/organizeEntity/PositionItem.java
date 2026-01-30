package com.supcon.organizeEntity;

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

import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;
import org.hibernate.annotations.Cascade;
import org.hibernate.annotations.GenericGenerator;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
@Entity 
@Table
public class PositionItem {
	
	 
	public PositionItem() {
	 
		setId(UUID.randomUUID().toString());
		setQuartersSet( new HashSet<Quarters>());
	}
 
	public void GetAllQuarters(List<Quarters> oList) {

	//	for (Quarters oTemp : quartersSet) {
		//	oList.add(oTemp);
	//	}
	}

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

		PositionItem other = (PositionItem) obj;
		return (getId().equals(other.getId()));

	}

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public PositionItem getParent() {
		return parent;
	}

	public void setParent(PositionItem parent) {
		this.parent = parent;
	}
	public JSONObject getTreeJson()
	{
		JSONObject oRoot = new JSONObject();
		JSONObject metadata = new JSONObject();
		metadata.put("id", this.getId());
		
		JSONObject attr = new JSONObject();
		
		attr.put("code",this.getCode());
		attr.put("id", this.getId());
		
		oRoot.put("metadata", metadata);
		oRoot.put("attr", attr);
		
		
		JSONObject oData = new JSONObject();
		
		oData.put("title", this.getCode()+":"+this.getName());
		
		oRoot.put("data", oData);
		
		JSONArray oChildAry = new JSONArray();
		
		List<PositionItem> items=this.getChildrenList();
		
		if(items!=null&&items.size()>0) {
			
			items=items.stream().sorted(Comparator.comparing(PositionItem::getCode)).collect(Collectors.toList());
		}
		
		for(PositionItem iter : items)
		{
			 
			oChildAry.add(iter.getTreeJson( ));
			
		}
		
		oRoot.put("children", oChildAry);
		return oRoot;
	}
	public List<PositionItem> getChildrenList() {
		return childrenList;
	}

	public void setChildrenList(List<PositionItem> childrenList) {
		this.childrenList = childrenList;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public PositionType getOwnerType() {
		return OwnerType;
	}

	public void setOwnerType(PositionType ownerType) {
		OwnerType = ownerType;
	}

	public String getCode() {
		return code;
	}

	public void setCode(String code) {
		this.code = code;
	}

	public String getItemdesc() {
		return itemdesc;
	}

	public void setItemdesc(String itemdesc) {
		this.itemdesc = itemdesc;
	}
	
	@Id
	@Column(name = "id")
	@GeneratedValue(generator = "paymentableGenerator")
	@GenericGenerator(name = "paymentableGenerator", strategy = "assigned")
	private String id;
	

	@Version
	public int version;
	@Column
	private String name;
	@Column
	private String itemdesc;

	@OneToMany( fetch = FetchType.LAZY)
	@JoinColumn(name = "PositionItemRefQuarters") 
	public Set<Quarters> quartersSet;

	@ManyToOne( fetch = FetchType.LAZY)
	@JoinColumn(name = "PositionTypeRefItemSet" )
	private PositionType OwnerType;
	@Column
	private String code;
	
	
	
	@OneToMany(fetch = FetchType.LAZY, targetEntity=PositionItem.class)
	@Cascade(value=org.hibernate.annotations.CascadeType.SAVE_UPDATE)
	@JoinColumn(name="parent")
	@OrderColumn(name="PositionItemIndex") 
	@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
	private List<PositionItem> childrenList;

	 
	@ManyToOne(fetch = FetchType.LAZY)
	@Cascade(value=org.hibernate.annotations.CascadeType.SAVE_UPDATE)
    @JoinColumn(name="parent",nullable=true)
	private PositionItem parent;
	
	// 删除标志位
	@Column
	private Boolean isDel;


	public Set<Quarters> getQuartersSet() {
		return quartersSet;
	}

	public void setQuartersSet(Set<Quarters> quartersSet) {
		this.quartersSet = quartersSet;
	}

	public Boolean getIsDel() {
		return isDel;
	}

	public void setIsDel(Boolean isDel) {
		this.isDel = isDel;
	}
	
	
	
	
}
