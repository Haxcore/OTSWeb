<%@ page language="java" contentType="text/html; charset=utf-8"
	pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="utf-8">
<title>Insert title here</title>
</head>
<body>
	<form>
		<div class="container-fluid  form-horizontal "
			style="margin-top: 5px;">
			<div class="row-fluid form-group">


				<div class="col-md-9">
					<div class="col-md-3">
						<div class="row-fluid ">
							<label class="col-md-4 control-label no-padding-right">
								<spring:message code="auto_2201"/>: </label>
							<div class="col-md-8">
								<input type="text" id="nameFilter"
									class="col-md-12 filter_cell" />
							</div>
						</div>
					</div>


				</div>
				<div class="col-md-3">
					<div class="btn-group pull-right">
						<button class="btn btn-primary " type='button' id="question_query">
							<spring:message code="0000_query" />
						</button>
						<button class="btn btn-default " type='button' id="question_clear">
							<spring:message code="0000_clear" />
						</button>
					</div>
				</div>
			</div>
		</div>


		<table id="commentTable"></table>
		<div id="commentTablenav"></div>
		<div id="courseCommentDlg" title="<spring:message code='auto_2101'/>" style="display: none">
			<textarea type="text" id="questionDlg_comment"
				style="width: 100%; height: 140px" placeholder=""
				name="questionDlg_comment" readonly="readonly"
				class="from-group  questionDlg_cell"></textarea>
		</div>



		<%@ include file="../../commonResource/jsp/asynhead.jsp"%>
	</form>
	<script type="text/javascript">
	var g_questionnaireid = null;
	
	g_docReady =(function() {
		
		$("#question_clear").click(function(){
			
			$(".filter_cell").val("");
		});
		g_questionnaireid = GetRequest()["id"];
			$("#commentTable")
					.jqGrid(
							{
								url : '/mainFrame/trainWeb/Course/querycomment',
								datatype : 'local',
								mtype : 'post',
								height : 250,
							    width : getClientWidth() - 30,
								postData : {
									"querycolumn" : JSON.stringify([ 'id', 
											'user', 'userId', 'overallRate', 'contentRate','difficultyRate','logicRate','content','createtime']),
									"idcolumn" : "id"
								},
								 shrinkToFit: false,
								colNames : ['id',
										''+getLanguage('auto_2201')+'','userId',''+getLanguage('auto_2103')+' ',''+getLanguage('auto_2104')+'', 
										''+getLanguage('auto_2105')+'',
										''+getLanguage('auto_2106')+'',''+getLanguage('auto_2107')+'',
										''+getLanguage('auto_2108')+'',''+getLanguage('4000_07')+''
										],
								colModel : [
										{
											name : 'id',
											width : 60,
											editable : true,hidden:true
										},
										{
											name : 'user',
											width : 200
										},
										{
											name : 'userId',
											width : 200,hidden:true
										},{
											name : 'overallRate',
											width : 200
										},{
											name : 'contentRate',
											width : 200
										},{
											name : 'difficultyRate',
											width : 200
										},{
											name : 'logicRate',
											width : 200
										},{
											name : 'content',
											width : 200,sortable:false,
											formatter : function(cellvalue,options, rowObject) {
										 
												var checkFunc = "onclick=checkFunc(this)";
												return  '<div class="btn-group" >' +
												"<button   type='button' class='btn btn-primary btn-sm'  " + checkFunc + " content= '" +rowObject[7] + "'>"+getLanguage("auto_1697")+"</button></div>"
												
												+"</div>"
												;
											}
										},{
											name : 'createtime',
											width : 200
										},{
											name : 'oper',
											width : 300,sortable:false,
											formatter : function(cellvalue,
													options, rowObject) {
										 
												var delFunc = "onclick=deleteMember(this)";
												var lookFunc = "onclick=openmarknarieViewFunc(this)";
												return  '<div class="btn-group" >' +
												"<button  type='button'   class='btn btn-primary btn-sm'  " + delFunc + " rowid= '" + options.rowId + "' >"+getLanguage("0000_title_del")+"</button></div>"
													+"</div>"
												;
											}
										}],
								viewrecords : true,
								rowNum : 30,
								//loadonce:true, //一次加载全部数据到客户端，由客户端进行排序。
								sortable: true,
								sortname: 'createtime', //设置默认的排序列
								sortorder: 'asc',
								rowList : [ 30, 60,100 ],
								pager : $("#commentTablenav"),
								multiselect : true,
								loadComplete : function() {
									var table = this;
									setTimeout(function() {
										updatePagerIcons(table);
									}, 0);
									window.parent.resizecourseCommentMgrframe && window.parent.resizecourseCommentMgrframe();
								}
							});
			$("#commentTable")
					.jqGrid(
							'navGrid',
							"#commentTablenav",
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
									var $jqgried = $("#commentTable");
									var selectid = $jqgried.jqGrid(
											'getGridParam', 'selarrrow');
									if (selectid.length == 0) {
										return;
									}
									var param = {
										"ids" : JSON.stringify(selectid)
									};
									if(!!parseInt(sessionStorage.getItem("cPubState"))){
										
										OpenMsgDlg(""+getLanguage("auto_2031")+"");
										return;
									};
									OpenConfirmDlg(""+getLanguage("auto_1630")+"?", function(param){
										
										PostRequest(
												"/mainFrame/trainWeb/Course/deleteCourseComment",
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
			setJqgridWidthAutoAttr("commentTable", "commentTablenav");
			//resizeGirdHeight("commentTable", 120);
			reloadquestionjqgrid();
			checkInit();
			$("#question_query").click(function(){
				reloadquestionjqgrid();
			});
			$(window).resize(function() {
				$(window).unbind("onresize");
				//resizeGirdHeight("commentTable", 120);
				$(window).bind("onresize", this);
			});
			parent.resizecourseQuestionMgrframe();
		});
		
		function reloadquestionjqgrid() {
			console.log("question");
			$("#commentTable").jqGrid('appendPostData', {
				"id" : g_questionnaireid,
				"name":$("#nameFilter").val()
			});
			$("#commentTable").jqGrid('setGridParam', {
				datatype : 'json'
			}).trigger('reloadGrid');
		}
		function checkInit(){
			$("#courseCommentDlg")
			.dialog(
					{
						closeText : ""+getLanguage("0000_close")+"",
						autoOpen : false,
						height : 250,
						width : 800,
						modal : true,
						appendTo : "form",
						resizable : true,
						//show: 'fade',
						////hide: 'fade',
						title : ""+getLanguage("auto_2101")+"",
						buttons : [
								{
									text : "<spring:message code='0000_ok'/>",
									"class" : "btn btn-primary btn-minier",
									click : function() {
										$("#courseCommentDlg").dialog("close");
									}
								}
							 ],
						close : function() {
						}
		    }); 
	}
		
	function deleteMember(target)
	{
			if(!!parseInt(sessionStorage.getItem("cPubState"))){
				
				OpenMsgDlg(""+getLanguage("auto_2031")+"");
				return;
			}; 
			OpenConfirmDlg(""+getLanguage("auto_1630")+"?", function(param){
				
				PostRequest(
						"/mainFrame/trainWeb/Course/deleteCourseComment",
						function(data) {

							if (data["result"] == "success") {
								reloadquestionjqgrid();

							} else {
								OpenMsgDlg(data["param"]);
							}
						}, param);
				
			},{"id": $(target).attr("rowid")  });
	}
	
	function checkFunc(target){
		$(".questionDlg_cell").val('');
		$("#questionDlg_comment").val($(target).attr("content"));
		$("#courseCommentDlg").dialog("open");
	}
	</script>
</body>
</html>
