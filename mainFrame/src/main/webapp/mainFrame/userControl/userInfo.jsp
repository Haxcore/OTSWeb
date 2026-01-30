<%@ page language="java" contentType="text/html; charset=utf-8"
	pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="utf-8">
<title>Insert title here</title>
</head>
<style>
    [v-cloak] {
        display: none;
    }
    .main_container{
        padding: 20px;
        display: flex;
    }
    .left_container{
        width: 20%;
        display: flex;
        justify-content: center;
    }
    .right_container{
        flex: 1;
    }
    .tab_name{
        font-size: 14px;
        color: #868686;
        border-bottom: 1px solid #e2e2e2;
        background-color: #f4faff;
        border-left: 2px solid #2a54d1a6;
        padding: 5px 10px;
        margin: 9px 0;
    }
    .icon_nav{
        display: flex;
        align-items: center;
    }
    .iconImg{
        width: 40px;
        margin-right: 16px;
    }
    .iconDetail{
        display: flex;
        flex-direction: column;
    }
    .iconCount{
        font-size: 26px;
        line-height: 30px;
    }
    .iconName{
        font-size: 13px;
        color: #b0b0b0;;
    }
    .el-form-item{
        margin-bottom: 10px !important;
    }
    .text{
        border-bottom: 1px dashed #d8d8d8;
        display: block;
        width: 80%;
        text-align: center;
        height: 35px;
    }
    .username{
        line-height: 36px;
        font-size: 16px;
        text-align: center;
    }
    .badgeImg{
        width: 26px;
        margin-right: 8px;
    }
    .badgeCount{
        font-weight: 600;
        padding: 0 8px;
    }
    .badgeName{
        font-size: 16px;
    }
</style>
<body>
	<form enctype="multipart/form-data">
	    <%@ include file="../../commonResource/jsp/head.jsp"%>
        <link rel="stylesheet" href="/mainFrame/trainWeb/css/eui.css" type="text/css" />
        <script type="text/javascript" src="/mainFrame/trainWeb/css/eui.js"></script>


        <div id="userInfoPageDom">
            <div class="main_container">
                <div class="left_container">
                    <div>
                        <img v-if="infolist.sex == sex" src="/mainFrame/mainFrame/images/man.png" alt="">
                        <img v-else src="/mainFrame/mainFrame/images/women.png" alt="">
                        <div class="username"><spring:message code="auto_1457" />：{{infolist.name}}({{infolist.sex}})</div>
                        <div class="username"><spring:message code="auto_1465" />：{{infolist.state}}</div>
                        <div class="icon_nav" style="margin-top:15px ;display: flex;justify-content: center;">
                            <img class="badgeImg" src="/mainFrame/commonResource/images/getCert.svg" alt="">
                            <span class="badgeName"><spring:message code="y_0074" /></span>
                            <span class="badgeCount">{{infolist.validCertNum}}</span>
                            <span class="badgeName"><spring:message code="auto_1864" /></span>

                            
                        </div>
                        <div class="icon_nav" style="margin-top:15px ;display: flex;justify-content: center;">
                            <img class="badgeImg" src="/mainFrame/commonResource/images/badge.svg" alt="">
                            <span class="badgeName"><spring:message code="y_0073" /></span>
                            <span class="badgeCount">{{infolist.validMedalNum}}</span>
                            <span class="badgeName"><spring:message code="auto_1864" /></span>
                        </div>
                    </div>
                    
                </div>
                <div class="right_container">
                    <el-row :gutter="20" style="margin-bottom: 35px;">
                        <el-col :span="4" v-for="(item,index) in numberList" :key="index">
                            <div class="icon_nav">
                                <img class="iconImg" :src="'/mainFrame/mainFrame/images/'+item.icon+'.svg'" alt="">
                                <div class="iconDetail">
                                    <span class="iconCount">{{item.count}}</span>
                                    <span class="iconName">{{item.name}}</span>
                                </div>
                            </div>
                        </el-col>
                        
                    </el-row>
           
                    <div class="tab_name">
                        <spring:message code="auto_2088" />
                    </div>
                    <el-form :model="infolist" label-width="100px" style="margin-top: 30px;">
                        <el-row :gutter="20" >
                            <el-col :span="12" >
                                <div>
                                    <el-form-item label="<spring:message code='auto_1455' />：">
                                        <span class="text">{{infolist.code}}</span>
                                    </el-form-item>
                                    <el-form-item label="<spring:message code='auto_1466' />：">
                                        <span class="text">{{infolist.birthDay}}</span>
                                    </el-form-item>
                                    <el-form-item label="<spring:message code='auto_1565' />：">
                                        <span class="text">{{infolist.phone}}</span>
                                    </el-form-item>
                                    <el-form-item label="<spring:message code='auto_1564' />：">
                                        <span class="text">{{infolist.officePhone}}</span>
                                    </el-form-item>
                                    <el-form-item label="<spring:message code='auto_1566' />：">
                                        <span class="text">{{infolist.Email}}</span>
                                    </el-form-item>

                                </div>
                            </el-col>
                            <el-col :span="12" >
                                <div>
                                    <el-form-item label="<spring:message code='auto_1468' />：">
                                        <span class="text">{{infolist.enterWorkTime}}</span>
                                    </el-form-item>
                                    <el-form-item label="<spring:message code='1000_politics' />：">
                                        <span class="text">{{infolist.politicalStatus}}</span>
                                    </el-form-item>
                                    <el-form-item label="<spring:message code='z_0555' />：">
                                        <span class="text">{{infolist.dep}}</span>
                                    </el-form-item>
                                    <el-form-item label="<spring:message code='auto_1694' />：">
                                        <span class="text">{{infolist.quarters}}</span>
                                    </el-form-item>
                                    <el-form-item label="<spring:message code='auto_1561' />：">
                                        <span class="text">{{infolist.quartersLeave}}</span>
                                    </el-form-item>
                                    
                                </div>
                            </el-col>
                        </el-row>
                        
                    </el-form>

                </div>
                
            </div>
        </div>

		
    </form>
    

