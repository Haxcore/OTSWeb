package com.supcon.trainWeb.Entity;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.JoinColumn;
import javax.persistence.OneToMany;
import javax.persistence.Table;

import org.hibernate.Session;

import com.alibaba.fastjson.JSONObject;
import com.supcon.Mediator.IMediator;
import com.supcon.commonResource.Dao.Impl.BaseDaoNoGenericsImp;
import com.supcon.commonResource.util.RedisStringUtil;

@Entity
@Table
public class TrainSystemExecuteEnd extends TrainSystemExecuteBase {

	public TrainSystemExecuteEnd(int left, int top, int width, int height) {
		super(left, top, width, height);
		refInShapeSet = new HashSet<TrainSystemExecuteLine>();
	}
	public TrainSystemExecuteEnd() {
		refInShapeSet = new HashSet<TrainSystemExecuteLine>();
	}

	@OneToMany(fetch = FetchType.LAZY)
	@JoinColumn(name = "EndInRefLine")
	private Set<TrainSystemExecuteLine> refInShapeSet;

	public Set<TrainSystemExecuteLine> getRefInShapeSet() {
		return refInShapeSet;
	}

	public void setRefInShapeSet(Set<TrainSystemExecuteLine> refInShapeSet) {
		this.refInShapeSet = refInShapeSet;
	}

	@Override
	public void getNextNode(List<TrainSystemExecuteBase> nextlist) {

	}

	public String getType() {
		return TrainSystemExecuteBase.End;
	}

	@Override
	public TrainSystemExecuteBase execute(RedisStringUtil redisStringUtil, Session session, BaseDaoNoGenericsImp dao,
			TrainSystemWorkFlowInstance oWFInstance, JSONObject Param, String strCurUserEmployeeID, IMediator mediator)
			throws Exception {
		return null;
	}

}
