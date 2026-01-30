package com.supcon.organizeEntity;

import org.hibernate.annotations.GenericGenerator;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;
import javax.persistence.Version;
import java.util.UUID;

/**
 * 讲师级别
 * @author lijiaxin
 * @date 2023年12月11日
 */
@Entity
@Table
public class LecturerLevel {

    public LecturerLevel() {
        setId(UUID.randomUUID().toString());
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

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ownerType")
    private LecturerProfessionalType ownerType;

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

    public LecturerProfessionalType getOwnerType() {
        return ownerType;
    }

    public void setOwnerType(LecturerProfessionalType ownerType) {
        this.ownerType = ownerType;
    }

    public Boolean getDel() {
        return isDel == null ? false : isDel;
    }

    public void setDel(Boolean del) {
        isDel = del;
    }

    @Override
    public int hashCode() {
        return getId().hashCode();
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj)
            return true;
        if (obj == null)
            return false;

        LecturerLevel other = (LecturerLevel) obj;
        return (getId().equals(other.getId()));
    }

}
