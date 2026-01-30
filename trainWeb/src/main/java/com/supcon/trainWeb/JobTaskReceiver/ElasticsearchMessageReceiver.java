package com.supcon.trainWeb.JobTaskReceiver;

import com.alibaba.fastjson.JSON;
import com.rabbitmq.client.Channel;
import com.supcon.commonResource.Dao.Impl.BaseDaoNoGenericsImp;
import com.supcon.commonResource.Entity.SystemSetting;
import com.supcon.commonResource.LangHelper;
import com.supcon.organizeEntity.ESEmployee;
import com.supcon.organizeEntity.Employee;
import com.supcon.trainWeb.Entity.Course;
import com.supcon.trainWeb.Entity.ESCourse;
import com.supcon.trainWeb.Entity.ESDocument;
import com.supcon.trainWeb.Entity.ESExamination;
import com.supcon.trainWeb.Entity.ESQuestionnaire;
import com.supcon.trainWeb.Entity.ESTrainClass;
import com.supcon.trainWeb.Entity.Examination;
import com.supcon.trainWeb.Entity.Questionnaire;
import com.supcon.trainWeb.Entity.ResourceItem;
import com.supcon.trainWeb.Entity.TrainClass;
import org.elasticsearch.action.bulk.BulkRequest;
import org.elasticsearch.action.bulk.BulkResponse;
import org.elasticsearch.action.index.IndexRequest;
import org.elasticsearch.action.search.SearchRequest;
import org.elasticsearch.action.search.SearchResponse;
import org.elasticsearch.client.Response;
import org.elasticsearch.client.RestClient;
import org.elasticsearch.client.RestHighLevelClient;
import org.elasticsearch.common.xcontent.XContentType;
import org.elasticsearch.index.query.QueryBuilder;
import org.elasticsearch.index.query.QueryBuilders;
import org.elasticsearch.search.builder.SearchSourceBuilder;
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

import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * Elasticsearch消息服务
 */
@Component
public class ElasticsearchMessageReceiver {
    private final Logger logger = LoggerFactory.getLogger(ElasticsearchMessageReceiver.class);

    @Autowired
    private BaseDaoNoGenericsImp dao;

    @Autowired
    private RestHighLevelClient restHighLevelClient;

    @Autowired
    private RestClient restClient;

