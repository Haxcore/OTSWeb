package com.supcon.trainWeb.Entity;
import java.util.List;
import java.util.Set;

import javax.persistence.CascadeType;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.OneToMany;
import javax.persistence.OrderColumn;
import javax.persistence.Table;

import org.hibernate.Session;

import java.util.ArrayList;
import java.util.HashSet;

import com.supcon.commonResource.Dao.Impl.BaseDaoNoGenericsImp;
import com.supcon.commonResource.Entity.CommTree;
import com.supcon.commonResource.Entity.CommTreeInterface;
import com.supcon.trainWeb.Entity.InductionEntity.InductionSystemTraining;

@Entity
@Table 
public class TrainSystemNode extends  CommTree{

	public TrainSystemNode()
	{
		super();
		
		setChildItemList(new ArrayList<TrainSystemItem>());
	}
	public List<TrainSystemItem> getChildItemList() {
		return childItemList;
	}
	public void setChildItemList(List<TrainSystemItem> childItemList) {
		this.childItemList = childItemList;
	}
	
	@OneToMany( fetch = FetchType.LAZY)
	@JoinColumn(name="TrainSystemNode_id")
	@OrderColumn(name="TrainSystemNodeIndex") 
	private List<TrainSystemItem> childItemList;
	
	@Override
	public boolean preDelValidCheck() {
		
		if(childItemList.size()>0) {
			
			return false;
		}
		return true;
	}
}
