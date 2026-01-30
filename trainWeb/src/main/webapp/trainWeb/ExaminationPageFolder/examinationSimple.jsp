<%@ page language="java" contentType="text/html; charset=utf-8" pageEncoding="utf-8" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<!DOCTYPE html>
<html>
<head>
	<meta charset="utf-8">
    <title>Insert title here</title>
    
    <script type="text/javascript" src="/mainFrame/commonResource/js/shepherd/js/shepherd.js"></script>
    <link rel="stylesheet" href="/mainFrame/commonResource/js/shepherd/css/shepherd.css">
	<%@ include file="../../commonResource/jsp/head.jsp" %>
	<link rel="stylesheet" href="/mainFrame/trainWeb/css/eui.css" type="text/css" />
	<link rel="stylesheet" href="./index.css" type="text/css" />
	<script type="text/javascript" src="/mainFrame/trainWeb/css/eui.js"></script>
    <script type="text/javascript" src="/mainFrame/commonResource/js/element-ui/locale/en.js"></script>
</head>

<body class="examinationSimpleBodyDom">
<form id="examinationSimpleFormDom">
	<div id="examinationSimplePageDom">
        <div class="vertical-steps">
            <div class="step" :class="{active:currentStep > step.key}" v-for="(step,index) in stepList" :key="step.key" @click="toNext(index,'left')">
                <div class="step-circle"><i :class="step.icon"></i> </div>
                <div class="step-title">{{step.name}}</div>
            </div>
        </div>

        <div class="exam_gap"></div>
        
        <div class="main_container">
            
            <!-- 创建考试 -->
            <div class="step_context" v-if="currentStep == 0">
                <el-form :model="basicForm" label-width="200px" ref="basicForm" :rules="basicRules">
                    <el-form-item label="<spring:message code='auto_1808'/>：" prop="name">
                        <el-input v-model="basicForm.name" ></el-input>
                    </el-form-item>
                    <el-form-item label="<spring:message code='4000_02'/>：" prop="typeName">
                        <div @click="opentypeTreeDialog(3)" >
                            <el-input readonly v-model="basicForm.typeName">
                                <template #append>
                                    <el-button @click.stop="clearReview('1')"><spring:message code='0000_clear'/></el-button>
                                </template>
                            </el-input>
                        </div>
                    </el-form-item>
                    <el-form-item label="<spring:message code='auto_2308'/>：" prop="examinationTime">
                        <div style="display: flex;align-items: center;">
                            <el-input v-model="basicForm.examinationTime" style="flex: 1;" type="number" min="0" @keydown.native="checkIntegerInput($event)"></el-input>
                            <span style="padding-left: 10px;"><spring:message code='auto_1792'/></span>
                        </div>
                        <div style="font-size: 12px;color: #909399;">(<spring:message code='x_0459'/>)</div>
                    </el-form-item>
                    <el-form-item label="<spring:message code='auto_2046'/>：" prop="passmark" >
                        <div style="display: flex;align-items: center;">
                            <el-input v-model="basicForm.passmark" style="flex: 1;" type="number" min="0" max="100" @keydown.native="checkIntegerInput($event)"></el-input>
                            <span style="padding-left: 10px;">%</span>
                        </div>
                        <div style="font-size: 12px;color: #909399;">(<spring:message code='x_0460'/>)</div>
                    </el-form-item>
                    <el-form-item label="<spring:message code='x_0461'/>：">
                        <el-input v-model="basicForm.profile" 
                            type="textarea"
                            maxlength="50"
                            show-word-limit
                            rows="1"
                        ></el-input>
                    </el-form-item>
                    
                    <el-form-item label="<spring:message code='auto_2029'/>：">
                        <el-upload
                            class="exam_avatar_uploader"
                            action="dummy" 
                            :show-file-list="false"
                            :before-upload="beforeAvatarUpload">
                            <img v-if="imgUrl" :src="imgUrl" class="avatar">
                            <i v-else class="el-icon-plus exam_avatar_uploader-icon"></i>
                        </el-upload>
                    </el-form-item>
                    
                    <el-form-item label="<spring:message code='x_0462'/>：">
                        <el-button size="mini" @click="handleStudentMgr"><spring:message code='auto_2327'/></el-button>
                    </el-form-item>
                    <el-form-item label="<spring:message code='auto_1663'/>：">
                        <el-switch 
                            v-model="basicForm.isOpen"  
                            :active-value="1"
                            :inactive-value="0"
                        ></el-switch>
                    </el-form-item>
                    <el-form-item label="<spring:message code='auto_2030'/>">
                        <el-checkbox :label="true" v-model="basicForm.fixEmployee"><spring:message code='auto_1710'/></el-checkbox>
                        <el-checkbox :label="true" v-model="basicForm.fixEmpAdmin"><spring:message code='auto_1703'/></el-checkbox>
                        <el-checkbox :label="true" v-model="basicForm.fixAdmin"><spring:message code='auto_1709'/></el-checkbox>
                    </el-form-item>
                    
                    
                    <el-form-item >
                        <el-button @click="toNext('0','next')" size="small" plain><spring:message code='auto_2180'/></el-button>
                    </el-form-item>
                </el-form>
            </div>
            
            <!-- 试题设置 -->
            <div class="step_context" v-if="currentStep == 1" style="width: 100%;margin: 0;">
                <el-form :model="paperForm" ref="paperForm" label-width="120px" :rules="paperRules">
                    <el-form-item label="<spring:message code='x_0463'/>：" prop="ptype">
                        <el-radio-group v-model="paperForm.ptype" @change="changePaperType">
                            <el-radio label="0"><spring:message code='4000_37'/></el-radio>
                            <el-radio label="1"><spring:message code='4000_36'/></el-radio>
                            <el-radio label="2"><spring:message code='x_0464'/></el-radio>
                        </el-radio-group>
                    </el-form-item>
                    <el-form-item label="<spring:message code='4000_02'/>：" prop="questionTypeNames" v-if="paperForm.ptype != 2 ">
                        <div @click="opentypeTreeDialog(800)">
                            <el-input readonly v-model="paperForm.questionTypeNames" style="width: 50%;">
                                <template #append>
                                    <el-button @click.stop="clearReview('2')"><spring:message code='0000_clear'/></el-button>
                                </template>
                            </el-input>
                        </div>
                    </el-form-item>
                    <el-form-item label="<spring:message code='auto_1769'/>：" prop="questionTypeIds" v-if="paperForm.ptype == 2 ">
                        <div @click="openTemplateTestPaper">
                            <el-input readonly v-model="paperForm.questionTypeNames" style="width: 50%;">
                                <template #append>
                                    <el-button @click.stop="clearReview('2')"><spring:message code='0000_clear'/></el-button>
                                </template>
                            </el-input>
                        </div>
                    </el-form-item>
                    <div style="margin: 24px 0;">
                        <el-alert  
                            v-if="paperForm.ptype == 0"
                            :title="languageConfig.titleTips2"
                            type="warning"
                            :closable="false"
                        ></el-alert>
                        <el-alert  
                            v-else
                            :title="languageConfig.titleTips1"
                            type="warning"
                            :closable="false"
                        ></el-alert>
                    </div>
                    
                    <el-form-item v-for="(item,index) in topicList" :key="index">
                        <div class="topicRow">
                            <div> {{DynamicName(item.title)}} </div>

                            <div class="topic_num"><spring:message code='auto_2185'/></div>
                            <el-input v-model="item.setNumber" type="number" min="0" @change="changeNumFun($event,index)" :disabled="item.total>0?false:true" @keydown.native="checkIntegerInput($event)"></el-input>
                            <div style="width: 50px;">/{{item.total}}</div>

                            <div class="topic_score" v-if="index !=3 && index !=4"><spring:message code='auto_2264'/></div>
                            <el-input v-if="index !=3 && index !=4" v-model="item.score" type="number" min="0" :disabled="item.total>0?false:true"></el-input>

                            <div style="display: flex;" v-if="paperForm.ptype != 0 && index !=3 && index !=4">
                                <div class="topic_cover" ><spring:message code='x_0447'/>：</div>
                                <el-checkbox v-model="item.override" :disabled="item.total>0?false:true"></el-checkbox>
                            </div>
                            <div class="topic_tag" :class="{special_tag : index !=3 || index !=4}" 
                                @click="openTagSelect(item,index)" 
                                v-if="showTag(item)">
                                <spring:message code='auto_2265'/>
                            </div>
                            <div style="margin-left:25px;display: flex;align-items: center;max-width: 50%;overflow: hidden;">
                                <span v-for="tag in item.tag.tags" v-if="tag.value" style="padding-right: 15px;display: flex;align-items: center;">
                                    <span class="tagName">{{tag.name}}</span>
                                    <span>：{{tag.value}}<spring:message code='auto_2266'/></span>
                                </span>
                            </div>
                        </div>
                    </el-form-item>
                  
                    <el-form-item style="margin-top: 60px;">
                        <el-button @click="toNext('1','pre')" type="primary" size="small"><spring:message code='x_0413'/></el-button>
                        <el-button @click="toNext('1','next')" size="small" type="primary" plain><spring:message code='auto_2180'/></el-button>
                    </el-form-item>
                </el-form>
            </div>

            <!-- 题目管理 -->
            <div class="step_context" style="width: 90%;" v-if="currentStep == 2 && stepList[2].type == 'plus'">
                <div style="display: flex;justify-content: space-between;">
                    <el-form :model="filterForm" inline>
                        <el-form-item label="<spring:message code='auto_2776'/>" style="margin-bottom: 0;">
                            <el-select placeholder="<spring:message code='auto_626'/>" v-model="filterForm.questionType">
                                <el-option label="<spring:message code='x_0004'/>" value=""></el-option>
                                <el-option label="<spring:message code='4000_22'/>" value="selectquestionexam"></el-option>
                                <el-option label="<spring:message code='4000_23'/>" value="mulselectquestionexam"></el-option>
                                <el-option label="<spring:message code='4000_judgeQuetion'/>" value="judgequestionexam"></el-option>
                                <el-option label="<spring:message code='4000_35'/>" value="fillquestionexam"></el-option>
                                <el-option label="<spring:message code='4000_essayquestion'/>" value="essayquestionexam"></el-option>
                            </el-select>
                        </el-form-item>
                        <el-form-item label="<spring:message code='auto_2539'/>：" style="margin-bottom: 0;">
                            <el-input v-model="filterForm.title" ></el-input>
                        </el-form-item>
                        <el-form-item style="margin-bottom: 0;">
                            <el-button type="primary" plain size="mini" @click="fetchTableData"><spring:message code='0000_query'/></el-button>
                            <el-button size="mini" @click="onClear"><spring:message code='0000_clear'/></el-button>
                        </el-form-item>
                    </el-form>
                    <div>
                        <el-button plain size="mini" id="btnQuestionAdd" type="primary"><spring:message code='auto_2194'/></el-button>
                        <el-button plain size="mini" type="primary" @click="selectFromBank"><spring:message code='4000_14'/></el-button>
                        <el-button plain size="mini" type="danger" @click="handleMultiDelete"><spring:message code='auto_2447'/></el-button>
                    </div>
                </div>
                
                <el-table
                    class="questionSimpleTable"
                    style="margin-top: 20px;"
                    border 
                    :data="questionsList"
                    :selection="selection"
                    :row-class-name="rowClassName"
                    :row-key="row => row.id"
                    @select="handleSelectionChange"
                    @select-all="handleSelectionChange"
                >
                    <el-table-column type="selection" width="55"></el-table-column>
                    <el-table-column type="index" label="<spring:message code='4000_15'/>" width="80">
                        <template slot-scope="scope">
                            <span>{{(pageSize*(pageIndex-1))+scope.$index+1}}</span>
                        </template>
                    </el-table-column>
                    <el-table-column prop="code" label="<spring:message code='auto_638'/>" min-width="80"></el-table-column>
                    <el-table-column prop="title" label="<spring:message code='auto_2539'/>" min-width="180" show-overflow-tooltip></el-table-column>
                    <!-- <el-table-column prop="type" label="<spring:message code='0000_root'/>" min-width="85" show-overflow-tooltip></el-table-column> -->
                    <el-table-column prop="difficult" label="<spring:message code='auto_1852'/>" min-width="70"></el-table-column>
                    <el-table-column prop="score" label="<spring:message code='auto_992'/>" min-width="70"></el-table-column>
                    <el-table-column prop="tag" label="<spring:message code='1000_TrainTag'/>" min-width="90" show-overflow-tooltip></el-table-column>
                    <el-table-column label="<spring:message code='4000_07'/>" >
                        <template slot-scope="scope">
                            <el-button circle icon="el-icon-delete" size="mini" type="danger" @click="handleMultiDelete('single',scope.row.id)"></el-button>
                            <el-button circle icon="el-icon-edit" size="mini" type="primary" @click="handleEditQuestion(scope.row.id)"></el-button>
                        </template>
                    </el-table-column>
                </el-table>
                <div style="display: flex;justify-content: space-between;margin-top: 15px;">
                    <div>
                        <el-button @click="toNext('2','pre')" type="primary" size="small"><spring:message code='x_0413'/></el-button>
                        <el-button @click="toNext('2','next')" size="small" type="primary" plain><spring:message code='auto_2180'/></el-button>
                    </div>
                    <el-pagination
                        @size-change="handleSizeChange" 
                        @current-change="handleCurrentChange"
                        :current-page="pageIndex"
                        :page-sizes="[15,20,30,50]"
                        :page-size="pageSize"
                        layout="total, sizes, prev, pager, next, jumper"
                        :total="tableTotal">
                    </el-pagination>
                </div>
                
               
            </div>

            <!-- 考试设置 -->
            <div class="step_context" v-if="(currentStep == 2 && !stepList[2].type) || currentStep == 3">
                <el-form :model="cheatForm" label-width="310px" >
                   <p class="divided"><spring:message code='x_0465'/></p>
                   
                    <el-form-item label="<spring:message code='auto_2315'/>：">
                        <el-radio-group  v-model="cheatForm.answerState">
                            <el-radio label="0"><spring:message code='auto_2316'/></el-radio>
                            <el-radio label="1"><spring:message code='auto_2317'/></el-radio>
                        </el-radio-group>
                    </el-form-item>

                    <el-form-item label="<spring:message code='y_0263'/>：">
                        <el-switch 
                            v-model="cheatForm.openAI"  
                        ></el-switch>
                    </el-form-item>
                        
                    <el-form-item label="<spring:message code='x_0298'/>：">
                        <div @click="openReviewDialog">
                            <el-input readonly v-model="cheatForm.reviewer" style="flex: 1;padding-right: 10px;width: 65%;">
                                <template #append>
                                    <el-button @click.stop="clearReview('3')"><spring:message code='0000_clear'/></el-button>
                                </template>
                            </el-input>
                        </div>
                        <div style="font-size: 12px;color: #909399;">（<spring:message code='x_0457'/>）</div>
                    </el-form-item>
                    <el-form-item label="<spring:message code='auto_1791'/>：" >
                        <el-date-picker
                            style="width: 100%;"
                            v-model="cheatForm.daterange"
                            type="daterange"
                            start-placeholder="<spring:message code='0000_starttime'/>"
                            end-placeholder="<spring:message code='0000_endtime'/>"
                            range-separator="<spring:message code='auto_1800'/>"
                            value-format="yyyy-MM-dd HH:mm:ss"
                            unlink-panels
                            @change="changeExamTime"
                        ></el-date-picker>
                    </el-form-item>

                   <p class="divided"><spring:message code='x_0307'/></p>

                    <el-form-item label="<spring:message code='auto_2318'/>：" >
                        <el-checkbox :label="true" v-model="cheatForm.canlookscore"><spring:message code='auto_2319'/></el-checkbox>
                    </el-form-item>
                    <el-form-item label="<spring:message code='x_0308'/>：" v-if="cheatForm.canlookscore">
                        <el-date-picker
                            v-model="cheatForm.canlookscoreDate"
                            type="datetime"
                            value-format="yyyy-MM-dd HH:mm:ss"
                            style="width: 65%;"
                            placeholder="<spring:message code='auto_626'/>"
                        ></el-date-picker>
                    </el-form-item>
                    <el-form-item label="<spring:message code='auto_2320'/>：" >
                        <el-checkbox :label="true" v-model="cheatForm.checkPermission"><spring:message code='auto_2319'/></el-checkbox>
                    
                    </el-form-item>
                    <el-form-item label="<spring:message code='auto_2050'/>：">
                        <el-checkbox :label="true" v-model="cheatForm.fixPemission"><spring:message code='auto_2003'/></el-checkbox>
                    </el-form-item>
                    <el-form-item label="<spring:message code='auto_2051'/>：" v-if="cheatForm.fixPemission">
                        <el-input-number v-model="cheatForm.fixTime" :min="minNum" class="input_number" @keydown.native="checkIntegerInput($event)"></el-input-number>
                    </el-form-item>

                   <p class="divided"><spring:message code='x_0309'/></p>

                    <el-form-item label="<spring:message code='x_0310'/>：" >
                        <el-switch v-model="cheatForm.canCheckBack" :label="true"></el-switch>

                    </el-form-item>
                    <el-form-item label="<spring:message code='x_0311'/>：" >
                        <el-switch v-model="cheatForm.checkOnlinePemission" :label="true"></el-switch>

                    </el-form-item>
                    <el-form-item label="<spring:message code='y_0106'/>：" v-if="cheatForm.checkOnlinePemission">
                        <el-input-number v-model="cheatForm.checkOnlineTime" :min="minNum" class="input_number" @keydown.native="checkIntegerInput($event)"></el-input-number>
                    
                    </el-form-item>
                    <el-form-item label="<spring:message code='x_0466'/>：">
                        <el-switch v-model="cheatForm.switchPemission" :label="true"></el-switch>

                    </el-form-item>
                    <el-form-item label="<spring:message code='z_0493'/>：" v-if="cheatForm.switchPemission">
                        <el-input-number v-model="cheatForm.switchTime" :min="minNum" class="input_number" @keydown.native="checkIntegerInput($event)"></el-input-number>
                    
                    </el-form-item>
                    <el-form-item label="<spring:message code='x_0313'/>：">
                        <el-switch v-model="cheatForm.forbidOper" :label="true"></el-switch>

                    </el-form-item>
                    <el-form-item label="<spring:message code='x_0314'/>：">
                        <el-switch v-model="cheatForm.paperRandom" :label="true"></el-switch>

                    </el-form-item>

                    <el-form-item >
                        <el-button @click="toNext('last','pre')" size="small"><spring:message code='x_0413'/></el-button>
                        <el-button @click="onSubmitSetting" size="small" type="primary" plain><spring:message code='submit'/></el-button>
                    </el-form-item>

                </el-form>
            </div>

            
        </div>


        <!-- 标签选择 -->
        <div id="tagSelectDom">
            <div v-for="(item,index) in currentTagList" :key="item.id">
                <el-row :gutter="20" style="margin-bottom: 15px;">
                    <el-col :span="8">
                        <div style="text-align: center;overflow: hidden;text-overflow: ellipsis;white-space: nowrap;">{{item.name}}</div>
                    </el-col>
                    <el-col :span="12">
                        <el-input-number :min="0" class="input_number" v-model="item.value" :max="item.number" @keydown.native="checkIntegerInput($event)"></el-input-number>
                    </el-col>
                    <el-col :span="4" style="text-align: center;">
                        <div><spring:message code='auto_1241'/>{{item.number}}<spring:message code='auto_2266'/></div>
                    </el-col>
                </el-row>
            </div>
        </div>


    </div>	
