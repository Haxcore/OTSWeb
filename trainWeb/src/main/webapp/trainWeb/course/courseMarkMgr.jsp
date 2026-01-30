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
<div id="courseMarkDlg" title="<spring:message code='auto_2158'/>"  style="display: none" >
	<textarea type="text" id="questionDlg_content" style="width: 100%;height: 140px" placeholder="" name="questionDlg_content" readonly="readonly"
	 class="from-group  questionDlg_cell"></textarea>
</div>
	<form>
		 <div class="container-fluid  form-horizontal "
			style="margin-top: 5px;">
			<div class="row-fluid form-group">
			 

<div class="col-md-9">
	<div class="col-md-3">
					<div class="row-fluid ">
						<label class="col-md-4 control-label no-padding-right">  <spring:message code="auto_2158"/>
						</label>
						<div class="col-md-8">
							<input type="text" id="markTitleFilter"  class="col-md-12 filter_cell" />
						</div>
					</div>
				</div>
				
				
</div>
				<div class="col-md-3">
					<div class="btn-group pull-right">
						<button  type='button' class="btn btn-primary " id="mark_query">
							<spring:message code="0000_query" />
						</button>
						<button  type='button' class="btn btn-default " id="mark_clear">
							<spring:message code="0000_clear" />
						</button>
					</div>
				</div>
			</div>
		</div>
		 
		<table id="markTable"></table>
		<div id="markTablenav"></div>
		 
		 
		
		<%@ include file="../../commonResource/jsp/asynhead.jsp"%>
	</form>
	<script type="text/javascript">
	function deleteMember(target)
	{
		if(!!parseInt(sessionStorage.getItem("cPubState"))){
			
			OpenMsgDlg(""+getLanguage("auto_2031")+"");
			return;
		}; 
		OpenConfirmDlg(""+getLanguage("auto_1630")+"?", function(param){
			
			PostRequest(
					"/mainFrame/trainWeb/Course/deleteCourseMark",
					function(data) {

						if (data["result"] == "success") {
							reloadMarkjqgrid();

						} else {
							OpenMsgDlg(data["param"]);
						}
					}, param);
			
		},{"id": $(target).attr("rowid")  });
	}
		g_docReady=(function() {

			 
			 

			  g_marknaireid = GetRequest()["id"];

			 
$("#mark_clear").click(function(){$(".filter_cell").val("")});
			 
			$("#markTable")
					.jqGrid(
							{
								url : '/mainFrame/trainWeb/Course/querymark',
								datatype : 'local',
								mtype : 'post',
								height : 250,
								width : getClientWidth() - 30,
								postData : {
									"querycolumn" : JSON.stringify([ 'id', 'task','content', 'creater','createtime','lasteanswer','lastanswertime' ]),
									"idcolumn" : "id"
								},
								colNames : ['id',
										''+getLanguage('auto_2071')+'', 
										''+getLanguage('auto_2158'),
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
											name : 'task',
											width : 150,
										},
									 	{
											name : 'content',
											width : 380,
											sortable:false,
											formatter : function(cellvalue, options, rowObject) {
												var checkFunc = "onclick=checkFunc(event,this)";
									  	 		return  "<span class='note_content' " + checkFunc + " content= '" +cellvalue + "'  >"+cellvalue+"</span>";  
											},
										}, 
										{
											name : 'creater',
											width : 100
										},	{
											name : 'createtime',
											width : 150
										},
										{
											name : 'lasteanswer',
											width : 100,hidden:true
										},
										{
											name : 'lastanswertime',
											width : 100,hidden:true
										},
										
										{
											name : 'oper',sortable:false,
											width : 120,
											formatter : function(cellvalue, options, rowObject) {
										 
												var delFunc = "onclick=deleteMember(this)";
												var lookFunc = "onclick=openmarknarieViewFunc(this)";
												return  '<div class="btn-group" >' +
												"<button  type='button'   class='btn btn-primary btn-sm'  " + delFunc + " rowid= '" + options.rowId + "' >"+getLanguage("0000_title_del")+"</button></div>"
												//+"<button  class='btn btn-primary btn-sm'  " + lookFunc + " memid= '"+ options.rowId + "' marknaireid='" + rowObject[6] + "' >"+getLanguage("auto_1697")+"</button></div>"
													+"</div>"
												;
											}
										} ],
								viewrecords : true, shrinkToFit: false,
								rowNum : 30,
								//loadonce:true, //一次加载全部数据到客户端，由客户端进行排序。
								sortable: true,
								sortname: 'createtime', //设置默认的排序列
								sortorder: 'asc',
								rowList : [ 30, 60,100 ],
								pager : $("#markTablenav"),
								multiselect : true,
								loadComplete : function() {
									var table = this;
									setTimeout(function() {
										updatePagerIcons(table);
									}, 0);
								}
							});
			
			$(".filter_cell").val("");
			$("#markTable")
					.jqGrid(
							'navGrid',
							"#markTablenav",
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
									var $jqgried = $("#markTable");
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
												"/mainFrame/trainWeb/Course/deleteCourseMark",
												function(data) {

													if (data["result"] == "success") {
														reloadMarkjqgrid();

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
			$("#courseMarkDlg")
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
										$("#courseMarkDlg").dialog("close");
									}
								}
							 ],
						close : function() {
						}
					});
			setJqgridWidthAutoAttr("markTable", "markTablenav");
			resizeGirdHeight("markTable", 100);
			 
			reloadMarkjqgrid();//页面打开时查询
			$("#mark_query").click(function(){
				reloadMarkjqgrid();
			});
			$(window).resize(function() {
				$(window).unbind("onresize");
				 
				$(window).bind("onresize", this);
			});
			
			if(!IsNull(parent.resizePage6Pageframe))
				{
				parent.resizePage6Pageframe();
				}
		});
		var g_marknaireid = null;
		function reloadMarkjqgrid() {
			$("#markTable").jqGrid('appendPostData', {
				"id" : g_marknaireid,
				"content":$("#markTitleFilter").val()
			});
			$("#markTable").jqGrid('setGridParam', {
				datatype : 'json'
			}).trigger('reloadGrid');
		}
		function checkFunc(event,target){	
			event.stopPropagation()			
			$(".questionDlg_cell").val('');
			$("#questionDlg_content").val($(target).attr("content"));
			$("#courseMarkDlg").dialog("open");
		}
	</script>
</body>
</html>
