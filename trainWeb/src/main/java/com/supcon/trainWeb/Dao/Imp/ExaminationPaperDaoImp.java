package com.supcon.trainWeb.Dao.Imp;

import org.springframework.stereotype.Repository;

import com.supcon.commonResource.Dao.Impl.BaseDaoImpl;
import com.supcon.trainWeb.Dao.ExaminationPaperDao;
import com.supcon.trainWeb.Entity.ExaminationPaper;

@Repository(value= "examinationHibernate")
public class ExaminationPaperDaoImp extends BaseDaoImpl<ExaminationPaper> implements ExaminationPaperDao{

}
