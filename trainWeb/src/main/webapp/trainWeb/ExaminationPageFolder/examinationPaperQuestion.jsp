<%@ page language="java" contentType="text/html; charset=utf-8"
	pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="utf-8">
<title></title>
<style>
	html {
		overflow-x: hidden;
	}
	.ui-jqgrid tr.jqgrow td{
		white-space: nowrap !important;
		text-overflow: ellipsis !important;
	}
</style>
</head>
<body>
<form>
	<%@ include file="../../commonResource/jsp/head.jsp"%>
	<div id="filter" class="row-fluid form-group">
		 
	 
		<div class="col-md-3">
			<div class="row-fluid">
				<label class="col-md-4 control-label no-padding-right" style="margin-top: 5px;"> <spring:message code="auto_2295"/>:
				</label>

				<div class="col-md-8">
					<select id="filter_type" style="width: 100%">
						<!-- value值为题目的类名 -->
						<option value="q0"><spring:message code="4000_08" /></option>
						<option value="SingleSelectQuestion"><spring:message code="4000_22"/></option>
						<option value="MultSelectQuestion"><spring:message code="4000_23"/></option>
						<option value="JudgeQuestion"><spring:message code="4000_judgeQuetion"/></option>
						<option value="FillQuestion"><spring:message code="4000_35"/></option>
						 <option value="EssayQuestion"><spring:message code="4000_essayquestion"/></option>
					</select>
				</div>

			</div>

		</div>
		
		<div class="col-md-3">
			<div class="row-fluid">
				<label class="col-md-4 control-label no-padding-right" style="margin-top: 5px;"><spring:message code="auto_964"/>:
				</label> 
				<div class="col-md-8">
					<input type="text" id="filter_desc" class="col-md-12 filter_cell" />
				</div>
			</div>
		</div>
		
		<div class="col-md-3">
			<div class="row-fluid">
				<label class="col-md-4 control-label no-padding-right" style="margin-top: 5px;"> <spring:message code="auto_638"/>:
				</label> 
				<div class="col-md-8">
					<input type="text" id="filter_code" class="col-md-12 filter_cell" />
				</div>
			</div>
		</div>
		<div class="col-md-3" style="float:right;">
			<div class="btn-group pull-right">
				<button  type='button' class="btn btn-primary " id="query">
					<spring:message code="0000_query" />
				</button>
				<button  type='button' class="btn btn-default " id="clear">
					<spring:message code="0000_clear" />
				</button>
			</div>


		</div>
	</div>

 
	<div class="btn-group" id="operarea" style="margin-left: 10px">
				
	</div>
	<div class="btn-group" style="width: 100%">
		<button type='button' class="btn btn-primary btn-sm" id="addNewQuestion">
			<spring:message code="auto_2194"/>
		</button>
		<button type='button' class="btn btn-primary btn-sm" id="AIQuestion">
			<spring:message code="y_0259"/>
		</button>	
		<button type='button' class="btn btn-primary btn-sm" id="addQuestion">
			<spring:message code="auto_2296"/>
		</button>
		<button type='button' class="btn btn-primary btn-sm" id="multiEditScore">
			<spring:message code="y_0180"/>
		</button>
		
		<button type='button' class="btn btn-primary btn-sm" id="up">
			<spring:message code="auto_617"/>
		</button>
			
		<button type='button' class="btn btn-primary btn-sm" id="down">
			<spring:message code="auto_618"/>
		</button>
			
		<button  type='button' class="btn btn-primary btn-sm" id="back">
			<spring:message code="auto_2298"/>
		</button>
	</div>
	
	
	
	<div>
		<table id="question-table"></table>
		<div id="question-table_nav"></div>
	</div>
	<div class="modal-body" id="updateModal" style="display:none">
		<div class="form-group">
			<label><spring:message code="auto_2299"/> </label>
			<input type="number" min=0 class="form-control input-cell" id="updateScore" required ></input>
			<input type="hidden" class="form-control input-cell" id="updateId"></input>		
		</div>
	</div>
	<!-- /.modal -->
	</form>
