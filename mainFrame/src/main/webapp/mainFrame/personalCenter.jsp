<%@ page language="java" contentType="text/html; charset=utf-8"
	pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="description" content="personalCenterpage" />
    <meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=1.0" />
    <title><spring:message code='z_0506'/></title>
    <%@ include file="../commonResource/jsp/head.jsp"%>
    <link rel="stylesheet" href="/mainFrame/trainWeb/css/eui.css" type="text/css" /> 
    <link rel="stylesheet" href="./css/personal.css" type="text/css" /> 
    <%@ include file="./userControl/profileComponent.jsp"%>
    <script type="text/javascript" src="/mainFrame/trainWeb/css/eui.js"></script>

</head>
<body>	
<div  style="width: 100%; margin: 0" id="personalDom">
    <template id="personalPage" style="margin: 20px;" v-cloak>
        <div class="layoutlr">
            <div class="nav-left">
                <div class="info-header" v-show="!zoom">
                    <div class="info-detail" style="width:100%;">
                        <div class="avatar">
                            <div>
                                <img :src="infolist.photo ? infolist.photo:'./images/avatar.png'" width="120" height="120" style="border-radius: 50%;" alt="">
                                <div style="line-height: 38px;font-size: 16px;color: #ff9e2e;text-align: center;">{{infolist.userName}}</div>
                            </div>
                        </div>
                        <div class="detail">
                            <el-form ref="infoForm" :model="infolist" label-width="100px">
                                <el-form-item :label="infolist.currentType === 'employee' ? lang.text1: lang.text2">{{infolist.dep}}</el-form-item>
                                <!-- <el-form-item :label="lang.text34">{{infolist.politicalStatus}}</el-form-item> -->
                                <el-form-item :label="lang.text3">{{infolist.quarters}}</el-form-item>
                                <!-- <el-form-item :label="lang.text35">{{infolist.quartersLeave}}</el-form-item> -->
                                <el-form-item :label="lang.text4">{{infolist.officePhone}}</el-form-item>
                                <el-form-item :label="lang.text5">{{infolist.phone}}</el-form-item>
                                <!-- <el-form-item :label="lang.text36">{{infolist.certificateNumber}}</el-form-item> -->
                                <el-form-item :label="lang.text6">{{infolist.Email}}</el-form-item>
                                <!-- <el-form-item :label="lang.text37">{{infolist.talentNames}}</el-form-item> -->
                            </el-form>
                            
                        </div>
                    </div>
                    <div class="info-static">
                        <div class="static-header">{{lang.text7}}</div>
                        <el-row :gutter="20" class="static-main">
                            <el-col class="colItem" :span="12"  @click.native="goDetailPage('classtype')">
                                <img src="./images/banji.svg" width="24px" alt="">
                                <span class="row-title">{{lang.text8}}</span>
                                <span class="row-num">{{classNum}}</span>
                                <span class="row-unit">{{lang.text15}}</span>
                            </el-col>
                            <el-col class="colItem" :span="12" @click.native="goDetailPage('course')">
                                <img src="./images/kecheng.svg" width="24px" alt="">
                                <span class="row-title">{{lang.text9}}</span>
                                <span class="row-num">{{courseNum}}</span>
                                <span class="row-unit">{{lang.text15}}</span>
                            </el-col>
                        </el-row>
                        <el-row :gutter="20" style="margin-top: 12px;">
                            <el-col class="colItem" :span="12"  @click.native="goDetailPage('exam')">
                                <img src="./images/kaoshi.svg" width="22px" alt="">
                                <span class="row-title">{{lang.text10}}</span>
                                <span class="row-num">{{examNum}}</span>
                                <span class="row-unit">{{lang.text11}}</span>
                            </el-col>
                            <el-col class="colItem" :span="12"  @click.native="goDetailPage('questionaire')">
                                <img src="./images/wenjuan.svg" width="22px" alt="">
                                <span class="row-title">{{lang.text12}}</span>
                                <span class="row-num">{{questionairNum}}</span>
                                <span class="row-unit">{{lang.text13}}</span>
                            </el-col>    
                        </el-row>
                        <el-row :gutter="20" style="margin-top: 12px;">
                            <el-col class="colItem" :span="12"  @click.native="goDetailPage('studyproject')">
                                <img src="./images/studyIcon.svg" width="22px" alt="">
                                <span class="row-title">{{lang.text14}}</span>
                                <span class="row-num">{{studyProjectNum}}</span>
                                <span class="row-unit">{{lang.text15}}</span>
                            </el-col>
                            <el-col class="colItem" :span="12"  @click.native="goDetailPage('talent')">
                                <img src="./images/skillIcon.svg" width="22px" alt="">
                                <span class="row-title">{{lang.text38}}</span>
                                <span class="row-num">{{skillTalentNum}}</span>
                                <span class="row-unit">{{lang.text15}}</span>
                            </el-col>    
                        </el-row>
                        <div class="static-header" style="margin-top: 25px;">{{lang.text16}}</div>
                        <el-row :gutter="20" style="margin-top: 20px;">
                            <el-col class="colItem" :span="12"  @click.native="">
                                <img src="/mainFrame/commonResource/images/getCert.svg" width="24px" alt="">
                                
                                <el-tooltip class="item" effect="dark" :content="lang.text17" placement="top">
                                    <span @click="openCertsDialog('certs')">
                                        <span class="row-title">{{lang.text18}}</span>
                                        <span class="row-num">{{infolist.validCertNum}}</span>
                                        <span class="row-unit">{{lang.text15}}</span>
                                    </span>
                                    
                                </el-tooltip>

                            </el-col>
                            <el-col class="colItem" :span="12"  @click.native="">
                                <img src="/mainFrame/commonResource/images/badge.svg" width="24px" alt="">

                                <el-tooltip class="item" effect="dark" :content="lang.text19" placement="top">
                                    <span @click="openCertsDialog('medal')">
                                        <span class="row-title">{{lang.text20}}</span>
                                        <span class="row-num">{{infolist.validMedalNum}}</span>
                                        <span class="row-unit">{{lang.text15}}</span>
                                    </span>
                                   
                                </el-tooltip>

                            </el-col>    
                        </el-row>
                    </div>
                </div>
                <div class="dragIcon_open" :class="{'dragIcon_Close':zoom}" @click="handleZoom"></div>
                
            </div>

            <div class="info-main">
                <div class="tab_group" style="margin-bottom: 20px;">
                    <el-button :type="typeTab==0 ? 'primary' :''" size="mini"
                        style="border-bottom-right-radius: 0 !important;border-top-right-radius: 0 !important;" 
                        @click="changeSwtichTab('0')"   
                    >{{lang.text21}}</el-button>
                    <el-button :type="typeTab==1 ? 'primary' :''" size="mini" 
                        style="margin-left: -4px !important;border-top-left-radius: 0 !important;border-bottom-left-radius: 0 !important;"
                        @click="changeSwtichTab('1')" 
                    >{{lang.text22}}</el-button>
                </div>
                <el-tabs v-show="typeTab==0" v-model="activeName" @tab-click="handleTabChange">
                    <el-tab-pane :label="lang.text23" name="first" :lazy="true" >
                        <rendertable :labellist="degreeLabel" :param="degreeParam" type="degree"></rendertable>

                    </el-tab-pane>
                    <el-tab-pane :label="lang.text24" name="second" :lazy="true">
                        <rendertable :labellist="honorLabel" :param="honorParam"  type="honor"></rendertable>

                    </el-tab-pane>
                    <el-tab-pane :label="lang.text25" name="third" :lazy="true">
                        <rendertable :labellist="trainLabel" :param="trainParam"  type="train"></rendertable>

                    </el-tab-pane>
                    <el-tab-pane :label="lang.text26" name="fourth" :lazy="true">
                        <rendertable :labellist="snteceLabel" :param="snteceParam"  type="sntece"></rendertable>

                    </el-tab-pane>
                    <!-- <el-tab-pane :label="lang.text27" name="fifth" :lazy="true">
                        <rendertable :labellist="cerLabel" :param="cerParam"  type="certificate"></rendertable>
                        
                    </el-tab-pane> -->
                    <el-tab-pane :label="lang.text28" name="sixth" :lazy="true">
                        <el-button type="primary" plain size="mini" @click="handleAdd('job')" style="margin-bottom:10px;">{{lang.text29}}</el-button>
                        <el-button type="success" plain size="mini" @click="handleEdit('job')" style="margin-bottom:10px;">{{lang.text30}}</el-button>
                        <el-button type="danger" plain size="mini" @click="handleDelete('job')" style="margin-bottom:10px;">{{lang.text31}}</el-button>
                        <!-- <create-form ></create-form> -->
                        <rendertable :labellist="jobLabel" :param="jobParam" type="job" ref="childComponent" ></rendertable>

                    </el-tab-pane>
                    <el-tab-pane :label="lang.text32" name="seventh" :lazy="true">
                        <el-button type="primary" plain size="mini" @click="handleAdd('professional')" style="margin-bottom:10px;">{{lang.text33}}</el-button>
                        <el-button type="success" plain size="mini" @click="handleEdit('professional')" style="margin-bottom:10px;">{{lang.text30}}</el-button>
                        <el-button type="danger" plain size="mini" @click="handleDelete('professional')" style="margin-bottom:10px;">{{lang.text31}}</el-button>
                        <rendertable :labellist="profesQualificate" :param="profesParam" type="professional" ref="childComponent2"></rendertable>

                    </el-tab-pane>
                </el-tabs>

                <div v-show="typeTab==1">
                    <skillmatrix></skillmatrix>

                </div>

            </div>
        </div>
    </template>
