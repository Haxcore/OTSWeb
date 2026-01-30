package com.supcon.trainWeb.Entity;

import java.io.File;
import java.io.IOException;
import java.text.ParseException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.UUID;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.Inheritance;
import javax.persistence.InheritanceType;
import javax.persistence.JoinColumn;
import javax.persistence.OneToMany;
import javax.persistence.Table;

import org.hibernate.Session;
import org.hibernate.annotations.Cascade;
import org.hibernate.annotations.GenericGenerator;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.supcon.commonResource.CommonHelper;
import com.supcon.commonResource.Dao.BaseDaoNoGenerics;
import com.supcon.commonResource.Dao.Impl.BaseDaoNoGenericsImp;
import com.supcon.commonResource.util.DistributionBaseMgr;

/**
 * 场景对象
 * @author lijiaxin
 * @date 2023年1月3日
 *
 */
@Entity
@Table
@Inheritance(strategy = InheritanceType.JOINED)
public class PanoScene implements Cloneable{

	@Id
	@Column(name="id")
	@GeneratedValue(generator="uuid")
	@GenericGenerator(name="uuid", strategy="uuid")
	private String id;
	 
	// 场景名称
	@Column
	private String name;
	
	// 全景图片保存在服务器的相对路径
	@Column(name = "image_server_path")
	private String imgServerPath;
	 
	// 图片顺序
	@Column
	private int sequence;
	
	// 创建人
	@Column
	private String createBy;
	
	// 创建时间
	@Column
	private Date createTime;
	
	// 修改人
	@Column
	private String updateBy;
	
	// 修改时间
	@Column
	private Date updateTime;
	
	//复制原始的id
	@Column
	private String  sourceId;
	
	
	@OneToMany(fetch = FetchType.LAZY, targetEntity=PanoNode.class)
	@JsonIgnoreProperties("panoScene")
	@JoinColumn(name = "dependSceneId")
	private List<PanoNode> panoNodes;
	
	@Column
	private Integer renderStyle;
	
	public Integer getRenderStyle() {
		return renderStyle;
	}

	public void setRenderStyle(Integer renderStyle) {
		this.renderStyle = renderStyle;
	}

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}
	
	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getImgServerPath() {
		return imgServerPath;
	}
	
	public void setImgServerPath(String imgServerPath) {
		this.imgServerPath = imgServerPath;
	}
	
	public int getSequence() {
		return sequence;
	}
	
	public void setSequence(int sequence) {
		this.sequence = sequence;
	}
	
	public String getCreateBy() {
		return createBy;
	}

	public void setCreateBy(String createBy) {
		this.createBy = createBy;
	}

	public Date getCreateTime() {
		return createTime;
	}

	public void setCreateTime(Date createTime) {
		this.createTime = createTime;
	}

	public String getUpdateBy() {
		return updateBy;
	}

	public void setUpdateBy(String updateBy) {
		this.updateBy = updateBy;
	}

	public Date getUpdateTime() {
		return updateTime;
	}

	public void setUpdateTime(Date updateTime) {
		this.updateTime = updateTime;
	}

	public List<PanoNode> getPanoNodes() {
		return panoNodes;
	}
	
	public void setPanoNodes(List<PanoNode> panoNodes) {
		this.panoNodes = panoNodes;
	}

	public String getSourceId() {
		return sourceId;
	}

	public void setSourceId(String sourceId) {
		this.sourceId = sourceId;
	}

	public PanoScene clone(Session session, BaseDaoNoGenerics dao) throws Exception {
		
		PanoScene panoScene =(PanoScene) super.clone();
		panoScene.setSourceId(panoScene.getId());
		panoScene.setId(UUID.randomUUID().toString());
		//复制图片
		if(panoScene.getImgServerPath() != null && !panoScene.getImgServerPath().trim().isEmpty()){
			//复制图像文件，防止两个对象共用一个文件
			String newPath=CommonHelper.copyFileInSameDir(DistributionBaseMgr.download(panoScene.getImgServerPath()));
			if(!newPath.isEmpty()){
				panoScene.setImgServerPath(newPath.replace(DistributionBaseMgr.download("").getPath(), "").replaceAll("\\\\", "/"));
				
				File file = new File(newPath);
				DistributionBaseMgr.upload(file, panoScene.getImgServerPath());
			}else{
				panoScene.setImgServerPath(null);
			}
		}
		panoScene.setPanoNodes(new ArrayList<PanoNode>());
		
		for(PanoNode panoNode : this.getPanoNodes()) {
			panoScene.getPanoNodes().add(panoNode.clone(session,dao));
		}
		
		dao.save(session, panoScene);
		
		return panoScene;
	}

	public void deleteAllRef(BaseDaoNoGenericsImp dao, Session oSession) {
		// 先删除场景中所有节点
		List<PanoNode> pList=this.getPanoNodes();
		if(pList != null) {
			for(int j=pList.size() -1 ; j >=0 ; j-- ) {
				PanoNode panoNode =this.getPanoNodes().get(j);
				panoNode.deleteAllRef(dao,oSession);
			}
			pList.clear();
		}
		
		// 再删除场景
 		dao.delete(oSession,this);
	}
	
	public JSONObject toJSONObjectString(BaseDaoNoGenericsImp dao, String employeeId) {
		JSONObject paJsonObject = new JSONObject();
		
		paJsonObject.put("id", this.getId());
		paJsonObject.put("name", this.getName());
		paJsonObject.put("imgServerPath", this.getImgServerPath());
		paJsonObject.put("createBy", this.getCreateBy());
		paJsonObject.put("createTime", this.getCreateTime());
		paJsonObject.put("updateBy", this.getUpdateBy());
		paJsonObject.put("updateTime", this.getUpdateTime());
		JSONArray array=new JSONArray();
		if(this.getPanoNodes() != null) {
			for(int i = 0; i < this.getPanoNodes().size(); i++) {
				array.add(this.getPanoNodes().get(i).toJSONObjectString(dao, employeeId));
			}
		}
		paJsonObject.put("panoNodes", array.toJSONString());
		paJsonObject.put("sequence", this.getSequence());
		paJsonObject.put("sourceId", this.getSourceId());
		paJsonObject.put("renderStyle", this.getRenderStyle());
		return paJsonObject;
	}
	
	
}
