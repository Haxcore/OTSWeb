package com.supcon.trainWeb.Entity;

import com.alibaba.fastjson.JSONObject;
import com.supcon.commonResource.Dao.Impl.BaseDaoNoGenericsImp;
import com.supcon.commonResource.Entity.CommTree;
import com.supcon.commonResource.GlobalInfo;
import com.supcon.organizeEntity.Department;
import com.supcon.organizeEntity.Employee;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;

import javax.persistence.CascadeType;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.JoinColumn;
import javax.persistence.JoinTable;
import javax.persistence.ManyToMany;
import javax.persistence.OneToMany;
import javax.persistence.OrderColumn;
import javax.persistence.Table;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Entity
@Table(name="ResourceNode")
public class ResourceNode extends  CommTree{

	public ResourceNode()
	{
		adminSet = new HashSet<Employee>();
		setResourceItemList(new ArrayList<ResourceItem>());
	}
	 
	public List<ResourceItem> getResourceItemList() {
		return ResourceItemList;
	}

	public void getResourceAllItemList(BaseDaoNoGenericsImp dao, List<ResourceItem> list) {

		for(ResourceItem iter : this.getResourceItemList())
		{
			if(iter==null) {
				
				continue; 
			}
			list.add(iter);
		}
		
		for(CommTree iter : this.getChildrenList())
		{
			dao.findById(iter.getId(), ResourceNode.class).getResourceAllItemList(dao, list);
		}
	}
	
	public void setResourceItemList(List<ResourceItem> resourceItemList) {
		ResourceItemList = resourceItemList;
	}

	public Set<Employee> getAdminSet() {
		return adminSet;
	}

	public void setAdminSet(Set<Employee> adminSet) {
		this.adminSet = adminSet;
	}

	@OneToMany(fetch = FetchType.LAZY, cascade=CascadeType.ALL)
	@JoinColumn(name="ResourceNode_ID")
	@OrderColumn(name="ResourceNodeIndex") 
	@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
	private List<ResourceItem> ResourceItemList;

    @ManyToMany(fetch=FetchType.LAZY)
	@JoinTable(name="ResourceNode_Employee",joinColumns={@JoinColumn(name="ResourceNode_id")},inverseJoinColumns ={@JoinColumn(name="Employee_id")})
    @Cache(usage = CacheConcurrencyStrategy.READ_WRITE)  
	private Set<Employee> adminSet;
	 
	@OneToMany(fetch = FetchType.LAZY, cascade=CascadeType.ALL)
	@JoinColumn(name="ResourceNode_ID")
	@OrderColumn(name="ResourceNodeIndex") 
	@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
	private List<ResourceUserRight> ResourceUserRightList;

	public boolean isAdmin(BaseDaoNoGenericsImp dao, Employee employee) {
		// TODO Auto-generated method stub
		
		if(employee.getDepartment() == null)
		{
			return true;
		}
		if(adminSet.contains(employee))
		{
			return true;
		}
		else
		{
			 
			 if(this.getParent() != null)
			 {
				 return  dao.findById(getParent().getId(), ResourceNode.class).isAdmin(dao, employee);
			 }
		}
		return false;
	}

	public boolean hasUser(Employee oEmployee) {
		// TODO Auto-generated method stub

		for(ResourceUserRight iter : this.getResourceUserRightList())
		{
			if(iter.getEmployee() != null && iter.getEmployee().getId().equals(oEmployee.getId()))
			{
				return true;
			}
		}
		
		return false;
	}
	public boolean hasUser(Department oEmployee) {
		// TODO Auto-generated method stub
		for(ResourceUserRight iter : this.getResourceUserRightList())
		{
			if(iter.getDepart() != null && iter.getDepart().getId().equals(oEmployee.getId()))
			{
				return true;
			}
		}
		
		return false;
	}
	public List<ResourceUserRight> getResourceUserRightList() {
		return ResourceUserRightList;
	}

