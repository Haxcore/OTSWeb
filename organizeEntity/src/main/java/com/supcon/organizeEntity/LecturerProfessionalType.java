package com.supcon.organizeEntity;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import org.hibernate.annotations.GenericGenerator;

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
import javax.persistence.Version;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * 讲师专业类型
 * @author lijiaxin
 * @date 2023年12月11日
 */
@Entity
@Table
public class LecturerProfessionalType {

    public static String RootId = "Root";
    
    public LecturerProfessionalType() {
        setId(UUID.randomUUID().toString());
        setCode("");
        setChildren(new ArrayList<>());
        setLecturerLevelSet(new HashSet<>());
    }

    @Id
    @Column
    @GeneratedValue(generator = "paymentableGenerator")
    @GenericGenerator(name = "paymentableGenerator", strategy = "assigned")
    private String id;

    @Column
    private String code;

    @Version
    private int version;

    @Column
    private String name;

    @Column
    private String desc;

    @OneToMany(fetch = FetchType.LAZY)
    @JoinColumn(name = "LecturerLevelSet")
    @OrderColumn(name = "LecturerLevelSetIndex")
    private Set<LecturerLevel> LecturerLevelSet;

    // 子节点
    @OneToMany(fetch = FetchType.LAZY)
    @JoinColumn(name = "children")
    @OrderColumn(name = "LecturerProfessionalTypeIndex")
    private List<LecturerProfessionalType> children;

    @ManyToOne(fetch = FetchType.LAZY, optional = true)
    @JoinColumn(name = "parent", nullable = true)
    private LecturerProfessionalType parent;

    @Column
    private Boolean isDel;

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

    public int getVersion() {
        return version;
    }

    public void setVersion(int version) {
        this.version = version;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDesc() {
        return desc;
    }

    public void setDesc(String desc) {
        this.desc = desc;
    }

    public Set<LecturerLevel> getLecturerLevelSet() {
        return LecturerLevelSet;
    }

    public void setLecturerLevelSet(Set<LecturerLevel> lecturerLevelSet) {
        LecturerLevelSet = lecturerLevelSet;
    }

    public List<LecturerProfessionalType> getChildren() {
        return children;
    }

    public void setChildren(List<LecturerProfessionalType> children) {
        this.children = children;
    }

    public LecturerProfessionalType getParent() {
        return parent;
    }

    public void setParent(LecturerProfessionalType parent) {
        this.parent = parent;
    }

    public Boolean getDel() {
        return isDel == null ? false : isDel;
    }

    public void setDel(Boolean del) {
        isDel = del;
    }

    public JSONObject getTree() {
        if (this.getDel()) {
            return null;
        }
        JSONObject root = new JSONObject();
        JSONObject metadata = new JSONObject();
        metadata.put("id", this.getId());

        JSONObject attr = new JSONObject();
        attr.put("id", this.getId());
        attr.put("code", this.getCode());

        root.put("metadata", metadata);
        root.put("attr", attr);

        JSONObject data = new JSONObject();
        data.put("title", this.getCode() + ":" + this.getName());
        root.put("data", data);

        JSONArray childArray = new JSONArray();
        List<LecturerProfessionalType> items = this.getChildren();
        if (!items.isEmpty()) {
            items = items.stream().sorted(Comparator.comparing(LecturerProfessionalType::getCode)).collect(Collectors.toList());
        }
        for (LecturerProfessionalType item : items) {
            childArray.add(item.getTree());
        }
        root.put("children", childArray);

        return root;
    }

    // 获取全部子节点
    public void getAllChildrenList(List<LecturerProfessionalType> list) {
        list.add(this);
        for (LecturerProfessionalType iter : getChildren()) {
            if (!iter.getDel()) {
                iter.getAllChildrenList(list);
            }
        }
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null) {
            return false;
        }
        LecturerProfessionalType other = (LecturerProfessionalType) obj;
        return (id.equals(other.getId()));
    }

}