</body>
<script type="text/javascript">
	//获取sessionStorage缓存中的json字符串，判断拥有的题目类型和数量
	var id = GetRequest()["id"];//试卷id
	var parentId=GetRequest()["parentId"];
	var type =GetRequest()["type"];
	var isRandom=parseInt(GetRequest()["isRandom"])
	var fromPageType=parseInt(GetRequest()["fromPageType"])
	var pType="forPaper";
	var g_initselect = [];
	var cellData = null



	function reload(){
		//$('#question-table').jqGrid("clearGridData");
		$("#question-table").jqGrid('appendPostData', {
	
			"id":id,
			"type" : $("#filter_type").val() ,
			"parentType" : type,
			"code":$("#filter_code").val(),
			"filter_desc":$("#filter_desc").val()
		});
	
		$("#question-table").jqGrid('setGridParam', { datatype: 'json' }).trigger("reloadGrid");
		
	}
	
	$("#query").click(function(){reload()});
	$("#clear").click(function(){
		$("#filter_type").val("q0");
		$(".filter_cell").val("");
	});
	//题目表格初始化
	$("#question-table").jqGrid({
		url : "../ExaminationPageFolder/selectExaminationPaperQuestion",
		datatype : 'json',/* local不加载数据 xml/json加载数据 */
		mtype : 'post',					
		postData : {
			"querycolumn" : JSON.stringify([ 'id', 'code','remark',"title",
					"type","difficult","score",'tag','topic','qtype']),
			"idcolumn" : "id",
			"type" : "q0",
			"parentType" : type,
			"id":id
		},
		colNames : [ 'ID',''+getLanguage('auto_638')+'',getLanguage("auto_964"),getLanguage("auto_1847"),""+getLanguage("0000_root")+"",""+getLanguage("auto_1852")+"",""+getLanguage("auto_992")+"",''+getLanguage('1000_TrainTag')+'',getLanguage('4000_44'),"qtype", ""+getLanguage("4000_07")+"" ],
		colModel : [ {
			name : 'id',
			index : "id",
			hidden : true,
			sortType : "int",
			width : 0
		}, {
			name : 'code',
			width:80,
			sortable:false,
		},{
			name : 'remark',
			width:150,
			sortable:false,
		},{
			name : 'title', 
			sortable:false,
			width:200,
		},{
			name : 'type',
			width:80,
			sortable:false,
			formatter:function(value){
				var rValue="";
				if(value==="selectquestionexam"){
					rValue= getLanguage("4000_22");
				}else if(value==="mulselectquestionexam"){
					rValue= getLanguage("4000_23");
				}else if(value==="judgequestionexam"){
					rValue= getLanguage("4000_judgeQuetion");
				}else if(value==="fillquestionexam"){
					rValue= getLanguage("4000_35");
				}else if(value==="essayquestionexam"){
					rValue= getLanguage("4000_essayquestion");
				}else if(value==="meterialquestionexam"){
					rValue= getLanguage("auto_2196");
				}
				return rValue;
			}
		},{
			name : 'difficult',
			formatter:'select',
			width:80,
			sortable:false,
			editoptions:{value:"Easy:"+getLanguage("4000_easy")+";General:"+getLanguage("4000_general")+";Difficult:"+getLanguage("4000_difficult")+""}
		},{
			name : 'score',width:80,sortable:false,
		}, {
			name : 'tag',width:100,sortable:false,
		},{
			name : 'topic',width:100,sortable:false,
		},{
			name : 'qtype',width:100,hidden : true,
		},{
			name : 'operation',
			sortable : false,
			width : 200,
			title:false,
			formatter : function(cellvalue, options, rowObject) {
				var delFunc = "onclick=openDeleteDlg(this)";
				var editScoreFunc = "onclick=openUpdateScoreDlg(this)";
				var editInnerFunc = "onclick=openUpdateInnerDlg(this)";
				return "<div class='btn-group'>"
						+ "<button   type='button' class='btn btn-primary btn-sm'  _type='"+ rowObject[4]  +"'" + editInnerFunc + " rowid= '" + options.rowId + "'"+ " rowScore= '" + rowObject[6]+"' >"+getLanguage("0000_title_edit")+"</button>"
						+ "<button   type='button' class='btn btn-primary btn-sm'  _type='"+ rowObject[4]  +"'" + editScoreFunc + " rowid= '" + options.rowId + "'"+ " rowScore= '" + rowObject[6]+"' >"+getLanguage("auto_2300")+"</button>"
						+ "<button   type='button' class='btn btn-primary btn-sm'  " + delFunc + " rowid= '" + options.rowId + "' >"+getLanguage("0000_title_del")+"</button></div>";
			}
		}],
			
		viewrecords : true,
		sortname:"",
		sortorder:'asc',
		
		pager : $("#question-table_nav"),
		rowNum : 30,
		rowList : [ 30, 50, 100 ],			
		multiselect : true,
		loadComplete : function() {
			var table = this;
			setTimeout(function() {
				updatePagerIcons(table);
			}, 0);
			
				
			if(g_initselect.length > 0)
				{ 
			$.each(g_initselect, function(i,v){
				$( "#question-table" ).jqGrid("setSelection", v,true);	
					
			});
			g_initselect = [];
				}
		},
	});
	$("#question-table").jqGrid(
			'navGrid',
			"#question-table_nav",
			{	
				edit : false,
				del : true,
				add : false,
				search : false,
				delfunc : function() {
					isPublicFunc(function(){
						 OpenConfirmDlg(""+getLanguage("auto_1994")+"", function(){
							/*  if(!!pState){
				 				OpenMsgDlg(""+getLanguage("auto_1807")+"");
				 				return;
				 			} */
							 var ids =$("#question-table").jqGrid('getGridParam', 'selarrrow');
								if (ids.length == 0) {
									return;
								}
								var param = {
										"ids" :JSON.stringify(ids),//多选删除
										"type":"forPaper",
										"parentId":id
									};
							PostRequest("/mainFrame/trainWeb/deleteQuestion",callbackFunction, param);

			 });});
		},
		delicon : 'ace-icon fa fa-trash-o red',
		refresh : true,
		refreshicon : 'ace-icon fa fa-refresh green'
	});
	
	setJqgridWidthAutoAttr("question-table", "question-table_nav");
	resizeGirdHeight("question-table",40);

	if(fromPageType){
		let clientHeight = document.documentElement.clientHeight
		$("#question-table").setGridHeight(clientHeight/2);
	}
	reload();
	  
	 
	 
	//返回处理函数
	function callbackFunction(data,dlg,json) {
		if (data["result"] == "success") {
			reload();
			
			if(!IsNull(dlg))
				{
				dlg.dialog("close");
				}
		} else {			
			//提示重复的编号信息，弹出选择对话框，是否覆盖重复的编号
			coveredQuestionCodeFunc(data,"/mainFrame/trainWeb/addQuestion_parentType",json,function(){
				if(!IsNull(dlg))
				{
				dlg.dialog("close");
				}
				reload();	
			})
			
		}
	}
	//向模态框传值
	function openDeleteDlg(target) {
		isPublicFunc(function(){
			var ids = [];
			ids.push($(target).attr("rowid"));
			var param = {
					"ids" :JSON.stringify(ids),//多选删除
					"type":"forPaper",
					"parentId":id
				};
			OpenConfirmDlg(""+getLanguage("auto_1630")+"", function(data){
				PostRequest("/mainFrame/trainWeb/deleteQuestion",callbackFunction, param);
			}, param);
		});
	}
	//向模态框传值
	function openUpdateScoreDlg(target) {
		//修改分值
		var param = {
			"id" : $(target).attr("rowid"),
		};
		PostRequest("/mainFrame/trainWeb/selectQuestionJsonDataById", function(data) { //获取后台题目json数组	
			
			isPublicFunc(function(){

				var rowType=$(target).attr("_type");
				if(rowType=="fillquestionexam"||rowType=="meterialquestionexam")
					{
						OpenMsgDlg(""+getLanguage("auto_2301")+"");
						return;
					}
				var ids=[];
				ids.push($(target).attr("rowid"));
				$("#updateId").val(JSON.stringify(ids));
				$("#updateScore").val($(target).attr("rowScore"));

				cellData=data

				$("#updateModal").dialog("open");
			});
			
			
		}, param);
		
	};
	//向模态框传值
	function openUpdateInnerDlg(target) {
		//修改内容
		var questionParam = {
			"id" : $(target).attr("rowid"),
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
				isPublicFunc(function(){
						var ajaxParam = {
							"data" : JSON.stringify(data),
							"parentId":id
						};
						console.error("设置的数据", data);
						PostRequest("/mainFrame/trainWeb/updateRepositoryQuestion",function(data) {
									
							if (data["result"] == "success") {
								reload();
								
								callback && callback(data);
								
							} else {
								OpenMsgDlg(data["param"]);
							}
						}, ajaxParam);
				});
			}, data);

		}, questionParam);
	};
	$("#back").click(function(){
/* 		if(GetRequest()["type"] != null){
		    if(GetRequest()["type"] == "forexam" && !!parseInt(sessionStorage.getItem("examPubState"))){
		    	OpenMsgDlg(""+getLanguage("auto_1807")+"");
		    	return;
		   }
		    if(GetRequest()["type"] == "forCourse" && !!parseInt(sessionStorage.getItem("cPubState"))){
		    	OpenMsgDlg(""+getLanguage("auto_1807")+"");
		    	return;
		   }
		} */
		window.location.href="../ExaminationPageFolder/examinationPaperSetting.jsp?paperId="+id
				+"&parentId="+parentId
				+"&isRandom="+isRandom
				+"&type="+type;


	});
	$("#multiEditScore").click(function(){

		 var $jqgried = $("#question-table");
		 var selectid = $jqgried.jqGrid('getGridParam', 'selarrrow');
		 if (selectid.length == 0) {
				OpenMsgDlg(""+getLanguage("auto_2302")+"");
				return;
			}
		 //填空题无法修改
		 for(var i=0;i<selectid.length;i++){
				var rows=$jqgried.jqGrid('getRowData',selectid[i]).qtype;
				if(rows=="fillquestionexam"||rows=="meterialquestionexam")
				{
					OpenMsgDlg(""+getLanguage("auto_2303")+"");
					return;
				}
		 }


		isPublicFunc(function(){
			$("#updateId").val(JSON.stringify(selectid));
			$("#updateScore").val(0);
			$("#updateModal").dialog("open");
		});

	});

	$('#AIQuestion').click(function () {
		openAIQuestionDlg(function() {
			reload();
		},{parentId:GetRequest()["id"],parentType:'forPaper'})
	})
