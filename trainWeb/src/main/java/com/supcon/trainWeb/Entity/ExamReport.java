package com.supcon.trainWeb.Entity;

import java.util.List;

import org.hibernate.Session;
import org.hibernate.Transaction;

import com.alibaba.fastjson.JSONObject;
import com.supcon.commonResource.Dao.Impl.BaseDaoNoGenericsImp;

public class ExamReport extends EventListenBase {
	public ExamReport(BaseDaoNoGenericsImp dao) {
		super(dao);

	}

	@Override
	public void run(WebReportEvent e, JSONObject p) {
		// TODO Auto-generated method stub

		if (e == WebReportEvent.INIT) {

			reinit();
		} else if (e == WebReportEvent.UPDATREPORT) {
			try (Session session = dao.openSession()) {
				Transaction transaction = session.beginTransaction();
				try {
					Examination iter = dao.findById(session, p.getString("id"), Examination.class);

					if (iter == null) {
						return;
					}
					if(iter.getIsClose())
					{
						return;
					}
					if (iter.getExamReportItem() == null) {
						ExamReportItem item = new ExamReportItem();
						iter.setExamReportItem(item);
						item.setExamination(iter);

					}
					session.saveOrUpdate(iter.getExamReportItem());
					iter.getExamReportItem().update(session, dao);
				} catch (Exception ep) {

					//ep.printStackTrace();
					return;

				}

				try {
					transaction.commit();
				} catch (Exception ep) {
					transaction.rollback();

				}
			}
		}
	}

	private void reinit() {

		try (Session session = dao.openSession()) {
			Transaction transaction = session.beginTransaction();

			List<Examination> oList = dao.findByHQL(session, "from Examination as E ", Examination.class);

			for (int i = 0; i < oList.size(); i++) {
				Examination iter = oList.get(i);
				if (iter.getExamReportItem() != null) {
					session.delete(iter.getExamReportItem());
				}
				iter.setExamReportItem(null);
				ExamReportItem item = new ExamReportItem();
				iter.setExamReportItem(item);
				item.setExamination(iter);
				session.saveOrUpdate(item);
				session.save(iter);
				item.update(session, dao);
			}

			try {
				transaction.commit();
			} catch (Exception ep) {
				transaction.rollback();

			}
		}

	}

}