<script type="text/javascript">
    var userInfoPageVue = null

    $(function() {
            
        userInfoPageVue = new Vue({
            el: "#userInfoPageDom",
            data() {
                return {
                    sex:sGet('1000_man'),
                    userID:'',
                    numberList:[
                        {name:''+sGet('3000_78'),count:0,icon:'banji',type:'trainclass'},
                        {name:''+sGet('4000_30'),count:0,icon:'kecheng',type:'course'},
                        {name:''+sGet('c_0007'),count:0,icon:'kaoshi',type:'exam'},
                        {name:''+sGet('Questionnairetask'),count:0,icon:'wenjuan',type:'questionaire'},
                        {name:''+sGet('z_0572'),count:0,icon:'studyIcon',type:'studyGroup'},
                        {name:''+sGet('y_0072'),count:0,icon:'skillIcon',type:'skill'},
                    ],
                    infolist:{
                        photo:'',
                        dep:'',                
                        quarters:'',                
                        quartersLeave:'',                
                        politicalStatus:'',                
                        talentNames:'',                
                        certificateNumber:'',                
                        officePhone:'',                
                        phone:'',                
                        Email:'',               
                    },

                }
            },
            mounted() {
                this.userID = GetRequest()["id"]
                this.getPersonalInfo();
                this.getCourseNum();
                this.getClassNum();
                this.getExamNum();
                this.getQuestionairNum();
                this.getStudyProjectNum();
                this.getSkillTalentNum();
            },
            methods: {
                getPersonalInfo(){
                    let _this = this
                    $.ajax({
                        url : "/mainFrame/Organize/queryEmployeeByID",
                        type : "post",
                        data : {"token":sGet("token"), id:_this.userID},
                        dataType : "json",
                        traditional:true,
                        success : function(data) {
                            if(data){
                                _this.infolist = data
                            }
                        },
                        cache : false,
                        async : true,
                        error : function(e) {
                        }
                    });
                },
                getCourseNum(){
                    let _this = this
                    $.ajax({
                        url : "/mainFrame/trainWeb/Course/queryMyCourse",
                        type : "post",
                        data : {rows: 10,page:1,"token":sGet("token"),},
                        dataType : "json",
                        traditional:true,
                        success : function(data) {
                            if(data && data.data?.length){
                                _this.numberList[1].count = data.records
                            }
                        },
                        cache : false,
                        async : true,
                        error : function(e) {
                        }
                    });
                },
                getClassNum(){
                    let _this = this
                    $.ajax({
                        url : "/mainFrame/trainWeb/trainClass/queryMyTrainClass",
                        type : "post",
                        data : {rows: 10,page:1,"token":sGet("token"),},
                        dataType : "json",
                        traditional:true,
                        success : function(data) {
                            if(data && data.data?.length){
                                _this.numberList[0].count = data.totalNum
                            }
                        },
                        cache : false,
                        async : true,
                        error : function(e) {
                        }
                    });
                },
                getExamNum(){
                    let _this = this
                    $.ajax({
                        url : "/mainFrame/trainWeb/ExaminationPageFolder/queryMyExamination",
                        type : "post",
                        data : {rows: 10,page:1,"token":sGet("token"),},
                        dataType : "json",
                        traditional:true,
                        success : function(data) {
                            if(data && data.data?.length){
                                _this.numberList[2].count = data.totalNum
                            }
                        },
                        cache : false,
                        async : true,
                        error : function(e) {
                        }
                    });
                },
                getQuestionairNum(){
                    let _this = this
                    $.ajax({
                        url : "/mainFrame/trainWeb/queryMyQuestionnaire",
                        type : "post",
                        data : {rows: 10,page:1,"token":sGet("token"),},
                        dataType : "json",
                        traditional:true,
                        success : function(data) {
                            if(data && data.data?.length){
                                _this.numberList[3].count = data.totalNum
                            }
                        },
                        cache : false,
                        async : true,
                        error : function(e) {
                        }
                    });
                },
                getStudyProjectNum(){
                    let _this = this
                    PostRequest("/mainFrame/trainWeb/studyGroup/queryMySGroup", 
                        function(res) {
                            if(res.totalNum) { 
                                _this.numberList[4].count = res.totalNum
                            }
                        },{
                            page: 1,
                            rows: 10000,
                            type: "forStudyGroup"
                        } 
                    );
                },
                getSkillTalentNum(){
                    let _this = this
                    PostRequest("/mainFrame/trainWeb/cert/queryMyTalentTrainList", 
                        function(res) {
                            if(res.totalNum) { 
                                _this.numberList[5].count = res.totalNum
                            }
                        },{
                            page: 1,
                            rows: 10000,
                            type: "forTalentTrain"
                        } 
                    );
                },
                
            },
        })

      

    })
    
</script>
</body>
</html>
