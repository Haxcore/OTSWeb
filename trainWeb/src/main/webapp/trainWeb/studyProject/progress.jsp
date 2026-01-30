<%@ page language="java" contentType="text/html; charset=utf-8"
	pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title></title>
	<link rel="stylesheet" href="/mainFrame/trainWeb/css/eui.css" type="text/css" />
	<link rel="stylesheet" href="./index.css" type="text/css" />
    <style>
    body,.two-layout-right {
        background: #f1f3f8 !important;
    }
    html::-webkit-scrollbar {
        width: 6px;
    }
    html::-webkit-scrollbar-track {
        background-color: #f1f1f1;
    }
    html::-webkit-scrollbar-thumb {
        background-color: rgb(204, 202, 202);
        border-radius: 6px;
    }
    .el-input-group__append{
        padding: 0 10px !important;
    }
    .el-form-item__content .el-input-group{
        vertical-align: middle !important;
    }
    .el-button--mini, .el-button--mini.is-round{
        padding: 5px 15px !important;
    }
    .el-tag--mini {
        height: 23px !important;
        line-height: 21px !important;
    }
    .el-table__body-wrapper::-webkit-scrollbar {
        width: 8px;
    }

    .el-table__body-wrapper::-webkit-scrollbar-thumb {
        background-color: #cccccc;
        border-radius: 4px;
    }

    .el-table__body-wrapper::-webkit-scrollbar-track {
        background-color: #f1f1f1;
    }
    </style>
