package com.supcon.organizeEntity;

 
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;
import org.hibernate.annotations.GenericGenerator;

import com.supcon.commonResource.Entity.CommTree;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.Inheritance;
import javax.persistence.InheritanceType;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;
import java.util.Date;

/**
 * 人员获得的证书
 * @author chenzhuo
 * @date 2023年10月08日
 */
@Entity
@Table
@Inheritance(strategy = InheritanceType.JOINED)
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)  
public class EmployeeTrainingCert {

    @Id
    @Column(name = "id")
    @GeneratedValue(generator = "uuid")
    @GenericGenerator(name = "uuid", strategy = "uuid")
    private String id;

    // 培训内容id
    @Column
    private String basicId;

    // 关联的证书
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name="certID")
    private TrainingCert trainingCert;

    //证书拥有人
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name="employeeID")
    private Employee owner;

    //证书获得时间
    @Column
    private Date acquireTime;

    //证书编号id
    @Column
    private String certNumber;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

	public String getBasicId() {
		return basicId;
	}

	public void setBasicId(String basicId) {
		this.basicId = basicId;
	}

	public TrainingCert getTrainingCert() {
		return trainingCert;
	}

	public void setTrainingCert(TrainingCert trainingCert) {
		this.trainingCert = trainingCert;
	}

	public Employee getOwner() {
		return owner;
	}

	public void setOwner(Employee owner) {
		this.owner = owner;
	}

	public Date getAcquireTime() {
		return acquireTime;
	}

	public void setAcquireTime(Date acquireTime) {
		this.acquireTime = acquireTime;
	}

	public String getCertNumber() {
		return certNumber;
	}

	public void setCertNumber(String certNumber) {
		this.certNumber = certNumber;
	}
	
}
