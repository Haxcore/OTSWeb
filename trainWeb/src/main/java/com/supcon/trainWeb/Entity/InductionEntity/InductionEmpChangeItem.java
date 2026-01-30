package com.supcon.trainWeb.Entity.InductionEntity;

public class InductionEmpChangeItem {
	
	
	
	public InductionEmpChangeItem(String eid, String did, String qid) {
		super();
		this.eid = eid;
		this.did = did;
		this.qid = qid;
	}
	private  String eid;
	private  String did;
	private  String qid;
	
	public String getEid() {
		return eid;
	}
	public void setEid(String eid) {
		this.eid = eid;
	}
	public String getDid() {
		return did;
	}
	public void setDid(String did) {
		this.did = did;
	}
	public String getQid() {
		return qid;
	}
	public void setQid(String qid) {
		this.qid = qid;
	}
	
	
}
