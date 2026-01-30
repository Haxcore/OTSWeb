<%@ page language="java" contentType="text/html; charset=utf-8"
	pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="utf-8">
<title></title>
</head>
<body>
	<form>
		<div id="filter" class="row-fluid form-group">
				<div class="col-md-3">
					<div class="row-fluid ">
						<label class="col-md-4 control-label no-padding-right">
							<spring:message code="auto_2193"/>: </label>
		
						<div class="col-md-8">
							<input type="text" id="filter_name" class="col-md-12 filter_cell" />
						</div>
		
					</div>
				</div>
				
				<div class="col-md-3">
				
				<div class="row-fluid ">
						<label class="col-md-4 control-label no-padding-right">
							<spring:message code="auto_1844"/>: </label>
		
						<div class="col-md-8">
							<select id="filter_type" style="width: 100%">
								<option value="-1"><spring:message code="4000_08" /></option>
								<option value="SingleQuestion"><spring:message code="4000_22"/></option>
								<option value="FillQuestion"><spring:message code="4000_35"/></option>
							</select>
						</div>
					</div>	
				</div>
				
				<div class="col-md-6">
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
				<button  type='button' class="btn btn-primary btn-sm" id="add-Question">
					<spring:message code="auto_2194"/>
				</button>		
		</div>
		<table id="question-table"></table>
		<div id="question-pager"></div>
	 
		<!-- /.modal -->
		<%@ include file="../../commonResource/jsp/head.jsp"%>
	</form>	
</body>
<script type="text/javascript">
	var courseID = GetRequest()["id"];
	var type="forCourse";
	$(function(){
		$("#question-table").jqGrid(
				{
					url : "/mainFrame/trainWeb/selectRepositoryQuestion",
					datatype : 'json',/* local不加载数据 xml/json加载数据 */
					width : getContentWidth() - 30,
					mtype : 'post',
					postData : { 
						"querycolumn" : JSON.stringify([ 'id', "name","type",
								"remark" ]),
						"idcolumn" : "id",
						"type":type,
						"id":courseID
					},
					colNames : [ 'ID', ""+getLanguage("auto_2195")+"",""+getLanguage("0000_root")+"",""+getLanguage("4000_44")+"", ""+getLanguage("4000_07")+"" ],
					colModel : [ {
						name : 'id',
						 
						hidden : true,
					 
						width : 0
					}, {
						name : 'name',
					}, {
						name : 'type',
					},{
						name : 'remark',
					}, {
						name : 'operation',
						width : 100,
						formatter : function(cellvalue,
								options, rowObject) {
							console.log(rowObject);
							var delFunc = "onclick=openDeleteDlg(this)";
							var editFunc = "onclick=openUpdateDlg(this)";
							return "<div class='btn-group'>"
									+ "<button   type='button' class='btn btn-primary btn-sm'  type='"+ rowObject[2]  +"'" + editFunc + " rowid= '" + options.rowId + "' >"+getLanguage("0000_title_edit")+"</button>"
									+ "<button   type='button' class='btn btn-primary btn-sm'  " + delFunc + " rowid= '" + options.rowId + "' >"+getLanguage("0000_title_del")+"</button></div>";
						}
					}],
					 
					pager : $("#question-pager"),
					viewrecords : true,
					rowNum : 30,
					rowList : [ 30, 50, 100 ],			
					multiselect : true,
					loadComplete : function() {
						var table = this;
						setTimeout(function() {
							updatePagerIcons(table);
						}, 0);
					},
				});
		$("#query").click(function(){
			reload()
			});
		$("#clear").click(function(){
			$("filter_type").val("0");
		});
		setJqgridWidthAutoAttr("question-table", "question-pager");
		resizeGirdHeight("question-table");
		$(window).resize(function() {
			$(window).unbind("onresize");
			resizeGirdHeight("question-table");
			$(window).bind("onresize", this);
		});
	})
	function reload()
	{
		$('#question-table').jqGrid("clearGridData");
		$("#question-table").jqGrid('appendPostData', {
		"id":courseID,
		"type":type,
		"filter" : $("#filter_type").val() 
	});

	$("#question-table").jqGrid('setGridParam', { datatype: 'json' }).trigger("reloadGrid");
	}

	//返回处理函数
	function callback(data) {
		if (data["result"] == "success") {
			$("#question-table").trigger("reloadGrid");
		} else {
			OpenMsgDlg(data["param"]);
		}
	}
	//向模态框传值
	function openDeleteDlg(target) {
		if(!!parseInt(sessionStorage.getItem("cPubState"))){
			
			OpenMsgDlg(""+getLanguage("auto_2031")+"");
			return;
		};
		var ids = [];
		var param = {
				"id" :$(target).attr("rowid"),//多选删除
			};
		OpenConfirmDlg(""+getLanguage("auto_1630")+"", function(data){
			PostRequest("deleteCourseQuestion",callback, data);
		}, param);
	}
	//向模态框传值
	function openUpdateDlg(target) {
		if(!!parseInt(sessionStorage.getItem("cPubState"))){
			
			OpenMsgDlg(""+getLanguage("auto_2031")+"");
			return;
		};
		var questionParam = {
				"id" :$( target).attr("rowid"),
			};
		PostRequest("/mainFrame/trainWeb/selectQuestionJsonDataById",
				function(data) {	//获取后台题目json数组
					if(data["type"] ==""+getLanguage("4000_23")+""){		
						OpenmultSingleQuestionDlg(function(data) {
							var ajaxParam = {
								"data" : JSON.stringify(data),
							};
							PostRequest(
									"/mainFrame/trainWeb/updateRepositoryQuestion",
									function(data) {
										if (data["result"] == "success") {
											callback(data);
										} else {
											OpenMsgDlg(data["param"]);
										}
									}, ajaxParam);
						},data);
					}
					if(data["type"] ==''+getLanguage('4000_22')+''){
						OpenSingleQuestionDlg(function(data)
								{
									var ajaxParam = {
											"data" : JSON.stringify(data),
										};
										PostRequest("/mainFrame/trainWeb/updateRepositoryQuestion",
												function(data) {
													if (data["result"] == "success") {
														callback(data);
													} else {
														OpenMsgDlg(data["param"]);
													}
												}, ajaxParam);
								},data);
					}			
				}, questionParam);
	};

	$("#select").click(function() {
		//模糊搜索
		//PostRequest("selectTrainSpace",  callback, {"name":$("#selectFilterText").val()}); 
		$("#question-table").jqGrid('setGridParam', {
			datatype : 'json',
			postData : {
				"name" : $("#selectFilterText").val()
			}
		}).trigger('reloadGrid');
	})
