package com.supcon.trainWeb.Entity;

import org.springframework.data.annotation.Id;
import org.springframework.data.elasticsearch.annotations.Document;
import org.springframework.data.elasticsearch.annotations.Field;
import org.springframework.data.elasticsearch.annotations.FieldType;

import java.util.Date;

/**
 * ES索引——问卷对象
 */
@Document(indexName = "questionnaire_index")
public class ESQuestionnaire {

    @Id
    @Field(type = FieldType.Keyword)
    private String id;

    // 编码
    @Field(searchAnalyzer = "ik_max_word")
    private String code;

    // 名称
    @Field(searchAnalyzer = "ik_max_word")
    private String name;

    // 类别
    @Field
    private String type;

    // 创建人
    @Field
    private String createBy;

    // 创建时间
    @Field
    private Date createTime;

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

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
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
}