	public void setResourceUserRightList(List<ResourceUserRight> resourceUserRightList) {
		ResourceUserRightList = resourceUserRightList;
	}

	public void getUserRight(BaseDaoNoGenericsImp dao,Employee employee, JSONObject right) {
		// TODO Auto-generated method stub
		
		if(employee.getDepartment() == null)
		{
			right.put("hasView","1");
			right.put("hasDownLoad","1");
			return;
		}
		
		if(this.isAdmin(dao, employee))
		{
			right.put("hasView","1");
			right.put("hasDownLoad","1");
			return;
		}
		for(ResourceUserRight iter : this.getResourceUserRightList())
		{
			boolean has = false;
			if(iter.getEmployee() != null && iter.getEmployee().getId().equals(employee.getId()))
			{
				
				has = true;
			}
			if(iter.getDepart() != null && iter.getDepart().getId().equals(employee.getDepartment().getId()))
			{
				has = true;
			}
			
			if(has)
			{
				if(iter.getItemRight() == 0 ||
					iter.getItemRight() == 1
						)
				{
					
					right.put("hasView","1");
					
				}
				if(iter.getItemRight() == 0 ||
						iter.getItemRight() == 2
							)
					{
						
					right.put("hasDownLoad","1");
						
					}
			}
			
		}
		
		if(this.getParent() != null)
		{
			dao.findById(this.getParent().getId(), ResourceNode.class).getUserRight(dao, employee, right);
			
		}
	}
	private boolean getUpRight(Employee employee) {
		
		boolean has = false;
		if(this.getParent()!=null) {
			if(((ResourceNode)this.getParent()).getUpRight(employee)) {
				
				return true;
			}
		}
		for(ResourceUserRight iter : this.getResourceUserRightList())
		{
			if(iter.getEmployee() != null && iter.getEmployee().getId().equals(employee.getId()))
			{
				
				has = true;
			}
			if(iter.getDepart() != null && iter.getDepart().getId().equals(employee.getDepartment().getId()))
			{
				has = true;
			}
		}
		return has;
	}
	private boolean getDownRight(Employee employee) {
		
		boolean has = false;
		for (CommTree resourceItem : this.getChildrenList()) {
			
			ResourceNode node=(ResourceNode)resourceItem;
			
			for(ResourceUserRight iter : node.getResourceUserRightList())
			{
				if(iter.getEmployee() != null && iter.getEmployee().getId().equals(employee.getId()))
				{
					
					has = true;
					break;
				}
				if(iter.getDepart() != null && iter.getDepart().getId().equals(employee.getDepartment().getId()))
				{
					has = true;
					break;
				}
			}
			
			if(has) {
				break;
			}else {
				has=node.getDownRight(employee);
				if(has) {
					break;
				}
			}
		}
		return has;
	}
	private boolean getRightStatus(BaseDaoNoGenericsImp dao,Employee employee) {

		if(this.isAdmin(dao, employee))
		{
			return true;
		}
		boolean has = false;
		if(this.getParent()!=null) {
			if(((ResourceNode)this.getParent()).getUpRight(employee)) {
				
				return true;
			}
		}
		for(ResourceUserRight iter : this.getResourceUserRightList())
		{
			if(iter.getEmployee() != null && iter.getEmployee().getId().equals(employee.getId()))
			{
				
				has = true;
			}
			if(iter.getDepart() != null && iter.getDepart().getId().equals(employee.getDepartment().getId()))
			{
				has = true;
			}
		}
		if(!has) {
			if(this.getDownRight(employee)) {
				return true;
			}
		}
		return has;
	}
	@Override
	public JSONObject getTree(boolean needCode,String filterName,BaseDaoNoGenericsImp dao) {
		
		JSONObject trees=super.getTree(needCode,filterName,dao);
		
		Employee emp=dao.findById(GlobalInfo.getUserInfo(), Employee.class);
		
		if(!getRightStatus(dao,emp)) {
			
			if(this.getParent()==null) {
				return trees;
			}
			return null;
		}
		
		return trees;
	}


}
