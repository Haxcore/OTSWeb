package com.supcon.trainWeb.Entity;

import com.alibaba.fastjson.JSONObject;
import com.supcon.organizeEntity.Employee;
import com.supcon.trainWeb.Entity.enumClass.CreditOrderState_Enum;
import org.hibernate.annotations.GenericGenerator;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;
import java.util.Date;

/**
 * 积分商品订单
 * @author lijiaxin
 * @date 2024年3月15日
 */
@Entity
@Table
public class CreditOrder {

    @Id
    @Column
    @GeneratedValue(generator = "uuid")
    @GenericGenerator(name = "uuid", strategy = "uuid")
    private String id;

    // 商品
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn
    private CreditGoods creditGoods;

    // 订单日期
    @Column
    private Date createTime;

    // 客户
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn
    private Employee employee;

    // 收货方式
    @Column
    private String receiveMethod;

    // 商品数量
    @Column
    private Integer number;

    // 单价
    @Column
    private Double unitPrice;

    // 总价
    @Column
    private Double totalPrice;

    // 订单状态
    @Column
    private CreditOrderState_Enum state;

    // 备注
    @Column
    private String remark;
    
    //商品样式
    @Column
    private String goodsStyle;
    
    //商品规格
    @Column
    private String goodsSpecific;

    // 删除标志位
    @Column
    private Boolean isDel;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public CreditGoods getCreditGoods() {
        return creditGoods;
    }

    public void setCreditGoods(CreditGoods creditGoods) {
        this.creditGoods = creditGoods;
    }

    public Date getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }

    public Employee getEmployee() {
        return employee;
    }

    public void setEmployee(Employee employee) {
        this.employee = employee;
    }

    public String getReceiveMethod() {
        return receiveMethod;
    }

    public void setReceiveMethod(String receiveMethod) {
        this.receiveMethod = receiveMethod;
    }

    public Integer getNumber() {
        return number;
    }

    public void setNumber(Integer number) {
        this.number = number;
    }

    public Double getUnitPrice() {
        return unitPrice;
    }

    public void setUnitPrice(Double unitPrice) {
        this.unitPrice = unitPrice;
    }

    public Double getTotalPrice() {
        return totalPrice;
    }

    public void setTotalPrice(Double totalPrice) {
        this.totalPrice = totalPrice;
    }

    public CreditOrderState_Enum getState() {
        return state;
    }

    public void setState(CreditOrderState_Enum state) {
        this.state = state;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }

    public Boolean getDel() {
        return isDel != null ? isDel : false;
    }

    public void setDel(Boolean del) {
        isDel = del;
    }
    
    

    public String getGoodsStyle() {
		return goodsStyle;
	}

	public void setGoodsStyle(String goodsStyle) {
		this.goodsStyle = goodsStyle;
	}

	public String getGoodsSpecific() {
		return goodsSpecific;
	}

	public void setGoodsSpecific(String goodsSpecific) {
		this.goodsSpecific = goodsSpecific;
	}

	public JSONObject getJSONData() {
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("id", this.getId());
        jsonObject.put("goodsCode", this.getCreditGoods() != null ? this.getCreditGoods().getCode() : "");
        jsonObject.put("goodsName", this.getCreditGoods() != null ? this.getCreditGoods().getName() : "");
        jsonObject.put("createTime", this.getCreateTime());
        jsonObject.put("employee", this.getEmployee().getName());
        jsonObject.put("receiveMethod", this.getReceiveMethod() != null ? this.getReceiveMethod() : "");
        jsonObject.put("number", this.getNumber() != null ? this.getNumber() : 0);
        jsonObject.put("unitPrice", this.getUnitPrice() != null ? this.getUnitPrice() : 0);
        jsonObject.put("totalPrice", this.getTotalPrice() != null ? this.getTotalPrice() : 0);
        jsonObject.put("state", this.getState().getState());
        jsonObject.put("remark", this.getRemark() != null ? this.getRemark() : "");
        jsonObject.put("goodsStyle", this.getGoodsStyle() != null ? this.getGoodsStyle() : "");
        jsonObject.put("goodsSpecific", this.getGoodsSpecific() != null ? this.getGoodsSpecific() : "");        
        jsonObject.put("imgs", this.getCreditGoods() != null ? this.getCreditGoods().getImg() : "");

        return jsonObject;
    }
}