    /**
     * Elasticsearch同步数据
     * @param paramMap
     * @param message
     * @param channel
     * @throws Exception
     */
    @RabbitListener(containerFactory = "moreConsumerSimpleRabbitListenerContainerFactory",
            bindings = @QueueBinding(
                    value = @Queue(name = "synElasticsearchDataExchange", durable = "true", autoDelete = "false"),
                    exchange = @Exchange(value = "synElasticsearchDataExchange", durable = "true", autoDelete = "false", type = ExchangeTypes.FANOUT)
            )
    )
    @RabbitHandler
    public void elasticsearchProcessTask(org.springframework.messaging.Message<Map<String, Object>> paramMap, Message message, Channel channel) throws Exception {
//        GetRequest getRequest = new GetRequest("course_index");
//        boolean exists = restHighLevelClient.exists(getRequest);

        try (Session session = dao.openSession()) {
            Transaction transaction = session.beginTransaction();
            // 请求是否成功
            boolean flag = true;

            Response courseResponse = restClient.performRequest("HEAD", "/course_index");
            int courseStatusCode = courseResponse.getStatusLine().getStatusCode();
            BulkRequest courseBulkRequest = new BulkRequest();
            List<Course> courseList = dao.findByHQL(session, "from Course as E where E.isPart = 0 and (E.isTemplate is null or E.isTemplate = 0)", Course.class);
            for (Course course : courseList) {
                if (courseStatusCode != 200) {
                    // 索引不存在直接存
                    addESCourse(course, courseBulkRequest);
                } else {
                    SearchRequest searchRequest = new SearchRequest("course_index");
                    SearchSourceBuilder sourceBuilder = new SearchSourceBuilder();
                    QueryBuilder queryBuilder = QueryBuilders.termQuery("id.keyword", course.getId());
                    sourceBuilder.query(queryBuilder);
                    searchRequest.source(sourceBuilder);
                    SearchResponse searchResponse = restHighLevelClient.search(searchRequest);
                    if (searchResponse.getHits().getHits().length > 0) {
                        continue;
                    } else {
                        addESCourse(course, courseBulkRequest);
                    }
                }
            }
            if (courseBulkRequest.numberOfActions() > 0) {
                BulkResponse courseBulkResponse = restHighLevelClient.bulk(courseBulkRequest);
                if (courseBulkResponse.hasFailures()) {
                    flag = false;
//                return;
                } else {
                    logger.info("bulkResponse for course = " + courseBulkResponse);
                }
            }

            Response examinationResponse = restClient.performRequest("HEAD", "/examination_index");
            int examinationStatusCode = examinationResponse.getStatusLine().getStatusCode();
            BulkRequest examinationBulkRequest = new BulkRequest();
            List<Examination> examinationList = dao.findByHQL(
                    session, "from Examination as E where E.isPart = 0 and E.parent is null and (E.isEasyTrainBasic is null or E.isEasyTrainBasic = 1)", Examination.class);
            for (Examination examination : examinationList) {
                if (examinationStatusCode != 200) {
                    addESExamination(examination, examinationBulkRequest);
                } else {
                    SearchRequest searchRequest = new SearchRequest("examination_index");
                    SearchSourceBuilder sourceBuilder = new SearchSourceBuilder();
                    QueryBuilder queryBuilder = QueryBuilders.termQuery("id.keyword", examination.getId());
                    sourceBuilder.query(queryBuilder);
                    searchRequest.source(sourceBuilder);
                    SearchResponse searchResponse = restHighLevelClient.search(searchRequest);
                    if (searchResponse.getHits().getHits().length > 0) {
                        continue;
                    } else {
                        addESExamination(examination, courseBulkRequest);
                    }
                }
            }
            if (examinationBulkRequest.numberOfActions() > 0) {
                BulkResponse examinationBulkResponse = restHighLevelClient.bulk(examinationBulkRequest);
                if (examinationBulkResponse.hasFailures()) {
                    flag = false;
                } else {
                    logger.info("bulkResponse for examination = " + examinationBulkResponse);
                }
            }

            Response trainClassResponse = restClient.performRequest("HEAD", "/trainclass_index");
            int trainClassStatusCode = trainClassResponse.getStatusLine().getStatusCode();
            BulkRequest trainClassBulkRequest = new BulkRequest();
            List<TrainClass> trainClassList = dao.findByHQL(session, "from TrainClass as E where E.ispart is null or E.ispart = 0", TrainClass.class);
            for (TrainClass trainClass : trainClassList) {
                if (trainClassStatusCode != 200) {
                    addESTrainClass(trainClass, trainClassBulkRequest);
                } else {
                    SearchRequest searchRequest = new SearchRequest("trainclass_index");
                    SearchSourceBuilder sourceBuilder = new SearchSourceBuilder();
                    QueryBuilder queryBuilder = QueryBuilders.termQuery("id.keyword", trainClass.getId());
                    sourceBuilder.query(queryBuilder);
                    searchRequest.source(sourceBuilder);
                    SearchResponse searchResponse = restHighLevelClient.search(searchRequest);
                    if (searchResponse.getHits().getHits().length > 0) {
                        continue;
                    } else {
                        addESTrainClass(trainClass, trainClassBulkRequest);
                    }
                }
            }
            if (trainClassBulkRequest.numberOfActions() > 0) {
                BulkResponse trainClassBulkResponse = restHighLevelClient.bulk(trainClassBulkRequest);
                if (trainClassBulkResponse.hasFailures()) {
                    flag = false;
                } else {
                    logger.info("bulkResponse for trainClass = " + trainClassBulkResponse);
                }
            }

            Response questionnaireResponse = restClient.performRequest("HEAD", "/questionnaire_index");
            int questionnaireStatusCode = questionnaireResponse.getStatusLine().getStatusCode();
            BulkRequest questionnaireBulkRequest = new BulkRequest();
            List<Questionnaire> questionnaireList = dao.findByHQL(session, "from Questionnaire as E where E.isPart = 0", Questionnaire.class);
            for (Questionnaire questionnaire : questionnaireList) {
                if (questionnaireStatusCode != 200) {
                    addESQuestionnaire(questionnaire, questionnaireBulkRequest);
                } else {
                    SearchRequest searchRequest = new SearchRequest("questionnaire_index");
                    SearchSourceBuilder sourceBuilder = new SearchSourceBuilder();
                    QueryBuilder queryBuilder = QueryBuilders.termQuery("id.keyword", questionnaire.getId());
                    sourceBuilder.query(queryBuilder);
                    searchRequest.source(sourceBuilder);
                    SearchResponse searchResponse = restHighLevelClient.search(searchRequest);
                    if (searchResponse.getHits().getHits().length > 0) {
                        continue;
                    } else {
                        addESQuestionnaire(questionnaire, questionnaireBulkRequest);
                    }
                }
            }
            if (questionnaireBulkRequest.numberOfActions() > 0) {
                BulkResponse questionnaireBulkResponse = restHighLevelClient.bulk(questionnaireBulkRequest);
                if (questionnaireBulkResponse.hasFailures()) {
                    flag = false;
                } else {
                    logger.info("bulkResponse for questionnaire = " + questionnaireBulkResponse);
                }
            }

            Response employeeResponse = restClient.performRequest("HEAD", "/employee_index");
            int employeeStatusCode = employeeResponse.getStatusLine().getStatusCode();
            BulkRequest employeeBulkRequest = new BulkRequest();
            List<Employee> employeeList = dao.findByHQL(session, "from Employee as E where (E.deleted is null or E.deleted = 0) and E.class = Employee", Employee.class);
            for (Employee employee : employeeList) {
                if (employeeStatusCode != 200) {
                    addESEmployee(employee, employeeBulkRequest);
                } else {
                    SearchRequest searchRequest = new SearchRequest("employee_index");
                    SearchSourceBuilder sourceBuilder = new SearchSourceBuilder();
                    QueryBuilder queryBuilder = QueryBuilders.termQuery("id.keyword", employee.getId());
                    sourceBuilder.query(queryBuilder);
                    searchRequest.source(sourceBuilder);
                    SearchResponse searchResponse = restHighLevelClient.search(searchRequest);
                    if (searchResponse.getHits().getHits().length > 0) {
                        continue;
                    } else {
                        addESEmployee(employee, employeeBulkRequest);
                    }
                }
            }
            if (employeeBulkRequest.numberOfActions() > 0) {
                BulkResponse employeeBulkResponse = restHighLevelClient.bulk(employeeBulkRequest);
                if (employeeBulkResponse.hasFailures()) {
                    flag = false;
                } else {
                    logger.info("bulkResponse for employee = " + employeeBulkResponse);
                }
            }

            Response fileResponse = restClient.performRequest("HEAD", "/file_index");
            int fileStatusCode = fileResponse.getStatusLine().getStatusCode();
            BulkRequest fileBulkRequest = new BulkRequest();
            List<ResourceItem> resourceItemList = dao.findByHQL(session, "from ResourceItem as E where E.isDel is null or E.isDel = 0", ResourceItem.class);
            for (ResourceItem resourceItem : resourceItemList) {
                if (fileStatusCode != 200) {
                    addESDocument(resourceItem, fileBulkRequest);
                } else {
                    SearchRequest searchRequest = new SearchRequest("file_index");
                    SearchSourceBuilder sourceBuilder = new SearchSourceBuilder();
                    QueryBuilder queryBuilder = QueryBuilders.termQuery("id.keyword", resourceItem.getId());
                    sourceBuilder.query(queryBuilder);
                    searchRequest.source(sourceBuilder);
                    SearchResponse searchResponse = restHighLevelClient.search(searchRequest);
                    if (searchResponse.getHits().getHits().length > 0) {
                        continue;
                    } else {
                        addESDocument(resourceItem, fileBulkRequest);
                    }
                }
            }
            if (fileBulkRequest.numberOfActions() > 0) {
                BulkResponse fileBulkResponse = restHighLevelClient.bulk(fileBulkRequest);
                if (fileBulkResponse.hasFailures()) {
                    flag = false;
                } else {
                    logger.info("bulkResponse for file = " + fileBulkResponse);
                }
            }

            if (flag) {
                SystemSetting systemSetting = dao.findById(session, "OTSWebSystemSetting", SystemSetting.class);
                systemSetting.setElasticsearchInit(true);
                dao.update(session, systemSetting);
            }

            try {
                // 确认接收并处理消息
                channel.basicAck(message.getMessageProperties().getDeliveryTag(), false);
                transaction.commit();
            } catch (Exception e) {
                transaction.rollback();
                channel.basicNack(message.getMessageProperties().getDeliveryTag(), false, true);
                logger.error("ElasticsearchMessageReceiver : " + e.getMessage());
            }
        } catch (Exception e) {
            e.printStackTrace();
            //发生异常，停止消息
            channel.basicNack(message.getMessageProperties().getDeliveryTag(), false, false);
            logger.error("ElasticsearchMessageReceiver : " + e.getMessage());
        }
    }

