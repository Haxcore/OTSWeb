package com.supcon.organizeEntity;

import com.alibaba.fastjson.JSONObject;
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
 * 云培训浏览记录
 * @author lijiaxin
 * @date 2024年7月24日
 */
@Entity
@Table
public class RemoteRecord {

    @Id
    @Column
    @GeneratedValue(generator = "uuid")
    @GenericGenerator(name = "uuid", strategy = "uuid")
    private String id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn
    private Employee employee;

    @Column
    private String remoteNode;

    @Column
    private Date startTime;

    @Column
    private Date endTime;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public Employee getEmployee() {
        return employee;
    }

    public void setEmployee(Employee employee) {
        this.employee = employee;
    }

    public String getRemoteNode() {
        return remoteNode;
    }

    public void setRemoteNode(String remoteNode) {
        this.remoteNode = remoteNode;
    }

    public Date getStartTime() {
        return startTime;
    }

    public void setStartTime(Date startTime) {
        this.startTime = startTime;
    }

    public Date getEndTime() {
        return endTime;
    }

    public void setEndTime(Date endTime) {
        this.endTime = endTime;
    }

    public JSONObject getJSONData() {
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("id", this.getId());
        jsonObject.put("name", this.getEmployee().getName());
        jsonObject.put("code", this.getRemoteNode() != null ? this.getRemoteNode() : "");
        jsonObject.put("startTime", this.getStartTime() != null ? this.getStartTime() : "");
        jsonObject.put("endTime", this.getEndTime() != null ? this.getEndTime() : "");

        return jsonObject;
    }
}
