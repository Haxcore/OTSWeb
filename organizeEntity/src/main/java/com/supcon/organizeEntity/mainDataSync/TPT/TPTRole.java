package com.supcon.organizeEntity.mainDataSync.TPT;

import com.supcon.organizeEntity.Employee;
import com.supcon.organizeEntity.mainDataSync.MainDataRoleInterface;

import java.io.Serializable;

public class TPTRole implements Serializable , MainDataRoleInterface {

    private static final long serialVersionUID = 1L;

    private String id;

    private String name;

    private String code;

    private String description;

    private Integer status;

    private Integer sort;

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

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public Integer getSort() {
        return sort;
    }

    public void setSort(Integer sort) {
        this.sort = sort;
    }

    public void setCode(String code) {
        this.code = code;
    }
    @Override
    public String getCode() {
        return code;
    }
}