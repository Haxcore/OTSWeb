<%@ page language="java" contentType="text/html; charset=utf-8"
	pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title></title>
	<link rel="stylesheet" href="/mainFrame/trainWeb/css/eui.css" type="text/css" />
    <style>
    #pagesWrap {
        background: #ecf0f5!important;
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
    .el-select{
        min-width: 110px !important;
    }
    .el-button--mini.is-circle{
        padding: 5px !important;
    }
    .leftNav{
        width: 100%;
        height: calc(100vh - 40px);
        overflow: auto;
        padding: 13px 0 0 10px;
    }
    .leftNav::-webkit-scrollbar {
        width: 6px;
        height: 6px;
    }
    .leftNav::-webkit-scrollbar-thumb {
        background-color:#dddddd;
        border-radius: 6px;
    }
    #TalentTree .jstree-last a{
        width: 140px; 
        white-space: nowrap;
        overflow: hidden; 
        text-overflow: ellipsis; 
    }
    
    #TalentTree .jstree-icon{
        padding-top: 4px;
    }
    .jstree-apple-context{
        min-height: 30px !important;
    }
    </style>
</head>
<body>
<form class="talent_container">
    <%@ include file="../commonResource/jsp/head.jsp"%>
	<script type="text/javascript" src="/mainFrame/trainWeb/css/eui.js"></script>

    <div id="pagesWrap">
		<two-layout v-on:resize-func = "resize">
			<template  v-slot:left>
	      		<div class="leftNav">
                    <div id="TalentTree" class="Tree"></div>
	    		</div>
	   		</template>
	       	<template  v-slot:right> 
                <div style="margin-top: 13px;">
                    <el-tabs v-model="activeTab" @tab-click="handleTabClick">
                        <el-tab-pane label="<spring:message code='y_0030'/>" name="tab1">
                            <div style="display: flex;justify-content: space-between;">
                                <el-form :model="filterForm" :inline="true">
                                    <el-form-item >
                                        <el-button size="mini" type="primary"  @click="handleAdd"><spring:message code="y_0031"/></el-button>
                                        <el-button size="mini" type="primary" plain @click="handleClose('0')"><spring:message code="auto_2168"/></el-button>
                                        <el-button size="mini" type="primary" plain @click="handleClose('1')"><spring:message code="auto_2167"/></el-button>
                                    </el-form-item>
                                </el-form>
                                <el-form :model="filterForm" :inline="true">
                                    <el-form-item label="<spring:message code='y_0038'/>：" >
                                        <el-input v-model="filterForm.name"></el-input>
                                    </el-form-item>
                                    <el-form-item label="<spring:message code='auto_638'/>：" >
                                        <el-input v-model="filterForm.code"></el-input>
                                    </el-form-item>
                                    <!-- <el-form-item label="<spring:message code='auto_2165'/>">
                                        <el-select 
                                            style="min-width: 160px !important;"
                                            v-model="filterForm.isclose"
                                            placeholder="<spring:message code='auto_626'/>">
                                            <el-option label="<spring:message code='x_0004'/>" value="<spring:message code='x_0004'/>" ></el-option>
                                            <el-option label="<spring:message code='auto_1998'/>" value="<spring:message code='auto_1998'/>" ></el-option>
                                            <el-option label="<spring:message code='auto_1725'/>" value="<spring:message code='auto_638'/>" ></el-option>
                                        </el-select>
                                    </el-form-item> -->
                                    <el-form-item >
                                        <el-button size="mini" type="primary" plain @click="handleQuery"><spring:message code="0000_query"/></el-button>
                                        <el-button size="mini" @click="handleClear"><spring:message code="0000_clear"/></el-button>
                                       
                                    </el-form-item>
                                </el-form>
                              
                            </div>
                            <table id="talentMgrTable"></table>
                            <div id="talentMgrTable_nav"></div>
        

                        </el-tab-pane>
                        <el-tab-pane label="<spring:message code='y_0032'/>" name="tab2">

                            <el-form :model="studdentForm" :inline="true" style="margin: 10px 0 8px 0;">
                                <el-form-item label="<spring:message code='auto_1811'/>" style="margin-bottom: 0 !important;">
                                    <el-input v-model="studdentForm.name"></el-input>
                                </el-form-item>
                                <el-form-item style="margin-bottom: 0 !important;">
                                    <el-button type="primary" size="small" @click="staticQuery()"><spring:message code="0000_query"/></el-button>
                                    <el-button size="small" @click="staticClear()"><spring:message code="0000_clear"/></el-button>
                                </el-form-item>
                            </el-form>

                            <table id="statisticalTable"></table>
                            <div id="statisticalTable_nav"></div>
                            
                        </el-tab-pane>
                    </el-tabs>
                    
                   
                </div>

	   		</template>
	   	</two-layout>
	</div>
   
    <div id="commModify" style="display: none">
        <div style="display: flex;align-items: center;padding: 20px 0;">
            <span><spring:message code="auto_638"/>: </span>     
			<input type="text"  id="typeCode"	name="typeCode" placeholder="<spring:message code='auto_1546'/>" class=" TextBoxStyle" />&nbsp;&nbsp;
            <span><spring:message code="0000_root"/>: </span>
            <span class="required_prompt">*</span>
            <input type="text" id="Name" name="Name" class="TextBoxStyle required" style="flex: 1;margin-left: 10px;"/>
        </div>

    </div>
