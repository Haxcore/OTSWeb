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
		.linktext{
			color: #337ab7;
			cursor: pointer;
		}
		.linktext:hover{
			text-decoration: underline;
		}
    </style>
</head>
<body>
    <form>
        <%@ include file="../../commonResource/jsp/head.jsp"%>
        <div id="courseCenterPage">
            <div id="pagesWrap">
                <two-layout v-on:resize-func = "resize">
	                <template  v-slot:left>
                        <div class="fd-wrap" style="height: 95%">
                            <div id="fd" class="diF" style="margin: 0px;flex-direction: column;height: 100%">	
	                            <legend style="padding-top: 10px;margin-bottom: 0px;"><spring:message code="auto_2081"/></legend>
	                            <div style="overflow: auto; flex:1">
	                                <div id="PositionTree" style="margin-top: 10px; margin-left: 10px">
	                                </div>
	                            </div>
                            </div>
	                    </div>
	                 </template>
	                <template  v-slot:right> 
                        <div id="rightcontent" style="width: 100%;margin-top: 10px;   ">
                        	<div class="row-fluid diF">
                        		<input-wrap>
                        			<template  v-slot:input-label >
                        				<spring:message code="4000_30" />:
                        			</template>
									<template  v-slot:input-info >
										<input type="text" id="filter_name" class="col-md-12 filter_cell" style="width: 300px"/>
									</template>
								</input-wrap>
								<input-wrap>
                        			<template  v-slot:input-label >
                        				<spring:message code='auto_638'/>:
                        			</template>
									<template  v-slot:input-info >
										<input type="text" id="filter_code" class="col-md-12 filter_cell" style="width: 300px"/>
									</template>
								</input-wrap>
								
				                <div class="btn-group pull-right ">
			                        <button type='button' class="btn btn-primary " id="query">
			                            <spring:message code="0000_query" />
			                        </button>
			                        <button type='button' class="btn btn-default " id="clear">
			                            <spring:message code="0000_clear" />
			                        </button>
			                    </div>
				            </div>
	                        <div id="tabs"  style="height:100%">
	                            <div id="info_basic2" style="width: 100%;">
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
    	
    	function openQuestionnarie(target) {

		 {
				 var row=$("#grid-table").jqGrid("getRowData",$(target).attr("rowid"));
    	        var publishState=(row.state == ""+getLanguage("auto_1670")+"" ? 1: 0);
    			sessionStorage.setItem("cPubState",publishState);
   			parent.AddItem("trainWeb/course/course.jsp?type=template&id="
   					+ $(target).attr("rowid") + "", ""+getLanguage("auto_1977")+"/"+  $(target).attr("title"),false);
   			return false;
			 }
		}
    	
    	
        function apply(target) {
        	var id = $(target).attr("rowid");
        	if($("#grid-table").jqGrid('getRowData', id)["hasin"] && $("#grid-table").jqGrid('getRowData', id)["hasin"] !== "false"){
        		OpenMsgDlg(""+getLanguage("auto_2244")+"")
        		return;
        	}    
            openApplyAddCourseDlg({
                "actionStartId": $(target).attr("wfid"), "mode": 0, "tableid": null, "tabletype": "ApplyAddCourseTable", "initdata": {
                    "ApplyCourseEmployee": getEmployeeName(),
                    "ApplyCourseEmployeeid": getEmployeeId(),
                    "ApplyCourse": $("#grid-table").jqGrid('getRowData', id)["name"],
                    "ApplyCourseid": id
                }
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
            	reloadjqgrid();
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
                    }
                },
                methods: {
                    resize() {
                        setTimeout(function() {
                        	iframeResizeLoad();
                        }, 0)
                    }
                }
            })
            initTree();
            $("#query").click(function () {
                reloadjqgrid();
                return false;
            });
            $("#clear").click(function () {
                $(".filter_cell").val("");
                $("#filter_state").val("-1");
                return false;
            });
            $("#grid-table").jqGrid({
                url: '/mainFrame/trainWeb/selectCourse?selecttype=forTemplate',
                datatype: 'local',
                mtype: 'post',
                height: 250,
                width: $(".two-layout-right").width() - 30,
                postData : {
					"querycolumn" : JSON.stringify([ 'id','code',
							'name', 'type','score', 'lecturer','lecturerids', 'isopen','isopentext','wf',
							'creater', 'creatertime', 'state','isClose','trainPlanActiveId','remark','goal',"typeid","wfid",'start','end','filePath','fileUrl',"planName","planId","verssion",
							'oper' ]),
					"idcolumn" : "id"
				},
				colNames : [ 'ID', getLanguage('auto_638'),
						''+getLanguage('auto_2028')+'',
						'<spring:message code="4000_02"/>',
				 ''+getLanguage('4000_31')+'',''+getLanguage('auto_1659')+'',''+getLanguage('auto_1659')+'',
				 ''+getLanguage('auto_2082')+'', ''+getLanguage('auto_2082')+'',''+getLanguage('auto_1664')+'',
						'<spring:message code="4000_04"/>',
						'<spring:message code="4000_05"/>',
						'<spring:message code="4000_06"/>',''+getLanguage('auto_2083')+'',
						""+getLanguage("3000_181")+"",
						''+getLanguage('4000_44')+'',
						//''+getLanguage('auto_2084')+'',
						''+getLanguage('0000_5')+'',
						'typeid',	'wfid',
						''+getLanguage('0000_starttime')+'',
						''+getLanguage('0000_endtime')+'','filePath','fileUrl',""+getLanguage("auto_652")+"","planId",
						""+getLanguage("auto_2085")+"",
						'<spring:message code="4000_07"/>',
				],
				colModel : [
						{
							name : 'id',
							width : 60,
							hidden : true,
							editable : true
						},{
							name : 'code',
							width : 200,
							classes: "tomit"
						},
						{
							name : 'name',
							width : 200,
							classes: "tomit"
						},
						{
							name : 'type',
							width : 100
						},
					 
						{
							name : 'score',
							width : 100
						},
						{
							name : 'lecturer',
							width : 100,
							hidden:true
						},
						{
							name : 'lecturerids',
							hidden:true,
							width : 100
						},
						
						{name:'isopen',
						width:100	,hidden:true
						} 
						, 
						{name:'isopentext',
						width:60,
						classes: "tomit"
						},
						{name:'wf',
							width:100,
							classes: "tomit"
							},
						{
							name : 'creater',
							width : 100,
							classes: "tomit"
						},
						{
							name : 'creatertime',
							width : 150,
							classes: "tomit"
						},
						{
							name : 'state',
							width : 80,
							hidden:true
						},
						
						{
							name : 'isClose',
							width : 80,
							hidden:true
						},
						
						{
							name : 'trainPlanActiveId',
							hidden:true,
							width : 150,
							 formatter : function(cellvalue,
										options, rowObject) {
						    	    if(IsNull(cellvalue) || cellvalue == "---"){
						    	    	return "---";
						    	    }    	
									var Fun = "onclick=openTable(this)";
									return "<span  class='linktext' " + Fun + "   type='ApplyTrainPlanActiveTable' tableid= " +cellvalue + " >"
											+ cellvalue + "</span>";
							},
						},{
							name : 'remark',
							width : 100,
							classes: "tomit"
						},{
							name : 'goal',
							width : 100,
							classes: "tomit"
						},{
							name : 'typeid',
							hidden : true,
						},{
							name : 'wfid',
							hidden : true,
						},
						{
							name : 'start',
							hidden:true,
							width : 100
						},
						{
							name : 'end',
							hidden:true,
							width : 100
						},
						{
							name : 'filePath',
							width : 150,	
							hidden : true
						},
						{
							name : 'fileUrl',
							width : 150,	
							hidden : true
						},{
							name : 'planName',
							width : 100,
							hidden:true
						},{
							name : 'planId',
							width : 150,	
							hidden : true
						},
						{
							name : 'verssion',
							width : 50,
							hidden:true
						},
						{
							name : 'oper',
							width : 350,title:false,
							formatter : function(cellvalue,
									options, rowObject) {
								
								if(!hasRight("3001_001_edit")     )
									{
									return "";
									}
								var Fun = "onclick=openQuestionnarie(this)";
								var ViewFun = "onclick=openQuestionnarieViewFunc(this)";
								var publishOrStop = "onclick=publishOrStop(this)";
								var adminFunc="onclick=openAdminSet(this)";
								var vessionUp="onclick=vessionOpen(this)";
								var paramObject={};
								for(var i=0;i<rowObject.length-1;i++){
									paramObject[i]=rowObject[i];
								}
								var paramObject=JSON.stringify(paramObject).replace(/"/g, '&quot;');
								//  return '<button ' + Fun + " rowid= '" + options.rowId + '  class="btn btn-primary btn-sm"  >'+getLanguage('auto_2086')+'</button>';
								var cellParam=JSON.parse(cellvalue);
								//var verssionButton= IsNull(GetRequest()["verssionId"]) ? "<button   type='button' class='btn btn-primary btn-sm'" + vessionUp + " rowid= '" + options.rowId + "'>"+getLanguage("auto_2085")+"</button>" : "";
								return		'<div class="btn-group table-btns" >' 
								 + "<button  title='"+rowObject[2]+"' type='button' class='btn btn-primary btn-sm'  " + Fun + " public= '" + cellParam["public"] + "' rowid= '" + options.rowId + "' >"+getLanguage("auto_2086")+"</button>"
							 	
								 
								+"</div>"
								;
							}
						}, ],
                viewrecords: true,
                rowNum: 30,
                rowList: [30, 50, 100],
                pager: $("#grid-pager"),
                sortname: "creatertime",
                sortorder: "desc",
                multiselect: true,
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
                    del : hasRight("3001_001_dell")    ,
					
                    delfunc: function () {

						OpenConfirmDlg(
								""+getLanguage("auto_1994")+"",
								function() {

									var $jqgried = $("#grid-table");
									var selectid = $jqgried.jqGrid(
											'getGridParam',
											'selarrrow');
									if (selectid.length == 0) {
										return;
									}
									//判断是否存在发布课程
									 

									var param = {
										"ids" : JSON
												.stringify(selectid)
									};
									PostRequest(
											"/mainFrame/trainWeb/deleteCourse",
											function(data) {
												if (data["result"] == 'Failed') {
													OpenMsgDlg(data["param"]);
												}
												reloadjqgrid();
											}, param);
								});
                    },
                delicon: 'ace-icon fa fa-trash-o red',
                refresh: true,
                refreshicon: 'ace-icon fa fa-refresh green'
            });
            setJqgridWidthAutoAttr("grid-table", "grid-pager");
            resizeGirdHeight("grid-table");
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
            resizeGirdHeight("grid-table");
            $(".ui-jqgrid-hbox table").css("width", "100%")
        }
    </script>
</body>
</html>
