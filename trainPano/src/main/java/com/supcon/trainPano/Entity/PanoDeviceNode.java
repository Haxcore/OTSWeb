package com.supcon.trainPano.Entity;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Table;

import com.alibaba.fastjson.JSONObject;
import com.supcon.commonResource.Dao.Impl.BaseDaoNoGenericsImp;
import com.supcon.trainWeb.Entity.PanoNode;

/**
 * 现场站阀门节点类型
 */
@Entity
@Table
public class PanoDeviceNode extends PanoNode{
	
	/**
	 * 设备名
	 */
	@Column
	public String device;
	
	public String getDevice() {
		return device;
	}
	public void setDevice(String device) {
		this.device = device;
	}
	/**
	 * 组合阀门坐标X
	 */
	@Column
	private String threeValuePositionX;
	/**
	 * 组合阀门坐标Y
	 */
	@Column
	private String threeValuePositionY;
	/**
	 * 组合阀门坐标Z
	 */
	@Column
	private String threeValuePositionZ;
	
	
	public String getThreeValuePositionX() {
		return threeValuePositionX;
	}
	public void setThreeValuePositionX(String threeValuePositionX) {
		this.threeValuePositionX = threeValuePositionX;
	}
	public String getThreeValuePositionY() {
		return threeValuePositionY;
	}
	public void setThreeValuePositionY(String threeValuePositionY) {
		this.threeValuePositionY = threeValuePositionY;
	}
	public String getThreeValuePositionZ() {
		return threeValuePositionZ;
	}
	public void setThreeValuePositionZ(String threeValuePositionZ) {
		this.threeValuePositionZ = threeValuePositionZ;
	}
	@Override
	public JSONObject toJSONObjectString(BaseDaoNoGenericsImp dao, String employeeId) {
		
		JSONObject res=super.toJSONObjectString(dao, employeeId);
		res.put("device", getDevice());
		res.put("threeValuePositionX", getThreeValuePositionX());
		res.put("threeValuePositionY", getThreeValuePositionY());
		res.put("threeValuePositionZ", getThreeValuePositionZ());
		return res;
	}
	@Override
	public void update(PanoNode panoNode) {
		
		super.update(panoNode);
		PanoDeviceNode oNode=(PanoDeviceNode)panoNode;
		this.setDevice(oNode.getDevice());
//		this.setThreeValuePositionX(oNode.getThreeValuePositionX());
//		this.setThreeValuePositionY(oNode.getThreeValuePositionY());
//		this.setThreeValuePositionZ(oNode.getThreeValuePositionZ());
	}
}
