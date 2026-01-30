package com.supcon.trainWeb.Entity.InductionEntity;

import java.util.HashSet;
import java.util.Set;

import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.JoinColumn;
import javax.persistence.OneToMany;
import javax.persistence.OrderColumn;
import javax.persistence.Table;

import org.hibernate.Session;
import com.supcon.commonResource.Dao.Impl.BaseDaoNoGenericsImp;
import com.supcon.commonResource.Entity.CommTree;
import com.supcon.trainWeb.Entity.TrainSystemExecuteEnd;
import com.supcon.trainWeb.Entity.TrainSystemExecuteNode;

@Entity
@Table 
public class InductSystemNode extends  CommTree{
	
	public Set<InductionSystemTraining> getContents() {
		return contents;
	}
	public void setContents(Set<InductionSystemTraining> contents) {
		this.contents = contents;
	}
	@OneToMany( fetch = FetchType.LAZY)
	@JoinColumn(name="InductSystemNode_id")
	@OrderColumn(name="InductSystemNodeIndex") 
	private Set<InductionSystemTraining> contents;
	
	public Set<InductionSystemTraining> getRecursiveContent(BaseDaoNoGenericsImp commonDao,Session session){
		//递归获取所有培训内容
		Set<InductionSystemTraining> ist=new HashSet<InductionSystemTraining>();
		ist.addAll(this.getContents());
		if(this.getParent()!=null) {
			
			InductSystemNode ts=commonDao.findById(session, this.getParent().getId(),InductSystemNode.class);
			ist.addAll(ts.getRecursiveContent(commonDao,session));
		}
		return ist;
	}
	@OneToMany
	@JoinColumn(name="InductSystemNode_id")
	private Set<TrainSystemExecuteNode> currentExecuteNode;

	public Set<TrainSystemExecuteNode> getCurrentExecuteNode() {
		return currentExecuteNode;
	}
	public void setCurrentExecuteNode(Set<TrainSystemExecuteNode> currentExecuteNode) {
		this.currentExecuteNode = currentExecuteNode;
	}
	
	
}