</form>


<script type="text/javascript">

    var talentLayout = null
    var title_add ='<spring:message code="0000_title_add" />';
    var title_edit = '<spring:message code="0000_title_edit" />';
    var title_del = '<spring:message code="0000_title_del" />';
    var langStr = getLangCode();

    $(function () {
        // 初始化两侧兰栏
        talentLayout = new Vue({
            el: "#pagesWrap",
            data: function() {
                return {
                    filterForm:{
                        name:'',
                        code:'',
                        isclose:''
                    },
                    studdentForm:{
                        name:''
                    },
                    planData: [],
                    resultData:[],
                    addForm:{
                        form:[{
                                label:''+getLanguage('y_0038'),//名称
                                key:'name',
                                type:'text',
                                required:true,
                            },{
                                label:''+getLanguage('y_0033'),//人才库类型
                                key:'typename',
                                keyid:'typeid',
                                type:'openselect',
                                opentype:'commonTree',
                                defaultValue:'',
                                defaultValueId:'',
                                commonTree:{
                                    url:'/mainFrame/trainWeb/queryTypeTree',
                                    rootid:'TalentTreeRoot'
                                },
                                required:true,
                                requiredMsg:''+getLanguage('auto_700')+'',
                                readonly:true,
                            },{
                                label:''+getLanguage('0000_starttime'),
                                key:'startTime',
                                type:'datetime',
                            },{
                                label:''+getLanguage('0000_endtime'),
                                key:'endTime',
                                type:'datetime',
                            },{
                                label:''+getLanguage('y_0034'),
                                key:'certType',
                                type:'select',
                                required:true,
                                defaultValue:'0',
                                list:[
                                    { label:''+getLanguage('y_0035'),value:'0'},
                                    { label:''+getLanguage('y_0036'),value:'1'},
                                ]
                            },{
                                label:''+getLanguage('0000_5'),
                                key:'intruction',
                                type:'textarea',
                                maxlength:100,
                            },{
                                label:''+getLanguage('z_0582')+'',
                                key:'fromFile',
                                keyName:'fileName',
                                type:'uploadPicture', 
                            },{
                                label:''+getLanguage('auto_1663'),//是否开放
                                key:'isOpen',
                                key:'isOpen',
                                type:'switch',
                                required:true,
                                defaultValue:0,
                                on:1,
                                off:0,
                            },{
                                label:''+getLanguage('auto_1664')+'',
                                key:'wfName',
                                keyid:'wfid',
                                type:'openselect',
                                wfType:'ApplyAddTalentTrainTable',
                                hidden:true,
                                opentype:'selectworkFlow',
                                required:true,
                                requiredMsg:''+getLanguage('auto_700')+'',
                                readonly:true,
                            },
                        ],
                        dialogTitle:''+getLanguage('y_0037'),
                        rowNumber:2,
                        labelWidth:langStr== 'EN' ? '200px':'115px',
                        fromType:'talentPool'
                    },
                    activeTab: 'tab1',

                  
                }
            },
            mounted() {
                
            },
            methods: {
                handleTabClick(e){
                    let tab= e.name
                    if(tab == 'tab2'){
                        reloadStaticjqgrid();
                    }else {
                        reloadjqgrid()

                    }
                },
                handleAdd(){
                    if (!hasRight("_OTSmgr_TalentTrain_Create_MGR") ) {
                        OpenMsgDlg("<spring:message code='0000_permission'/>");
                        return;
                    }
                    let _this = this
                    let oSelectNode = $("#TalentTree").jstree("get_selected");
                    let SelectedNode =getCurTree().jstree("get_selected");
                    let text =getCurTree().jstree("get_text", SelectedNode);

                    if(!IsNull($(oSelectNode).data("id"))){
                        this.addForm.form[1].defaultValue =   text 
                        this.addForm.form[1].defaultValueId =  $(oSelectNode).data("id") 
                    }
                    
                    openCreateFormControl(this.addForm,function(params) {

                        let formData = new FormData()
                        Object.keys(params).forEach(key => {
                            formData.append(key, params[key]);						        
                        });
                        formData.append("token", sGet("token"));

                        let postParm={
                            src:"/mainFrame/trainWeb/cert/addOrEditTalentTrain",
                            data:formData,
                            processData: false,
                            contentType: false,
                            needshowloading: true,
                            callback: function(res) {
                                if(res.result == 'success'){
                                    _this.$message.success(''+getLanguage('auto_2154'))
                                    reloadjqgrid()
                                } else if (res.result == 'Failed') {
                                    _this.$message.error(res.param);
                                }
                            },
                        };
                        PostRequestPlugin(postParm);

                    })
                },

                handleClose(type){
                    var ids = $("#talentMgrTable").jqGrid('getGridParam', 'selarrrow');
                    if(ids.length == 0) {
                        OpenMsgDlg(""+getLanguage("auto_2175")+"");
                        return ;
                    }
                    if ( ( type == 0 && !hasRight("_OTSmgr_TalentTrain_Close_MGR") ) || ( type == 1 && !hasRight("_OTSmgr_TalentTrain_Open_MGR") )  ) {
                        
                        var error = "";
                        $.each(ids, function(i, id) {
                            SendRequest("/mainFrame/trainWeb/queryTrainAdminRight", function (data) {
                                if(data["right"] != "true"){
                                    error +=  "<p>"+ $("#talentMgrTable").jqGrid('getRowData', id)["name"]+"</p>"; 
                                }
                            },{"id": id, "type": "forTalentTrain"}); 
                        });
                        if(error != "") {
                            OpenMsgDlg("<p>"+getLanguage("auto_2176")+":</p>" + error);
                            return;
                        }else {
                            this.openOrCloseTrainInner(type,ids);
                        }
                    } else {
                        this.openOrCloseTrainInner(type,ids);
                    }
                },
                openOrCloseTrainInner(param,selectedIds){
                    let msg = "";
                    let closeRow = [];
                    let openRow = [];
                    for (var i = 0; i < selectedIds.length; i++) {
                        let rowData = $("#talentMgrTable").jqGrid('getRowData', selectedIds[i]);
                        if(rowData.isClose ==''+getLanguage('auto_676')){
                            closeRow.push(rowData.name)
                        }else{
                            openRow.push(rowData.name)
                        }
                    }
                    // 0：结案 1：取消结案

                    if(param == 1) {
                        if(openRow.length>0){
                            let tip = openRow.join(';')
                            OpenMsgDlg(getLanguage('z_0831')+tip+getLanguage('z_0832'));
                            return
                        }
                        msg = ""+getLanguage("auto_2173")+"?";
                    } else {
                        if(closeRow.length>0){
                            let tip = closeRow.join(';')
                            OpenMsgDlg(getLanguage('z_0831')+tip+getLanguage('z_0833'));
                            return
                        }
                        msg="<div>"+getLanguage("auto_2174")+"?"+				
                            "<div style='display: flex;flex-direction: column;padding-top: 5px;border-top: 1px solid #ddd;margin-top: 10px;'>"+
                                "<div class='inputLabel' style='height: 30px;line-height: 30px;'>"+
                                    getLanguage('z_0834')+
                                "</div>"+
                                "<div class='inputCont'>"+
                                    "<select id='talent_canReview'>"+
                                        "<option value='-1' selected='selected'>"+ getLanguage('z_0835')+"</option>"+
                                        "<option value='0'>"+ getLanguage('z_0836')+"</option>"+
                                        "<option value='1'>"+ getLanguage('z_0837')+"</option>"+
                                    "</select>"+
                                "</div>"+
                            "</div></div>";
                    }	
                    OpenConfirmDlg(msg, function(param) {
                        let $jqgried = $("#talentMgrTable");
                        let selectid = $jqgried.jqGrid('getGridParam', 'selarrrow');
                        if (selectid.length == 0) {
                            OpenMsgDlg(getLanguage("auto_1288"));
                            return;
                        }
                        PostRequest("/mainFrame/trainWeb/OpenOrClose", function(data) {
                            if (data["result"] == "success") { 
                                $("#talentMgrTable").jqGrid('setGridParam', {
                                    datatype : 'json'
                                }).trigger('reloadGrid');
                            } else {
                                OpenBigMsgDlg(data["param"]);
                            }
                        }, {"ids": JSON.stringify(selectid), "state": param, "canReview": $("#confirmDlgcontent #talent_canReview").val()});
                    },param);	
                },

                handleQuery(){
                    reloadjqgrid()
                },
                staticQuery(){
                    reloadStaticjqgrid()
                },
                staticClear(){
                    this.studdentForm={
                        name:''
                    }
                },
                handleClear(){
                    this.filterForm={
                        name:'',
                        code:'',
                        isclose:''
                    }
                    $("#TalentTree").jstree("deselect_node");
                },
                resize(){

                }
            },
            
        })

        $("#talentMgrTable").jqGrid({
            url : '/mainFrame/trainWeb/cert/selectTalentTrainList',
            datatype : 'local',
            mtype : 'post',
            height : 250,
            width : getContentWidth()*0.8,
            postData : {
                "querycolumn":JSON.stringify(['id', 'code', 'name', 'type', 'startTime', 'endTime', 'createBy', 'createTime', 'state', 'isClose', 'intruction', 'wfid', 'visible', 'isOpen', 'fromFile','hasin','hasapply','studyNums','particlesNums','finishNums','oper']),
                "idcolumn" : "id",
            },
            colNames: [ 'ID',''+getLanguage('auto_638'),''+getLanguage('y_0038'),''+getLanguage('auto_1667'),''+getLanguage('0000_starttime'),''+getLanguage('0000_endtime'),''+getLanguage('4000_04'),''+getLanguage('4000_05'),''+getLanguage('4000_06'),''+getLanguage('auto_2083'), "intruction","wfid","visible","isOpen",'fromFile','hasin','hasapply', '<spring:message code="y_0008"/>','<spring:message code="y_0009"/>','<spring:message code="y_0010"/>','<spring:message code="4000_07"/>'],
            colModel : [
                {
                    name : 'id',
                    hidden : true,
                },{
                    name : 'code',
                    width : 50,
                },{
                    name : 'name',
                    width : 100,
                },{
                    name : 'type',
                    width : 130,
                },{
                    name : 'startTime',
                    width : 100,
                    sortable: false
                },{
                    name : 'endTime',
                    width : 100,
                },{
                    name : 'createBy',
                    width : 70,
                },{
                    name : 'createTime',
                    width : 100,
                },{
                    name : 'state',
                    width : 70,
                },{
                    name : 'isClose',
                    width : 70,
                    sortable: false,
                },{
                    name : 'intruction',
                    width : 70,
                    hidden: true,
                },{
                    name : 'wfid',
                    width : 70,
                    hidden: true,
                },{
                    name : 'visible',
                    width : 70,
                    hidden: true,
                },{
                    name : 'isOpen',
                    width : 70,
                    hidden: true,
                },
                {
                    name : 'fromFile',
                    width : 100,
                    hidden : true
                },
                {
                    name : 'hasin',
                    width : 100,
                    hidden : true
                },
                {
                    name : 'hasapply',
                    width : 100,
                    hidden : true
                },
                {
                    name : 'studyNums',
                    width : 100,
                    hidden : true
                 },
                {
                    name : 'particlesNums',
                    width : 100,
                 },
                {
                    name : 'finishNums',
                    width : 100,
                 },
                 {
                    name : 'oper',
                    width : 85,
                    sortable: false,
                    classes: "toolTipCell",
                    title:false,
                    label:''+getLanguage('4000_07')+'',
                    formatter : function(cellvalue, options, rowObject) {

                        let Fun = "onclick=openTalentMgrPage(this)"; 
                        let publishOrStop = "onclick=talentPublishOrStopFuc(this)";
                        let paramObject={};
                        for(let i=0;i<rowObject.length-1;i++){
                            paramObject[i]=rowObject[i];
                        }
                        paramObject=JSON.stringify(paramObject).replace(/"/g, '&quot;');

                        let cellParam=rowObject[8] ===''+getLanguage('4000_10') ? 0 : 1;

                        return	'<div class="btn-group table-btns" >' 
                        + "<Button type='button' class='iconBtn btn-manage'  " + Fun + " public= '" + cellParam + "' rowid= '" + options.rowId + "' ><span class='toolTip-top'>"+getLanguage("auto_2086")+"</span></Button>"
            
                        +(rowObject[8] == getLanguage('4000_10') ? 
                            "<Button type='button'  class='iconBtn btn-publish'' " + publishOrStop +" rowid= '" + options.rowId + "' ><span class='toolTip-top'>"+getLanguage("z_0054")  +"</span></button>"
                            :"<Button type='button'  class='iconBtn btn-pause'' " + publishOrStop +" rowid= '" + options.rowId + "' ><span class='toolTip-top'>"+getLanguage("auto_2100")  +"</span></button>")
                                       
                        +"</div>"
                        ;
                    }
                }
                ], 
            viewrecords : true,
            sortname:"createTime",
			sortorder:'desc',
            rowNum : 30,
            multiselect: true,
            rowList : [ 30, 50, 100 ],			
            pager : $("#talentMgrTable_nav"),
            loadComplete : function() {
                var table = this;
                setTimeout(function() {
                    updatePagerIcons(table);
                }, 0);
            }
        });

        $("#talentMgrTable").jqGrid('navGrid', "#talentMgrTable_nav", {
            edit : false,
            editicon : 'ace-icon fa fa-pencil blue',
            add : false,
            addicon : 'ace-icon fa fa-plus-circle purple',
            search : false,
            del : hasRight("_OTSmgr_TalentTrain_Delete_MGR"),
            delfunc : function() {
                
                let $jqgried = $("#talentMgrTable");
                let selectid = $jqgried.jqGrid('getGridParam','selarrrow');
                let rowData = []
                if (selectid.length == 0) {
                    OpenMsgDlg(""+getLanguage("auto_2671")+"");
                    return;
                }
                for (let i = 0; i < selectid.length; i++) {
                    const element = selectid[i];
                    let row = $jqgried.jqGrid('getRowData', element);
                    rowData.push(row)
                }
                let hasPublish = rowData.find(el=>{return el.state == ''+getLanguage('auto_1670')})
                let tip = hasPublish ? ''+getLanguage('y_0041') : ''+getLanguage("auto_1994")
                        
                OpenConfirmDlg( tip, function() {
                    var $jqgried = $("#talentMgrTable");
                    var selectid = $jqgried.jqGrid( 'getGridParam', 'selarrrow');
                    if (selectid.length == 0) {
                        return;
                    }

                    var param = {"ids" : JSON.stringify(selectid)};
                    PostRequest("/mainFrame/trainWeb/cert/deleteTrainPlan", function(data) {
                        if (data["result"] == 'Failed') {
                            OpenMsgDlg(data["param"]);
                        }
                        reloadjqgrid();
                    }, param);
                });
            },
            delicon : 'ace-icon fa fa-trash-o red',
            refresh : true,
            refreshicon : 'ace-icon fa fa-refresh green'
        });
        setJqgridWidthAutoAttr("talentMgrTable", "talentMgrTable_nav");
        resizeGirdHeight("talentMgrTable");
        reloadjqgrid();


        $("#statisticalTable").jqGrid({
            url : '/mainFrame/trainWeb/cert/queryTrainingTalents',
            datatype : 'local',
            mtype : 'post',
            height : 250,
            width : getContentWidth()*0.8,
            postData : {
                "querycolumn":JSON.stringify(['id', 'code', 'name', 'talentType', 'talentPlan', 'talentCertNums', 'certNums', 'medalNums','oper']),
                "idcolumn" : "id",
            },
            colNames: [ 'ID',''+getLanguage('auto_638'),''+getLanguage('auto_1811'),''+getLanguage('auto_1667'),''+getLanguage('y_0038'), '' + getLanguage('x_0077'), ''+getLanguage('x_0078'),''+getLanguage('y_0040'),''+getLanguage('4000_07')],
            colModel : [
                {
                    name : 'id',
                    hidden : true,
                },{
                    name : 'code',
                    width : 50,
                },{
                    name : 'name',
                    width : 100,
                },{
                    name : 'talentType',
                    width : 130,
                },{
                    name : 'talentPlan',
                    width : 130,
                },{
                    name : 'talentCertNums',
                    width : 80,
                    formatter : function(cellvalue, options, rowObject) {
                        let lookFunc = "onclick=goNumDetail(this)";
                        return '<span style="color:#2a54d1;cursor: pointer" '+ lookFunc + ' type="talentCert" '+'rowid="' + rowObject[0] + '">' + cellvalue +"</span>";
                    }
                },{
                    name : 'certNums',
                    width : 80,
                    formatter : function(cellvalue, options, rowObject) {
                        let lookFunc = "onclick=goNumDetail(this)";
                        return '<span style="color:#2a54d1;cursor: pointer" '+ lookFunc + ' type="trainingCert" '+'rowid="' + rowObject[0] + '">' + cellvalue +"</span>";
                    }
                },{
                    name : 'medalNums',
                    width : 80,
                    formatter : function(cellvalue, options, rowObject) {
                        let lookFunc = "onclick=goNumDetail(this)";
                        return '<span style="color:#2a54d1;cursor: pointer" '+ lookFunc + ' type="medal" '+'rowid="' + rowObject[0] + '">' + cellvalue +"</span>";
                    }
                },{
                    name : 'oper',
                    width : 85,
                    sortable: false,
                    classes: "toolTipCell",
                    title:false,
                    label:''+getLanguage('4000_07')+'',
                    formatter : function(cellvalue, options, rowObject) {
                        let lookFunc = "onclick=openStaticFunc(this)";
                        return  '<div class="btn-group" >' +
                            "<button  type='button' class='btn btn-primary btn-sm'  " + lookFunc + " rowid= '" + options.rowId + "' >"+getLanguage("auto_655")+"</button>"
                            +"</div>"
                        ;
                    }
                }], 
            viewrecords : true,
            sortname:"name",
			sortorder:'desc',
            rowNum : 30,
            multiselect: true,
            rowList : [ 30, 50, 100 ],			
            pager : $("#statisticalTable_nav"),
            loadComplete : function() {
                var table = this;
                setTimeout(function() {
                    updatePagerIcons(table);
                }, 0);
            }
        });

        $("#statisticalTable").jqGrid('navGrid', "#statisticalTable_nav", { //navbar options
            edit : false,
            editicon : 'ace-icon fa fa-pencil blue',
            add : false,
            addicon : 'ace-icon fa fa-plus-circle purple',
            search : false,
            del : false,
            delicon : 'ace-icon fa fa-trash-o red',
            refresh : true,
            refreshicon : 'ace-icon fa fa-refresh green'
        });
        setJqgridWidthAutoAttr("statisticalTable", "statisticalTable_nav");
        resizeGirdHeight("statisticalTable",200);


       
        // 左侧树相关的方法

        $("#commModify").dialog({ closeText: '<spring:message code="0000_close" />',
            autoOpen: false,
            width: 500,
            modal: true,
            appendTo: "form",
            buttons : [ {
                    text : '<spring:message code="0000_ok" />',
                    "class" : "btn btn-primary btn-minier",
                    click : function() {
                        
                        if ($("#Name").valid()) {
                            if($("#Name").val().length > 50){
                                OpenMsgDlg(getLanguage('z_0838'))
                                return
                            }
                            var Title = $("#commModify").dialog("option", "title"); 
                            
                            if (Title == title_add) {

                                var selectedNode = (getCurTree().jstree("get_selected")); 
                                PostRequest(  "/mainFrame/trainWeb/addCommtree", AddNodeCallback, {   "rootid": getCurRootId(), "parentid": $(selectedNode).data("id"),"Code": $("#typeCode").val(),  "Name": $("#Name").val()  });
                            } else {
                                var selectedNode = (getCurTree().jstree("get_selected"));
                                PostRequest("/mainFrame/trainWeb/editCommtree", ModifyNodeCallback, { "rootid": getCurRootId(), "id": $(selectedNode).data("id"), "Code": $("#typeCode").val(),  "Name": $("#Name").val()  });

                            }
                        }
                    }
                },{
                        text : '<spring:message code="0000_cancle" />',
                        "class" : "btn btn-default btn-minier",
                        click : function() {
                            $(this).dialog("close");
                            resetValidator(); //清除校验
                        }
                    }
            ],
            
            close: function () {
                resetValidator(); //清除校验
            }
        });


        var menuitems = {};

        if (hasRight("2000AddTalent")   ) {
            menuitems["create"] = {
                "separator_before": false,
                "separator_after": true,
                "label": ""+getLanguage("auto_1552")+"",
                "icon": "images/jstreeicon/page_white_add.png",
                "action": function (obj) { AddNode(); }
            };
        } else {
            menuitems["create"] = null;
        }

        if (hasRight("2000EditTalent")   ) {
            menuitems["rename"] = {
                "separator_before": false,
                "separator_after": true,
                "label": ""+getLanguage("3000_45")+"",
                "icon": "images/jstreeicon/page_white_edit.png",
                "action": function (obj) { OnModify(); }
            };
        } else {
            menuitems["rename"] = null;
        }

        if (hasRight("2000DeleteTalent")  ) {
            menuitems["remove"] = {
                "separator_before": false,
                "separator_after": true,
                "label": ""+getLanguage("0000_title_del")+"",
                "icon": "images/jstreeicon/cut.png",
                "action": function (obj) { DelNode(); }

            };
        } else {
            menuitems["remove"] = null;
        }

        menuitems["ccp"] = null;
        menuitems["reflashtree"] = {
            "separator_before": false,
            "separator_after": true,
            "label": ""+getLanguage("3000_47")+"",
            "icon": "images/jstreeicon/door.png",
            "action": function (obj) { reflashtree(); }

        };
        $("#TalentTree").on('loaded.jstree', function () {
        // 树形结构创建成功后执行的逻辑
        	resetTreeLi()
        });
        buildTree($("#TalentTree"), "TalentTreeRoot",menuitems);//人才树类型TalentTreeRoot
  
    })

    function goNumDetail(target) {
        openCerNumControlDlg({
            type:$(target).attr('type'),
            id:$(target).attr('rowid'),
        })
    }

    function reloadjqgrid(params) {
        let oSelectNode = $("#TalentTree").jstree("get_selected");
        let param = {
            title: talentLayout?.filterForm?.name,
            code:talentLayout?.filterForm?.code,
            typeid: $(oSelectNode).data("id") || "",
            auth_range:"_OTSmgr_TalentTrain_View_MGR"
        };
        
        $('#talentMgrTable').jqGrid("clearGridData");
        $("#talentMgrTable").jqGrid('appendPostData', param);
        $("#talentMgrTable").jqGrid('setGridParam', {
            datatype : 'json'
        }).trigger('reloadGrid');
                                
    }

    function reloadStaticjqgrid(params) {
        let oSelectNode = $("#TalentTree").jstree("get_selected");
        let param = {
            ename: talentLayout.studdentForm.name,
            overTime: '',
            typeid: $(oSelectNode).data("id") || "",
        };
        $('#statisticalTable').jqGrid("clearGridData");
        $("#statisticalTable").jqGrid('appendPostData', param);
        $("#statisticalTable").jqGrid('setGridParam', {
            datatype : 'json'
        }).trigger('reloadGrid');
    }


    function openStaticFunc(target) {
        openTalentResultDetail({
            id:$(target).attr('rowid')
        })
    }

    function openTalentMgrPage(target) {

        let row=$("#talentMgrTable").jqGrid("getRowData",$(target).attr("rowid"));
        if (!hasRight("_OTSmgr_TalentTrain_Detail_MGR")  ) {
            // 如果为创建人或者拥有管理员权限则可以设置管理员
            PostRequest("/mainFrame/trainWeb/queryTrainAdminRight", function (data) {
                
                if(data["right"] != "true"){
                        OpenMsgDlg("<spring:message code='0000_permission'/>");
                        return false;
                }else{
                    //打开权限设置页面
                    parent.AddItem("organizeWeb/talent/talent.jsp?id="+ $(target).attr("rowid") + "", row.name ,false );

                    return false;
                }
            },{"id":$(target).attr("rowid"),"type":"forTalentTrain"});
        }else{
            parent.AddItem("organizeWeb/talent/talent.jsp?id="+ $(target).attr("rowid") + "", row.name ,false );
            return false;
        }
    }

    function talentPublishOrStopFuc(target) {
        if (!hasRight("_OTSmgr_TalentTrain_Detail_MGR") ) {
            //是否被设为管理员
            SendRequest( "/mainFrame/trainWeb/queryTrainAdminRight", function (data) {
                if (data["right"] != "true") {
                    OpenMsgDlg("<spring:message code='0000_permission'/>");
                    return false;
                } else {
                    publishCallBack(target)
                    return false;
                }
            },{"id": $(target).attr("rowid")});
        }else{
            publishCallBack(target)
            return false;
        }
    }

    function publishCallBack(target) {
        SendRequest("/mainFrame/trainWeb/cert/publishOrStop",
            function(data) {
                if (data["result"] == "success") {
                    if(data["param"]=="publish") {
                        //修改列表值
                        $("#talentMgrTable").jqGrid("setCell",$(target).attr("rowid"),"state",""+getLanguage('4000_10'));
                        $("#talentMgrTable").jqGrid("setCell",$(target).attr("rowid"),"state",""+getLanguage('4000_10')).trigger('reloadGrid');
                    }else{
                        $("#talentMgrTable").jqGrid("setCell",$(target).attr("rowid"),"state",""+getLanguage('z_0054'));
                        $("#talentMgrTable").jqGrid("setCell",$(target).attr("rowid"),"state",""+getLanguage('z_0054')).trigger('reloadGrid');
                    }
                }else if(data.result =='Failed' && data.param){
                    OpenBigMsgDlg(data.param)

                }else{
                    OpenMsgDlg(getLanguage("z_0830"));
                }
            }, {"id": $(target).attr("rowid")  });
    }


    function getCurRootId(){
        return "TalentTreeRoot";
    }


    function getCurTree(){
        return $("#TalentTree");
    }


    function ModifyNodeCallback(data) {

        if (data["result"] == "success") {
            reflashtree();
            $("#commModify").dialog("close");
            resetValidator(); //清除校验
        }else {
            OpenMsgDlg(  data["param"])
        }
    }


    function AddNodeCallback(data) {

        if (data["result"] == "success") {
            reflashtree();
            $("#Name").val("");
            $("#typeCode").val("");
            $("#commModify").dialog("close");
            resetValidator(); //清除校验
        }
        else {
            OpenMsgDlg(  data["param"])
        }
    }


    function DeleteNodeCallback(data, param) {
        if (data["result"] == "success") {
            var selectedNode = param;
            var jsondata = getCurTree().jstree("delete_node", selectedNode);
        }
        else {
            OpenMsgDlg( data["param"])
        }
    }


    function AddNode() {
        console.log('AddNode');
        $("#Name").val("");
        $("#typeCode").val("");
        $("#commModify").dialog("option", { title: title_add });
        $("#commModify").dialog("open");
    }


    function OnModify() {

        var SelectedNode =getCurTree().jstree("get_selected");
        var text =getCurTree().jstree("get_text", SelectedNode);

        $("#Name").val("");
        $("#typeCode").val("");

        if (text.indexOf(":") >= 0) {
            $("#typeCode").val(text.substring(0, text.indexOf(":")));
            $("#Name").val(text.substring( text.indexOf(":")+1));

        }else{
            if (text.indexOf("(") >= 0) {
                $("#Name").val(text.substring(0, text.indexOf("(")));
                $("#commModify_default").val("1");
            }else{
                $("#Name").val(text);
                $("#commModify_default").val("0");
            }
        }

        $("#commModify").dialog("option", { title: title_edit });
        $("#commModify").dialog("open");
    }


    function DelNode() {
        var selectedNode = (getCurTree().jstree("get_selected"));
        OpenConfirmDlg( ""+getLanguage("auto_1538")+"?", function (param) {

            PostRequest("/mainFrame/trainWeb/delCommtree", function (data) {

                if(data["result"] == "Failed") {
                    OpenMsgDlg(data["param"]);
                    return;
                }
                DeleteNodeCallback(data, param);

            }, { "id": $(param).data("id"),   "rootid": getCurRootId()}
            );
        }, selectedNode);
    }


    function reflashtree() {
        getCurTree().jstree("refresh", -1);
    }

	// 设置树形结构标题的title属性
    function resetTreeLi() {
      

        var treeElement = document.getElementById('TalentTree');
        var aTags = treeElement.querySelectorAll('a');


        for (var i = 0; i < aTags.length; i++) {
        var aTag = aTags[i];
        var text = aTag.innerText;
        aTag.setAttribute('title', text);
        }
 
    }
    function buildTree($tree, rooid,menuitems){
	    $tree.jstree({
            "json_data":{
                "ajax": {
                	"type" : "post",
                    "url": "/mainFrame/trainWeb/queryTypeTree",
                    "dataType": "json",
                    "data": {   "rootid": rooid ,"token":sGet("token")}
                }
            },
		    "contextmenu":{
                select_node: true,
                items: menuitems
            },
		    "themes":{
                "theme": "apple"
            },
		    "plugins": ["themes", "json_data", "ui", "contextmenu"]
		    }).bind("select_node.jstree", function (event) {

                let offsetHeight = event.target.offsetHeight
                console.log('open_node',offsetHeight,getClientHeight(),event);

                if(offsetHeight > getClientHeight()){
                    console.log('大于');
                    let element = $('.jstree-apple-context');
                    setTimeout(() => {
                    // element.attr('style','top',(getClientHeight()-50)+'px !important')
                    element.css('top','400px')
                        
                    }, 50);
                }

                if(talentLayout.activeTab == 'tab1'){
                    reloadjqgrid();

                }else{
                    reloadStaticjqgrid()

                }

		}).bind("load_node.jstree", function (e, data) {
             data.inst.open_all(-1); 
        });
    }

</script>
</body>
</html>