</script>
<script type="text/javascript">
		$.contextMenu({
            trigger: 'left',
            selector: '#add-Question',
            build: function ($trigger, e) {
            	
                var itemsAry = {};
                itemsAry["_1"] = { name: ""+getLanguage("4000_22")+""};
                itemsAry["_2"] = { name: ""+getLanguage("4000_23")+""};
                itemsAry["_3"] = { name: ""+getLanguage("4000_35")+""};
                itemsAry["_4"] = { name: ""+getLanguage("4000_judgeQuetion")+""};
                itemsAry["_5"] = { name: ""+getLanguage("4000_essayquestion")+""};
                itemsAry["_6"] = { name: ""+getLanguage("auto_2196")+"", icon: "sendemail" };
                itemsAry["_7"] = { name: ""+getLanguage("4000_scalequestion")+"", icon: "sendemail" };


                return {
                    callback: function (key, options) { 
                		if(!!parseInt(sessionStorage.getItem("cPubState"))){
            				
            				OpenMsgDlg(""+getLanguage("auto_2031")+"");
            				return;
            			};
                        if (key == "_1") {/* 单选题 */
                        	var param={'title':'', 
            		 				"seen":true,
        		 					"picked":'',
        		 					"type":0,
            		 				"items":[/* 选项，内容，id */
            		 					{"no":"A","title":"","id":guidGenerator()},
            		 					{"no":"B","title":"","id":guidGenerator()},
            		 					{"no":"C","title":"","id":guidGenerator()},
            		 					{"no":"D","title":"","id":guidGenerator()}
            		 					]
            		 		};
                        	OpenSingleQuestionDlg(function(param){
                        		console.log(JSON.stringify(param));
								var json = {
									"data" : JSON.stringify(param),
									"id":courseID,
									"type":type
								};
                        		PostRequest(
                        				"/mainFrame/trainWeb/addRepositorySingleQuestion",
										function(data) {
											callback(data);
										}, json);
                        	},param);/* 单选题 */
                        }else if(key == "_2"){
                        	/* 多选题 */ 
                        	var param={'title':'', 
            		 				"seen":true,
        		 					"pickedAnswers":[],
        		 					"type":1,
            		 				"items":[/* 选项，内容，id */
            		 					{"no":"A","title":"","id":guidGenerator()},
            		 					{"no":"B","title":"","id":guidGenerator()},
            		 					{"no":"C","title":"","id":guidGenerator()},
            		 					{"no":"D","title":"","id":guidGenerator()}
            		 					]
                        			
            		 		};
                        	OpenmultSingleQuestionDlg(function(data) {

								var param = {
									"data" : JSON.stringify(data),
									"id":courseID,
									"type":type
								};
								PostRequest(
										"/mainFrame/trainWeb/addRepositoryMultipleQuestion",
										function(data) {
											if (data["result"] == "success") {
												$("#question-table").trigger('reloadGrid');

											} else {
												OpenMsgDlg(data["param"]);
											}
										}, param);

							},param); /* 多选题 */
                        	/* 多选题 */
                        }else if(key == "_3"){
                        	var param = null;
                        	OpenFillQuestionDlg(function(param){
                        		var json = {
    									"data" : JSON.stringify(param),
    									"id":courseID,
    									"type":type
    								};
                        		PostRequest(
		                				"/mainFrame/trainWeb/addRepositoryFillQuestion",
										function(data) {
											callback(data);
										}, json);
                        		
                        	},param);
                        	/* 填空题 */  /* 填空题*/
                        }else if(key == "_4"){
                        	/* 判断题 */  /* 判断题*/
                        }else if(key == "_5"){
                        	/* 问答题 */  /* 问答题*/
                        }else if(key == "_6"){
                        	/* 材料题 */  /* 材料题*/
                        }else if(key == "_7"){
                        	/* 量标题 */  /* 量表题*/
                        }
                    },
                    items: itemsAry


                };
            }
        });
</script>
</html>
