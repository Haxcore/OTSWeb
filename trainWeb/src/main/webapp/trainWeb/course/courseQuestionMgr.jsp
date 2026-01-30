<%@ page language="java" contentType="text/html; charset=utf-8"
	pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="utf-8">
<title>Insert title here</title>
<style>
	.note_content{
		cursor: pointer;
		display: inline-block;
		width: 100%;
		text-decoration: underline;
		overflow: hidden;
		text-overflow: ellipsis;
		white-space: nowrap;
		color: #205b97;
	}
</style>
</head>
<body>
	<form>
		 <div class="container-fluid  form-horizontal "
			style="margin-top: 5px;">
			<div class="row-fluid form-group">
			 

<div class="col-md-9">
	<div class="col-md-3">
					<div class="row-fluid ">
						<label class="col-md-4 control-label no-padding-right">  <spring:message code="auto_2188"/>
						</label>
						<div class="col-md-8">
							<input type="text" id="questionTitleFilter"   class="col-md-12 filter_cell" />
						</div>
					</div>
				</div>
				
				
</div>
				<div class="col-md-3">
					<div class="btn-group pull-right">
						<button class="btn btn-primary "  type='button' id="question_query">
							<spring:message code="0000_query" />
						</button>
						<button class="btn btn-default "  type='button' id="question_clear">
							<spring:message code="0000_clear" />
						</button>
					</div>
				</div>
			</div>
		</div>
		 

		<table id="questionTable"></table>
		<div id="questionTablenav"></div>
		<!-- 问题回答列表 -->
		<div id="questionAnswerDlg" style="display: none">
			<div class="row-fluid">
						<table id="questionAnswerTable"></table>
						<div id="questionAnswerTablenav"></div>
			</div>	
		</div>
		<!--问题内容  -->
		<div id="courseQuestionDlg" title="<spring:message code='auto_2187'/>" style="display: none">
			<textarea type="text" id="questionDlg_content"
				style="width: 100%; height: 140px" placeholder=""
				name="questionDlg_content" readonly="readonly"
				class="from-group  content_cell"></textarea>
		</div>



		<%@ include file="../../commonResource/jsp/asynhead.jsp"%>
	</form>
	<script type="text/javascript">
	var g_questionnaireid = null;
	
	function deleteMember(target)
	{
		if(!!parseInt(sessionStorage.getItem("cPubState"))){
			
			OpenMsgDlg(""+getLanguage("auto_2031")+"");
			return;
		};
		OpenConfirmDlg(""+getLanguage("auto_1630")+"?", function(param){
			
			PostRequest(
					"/mainFrame/trainWeb/Course/deleteCourseQuestion",
					function(data) {

						if (data["result"] == "success") {
							reloadquestionjqgrid();

						} else {
							OpenMsgDlg(data["param"]);
						}
					}, param);
			
		},{"id": $(target).attr("rowid")  });
	}
	g_docReady =(function() {
		
		$("#question_clear").click(function(){
			
			$(".filter_cell").val("");
		});
		g_questionnaireid = GetRequest()["id"];
			$("#questionTable")
					.jqGrid(
							{
								url : '/mainFrame/trainWeb/Course/queryquestion',
								datatype : 'local',
								mtype : 'post',
								height : 250,
								width : getClientWidth() - 30,
								postData : {
									"querycolumn" : JSON.stringify([ 'id', 'content', 'task', 'answerandlook', 'creater','createtime','lasteanswer','lastanswertime' ]),
									"idcolumn" : "id"
								},
								 shrinkToFit: false,
								colNames : ['id',
										''+getLanguage('auto_2188')+'',''+getLanguage('auto_1671')+'', 
										''+getLanguage('auto_2112')+'/'+getLanguage('auto_922')+'',
										''+getLanguage('auto_2159')+'',
										''+getLanguage('auto_2160')+' ',
										''+getLanguage('auto_2161')+'',
										''+getLanguage('auto_2162')+'',
										''+getLanguage('4000_07')+'' 
										],
								colModel : [
										{
											name : 'id',
											width : 60,
											editable : true,hidden:true
										},
										{
											name : 'content',
											width : 370,sortable:false,
											formatter : function(cellvalue,options, rowObject) {
										 
												var checkContent = "onclick=checkContent(event,this)";
												return  "<span class='note_content'  " + checkContent + " content= '" + cellvalue + "' >"+cellvalue+"</span>";
											},
										},
										{
											name : 'task',
											width : 200
										},
										{
											name : 'answerandlook',sortable:false,
											formatter : function(cellvalue, options, rowObject) {
										 
												var checkFunc = "onclick=checkFunc(event,this)";
												return  '<div class="btn-group" >' +
												"<button   type='button' class='btn btn-primary btn-sm'  " + checkFunc + " rowid= '" + options.rowId + "' >"+getLanguage("auto_1697")+"</button></div>";
												},
											width : 150
										},	{
											name : 'creater',
											width : 120
										},	{
											name : 'createtime',
											width : 170
										},
										{
											name : 'lasteanswer',
											width : 120
										},
										{
											name : 'lastanswertime',
											width : 170
										},
										
										{
											name : 'oper',title:false,
											width : 150,sortable:false,
											formatter : function(cellvalue, options, rowObject) {
										 
												var delFunc = "onclick=deleteMember(this)";
												var lookFunc = "onclick=openQuestionnarieViewFunc(this)";
												return  '<div class="btn-group" >' +
												"<button   type='button' class='btn btn-primary btn-sm'  " + delFunc + " rowid= '" + options.rowId + "' >"+getLanguage("0000_title_del")+"</button></div>"
												//+"<button  class='btn btn-primary btn-sm'  " + lookFunc + " memid= '"+ options.rowId + "' questionnaireid='" + rowObject[6] + "' >"+getLanguage("auto_1697")+"</button></div>"
													+"</div>"
												;
											}
										} ],
								viewrecords : true,
								rowNum : 30,
								//loadonce:true, //一次加载全部数据到客户端，由客户端进行排序。
								sortable: true,
								sortname: 'createtime', //设置默认的排序列
								sortorder: 'asc',
								rowList : [ 30, 60,100 ],
								pager : $("#questionTablenav"),
								multiselect : true,
								loadComplete : function() {
									var table = this;
									setTimeout(function() {
										updatePagerIcons(table);
									}, 0);
								}
							});
			$("#questionTable")
					.jqGrid(
							'navGrid',
							"#questionTablenav",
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
									var $jqgried = $("#questionTable");
									var selectid = $jqgried.jqGrid(
											'getGridParam', 'selarrrow');
									if (selectid.length == 0) {
										return;
									}
									formatJqGridPage($jqgried);
									var param = {
										"ids" : JSON.stringify(selectid)
									};
									if(!!parseInt(sessionStorage.getItem("cPubState"))){
										
										OpenMsgDlg(""+getLanguage("auto_2031")+"");
										return;
									};
									OpenConfirmDlg(""+getLanguage("auto_1630")+"?", function(param){
										
										PostRequest(
												"/mainFrame/trainWeb/Course/deleteCourseQuestion",
												function(data) {

													if (data["result"] == "success") {
														reloadquestionjqgrid();

													} else {
														OpenMsgDlg(data["param"]);
													}
												}, param);
										
									},param);
								},
								delicon : 'ace-icon fa fa-trash-o red',
								refresh : true,
								refreshicon : 'ace-icon fa fa-refresh green'
							});
			
			$("#courseQuestionDlg")
			.dialog(
					{
						closeText : ""+getLanguage("0000_close")+"",
						autoOpen : false,
						height : 280,
						width : 800,
						modal : true,
						appendTo : "form",
						resizable : true,
						//show: 'fade',
						////hide: 'fade',
						title : "",
						buttons : [
								{
									text : "<spring:message code='0000_ok'/>",
									"class" : "btn btn-primary btn-minier",
									click : function() {
										$("#courseQuestionDlg").dialog("close");
									}
								}
							 ],
						close : function() {
						}
					});
			
			
			setJqgridWidthAutoAttr("questionTable", "questionTablenav");
			//resizeGirdHeight("questionTable", 120);
			reloadquestionjqgrid();
			checkInit();
			$("#question_query").click(function(){
				reloadquestionjqgrid();
			});
			$(window).resize(function() {
				$(window).unbind("onresize");
				//resizeGirdHeight("questionTable", 120);
				$(window).bind("onresize", this);
			});
			parent.resizecourseQuestionMgrframe();
		});
		
		function reloadquestionjqgrid() {
			console.log("question");
			$("#questionTable").jqGrid('appendPostData', {
				"id" : g_questionnaireid,
				"content":$("#questionTitleFilter").val()
			});
			$("#questionTable").jqGrid('setGridParam', {
				datatype : 'json'
			}).trigger('reloadGrid');
		}
		function checkInit(){
			//问题回答 列表初始化
			$("#questionAnswerTable").jqGrid(
					{
						url : '/mainFrame/trainWeb/Course/queryquestion_Answer',
						datatype : 'local',
						mtype : 'post',
						width :parent.getContentWidth()/2,
						height:parent.getContentHeight()/2,
						postData : {
							"querycolumn" : JSON.stringify([ 'id', 
									'content','creater','createtime']),
							"idcolumn" : "id",
						},
						colNames : ['id',
								''+getLanguage('auto_2188')+'',
								''+getLanguage('auto_2189')+'',
								''+getLanguage('auto_2190')+'',
								],
						colModel : [
								{
									name : 'id',
									editable : true,hidden:true
								},
								{
									name : 'content',
								},{
									name : 'creater',
								},	{
									name : 'createtime',
								}],
						viewrecords : true,
						rowNum : 30,
						//loadonce:true, //一次加载全部数据到客户端，由客户端进行排序。
						sortable: true,
						sortname: 'createtime', //设置默认的排序列
						sortorder: 'asc',
						rowList : [ 30, 60,100 ],
						pager : $("#questionAnswerTablenav"),
						multiselect : false,
						loadComplete : function() {
							var table = this;
							setTimeout(function() {
								updatePagerIcons(table);
							}, 0);
						}
					});
		$("#questionAnswerTable").jqGrid('navGrid',"#questionAnswerTablenav",{ //navbar options
						edit :false,
						add : false,
						search : false,
						del : false,
						refresh : true,
						refreshicon : 'ace-icon fa fa-refresh green'
					});
		$("#questionAnswerDlg").dialog(
				{
					closeText : ""+getLanguage("0000_close")+"",
					autoOpen : false,
					width :30+parent.getContentWidth()/2,
					modal : true,
					appendTo:"form",
					resizable : false,
					title : ""+getLanguage("auto_2191")+"",
					buttons : [
							{
								text : "<spring:message code='0000_cancle'/>",
								"class" : "btn btn-default btn-minier",
								click : function() {
									$(this).dialog("close");
								}
							} ],
					close : function() {
					}
				});
	}		
	function checkFunc(event,target){
		event.stopPropagation()
		$("#questionAnswerTable").jqGrid('appendPostData', {
			"id":$(target).attr("rowid")
		});
		$("#questionAnswerTable").jqGrid('setGridParam', {
			datatype : 'json'
		}).trigger('reloadGrid');
		$("#questionAnswerDlg").dialog("open");
	}
	function checkContent(event,target){		
		event.stopPropagation()
		$(".content_cell").val('');
		$("#questionDlg_content").val($(target).attr("content"));
		$("#courseQuestionDlg").dialog("open");
	}
	</script>
</body>
</html>
