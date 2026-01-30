<%@ page language="java" contentType="text/html; charset=utf-8"
	pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title></title>
    <style>
    	html, body, form, #courseCenterPage, #pagesWrap{
    		height: 100%;
    		overflow: hidden;
    		background-color: #ecf0f5;
    	}
    	.fd-wrap{
	    	width: 100%;
		    padding-left: 12px;
		    overflow-x: hidden;
    	}
    	.twolayoutCom{
    		overflow: hidden;
    	}
    	.entryDisable{
    		opacity: 0.5;
        }
        .inputWrapCom .inputLabel{
            width: 40px !important;
        }
        .list-card{
            margin-bottom: 20px;
            padding: 5px;
		    transition: all 0.08s;

        }
        .list-card:hover{
		    transform: scale(1.05);
            border-radius: 4px;
            box-shadow: 0 2px 12px 0 rgba(0,0,0,0.25);
        }
        .list-title{
            font-size: 16px;
            line-height: 26px;
            font-weight: 600;
            color: #000;
            margin-top: 7px;
            overflow: hidden;
            text-overflow: ellipsis;
            white-space: nowrap;
        }
        .list-time{
            font-size: 14px;
            line-height: 23px;
            overflow: hidden;
            text-overflow: ellipsis;
            white-space: nowrap;
        }
        .allin{
            color: #34bc41;
        }
        .twolayoutCom .two-layout-right{
            overflow-y: hidden;
        }
    </style>