</head>
<body>
<form class="safetyPerson_container">
    <%@ include file="../../commonResource/jsp/head.jsp"%>
	<script type="text/javascript" src="/mainFrame/trainWeb/css/eui.js"></script>
    <script type="text/javascript" src="/mainFrame/commonResource/js/element-ui/locale/en.js"></script>
    <div id="pagesWrap">
		<two-layout v-on:resize-func = "resize">
			<template  v-slot:left>
	      		<div style="width: 100%;height:100%;overflow: hidden;padding-left: 10px;min-height: 97vh;">
                    
                    <div class="left_title between" :class="{ activeTAB: activeTab === 'mainLine'}" @click="changeTab('mainLine')">
                        <span style="padding-left:8px ;">{{y_0006}}</span>
                        <el-icon class="el-icon-arrow-right"></el-icon>
                    </div>
                    <div class="left_list" >
                        <div class="projectname_left"  
                            :class="{ activeTAB: activeTab === 'secondLine'}"
                            @click="changeTab('secondLine','main')"
                            style="padding-left:25px;">
                            <span class="mainline">{{y_0007}}</span>{{info.name}}
                        </div>
                        <ul>
                            <li v-for="(item,index) in info.workflows" :key="item.id" 
                                :roundId="item.id"
                                :class="{ activeTAB: activeTab === item.id}" 
                                @click="changeTab(item.id,item.id,item.id)"
                                style="padding-left:25px;">
                                {{item.name}}
                            </li>
                        </ul>
                    </div>
	    		</div>
	   		</template>
	       	<template  v-slot:right> 
                <div style="margin-top: 12px;">
                    <div v-if="activeTab === 'mainLine'">
                        <div class="right_top">
                            <div class="between">
                                <div class="outline" style="cursor: pointer;">{{info.name}}</div>
                            </div>
                            <div>
                                <el-row :gutter="20">
                                    <el-col :span="12" > <div class="colitem"><spring:message code="y_0202"/>：{{info.type}}</div> </el-col>
                                    <el-col :span="12" > <div class="colitem"><spring:message code="y_0008"/>：{{info.totalNum}}</div> </el-col>
                                </el-row>
                                <el-row :gutter="20">
                                    <el-col :span="12" > <div class="colitem"><spring:message code="0000_starttime"/>：{{info.startTime}}</div> </el-col>
                                    <el-col :span="12" > <div class="colitem"><spring:message code="y_0009"/>：{{info.participateNum}}（{{info.participateRate}}%）</div> </el-col>
                                </el-row>
                                <el-row :gutter="20">
                                    <el-col :span="12" > <div class="colitem"><spring:message code="0000_endtime"/>：{{info.endTime}}</div> </el-col>
                                    <el-col :span="12" > <div class="colitem"><spring:message code="y_0010"/>：{{info.completeNum}}（{{info.completeRate}}%）</div> </el-col>
                                </el-row>
                            </div>
                            
                        </div>
                        <div class="right_main">
                            <div class="main_title" v-if="isCompetition"> <spring:message code="y_0200"/> </div>
                            <div class="main_title" v-if="!isCompetition"><spring:message code="z_0590"/></div>
                            <div v-for="(item,index) in info.workflows" :key="index">
                                <div class="stage_nav" >
                                    <div class="stage_top">
                                        <div class="between">
                                            <span style="font-size: 15px;color:#232325">{{item.title}}</span>
                                        </div>
                                        <div style="margin-top: 10px;">
                                            <span style="display: inline-flex;align-items: center;">
                                                <span> {{y_0011}} </span>
                                                <el-tooltip class="item" effect="dark" :content="enterTip" placement="top">
                                                    <i class="el-icon-question" style="color: #ff9900"></i>
                                                </el-tooltip>
                                                <span>：{{item.enterNum}}</span>
                                                
                                            </span>
                                            <span style="padding-left:15px;display: inline-flex;align-items: center;">
                                                <span>{{y_0012}}</span>
                                                <el-tooltip class="item" effect="dark" :content="finishTip" placement="top">
                                                    <i class="el-icon-question" style="color: #ff9900"></i>
                                                </el-tooltip>
                                                <span>：{{item.completeNum}}</span>
                                                
                                            </span>
                                            <span style="padding-left:15px;display: inline-flex;align-items: center;">
                                                <span>{{y_0014}}</span>
                                                <el-tooltip class="item" effect="dark" content="<spring:message code='x_0634'/>" placement="top">
                                                    <i class="el-icon-question" style="color: #ff9900"></i>
                                                </el-tooltip>
                                                <span style="padding-right: 5px;">：{{item.completeRate}}%</span>
                                                
                                            </span> 
                                        </div>
                                    </div>
                                   
                                    <el-row :gutter="20" style="padding:20px ;">
                                        <el-col :span="8" v-for="(nav,indey) in item.tasks" :key="indey">
                                            <div class="main_card" style="height: 120px;">
                                                <div style="margin-bottom:12px ;display: flex;align-items: center;">
                                                    <span class="type_tag type_course" v-show="nav.type == 0"><spring:message code="4000_30"/></span>
                                                    <span class="type_tag type_exam" v-show="nav.type == 1"><spring:message code="c_0007"/></span>
                                                    <span class="type_tag type_questionaire" v-show="nav.type == 2"><spring:message code="Questionnairetask"/></span> 
                                                    <span class="children_name">{{nav.name }}</span>
                                                    <span v-if="nav.required" class="required"><spring:message code="y_0015"/></span>
                                                </div>
                                                <div class="carditem">
                                                    {{y_0012}}：{{nav.completeNum}}
                                                </div>
                                                <div class="carditem" style="display: flex;align-items: center;">
                                                    {{y_0018}}：
                                                    <el-progress style="width: 60%;display: flex;align-items: center;" :percentage="nav.completeRate" :stroke-width="strokeWidth"></el-progress>
                                                </div>
                                            </div>
                                            
                                        </el-col>
                                    </el-row>
                                </div>
                                <div style="display: flex;justify-content: center;">
                                    <img src="/mainFrame/trainWeb/img/down.svg" alt="" style="height: 15px;">
                                </div>
                            </div>
                            <div class="flowStart" style="margin-top: 20px;" v-if="isCompetition"><spring:message code="y_0201"/></div>
                            <div class="flowStart" style="margin-top: 20px;" v-if="!isCompetition"><spring:message code="z_0598"/></div>

                        </div>
                    </div>
                    <div v-else>
                        <renderprocesstable 
                            :labellist="paramLabel" 
                            :type="activeTab"
                            :roundid ="roundId"
                            ref="childComponent" 
                        ></renderprocesstable>
                    </div>
                   
                </div>

	   		</template>
	   	</two-layout>
	</div>
   
    <!-- 表格模板 -->
    <template id="processtabletemplete"> 
        <ul class="content">
            <el-form :model="filterForm" :inline="true">
                <el-form-item label="<spring:message code='auto_1763'/>">
                    <div @click="selectPart('employ')">
                        <el-input v-model="filterForm.employnames" readonly placeholder="<spring:message code='auto_626'/>">
                            <template #append>
                               <img src="/mainFrame/trainWeb/img/select_icon.svg" alt="" width="18">
                            </template>
                        </el-input>
                    </div>
                </el-form-item>
                <el-form-item label="<spring:message code='z_0555'/>">
                    <div @click="selectPart('deps')">
                        <el-input v-model="filterForm.depname" readonly placeholder="<spring:message code='auto_626'/>">
                            <template #append>
                               <img src="/mainFrame/trainWeb/img/select_icon.svg" alt="" width="18">
                            </template>
                        </el-input>
                    </div>
                </el-form-item>
                <el-form-item label="<spring:message code='auto_1694'/>">
                    <div @click="selectPart('crees')">
                        <el-input v-model="filterForm.creename" readonly placeholder="<spring:message code='auto_626'/>">
                            <template #append>
                                <img src="/mainFrame/trainWeb/img/select_icon.svg" alt="" width="18">
                            </template>
                        </el-input>
                    </div>
                </el-form-item>
                <el-form-item >
                    <el-button type="primary" size="mini" @click="fetchData('blur')"><spring:message code='0000_query'/></el-button>
                    <el-button  size="mini" @click="clear('all')"><spring:message code='0000_clear'/></el-button>
                </el-form-item>
                
            </el-form>
            <el-table 
                :data="commonList" 
                :height="tableHeight"
                :scroll="{ x: '100%', y: tableHeight }"
                style="width: 100%" border
                :header-cell-style="{color:'#5b5b5b'}">

                <el-table-column label="<spring:message code='4000_15'/>" type="index" width="70"></el-table-column>
                <el-table-column v-for="(item,_index) in labellist" :key="_index" 
                    :min-width="150" 
                    :label="item.label" 
                    show-overflow-tooltip
                >
                    <template slot-scope="scope">
                        <span v-if="item.key == 'username' || item.key == 'ecode'">
                            {{scope.row[item.key]}}
                        </span>
                        <span v-else-if="type =='secondLine'">
                            <el-tag 
                                :type="scope.row[item.key] ? 'success' :'danger'"
                                size="mini"
                            >{{scope.row[item.key] ? complete_4000_38 : notComplete_4000_39}}</el-tag>
                            
                        </span>
                        <el-button v-else plain round size="mini" type="primary" @click="openDetail(scope.row,item.key)"><spring:message code='auto_655'/></el-button>
                    </template>
                </el-table-column>
            </el-table>
            <el-pagination style="margin-top: 15px;display: flex;justify-content: flex-end;" 
                @size-change="handleSizeChange" 
                @current-change="handleCurrentChange"
                :current-page="pageIndex"
                :page-sizes="[10,20,30,40]"
                :page-size="pageSize"
                layout="total, sizes, prev, pager, next, jumper"
                :total="total">
            </el-pagination>
        </ul>
    </template>