    /**
     * 添加课程ES对象
     * @param course
     * @param bulkRequest
     */
    public void addESCourse(Course course, BulkRequest bulkRequest) {
        ESCourse esCourse = new ESCourse();
        esCourse.setId(course.getId());
        esCourse.setCode(course.getCode() != null ? course.getCode() : "");
        esCourse.setName(course.getName() != null ? course.getName() : "");
        esCourse.setType(course.getType() != null ? course.getType().getName() : "");
        esCourse.setCreateBy(course.getCreater() != null ? (course.getCreater().getName() != null ? course.getCreater().getName() : "") : "");
        esCourse.setCreateTime(course.getCreateTime());
        IndexRequest indexRequest = new IndexRequest("course_index", "_doc");
        indexRequest.source(JSON.toJSONString(esCourse), XContentType.JSON);
        bulkRequest.add(indexRequest);
    }

    /**
     * 添加考试ES对象
     * @param examination
     * @param bulkRequest
     */
    public void addESExamination(Examination examination, BulkRequest bulkRequest) {
        ESExamination esExamination = new ESExamination();
        esExamination.setId(examination.getId());
        esExamination.setCode(examination.getCode() != null ? examination.getCode() : "");
        esExamination.setName(examination.getName() != null ? examination.getName() : "");
        esExamination.setType(examination.getType() != null ? examination.getType().getName() : "");
        esExamination.setCreateBy(examination.getCreater() != null ? (examination.getCreater().getName() != null ? examination.getCreater().getName() : "") : "");
        esExamination.setCreateTime(examination.getCreateDate());
        IndexRequest indexRequest = new IndexRequest("examination_index", "_doc");
        indexRequest.source(JSON.toJSONString(esExamination), XContentType.JSON);
        bulkRequest.add(indexRequest);
    }

