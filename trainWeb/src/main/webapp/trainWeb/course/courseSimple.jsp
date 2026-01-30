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
<style>
    .simpleinputCont{
        display: flex;
        align-items: center;
        width: 100%;
    }
</style>
</head>

<body class="courseSimplePageBodyDom">
<form>
	<div id="courseSimplePageDom">
        <div class="vertical-steps">
            <div class="step" :class="{active:currentStep > step.key}" v-for="(step,index) in stepList" :key="step.key" @click="toNext(index,'left')">
                <div class="step-circle"><i :class="step.icon"></i> </div>
                <div class="step-title">{{step.name}}</div>
            </div>
        </div>

        <div class="course_gap"></div>
        
        <div class="main_container">
            
            <!-- 基本信息 -->
            <div class="step_context" v-if="currentStep == 0">
                <el-form :model="basicForm" label-width="135px" ref="basicForm" :rules="basicRules">
                    <el-row :gutter="20">
                        <el-col :span="12">
                            <div style="width: 93%;">
                                <el-form-item label="<spring:message code='auto_2028'/>" prop="name">
                                    <el-input v-model="basicForm.name" ></el-input>
                                </el-form-item>
                                <el-form-item label="<spring:message code='auto_2029'/>">
                                    <el-upload
                                        class="course_avatar_uploader"
                                        action="dummy" 
                                        :show-file-list="false"
                                        :before-upload="beforeAvatarUpload">
                                        <img v-if="imgUrl" :src="imgUrl" class="avatar">
                                        <i v-else class="el-icon-plus course_avatar_uploader-icon"></i>
                                    </el-upload>
                                </el-form-item>
                                <el-form-item label="<spring:message code='0000_5'/>">
                                    <el-input v-model="basicForm.goal" 
                                        type="textarea"
                                        maxlength="50"
                                        show-word-limit
                                        rows="1"
                                    ></el-input>
                                </el-form-item>
                                <el-form-item label="<spring:message code='auto_1659'/>">
                                    <div @click="openTeacherDialog" >
                                        <el-input readonly v-model="basicForm.lecturerNames">
                                            <template #append>
                                                <el-button @click.stop="clearReview('lecturerNames','lecturerids')"><spring:message code='0000_clear'/></el-button>
                                            </template>
                                        </el-input>
                                    </div>
                                </el-form-item>
                                <el-form-item label="<spring:message code='auto_1663'/>">
                                    <div style="display: flex;align-items: center;">
                                        <el-switch 
                                            v-model="basicForm.isopen"  
                                            :active-value="1"
                                            :inactive-value="0"
                                            @change="changeIsOpen"
                                        ></el-switch>
                                        <div style="color: #ccc;font-size: 12px;margin-left: 12px;">
                                            <img src="/mainFrame/trainWeb/img/tooltip.png" alt="">
                                            <span><spring:message code='x_0295'/></span>
                                        </div>
                                    </div>
                                    
                                </el-form-item>
                                <el-form-item label="<spring:message code='auto_1664'/>" prop="wf" v-if="basicForm.isopen ==1">
                                    <div @click="openWfDialog()" >
                                        <el-input readonly v-model="basicForm.wf">
                                            <template #append>
                                                <el-button @click.stop="clearReview('wf','wfid')"><spring:message code='0000_clear'/></el-button>
                                            </template>
                                        </el-input>
                                    </div>
                                </el-form-item>
                                <el-form-item label="<spring:message code='4000_31'/>" >
                                    <el-input-number :min="0" class="input_number" style="width: 100%;" v-model="basicForm.score"  @keydown.native="checkIntegerInput($event)"></el-input-number>
                                </el-form-item>
                                <el-form-item label="<spring:message code='4000_02'/>" prop="type">
                                    <div @click="openTypeDialog()" >
                                        <el-input readonly v-model="basicForm.type">
                                            <template #append>
                                                <el-button @click.stop="clearReview('type','typeid')"><spring:message code='0000_clear'/></el-button>
                                            </template>
                                        </el-input>
                                    </div>
                                </el-form-item>
                                
                            </div>
                        </el-col>
                        <el-col :span="12">
                            <div style="margin-left: 50px;">
                                <el-form-item label="<spring:message code='auto_652'/>">
                                    <div @click="openPlanDialog()" >
                                        <el-input readonly v-model="basicForm.planname">
                                            <template #append>
                                                <el-button @click.stop="clearReview('planname','planid')"><spring:message code='0000_clear'/></el-button>
                                            </template>
                                        </el-input>
                                    </div>
                                </el-form-item>
                                <el-form-item label="<spring:message code='0000_starttime'/>" >
                                    <div class="simpleinputCont">
                                        <input 
                                            style="flex: 1;height: 30px;"
                                            placeholder="<spring:message code='0000_clickselect'/>" 
                                            class="date-picker" 
                                            id="courseSimple_starttime"
                                            type="text" 
                                        />
                                        <span @click="clearTime('start')" style="margin-left: 5px;cursor: pointer;">
                                            <img src="/mainFrame/trainWeb/img/course_delete.png" alt="">
                                        </span>
                                    </div>
                                </el-form-item>
                                <el-form-item label="<spring:message code='0000_endtime'/>" >
                                    <div class="simpleinputCont">
                                        <input placeholder="<spring:message code='0000_clickselect'/>" 
                                            class="date-picker" 
                                            style="flex: 1;height: 30px;"
                                            id="courseSimple_endtime"
                                            type="text" />
                                        <span @click="clearTime('end')" style="margin-left: 5px;cursor: pointer;">
                                            <img src="/mainFrame/trainWeb/img/course_delete.png" alt="">
                                        </span>
                                    </div>
                                </el-form-item>
                                <el-form-item label="<spring:message code='z_0072'/>">
                                    <el-switch 
                                        v-model="basicForm.isCommon"  
                                        :active-value="1"
                                        :inactive-value="0"
                                    ></el-switch>
                                    <div style="color: #ccc;font-size: 12px;">
                                        <img src="/mainFrame/trainWeb/img/tooltip.png" alt="">
                                        <span><spring:message code='x_0296'/></span>
                                    </div>
                                </el-form-item>
                                <el-form-item label="<spring:message code='x_0297'/>">
                                    <el-switch 
                                        v-model="basicForm.isflowTaskOrder"  
                                        :active-value="1"
                                        :inactive-value="0"
                                    ></el-switch>
                                </el-form-item>
                                <el-form-item label="<spring:message code='auto_1936'/>">
                                    <el-select placeholder="<spring:message code='auto_626'/>" v-model="basicForm.trainType" style="width: 100%;">
                                        <el-option label="<spring:message code='auto_1930'/>" :value="0"></el-option>
                                        <el-option label="<spring:message code='auto_1375'/>" :value="1"></el-option>
                                        <el-option label="<spring:message code='auto_1680'/>" :value="2"></el-option>
                                    </el-select>
                                </el-form-item>
                                <el-form-item label="<spring:message code='x_0298'/>" >
                                    <div @click="openReviewerDialog(3)" >
                                        <el-input readonly v-model="basicForm.reviewer">
                                            <template #append>
                                                <el-button @click.stop="clearReview('reviewer','directDeal')"><spring:message code='0000_clear'/></el-button>
                                            </template>
                                        </el-input>
                                    </div>
                                    <div style="color: #ccc;font-size: 12px;">
                                        <img src="/mainFrame/trainWeb/img/tooltip.png" alt="">
                                        <span><spring:message code='x_0300'/></span>
                                    </div>
                                </el-form-item>
                                <el-form-item label="<spring:message code='x_0301'/>" prop="coursePerHour">
                                    <el-input v-model="basicForm.coursePerHour" type="number"></el-input>
                                </el-form-item>
                                <el-form-item label="<spring:message code='auto_2030'/>">
                                    <el-checkbox :label="true" v-model="basicForm.fixEmployee"><spring:message code='auto_1700' /></el-checkbox>
                                    <el-checkbox :label="true" v-model="basicForm.fixEmpAdmin"><spring:message code='auto_1701' /></el-checkbox>
                                    <el-checkbox :label="true" v-model="basicForm.fixAdmin"><spring:message code='auto_1699' /></el-checkbox>
                                </el-form-item>
                            </div>
                        </el-col>
                    </el-row>

                    <div style="display: flex;justify-content: center;margin-top: 15px;">
                        <el-button @click="toNext('0','next')" size="small" plain><spring:message code='auto_2180'/></el-button>
                    </div>

                </el-form>
            </div>
            
            <!-- 课程任务 -->
            <div class="step_context" v-if="currentStep == 1" >
                <el-form :model="filterForm" label-width="90px" ref="filterForm" inline style="display: flex;justify-content: space-between;">
                    <div>
                       <el-button type="primary" plain size="mini" @click="addBlock"><spring:message code='4000_32'/></el-button>
                       <el-button type="primary" plain size="mini" id="addTasksBtn"><spring:message code='4000_33'/></el-button>
                       <el-button type="primary" plain size="mini" @click="moveTask('up')"><spring:message code='auto_617'/></el-button>
                       <el-button type="primary" plain size="mini" @click="moveTask('down')"><spring:message code='auto_618'/></el-button>
                       <el-button type="danger" plain size="mini" @click="handleMultiDelete"><spring:message code='auto_2447'/></el-button>
                    </div>
                    <div>
                        <el-form-item label="<spring:message code='z_0244'/>">
                            <el-input v-model="filterForm.name" ></el-input>
                        </el-form-item>
                        <el-form-item label="<spring:message code='4000_02'/>">
                            <el-select placeholder="<spring:message code='auto_626'/>" v-model="filterForm.type">
                                <el-option v-for="item in optionsList" :key="item.value"
                                    :label="item.label"
                                    :value="item.value"
                                ></el-option>
                            </el-select>
                        </el-form-item>
                        <el-form-item >
                            <el-button type="primary" size="mini" @click="getTasksList"><spring:message code='0000_query'/></el-button>
                            <el-button size="mini" @click="onClear"><spring:message code='0000_clear'/></el-button>
                        </el-form-item>
                    </div>
                    
                    
                </el-form>
                <el-table
                    style="width: 99%;"
                    class="courseTaskTable"
                    border 
                    ref="courseTasksTable"
                    :data="tasksList"
                    :selection="selection"
                    :row-class-name="rowClassName"
                    :row-key="row => row.id"
                    @select="handleSelectionChange"
                    @select-all="handleSelectionChange"
                    @row-click="handleRowClick"
                >
                    <el-table-column type="selection" width="55"></el-table-column>
                    <el-table-column prop="typetext" label="<spring:message code='0000_root'/>" min-width="90" show-overflow-tooltip></el-table-column>
                    <el-table-column prop="name" label="<spring:message code='4000_16'/>" min-width="130" show-overflow-tooltip></el-table-column>
                    <el-table-column prop="finishType" label="<spring:message code='auto_2211'/>" min-width="90"></el-table-column>
                    <el-table-column prop="startTime" label="<spring:message code='0000_starttime'/>" min-width="100">
                        <template slot-scope="scope">
                            <span>{{scope.row.startTime}}</span>
                        </template>
                    </el-table-column>
                    </el-table-column>
                    <el-table-column prop="endTime" label="<spring:message code='0000_endtime'/>" min-width="100"></el-table-column>
                    <el-table-column prop="mustdo" label="<spring:message code='auto_2047' />" >
                        <template slot-scope="scope">
                           <span>{{scope.row.mustdo ? "<spring:message code='auto_676' />" :"<spring:message code='auto_677' />"}}</span>
                        </template>
                    </el-table-column>
                    <el-table-column prop="weight" label="<spring:message code='z_0268'/>"></el-table-column>
                    <el-table-column prop="trainRequire" label="<spring:message code='z_0257'/>" min-width="100" show-overflow-tooltip></el-table-column>
                    <el-table-column label="<spring:message code='s_completion_0005'/>" min-width="140">
                        <template slot-scope="scope">
                            <el-button circle icon="el-icon-edit" size="mini" type="primary" @click.stop="handleEditRow(scope.row)"></el-button>
                            <el-button circle icon="el-icon-delete" size="mini" type="danger" @click.stop="handleMultiDelete('single',scope.row.id)"></el-button>
                            <el-button size="mini" v-if="scope.row.type == 'trainPanoTask'" @click="turnToPano(scope.row)"><spring:message code='h_changePano'/></el-button>
                        </template>
                    </el-table-column>
                </el-table>
                <div style="display: flex;justify-content: space-between;margin-top: 15px;">
                    <div>
                        <el-button @click="toNext('1','pre')" type="primary" size="small"><spring:message code='x_0413'/></el-button>
                        <el-button @click="toNext('1','next')" size="small" type="primary" plain><spring:message code='auto_2180'/></el-button>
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

            <!-- 添加学员 -->
            <div class="step_context" v-if="currentStep == 2" >
                <el-form :model="studentForm" label-width="90px" ref="studentForm" inline style="display: flex;justify-content: space-between;">
                    <div>
                       <el-button type="primary" plain size="mini" @click="importMember"><spring:message code='z_0025'/></el-button>
                       <el-button type="primary" plain size="mini" id="addMemberBtn"><spring:message code='4000_24'/></el-button>
                       <el-button type="danger" size="mini" @click="handleMultiDeleteMember"><spring:message code='auto_2447'/></el-button>
                    </div>
                    <div>
                        <el-form-item label="<spring:message code='4000_16'/>">
                            <el-input v-model="studentForm.name" ></el-input>
                        </el-form-item>
                        <el-form-item >
                            <el-button type="primary" size="mini" @click="getStudentsList(1)"><spring:message code='0000_query'/></el-button>
                            <el-button size="mini" @click="onClear('student')"><spring:message code='0000_clear'/></el-button>
                        </el-form-item>
                    </div>
                    
                </el-form>
                <el-table
                    style="width: 99%;"
                    class="studentTable"
                    border 
                    ref="studentTable"
                    :data="studentList"
                    :selection="studentSelection"
                    :row-class-name="rowClassName"
                    :row-key="row => row.id"
                    @select="handleSelectionChange($event,'student')"
                    @select-all="handleSelectionChange($event,'student')"
                    @row-click="handleRowClick($event,'student')"
                >
                    <el-table-column type="selection" width="65"></el-table-column>
                    <el-table-column prop="type" label="<spring:message code='0000_root'/>" min-width="120" ></el-table-column>
                    <el-table-column prop="name" label="<spring:message code='4000_16'/>" min-width="150"></el-table-column>
                    <el-table-column prop="createtime" label="<spring:message code='4000_27'/>" min-width="120"></el-table-column>
                    <el-table-column label="<spring:message code='4000_07'/>">
                        <template slot-scope="scope">
                            <el-button circle icon="el-icon-delete" size="mini" type="danger" @click.stop="handleMultiDeleteMember('single',scope.row.id)"></el-button>
                        </template>
                    </el-table-column>
                </el-table>
                <div style="display: flex;justify-content: space-between;margin-top: 15px;">
                    <div>
                        <el-button @click="toNext('last','pre')" type="primary" size="small"><spring:message code='x_0413'/></el-button>
                    </div>
                    <el-pagination
                        @size-change="handleSizeChange($event,'student')" 
                        @current-change="handleCurrentChange($event,'student')"
                        :current-page="pageIndex2"
                        :page-sizes="[15,20,30,50]"
                        :page-size="pageSize2"
                        layout="total, sizes, prev, pager, next, jumper"
                        :total="studentTotal">
                    </el-pagination>
                </div>
            </div>
            
        </div>


        <div id="taskblockDom">
            <div style="display: flex;align-items: center;margin: 30px auto;">
                <div style="width: 100px;"><spring:message code="4000_34" />:</div>
                <el-input v-model="blockForm.blockName"></el-input>
            </div>
        </div>

    </div>	
