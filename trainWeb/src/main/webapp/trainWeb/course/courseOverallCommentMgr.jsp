<%@ page language="java" contentType="text/html; charset=utf-8"
	pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="utf-8">
<title>Insert title here</title>
<style>
	.header-nav{
		height: 68px;
		line-height: 68px;
	}
	.el-text--normal{
		position: relative;
		font-size: 16px;
		font-weight: 700;
		margin-left: 60px;
	}
	.active:after{
		content: "";
		display: inline-block;
		position: absolute;
		bottom: 13px;
		left: calc(50% - 16px);
		width: 32px;
		height: 4px;
		background-color: #409EFF;
	}
	.btn-group{
		margin-left: 0px !important;
	}
	.btn-search{
		padding: 4px 20px !important;
	}
	.btn-multiDelete{
		padding: 4px 15px 3px 28px !important;
		background-size: 20% !important;
	}
	
	
</style>
<link rel="stylesheet" href="/mainFrame/trainWeb/css/eui.css" type="text/css" />
</head>
<body>
	<form>
		<div id="courseComDlg"  style="display: none">
			<div class="courseCommentPage" id="courseCommentPage" >

				<div class="header-nav" id="tabs">
					<ul class="header-tags content-wap-exam" id="header-tag" style="display: flex;">
						<li class="el-text--normal" style="margin-left: 0;">
							<a :class="{active:0==current}" href="javascript:void(0)" 
								v-on:click='switchto(0)'>
							<spring:message code='x_0409'/></a>
						</li>
						<li class="el-text--normal">
							<a :class="{active:1==current}"  href="javascript:void(0)"
							v-on:click='switchto(1)'><spring:message code='x_0410'/></a>
						</li>
					</ul>
				</div>
		
				<div class="allcomment" v-show="current==0">
					<div class="container-fluid  form-horizontal " style="margin-top: 5px;">
						<div class="row-fluid form-group">
		
		
							<div class="col-md-9">
								<div class="col-md-3">
									<div class="row-fluid ">
										<label class="col-md-4 control-label no-padding-right">
											<spring:message code="auto_2201"/>: </label>
										<div class="col-md-8">
											<input type="text" id="courseComment_nameFilter"
												class="col-md-12 filter_cell" />
										</div>
									</div>
								</div>
		
		
							</div>
							<div class="col-md-3">
								<div class="btn-group pull-right">
									<button class="newBtn btn-search " type='button' id="courseComment_query">
										<spring:message code="0000_query" />
									</button>
									<button class="newBtn btn-reset " type='button' id="courseComment_clear">
										<spring:message code="0000_clear" />
									</button>
								</div>
							</div>
						</div>
					</div>
		
		
					<table id="courseoverall_Table"></table>
					<div id="courseoverall_Tablenav"></div>
					<div id="courseCommentDlg" title="<spring:message code='auto_2101'/>" style="display: none">
						<textarea type="text" id="courseall_text"
							style="width: 100%; height: 250px" placeholder=""
							name="courseall_text" readonly="readonly"
							class="from-group  questionDlg_cell"></textarea>
					</div>
				</div>
				<div class="teacherComment" v-show="current==1" id="secTab" style="display: none;">
					<iframe :src="'./courseTeacherComment.jsp?id='+courseId"  width="100%" height="630px" frameborder="0"></iframe>
				</div>
	
			</div>
		</div>
		
		
		
		<%@ include file="../../commonResource/jsp/head.jsp"%>

	</form>
	<script type="text/javascript">
	var g_questionnaireid = null;
	var tabVue = null;
	var ifShowCourseDlg = false
	var courseCommentCallBack = null;
	var g_courseCommentInner = false;
	var g_courseCommentInner_param = null;
	var courseAllComDlg = null;




	function openCourseCommentInner(callBack,param) {
		

		$('#tabs').hide()
		ifShowCourseDlg=true
		courseCommentCallBack = callBack;
		g_courseCommentInner_param = param;

		if (!g_courseCommentInner) {
			g_courseCommentInner = true

			courseAllComDlg = $("#courseComDlg").dialog({
				autoOpen: false,
				width:getContentWidth()-500,
				height:670,
				title: getLanguage('x_0411'),
				modal: true,
				appendTo: "form",
				draggable: true,
				resizeable: true,
				buttons:[
					{
						text:"<spring:message code='0000_ok'/>",
						"class": "btn btn-default btn-minier",
						click: function () {
							courseAllComDlg.dialog("close");
							$.jgrid.gridUnload('#courseoverall_Table')

						}
					}
				]  ,
				close: function () {
					$.jgrid.gridUnload('#courseoverall_Table')

				}
			});

		}

		initCourseComTable()
		setJqgridWidthAutoAttr("courseoverall_Table", "courseoverall_Tablenav");
		reloadCourseComment();
		checkohterInit();

		courseAllComDlg.dialog("open");
		return false;
	}


	function initCourseComTable() {
		
		$("#courseoverall_Table").jqGrid(
			{
				url : '/mainFrame/trainWeb/Course/queryMultiAngleComment',
				datatype : 'local',
				mtype : 'post',
				height : 400,
				width : getContentWidth() - 200,
				postData : {
					"querycolumn" : JSON.stringify(['id','creater','createrId','avgOverRate','avgTaskConentItems', 'avgTeachConentItems',
						'avgManageRate', 'taskContentRate', 'teachingRate', 'arrangeRate', 'serviceRate', 'materialsRate',
						'siteFacilityRate', 'teachOrganizationRate', 'helpfulnessRate', 'strictRate', 'recommendabilityRate',
						'impressionContent', 'suggestionsContent', 'createtime']),
					"idcolumn" : "id"
				},
				shrinkToFit: true,
				colNames: ['id', getLanguage('auto_2201'), 'createrId', getLanguage('z_0333'), getLanguage('z_0334'), getLanguage('z_0335'),
							getLanguage('z_0336'), getLanguage('z_0293'), getLanguage('z_0297'), getLanguage('z_0303'), getLanguage('z_0304'),
							getLanguage('z_0305'), getLanguage('z_0306'), getLanguage('z_0307'), getLanguage('z_0308'), getLanguage('z_0309'),
							getLanguage('z_0310'), getLanguage('z_0311'), getLanguage('z_0312'), getLanguage('auto_2108'), getLanguage('4000_07')
				],
				colModel : [
						{
							name : 'id',
							width : 0,
							editable : true,hidden:true
						},
						{
							name : 'creater',
							width : 100
						},
						{
							name : 'createrId',
							width : 0,
							hidden:true
						},{
							name : 'avgOverRate',
							width : 100
						},{
							name : 'avgTaskConentItems',
							width : 100
						},{
							name : 'avgTeachConentItems',
							width : 100
						},{
							name : 'avgManageRate',
							width : 100
						},{
							name : 'taskContentRate',
							width : 120,
							sortable:false,
							formatter : function(cellvalue,options, rowObject) {
							
								var openCourseTaskCommentDlgFunc = "onclick=openCourseTaskCommentDlgFunc(event,this)";

								if(IsNull(cellvalue)){
									return "---";
								}

								return  '<div class="btn-group" >' +
								"<button   type='button' class='newBtn btn-search'  " + openCourseTaskCommentDlgFunc + " cid= '" +rowObject[0] + "'>"+getLanguage("auto_1697")+"</button></div>"
								
								+"</div>"
								;
							}
						},{
							name : 'teachingRate',
							width : 120,
							sortable:false,
							formatter : function(cellvalue,options, rowObject) {

								if(IsNull(cellvalue)){
									return "---";
								}
							
								var openCourseTeacherCommentDlgFunc = "onclick=openCourseTeacherCommentDlgFunc(event,this)";
								return  '<div class="btn-group" >' +
								"<button   type='button' class='newBtn btn-search'  " + openCourseTeacherCommentDlgFunc + " cid= '" +rowObject[0] + "'>"+getLanguage("auto_1697")+"</button></div>"
								
								+"</div>"
								;
							}
						},{
							name : 'arrangeRate',
							width : 100
						},{
							name : 'serviceRate',
							width : 100
						},{
							name : 'materialsRate',
							width : 100
						},{
							name : 'siteFacilityRate',
							width : 100
						},{
							name : 'teachOrganizationRate',
							width : 100
						},{
							name : 'helpfulnessRate',
							width : 100
						},{
							name : 'strictRate',
							width : 100
						},{
							name : 'recommendabilityRate',
							width : 100
						},{
							name : 'impressionContent',
							width : 120,
							sortable:false,
							formatter : function(cellvalue,options, rowObject) {

								if(IsNull(cellvalue)){
									return "---";
								}
							
								var checkCourseFunc = "onclick=checkCourseFunc(event,this,'z_0311')";
								return  '<div class="btn-group" >' +
								"<button   type='button' class='newBtn btn-search'  " + checkCourseFunc + " content= '" +rowObject[17] + "'>"+getLanguage("auto_1697")+"</button></div>"
								
								+"</div>"
								;
							}
						},{
							name : 'suggestionsContent',
							width : 120,
							sortable:false,
							formatter : function(cellvalue,options, rowObject) {
							

								if(IsNull(cellvalue)){
									return "---";
								}

								var checkCourseFunc = "onclick=checkCourseFunc(event,this,'z_0312')";
								return  '<div class="btn-group" >' +
								"<button   type='button' class='newBtn btn-search'  " + checkCourseFunc + " content= '" +rowObject[18] + "'>"+getLanguage("auto_1697")+"</button></div>"
								
								+"</div>"
								;
							}
						},{
							name : 'createtime',
							width : 200
						},{
							name : 'oper',
							width : 130,
							hidden:g_courseCommentInner_param?.from =='reportDlg'?true: false,
							sortable:false,
							formatter : function(cellvalue,
									options, rowObject) {
							
								var delFunc = "onclick=deleteMember(this)";
								return  '<div class="btn-group" >' +
								"<button  type='button'   class='newBtn btn-multiDelete'  " + delFunc + " rowid= '" + options.rowId + "' >"+getLanguage("0000_title_del")+"</button></div>"
									+"</div>"
								;
							}
						}],
				viewrecords : true,
				rowNum : 30,
				//loadonce:true, //一次加载全部数据到客户端，由客户端进行排序。
				sortable: true,
				sortname: 'createtime', //设置默认的排序列
				sortorder: 'desc',
				rowList : [ 30, 60,100 ],
				pager : $("#courseoverall_Tablenav"),
				multiselect : true,
				loadComplete : function() {
					var table = this;
					setTimeout(function() {
						updatePagerIcons(table);
					}, 0);
					// window.parent.resizecourseCommentMgrframe && window.parent.resizecourseCommentMgrframe();
				}
			});

		$("#courseoverall_Table").jqGrid( 'navGrid', "#courseoverall_Tablenav",
			{ //navbar options
				edit : false,
				editicon : 'ace-icon fa fa-pencil blue',
				add : false,
				addicon : 'ace-icon fa fa-plus-circle purple',
				search : false,
				editfunc : function() { },
				addfunc : function() { },
				del :g_courseCommentInner_param?.from =='reportDlg'?false: true,
				delfunc : function() {
					var $jqgried = $("#courseoverall_Table");
					var selectid = $jqgried.jqGrid(
							'getGridParam', 'selarrrow');
					if (selectid.length == 0) {
						return;
					}
					var param = {
						"ids" : JSON.stringify(selectid)
					};
					if(!!parseInt(sessionStorage.getItem("cPubState"))){
						
						OpenMsgDlg(getLanguage("auto_2031"));
						return;
					};
					OpenConfirmDlg(""+getLanguage("auto_1630")+"?", function(param){
						
						PostRequest(
								"/mainFrame/trainWeb/Course/deleteCourseOverallComment",
								function(data) {

									if (data["result"] == "success") {
										reloadCourseComment();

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

	}


	$(function(){

		g_questionnaireid = GetRequest()["id"];


		if(!ifShowCourseDlg){

			tabVue= new Vue({
				el:"#courseCommentPage",
				data(){
					return {
						current:0,
						courseId : GetRequest()["id"]
					};
				},
				methods:{	
					switchto(index){
						this.current = index
					}
				},
			});

			initCourseComTable()
		
			setJqgridWidthAutoAttr("courseoverall_Table", "courseoverall_Tablenav");
			reloadCourseComment();
			checkohterInit();

			$(window).resize(function() {
				$(window).unbind("onresize");
				$(window).bind("onresize", this);
			});
			parent.resizecourseQuestionMgrframe();
			$('#courseComDlg').show()
		}
		$("#courseComment_clear").click(function(){
			$(".filter_cell").val("");
		});

		$("#courseComment_query").click(function(){
			reloadCourseComment();
		});
		
	});
		
	function reloadCourseComment() {

		$("#courseoverall_Table").jqGrid('appendPostData', {
			"id" : g_courseCommentInner_param? g_courseCommentInner_param.id :g_questionnaireid,
			"name":$("#courseComment_nameFilter").val()
		});
		$("#courseoverall_Table").jqGrid('setGridParam', {
			datatype : 'json',
		}).trigger('reloadGrid')
	}

	function checkohterInit(){
		$("#courseCommentDlg").dialog(
			{
				closeText : ""+getLanguage("0000_close")+"",
				autoOpen : false,
				width : 800,
				modal : true,
				appendTo : "form",
				resizable : true,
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
						"/mainFrame/trainWeb/Course/deleteCourseOverallComment",
						function(data) {

							if (data["result"] == "success") {
								reloadCourseComment();

							} else {
								OpenMsgDlg(data["param"]);
							}
						}, param);
				
			},{"id": $(target).attr("rowid")  });
	}
	
	function checkCourseFunc(event,target,title=""){
		event.stopPropagation()
		$(".questionDlg_cell").val('');
		$("#courseall_text").val($(target).attr("content"));

		if(title){
			$("#courseCommentDlg").dialog("option", "title", getLanguage(title));
		}
		$("#courseCommentDlg").dialog("open");
	}

	function openCourseTaskCommentDlgFunc(event,target){
		event.stopPropagation()
		openCourseTaskCommentDlg(function(){

		},{"cid":$(target).attr("cid")});
	}

	function openCourseTeacherCommentDlgFunc(event,target){
		event.stopPropagation()
		openCourseTeacherCommentDlg(function(){

		},{"cid":$(target).attr("cid")});
	}
	


	</script>
</body>
</html>