    /**
     * 添加班级ES对象
     * @param trainClass
     * @param bulkRequest
     */
    public void addESTrainClass(TrainClass trainClass, BulkRequest bulkRequest) {
        ESTrainClass esTrainClass = new ESTrainClass();
        esTrainClass.setId(trainClass.getId());
        esTrainClass.setCode(trainClass.getCode() != null ? trainClass.getCode() : "");
        esTrainClass.setName(trainClass.getName() != null ? trainClass.getName() : "");
        esTrainClass.setType(trainClass.getType() != null ? trainClass.getType().getName() : "");
        esTrainClass.setCreateBy(trainClass.getEmployee() != null ? (trainClass.getEmployee().getName() != null ? trainClass.getEmployee().getName() : "") : "");
        esTrainClass.setCreateTime(trainClass.getCreatertime());
        IndexRequest indexRequest = new IndexRequest("trainclass_index", "_doc");
        indexRequest.source(JSON.toJSONString(esTrainClass), XContentType.JSON);
        bulkRequest.add(indexRequest);
    }

    /**
     * 添加问卷ES对象
     * @param questionnaire
     * @param bulkRequest
     */
    public void addESQuestionnaire(Questionnaire questionnaire, BulkRequest bulkRequest) {
        ESQuestionnaire esQuestionnaire = new ESQuestionnaire();
        esQuestionnaire.setId(questionnaire.getId());
        esQuestionnaire.setCode(questionnaire.getCode() != null ? questionnaire.getCode() : "");
        esQuestionnaire.setName(questionnaire.getName() != null ? questionnaire.getName() : "");
        esQuestionnaire.setType(questionnaire.getType() != null ? questionnaire.getType().getName() : "");
        esQuestionnaire.setCreateBy(questionnaire.getEmployee() != null ? (questionnaire.getEmployee().getName() != null ? questionnaire.getEmployee().getName() : "") : "");
        esQuestionnaire.setCreateTime(questionnaire.getCreateTime());
        IndexRequest indexRequest = new IndexRequest("questionnaire_index", "_doc");
        indexRequest.source(JSON.toJSONString(esQuestionnaire), XContentType.JSON);
        bulkRequest.add(indexRequest);
    }

