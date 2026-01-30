package com.supcon.trainWeb.JobTaskReceiver;

import com.alibaba.fastjson.JSONObject;
import com.rabbitmq.client.Channel;
import com.supcon.commonResource.CommonHelper;
import com.supcon.commonResource.Dao.Impl.BaseDaoNoGenericsImp;
import com.supcon.commonResource.Entity.GlobleCodeMsg;
import com.supcon.commonResource.GlobalInfo;
import com.supcon.commonResource.util.RedisStringUtil;
import com.supcon.trainWeb.Entity.CompMember;
import com.supcon.trainWeb.Entity.CompProcess;
import com.supcon.trainWeb.Entity.Examination;
import com.supcon.trainWeb.Entity.ExaminationPaper;
import com.supcon.trainWeb.Entity.MemberBasic;
import com.supcon.trainWeb.Entity.Question;
import com.supcon.trainWeb.Entity.StudyGRTask;
import com.supcon.trainWeb.Entity.StudyGroupsRound;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.core.ExchangeTypes;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.Exchange;
import org.springframework.amqp.rabbit.annotation.Queue;
import org.springframework.amqp.rabbit.annotation.QueueBinding;
import org.springframework.amqp.rabbit.annotation.RabbitHandler;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@Component
public class CopyCompetitionMessageReceiver {
    private final Logger logger = LoggerFactory.getLogger(CopyCompetitionMessageReceiver.class);

    @Autowired
    private BaseDaoNoGenericsImp dao;
    @Autowired
    private RedisStringUtil redisStringUtil;

    /**
     * 复制竞赛
     * @param paramMap 参数
     * @param message 消息
     * @param channel 管道
     */
    @RabbitListener(
            bindings = @QueueBinding(
                    value = @Queue(name = "copyReceiver", durable = "true", autoDelete = "false"),
                    exchange = @Exchange(value = "copyCompetition", durable = "true", autoDelete = "false", type = ExchangeTypes.FANOUT)
            ),
            containerFactory = "moreConsumerSimpleRabbitListenerContainerFactory")
    @RabbitHandler
    public void copyCompProcess(org.springframework.messaging.Message<Map<String, Object>> paramMap, Message message, Channel channel) {
        JSONObject p = (JSONObject) paramMap.getPayload();
        try (Session session = dao.openSession()) {
            Transaction transaction = session.beginTransaction();
            channel.basicAck(message.getMessageProperties().getDeliveryTag(), false);

            JSONObject param = JSONObject.parseObject(this.redisStringUtil.get(p.getString("token")));
            GlobalInfo.updateThreadLocal(param);
            try {
                TimeUnit.MILLISECONDS.sleep(100);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
            CompProcess compProcess = dao.findById(session, p.getString("id"), CompProcess.class);
            CompProcess c_compProcess = dao.findById(session, p.getString("c_id"), CompProcess.class);
            c_compProcess.setSourceId(p.getString("id"));
            c_compProcess.setIsClose(false);
            c_compProcess.setPubState(false);
            // 复制题目
            Map<String, String> questionIdsMap = new HashMap<>();    // <原始题目id, 克隆题目id>
            for (Question question : compProcess.getQuestionList()) {
                Question copyQuestion = question.cloneQuestion(session, dao, true);
                questionIdsMap.put(question.getId(), copyQuestion.getId());
                dao.save(session, copyQuestion);
                c_compProcess.getQuestionList().add(copyQuestion);
            }
            // 复制竞赛试卷集合
            Map<String, String> paperIdMap = new HashMap<>();    // <id, cloneId>
            if (!compProcess.getExaminationPapers().isEmpty()) {
                for (ExaminationPaper paper : compProcess.getExaminationPapers()) {
                    // 复制试卷配置和试卷题目
                    ExaminationPaper c_paper = paper.getClone(session, dao);
                    c_paper.setCode(GlobleCodeMsg.getInstance().getMaxPaperCodeStr(dao, session));
                    c_paper.setCompProcess(c_compProcess);
                    c_compProcess.getExaminationPapers().add(c_paper);
                    for (Question question : paper.getQuestions()) {
                        Question c_paperQuestion;
                        try {
                            c_paperQuestion = question.cloneQuestion(session, dao, true);
                            c_paperQuestion.setCloneSourceId(questionIdsMap.get(question.getCloneSourceId()));
                            dao.save(session, c_paperQuestion);
                            c_paper.getQuestions().add(c_paperQuestion);
                        } catch (Exception e1) {
                            e1.printStackTrace();
                            logger.error(e1.getMessage());
                        }
                    }
                    paperIdMap.put(paper.getId(), c_paper.getId());
                }
            }
            // 复制成员
            if (p.getBoolean("copyMember")) {
                for (MemberBasic compMember : compProcess.getCompMemberList()) {
                    if (compMember == null) {
                        continue;
                    }
                    CompMember member = (CompMember) compMember.getCopy();
                    member.setOwner(c_compProcess);
                    member.setCreatetime(CommonHelper.getNew());
                    c_compProcess.getCompMemberList().add(member);
                    dao.save(session, member);
                }
            }
            // 复制培训环节
            for (StudyGroupsRound round : compProcess.getStudyGroupsRoundList()) {
                StudyGroupsRound c_round = round.clone(session, dao);
                dao.save(session, c_round);
                for (StudyGRTask task : round.getStudyGRTasksInOrder()) {
                    if (task == null) {
                        continue;
                    }
                    StudyGRTask c_task = task.clone(session, dao);
                    c_task.setStudyGroupsRound(c_round);
                    Examination c_examination = task.getExamination().copyForCompetition(session, dao, p.getBoolean("copyMember"), paperIdMap);
                    c_examination.setOwnerTrainClass(c_round);
                    c_examination.setPart(true);
                    c_examination.setStudyGRTask(c_task);
                    c_task.setExamination(c_examination);
                    dao.save(session, c_task);
                    c_round.getStudyGRTasks().add(c_task);
                }
                c_round.setStudyGroup(c_compProcess);
                c_compProcess.getStudyGroupsRoundList().add(c_round);
            }
            dao.update(session, c_compProcess);

            try {
                transaction.commit();
                redisStringUtil.delete("copyCompetition");
            } catch (Exception ep) {
                transaction.rollback();
                logger.error("copyCompetition：" + ep.getMessage());
            }
        } catch (Exception e) {
            logger.error("copyCompetition：" + e.getMessage());
        }
    }
}
