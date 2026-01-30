<%@ page language="java" contentType="text/html; charset=utf-8"
	pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title></title>
    <style>
    	html, body, #studyGroupCenterPage, #pagesWrap{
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

        <div id="studyGroupCenterPage">
            <div id="pagesWrap">
                <two-layout v-on:resize-func = "resize">
	                <template  v-slot:left>
                        <div class="fd-wrap" style="height: 96%">
                            <div id="fd" class="diF" style="margin: 0px;flex-direction: column;height: 100%">	
	                            <legend style="padding-top: 10px;margin-bottom: 0px;"><spring:message code="z_0577"/></legend>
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
                                    <el-form :inline="true">
                                        <el-form-item label="<spring:message code='auto_638'/>：">
                                            <el-input v-model="code"></el-input>
                                        </el-form-item>
                                        <el-form-item label="<spring:message code='z_0573'/>：">
                                            <el-input v-model="name"></el-input>
                                        </el-form-item>
                                    </el-form>
                                   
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
                                                <img 
                                                    width="100%" 
                                                    height="100" 
                                                    style="border-radius: 4px;" 
                                                    alt=""
                                                    :src="item.cell[15] ? 
                                                        '/mainFrame/CommonResource/downTrainHeadFile?imgUrl='+item.cell[15] 
                                                        : '/mainFrame/trainWeb/img/default.jpg'" 
                                                >
                                                <div class="list-title">{{item.cell[2]}}</div>
                                                <div class="list-time"><spring:message code="4000_06" />：{{item.cell[9]}}</div>
                                                <div class="list-time"><spring:message code="auto_2082" />：{{item.cell[14] ? <spring:message code='auto_676'/> : <spring:message code='auto_677'/>}}</div>
                                                <div class="list-time"><spring:message code="4000_02" />：{{item.cell[3]}}</div>
                                                <div class="list-time" style="display: flex;"><spring:message code="4000_28" />：
                                                    <span :class="[item.cell[16] ? 'allin' :'']">{{item.cell[16] ? z_0408 : (item.cell[17] ? applying : z_0409)}}</span>
                                                    <span v-if="!item.cell[16] && !item.cell[17] "  style="flex: 1;text-align: end;color: #0077be;">
                                                        <i class='glyphicon  glyphicon-plus ' style='cursor: pointer;padding:0 6px;' title="<spring:message code='auto_2245'/>"  v-on:click="apply(item.cell[0],item.cell[2],item.cell[12])"></i>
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
	                                <table id="grid-table"></table>
	                                <div id="grid-pager"></div>
	                            </div>
	                        </div>
	                    </div>
	                </template>
                </two-layou>
            </div>
        </div>
    </form>
    <script type="text/javascript">
    	var studyProjectCenterVue = null;
        function apply(target) {
            if (!hasRight("_Apply_Sgroup")) {
                OpenMsgDlg("<spring:message code='0000_permission'/>");
                return
            }
            var id = $(target).attr("rowid");
            let row = $("#grid-table").jqGrid('getRowData', id)
        	if(row["hasin"] && row["hasin"] !== "false"){
        		OpenMsgDlg(getLanguage('x_0642'))
        		return;
            }            
            if(row["hasapply"] && row["hasapply"] !== "false"){
        		OpenMsgDlg(getLanguage('x_0439'))
        		return;
            }  
            
            openApplyAddSgroupDlg({
                "actionStartId": $(target).attr("wfid"), "mode": 0, "tableid": null, "tabletype": "ApplyAddSGroupTable", "initdata": {
                    "ApplySgroupEmployee": getEmployeeName(),
                    "ApplySgroupEmployeeid": getEmployeeId(),
                    "ApplySgroup": row["name"],
                    "ApplySgroupid": id,
                    "remark": $("#ApplyAddSgroup_TextBox_Reason").val()
                },
                "callback":reloadjqgrid
            });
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
                        "data": {   "rootid": "sgCommonTree","token":sGet("token") }
                    }
                },
                "themes": {
                    "theme": "apple"
                },
                "plugins": ["themes", "json_data", "ui"]
            }).bind("select_node.jstree", function (e, data) {
            	var id = $("#PositionTree").jstree("get_selected").data("id");
                studyProjectCenterVue.treeId = id;
                studyProjectCenterVue.onSearch();
            	
            }).bind("load_node.jstree", function (e, data) { 
                data.inst.open_all(-1); 
            });
        }
        $(function () {
            studyProjectCenterVue = new Vue({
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
                        name:'',
                        z_0408: getLanguage('z_0408'),
                        applying: getLanguage('applying'),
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
                            src: "/mainFrame/trainWeb/studyGroup/queryStudyGroup?selecttype=forcenter",
                            data:{"querycolumn": JSON.stringify(['id', 'code', 'name', 'type', 'typeid', 'startTime', 'endTime', 'createBy', 'createTime', 
                                'state', 'isClose', 'intruction', 'wfid', 'visible', 'isOpen', 'fromFile', 'hasin', 'hasapply', 'oper']),
                                "idcolumn": "id",
                                "page":_this.pageIndex,
                                "rows":_this.pageSize,
                                "code":_this.code,
                                "name":_this.name,
                                "sidx": "createTime",
                                "typeid":_this.treeId,
                                "sord": "desc"} ,
                            callback:function(data) {
                                if (data && data.rows) {
                                    _this.showList =  _this.showList.concat(data.rows)                                 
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
                        this.pageIndex++
                        this.getListData()
                    },
                    resize() {
                        setTimeout(function() {
                        	iframeResizeLoad();
                        }, 0)
                    },
                    apply(id,name,wfid){
                        if (!hasRight("_Apply_Sgroup")) {
                            OpenMsgDlg("<spring:message code='0000_permission'/>");
                            return
                        }
                       var that =this;
                       openApplyAddSgroupDlg({
                            "actionStartId": wfid, "mode": 0, "tableid": null, "tabletype": "ApplyAddSGroupTable", "initdata": {
                                "ApplySgroupEmployee": getEmployeeName(),
                                "ApplySgroupEmployeeid": getEmployeeId(),
                                "ApplySgroup": $("#grid-table").jqGrid('getRowData', id)["name"],
                                "ApplySgroupid": id,
                                "remark": $("#ApplyAddSgroup_TextBox_Reason").val()
                            },
                            "callback":that.onSearch
                        });
                    }
                }
            })
            initTree();
            $("#clear").click(function () {
                $(".filter_cell").val("");
                $("#filter_state").val("-1");
                studyProjectCenterVue.code=''
                studyProjectCenterVue.name=''
                studyProjectCenterVue.onSearch()
                return false;
            });
            $("#grid-table").jqGrid({
                url: '/mainFrame/trainWeb/studyGroup/queryStudyGroup?selecttype=forcenter',
                datatype: 'local',
                mtype: 'post',
                height: getClientHeight() - 160,
                width: $(".two-layout-right").width() - 30,
                postData: {
                    "querycolumn": JSON.stringify(['id', 'code', 'name', 'type', 'typeid', 'startTime', 'endTime', 'createBy', 'createTime', 
                                'state', 'isClose', 'intruction', 'wfid', 'visible', 'isOpen', 'fromFile', 'hasin', 'hasapply', 'oper']),
                    "idcolumn": "id"
                },
                colNames: [ 'ID',
                    '' + getLanguage('auto_638') + '',
                    '' + getLanguage('z_0573') + '',
                    '<spring:message code="4000_02"/>',
                    "typeid",
                    '' + getLanguage('0000_starttime') + '',
                    '' + getLanguage('0000_endtime') + '',
                    '' + getLanguage('4000_04') + '',
                    '' + getLanguage('4000_05') + '',
                    '' + getLanguage('4000_06') + '',
                    '' + getLanguage('auto_2083') + '',
                    "intruction",
                    "wfid",
                    "visible",
                    "isOpen",
                    'fromFile',
                    '' + getLanguage('auto_2246') + '',
                    'hasapply',
                    '<spring:message code="4000_07"/>',
                ],
                colModel : [
                    {
                        name : 'id',
                        label:'id',
                        width : 60,
                        hidden : true,
                    },{
                        name : 'code',
                        width : 50,
                        label:''+getLanguage('auto_638')+'',
                    },
                    {
                        name : 'name',
                        width : 100,
                        label:''+getLanguage('z_0573')+'',
                    },
                    {
                        name : 'type',
                        width : 100,
                        label:''+getLanguage('4000_02')+'',
                    },{
                        name : 'typeid',
                        width : 50,
                        hidden: true,
                    },{
                        name : 'startTime',
                        width : 100,
                        label:''+getLanguage('0000_starttime')+'',
                        sortable: false
                    },{
                        name : 'endTime',
                        width : 100,
                        label:''+getLanguage('0000_endtime')+'',
                    },{
                        name : 'createBy',
                        width : 100,
                        label:''+getLanguage('4000_04')+'',
                    },{
                        name : 'createTime',
                        width : 100,
                        label:''+getLanguage('4000_05')+'',
                    },{
                        name : 'state',
                        width : 100,
                        label:''+getLanguage('4000_06')+'',
                    },{
                        name : 'isClose',
                        width : 100,
                        sortable: false,
                        label:''+getLanguage('auto_2083')+'',
                    },{
                        name : 'intruction',
                        width : 50,
                        hidden: true,
                    },{
                        name : 'wfid',
                        width : 50,
                        hidden: true,
                    },{
                        name : 'visible',
                        width : 50,
                        hidden: true,
                    },{
                        name : 'isOpen',
                        width : 50,
                        hidden: true,
                    },{
                        name : 'fromFile',
                        width : 50,
                        hidden: true,
                    },{
                        name : 'hasin', 
                        width : 150, 
                        hidden: true
                    },{
                        name : 'hasapply', 
                        width : 150, 
                        hidden: true
                    },{
                        name: 'oper',
                        width: 100,
                        formatter: function (cellvalue, options, rowObject) {
                            var hasin = rowObject[16] || false;
                            var hasapply = rowObject[17] || false;
                            var disabelClass = hasin || hasapply ? "entryDisable" : ""; 
                            
                            var descText= hasin ? getLanguage("z_0408"): (hasapply ? getLanguage("applying") :getLanguage("auto_2247"));
                            var Fun = "onclick=apply(this)";
                            return '<div class="btn-group" >' 
                            	+ "<button  wfid='" 
                            	+ rowObject[12] 
                            	+ "' type='button' class='btn btn-primary btn-sm " + disabelClass + "'  " 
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
                pager: $("#grid-pager"),
                sortname: "createTime",
                sortorder: "desc",
                multiselect: false,
                loadComplete: function () {
                }
            });
            $("#grid-table").jqGrid(
                'navGrid',
                "#grid-pager",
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
            setJqgridWidthAutoAttr("grid-table", "grid-pager");
            reloadjqgrid();
        });

        function reloadjqgrid() {
            var param = {
                "code": $("#filter_code").val(),
                "name": $("#filter_name").val(),
            };
            $('#grid-table').jqGrid("clearGridData");
            $("#grid-table").jqGrid('appendPostData', param);
            $("#grid-table").jqGrid('setGridParam', {
                datatype: 'json'
            }).trigger('reloadGrid');
        }
        // 增加iframeResizeLoad事件， resize的时候调用
        function iframeResizeLoad() {
            $("#grid-table").setGridWidth($(".two-layout-right").width() - 30)
            setJqgridWidthAutoAttr("grid-table", "grid-pager");
            $(".ui-jqgrid-hbox table").css("width", "100%")
        }
    </script>
</body>
</html>