</head>
<body>
    <form>
        <%@ include file="../../commonResource/jsp/head.jsp"%>
        <link rel="stylesheet" href="/mainFrame/trainWeb/css/eui.css" type="text/css" /> 
        <script type="text/javascript" src="/mainFrame/trainWeb/css/eui.js"></script>

        <div id="courseCenterPage">
            <div id="pagesWrap">
                <two-layout v-on:resize-func = "resize">
	                <template  v-slot:left>
                        <div class="fd-wrap" style="height: 96%">
                            <div id="fd" class="diF" style="margin: 0px;flex-direction: column;height: 100%">	
	                            <legend style="padding-top: 10px;margin-bottom: 0px;"><spring:message code='x_0440'/></legend>
	                            <div class="tree-container" style="overflow: auto; flex:1;">
	                                <div id="PositionTree" style="margin-top: 10px; margin-left: 10px">
	                                </div>
	                            </div>
                            </div>
	                    </div>
	                 </template>
	                <template  v-slot:right> 
                        <div id="rightcontent" style="width: 100%; margin-top: 10px;   ">
                        	<div class="row-fluid diF" style="justify-content: space-between;">
                                <div style="display: flex;">
                                    <input-wrap>
                                        <template  v-slot:input-label >                                                                             
                                            <spring:message code="auto_638" />
                                        </template>
                                        <template  v-slot:input-info >
                                            <input v-model="code" type="text" id="filter_code" class="col-md-12 filter_cell" style="width: 300px"/>
                                        </template>
                                    </input-wrap>
                                    
                                    <input-wrap style="margin-left: 50px;">
                                        <template  v-slot:input-label >
                                            <spring:message code="c_0007" />
                                        </template>
                                        <template  v-slot:input-info >
                                            <input v-model="eName" type="text" id="filter_name" class="col-md-12 filter_cell" style="width: 300px"/>
                                        </template>
                                    </input-wrap>
                                </div>
                        		
				                <div style="display: flex;align-items: center;">
			                        <button type='button' class="newBtn btn-search " id="query" @click="onSearch">
			                            <spring:message code="0000_query" />
			                        </button>
			                        <button type='button' class="newBtn btn-reset " id="clear">
			                            <spring:message code="0000_clear" />
                                    </button>
                                    <button type='button' class="newBtn btn-changeList" @click="changePanel"></button>
                                    
			                    </div>
				            </div>
                            <div id="tabs"   style="margin-top: 15px;">
                                <ul v-show="ifshowList" v-infinite-scroll="load" class="tabList" style="overflow:auto;overflow-x: hidden; height:calc(100vh - 125px);">
                                    
                                    <el-row :gutter="20" v-if="showList.length>0">
                                        <el-col :span="3" v-for="(item,i) in showList" :key="item.id" >
                                            <div class="list-card" >
                                                <img :src="JSON.parse(item.cell[13]).imgUrl ? JSON.parse(item.cell[13]).imgUrl: '../trainWeb/img/default.jpg'" width="100%" height="100" style="border-radius: 4px;" alt="">
                                                <div class="list-title">{{item.cell[1]}}</div>				 

                                                <div class="list-time"><spring:message code="auto_1170" />：{{item.cell[12]}}</div>
                                                <div class="list-time"><spring:message code="auto_1773" />：{{item.cell[11]}}</div>
                                                <div class="list-time" style="display: flex;"><spring:message code="4000_28" />：
                                                    <span :class="[item.cell[8] ? 'allin' :'']">{{item.cell[8] ? z_0408 : z_0409}}</span>
                                                    <span v-if="!item.cell[8]"  style="flex: 1;text-align: end;color: #0077be;">
                                                        <i class='glyphicon  glyphicon-plus ' style='cursor: pointer;padding:0 6px;' title="<spring:message code='auto_2245'/>"  v-on:click="apply(item.cell[0])"></i>
                                                    </span>
                                                </div>
                                            </div>
                                        </el-col>
                                    </el-row>
                                    <div  v-else style="display: flex;justify-content: center;margin-top: 50px;">
                                        <div>
                                            <img src="/mainFrame/commonResource/images/kong.svg" alt="">
                                            <div style="text-align: center; font-size: 16px;"><spring:message code='x_0438'/></div>
                                        </div>
                                        
                                    </div>
                                    
                                </ul> 
	                            <div id="info_basic2" style="width: 100%" v-show="!ifshowList">
	                                <table id="grid-exam-table"></table>
	                                <div id="grid-exam-pager"></div>
	                            </div>
	                        </div>
	                    </div>
	                </template>
                </two-layou>
            </div>
        </div>
    </form>
    <script type="text/javascript">
        var examCenterPageVue = null;
        
        function hasApplied(target){
            OpenMsgDlg(getLanguage('x_0441'));
        }

        function apply(target) {
            var param = {"id":$(target).attr("rowid"),"type":"apply"};
            
            PostRequest("/mainFrame/trainWeb/ExaminationPageFolder/addEmployeeExaminationMember",function(data) {			
                if(data["result"] == "success")	
                {		
                    OpenMsgDlg(getLanguage('x_0280'));
                    reloadjqgrid();
                }
                    
            },param);
            return;
        }
        function initTree() {
            $("#PositionTree").jstree(
                {
                    "json_data":{
                    "ajax": {
                        "type" : "post",
                        "url": "/mainFrame/trainWeb/queryTypeTree",
                        "dataType": "json",
                        "data": {   "rootid": "3","token":sGet("token") }
                    }
                },
                "themes": {
                    "theme": "apple"
                },
                "plugins": ["themes", "json_data", "ui"]
            }).bind("select_node.jstree", function (e, data) {
            	var id = $("#PositionTree").jstree("get_selected").data("id");
                examCenterPageVue.treeId = id;
                examCenterPageVue.onSearch();
            	
            }).bind("load_node.jstree", function (e, data) { 
                data.inst.open_all(-1); 
            });
        }
        $(function () {
            examCenterPageVue = new Vue({
                el: "#pagesWrap",
                data: function() {
                    return {
                        treeId: "",
                        count: 0,
                        ifshowList:true,
                        showList:[],
                        total:0,
                        pageIndex:1,
                        pageSize:24,
                        code:'',
                        eName:'',
                        z_0408: getLanguage('z_0408'),
                        z_0409: getLanguage('z_0409')
                    }
                },
                created() {
                    this.getListData()
                },
                methods: {
                    getListData(){
                        let _this = this
                        var postParm={
                            src: "/mainFrame/trainWeb/ExaminationPageFolder/selectExamination?selecttype=forcenter",
                            data:{"querycolumn": JSON.stringify(['id','name','type','creator','createtime','remark','start','end','hasin','memid','paperId','passscore','totalscore','oper']),
                                "idcolumn": "id",
                                "page":_this.pageIndex,
                                "rows":_this.pageSize,
                                "code":_this.code,
                                "name":_this.eName,
                                "sidx": "createtime",
                                "typeid":_this.treeId,
                                "sord": "desc"} ,
                            callback:function(data) {
                                
                                if (data && data.rows) {
                                    _this.showList = _this.showList.concat(data.rows)                                 
                                    _this.total =data.records
                                }
                                return;
                            },
                        };
                        PostRequestPlugin(postParm)
                    },
                    changePanel(){
                        this.ifshowList = !this.ifshowList
                        this.onSearch()
                    },
                    onSearch(){
                        if(this.ifshowList){
                            this.pageIndex=1
                            this.showList=[]
                            this.getListData()
                        }else{
                            reloadjqgrid()
                        }
                    },
                    load(){
                        this.pageIndex++;
                        this.getListData()
                    },
                    resize() {
                        setTimeout(function() {
                        	iframeResizeLoad();
                        }, 0)
                    },
                    apply(id){
                        var param = {"id":id,"type":"apply"};
                        var that =this;
                        PostRequest("/mainFrame/trainWeb/ExaminationPageFolder/addEmployeeExaminationMember",function(data) {			
                            if(data["result"] == "success")	
                            {		
                                OpenMsgDlg(getLanguage('x_0280'));
                                that.onSearch();
                            }
                                
                        },param);
                    }
                }
            })
            initTree();
           
            $("#clear").click(function () {
                $(".filter_cell").val("");
                $("#filter_state").val("-1");
                examCenterPageVue.code=''
                examCenterPageVue.eName=''
                examCenterPageVue.onSearch()
                return false;
            });


            $("#grid-exam-table").jqGrid({
                url: '/mainFrame/trainWeb/ExaminationPageFolder/selectExamination?selecttype=forcenter',
                datatype: 'local',
                mtype: 'post',
                height: getClientHeight() - 160,
                width: $(".two-layout-right").width() - 30,
                postData: {
                    "querycolumn": JSON.stringify(['id','code','name','type','creator','createtime','remark','filePath','fileUrl','hasin','memid','paperId','passscore','totalscore']),
                    "idcolumn": "id"
                },
                colNames: [
                'id',
                 getLanguage("auto_638"),
                 getLanguage("auto_1808"),
                 getLanguage("4000_02"),
                 getLanguage("4000_04"),
                 getLanguage("4000_05"),
                 getLanguage("4000_44"),
                'filePath',
                'fileUrl',
                'hasin',
                'memid',
                'paperId',
                 getLanguage("auto_1773"),
                 getLanguage("auto_1170"),
                 getLanguage("4000_07"),
                ],
                colModel: [
                    {
                        name: 'id',
                        width: 60,
                        hidden: true,
                        editable: true
                    }, {
                        name: 'code',
                        width: 100,
                        classes: "tomit",
                    },
                    {
                        name: 'name',
                        width: 100,
                        classes: "tomit",
                    },
                    {
                        name: 'type',
                        classes: "tomit",
                        width: 100
                    },

                    {
                        name: 'creator',
                        width: 100
                    },
                    {
                        name: 'createtime',
                        width: 100
                    },
                    {
                        name: 'remark',
                        width: 100,
                        classes: "tomit",
                    },
                    {
                        name: 'filePath',
                        width: 100, 
                        hidden: true
                    },
                    {
                        name: 'fileUrl',
                        width: 100, 
                        hidden: true
                    },
                    {
                        name: 'hasin',
                        width: 100, 
                        hidden: true
                    },
                    {
                        name: 'memid',
                        width: 100, 
                        hidden: true
                    },
                    {
                        name: 'paperId',
                        width: 100, 
                        hidden: true
                    },
                    {
                        name: 'passscore', 
                         width: 100
                    },
                    {
                        name: 'totalscore',
                        classes: "tomit",
                        width: 100
                    },
                    {
                        name: 'oper',
                        width: 100,
                        formatter: function (cellvalue,
                            options, rowObject) {
                            var hasin = rowObject[9] || false;
                            var disabelClass = hasin ? "entryDisable" : ""; 
                            var descText= hasin ? getLanguage("z_0408"): getLanguage("auto_2247");

                            var Fun = !hasin ? "onclick=apply(this)" :"onclick=hasApplied(this)";
                            return '<div class="btn-group" >' 
                            	+ "<button "
                            	+ " type='button' class='btn btn-primary btn-sm " + disabelClass + "'  " 
                                + Fun 
                                + " rowid= '"     
                                + options.rowId 
                            	+ "' >"+descText+"</button>"
                                + "</div>"
                                ;
                        }
                    }],
                viewrecords: true,
                rowNum: 30,
                rowList: [30, 50, 100],
                pager: $("#grid-exam-pager"),
                sortname: "createtime",
                sortorder: "desc",
                multiselect: false,
                loadComplete: function () {
                }
            });
            $("#grid-exam-table").jqGrid(
                'navGrid',
                "#grid-exam-pager",
                { //navbar options
                    edit: false,
                    editicon: 'ace-icon fa fa-pencil blue',
                    add: false,
                    addicon: 'ace-icon fa fa-plus-circle purple',
                    search: false,
                    editfunc: function () {

                    },
                    addfunc: function () {

                    },
                    del: false,
                    delfunc: function () {
                    },
                delicon: 'ace-icon fa fa-trash-o red',
                refresh: true,
                refreshicon: 'ace-icon fa fa-refresh green'
            });
            setJqgridWidthAutoAttr("grid-exam-table", "grid-exam-pager");
            reloadjqgrid();
        });

        function reloadjqgrid() {
            var param = {
                "type": $("#filter_type").val(),
                "name": $("#filter_name").val(),
                "code":$("#filter_code").val(),
                "state": $("#filter_state").val(),
                "typeid": examCenterPageVue.treeId
            };
            $('#grid-exam-table').jqGrid("clearGridData");
            $("#grid-exam-table").jqGrid('appendPostData', param);
            $("#grid-exam-table").jqGrid('setGridParam', {
                datatype: 'json'
            }).trigger('reloadGrid');
        }
        // 增加iframeResizeLoad事件， resize的时候调用
        function iframeResizeLoad() {
            $("#grid-exam-table").setGridWidth($(".two-layout-right").width() - 30)
            setJqgridWidthAutoAttr("grid-exam-table", "grid-exam-pager");
            $(".ui-jqgrid-hbox table").css("width", "100%")
        }
    </script>
</body>
</html>