</form>


<script type="text/javascript">

	var courseSimpleVue = null
    var hascourseAdded = false
    var taskblockDlg = null


	$(function () {
        var langStr = getLangCode();
        if (langStr === "EN") {
            ELEMENT.locale(ELEMENT.lang.en);
        }
        
		courseSimpleVue = new Vue({
			el: "#courseSimplePageDom",
			data() {
				return {
                    imgUrl:'',
                    courseId:'',
                    blockForm:{
                        blockName:'',
                        rowid:''
                    },
                    stepList:[
                        { name:getLanguage('3000_89'),icon:'el-icon-edit',key:'0'},
                        { name:getLanguage('auto_2089'),icon:'el-icon-reading',key:'1'},
                        { name:getLanguage('auto_2090'),icon:'el-icon-camera-solid',key:'2'},
                    ],
                    optionsList:[
                        { label:getLanguage('x_0004'),value:'0'},
                        { label:getLanguage('taskblock'),value:'taskblock'},
                        { label:getLanguage('scormtask'),value:'scormtask'},
                        { label:getLanguage('videotask'),value:'videotask'},
                        { label:getLanguage('examinationtask'),value:'examinationtask'},
                        { label:getLanguage('execisetask'),value:'execisetask'},
                        { label:getLanguage('Questionnairetask'),value:'Questionnairetask'},
                        { label:getLanguage('offlinetask'),value:'offlinetask'},
                        { label:getLanguage('wordtask'),value:'wordtask'},
                        { label:getLanguage('simtraintask'),value:'simtraintask'},
                        { label:getLanguage('virtualtask'),value:'virtualtask'},
                        { label:getLanguage('otstraintask'),value:'otstraintask'},
                        { label:getLanguage('otstraintaskpractice'),value:'otstraintaskpractice'},
                        { label:getLanguage('trainPanoTask'),value:'trainPanoTask'},
                    ],
                    currentStep:0,
                    basicForm:{
                        name:'',
                        fromFile:'',
                        goal:'',
                        lecturerNames:'',
                        lecturerids:'',
                        isopen:'0',
                        wfid:'',
                        wf:'',
                        score:'',
                        type:'',
                        typeid:'',
                        planid:'',
                        planname:'',
                        starttime:'',
                        endtime:'',
                        isCommon:'0',
                        isflowTaskOrder:'0',
                        trainType:0,
                        reviewer:'',
                        directDeal:[],
                        coursePerHour:'',
                        fixEmployee:true,
                        fixEmpAdmin:true,
                        fixAdmin:true,
                    },
                    tasksList:[],
                    selection:[],
                    pageIndex:1,
                    pageSize:15,
                    tableTotal:0,
                    studentList:[],
                    studentSelection:[],
                    pageIndex2:1,
                    pageSize2:15,
                    studentTotal:0,
                    firstStepLocked:false,
                    studentForm:{
                        name:''
                    },
                    filterForm:{
                        name:'',
                        type:''
                    },
                    basicRules: {
                        name: [{ required: true, message: getLanguage('x_0414'), trigger: 'blur' }],
                        type: [{ required: true, message: getLanguage('x_0415'), trigger: 'change' }],
                        coursePerHour: [{ required: true, message: getLanguage('x_0416'), trigger: 'blur' }],
                        wf: [{ required: true, message: getLanguage('x_0417'), trigger: 'change' }],
                    },


				}
            },
            mounted() {
                let sid = sessionStorage.getItem('courseIdSimple')
                let step = sessionStorage.getItem('courseSimpleStep')
               
                this.firstStepLocked = sid ? true : false
                this.courseId = sid || ''
                this.currentStep = step ? Number(step) : 0

                if(!IsNull(this.courseId)){
                    if(this.currentStep == 0){
                        this.getBasicInfo()
                    }else if(this.currentStep == 1){
                        this.getTasksList()
                    }else if(this.currentStep == 2){
                        this.getTasksList()
                    }
                }
            },
            watch: {
                currentStep(newVal,oldVal){
                    sessionStorage.setItem('courseSimpleStep',newVal)
                },
            },
			methods: {
                clearTime(key){
                    if(key=='end'){
                        this.basicForm.endtime = ''
                        $('#courseSimple_endtime').val('')
                    }else{
                        this.basicForm.starttime = ''
                        $('#courseSimple_starttime').val('')
                    }
                },
                addBlock(){
                    taskblockDlg.dialog('option','title',''+getLanguage('0000_title_add'))
                    taskblockDlg.dialog('open')
                },
                onClear(type){
                    this.studentForm.name = ''
                    this.filterForm = {
                        name:'',
                        type:''
                    }
                },
                moveTask(type){
                    let me = this
                    if(!this.selection.length){
                        this.$message.warning(getLanguage('x_0418'))
                        return
                    }
                    let param = {
                        id : this.courseId,
                        dir: type,
                        taksids:JSON.stringify(this.selection.map(el=>{return el.id})) 
                    }
                    ShowLoading();
                    PostRequest("/mainFrame/trainWeb/Course/moveTask",function(res){
                        HidenLoading();
                        if(res.result !== 'success' && res.param){
                            me.$message.error(res.param)
                        }else{
                            me.getTasksList()
                        }
                    },param);
                },
                // 删除学员之后的刷新操作：377543 【简易课程】删除第二页考生，第一页考生信息消失
                deleteReloadStudent(deleteNum){
                    
                    let total = this.studentTotal - deleteNum
                    let page = total == 0 ? 1 : Math.ceil( total / this.pageSize2 )
                    if(page >= this.pageIndex2){
                        this.handleCurrentChange(this.pageIndex2,'student')
                    }else{
                        this.pageIndex2 = page
                        this.handleCurrentChange(page,'student')
                    }
                },
                getStudentsList(page){
                    let me = this
                    let column = ["id","type","name","createtime","state","oper","questionnaireid"]
                    let param = {
                        querycolumn:JSON.stringify(column),
                        idcolumn:'id',
                        rows:this.pageSize2,
                        page:page || this.pageIndex2,//删除第二页全部数据时，页码不会自动跳转到第一页
                        sord:'asc',
                        sidx:'',
                        id:this.courseId,
                        filter_name:this.studentForm.name,
                    }
                    ShowLoading();
                    PostRequest("/mainFrame/trainWeb/Course/querymember",function(res){
                        HidenLoading();
                        if(res.result !== 'success' && res.param){
                            me.$message.error(res.param)
                        }else{
                            me.studentTotal = res.records
                            me.studentList = []
                            res.rows?.map((el,index)=>{
                                let obj = {}
                                el.cell.map((row,i)=>{
                                    obj[column[i]] = row
                                })
                                me.studentList.push(obj)
                            })
                        }
                    },param);
                },
                getTasksList(){
                    let me = this
                    let column = ["id","no","type","typetext","name","finishType","startTime","endTime","mustdo","weight","trainRequire","profile","project","km","hmi","oper"]
                    let param = {
                        querycolumn:JSON.stringify(column),
                        idcolumn:'id',
                        rows:this.pageSize,
                        page:this.pageIndex,
                        sord:'asc',
                        id:this.courseId,
                        name:this.filterForm.name,
                        type:this.filterForm.type
                    }
                    ShowLoading();
                    PostRequest("/mainFrame/trainWeb/Course/queryTask",function(res){
                        HidenLoading();
                        if(res.result !== 'success' && res.param){
                            me.$message.error(res.param)
                        }else{
                            me.tableTotal = res.records
                            me.tasksList = []
                            res.rows?.map((el,index)=>{
                                let obj = {}
                                el.cell.map((row,i)=>{
                                    obj[column[i]] = row
                                })
                                me.tasksList.push(obj)
                            })
                        }
                    },param);
                },
                importMember(){
                    let me = this
                    window.top.openImportModuleDlg(function (file,moduleCallBack) {

                        var formData = new FormData();
                        formData.append("fromFile", file);
                        formData.append("token", sGet("token"));
                        formData.append("importType", "fromCourse");
                        formData.append("id", me.courseId);

                        PostRequestPlugin({
                            src: "/mainFrame/trainWeb/importStudentsDataFile",
                            processData: false,
                            contentType: false,
                            needshowloading: true,
                            data: formData,
                            callback: function (data = {}) {

                                if (data["result"] == 'Failed') {
                                    OpenBigMsgDlg(data["param"]);

                                } else if (data["result"] == 'success') {
                                    me.getStudentsList()
                                    me.$message.success(''+getLanguage("auto_1474"))
                                }
                            
                                if(moduleCallBack){
                                    moduleCallBack();
                                }
                                
                            }
                        })  

                    }, {
                        "downloadModuleDesc": getLanguage("z_0291"),
                        "downloadModuleLink": "/mainFrame/trainWeb/downloadStuModule",
                        "chooseFileModuleDesc": getLanguage("z_0292"),
                    })
                },
                handleMultiDelete(type,rowid){
                    let me = this
                    
                    if(!rowid && !this.selection.length){
                        this.$message.warning(getLanguage('x_0418'))
                        return
                    }
                    let IDS = type == 'single' ? [rowid] : this.selection.map(el=>{return el.id})
                    let param = {
                        ownerid:this.courseId,
                        ids:JSON.stringify(IDS) 
                    }
                    ShowLoading();
                    window.top.OpenConfirmDlg(""+getLanguage("auto_1630")+"", function(){
                        PostRequest("/mainFrame/trainWeb/course/deleteTask",function(res){
                            HidenLoading();
                            if(res.result !== 'success' && res.param){
                                me.$message.error(res.param)
                            }else{
                                me.getTasksList()
                            }
                        },param);
                    })
                   
                },
                handleMultiDeleteMember(type,rowid){
                    let me = this
                    if(!rowid && !this.studentSelection.length){
                        this.$message.warning(getLanguage('x_0418'))
                        return
                    }
                    let IDS = type == 'single' ? [rowid] : this.studentSelection.map(el=>{return el.id})
                    let param = {
                        ownerid:this.courseId,
                        ids:JSON.stringify(IDS) 
                    }
                    ShowLoading();
                    window.top.OpenConfirmDlg(""+getLanguage("auto_1630")+"", function(){
                        PostRequest("/mainFrame/trainWeb/Course/deleteMember",function(res){
                            HidenLoading();
                            if(res.result !== 'success' && res.param){
                                me.$message.error(res.param)
                            }else{
                                let deleteNum = IDS.length
                                me.deleteReloadStudent(deleteNum)
                            }
                        },param);
                    })
                },
                handleEditRow(row){
                    let me = this
                    let param = {
                        ownerid:this.courseId,
                        id:row.id,
                        update:true,
                        type:row.type
                    }
                    PostRequest("/mainFrame/trainWeb/Course/queryTaskInfoById",function(res){
                        
                        let g_param ={
                            ...res,
                            update:true,
                            courseId:me.courseId,
                        }
                        if(res.type == 'taskblock'){
                            me.blockForm.blockName = res.name
                            me.blockForm.rowid = res.taskId
                            taskblockDlg.dialog('option','title',''+getLanguage('0000_title_edit'))
                            taskblockDlg.dialog('open')

                        }else if(res.type == 'scormtask'){
                            window.top.OpenTaskDocDlg(function(data) {
                                data.append("taskId",row.id);
                                data.append("courseId",me.courseId);
						 			
                                PostRequest("/mainFrame/trainWeb/Course/updateScormTask",function(data) {

                                    if (data["result"] == "success") {
                                        me.getTasksList()
                                    } else {
                                        window.top.OpenMsgDlg(data["param"]);
                                    }
                                },data,true,null,false,false);						 			
									 
                            },g_param);
                            
                        }else if(res.type == 'videotask'){
                            window.top.OpenTaskVideoDlg(function(data) {
								
                                data.append("courseid",me.courseId);
                                data.append("id",row.id);
                                PostRequest("/mainFrame/trainWeb/Course/addVideoTask",function(data) {

                                    if (data["result"] == "success") {
                                        me.getTasksList()
                                    } else {
                                        window.top.OpenMsgDlg(data["param"]);
                                    }
                                },data,true,null,false,false);
                           },g_param);

                        }else if(res.type == 'examinationtask'){
                            g_param["taskId"] = row.id;
                            g_param["courseId"] = me.courseId;
                            g_param["ifCourseSimple"] = true;
                            
							window.top.OpenTaskExaminationDlg(function(data) {

								data["courseId"]=me.courseId;
								data["type"]=param["type"];
								data["taskId"] = row.id;
							 	PostRequest("/mainFrame/trainWeb/Course/updateCourseTask",function(data) {

                                    if (data["result"] == "success") {
                                        me.getTasksList()
                                    } else {
                                        window.top.OpenMsgDlg(data["param"]);
                                    }
                                },data);
                            },g_param);
                            
                        }else if(res.type == 'execisetask'){

                            window.top.OpenTaskExeciseDlg(function(data) {

                                data["id"]=me.courseId;
                                data["taskId"] = row.id;

                                PostRequest("/mainFrame/trainWeb/saveOrUpdateExeciseTask",function(data) {

                                    if (data["result"] == "success") {
                                        me.getTasksList()
                                    } else {
                                        window.top.OpenMsgDlg(data["param"]);
                                    }
                                },data);
                            },g_param);
                            
                        }else if(res.type == 'Questionnairetask'){
                            g_param["taskId"] = row.id;
                            g_param["courseId"] = me.courseId;	
                            g_param["ifCourseSimple"] = true
						 
							window.top.OpenTaskQuestinnaireDlg(function(data) {
								 
								data["courseId"]=me.courseId;
								data["type"]=g_param["type"];
								data["taskId"] = row.id;
							 	PostRequest("/mainFrame/trainWeb/Course/updateCourseTask",function(data) {

                                    if (data["result"] == "success") {
                                        me.getTasksList()
                                    } else {
                                        window.top.OpenMsgDlg(data["param"]);
                                    }
                                },data);
                            },g_param);
                                                        
                        }else if(res.type == 'offlinetask'){
                            g_param["taskId"] = row.id;
                            g_param["courseId"] = me.courseId;
                            window.top.openTaskModalDlg(function(data) {
                                
                                data=JSON.parse(data);
                                data["courseId"] = me.courseId;
                                data["teachers"] = JSON.stringify(data["teachers"]);
                                data["refTask"] = JSON.stringify(data["refTask"]);
                                PostRequest("/mainFrame/trainWeb/Course/addOfflineTask",function(data) {

                                    if (data["result"] == "success") {
                                        me.getTasksList()
                                    } else {
                                        window.top.OpenMsgDlg(data["param"]);
                                    }
                                },data);
                            },g_param);
                            
                        }else if(res.type == 'wordtask'){
                            window.top.OpenTaskWordDlg(function(data) {

                                data.append("courseid",me.courseId);
                                data.append("id",row.id);
                                data.append("type",g_param["type"]);
                                PostRequest("/mainFrame/trainWeb/Course/addWordTask",function(data) {

                                    if (data["result"] == "success") {
                                        me.getTasksList()
                                    } else {
                                        window.top.OpenMsgDlg(data["param"]);
                                    }
                                },data,true,null,false,false);									 
							},g_param);
                            
                        }else if(res.type == 'simtraintask'){
                            
                            //读取试卷列表
                            PostRequest("/mainFrame/trainWeb/getAllExamTask", function(data){
                                if(!IsNull(data["result"])){
                                    window.top.OpenMsgDlg(data["param"]);
                                    return;
                                }
                                var plist=data["data"];
                                if(plist.length>0){
                                    
                                    for(var i=0; i<plist.length;i++){
                                        var ti=plist[i];
                                        var json={"id":ti.id,"name":ti.name };
                                        g_param["paperList"].push(json);
                                    }
                                    window.top.OpenSimTrainTaskDlg(function(data) {

                                        data["courseId"]=me.courseId;
                                        var param=data;
                                        //调用远程接口发布考试
                                        PostRequest("/mainFrame/trainWeb/saveOrUpdateSimTrainTask",function(data) {

                                                if (data["result"] == "success") {
                                                    me.getTasksList()
                                                } else {
                                                    window.top.OpenMsgDlg(data["param"]);
                                                }
                                            },param);
                                        
                                    },g_param);//传入课程id
                                }else{
                                    window.top.OpenMsgDlg(""+getLanguage("auto_2208")+"");
                                }

                            },{"courseId":me.courseId});
                        
                        }else if(res.type == 'virtualtask'){
                            g_param["taskId"] = row.id;
                            g_param["courseId"] = me.courseId;

                            window.top.openVirtualTask(function(data) {
                                
                                data=JSON.parse(data);
                                data["courseId"]=me.courseId;
                                PostRequest("/mainFrame/trainWeb/Course/saveOrUpdateVirtualTask",function(data) {

                                    if (data["result"] == "success") {
                                        me.getTasksList()
                                    } else {
                                        window.top.OpenMsgDlg(data["param"]);
                                    }
                                },data);
                            },g_param);
                            
                        }else if(res.type == 'otstraintask' || res.type == 'otstraintaskpractice'){
                            if(g_param["type"] == 'otstraintaskpractice'){
                                g_param["fromTaskType"] = 'otsTrainPractice'
                            }

                            window.top.OpenOTSTrainDlg(function(data) {
                                data["taskId"] = row.id;

                                PostRequest("/mainFrame/trainWeb/Course/saveOrUpdateOTSTrainTask",function(data) {
                                    if (data["result"] == "success") {
                                        me.getTasksList()
                                    } else {
                                        window.top.OpenMsgDlg(data["param"]);
                                    }
                                },data);
                                
                            },g_param);

                        }else if(res.type == 'trainPanoTask'){
                            let paramData = {
                                courseId: me.courseId,
                                taskId : row.id,
                            }
                            window.top.OpenPanoTrainDlg(function(data) {
                                me.getTasksList()
                            },{...paramData, ...g_param})
                        }

                    },param);

                },
                getBasicInfo(){
                    let me = this
                    ShowLoading();
                    PostRequest("/mainFrame/trainWeb/Course/basicinfo",function(res){
                        HidenLoading();
                        if(res.result !== 'success' && res.param){
                            me.$message.error(res.param)
                        }else{
                            me.basicForm = {
                                ...res,
                                isopen:Number(res.isOpen),
                                isCommon:Number(res.isCommon),
                                isflowTaskOrder:Number(res.isflowTaskOrder),
                                reviewer:res.directDeal?.map(el=>{return el.name}).join(';'),
                            }
                            $('#courseSimple_starttime').val(res.starttime)
                            $('#courseSimple_endtime').val(res.endtime)
                            me.imgUrl = res.fileUrl
                        }
                    },{id:me.courseId});
                },
                handleRowClick(row,type){
                    
                    let selected = type == 'student' ? this.studentSelection.filter(el=>{return el.id == row.id}) : this.selection.filter(el=>{return el.id == row.id})
                    if (!selected.length) {
                        if(type == 'student'){
                            this.studentSelection.push(row)
                            this.$refs.studentTable.toggleRowSelection(row, true);
                        }else{
                            this.selection.push(row)
                            this.$refs.courseTasksTable.toggleRowSelection(row, true);
                        }
                    } else {
                        let filteredArray = []

                        if(type == 'student'){
                            this.$refs.studentTable.toggleRowSelection(row, false);
                            filteredArray = this.studentSelection.filter(item => item.id !== row.id);
                            this.studentSelection = filteredArray
                        }else{
                            this.$refs.courseTasksTable.toggleRowSelection(row, false);
                            filteredArray = this.selection.filter(item => item.id !== row.id);
                            this.selection = filteredArray
                        }
                        
                    }
                },
                onSubmitFirst(){
                    let _this = this

                    this.basicForm.endtime = $('#courseSimple_endtime').val()
                    this.basicForm.starttime = $('#courseSimple_starttime').val()
                    console.log('this.basicForm',this.basicForm);

                    if(this.basicForm.endtime && this.basicForm.starttime && this.basicForm.endtime < this.basicForm.starttime){
                        this.$message.warning(''+getLanguage('auto_2037'))
                        return
                    }
            
                    return new Promise((resolve, reject) => {
                        _this.$refs.basicForm.validate(valid => {
                            if (valid) {
                                var formData = new FormData();
                                formData.append("token",sGet('token'));

                                Object.keys(_this.basicForm).forEach(key=>{
                                    if(key == 'directDeal'){
                                        formData.append(key,JSON.stringify(_this.basicForm[key]) );
                                    }else{
                                        formData.append(key,_this.basicForm[key]);

                                    }
                                })
                                if(!_this.firstStepLocked){
                                    ShowLoading();
                                    var postParm={
                                        src:'/mainFrame/trainWeb/addOrEditCourse',
                                        data : formData,
                                        processData: false, 
                                        contentType: false,  
                                        callback:function(data) {
                                            HidenLoading();
                                            if (data.result == "success") {
                                                _this.firstStepLocked = true
                                                _this.courseId = JSON.parse(data.param).courseID
                                                sessionStorage.setItem('courseIdSimple',_this.courseId)
                                                _this.$message.success(getLanguage('auto_1761'))
                                                resolve()
                                            }else if(data.result !== "success" && data.param){
                                                _this.$message.error(data.param)
                                            
                                            }
                                        },
                                    };
                                    PostRequestPlugin(postParm);
                                }else{
                                    formData.append("id",_this.courseId);
                                    formData.append("isOpen",_this.basicForm.isopen);
                                    ShowLoading();
                                    var postParm={
                                        src:'/mainFrame/trainWeb/addOrEditCourse',
                                        data : formData,
                                        processData: false, 
                                        contentType: false,  
                                        callback:function(data) {
                                            HidenLoading();
                                            if (data.result == "success") {
                                                _this.$message.success(getLanguage('auto_1761'))
                                                resolve()
                                            }else if(data.result !== "success" && data.param){
                                                _this.$message.error(data.param)
                                            
                                            }
                                        },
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
                toNext(step,type){
                   
                    if(this.currentStep == 0){
                        this.onSubmitFirst().then((data)=>{
                            this.currentStep = type == 'left' ? step : type == 'next' ? Number(step) + 1 : Number(step) -1 
                            this.getTasksList()

                        }).catch(e=>{
                            this.$message.warning(getLanguage('x_0420'))
                            return
                        })
                    }else if(this.currentStep == 1){
                        this.currentStep = type == 'left' ? step : type == 'next' ? Number(step) + 1 : Number(step) -1 
                        if(type == 'pre'){
                            this.getBasicInfo()
                        }else{
                            this.getStudentsList()
                        }

                    }else if(this.currentStep == 2){
                        this.currentStep = type == 'left' ? step : this.currentStep-1
                        this.getTasksList()
                    }
                    

                },
                openReviewerDialog(){
                    let me = this
                    let idArray = this.basicForm.directDeal.map(e=>{ return e.id})
                    let nameArray = this.basicForm.directDeal.map(e=>{return e.name})
                    window.top.OpenselecteEmployee(
                        function (data) {
                            $.each(data, function (i, v) {
                                me.basicForm.directDeal = data;
                                me.basicForm.reviewer = data.map(e=>{return e.name}).join(';');
                            });
                        },{},true,idArray,nameArray,[])
                },
                openPlanDialog(){
                    let me = this
                    window.top.OpenselecteTrainPaln(function(data) {
                        me.basicForm.planid = data.id
                        me.basicForm.planname = data.name

                        if(IsNull(me.basicForm.lecturerNames) && !IsNull(me.basicForm.lecturerids)){
                            me.basicForm.lecturerNames = data.trainTearcher
                            me.basicForm.lecturerids = data.teacherIds
                        }
                    });
                },
                openTypeDialog(){
                    let me = this

                    window.top.OpenselectCommonTree(function(data) {
                        me.basicForm.type = data.name
                        me.basicForm.typeid = data.id

                        },{
                        url : "/mainFrame/trainWeb/queryTypeTree",
                        rootid : 2
                    });
                },
                changeCourseTime(){
                    this.basicForm.starttime = this.basicForm.daterange[0]
                    this.basicForm.endtime = this.basicForm.daterange[1]
                },
                changeIsOpen(){
                    let me = this
                    if(me.basicForm.isopen == 0){
                        return
                    }
                    SendRequest("/mainFrame/workflow/queryWfByType",function(data) { 
                        me.basicForm.wfid = data.id
                        me.basicForm.wf = data.name+ " "+getLanguage("auto_1219")+":" + data.wfVersion

                    }, {"type":"ApplyAddCourseTable" });
                },
                openWfDialog(){
                    let me = this
                    window.top.OpenselectWorkFlowDlg(function(data){
                        me.basicForm.wfid = data.id
                        me.basicForm.wf = data.name+ " "+getLanguage("auto_1219")+":" + data.wfVersion

                    },{id:'ApplyAddCourseTable'});
                },
                openTeacherDialog(){
                    let me = this
                    const ids = this.basicForm.lecturerids.split("##")
                    const names = this.basicForm.lecturerNames.split(",")

                    window.top.openMulSelecteTeacher(function(data) {
                        if(!data){
                            me.basicForm.lecturerids = ''
                            me.basicForm.lecturerNames = ''
                            let arr = {}
                            ids.map((val,index)=>{
                                names.map((_e,indey)=>{
                                    if(val!='' && _e!='' && index==indey){
                                        arr[val]={
                                            id:val,
                                            name:_e
                                        }
                                    }
                                })
                            })
                            return arr
                        }
                        me.basicForm.lecturerids = data.map(el=>{return el.id}).join('##')
                        me.basicForm.lecturerNames = data.map(el=>{return el.name}).join(',')

                    });
                },
                turnToPano(row){
                    let isJsp = 'addItem_false'
					parent.AddItem("trainPractice/index.html#/trainManage/"+row.id+"/panoTrain/"+isJsp, ""+row.name+"" , false);
                },
                clearReview(item1,item2){
                    this.basicForm[item1] = ''
                    this.basicForm[item2] = ''
                    if(item2 == 'directDeal'){
                        this.basicForm.directDeal = []
                    }
                },
                handleSelectionChange(selection,type){
                    if(type == 'student'){
                        this.studentSelection = selection
                    }else{
                        this.selection = selection                   
                    }
                },
                rowClassName({ rowIndex }) {
					return rowIndex % 2 === 0 ? 'even-row' : 'odd-row';
				},
                handleSizeChange(val,type){
                    if(type == 'student'){
                        this.pageSize2 = val
                        this.getStudentsList()
                    }else{
                        this.pageSize = val
                        this.getTasksList()
                    }
                },
                checkIntegerInput(e){
                    let a = e.key.replace(/[+\-^e]/g, ''); //限制输入+-符号和小数点
                    if (!a || e.shiftKey ) { e.preventDefault(); }
                },
                handleCurrentChange(val,type){

                    if(type == 'student'){
                        this.pageIndex2 = val
                        this.getStudentsList()
                    }else{
                        this.pageIndex = val
                        this.getTasksList()
                    }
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
			}
        })
        
    
        $('.date-picker').datetimepicker({
            format: "YYYY-MM-DD HH:mm",
            locale: getDatepickerLanguageType()
        });
        //课程任务添加
        $.contextMenu({
            trigger : 'left', 
            selector : '#addTasksBtn',
            build : function($trigger, e) {

                var itemsAry = {
                    _1:{ name : "SCORM"+getLanguage("z_0008")+""},
                    _2:{ name : ""+getLanguage("videotask")},
                    _3:{ name : ""+getLanguage("z_0009")},
                    _4:{ name : ""+getLanguage("z_0010")},
                    _5:{ name : ""+getLanguage("4000_00")},
                    _6:{ name : ""+getLanguage("offlinetask")},
                    _7:{ name : ""+getLanguage("virtualtask")},
                    _8:{ name : ""+getLanguage("simtraintask")},
                    _9:{ name : ""+getLanguage("execisetask")},
                    // _10:{ name : ""+getLanguage("virtualtask")},
                    _11:{ name : ""+getLanguage("otstraintask")},
                    _12:{ name : ""+getLanguage("otstraintaskpractice")},
                    _13:{ name : ""+getLanguage("h_panoTrain")},
                };
                return {
                    callback : function(key, options) {
                        
                        var paramData={"courseId":courseSimpleVue.courseId}
                        
                        if (key == "_2") {/* 视频*/
                            window.top.OpenTaskVideoDlg(function(data) {
                                data.append("courseid",courseSimpleVue.courseId)
                                PostRequest("/mainFrame/trainWeb/Course/addVideoTask",function(data) {

                                    if (data["result"] == "success") {
                                        courseSimpleVue.getTasksList()
                                    } else {
                                        window.top.OpenMsgDlg(data["param"]);
                                    }
                                },data,true,null,false,false);
                                
                            },paramData);
                            
                        }
                        if (key == "_1") {/* scorm课件*/

                            window.top.OpenTaskDocDlg(function(data) {
                                data.append("courseid",courseSimpleVue.courseId)
                                
                                PostRequest("/mainFrame/trainWeb/Course/addDocTask",function(data) {
                                    
                                    if (data["result"] == "success") {
                                        courseSimpleVue.getTasksList() 
                                    } else {
                                        window.top.OpenMsgDlg(data["param"]);
                                    }
                                },data,true,null,false,false);

                            },paramData);
                        }
                        if (key == "_3") { /* 考试 */

                            window.top.OpenTaskExaminationDlg(function(data) {

                                data["id"]=courseSimpleVue.courseId;
                                PostRequest("/mainFrame/trainWeb/Course/addExaminationTask",function(data) {

                                    if (data["result"] == "success") {
                                        courseSimpleVue.getTasksList();
                                    } else {
                                        window.top.OpenMsgDlg(data["param"]);
                                    }
                                },data);
                            },{"courseId":courseSimpleVue.courseId,"ifCourseSimple":true}); 
                        } 
                        if (key == "_5") { /* 问卷 */

                            window.top.OpenTaskQuestinnaireDlg(function(data) {

                                data["id"]=courseSimpleVue.courseId;
                                PostRequest("/mainFrame/trainWeb/Course/addQuestionnaireTask",function(data) {

                                    if (data["result"] == "success") {
                                        courseSimpleVue.getTasksList();
                                    } else {
                                        window.top.OpenMsgDlg(data["param"]);
                                    }
                                },data);
                                        
                            },{"courseId":courseSimpleVue.courseId,"ifCourseSimple":true});
                        } 
                        if (key == "_4") { /* 文档 */

                            window.top.OpenTaskWordDlg(function(data) {
                                
                                data.append("courseid",courseSimpleVue.courseId);
                                PostRequest("/mainFrame/trainWeb/Course/addWordTask",function(data) {

                                    if (data["result"] == "success") {
                                        courseSimpleVue.getTasksList() 
                                    } else {
                                        window.top.OpenMsgDlg(data["param"]);
                                    }
                                },data,true,null,false,false);
                                
                            },paramData);//传入课程id
                        }
                        if (key == "_6") { /* 线下任务 */
                            paramData["url"]="/mainFrame/trainWeb/course/control/addOfflineTask.jsp";
                            //查询所有的教师集合
                            PostRequest("/mainFrame/trainWeb/Course/queryCourseTeachers",function(data0) {
                                param={tTime:0,weight:0,'refTask':{id:"",name:""},"mustDone":true,"id":"","name":"","allScore":"","passRate":"","profile":"","startTime":"","endTime":"","trainRequirements":"","finishType":"1","rate":"0","markMode":"1"};
                                param = Object.assign(data0,param );
                                window.top.openTaskModalDlg(function(data) {
                                    data=JSON.parse(data);
                                    data["courseId"]=courseSimpleVue.courseId;
                                    data["teachers"]=JSON.stringify(data["teachers"]);
                                    data.refTask=JSON.stringify(data.refTask)
                                    PostRequest("/mainFrame/trainWeb/Course/addOfflineTask",
                                            function(data) {
                                                if (data["result"] == "success") {
                                                    courseSimpleVue.getTasksList();
                                                } else {
                                                    window.top.OpenMsgDlg(data["param"]);
                                                }
                                            },data);
                                },param);

                            },paramData);
                        }
                        if (key == "_7") { /* 半实物仿真 */
                            window.top.openVirtualTask(function(data) {
                                data=JSON.parse(data);
                                data["courseId"]=courseSimpleVue.courseId;
                                PostRequest("/mainFrame/trainWeb/Course/saveOrUpdateVirtualTask",
                                    function(data) {

                                        if (data["result"] == "success") {
                                            courseSimpleVue.getTasksList();

                                        } else {
                                            window.top.OpenMsgDlg(data["param"]);
                                        }
                                    },data);
                            });//传入课程id
                        }
                        if (key == "_8") { /*仿真实训 */

                            PostRequest("/mainFrame/trainWeb/getAllExamTask", function(data){
                                HidenLoading();
                                if(!IsNull(data["result"])){
                                    window.top.OpenMsgDlg(data["param"]);
                                    return;
                                }
                                var plist=data["data"];
                                if(plist.length>0){
                                    
                                    var simTrainParam={"mustDone":true,"passRate":60,"id":"","title":"","profile":"","examinationTime":5,"paperList":[],"finishType":"1","trainRequirements":""};
                                    for(var i=0; i<plist.length;i++){
                                        var ti=plist[i];
                                        var json={"id":ti.id,"name":ti.name };
                                        simTrainParam["paperList"].push(json);
                                    }
                                    window.top.OpenSimTrainTaskDlg(function(data) {
                                        data["courseId"]=courseSimpleVue.courseId;
                                        var param=data;
                                        //调用远程接口发布考试
                                        PostRequest("/mainFrame/trainWeb/saveOrUpdateSimTrainTask",
                                            function(data) {

                                                if (data["result"] == "success") {
                                                    courseSimpleVue.getTasksList();

                                                } else {
                                                    window.top.OpenMsgDlg(data["param"]);
                                                }
                                            },param);
                                        
                                    },simTrainParam);//传入课程id
                                }else{
                                    
                                    window.top.OpenMsgDlg(""+getLanguage("auto_2208")+"");
                                }

                                
                            },{"courseId":courseSimpleVue.courseId});

                        }/* 仿真实训 */
                        if (key == "_9") { /*练习 */
                            //每次调用重新读取试卷
                            PostRequest("/mainFrame/trainWeb/Course/selectPapers", function(data){
                                var tilist=data["child"];
                                var execiseParam={"mustDone":false,"id":"","title":"","profile":"","needsign":"0","paperList":[],"finishType":"1","trainRequirements":"","state":"0"};
                                //试卷数量为0则不可创建
                                if(tilist.length>0){
                                    for(var i=0; i<tilist.length;i++)
                                    {
                                        var ti=tilist[i];
                                        var json={"id":ti.id,"name":ti.name };
                                        execiseParam["paperList"].push(json);
                                    }
                                    //打开练习创建表单
                                    window.top.OpenTaskExeciseDlg(function(data) {
                                        data["id"]=courseSimpleVue.courseId;
                                        data["examType"]="execise";
                                        PostRequest("/mainFrame/trainWeb/saveOrUpdateExeciseTask",
                                                function(data) {

                                                    if (data["result"] == "success") {
                                                        courseSimpleVue.getTasksList();

                                                    } else {
                                                        window.top.OpenMsgDlg(data["param"]);
                                                    }
                                                },data);
                                    },execiseParam); //传入课程id
                                }else{
                                    
                                    window.top.OpenMsgDlg(""+getLanguage("auto_2210")+"");
                                }

                                
                            },{"courseId":courseSimpleVue.courseId});
                        }/* 练习*/
                        else if (key == "_10") {
                            //读取云培训主机列表
                            PostRequest("/mainFrame/Remote/selRemoteNode", function(remode_data){
                                window.top.OpenTaskOTSExamDlg(function(callback_data) {
                                    callback_data.courseid=courseSimpleVue.courseId;
                                    callback_data.token=sGet("token");
                                    PostRequest("/mainFrame/trainWeb/Course/addTask",
                                            function (data) {

                                            if (data["result"] == "success") {
                                                courseSimpleVue.getTasksList()

                                            } else {
                                                window.top.OpenMsgDlg(data["param"]);
                                            }
                                        }, {data:JSON.stringify(callback_data)});
                                    
                                },{...paramData,...remode_data});
                            });
                        }/* OTS考试*/
                        else if (key == "_11" || key == "_12") { /* OTS培训*/
                            let fromTaskType = key === "_12" ?'otsTrainPractice':''
                            window.top.OpenOTSTrainDlg(function(data) {
                                
                                PostRequest("/mainFrame/trainWeb/Course/saveOrUpdateOTSTrainTask ",function(data) {
                                        if (data["result"] == "success") {
                                            courseSimpleVue.getTasksList() 
                                        } else {
                                            window.top.OpenMsgDlg(data["param"]);
                                        }
                                },data);
                                
                            },{...paramData,fromTaskType});
                        }/* OTS培训*/
                        else if(key == '_13'){
                            paramData.taskId = null
                            window.top.OpenPanoTrainDlg(function(data) {
                                courseSimpleVue.getTasksList()
                            },{...paramData})
                        }
                    },
                    items : itemsAry

                };
            }
        });
        
        $.contextMenu({
            trigger : 'left', 
            selector : '#addMemberBtn',
            build : function($trigger, e) {

                var itemsAry = {
                    _1:{ name : ""+getLanguage("4000_25")},
                    _2:{ name : ""+getLanguage("4000_26")},
                    _3:{ name : ""+getLanguage("3000_38")},
                    _4:{ name : ""+getLanguage("auto_1695")},
                    _5:{ name : ""+getLanguage("auto_2163")},
                };
                return {
                    callback : function(key, options) {
                        if (key == "_1") {

                            window.top.OpenselecteEmployee(function(data) {

                                var param = {
                                    "datas" : JSON.stringify(data),
                                    "id" : courseSimpleVue.courseId
                                };
                                PostRequest("/mainFrame/trainWeb/Course/addMember",
                                function(data) {
                                    if (data["result"] == 'Failed') {
                                        OpenMsgDlg(data["param"]);

                                    } else {
                                        courseSimpleVue.getStudentsList();
                                    }
                                }, param);
                            });
                        }
                        if (key == "_2") {
                            window.top.OpenSelecteMulDep(function(data) {

                                var param = {
                                    "department_ids" : JSON.stringify(data),//多选添加，数组后台解析
                                    "id" : courseSimpleVue.courseId
                                };
                                PostRequest("/mainFrame/trainWeb/Course/addMember_Department",
                                    function(data) {
                                        if (data["result"] == 'Failed') {
                                            OpenMsgDlg(data["param"]);
                                        } else {
                                            courseSimpleVue.getStudentsList();
                                        }
                                }, param);
                            });

                        }
                        if (key == "_3") {

                            window.top.OpenselecteQuarters(function(data) {
                                    
                                if(data.length == 0) {
                                    return;
                                } 
                                var param = {
                                    "datas" : JSON.stringify(data),
                                    "id" : courseSimpleVue.courseId
                                };
                                
                                PostRequest( "/mainFrame/trainWeb/Course/addquartersMember",
                                    function(data) {
                                        if (data["result"] == 'Failed') {
                                            OpenMsgDlg(data["param"]);

                                        } else {
                                            courseSimpleVue.getStudentsList()
                                        }
                                }, param);
                            }, {"isMult":"1" });

                        }
                        if (key == "_4") {

                            window.top.OpenselecteVisitor(function(data) {

                                var param = {
                                    "datas" : JSON.stringify(data),
                                    "id" : courseSimpleVue.courseId
                                };
                                PostRequest("/mainFrame/trainWeb/Course/addMember_Visitor",
                                    function(data) {
                                        if (data["result"] == 'Failed') {
                                            OpenMsgDlg(data["param"]);
                                        } else {
                                            courseSimpleVue.getStudentsList();
                                        }
                                }, param);
                            });
                        }
                        if (key == "_5") {
                            window.top.OpenSelecteMulVisitorCompany(function(data) {

                                var param = {
                                    "department_ids" : JSON.stringify(data),//多选添加，数组后台解析
                                    "id" : courseSimpleVue.courseId
                                };
                                PostRequest("/mainFrame/trainWeb/Course/addMember_Company",
                                    function(data) {
                                        if (data["result"] == 'Failed') {
                                            OpenMsgDlg(data["param"]);
                                        } else {

                                            courseSimpleVue.getStudentsList();
                                        }
                                }, param);
                            });

                        }

                    },
                    items : itemsAry

                };
            }
        });
        

        taskblockDlg = $("#taskblockDom").dialog({
            autoOpen : false,
            width : 600,
            modal : true,
            appendTo : "form",
            resizable : true,
            title : '',
            buttons : [{
                        text : "<spring:message code='0000_ok'/>",
                        "class" : "btn btn-primary btn-minier",
                        click : function() {

                            let param = {
                                "name" : courseSimpleVue.blockForm.blockName,
                                "courseTaskid" : courseSimpleVue.courseId
                            };
                            if ($("#taskblockDom").dialog("option", "title") == ''+getLanguage('0000_title_edit')) {
                                param["id"] =  courseSimpleVue.blockForm.rowid
                            }

                            PostRequest( "/mainFrame/trainWeb/Course/addorEditBlock", function(data) {

                                if (data["result"] == "success") {
                                    courseSimpleVue.getTasksList()
                                    taskblockDlg.dialog("close");
                                    courseSimpleVue.blockForm={
                                        blockName:'',
                                        courseId:''
                                    }
                                } else {
                                    OpenMsgDlg(data["param"]);
                                }
                            }, param);
                        }
                    },{
                        text : "<spring:message code='0000_cancle'/>",
                        "class" : "btn btn-default btn-minier",
                        click : function() {
                            taskblockDlg.dialog("close");
                        }
                    } ],
            close : function() {
                taskblockDlg.dialog("close");
            }
        });
					
    

	});

</script>

<script type="text/javascript" language="javascript">
	$(function () {
		let domNode = $(".courseSimplePageBodyDom")[0]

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