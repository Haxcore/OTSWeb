package com.supcon.trainWeb.Entity;

import javax.persistence.CascadeType;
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

import org.hibernate.annotations.GenericGenerator;

import com.supcon.commonResource.Entity.CommTree;
import com.supcon.trainWeb.Entity.enumClass.ChallengeBankType_enum;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * 题库闯关信息
 */
@Entity
@Table
public class ChallengeBank {

    public ChallengeBank() {
        setId(UUID.randomUUID().toString());
        setConfigList(new ArrayList<ChallengeConfig>());
        
     }

	@Id
	@Column(name="id")
	@GeneratedValue(generator = "paymentableGenerator" ) 
	@GenericGenerator(name = "paymentableGenerator", strategy = "assigned")
	private	String id;
	 
	/*闯关信息类别*/
	@Column
	private ChallengeBankType_enum type;
 
    /*关联题库的类型*/
	@ManyToOne(fetch=FetchType.LAZY)
    @JoinColumn(name="typeid")
	private CommTree tree;
	
	/*关卡配置集合*/
	@OneToMany(cascade=CascadeType.ALL,fetch = FetchType.LAZY)
	@JoinColumn(name="ChallengeBankId")
	@OrderColumn(name="ChallengeBankIndex")  
	private List<ChallengeConfig> configList;

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public ChallengeBankType_enum getType() {
		return type;
	}

	public void setType(ChallengeBankType_enum type) {
		this.type = type;
	}

	public CommTree getTree() {
		return tree;
	}

	public void setTree(CommTree tree) {
		this.tree = tree;
	}

	public List<ChallengeConfig> getConfigList() {
		return configList;
	}

	public void setConfigList(List<ChallengeConfig> configList) {
		this.configList = configList;
	}
	
	//获取有效的关卡
	public List<ChallengeConfig> getConfigListEx() {
		List<ChallengeConfig> configs  =  configList.stream().filter(u->!u.getIsDeleted()).collect(Collectors.toList());
		return configs;
	}

}