</script>
<script type="text/javascript">

		$("#updateModal").dialog({
			closeText : ""+getLanguage("0000_close")+"",
			autoOpen : false,
			width : 600,
			modal : true,
			title: getLanguage('3000_45'),
			appendTo:"form",
			resizable : true,
			buttons : [
					{
						text : "<spring:message code='0000_ok'/>",
						"class" : "btn btn-primary btn-minier",
						click : function() {
							isPublicFunc(function(){
								if(!$("#updateScore").valid()){
									return;
								}
								if(cellData!=null&&cellData.strategy===1 && cellData.strategyScore*cellData.pickedAnswers.length >$("#updateScore").val()){
									OpenMsgDlg(getLanguage('x_0452'));
									return;
								}
								//判断为批量修改还是单独修改
								var param = {
										"score" : $("#updateScore").val(),
										"id":$("#updateId").val(),
										"parentId":id
								};
								
								//保存
								PostRequest("../ExaminationPageFolder/updateExaminationPaperQuestionScore", function(data){
											callbackFunction(data);	
											$("input-cell").val(null);
											$("#updateModal").dialog("close");
								}, param);
							});
							
						}
					},
					{
						text : "<spring:message code='0000_cancle'/>",
						"class" : "btn btn-default btn-minier",
						click : function() {
							$(this).dialog("close");
						}
					} ],
		});/* updateModal */

		$.contextMenu({
            trigger: 'left',
            selector: '#addNewQuestion',
            build: function ($trigger, e) {
            	 if (!hasRight("2001_OTSmgr_45") ) {
            		 OpenMsgDlg("<spring:message code='0000_permission'/>");
					 return;
				 }
                var itemsAry = {};
                itemsAry["_1"] = { name: ""+getLanguage("4000_22")+""};
                itemsAry["_2"] = { name: ""+getLanguage("4000_23")+""};
                itemsAry["_3"] = { name: ""+getLanguage("4000_35")+""};
                itemsAry["_4"] = { name: ""+getLanguage("4000_judgeQuetion")+""};
                itemsAry["_5"] = { name: ""+getLanguage("4000_essayquestion")+""};
            
                return {
                    callback: function (key, options) { 
                    	isPublicFunc(function(){
                            if (key == "_1") {/* 单选题 */
                            	var param={'title':'', 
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
                            		console.log(JSON.stringify(param));
    								var json = {
    									"data" : JSON.stringify(param),
    									"id":id,
    									"type":pType
    								};
                            		PostRequest(
                            				"/mainFrame/trainWeb/addRepositorySingleQuestion",
    										function(data) {
                            					callbackFunction(data)
    										}, json);
                            	},param);/* 单选题 */
                            }else if(key == "_2"){
                            	/* 多选题 */ 
                            	var param={'title':'', 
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
    									"id":id, "difficult":"0",
    									"type":pType
    								};
    								PostRequest(
    										"/mainFrame/trainWeb/addRepositoryMultipleQuestion",
    										function(data) {
    											callbackFunction(data)
    										}, param);

    							},param); /* 多选题 */
                            	/* 多选题 */
                            }else if(key == "_3"){
                            	var param = {
                           			"difficult":"0",
                           			"pageTag": "exam", // 参数， 包含exam和question 代表此时是试卷还是考试
                        		};
                            	window.top.OpenFillQuestionDlg(function(param){
                            		var json = {
        									"data" : JSON.stringify(param),
        									"id":id,
        									"type":pType
        								};
                            		PostRequest(
    		                				"/mainFrame/trainWeb/addRepositoryFillQuestion",
    										function(data) {
    		                					callbackFunction(data)
    										}, json);
                            		
                            	},param);
                            	/* 填空题 */  /* 填空题*/
                            }else if(key == "_4"){
                            	/* 判断题 */  /* 判断题*/
                            	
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
        									"id":id,
        									"type":pType
        								};
                            		PostRequest(
    		                				"/mainFrame/trainWeb/addRepositoryJudgeQuestion",
    										function(data) {
    		                					callbackFunction(data)
    										}, json);
                            		
                            	},param);
                            	
                            	
                            }else if(key == "_5"){
                            	/* 问答题 */  /* 问答题*/
                            	var param = {
                           			"difficult":"0",
                           			"pageTag": "exam", // 参数， 包含exam和question 代表此时是试卷还是考试
                         		};
                            	 
								 window.top.OpeneasyQuestionDlg(function(param){
                            		var json = {
        									"data" : JSON.stringify(param),
        									"id":id,
        									"type":pType
        								};
                            		PostRequest(
    		                				"/mainFrame/trainWeb/addRepositoryEssayQuestion",
    										function(data) {
    		                					callbackFunction(data)
    										}, json);
                            		
                            	},param);
                            	
                            }else if(key == "_6"){
                            	/* 材料题 */  /* 材料题*/
                            }else if(key == "_7"){
                            	/* 量标题 */  /* 量表题*/
                            }
                    	});
                    },
                    items: itemsAry


                };
            }
        });
		
		 
		$("#up").click(function(){
						var allIds= $("#question-table").jqGrid('getDataIDs');
						var ids = $("#question-table").jqGrid('getGridParam', 'selarrrow');
						ids=orderSelarrrow(allIds,ids);
						if(ids.length > 0)
							{
							var param = {"id": GetRequest()["id"],
									"questionids":JSON.stringify(ids),
									"dir":"up",
									"type":type
									
									};

							PostRequest("/mainFrame/trainWeb/moveQuestion",
									function(data) {
								reload();
								
								g_initselect = ids;
								
								
								
								
							},param);

							}
					});
		$("#down").click(function(){
			
			var allIds= $("#question-table").jqGrid('getDataIDs');
			var ids = $("#question-table").jqGrid('getGridParam', 'selarrrow');
			ids=orderSelarrrow(allIds,ids);
			if(ids.length > 0)
			{
				var param = {"id": GetRequest()["id"],
						"questionids":JSON.stringify(ids),
						"dir":"down",
						"type":type
						};

				PostRequest("/mainFrame/trainWeb/moveQuestion",
						function(data) {
					reload();
					g_initselect = ids;
				},param);

				}
				
			
				
		});
		
		var itemsAry = {};

		if(type!=="forPaper"){
			itemsAry["_1"] = { name: ""+getLanguage("auto_2304")+""};
		}else{
			$("#back").hide();
		}
		PostRequest('/mainFrame/trainWeb/ExaminationPageFolder/selectExaminationById', function(res){
			//初始化考试内试卷的值

			if(res.noExam){
				$.contextMenu({
					trigger: 'left',
					selector: '#addQuestion',
					build: function ($trigger, e) {
						if (!hasRight("2001_OTSmgr_45") ) {
							OpenMsgDlg("<spring:message code='0000_permission'/>");
							return;
						}
						itemsAry["_2"] = { name: ""+getLanguage("auto_2498")+"("+getLanguage("3000_97")+")"};
						return {
							callback: function (key, options) { 
								if (key == "_1") {/* 题库选择 */
										let paramData = {
												"type":type,
												"id":parentId,
												"parentId":parentId,
												"currentType":"forPaper",
												"currentId":id,
												"treeType":res.isLevelBank ? 'forlevel': type,
												"url":"/mainFrame/trainWeb/selectRepositoryQuestion"
											};
										window.top.openSelecteQuestion(function(param,dlg){
											
											let json = {
													"id":id,	
													"data":JSON.stringify(param),
													"type":pType
												};
												
											PostRequest("/mainFrame/trainWeb/addQuestion_parentType",function(data) {
												
														callbackFunction(data,dlg,json);
														
													}, json);
										},paramData)
										
									}
								if(key == "_2"){/* 培训资源 */
									
									let paramData = {
											"id":id,
											"type":"forresource",
											"parentId":parentId,
											"url":"/mainFrame/trainWeb/selectRepositoryQuestion"
										};
									window.top.openSelecteQuestion(function(param,dlg){
										
										let json = {
											"id":id,
											"data":JSON.stringify(param),
											"type":pType
										};
											
										PostRequest("/mainFrame/trainWeb/addQuestion_parentType",function(data) {
											
												callbackFunction(data,dlg,json);
												
											}, json);
										},paramData)
								}
							},
							items: itemsAry
						};
					}
				});
			}else{
				$.contextMenu({
					trigger: 'left',
					selector: '#addQuestion',
					build: function ($trigger, e) {
							if (!hasRight("2001_OTSmgr_45") ) {
								OpenMsgDlg("<spring:message code='0000_permission'/>");
								return;
							}
						if(res.isLevelBank){
							itemsAry["_3"] = { name: ""+getLanguage("y_0019")+"("+getLanguage("3000_97")+")"};

						}else{
							itemsAry["_2"] = { name: ""+getLanguage("auto_2498")+"("+getLanguage("3000_97")+")"};

						}
						return {
							callback: function (key, options) { 
								isPublicFunc(function(){
									if (key == "_1") {/* 题库选择 */
										let paramData = {
												"type":type,
												"id":parentId,
												"parentId":parentId,
												"currentType":"forPaper",
												"currentId":id,
												"treeType":res.isLevelBank ? 'forlevel': type,
												"url":"/mainFrame/trainWeb/selectRepositoryQuestion"
											};
										window.top.openSelecteQuestion(function(param,dlg){
											
											let json = {
													"id":id,	
													"data":JSON.stringify(param),
													"type":pType
												};
												
											PostRequest("/mainFrame/trainWeb/addQuestion_parentType",function(data) {
												
														callbackFunction(data,dlg,json);
														
													}, json);
										},paramData)
										
									}else if(key == "_2"){/* 培训资源 */
										
										let paramData = {
												"id":id,
												"type":"forresource",
												"parentId":parentId,
												"url":"/mainFrame/trainWeb/selectRepositoryQuestion"
											};
										window.top.openSelecteQuestion(function(param,dlg){
											
											let json = {
												"id":id,
												"data":JSON.stringify(param),
												"type":pType
											};
												
											PostRequest("/mainFrame/trainWeb/addQuestion_parentType",function(data) {
												
													callbackFunction(data,dlg,json);
													
												}, json);
											},paramData)
									}else if(key == "_3"){
										let paramData = {
											"id":id,
											"type":"forlevel",
											"parentId":parentId,
											"url":"/mainFrame/trainWeb/selectRepositoryQuestion"
										};
										window.top.openSelecteQuestion(function(param,dlg){
											
											let json = {
													"id":id,
													"data":JSON.stringify(param),
													"type":pType
												};
												
											PostRequest("/mainFrame/trainWeb/addQuestion_parentType",function(data) {
												
													callbackFunction(data,dlg,json);
													
												}, json);
											},paramData)

									}
								});
							},
							items: itemsAry
						};
					}
				});
			}
		
		},{id:parentId || id});

	

	function isPublicFunc(callbackFunc){
		PostRequest("../ExaminationPageFolder/checkPaperState",function(data){
			if(data["result"]=="success"){
				
				callbackFunc();
			}else{
				window.top.OpenMsgDlg(data["param"]);
				return;
			}
		},{"id":id,"type":type,"parentId":parentId});	
	}
	function resizeGirdPageHeight() {
		$("#question-table").setGridWidth(getClientWidth() -50);
		setJqgridWidthAutoAttr("question-table", "question-table_nav");
		resizeGirdHeight("question-table",40);
	}
</script>
</html>
