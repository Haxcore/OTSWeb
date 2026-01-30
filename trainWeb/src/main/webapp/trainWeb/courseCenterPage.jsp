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
	                            <legend style="padding-top: 10px;margin-bottom: 0px;"><spring:message code="auto_2081"/></legend>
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
                                            <spring:message code="4000_30" />
                                        </template>
                                        <template  v-slot:input-info >
                                            <input v-model="courseName" type="text" id="filter_name" class="col-md-12 filter_cell" style="width: 300px"/>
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
                                                <img :src="JSON.parse(item.cell[17]).imgUrl ? JSON.parse(item.cell[17]).imgUrl: '../trainWeb/img/default.jpg'" width="100%" height="100" style="border-radius: 4px;" alt="">
                                                <div class="list-title">{{item.cell[3]}}</div>
                                                <div class="list-time"><spring:message code="z_0405" />：{{item.cell[7]}}</div>
                                                <div class="list-time"><spring:message code="4000_31" />：{{item.cell[6]}}</div>
                                                <div class="list-time"><spring:message code="4000_02" />：{{item.cell[5]}}</div>
                                                <div class="list-time" style="display: flex;"><spring:message code="4000_28" />：
                                                    <span :class="[item.cell[16] ? 'allin' :'']">{{item.cell[16] ? z_0408 : (item.cell[18] ? applying : z_0409)}}</span>
                                                    <span v-if="!item.cell[16] && !item.cell[18] "  style="flex: 1;text-align: end;color: #0077be;">
                                                        <i class='glyphicon  glyphicon-plus ' style='cursor: pointer;padding:0 6px;' title="<spring:message code='auto_2245'/>"  v-on:click="apply(item.cell[0],item.cell[3],item.cell[2])"></i>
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
    	var courseCenterPageVue = null;
        function apply(target) {
        	var id = $(target).attr("rowid");
        	if($("#grid-table").jqGrid('getRowData', id)["hasin"] && $("#grid-table").jqGrid('getRowData', id)["hasin"] !== "false"){
        		OpenMsgDlg(""+getLanguage("auto_2244")+"")
        		return;
            }            
            if($("#grid-table").jqGrid('getRowData', id)["hasapply"] && $("#grid-table").jqGrid('getRowData', id)["hasapply"] !== "false"){
        		OpenMsgDlg(getLanguage('x_0439'))
        		return;
            }  
            
            openApplyAddCourseDlg({
                "actionStartId": $(target).attr("wfid"), "mode": 0, "tableid": null, "tabletype": "ApplyAddCourseTable", "initdata": {
                    "ApplyCourseEmployee": getEmployeeName(),
                    "ApplyCourseEmployeeid": getEmployeeId(),
                    "ApplyCourse": $("#grid-table").jqGrid('getRowData', id)["name"],
                    "ApplyCourseid": id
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
                        "data": {   "rootid": "2","token":sGet("token") }
                    }
                },
                "themes": {
                    "theme": "apple"
                },
                "plugins": ["themes", "json_data", "ui"]
            }).bind("select_node.jstree", function (e, data) {
            	var id = $("#PositionTree").jstree("get_selected").data("id");
                courseCenterPageVue.treeId = id;
                courseCenterPageVue.onSearch();
            	
            }).bind("load_node.jstree", function (e, data) { 
                data.inst.open_all(-1); 
            });
        }
        $(function () {
            courseCenterPageVue = new Vue({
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
                        courseName:'',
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
                            src: "/mainFrame/trainWeb/selectCourse?selecttype=forcenter",
                            data:{"querycolumn": JSON.stringify(['id','code', 'wfid',
                                    'name', 'typeid', 'type', 'score', 'coursehour',"lecturer",'remark', 'goal', 'state', 'isopen', 'isopentext',
                                    'creater', 'creatertime', 'hasin', 'oper','hasapply']),
                                "idcolumn": "id",
                                "page":_this.pageIndex,
                                "rows":_this.pageSize,
                                "code":_this.code,
                                "name":_this.courseName,
                                "sidx": "creatertime",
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
                       var that =this;
                        openApplyAddCourseDlg({
                            "actionStartId": wfid, 
                            "mode": 0, 
                            "tableid": null, 
                            "tabletype": "ApplyAddCourseTable", 
                            "initdata": {
                                "ApplyCourseEmployee": getEmployeeName(),
                                "ApplyCourseEmployeeid": getEmployeeId(),
                                "ApplyCourse": name,
                                "ApplyCourseid": id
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
                courseCenterPageVue.code=''
                courseCenterPageVue.courseName=''
                courseCenterPageVue.onSearch()
                return false;
            });
            $("#grid-table").jqGrid({
                url: '/mainFrame/trainWeb/selectCourse?selecttype=forcenter',
                datatype: 'local',
                mtype: 'post',
                height: getClientHeight() - 160,
                width: $(".two-layout-right").width() - 30,
                postData: {
                    "querycolumn": JSON.stringify(['id','code', 'wfid',
                        'name', 'typeid', 'type', 'score', 'coursehour',"lecturer",'remark', 'goal', 'state', 'isopen', 'isopentext',
                        'creater', 'creatertime', 'hasin','hasapply',
                        'oper']),
                    "idcolumn": "id"
                },
                colNames: ['ID',getLanguage("auto_638"), 'wfid',
                    ''+getLanguage('auto_2028')+'',
                    ""+getLanguage("0000_root")+"id", '<spring:message code="4000_02"/>',
                    ''+getLanguage('4000_31')+'',
                    ''+getLanguage('z_0405')+'',
                    ''+getLanguage('auto_1659')+'',
                    ''+getLanguage('4000_44')+'',
                    //''+getLanguage('auto_2084')+'',
                    ''+getLanguage('0000_5')+'',
                    '<spring:message code="4000_06"/>',
                    ''+getLanguage('auto_2082')+'', ''+getLanguage('auto_2082')+'',
                    '<spring:message code="4000_04"/>',
                    '<spring:message code="4000_05"/>',
                    ""+getLanguage("auto_2246")+"",
                    'hasapply',
                    '<spring:message code="4000_07"/>'],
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
                    }, {
                        name: 'wfid', hidden: true,
                        width: 100
                    },
                    {
                        name: 'name',
                        width: 100,
                        classes: "tomit",
                    },
                    {
                        name: 'typeid',
                        width: 100,
                        hidden: true
                    },
                    {
                        name: 'type',
                        classes: "tomit",
                        width: 100
                    },

                    {
                        name: 'score',
                        width: 60
                    },
                    {
                        name: 'coursehour',
                        width: 60
                    },
                    {
                        name: 'lecturer',
                        width: 60
                    },
                    {
                        name: 'remark',
                        width: 100,
                        classes: "tomit",
                    }, {
                        name: 'goal',
                        width: 100,
                        classes: "tomit",
                    },
                    {
                        name: 'state',
                        width: 80,
                        formatter:'select',
    					editoptions:{value:"0:"+getLanguage("4000_10")+";1:"+getLanguage("4000_09")+""},
                    },
                    {
                        name: 'isopen',
                        width: 100, 
                        hidden: true
                    }
                    ,
                    {
                        name: 'isopentext', 
                        hidden: true,
                        width: 100
                    },
                    {
                        name: 'creater',
                        classes: "tomit",
                        width: 100
                    },
                    {
                        name: 'creatertime',
                        width: 110
                    },
                    {
                    	name: "hasin",
                    	width: 80,
                    	hidden: true
                    },
                    {
                    	name: "hasapply",
                    	width: 80,
                    	hidden: true
                    },
                    {
                        name: 'oper',
                        width: 100,
                        formatter: function (cellvalue,
                            options, rowObject) {
                            var hasin = rowObject[16] || false;
                            var hasapply = rowObject[17] || false;
                            var disabelClass = hasin || hasapply ? "entryDisable" : ""; 
                            
                            var descText= hasin ? getLanguage("z_0408"): (hasapply ? getLanguage("applying") :getLanguage("auto_2247"));

                            var Fun = "onclick=apply(this)";
                            return '<div class="btn-group" >' 
                            	+ "<button  wfid='" 
                            	+ rowObject[2] 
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
                sortname: "creatertime",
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
                "type": $("#filter_type").val(),
                "name": $("#filter_name").val(),
                "code":$("#filter_code").val(),
                "state": $("#filter_state").val(),
                "typeid": courseCenterPageVue.treeId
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
