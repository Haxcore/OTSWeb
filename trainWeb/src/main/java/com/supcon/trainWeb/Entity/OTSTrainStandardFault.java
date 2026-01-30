package com.supcon.trainWeb.Entity;

import javax.persistence.Entity;
import javax.persistence.Inheritance;
import javax.persistence.InheritanceType;
import javax.persistence.Table;
import com.supcon.trainWeb.Entity.enumClass.OTSTrainBase_enum;

/**
 * 
 * @author chenzhuo
 *ots培训标准故障类
 */
@Entity 
@Table
@Inheritance(strategy = InheritanceType.JOINED)
public class OTSTrainStandardFault  extends OTSTrainBase  {
	
	@Override
	public OTSTrainBase_enum getTrainType() {
		return OTSTrainBase_enum.standard_fault;
	}
}
