package com.supcon.trainWeb.Entity;

import org.springframework.data.annotation.Id;
import org.springframework.data.elasticsearch.annotations.Document;
import org.springframework.data.elasticsearch.annotations.Field;
import org.springframework.data.elasticsearch.annotations.FieldType;

import java.util.Date;

/**
 * ES索引——文档对象
 * @author lijiaxin
 * @date 2024年2月19日
 */
@Document(indexName = "file_index")
/**
 * indexName：索引名称,相当于数据库名称；
 * type：索引中的类型，相当于表名称；
 * shards：分片数
 * replicas：副本数
 */
public class ESDocument {

    /**
     * FieldType type() default FieldType.Auto; //自动检测属性的类型，可以根据实际情况自己设置
     * FieldIndex index() default true; //是否索引，默认是true
     * DateFormat format() default DateFormat.none; //时间类型的格式化
     * String pattern() default "";
     * boolean store() default false; //只存储在"_source"的Field域中，为true时会存储在一个跟_source平级的独立Field域中，同时也会存储在_source中，内容非常大时使用
     * String analyzer() default ""; //指定字段建立索引分词时指定的分词器，将文本字段分解为单词，并应用词干提取、小写转换等规则，这有助于建立倒排索引以支持全文搜索功能，比如对索引库中的中国人进行分词
     * String searchAnalyzer() default ""; //指定字段被搜索时使用的分词器，比如输入框中写中国人,然后服务器对输入框中的中国人进行分词
     * String[] ignoreFields() default {}; //如果某个字段需要被忽略
     * ik_smart：最小切分，ik_max_word：最细粒度分词，穷尽字典中的词库
     */

    @Id
    @Field(store = true, type = FieldType.Keyword)
    private String id;

    // 文件类型
    @Field(type = FieldType.Keyword)
    private String type;

    // 文件名
    @Field(store = true, searchAnalyzer = "ik_smart", type = FieldType.Text)
    private String title;

    // 文档内容
    @Field(store = true, searchAnalyzer = "ik_smart", type = FieldType.Text)
    private String content;

    // 上传人
    @Field
    private String createBy;

    // 文件上传时间
    @Field
    private Date createTime;

    // 预览地址
    @Field
    private String previewPath;

    // 所属知识库
    @Field
    private String owner;

    // 文件类型
    @Field
    private String resourceType;

    @Field
    private Double price;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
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

    public String getPreviewPath() {
        return previewPath;
    }

    public void setPreviewPath(String previewPath) {
        this.previewPath = previewPath;
    }

    public String getOwner() {
        return owner;
    }

    public void setOwner(String owner) {
        this.owner = owner;
    }

    public String getResourceType() {
        return resourceType;
    }

    public void setResourceType(String resourceType) {
        this.resourceType = resourceType;
    }

    public Double getPrice() {
        return price;
    }

    public void setPrice(Double price) {
        this.price = price;
    }

}
