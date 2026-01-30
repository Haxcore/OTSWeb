package com.supcon.remoteLogin.entity;

import com.alibaba.fastjson.JSONObject;
import com.supcon.commonResource.CommonHelper;
import com.supcon.commonResource.GlobalInfo;
import org.apache.commons.lang3.StringUtils;
import org.hibernate.annotations.GenericGenerator;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;
import javax.persistence.Version;
import java.text.ParseException;
import java.util.Date;
import java.util.UUID;

/**
 * 学员机站点预约类
 * @date 2025年9月17日
 */
@Entity
@Table
public class RemoteNodeReserve {

    public RemoteNodeReserve() {
        setId(UUID.randomUUID().toString());
        setCreateBy(GlobalInfo.getUserInfo());
        setCreateTime(new Date());
    }

    @Version
    private int version;

    @Id
    @Column(name = "id")
    @GeneratedValue(generator = "uuid")
    @GenericGenerator(name = "uuid", strategy = "uuid")
    private String id;

    // 预约人
    @Column
    private String employeeId;

    // 预约人编号
    @Column
    private String employeeCode;

    // 预约人姓名
    @Column
    private String employeeName;

    // 所属学员机站点
    @ManyToOne(fetch = FetchType.LAZY, cascade = CascadeType.DETACH) // 删除时撤销所有的外键关联
    @JoinColumn(name = "RemoteNode_id")
    private RemoteNode owner;

    // 预约开始时间
    @Column
    private Date reserveStartTime;

    // 预约结束时间
    @Column
    private Date reserveEndTime;

    // 创建人
    @Column
    private String createBy;

    // 创建时间
    @Column
    private Date createTime;

    @Override
    public int hashCode() {// 注意，这里重写与否决定于结果
        return id.hashCode();
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj)
            return true;
        if (obj == null)
            return false;

        RemoteNodeReserve other = (RemoteNodeReserve) obj;
        return (id.equals(other.getId()));
    }

    public int getVersion() {
        return version;
    }

    public void setVersion(int version) {
        this.version = version;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getEmployeeId() {
        return employeeId;
    }

    public void setEmployeeId(String employeeId) {
        this.employeeId = employeeId;
    }

    public String getEmployeeCode() {
        return employeeCode;
    }

    public void setEmployeeCode(String employeeCode) {
        this.employeeCode = employeeCode;
    }

    public String getEmployeeName() {
        return employeeName;
    }

    public void setEmployeeName(String employeeName) {
        this.employeeName = employeeName;
    }

    public RemoteNode getOwner() {
        return owner;
    }

    public void setOwner(RemoteNode owner) {
        this.owner = owner;
    }

    public Date getReserveStartTime() {
        return reserveStartTime;
    }

    public void setReserveStartTime(Date reserveStartTime) {
        this.reserveStartTime = reserveStartTime;
    }

    public Date getReserveEndTime() {
        return reserveEndTime;
    }

    public void setReserveEndTime(Date reserveEndTime) {
        this.reserveEndTime = reserveEndTime;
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

    public JSONObject getJSONData() {
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("id", this.getId());
        jsonObject.put("employeeId", this.getEmployeeId());
        jsonObject.put("employeeCode", StringUtils.isNotBlank(this.getEmployeeCode()) ? this.getEmployeeCode() : "");
        jsonObject.put("employeeName", StringUtils.isNotBlank(this.getEmployeeName()) ? this.getEmployeeName() : "");
        String strFormat = "yyyy-MM-dd HH:mm:ss";
        jsonObject.put("reserveStartTime", CommonHelper.formatData(this.getReserveStartTime(), strFormat));
        jsonObject.put("reserveEndTime", CommonHelper.formatData(this.getReserveEndTime(), strFormat));
        jsonObject.put("createBy", this.getCreateBy());
        jsonObject.put("createTime", CommonHelper.formatData(this.getCreateTime(), strFormat));

        return jsonObject;
    }
}
