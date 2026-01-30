package com.supcon.trainWeb.Dao.Imp;

import org.springframework.stereotype.Repository;

import com.supcon.commonResource.Dao.Impl.BaseDaoImpl;
import com.supcon.trainWeb.Dao.ExaminationMemberDao;
import com.supcon.trainWeb.Entity.ExaminationMember;
@Repository(value= "studentDaoHibernate")
public class ExaminationMemberDaoImp extends BaseDaoImpl<ExaminationMember> implements ExaminationMemberDao{

}
