package com.supcon.trainWeb.Entity;

import java.util.HashSet;
import java.util.Set;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.JoinTable;
import javax.persistence.ManyToMany;
import javax.persistence.ManyToOne;
import javax.persistence.OneToMany;
import javax.persistence.Table;

import org.hibernate.annotations.GenericGenerator;

@Entity 
@Table
public class TrainSystemExecuteNodeContent {

	
	public TrainSystemExecuteNodeContent() {
		super();
		contents=new HashSet<TrainBasic>();
	}

	@Id
	@Column(name="id")
	@GeneratedValue(generator="uuid")
	@GenericGenerator(name="uuid", strategy="uuid")
	private String id;
	
	@ManyToOne
	@JoinColumn(name="nodeid")
	private TrainSystemExecuteNode node;
	
	@ManyToOne
	@JoinColumn(name="wfid")
	private TrainSystemWorkFlowInstance owner;
	
	@ManyToMany(fetch=FetchType.LAZY)
	@JoinTable(name="nodeContent_train",joinColumns={@JoinColumn(name="nodeContent_id")},inverseJoinColumns ={@JoinColumn(name="trainid")})
	public Set<TrainBasic> contents;

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public TrainSystemExecuteNode getNode() {
		return node;
	}

	public void setNode(TrainSystemExecuteNode node) {
		this.node = node;
	}

	public Set<TrainBasic> getContents() {
		return contents;
	}

	public void setContents(Set<TrainBasic> contents) {
		this.contents = contents;
	}

	public TrainSystemWorkFlowInstance getOwner() {
		return owner;
	}

	public void setOwner(TrainSystemWorkFlowInstance owner) {
		this.owner = owner;
	}
	
	
}