</div>


<div id="pessonalCertDlg"  style="display: hidden;" v-cloak>
    <div style="display:flex;line-height:34px;height:34px;margin-top: 5px;">
        <table style="width: 100%">
            <tr>
                <td>{{lang.text1}}</td>
                <td>{{lang.text2}}</td>						
            </tr>
            <tr v-for="(item ,i) in files" :key="i">
                <td>{{item.name}}</td>
                <td>
                    <span>
                        <button  type="primary" class="btn btn-primary btn-small"
                           v-on:click="preview(item.url)" >{{lang.text3}}</button>
                    </span>
                    <span>
                        <button type="button"  type="primary" class="btn btn-primary btn-small"
                          v-on:click="download(item.url)">{{lang.text4}}</button>
                    </span>
                </td>	
            </tr>
        </table>
    </div>
</div>
 
</body>

<script type="text/javascript">

    var pselectCertsDom={};
    $(function(){
        

        personal_vue=new Vue({
            el:"#personalDom",
            template: $("#personalPage").html(),
            data(){
                return {
                    typeTab:0,
                    activeName2:'first',
                    dialogVisible:false,
                    activeName:'first',
                    radio:'',
                    userID:'',
                    zoom:false,
                    showAdd:false,
                    classNum:0,
                    courseNum:0,
                    examNum:0,
                    questionairNum:0,
                    studyProjectNum:0,
                    skillTalentNum:0,
                    infolist:{
                        currentType:'',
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
                    lang:{
                        text1:getLanguage("z_0975"),
                        text2:getLanguage("z_0976"),
                        text3:getLanguage("z_0977"),
                        text4:getLanguage("z_0978"),
                        text5:getLanguage("z_0979"),
                        text6:getLanguage("z_0980"),
                        text7:getLanguage("z_0981"),
                        text8:getLanguage("y_0156"),
                        text9:getLanguage("4000_30"),
                        text10:getLanguage("z_0009"),
                        text11:getLanguage("z_0982"),
                        text12:getLanguage("4000_00"),
                        text13:getLanguage("z_0983"),
                        text14:getLanguage("z_0572"),
                        text15:getLanguage("auto_1864"),
                        text16:getLanguage("z_0984"),
                        text17:getLanguage("z_0985"),
                        text18:getLanguage("y_0074"),
                        text19:getLanguage("z_0986"),
                        text20:getLanguage("y_0073"),
                        text21:getLanguage("z_0987"),
                        text22:getLanguage("z_0988"),
                        text23:getLanguage("auto_1555"),
                        text24:getLanguage("auto_1556"),
                        text25:getLanguage("l_0016"),
                        text26:getLanguage("z_0792"),
                        text27:getLanguage("z_0793"),
                        text28:getLanguage("z_0544"),
                        text29:getLanguage("z_0989"),
                        text30:getLanguage("0000_title_edit"),
                        text31:getLanguage("0000_title_del"),
                        text32:getLanguage("z_0794"),
                        text33:getLanguage("z_0990"),
                        text34:getLanguage("z_0991"),					
						text35:getLanguage("z_0992"),
						text36:getLanguage("z_0993"),
                        text37:getLanguage("z_0994"),
                        text38:getLanguage("y_0072")
                    },
                    degreeLabel:[
                        {label:getLanguage('auto_1487')},
                        {label:getLanguage('auto_1489')},
                        {label:getLanguage('auto_1492')},
                        {label:getLanguage('1000_professionalType')},
                        {label:getLanguage('auto_1533')},
                        {label:getLanguage('auto_1493')},
                        {label:getLanguage('auto_1494')},
                        {label:getLanguage('auto_1534')},
                        {label:getLanguage('auto_1498')},
                        {label:getLanguage('auto_1497')},
                        {label:getLanguage('auto_1535')},
                        {label:getLanguage('auto_1499')},
                        {label:getLanguage('auto_1536')},
                        {label:getLanguage('auto_1537')}
                    ],
                    degreeParam:{
                        url:'/mainFrame/Organize/queryDegreeList',
                        postData:{"querycolumn" : JSON.stringify([ 'id', 'adminssionTime', 'graduationTime', 'school', 
                                                'professionalTypeValue', 'major', 'educationValue', 'isHigestEDU', 'EDUCNumber',
                                                'degreeValue', 'isHighestACA', 'ACACNumber', 'learningStyle',  'EDUFileName', 
                                                'ACAFileName', 'ACAFiled','professionalType','education', 'degree',
                                                'EDUFileID','EDUFiled', 'ACAFileID']),
                                        "idcolumn" : "id",token:sGet("token"),
                                    id:sGet("UserId")
                                }
                    },
                    honorLabel:[
                        {label:getLanguage('auto_1501')},
                        {label:getLanguage('auto_1502')},
                        {label:getLanguage('auto_1537')},
                        {label:getLanguage('auto_1537')},
                        {label:getLanguage('auto_1505')},
                        {label:getLanguage('auto_1579')},
                        {label:getLanguage('auto_1580')}
                    ],
                    honorParam:{
                        url:'/mainFrame/Organize/queryActivHonorList',
                        postData:{"querycolumn" : JSON.stringify([ "id","honorName","time","levelValue","issuer","number","year","fileName","fileID","filed","level",]),
                                    "idcolumn" : "id",
                                    "token":sGet("token"),
                                    eid: sGet("UserId")
                                }
                    },
                    trainLabel:[
                        {label:getLanguage('z_0995')},
                        {label:getLanguage('z_0996')},
                        {label:getLanguage('z_0997')},
                        {label:getLanguage('auto_1809')},
                        {label:getLanguage('z_0998')},
                        {label:getLanguage('2001_21')}
                    ],
                    trainParam:{
                        url:'/mainFrame/Induction/selInductionSystemCredits',
                        postData:{"querycolumn" : JSON.stringify(["id","name","liveDate","overDue","overTime","time","score","operation"]),
                                "idcolumn" : "id",
                                "token":sGet("token"),
                                id: sGet("UserId")
                            }
                    },
                    snteceLabel:[
                        {label:getLanguage('4000_16')},
                        {label:getLanguage('2001_10')},
                        {label:getLanguage('z_0558')},
                        {label:getLanguage('z_0839')},
                        {label:getLanguage('z_0840')}
                    ],
                    snteceParam:{
                        url:'/mainFrame/Organize/selAntecedents',
                        postData:{"querycolumn" : JSON.stringify(["id","name","depart","quater","pastAntes","time","operation"]),
                                "idcolumn" : "id",
                                "token":sGet("token"),
                                id: sGet("UserId")
                            }
                    },
                    cerLabel:[
                        {label:getLanguage('z_0842')},
                        {label:getLanguage('x_0057')},
                        {label:getLanguage('z_0843')},
                        {label:getLanguage('z_0844')},
                        {label:getLanguage('z_0845')},
                        {label:getLanguage('z_0846')},
                        {label:getLanguage('z_0847')}
                    ],
                    cerParam:{
                        url:'/mainFrame/Organize/selCerts',
                        postData:{"querycolumn" : JSON.stringify(["id","name","code","type","validDay","getDay","level","operation"]),
                                "idcolumn" : "id",
                                "token":sGet("token"),
                                id: sGet("UserId")}
                    },
                    jobLabel:[
                        {label:getLanguage('z_0850')},
                        {label:getLanguage('z_0852')},
                        {label:getLanguage('z_0869')},
                        {label:getLanguage('z_0857')},
                        {label:getLanguage('z_0859')},
                        {label:getLanguage('z_0860')},
                        {label:getLanguage('x_0055')},
                        {label:getLanguage('z_0861')},
                        {label:getLanguage('z_0863')},
                        {label:getLanguage('z_0864')},
                        {label:getLanguage('z_0865')},
                        {label:getLanguage('x_0057')},
                        {label:getLanguage('auto_2227')},
                        {label:getLanguage('z_0867'),type:'hidden'},
                    ],
                    jobParam:{
                        url:'/mainFrame/Organize/queryProfessionalTitleList',
                        postData:{"querycolumn" : JSON.stringify(['id', 'name', 'grade', 'category', 'major', 'highestLevel', 'reviewMethod', 'issuanceDate', 'issuanceUnit', 'effectiveDate', 'evaluationDate', 'evaluationUnit', 'certificateNumber', 'fileId','remark','description','fileName','nameId','categoryId']),
                                "idcolumn" : "id",
                                "token":sGet("token"),
                                employeeId: sGet("UserId")}
                    },
                    profesQualificate:[
                        {label:getLanguage('z_0873')},
                        {label:getLanguage('z_0872')},
                        {label:getLanguage('x_0054')},
                        {label:getLanguage('z_0876')},
                        {label:getLanguage('z_0883')},
                        {label:getLanguage('z_0884')},
                        {label:getLanguage('z_0885')},
                        {label:getLanguage('x_0055')},
                        {label:getLanguage('z_0888')},
                        {label:getLanguage('x_0056')},
                        {label:getLanguage('x_0057')},
                        {label:getLanguage('x_0058')},
                        {label:getLanguage('auto_2227')}
                    ],
                    profesParam:{
                        url:'/mainFrame/Organize/queryProfessionalQualifyList',
                        postData:{"querycolumn" : JSON.stringify(['id', 'category', 'name', 'certificateName', 'grade', 'theoryScore', 'operationScore', 'highestLevel',  'issuanceDate', 'evaluationScore', 'issuanceUnit', 'certificateNumber', 'expirationDate','fileId','remark','description','fileName','nameId','categoryId']),
                                "idcolumn" : "id",
                                "token":sGet("token"),
                                employeeId: sGet("UserId")}
                    },
                    jobFormParam:{
                        form:[
                            {
                                label:getLanguage('z_0850'),
                                key:'namelabel',
                                keyid:'name',
                                type:'openselect',
                                opentype:'dicitionary',
                                param:'empTitleTypeID',
                                relate:'categorylabel',
                                relateid:'category',
                                required:true,
                                requiredMsg:getLanguage('z_0851'),
                                readonly:true,
                            },{
                                label:getLanguage('z_0852'),
                                key:'grade',
                                type:'select',
                                required:true,
                                requiredMsg:getLanguage('z_0853'),
                                list:[
                                    { label:getLanguage('x_0033'),value:getLanguage('x_0033')},
                                    { label:getLanguage('x_0032'),value:getLanguage('x_0032')},
                                    { label:getLanguage('x_0031'),value:getLanguage('x_0031')},
                                    { label:getLanguage('x_0030'),value:getLanguage('x_0030')},
                                    { label:getLanguage('x_0029'),value:getLanguage('x_0029')},
                                    { label:getLanguage('degree_6'),value:getLanguage('degree_6')},
                                ]
                            },{
                                label:getLanguage('z_0856'),
                                key:'categorylabel',
                                keyid:'category',
                                type:'text',
                                readonly:true,
                            },{
                                label:getLanguage('z_0857'),
                                key:'major',
                                type:'text',
                                required:true,
                                requiredMsg:getLanguage('z_0858'),
                            },{
                                label:getLanguage('z_0859'),
                                key:'highestLevel',
                                type:'select',
                                required:true,
                                requiredMsg:getLanguage('auto_626'),
                                list:[
                                    { label:getLanguage('auto_676'),value:getLanguage('auto_676')},
                                    { label:getLanguage('auto_677'),value:getLanguage('auto_677')},
                                ]
                            },{
                                label:getLanguage('z_0860'),
                                key:'reviewMethod',
                                type:'select',
                                required:true,
                                requiredMsg:getLanguage('auto_626'),
                                list:[
                                    { label:getLanguage('x_0034'),value:getLanguage('x_0034')},
                                    { label:getLanguage('3000_79'),value:getLanguage('3000_79')},
                                    { label:getLanguage('x_0035'),value:getLanguage('x_0035')},
                                    { label:getLanguage('x_0036'),value:getLanguage('x_0036')},
                                    { label:getLanguage('education_10'),value:getLanguage('education_10')},
                                ]
                            },{
                                label:getLanguage('z_0861'),
                                key:'issuanceDate',
                                type:'date',
                                required:true,
                                requiredMsg:getLanguage('auto_626'),
                            },{
                                label:getLanguage('z_0861'),
                                key:'issuanceUnit',
                                type:'text',
                                required:true,
                                requiredMsg:getLanguage('z_0862'),
                            },{
                                label:getLanguage('z_0863'),
                                key:'effectiveDate',
                                type:'date',
                            },{
                                label:getLanguage('z_0864'),
                                key:'evaluationDate',
                                type:'date',
                            },{
                                label:getLanguage('z_0865'),
                                key:'evaluationUnit',
                                type:'text',
                            },{
                                label:getLanguage('x_0057'),
                                key:'certificateNumber',
                                type:'text',
                                required:true,
                                requiredMsg:getLanguage('z_0866'),
                            },{
                                label:getLanguage('auto_2227'),
                                key:'fileId',
                                keyName:'fileName',
                                type:'upload',
                                url:'/mainFrame/Organize/uploadCefFile',
                                uploadData:{type:4},
                                paramName:'fromFile',
                                required:true,
                                requiredMsg:getLanguage('auto_2464'),
                            },{
                                label:getLanguage('h_nodes'),
                                key:'remark',
                                type:'textarea',
                            },{
                                label:getLanguage('z_0867'),
                                key:'description',
                                type:'text',
                                readonly:true,
                                placeholder:getLanguage('z_0868')
                            },
                        ],
                        dialogTitle:getLanguage('z_0544'),
                        rowNumber:2,
                        labelWidth:'150px',
                        fromType:'ProfessionalTitle'
                    },
                    professFormParam:{
                        form:[{
                                label:getLanguage('z_0872'),
                                key:'namelabel',
                                keyid:'name',
                                type:'text',
                                type:'openselect',
                                readonly:true,
                                opentype:'dicitionary',
                                param:'empCareerTypeID',
                                relate:'categorylabel',
                                relateid:'category',
                                required:true,
                                requiredMsg:getLanguage('z_0874'),
                            },{
                                label:getLanguage('z_0873'),
                                key:'categorylabel',
                                keyid:'category',
                                type:'text',
                                readonly:true,
                                required:true,
                                requiredMsg:getLanguage('z_0875'),
                            },{
                                label:getLanguage('x_0054'),
                                key:'certificateName',
                                type:'text',
                            },{
                                label:getLanguage('z_0876'),
                                key:'grade',
                                type:'select',
                                required:true,
                                requiredMsg:getLanguage('z_0877'),
                                list:[
                                    { label:getLanguage('x_0038'),value:getLanguage('x_0038')},
                                    { label:getLanguage('x_0039'),value:getLanguage('x_0039')},
                                    { label:getLanguage('x_0040'),value:getLanguage('x_0040')},
                                    { label:getLanguage('x_0041'),value:getLanguage('x_0041')},
                                    { label:getLanguage('x_0042'),value:getLanguage('x_0042')}
                                ]
                            },{
                                label:getLanguage('z_0883'),
                                key:'theoryScore',
                                type:'text', 
                            },{
                                label:getLanguage('z_0884'),
                                key:'operationScore',
                                type:'text', 
                            },{
                                label:getLanguage('z_0885'),
                                key:'highestLevel',
                                type:'select',
                                required:true,
                                requiredMsg:getLanguage('z_0886'),
                                list:[
                                    { label:getLanguage('auto_676'),value:getLanguage('auto_676')},
                                    { label:getLanguage('auto_677'),value:getLanguage('auto_677')},
                                ]
                            },{
                                label:getLanguage('x_0055'),
                                key:'issuanceDate',
                                type:'date',
                                required:true,
                                requiredMsg:getLanguage('z_0887'),
                            },{
                                label:getLanguage('z_0888'),
                                key:'evaluationScore',
                                type:'text', 
                            },{
                                label:getLanguage('x_0056'),
                                key:'issuanceUnit',
                                type:'text',
                                required:true,
                                requiredMsg:getLanguage('z_0889'),
                            },{
                                label:getLanguage('x_0057'),
                                key:'certificateNumber',
                                type:'text',
                                required:true,
                                requiredMsg:getLanguage('z_0866'),
                            },{
                                label:getLanguage('x_0058'),
                                key:'expirationDate',
                                type:'date', 
                            },{
                                label:getLanguage('auto_2227'),
                                key:'fileId',
                                keyName:'fileName',
                                type:'upload',
                                paramName:'fromFile',
                                uploadData:{type:5},
                                url:'/mainFrame/Organize/uploadCefFile',
                                required:true,
                                requiredMsg:getLanguage('auto_2464'),
                            },{
                                label:getLanguage('4000_44'),
                                key:'remark',
                                type:'textarea', 
                            },{
                                label:getLanguage('z_0867'),
                                key:'description',
                                type:'textarea', 
                            },
                        ],
                        dialogTitle:getLanguage('z_0794'),
                        rowNumber:2,
                        labelWidth:'150px',
                        fromType:'ProfessionalQualify'
                    },
                    
                };
            },
            created(){
                this.userID = sGet("UserId")
                this.getPersonalInfo();
                this.getCourseNum();
                this.getClassNum();
                this.getExamNum();
                this.getQuestionairNum();
                this.getStudyProjectNum();
                this.getSkillTalentNum();
            },
            methods:{
                openCertsDialog(type){
                    openCerNumControlDlg({
                        type: type == 'certs' ? 'allCert' : 'medal',
                        id:sGet('UserId'),
                    })
    
                },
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
                            if(data && data.forStudy){
                                _this.courseNum = data.forStudy.records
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
                            if(data && data.forStudy){
                                _this.classNum = data.forStudy.records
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
                            if(data && data.forStudy){
                                _this.examNum = data.forStudy.records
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
                                _this.questionairNum = data.totalNum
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
                                _this.studyProjectNum = res.totalNum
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
                                _this.skillTalentNum = res.totalNum
                            }
                        },{
                            page: 1,
                            rows: 10000,
                            type: "forTalentTrain"
                        } 
                    );
                },
                
                goDetailPage(type){
                    switch (type) {
                        case "classtype": 
                            AddItem("trainWeb/TrainClass/myclass.jsp", getLanguage("3000_78"), true);
                            setTitle(getLanguage("3000_78"));
                            break;
                        case "course": 
                            AddItem("trainWeb/course/mycourse.jsp", getLanguage("4000_30"), true);
                            setTitle(getLanguage("4000_30"));
                            break;
                        
                        case "questionaire": 
                            AddItem("trainWeb/class/myquestionnaire.jsp", getLanguage("Questionnairetask"), true);
                            setTitle(getLanguage("Questionnairetask"));
                            break;
                        
                        case "exam": 
                            AddItem("trainWeb/class/myExamination.jsp", getLanguage("c_0007"), true);
                            setTitle(getLanguage("c_0007"));
                            break;
                        case "studyproject": 
                            AddItem("trainWeb/myStudyProjectPage.jsp", getLanguage("z_0562"), true);
                            setTitle(getLanguage("z_0562"));
                            break;
                        case "talent": 
                            AddItem("trainWeb/skillTalent/mySkillTraining.jsp", getLanguage("z_0625"), true);
                            setTitle(getLanguage("z_0625"));
                            break;
                            
                        
                    }
                },

                handleZoom(){
                    this.zoom = !this.zoom
                    if(this.zoom){
                        $('.nav-left').css('width','10px')
                    }else{
                        $('.nav-left').css('width','20%')
                    }
                },
                handleTabChange(e){
                    if(e.name === 'sixth'){
                        // InitCreateForm()
                    }

                },
                handleEdit(type){
                    let _this = this 
                    let url = ''
                    let selected = []
                    let _form = {}
                    
                    if(type === 'job'){ 
                        _form = this.jobFormParam
                        url = "/mainFrame/Organize/addOrEditProfessionalTitle"
                        selected = _this.$refs.childComponent.selectedItems 
                    }else{ 
                        _form = this.professFormParam
                        url = "/mainFrame/Organize/addOrEditProfessionalQualification"
                        selected = _this.$refs.childComponent2.selectedItems 
                    }
                    if(selected.length !== 1){
                        this.$message.warning(getLanguage('z_0999'))
                        return
                    }
                    _form.form.map((el,index)=>{
                        el.value = selected[0].cell[index+1]
                        if(el.type ==='openselect'){
                            el.valueid = selected[0].cell[17]
                            el.relateValueid = selected[0].cell[18]
                        }
                        if(el.type ==='upload'){
                            if(type === 'job'){
                                el.url = '/mainFrame/Organize/uploadProfessionalCefFile'
                                el.uploadData ={professionalId:selected[0].id}
                                el.keyName = selected[0].cell[16]
                            }else{
                                el.url = '/mainFrame/Organize/uploadProfessionalQualifyCefFile'
                                el.uploadData ={professionalQualifyId:selected[0].id}
                                el.keyName = selected[0].cell[16]

                            }
                        }
                    })
                    _form.edit = true

                    console.log('ids',selected,_form);
                    openCreateFormControl(_form,function(params) {

                        console.log('提交过来的数据',params);
                        let _p1 = {...params,professionalId:selected[0].id,employeeId:sGet("UserId")}
                        let _p2 ={...params,professionalQualifyId:selected[0].id,employeeId:sGet("UserId")}
                        let _p = type === 'job' ? _p1 :_p2
                        PostRequest(url,function(data) {
                            if(type === 'job'){
                                _this.$refs.childComponent.fetchData();
                            }else{
                                _this.$refs.childComponent2.fetchData();
                            }
                        }, _p);
                    })
                },
                handleAdd(type){
                    let _this = this
                    let form = {}
                    let url = ''
                    if(type === 'job'){
                        form = this.jobFormParam
                        url = "/mainFrame/Organize/addOrEditProfessionalTitle"
                    }else{
                        form = this.professFormParam
                        url = "/mainFrame/Organize/addOrEditProfessionalQualification"
                    }
                    form.edit = false
                    openCreateFormControl(form,function(params) {

                        console.log('提交过来的数据',params);
                        let _p = {...params,employeeId:sGet("UserId")}

                        PostRequest(url,function(data) {
                            if(type === 'job'){
                                _this.$refs.childComponent.fetchData();
                            }else{
                                _this.$refs.childComponent2.fetchData();
                            }
                        }, _p);
                    })
                },
                handleDelete(type){
                    let _this = this 
                    let url = ''
                    let ids = []
                    if(type === 'job'){ 
                        url = "/mainFrame/deleteProfessionalTitle"
                        ids = _this.$refs.childComponent.selectedItems.map(el=>{return el.id})
                    }else{ 
                        url = "/mainFrame/deleteProfessionalQualification"
                        ids = _this.$refs.childComponent2.selectedItems.map(el=>{return el.id})
                    }
                    let _p ={"ids":JSON.stringify(ids)}
                    
                    OpenConfirmDlg(  ""+getLanguage("auto_2289")+"?", function () {
                        PostRequest(url, function(data) {
                                if (data["result"] == 'Failed') {
                                    OpenMsgDlg(data["param"]);
                                }
                                if(type === 'job'){
                                    _this.$refs.childComponent.fetchData();
                                }else{
                                    _this.$refs.childComponent2.fetchData();
                                }
                            }, _p);
                        });
                },
                changeSwtichTab(type){
                    this.typeTab = type 
                },

            },
                
        });

        pselectCertsDom = new Vue({
            el: "#pessonalCertDlg",
            data: {
                files: [],
                lang:{
                        text1:getLanguage("z_0841"),
                        text2:getLanguage("4000_07"),
                        text3:getLanguage("auto_803"),
                        text4:getLanguage("auto_1540")
                    }
            },
            methods: {
                change: function(data){
                    this.data = Object.assign({}, data);
                },
                preview:function(url){
                    //预览
                    window.open("/mainFrame/trainWeb/userControl/preViewCommonFile.jsp?type="+"6"+"&file="+url , "_blank"); 
                },
                download:function(url){
                    //下载 
                    var alink = document.createElement('a');
                    alink.href = "/mainFrame/trainWeb/Course/downloadAttachFile?fileID="+ url;
                    document.body.appendChild(alink);
                    alink.click();
                    document.body.removeChild(alink); 
                },
                resize: function(flag){
                    // if(flag === "open"){
                    // 	$("#selectCertsTable").setGridWidth(getClientWidth()/1.19 - 500)
                    // }else{
                    // 	$("#selectCertsTable").setGridWidth(getClientWidth()/1.19 - 300)
                    // }        				
                }
            },

        })

        $("#pessonalCertDlg").dialog({
            closeText : ""+getLanguage("0000_close")+"",
            autoOpen : false,
            width : 600,
            height: 400,
            modal : true,
            appendTo : "form",
            resizable : true,
            title : getLanguage('z_0848'),
            buttons : [
                    {
                        text : ""+getLanguage("0000_cancle")+"",
                        "class" : "btn btn-default btn-minier",
                        click : function() {
                            $(this).dialog("close");
                        }
                    }
            ],
            close : function() {
                pselectCertsDom.data = {};
            }
        });
        pselectCertsDom.data = {};

    })


    function checkPessonalCertsFunc(id){
        //打开查看证书窗口
        formatAjaxToPromise({
            url: '/mainFrame/Organize/getCertsDetail',
            data: {id:id,token:sGet("token")},
            processData: true
        }).then((data)=>{
            //开启证书列表窗口
            if(!data||data.length==0){
                OpenMsgDlg(getLanguage('z_0849'));
                return;
            }
            for (let i = 0; i < data.files.length; i++) {
                const e = data.files[i];
                pselectCertsDom.$set(pselectCertsDom.files,i,data.files[i]);
                
            }
            $("#pessonalCertDlg").dialog("open");
        })
    }
</script> 
</html>