</form>


<script type="text/javascript">

    var LayoutQuestion = null
    var g_trainClassId = null
    var fromPage = GetRequest()["fromPage"]
    var forCompetition = GetRequest()["forCompetition"]
    var fromRound = GetRequest()["roundId"]
    var fromUserId = GetRequest()["userId"]
    var fromUser = GetRequestDecode()["user"]
    var fromType = GetRequest()["type"]
    var parentId = GetRequest()["id"]
    
    console.error('fromPage111',fromPage,fromRound,LayoutQuestion,fromUserId,fromUser,fromType);

    $(function () {
        var langStr = getLangCode();
        if (langStr === "EN") {
            ELEMENT.locale(ELEMENT.lang.en);
        }
        g_trainClassId = GetRequest()["id"]
        renderLayout()
        rendercomponent()
        if(!IsNull(fromPage) && !IsNull(fromRound) ){
            console.error('fromPage222',fromPage,LayoutQuestion);
            LayoutQuestion.getInfoDate(function(params) {
                if(fromPage == 'overview'){
                    LayoutQuestion.changeTab(fromRound,fromRound,fromRound)
                }else{
                    LayoutQuestion.changeTab('secondLine','main')
                }
            })
        }
    })

    function renderLayout() {

        // 初始化两侧兰栏
        LayoutQuestion = new Vue({
            el: "#pagesWrap",
            data: function() {
                return {
                    activeTab:'mainLine',
                    roundId:'',
                    info:{},
                    strokeWidth:6,
                    paramLabel:[],
                    commentLabel:[
                        { label:getLanguage('auto_1457'), key:'username'},
                        { label:getLanguage('auto_2693'), key:'ecode'},
                    ],
                    frompage:fromPage,
                    y_0006: getLanguage('y_0006'),
                    y_0007: getLanguage('y_0007'),
                    y_0011: getLanguage('y_0011'),
                    y_0012: getLanguage('y_0012'),
                    y_0014: getLanguage('y_0014'),
                    y_0018: getLanguage('y_0018'),
                    enterTip:getLanguage('x_0632'),
                    finishTip:getLanguage('x_0633'),
                    isCompetition:false,
                }
            },
            mounted: function() {
                this.isCompetition = forCompetition==1
                this.enterTip = this.isCompetition ? getLanguage('y_0204') : getLanguage('x_0632')
                this.finishTip = this.isCompetition ? getLanguage('y_0203') : getLanguage('x_0633')
                this.getInfoDate()
            },
            methods: {
                getInfoDate(callback){
                    let _this = this
                    let url = forCompetition==1 ? '/mainFrame/trainWeb/competition/getCompetitionStatistic' : "/mainFrame/trainWeb/studyGroup/getSGStatistic"
                    PostRequest(url, 
                        function(res) {
                            _this.info = res
                            _this.info.startTime = timeNumberToDate(res.startTime,true)
                            _this.info.endTime = timeNumberToDate(res.endTime,true)
                            if(callback){
                                callback()

                            }
                        },{id:g_trainClassId} 
                    );
            
                },
                changeTab(type,subType,roundId){

                    this.activeTab = type,
                    this.roundId = roundId
                    
                    this.paramLabel = []
                    this.paramLabel = [...this.commentLabel]

                    if(type === 'secondLine' && subType === 'main'){//主线任务
                        this.info.workflows.map((el,index)=>{
                            this.paramLabel.push({ 
                                label:el.name, 
                                key:el.id,
                            })
                        })
                        
                    }else if(type !== 'mainLine' && subType){//环节任务
                        this.info.workflows.map(el=>{
                            if(el.id ===subType && el.tasks){
                                el.tasks.map(al=>{
                                    this.paramLabel.push({
                                        label:al.name,
                                        key:al.type ==0 ?al.courseId :al.type ==1 ?al.examId :al.questionnaireId
                                    })
                                })
                            }
                        })
                        
                    }


                },
                
                resize() {
                }
            },
            
        })
    }
    
    function rendercomponent() {

        Vue.component('renderprocesstable'/*名字不能有大寫*/, {
            template : $('#processtabletemplete').html(),
            props : ['labellist','type','roundid'],
            data() {
                return {
                    pageIndex:1,
                    pageSize:10,
                    total:0,
                    commonList:[], 
                    filterForm:{
                        employnames:'',
                        depname:'',
                        creename:'',
                        eids:[],
                        depIds: [],
                        creeIds:[],
                    },
                    tableHeight:500,
                    complete_4000_38: getLanguage('4000_38'),
                    notComplete_4000_39: getLanguage('4000_39'),
                }
            },
            created() {
                this.tableHeight = getClientHeight() - 120
            },
            mounted() {
                this.fetchData()

            },
            watch: {
                type(){
                    this.fetchData()
                }
            },
            methods: {
                fetchData(trigger){

                    let _this = this
                    const {eids,depIds,creeIds} = this.filterForm
                    let paramObj = {}

                    if(fromPage == 'member' && fromUserId){
                        this.clear('part')
                        if(fromType ==0){//学员
                            paramObj.eids = fromUserId
                            this.filterForm.employnames = fromUser
                            this.filterForm.eids = [fromUserId]
                        }else if (fromType ==1){//部门
                            paramObj.departmentIds = fromUserId
                            this.filterForm.depname = fromUser
                            this.filterForm.depIds = [fromUserId]
                        }else{//职位
                            paramObj.quartersIds = fromUserId
                            this.filterForm.creename = fromUser
                            this.filterForm.creeIds = [fromUserId]
                        }
                    }else{
                        paramObj = {
                            eids: eids.length ? JSON.stringify(eids) :'',
                            departmentIds:depIds.length ? JSON.stringify(depIds) : '',
                            quartersIds:creeIds.length ? JSON.stringify(creeIds)  : '',
                        }
                    }
                    let param = {
                        id :g_trainClassId,
                        page :this.pageIndex,
                        roundId:this.type !== 'secondLine' ? this.roundid :'',
                        rows :this.pageSize,
                        ...paramObj
                    }

                    let url =  forCompetition==1 ? '/mainFrame/trainWeb/competition/getSingleRoundStatistic' :"/mainFrame/trainWeb/studyGroup/getRoundStatistic"
                    PostRequest(url, function(res) {
                        _this.total = res.total
                        if(res.data && res.data.length){
                            
                            _this.commonList = []
                            let obj ={ id:'' }
                            _this.labellist.map(el=>{
                                obj[el.key] = ''
                            })

                            res.data.map(el=>{
                                let temp = {...obj}
                                Object.keys(obj).forEach((key) => {

                                    if(key ==='id'){
                                        temp.id = el.id
                                    }else if (key ==='username'){
                                        temp.username = el.name
                                    }else if (key ==='ecode'){
                                        temp.ecode = el.code
                                    }else{
                                        temp[key] = _this.type !== 'secondLine'  
                                            ?  el.process.filter(vl=>{return vl.id == key})
                                            :  el.process.filter(vl=>{return vl.roundId == key})[0]?.isComplete
                                    }
                                });
                                _this.commonList.push(temp)

                            })
                        }else if(res.data.length ==0){
                            _this.commonList = []
                        }
                    },{...param});
                },
                openDetail(row,key){
                    console.log('row,key',row,key);
                    const { type,id,memberid,answerid  } = row[key][0]
                    if(type ==0){
                        OpenCoursecourseTaskList({
                            "id" : row.id,
                            "courseId" : id
                        });
                    }else if(type ==1){
                        let param = {
                            id:row.id,
                            parentId:id,
                            url:'/mainFrame/trainWeb/ExaminationPageFolder/selectExaminationMemberReport'
                        }
                        window.top.openExam_MemberDetail(param);
                    }else{
                        openQuestionnarieView({
                            "id" : id,
                            "memid" : memberid,
                            "answerid" :answerid

                        });
                    }
                },
                selectPart(type){
                    let _this = this
                    let g_type = type
                    if(forCompetition != 1){
                        if(g_type === 'employ'){
                            OpenselecteEmployee(function(data) { 

                                _this.filterForm.employnames = _this.filterFunc(data,'name').join()
                                _this.filterForm.eids = _this.filterFunc(data,'id')
                                _this.$forceUpdate();

                            });
                        }else if(g_type === 'deps'){
                            OpenSelecteMulDep(function(data) {

                                _this.filterForm.depname = _this.filterFunc(data,'value').join()
                                _this.filterForm.depIds = _this.filterFunc(data,'id')
                                _this.$forceUpdate();

                            });
                        }else{
                            OpenselecteQuarters(function(data) {

                                _this.filterForm.creename = _this.filterFunc(data,'name').join()
                                _this.filterForm.creeIds = _this.filterFunc(data,'id')
                                _this.$forceUpdate();

                            }, {"isMult":"1"});
                        }
                    }else{
                        let _type = g_type == 'employ' ? 'employee' : g_type == 'deps' ? 'department' :'quarters'
                        let dialogName =g_type == 'employ' ? getLanguage('auto_1763') : g_type == 'deps' ? getLanguage('z_0555') :getLanguage('3000_38')
                        let url = '/mainFrame/trainWeb/competition/queryMember'
                        let	seltabletype = 'type_forCompetition'
                        let	postData = {
                            querycolumn: JSON.stringify(["id","name","createTime","id","eid","ownerid",]),
                            idcolumn: "id",
                            sidx: "id",
                            sord: 'asc',
                            type:_type,
                            id:parentId,
                        }
                        let	labelList=[
                            {label: getLanguage('4000_42')}, 
                            {label: getLanguage('4000_27')}, 
                        ]
                        let filterLbale = [{label:'<spring:message code="4000_42" />',key:'filter_name'}]

                        let filterId = g_type == 'employ' ? 'eids' : g_type == 'deps' ? 'depIds' :'creeIds'
                        let filterLable = g_type == 'employ' ? 'employnames' : g_type == 'deps' ? 'depname' :'creename'
                        
                        InitselectTableControl(function (data) {
                            if(!data.length) return

                            let cellId = data?.map(el=>{return el.cell})?.map(temp=>{return temp[4]})
                            let cellName = data?.map(el=>{return el.cell})?.map(temp=>{return temp[1]})
                            _this.filterForm[filterId] = cellId
                            _this.filterForm[filterLable] = cellName?.join()
                            _this.$forceUpdate();

                        },url, seltabletype , postData, labelList,filterLbale,dialogName,false,{})
                    }
                    

                },
                filterFunc(list,key){
                     return list.map(el=>{return el[key]})
                },
                handleSizeChange(val){
                    this.pageSize = val
                    this.fetchData('blur')
                },
                handleCurrentChange(val){
                    this.pageIndex =val
                    this.fetchData('blur')
                },
                clear(type){
                    this.filterForm = {
                        eids:[],
                        employnames:'',
                        depname:'',
                        creename:'',
                        depIds: [],
                        creeIds:[],
                    }
                    if(type =='all'){
                        fromUserId = ''
                    }
                },
            },

        });
    }


</script>
</body>
</html>