    /**
     * 添加人员ES对象
     * @param employee
     * @param bulkRequest
     */
    public void addESEmployee(Employee employee, BulkRequest bulkRequest) {
        ESEmployee esEmployee = new ESEmployee();
        esEmployee.setId(employee.getId());
        esEmployee.setCode(employee.getCode() != null ? employee.getCode() : "");
        esEmployee.setUsername(employee.getName() != null ? employee.getName() : "");
        esEmployee.setSex(employee.getnSex().getValue() == 1 ? LangHelper.getMessage("1000_man") : LangHelper.getMessage("1000_woman"));
        esEmployee.setDepartment(employee.getDepartment() != null ? employee.getDepartment().getName() : "");
        esEmployee.setQuarters(employee.getQuarters() != null ? employee.getQuarters().getName() : "");
        esEmployee.setPhone(employee.getPhone() != null ? employee.getPhone() : "");
        esEmployee.setEmail(employee.getEmail() != null ? employee.getEmail() : "");
        IndexRequest indexRequest = new IndexRequest("employee_index", "_doc");
        indexRequest.source(JSON.toJSONString(esEmployee), XContentType.JSON);
        bulkRequest.add(indexRequest);
    }

    /**
     * 添加文件ES对象
     * @param resourceItem
     * @param bulkRequest
     */
    public void addESDocument(ResourceItem resourceItem, BulkRequest bulkRequest) {
        ESDocument esDocument = new ESDocument();
        esDocument.setId(resourceItem.getId());
        esDocument.setType(resourceItem.getFileName() != null ? resourceItem.getFileName().substring(resourceItem.getFileName().lastIndexOf(".")) : "");
        esDocument.setTitle(resourceItem.getName() != null ? resourceItem.getName() : "");
        esDocument.setContent("");
        esDocument.setCreateBy(resourceItem.getEmployee() != null ? (resourceItem.getEmployee().getName() != null ? resourceItem.getEmployee().getName() : "") : "");
        esDocument.setCreateTime(new Date());
        esDocument.setPreviewPath(resourceItem.getPerViewfilePath());
        esDocument.setOwner(resourceItem.getResourceNodeText());
        esDocument.setResourceType(resourceItem.getResourceType());
        IndexRequest indexRequest = new IndexRequest("file_index", "_doc");
        indexRequest.source(JSON.toJSONString(esDocument), XContentType.JSON);
        bulkRequest.add(indexRequest);
    }

}
