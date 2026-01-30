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
	<div id="filter" class="container-fluid  form-horizontal"
		style="margin-top: 10px">
		<form>
			<div class="row-fluid form-group">
				<div class="row-fluid ">
					<div class="col-md-12">
						<div class="input-group pull-left" style="width: 100%">
							<label class="control-label no-padding-right"><spring:message code="auto_2193"/>: </label> <input
								id="selectFilterText" type="text" />
							<button  type='button' class="btn btn-primary" id="select"
								style="margin-left: 10px"><spring:message code="0000_query"/></button>
						</div>
					</div>
				</div>
			</div>
		</form>	
	</div>
	<div class="btn-group" style="width: 100%">
		<button   type='button' id="addQuestion" class="btn btn-primary btn-sm"><spring:message code="auto_2194"/></button>
	</div>
	<div>
		<table id="question-table"></table>
		<div id="questionRepository_nav"></div>
	</div>
	<!-- /.modal -->
	<%@ include file="../commonResource/jsp/head.jsp"%>
	
 
</body>
<script type="text/javascript">

  
	$("#question-table").jqGrid(
					{
						url : "selectRepositoryQuestion",
						datatype : 'json',/* local不加载数据 xml/json加载数据 */
						mtype : 'post',
						autowidth : true,
					 
						height : $(window).height() - $("#filter").height()
								- 118,
						postData : {
							"querycolumn" : JSON.stringify([ 'id', "name","type",
									"remark" ,'oper']),
							"idcolumn" : "id",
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
										+ "<button   type='button' class='btn btn-primary btn-sm'  _type='"+ rowObject[2]  +"'" + editFunc + " rowid= '" + options.rowId + "' >"+getLanguage("0000_title_edit")+"</button>"
										+ "<button   type='button' class='btn btn-primary btn-sm'  " + delFunc + " rowid= '" + options.rowId + "' >"+getLanguage("0000_title_del")+"</button></div>";
							}
						}],
						 
						viewrecords : true,
						rowNum : 30,
						rowList : [ 30, 50, 100 ],			
						pager : $("#questionRepository_nav"),
						multiselect : true,
						loadComplete : function() {
							var table = this;
							setTimeout(function() {
								updatePagerIcons(table);
							}, 0);
						},
					});
	
	
	$("#question-table").jqGrid('navGrid',"#questionRepository_nav",
			{ //navbar options
				edit : false,
				editicon : 'ace-icon fa fa-pencil blue',
				add : false,
				addicon : 'ace-icon fa fa-plus-circle purple',
				search : false,
				editfunc : function() {
					 
				},
				addfunc : function() {
					 
				},
				del : true,
				delfunc : function() {
					 OpenConfirmDlg(""+getLanguage("auto_1994")+"", function(){
						 
						 var $jqgried = $("#question-table");
							var selectid = $jqgried.jqGrid(
									'getGridParam', 'selarrrow');
							if (selectid.length == 0) {
								return;
							}
							var param = {
								"ids" : JSON.stringify(selectid)
							};
							PostRequest("deleteQuestion",function(data) {
								
									$("#question-table").trigger("reloadGrid");
								
							}, param);
					 });
				},
				delicon : 'ace-icon fa fa-trash-o red',
				refresh : true,
				refreshicon : 'ace-icon fa fa-refresh green'
			});
	
	
	setJqgridWidthAutoAttr("question-table", "questionRepository_nav");
	 

	 
	
	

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
		var ids = [];
		var param = {
				"ids" : "["+ JSON.stringify( $( target).attr("rowid")) +"]",//多选删除
			};
		OpenConfirmDlg(""+getLanguage("auto_1630")+"", function(data){
			PostRequest("deleteQuestion",callback, data);
		}, param);
	}
	//向模态框传值
	function openUpdateDlg(target) {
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
					if(data["type"] ==''+getLanguage('4000_35')+''){
						OpenFillQuestionDlg(function(data)
								{
									var ajaxParam = {
											"data" : JSON.stringify(data),
										};
										PostRequest("/mainFrame/trainWeb/updateRepositoryFillQuestion",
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
            selector: '#addQuestion',
            build: function ($trigger, e) {


                var itemsAry = {};
                itemsAry["_1"] = { name: ""+getLanguage("4000_22")+"", icon: "sendemail" };
                itemsAry["_2"] = { name: ""+getLanguage("4000_23")+"", icon: "sendemail" };
                itemsAry["_5"] = { name: ""+getLanguage("4000_35")+"", icon: "sendemail" };

                itemsAry["_3"] = { name: ""+getLanguage("4000_essayquestion")+"", icon: "sendemail" };
                itemsAry["_4"] = { name: ""+getLanguage("4000_scalequestion")+"", icon: "sendemail" };


                return {
                    callback: function (key, options) { 
                        if (key == "_5") { 
                        	var param={};
                        	OpenFillQuestionDlg(function(param){
                        		
                        		console.log(JSON.stringify(param));
								var json = {
									"data" : JSON.stringify(param)
								};
                        		PostRequest(
										"/mainFrame/trainWeb/addRepositoryFillQuestion",
										function(data) {
											callback(data);
										}, json);
                        		
                        		
                        	}, param);
                        	
                        }
                        if (key == "_1") { 
                        	var param={'title':'', 
            		 				"seen":true,
            		 			
        		 					"picked":'',
            		 				"items":[
            		 					{"no":"<spring:message code='4000_20'/>"+"A","title":"","id":guidGenerator()},
            		 					{"no":"<spring:message code='4000_20'/>"+"B","title":"","id":guidGenerator()},
            		 					{"no":"<spring:message code='4000_20'/>"+"C","title":"","id":guidGenerator()},
            		 					{"no":"<spring:message code='4000_20'/>"+"D","title":"","id":guidGenerator()}
            		 					]
            		 		};
                        	OpenSingleQuestionDlg(function(param){
                        		console.log(JSON.stringify(param));
								var json = {
									"data" : JSON.stringify(param)
								};
                        		PostRequest(
										"/mainFrame/trainWeb/addRepositoryQuestion",
										function(data) {
											callback(data);
										}, json);
                        	},param);
                        } 
                    },
                    items: itemsAry


                };
            }
        });
</script>
</html>