</form>


<script type="text/javascript">

	var examSimpleVue = null
    var tagSelectDialog = null
    var hasAdded = false
	
	$(function () {
        var langStr = getLangCode();
        if (langStr === "EN") {
            ELEMENT.locale(ELEMENT.lang.en);
        }
		examSimpleVue = new Vue({
			el: "#examinationSimplePageDom",
			data() {
				return {
                    imgUrl:'',
                    minNum:1,
                    examId:'',
                    paperId:'',
                    templatePaperId:'',
                    currentTagList:[],
                    currentIndex:'',
                    stepList:[
                        { name: getLanguage('3000_84'),icon:'el-icon-edit',key:'0'},
                        { name: getLanguage('x_0467'),icon:'el-icon-reading',key:'1'},
                        { name: getLanguage('auto_2326'),icon:'el-icon-camera-solid',key:'2'},
                    ],
                    currentStep:0,
                    topicList:[
                        { title:'4000_22', total:0, setNumber:0, score:'', tag:{tags:[]}, key:'singleSelectObj',override:false,id:'selectquestionexam'},
                        { title:'4000_23', total:0, setNumber:0, score:'', tag:{tags:[]}, key:'multiSelectObj',override:false,id:'mulselectquestionexam'},
                        { title:'4000_judgeQuetion', total:0, setNumber:0, score:'', tag:{tags:[]}, key:'judgeObj',override:false,id:'judgequestionexam'},
                        { title:'4000_35', total:0, setNumber:0, score:'', tag:{tags:[]}, key:'fillObj',override:false,id:'fillquestionexam'},
                        { title:'4000_essayquestion', total:0, setNumber:0, score:'', tag:{tags:[]}, key:'essayObj',override:false,id:'essayquestionexam'},
                    ],
                    basicForm:{
                        examinationTime:60,
                        passmark:60,
                        fixEmployee:true,
                        fixEmpAdmin:true,
                        fixAdmin:true,
                    },
                    paperForm:{
                        ptype:'0',
                        questionTypeNames:'',
                        questionTypeIds:[]
                    },
                    cheatForm:{
                        openAI:false,
                        startTime:'',
                        deadline:'',
                        answerState:'0',
                        canlookscore:false,
                        canlookscoreDate:'',
                        checkPermission:false,
                        fixPemission:false,
                        fixTime:'0',
                        canCheckBack:false,
                        checkOnlinePemission:false,
                        checkOnlineTime:'0',
                        switchPemission:false,
                        switchTime:'0',
                        forbidOper:false,
                        paperRandom:false,
                    },
                    filterForm:{
                        questionType:'',
                        title:'',
                    },
                    questionsList:[],
                    selection:[],
                    pageIndex:1,
                    pageSize:15,
                    tableTotal:0,
                    languageConfig:{
                        titleTips1:  getLanguage("s_exam_0001")+getLanguage("s_exam_0002")+getLanguage("s_exam_0003")+getLanguage("s_exam_0004"),
                        titleTips2: getLanguage("s_exam_0005") + getLanguage("s_exam_0006")+getLanguage("s_exam_0007")
                    },
                    basicRules: {
                        name: [ { required: true, message: getLanguage('x_0468'), trigger: 'blur' }],
                        typeName: [ 
                            { required: true,validator: (rule, value, callback)=>this.validateTypeName(rule, value, callback,'typeName'), trigger: 'change' }
                        ],
                        examinationTime: [ { required: true, message: getLanguage('x_0469'), trigger: 'blur' }],
                        passmark: [ { required: true, message: getLanguage('z_0064'), trigger: 'blur' }]
                    },
                    paperRules:{
                        ptype: [ { required: true, message: getLanguage('x_0470'), trigger: 'change' }],
                        questionTypeNames: [ { required: true,validator: (rule, value, callback)=>this.validateTypeName(rule, value, callback,'questionTypeNames'), trigger: 'change' }],
                        questionTypeIds: [ { required: true,validator: (rule, value, callback)=>this.validateTypeName(rule, value, callback,'questionTypeIds'), trigger: 'change' }],
                        type:[ { required: true,validator: (rule, value, callback)=>this.validateTypeName(rule, value, callback,'type'), trigger: 'change' }]
                    },
                    firstStepLocked:false,
                    examSimpleSession:{
                        examId:'',
                        paperId:'',
                        templatePaperId:'',
                        stepList:[],
                        currentStep:'',
                        topicList:[],
                        basicForm:{},
                        paperForm:{},
                        cheatForm:{},
                        firstStepLocked:false,
                    }
				}
            },
            mounted() {
                let param =JSON.parse(sessionStorage.getItem('examSimpleSession')) 
                console.log('sessionStorage',param);
                this.examId = param?.examId || ''
                this.paperId = param?.paperId || ''
                this.templatePaperId = param?.templatePaperId || ''
                this.firstStepLocked = param?.firstStepLocked || false
                this.currentStep = param?.currentStep || 0

                if(!IsNull(param) && param.stepList.length > 0){
                    this.stepList = param.stepList

                }
                if(!IsNull(param) && param.topicList.length > 0){
                    this.topicList = param.topicList

                }
                if(!IsNull(param) && param.basicForm){
                    this.basicForm = param.basicForm 

                }
                if(!IsNull(param) && param.paperForm){
                    this.paperForm = param.paperForm

                }
                if(!IsNull(param) && param.currentStep ==2 && param.paperForm.ptype!=0){
                    this.fetchTableData()
                }
            },
            watch: {
                currentStep(newVal,oldVal){
                    this.examSimpleSession.currentStep = newVal
                    sessionStorage.setItem('examSimpleSession',JSON.stringify({...this.saveContext(),currentStep:newVal}) )
                    if(newVal == 2 && oldVal ==3 && this.paperForm.ptype!=0 && this.questionsList.length<=0){
                        this.fetchTableData()
                    }
                },         
            },
            computed: {
                showTag(){
                    return(item)=>{
                        if(this.paperForm.ptype != 2 && item.total>0 && item.tag.tags.length>0){
                            return true
                        }else if(this.paperForm.ptype == 2){
                            return true
                        }else{
                            return false
                        }
                    }
                    
                }
            },
			methods: {
                validateTypeName(rule, value, callback,key) {

                    if(key=='typeName' && IsNull(this.basicForm.typeName)){
                        callback(new Error(getLanguage('x_0415')));
                    }else if(key=='questionTypeNames' && IsNull(this.paperForm.questionTypeNames)){
                        callback(new Error(getLanguage('x_0415')));
                    }else if(key=='type' && IsNull(this.paperForm.type)){
                        callback(new Error(getLanguage('auto_2060')));
                    }else if(key=='questionTypeIds' && IsNull(this.paperForm.questionTypeIds)){
                        callback(new Error(getLanguage('auto_2060')));
                    }else{
                        callback();
                    }
                },
                saveContext(){
                    return !IsNull(sessionStorage.getItem('examSimpleSession')) ? JSON.parse(sessionStorage.getItem('examSimpleSession')) : this.examSimpleSession
                },
                onSubmitFirst(){
                    let _this = this
                    return new Promise((resolve, reject) => {
                        _this.$refs.basicForm.validate(valid => {
                            if (valid) {

                                var formData = new FormData();
                                formData.append("token",sGet('token'));
                                formData.append("isEasyExam",true);

                                Object.keys(_this.basicForm).forEach(key=>{
                                    formData.append(key,_this.basicForm[key]);
                                })
                                if(!_this.firstStepLocked){
                                    let postParm={
                                        src:"/mainFrame/trainWeb/ExaminationPageFolder/addExamination",
                                        data : formData,
                                        callback:function(res) {
                                            if(res.result == 'success'){
                                                _this.examId = res.param
                                                _this.examSimpleSession.examId = res.param
                                                _this.examSimpleSession.basicForm = _this.basicForm
                                            
                                                _this.$message.closeAll()
                                                _this.$message.success(getLanguage('auto_1761'))
                                                _this.firstStepLocked = true
                                                _this.examSimpleSession.firstStepLocked = true
                                                
                                                let sessionParam = {
                                                    ..._this.saveContext(),
                                                    examId:res.param,
                                                    basicForm:_this.basicForm,
                                                    firstStepLocked:true,
                                                }
                                                sessionStorage.setItem('examSimpleSession',JSON.stringify(sessionParam))

                                                resolve()
                                            }else if(res.param){
                                                _this.$message.error(res.param)
                                            }					
                                        },
                                        processData: false,
                                        contentType: false,
                                    };
                                    PostRequestPlugin(postParm);
                                }else{
                                    formData.append("id",_this.examId);
                                    let postParm={
                                        src:"/mainFrame/trainWeb/ExaminationPageFolder/updateExamination",
                                        data : formData,
                                        callback:function(res) {
                                            if(res.result == 'success'){
                                                _this.$message.closeAll()
                                                _this.$message.success(getLanguage('auto_1761'))
                                                resolve()
                                            }						
                                        },
                                        processData: false,
                                        contentType: false,
                                    };
                                    PostRequestPlugin(postParm);
                                }
                                

                            } else { 
                                reject('Failed')
                                console.error('表单验证失败', this.basicForm);
                            }
                        });
            
                    });
                    
                },
                // 第二步的提交
                onsubmitPaper(){
                    let me = this
                
                    return new Promise((resolve, reject) => {
                       
                        me.$refs.paperForm.validate(valid => {
                            if (valid) {
                                let list = this.topicList.map(el=>{return el.setNumber})
                                const allZero = list.every(num => num == 0);
                                if(allZero){
                                    reject('zero')
                                    return
                                }
                                if(me.paperForm.ptype == 2){
                                    me.addPaperByExamination()
                                    resolve()

                                }else{
                                    ShowLoading();
                                    PostRequest("/mainFrame/trainWeb/ExaminationPageFolder/addExamQuestion",function(res){
                                        if(res.result == 'success'){
                                            me.addPaperByExamination()
                                            resolve()
                                        }
                                        HidenLoading();
                                    },{
                                        id:me.examId,
                                        questionTypeIds:JSON.stringify(me.paperForm.questionTypeIds) 
                                    });
                                }
                                
                            }else{
                                HidenLoading();
                                reject('Failed')
                            }
                        })
                    })
                    
                },
                addPaperByExamination(){
                    let me = this
                    let param  = {
                        id:me.templatePaperId,
                        data:JSON.stringify({
                            items:this.topicList,
                            type:this.paperForm.ptype,
                            isTemplate:me.paperForm.ptype == 2 ? true : false
                        }),
                        isEasyExam:true,
                        type: 'forexam',
                        parentId: me.examId
                    }
                    ShowLoading();
                    PostRequest("/mainFrame/trainWeb/ExaminationPageFolder/addPaperByExaminationId",function(res){
                        HidenLoading();
                        if(res.result == 'success'){
                            me.paperId = res.param
                            me.examSimpleSession.paperId = res.param
                            me.examSimpleSession.paperForm = me.paperForm

                            let sessionParam = {
                                ...me.saveContext(),
                                paperId:res.param,
                                paperForm:me.paperForm,
                                topicList:me.topicList
                            }
                            sessionStorage.setItem('examSimpleSession',JSON.stringify(sessionParam))
                            me.$message.closeAll()
                            me.$message.success(getLanguage('auto_1761'))
                            if(me.paperForm.ptype != 0){
                                me.onSubmitFixed()
                            }
                        }
                    },param);
                },
                onSubmitFixed(){
                    let me = this
                    let param  = {
                        id:me.paperId,
                        generatParam:JSON.stringify({
                            items:this.topicList,
                            type:this.paperForm.ptype,
                            isTemplate:me.paperForm.ptype == 2 ? true : false
                        }),
                        isEasyExam:true,
                        type: 'forexam',
                        parentId: me.examId
                    }
                    PostRequest("/mainFrame/trainWeb/ExaminationPageFolder/generatingPaperQuestion",function(res){
                        HidenLoading();
                        if(res.result == 'success'){
                            me.$message.closeAll()
                            me.$message.success(getLanguage('auto_1761'))
                            if(me.stepList[2].type == 'plus'){
                                me.fetchTableData()
                            }
                        }
                    },param);

                },
                onSubmitSetting(){
                    let me = this
                    ShowLoading();
                    let param  = {
                        isEasyExam:true,
                        ...me.cheatForm,
                        id:me.examId,
                        directDeal:JSON.stringify(me.cheatForm.directDeal),
                    }
                    PostRequest("/mainFrame/trainWeb/ExaminationPageFolder/updateExaminationSetting",function(res){
                        HidenLoading();
                        if(res.result == 'success'){
                            me.$message.success(getLanguage('x_0471'))
                            sessionStorage.removeItem('examSimpleSession')

                            setTimeout(() => {
                                backRoutePath(1);
                            }, 1000);

                        }else if(res.result !== 'success' && res.param){
                            me.$message.error(res.param)
                        }
                    },param);
                },
                selectFromBank(){
                    let me = this
                    let paramData = {
                        "id":this.paperId,
                        "type":"forresource",
                        "parentId":this.examId,
                        "url":"/mainFrame/trainWeb/selectRepositoryQuestion"
                    };
                    window.top.openSelecteQuestion(function(param,dlg){
                        
                        let json = {
                            "id":me.paperId,
                            "data":JSON.stringify(param),
                            "type":'forPaper'
                        };
                            
                        PostRequest("/mainFrame/trainWeb/addQuestion_parentType",function(data) {
                            if(data.result == 'Failed' && data.param){
                                OpenMsgDlg(data.param)
                                return
                            }else{
                                me.fetchTableData()
                                dlg.dialog("close");
                            }
                                
                        }, json);
                    },paramData)
                },
                reloadQuestionTable(deleteNum){
                    let total = this.tableTotal - deleteNum
                    let page = total ==0 ? 1 : Math.ceil( total / this.pageSize )
                    if(page >= this.pageIndex){
                        this.handleCurrentChange(this.pageIndex)
                    }else{
                        this.pageIndex = page
                        this.handleCurrentChange(page)
                    }
                },
                handleMultiDelete(type,rowid){
                    let _param = {
                        ids:type =='single' ? JSON.stringify([rowid]) : JSON.stringify(this.selection.map(el=>{return el.id})) ,
                        type: 'forPaper',
                        parentId: this.paperId
                    }
                    let me = this
                    OpenConfirmDlg(""+getLanguage("auto_1994")+"",function () {
                        ShowLoading();
                        PostRequest("/mainFrame/trainWeb/deleteQuestion",function(res){
                            HidenLoading();
                            if(res.result !== 'success' && res.param){
                                me.$message.error(res.param)
                            }else{
                                let deleteNum = JSON.parse(_param.ids).length
                                me.reloadQuestionTable(deleteNum)
                                me.$message.success(getLanguage('y_0187'))
                            }
                        },_param);
                    })
                    
                },
                handleEditQuestion(rowid){
                    let me = this
                    let questionParam = {
                        "id" : rowid,
                    };
                    PostRequest("/mainFrame/trainWeb/selectQuestionJsonDataById", function(data) { //获取后台题目json数组

                        var fun = null;
                        data.pageTag = "exam";
                        if (data["questiontype"] == "mulselectquestionexam") {

                            fun = OpenmultSingleQuestionDlg;
                        }
                        if (data["questiontype"] == "selectquestionexam") {

                            fun = OpenSingleQuestionDlg;
                        }
                        if (data["questiontype"] == "fillquestionexam") {

                            fun = OpenFillQuestionDlg;
                        }
                        if (data["questiontype"] == "essayquestionexam") {

                            fun = OpeneasyQuestionDlg;
                        }
                        if (data["questiontype"] == "judgequestionexam") {

                            fun = OpenjudgeQuestionDlg;
                        }

                        fun(function(data) {
                           
                            var ajaxParam = {
                                "data" : JSON.stringify(data),
                                "parentId":me.examId
                            };
                            PostRequest("/mainFrame/trainWeb/updateRepositoryQuestion",
                                    function(data) {
                                        
                                        if (data["result"] == "success") {
                                            me.fetchTableData()
                                            
                                        } else if(data["result"] !== "success" && data["param"]){
                                            OpenMsgDlg(data["param"]);
                                        }
                                    }, ajaxParam);
                         
                        }, data);

                    }, questionParam);
        


                },
                handleSelectionChange(selection){
                    this.selection = selection                   
                },
                handleSizeChange(val){
                    this.pageSize = val
                    this.fetchTableData()
                },
                handleCurrentChange(val){
                    this.pageIndex = val
                    this.fetchTableData()
                },
                rowClassName({ rowIndex }) {
					return rowIndex % 2 === 0 ? 'even-row' : 'odd-row';
				},
                changeExamTime(time){
                    this.cheatForm.startTime = time ? time[0] : ''
                    this.cheatForm.deadline = time ? time[1] : ''
                },
                changeNumFun(value,index){
                    if(value > this.topicList[index].total){
                        this.topicList[index].setNumber = this.topicList[index].total
                    }
                },
                toNext(step,type){
                    this.$refs?.paperForm?.clearValidate('questionTypeNames');
                    this.$refs?.paperForm?.clearValidate('type');
                    this.$refs?.paperForm?.clearValidate('questionTypeIds');
                    this.$refs?.basicForm?.clearValidate('typeName');

                    let _type = ''
                    if(type == 'left' && step > this.currentStep){
                        _type = 'next'
                    }else if(type == 'left' && step < this.currentStep){
                        _type = 'pre'
                    }else if(type !== 'left'){
                        _type = type
                    }

                    if(_type =='next'){
                        if(this.currentStep == 0){
                            this.onSubmitFirst().then((data)=>{
                                this.currentStep = type=='left' ? step : Number(step) + 1
                            
                            }).catch(e=>{
                                this.$message.warning(''+getLanguage('y_0183'))
                                return
                            })
                        }else if(this.currentStep == 1){
                            
                            this.onsubmitPaper().then((data)=>{
                                this.currentStep = type=='left' ? step : Number(step) + 1
                                
                            }).catch(err=>{
                                console.log('err',err);
                                if(err == 'zero'){
                                    this.$message.warning(''+getLanguage('y_0186'))
                                    return
                                }else{
                                    this.$message.warning(''+getLanguage('y_0184'))
                                    return
                                }
                                HidenLoading();
                            })
                        }else if(this.currentStep ==2){
                            this.currentStep = type=='left' ? step : Number(step) + 1

                        }
                    }else if(_type == 'pre'){
                        this.currentStep = type=='left' ? step : step === 'last' ? this.currentStep - 1 : Number(step)-1
                        if(this.currentStep == 1 && this.paperForm.ptype != 0){
                            let me = this
                            let _param = {
                                id:this.paperId,
                                type: 'forexam',
                                difficult:3,
                            }
                            ShowLoading();

                            PostRequest("/mainFrame/trainWeb/ExaminationPageFolder/selectPaperById",function(res){
                                HidenLoading();
                                res.items.map((el,index)=>{
                                    me.topicList[index].setNumber = el.setNumber
                                })
                            },_param);
                        }
                    }


                    
                },
                fetchTableData(){
                    let _param = {
                        page:this.pageIndex,
                        rows:this.pageSize,
                        id:this.paperId,
                        questionType:this.filterForm.questionType,
                        title:this.filterForm.title,
                    }
                    let me = this
                    ShowLoading();
                    PostRequest("/mainFrame/trainWeb/ExaminationPageFolder/easyExamQuestion",function(res){
                        HidenLoading();
                        if(res.result !== 'success' && res.param){
                            me.$message.error(res.param)
                        }else{
                            me.questionsList = res.questionArray
                            me.tableTotal = res.total
                        }
                    },_param);
                },
                onClear(){
                    this.filterForm={
                        questionType:'',
                        title:''
                    }
                },
                openTemplateTestPaper(){
                    let me = this
                    if(!IsNull(this.templatePaperId)){
                        window.top.OpenConfirmDlg(""+getLanguage('y_0216'), function(){
                            console.log('第一个');
                            PostRequest("/mainFrame/trainWeb/ExaminationPageFolder/deletePaperByExaminationId",function(res){
                                if(res.result !== 'success' && res.param){
                                    me.$message.error(res.param)
                                } else if (res.result == 'success') {
                                    me.templatePaperId = '';
                                    me.paperForm.questionTypeIds = []
                                    me.paperForm.questionTypeNames = ''
                                    me.$refs.paperForm.clearValidate('questionTypeNames');
                                    me.$refs.paperForm.clearValidate('type');
                                    me.$refs.paperForm.clearValidate('questionTypeIds');

                                    me.topicList.map(el=>{
                                        el.setNumber = 0
                                        el.total = 0
                                        el.score = 0
                                        el.tag.tags = []
                                        el.override = false
                                    })
                                }
                            },{id: me.templatePaperId, type: 'forSimpleExam'});
                        })
                        return
                    }
                    window.top.OpenSelectPaperTemplate(function(ret){
				 
                        if(ret.lenght == 0){
                            return;
                        }
                        me.paperForm.questionTypeIds = ret.id
                        me.paperForm.questionTypeNames = ret.name
                        me.$refs.paperForm.clearValidate('type');
                        me.$forceUpdate()


                        let param = {
                            "paperId" :ret.id,
                            "parentId":me.examId,
                            "type":'forexam'
                        };
                        PostRequest("/mainFrame/trainWeb/ExaminationPageFolder/addExaminationPager",function(data){						  
                            
                            if (data["result"] !="Failed") {
                                me.templatePaperId = data.paperId
                                let sessionParam = {...me.saveContext(),templatePaperId:data.paperId}
                                sessionStorage.setItem('examSimpleSession',JSON.stringify(sessionParam))
                                
                                PostRequest("/mainFrame/trainWeb/ExaminationPageFolder/selectPaperById",function(res){						  
                                    if (data["result"] !="Failed") {
                                        let items = res.items
                                        me.topicList.map((el,index)=>{
                                            el.total = items[index].number
                                            el.tag.tags = []
                                        })     
                                    
                                    }
                                },{id:data.paperId,type:'forexam'});          
                             
                            } else {
                                OpenMsgDlg(getLanguage("z_0057"));
                            }
                            
                        },param); 

                    },{"isMult":"0"});
                },
                opentypeTreeDialog(rootid){
                    let me = this
                    window.top.OpenselectCommonTree(function(res){

                        if(rootid == 3){
                            me.basicForm.typeName = res.name
                            me.basicForm.typeId = res.id
                            me.$refs.basicForm.clearValidate('typeName');
                            me.$forceUpdate()
                        }else{
                            me.paperForm.questionTypeIds = res.map(el=>{return el.id})
                            me.paperForm.questionTypeNames = res.map(el=>{return el.name}).join(';')
                            me.$refs.paperForm.clearValidate('questionTypeNames');
                            me.$forceUpdate()
                            ShowLoading();
                            PostRequest("/mainFrame/trainWeb/ExaminationPageFolder/getQuestionNumber",function(res){
                                HidenLoading();
                                
                                me.topicList.map(el=>{
                                    el.total = res[el.key].total
                                    el.tag.tags = []
                                    res[el.key].tags.map(temp=>{
                                        el.tag.tags.push({
                                            id:temp.tagId,
                                            name:temp.tagName,
                                            number:temp.number,
                                            value:''
                                        })
                                    })
                                })

                            },{id:me.examId,questionTypeIds:JSON.stringify(me.paperForm.questionTypeIds) });
                        }
                        
                    }, {
                        url : "/mainFrame/trainWeb/queryTypeTree",
                        rootid,
                        isMulti:rootid == 800 ? '1' : '0'
                    });
                },
                openTagSelect(item,index){
                    let me = this
                    this.currentTagList = []
                    this.currentIndex = index
                    if(this.paperForm.ptype != 2){
                        this.currentTagList = JSON.parse(JSON.stringify(this.topicList[index].tag.tags)) 
                        tagSelectDialog.dialog('open')

                    }else{
                        let qtypeList = ['selectquestionexam','mulselectquestionexam','judgequestionexam','fillquestionexam','essayquestionexam']
                        ShowLoading();
                        PostRequest("/mainFrame/trainWeb/queryTagData",function(res){
                            HidenLoading();
                            me.currentTagList = res?.tags
                            tagSelectDialog.dialog('open')

                        },{
                            type:'forexam',
                            difficult:3,
                            qtype:qtypeList[index],
                            id:this.examId
                        });
                        
                    }
                },
                tagConfirm(){
                    this.topicList[this.currentIndex].tag.tags = this.currentTagList
                    let total = this.currentTagList.map(el=>{return el.value}).reduce((acc, cur) => acc + cur, 0)
                    if(total != this.topicList[this.currentIndex].setNumber){
                        this.topicList[this.currentIndex].setNumber = total
                    }
                    tagSelectDialog.dialog("close");
                },
                openReviewDialog(){
                    let me = this
					let idArray = me.cheatForm.directDeal?.map(e => {return e.id;})
					let nameArray = me.cheatForm.directDeal?.map(e => {return e.name;})
					OpenselecteEmployee(
                        function (res) {
                            me.cheatForm.reviewer = res.map(el=>{return el.name}).join(';')
                            me.cheatForm.directDeal = res
                            me.$forceUpdate()
                    }, {}, true, idArray, nameArray, [])
                },
                handleStudentMgr(){
                    let me = this
                    openStudentMgrSimpleDlg({},function(res) {
                        me.basicForm.employee_ids = JSON.stringify(res.employee_ids) 
                        me.basicForm.quarters_ids = JSON.stringify(res.quarters_ids)
                        me.basicForm.department_ids = JSON.stringify(res.department_ids)
                    })
                },
                changePaperType(){
                    
                    let _this = this
                    if(!IsNull(_this.paperId)){
                        window.top.OpenConfirmDlg(""+getLanguage('y_0185'), function(){
                            console.log('第2个');
                            PostRequest("/mainFrame/trainWeb/ExaminationPageFolder/deletePaperByExaminationId",function(res){
                                if(res.result !== 'success' && res.param){
                                    _this.$message.error(res.param)
                                }else{
                                    _this.clearReview(2)
                                    _this.paperId = ''
                                    _this.templatePaperId = ''
                                }
                            },{id:_this.paperId,type: 'forSimpleExam'});
                        },)
                    }else{
                        _this.clearReview(2)
                    }
                    
                    if(this.paperForm.ptype != 0){
                        this.stepList = [
                            { name: getLanguage('3000_84'),icon:'el-icon-edit',key:'0'},
                            { name: getLanguage('x_0467'),icon:'el-icon-reading',key:'1'},
                            { name: getLanguage('auto_2330'),icon:'el-icon-paperclip',key:'2',type:'plus'},
                            { name: getLanguage('auto_2326'),icon:'el-icon-camera-solid',key:'3'}
                        ]
                    }else{
                        this.stepList = [
                            { name: getLanguage('3000_84'),icon:'el-icon-edit',key:'0'},
                            { name: getLanguage('x_0467'),icon:'el-icon-reading',key:'1'},
                            { name: getLanguage('auto_2326'),icon:'el-icon-camera-solid',key:'2'}
                        ]
                    }
                    this.examSimpleSession.stepList = this.stepList

                    let sessionParam = {...this.saveContext(),stepList:this.stepList}
                    sessionStorage.setItem('examSimpleSession',JSON.stringify(sessionParam))
                },
                clearReview(type){
                    let _this = this;
                    if(type == 3){
                        this.cheatForm.reviewer = ''
                        this.cheatForm.directDeal = []
                    }else if(type == 2){
                        // 清空时删除试卷
                        console.log('第3个 清空时删除试卷',this.paperId,this.templatePaperId);
                        if(!IsNull(this.templatePaperId) && IsNull(this.paperId)){
                            window.top.OpenConfirmDlg(""+getLanguage('x_0734'), function(){
                            console.log('第3个');

                                PostRequest("/mainFrame/trainWeb/ExaminationPageFolder/deletePaperByExaminationId",function(res){
                                    if(res.result !== 'success' && res.param){
                                        _this.$message.error(res.param)
                                    } else if (res.result == 'success') {
                                        _this.templatePaperId = '';
                                    }
                                },{id: _this.templatePaperId, type: 'forSimpleExam'});
                            })
                        }
                        this.paperForm.questionTypeIds = []
                        this.paperForm.questionTypeNames = ''
                        this.$refs.paperForm.clearValidate('questionTypeNames');
                        this.$refs.paperForm.clearValidate('type');
                        this.$refs.paperForm.clearValidate('questionTypeIds');

                        this.topicList.map(el=>{
                            el.setNumber = 0
                            el.total = 0
                            el.score = 0
                            el.tag.tags = []
                            el.override = false
                        })
                    }else if(type == 1){
                        this.basicForm.typeName = ''
                        this.cheatForm.typeId = ''
                    }
                    this.$forceUpdate()
                },
                beforeAvatarUpload(file){
                    const isJPG = file.type === 'image/jpeg'; 
                    const isPNG = file.type === 'image/png'; 
                    const isSVG = file.type === 'image/svg+xml'; 
                    
                    if (!isJPG && !isPNG && !isSVG) {
                        this.$message.error(getLanguage('z_0712'));
                        return 
                    }

                    this.basicForm.fromFile = file

                    const reader = new FileReader();
                    reader.onload = (event) => {
                        this.imgUrl = event.target.result;
                    };
                    reader.readAsDataURL(file);
                    this.$forceUpdate();

                    return false; // 阻止实际上传
                },
                DynamicName(text){
                    return sGet(text)
                },
                checkIntegerInput(e){
                    let a = e.key.replace(/[+\-^e]/g, '').replace('.',''); //限制输入+-符号和小数点
                    if (!a || e.shiftKey ) { e.preventDefault(); }
                },



				
			}
		})
    
        $.contextMenu({
            trigger: 'left',
            selector: '#btnQuestionAdd',
            build: function ($trigger, e) {

                var itemsAry = {};
                itemsAry["_1"] = { name: ""+getLanguage("4000_22")+""};
                itemsAry["_2"] = { name: ""+getLanguage("4000_23")+""};
                itemsAry["_3"] = { name: ""+getLanguage("4000_35")+""};
                itemsAry["_4"] = { name: ""+getLanguage("4000_judgeQuetion")+""};
                itemsAry["_5"] = { name: ""+getLanguage("4000_essayquestion")+""};
            
                return {
                    callback: function (key, options) { 
                    
                        if (key == "_1") {/* 单选题 */
                            var param={
                                'title':'', 
                                "seen":true,
                                "picked":'',
                                "needpicked":"1",
                                "type":0,
                                "diffcult":'0',
                                "questiontype":'selectquestionexam',
                                "items":[/* 选项，内容，id */
                                    {"no":"A","title":"","id":guidGenerator()},
                                    {"no":"B","title":"","id":guidGenerator()},
                                    {"no":"C","title":"","id":guidGenerator()},
                                    {"no":"D","title":"","id":guidGenerator()}
                                ],
                                "pageTag": "exam", // 参数， 包含exam和question 代表此时是试卷还是考试
                            };
                            window.top.OpenSingleQuestionDlg(function(param){

                                var json = {
                                    "data" : JSON.stringify(param),
                                    "id":examSimpleVue.paperId,
                                    "type":'forPaper'
                                };
                                PostRequest( "/mainFrame/trainWeb/addRepositorySingleQuestion",function(data) {
                                    examSimpleVue.fetchTableData()
                                }, json);
                            },param);
                        }else if(key == "_2"){/* 多选题 */ 
                            var param={
                                'title':'', 
                                "seen":true,
                                "diffcult":'0',
                                "pickedAnswers":[],
                                "needpicked":"1",
                                "type":1,
                                "questiontype":'mulselectquestionexam',
                                'strategy':0,
                                "items":[/* 选项，内容，id */
                                    {"no":"A","title":"","id":guidGenerator()},
                                    {"no":"B","title":"","id":guidGenerator()},
                                    {"no":"C","title":"","id":guidGenerator()},
                                    {"no":"D","title":"","id":guidGenerator()}
                                ],
                                "pageTag": "exam", // 参数， 包含exam和question 代表此时是试卷还是考试
                            };
                            window.top.OpenmultSingleQuestionDlg(function(data) {

                                var param = {
                                    "data" : JSON.stringify(data),
                                    "id":examSimpleVue.paperId, 
                                    "difficult":"0",
                                    "type":'forPaper'
                                };
                                PostRequest("/mainFrame/trainWeb/addRepositoryMultipleQuestion", function(data) {
                                    examSimpleVue.fetchTableData()
                                }, param);

                            },param);
                        }else if(key == "_3"){/* 填空题*/
                            var param = {
                                "difficult":"0",
                                "pageTag": "exam", // 参数， 包含exam和question 代表此时是试卷还是考试
                            };
                            window.top.OpenFillQuestionDlg(function(param){
                                var json = {
                                    "data" : JSON.stringify(param),
                                    "id":examSimpleVue.paperId,
                                    "type":'forPaper'
                                };
                                PostRequest("/mainFrame/trainWeb/addRepositoryFillQuestion",function(data) {
                                    examSimpleVue.fetchTableData()
                                }, json);
                            },param);
                        }else if(key == "_4"){   /* 判断题*/                         
                            var param = {
                                "isright":"1",
                                "difficult":"0",
                                "complexAnswer":"",
                                "answertype":"0" ,  
                                "pageTag": "exam", // 参数， 包含exam和question 代表此时是试卷还是考试
                            };
                            window.top.OpenjudgeQuestionDlg(function(param){
                                var json = {
                                    "data" : JSON.stringify(param),
                                    "id":examSimpleVue.paperId,
                                    "type":'forPaper'
                                };
                                PostRequest("/mainFrame/trainWeb/addRepositoryJudgeQuestion",function(data) {
                                    examSimpleVue.fetchTableData()
                                }, json);
                                
                            },param);
                        }else if(key == "_5"){ /* 问答题*/
                            var param = {
                                "difficult":"0",
                                "pageTag": "exam", // 参数， 包含exam和question 代表此时是试卷还是考试
                            };
                                
                            window.top.OpeneasyQuestionDlg(function(param){
                                var json = {
                                    "data" : JSON.stringify(param),
                                    "id":examSimpleVue.paperId,
                                    "type":'forPaper'
                                };
                                PostRequest("/mainFrame/trainWeb/addRepositoryEssayQuestion",function(data) {
                                    examSimpleVue.fetchTableData()
                                }, json);
                                
                            },param);
                            
                        }
                    },
                    items: itemsAry


                };
            }
        });
        
        
        
        tagSelectDialog = $("#tagSelectDom").dialog({
            autoOpen : false,
            width : getContentWidth()*0.27,
            height:getClientHeight()*0.6,
            modal : true,
            title: getLanguage('auto_2265'),
            draggable : true,
            resizeable : false,
            buttons : [{
                    text : "<spring:message code='0000_ok'/>",
                    "class" : "btn btn-primary btn-minier",
                    click : function() {
                        examSimpleVue.tagConfirm()
                    }
                },{
                    text : "<spring:message code='0000_cancle'/>",
                    "class" : "btn btn-minier",
                    click : function() {
                        tagSelectDialog.dialog("close");
                }
            }],
            close : function() {
                tagSelectDialog.dialog("close");
            },
        });
   
	
	});

</script>
<script type="text/javascript" language="javascript">
	$(function () {
		let domNode = $(".examinationSimpleBodyDom")[0]

		window.frameTour = new Shepherd.Tour({
			defaultStepOptions: {
				cancelIcon: {
					enabled: true
				},
				scrollTo: { behavior: 'smooth', block: 'center' },
				popperOptions: { modifiers: [{ name: 'offset', options: { offset: [26, 20] } }] },
			},
			useModalOverlay: true,
			classes: 'shadow-md bg-purple-dark',
			modalContainer: domNode,
			stepsContainer: domNode
		})
	})
</script>
</body>
</html>