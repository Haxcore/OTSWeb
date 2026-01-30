package com.supcon.trainWeb.Entity;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.Set;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.OneToMany;
import javax.persistence.Table;

import org.docx4j.model.datastorage.XPathEnhancerParser.relationalExpr_return;
import org.hibernate.Session;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.supcon.Mediator.IMediator;
import com.supcon.commonResource.Dao.Impl.BaseDaoNoGenericsImp;
 

@Entity
@Table
public class TrainSystemExecuteStart extends TrainSystemExecuteBase {
	 
	
	@Column
	private int wfVersion;
	
	@Column
	private boolean bdelete;

    @ManyToOne(fetch=FetchType.LAZY )//删除时撤销所有的外键关联
    @JoinColumn(name="TrainSystemItem_id" )
	private TrainSystemItem owner;

	public TrainSystemExecuteStart(int left, int top, int width, int height) {
		super(left, top, width, height);
	}

	public TrainSystemExecuteStart() {
		super();
	}

	public JSONArray getJSON() {
		
		Map<String, TrainSystemExecuteBase> oActionMap = new HashMap<String, TrainSystemExecuteBase>();

		Queue<TrainSystemExecuteBase> oSearchQueue = new LinkedList<TrainSystemExecuteBase>();

		oSearchQueue.offer(this);

		while (oSearchQueue.size() != 0) {

			TrainSystemExecuteBase oAction = oSearchQueue.poll();

			if (oActionMap.containsKey(oAction.getId())) {
				continue;
			}

			oActionMap.put(oAction.getId(), oAction);

			List<TrainSystemExecuteBase> oListNext = new ArrayList<TrainSystemExecuteBase>();
			oAction.getNextNode(oListNext);

			for (int i = 0; i < oListNext.size(); ++i) {
				oSearchQueue.offer(oListNext.get(i));
			}

		}

		JSONArray dyArray = new JSONArray();

		for (Map.Entry<String, TrainSystemExecuteBase> entry : oActionMap.entrySet()) {
			JSONObject dyItem = new JSONObject();

			entry.getValue().getJsonData(dyItem);

			dyArray.add(dyItem);
		}

		return dyArray;
	}



	public boolean isBdelete() {
		return bdelete;
	}



	public void setBdelete(boolean bdelete) {
		this.bdelete = bdelete;
	}


	@Override
	public int getWfVersion() {
		return wfVersion;
	}



	public void setWfVersion(int wfVersion) {
		this.wfVersion = wfVersion;
	}



	public TrainSystemItem getOwner() {
		return owner;
	}



	public void setOwner(TrainSystemItem owner) {
		this.owner = owner;
	}

}
