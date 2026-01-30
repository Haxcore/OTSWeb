package com.supcon.organizeEntity;

import org.springframework.data.annotation.Id;
import org.springframework.data.elasticsearch.annotations.Document;
import org.springframework.data.elasticsearch.annotations.Field;
import org.springframework.data.elasticsearch.annotations.FieldType;

/**
 * ES索引——人员对象
 */
@Document(indexName = "employee_index")
public class ESEmployee {

    @Id
    @Field(type = FieldType.Keyword)
    private String id;

    // 编码
    @Field(searchAnalyzer = "ik_max_word")
    private String code;

    // 姓名
    @Field(searchAnalyzer = "ik_max_word")
    private String username;

    // 性别
    @Field
    private String sex;

    // 部门
    @Field
    private String department;

    // 职位
    @Field
    private String quarters;

    // 电话
    @Field
    private String phone;

    // 邮箱
    @Field
    private String email;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getSex() {
        return sex;
    }

    public void setSex(String sex) {
        this.sex = sex;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public String getQuarters() {
        return quarters;
    }

    public void setQuarters(String quarters) {
        this.quarters = quarters;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

}
