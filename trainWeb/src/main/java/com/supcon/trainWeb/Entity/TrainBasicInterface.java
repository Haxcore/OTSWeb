package com.supcon.trainWeb.Entity;

import java.util.HashSet;
import java.util.Set;

import com.supcon.Mediator.IMediator;
import com.supcon.commonResource.Dao.Impl.BaseDaoNoGenericsImp;
import com.supcon.commonResource.util.RedisStringUtil;
import com.supcon.organizeEntity.Employee;

public interface TrainBasicInterface {
	public enum Train_type {
		exam,
		course,
		naire,
		trainClass,
		trainSystem,
		studyGroup,
		non
	}
	public default void adandonRecord(RedisStringUtil redisStringUtil, Employee employee) {
		
	}
	public default Train_type getRealType() {
		
		return Train_type.non;
	};
	public default String checkTask(BaseDaoNoGenericsImp dao, IMediator iMediator) {
		
		return null; 
	}
	public default void autoNormalization() {
		
		
	}
	default float getTotalHourTime() {
		return 0f;
	}
	default String getLectureString() {
		return "";
	}
	default Employee getCreater() {
		return null;
	}
	public default boolean checkScorePubStrategy() {
		
		return true;
	}
	public default Set<ExaminationReport> getReport() {
        
        return new HashSet<>();
    }
}
