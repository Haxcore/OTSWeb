<%@ page language="java" contentType="text/html; charset=utf-8"
	pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="utf-8">
<style type="text/css">
.top {
	margin-top: 15px;
}
.tree-wrap{
   margin: 10px 12px;
   overflow: hidden;
   box-sizing: border-box;
   height: 100%;
   width: 90%;
   margin: 0 auto;
   padding-top: 10px;
   box-sizing: border-box;
   overflow: auto;
}
.form-inline-box{
   padding: 10px 0;
   
}

#gridAuthority-table .ui-icon-circlesmall-minus, .ui-icon-circlesmall-plus{
    font-size:larger;
    font-weight: bold;
    font-family: FontAwesome;
    display: inline;
}
/*收起 */
#gridAuthority-table .ui-icon-circlesmall-plus::before{
    content: '\f0da';
}
/* 展开 */
#gridAuthority-table .ui-icon-circlesmall-minus::before{
    content: '\f0d7';
}
a{
	cursor:pointer;
}
.el-dialog__header{
	background: #eff3f8;
}
.el-dialog__footer{
	background: #eff3f8;
}
</style>

<title>Insert title here</title>
</head>
<body style="background-color: transparent">  

<form>
<%@ include file="../commonResource/jsp/head.jsp"%>
<link rel="stylesheet" href="/mainFrame/trainWeb/css/eui.css" />
<script type="text/javascript" language="javascript" src="/mainFrame/trainWeb/css/eui.js"></script>
	
 <div class="container-fluid form-horizontal " style="margin-top:5px" id="main-table">
	 	<div  class="row-fluid" id="pagesWrap">
  			<two-layout v-on:resize-func = "resize">
  				<template  v-slot:left>
	  				<div class="tree-wrap">
	  					<div id="AuthorityTree" style="background-color:transparent"></div>
	  				</div>
  				</template>
  				<template  v-slot:right>
  					 <div id="Iteminfo" style="margin-bottom:5px" >
						<form method="get" id="Validation-Authority-Fiiter" class="form-inline" row="form">
							<div class="form-inline">
								<div class="form-inline-box">
									<!--  col-md-offset-4 -->
									<label for="fliterItem">
										<spring:message code="3000_9" />
									</label>
									<input type="text" style="width:15%;margin-right:15px" class="form-control filter_cell" placeholder="<spring:message code='auto_624'/>"
										id="fliterGroup" name="fliterGroup"></input>
									<label for="fliterGroup">
										<spring:message code="3000_10" />
									</label>
									<input type="text" style="width:15%;margin-right:15px" class="form-control filter_cell" placeholder="<spring:message code='auto_624'/>"
										id="fliterItem" name="fliterItem"></input>
									<label for="fliterGroup">
										<spring:message code="auto_625" />:
									</label>
									<input type="text" style="width:15%;margin-right:15px" class="form-control filter_cell" placeholder="<spring:message code='auto_624'/>"
										id="fliterPage" name="fliterPage"></input>
									<label for="fliterGroup">
										<spring:message code="auto_2102" />:
									</label>
									<input type="text" style="width:15%;margin-right:15px" class="form-control filter_cell" placeholder="<spring:message code='z_0032'/>"
										id="fliterUser" name="fliterUser" readOnly></input>
									<input type="hidden" id="fliterUserId" class="form-control filter_cell" name="fliterUserId"></input>


									<button type='button' class="newBtn btn-search" onClick="searchButtonClick();" id="query">
										<spring:message code="3000_12" />
									</button>
									<button class="newBtn btn-reset" id="clear" type='button'>
										<spring:message code="3000_13" />
									</button>
								</div>
							</div>
						</form>
					</div>
					<div>
						<button class="newBtn btn-set" id="batchSet" type='button'><spring:message code='z_0654'/> </button>
						<table id="gridAuthority-table"></table>
						<div id="gridAuthority-pager"></div>
					</div>
  				</template>
			  </two-layout>
			  

			<el-dialog title="<spring:message code='z_0655'/>" :visible.sync="dVisible" width="40%">
				<el-form :model="rangeSet" ref="rangeSet">
					<el-form-item label="<spring:message code='z_0656'/>">
						<el-switch v-model="rangeSet.self">
					</el-form-item>
					<el-form-item label="<spring:message code='z_0657'/>">
						<el-switch v-model="rangeSet.join">
					</el-form-item>
					<el-form-item 
						v-if="!rangeSet.self" 
						label="<spring:message code='2001_10'/>" 
						>
						<el-input readonly @click.native="choiceDepart" v-model="rangeSet.depart.names"></el-input>
					</el-form-item>
				</el-form>
				<div slot="footer" class="dialog-footer">				    
					<el-button type="primary" v-on:click="enterRangeSet"><spring:message code="0000_ok"/></el-button>
					<el-button v-on:click="dVisible = false"><spring:message code="0000_cancle"/></el-button>
				</div>
			</el-dialog>
  		</div>
  		
		<div id="batchSetDlg" style="display: none">
			<span style="color:red"><spring:message code="z_0658"/></span>
			<table>
			
				<tr>
					<td><spring:message code="z_0659"/>:</td>
					<td>
					<select id="batchSetDataRange">
							<option value="0"><spring:message code="x_0004"/></option>
							<option value="1"><spring:message code="z_0649"/></option>
							<option value="2"><spring:message code="z_0650"/></option>
							<option value="3"><spring:message code="z_0653"/></option>
							<option value="4"><spring:message code="z_0652"/></option>
							
					</select>
					 
					
						<button   style="disable:none" class="btn btn-primary batchSet_courseDepRange " id="batchSetSelectDep" type='button'>
							<spring:message code="auto_1605"/>
									</button>
					</td>
				</tr>
				<tr  class="batchSet_courseDepRange" style="disable:none">
				<td ><spring:message code="z_0652"/>:
				</td><td>
				<textarea style="width:400px" readonly="readonly" id="batchSetSelectDep_dep" rows="" cols=""></textarea>
				
				<input  id="batchSetSelectDep_depid"  type="hidden" />
				</td>
				</tr>
			</table>
		</div>
        <!-- 树节点操作弹出窗口 -->  
		<div id="AuthorityDialog" style="display: none">
			<!-- 样式设为none 则空间隐藏 -->
			<div id="addRoleForm">
				<table>
					<tr>
						<td><label style="margin-left: 80px" for="RoleCode"><spring:message
									code="3000_14" /> </label></td>
						<td><input maxlength="5" type="text" id="RoleCode" placeholder="<spring:message code='auto_1546'/>"
							name="Role_Code" class="AuthorityDialog_cell"/> </td>
						<td><label for="RoleName"><spring:message
									code="3000_15" /> </label></td>
						<td><input type="text" id="RoleName"   class="AuthorityDialog_cell" name="Role_Name" /> <span
							class="required_prompt" style="color: #FF0000">*</span></td>
					</tr>
				</table>
			</div>
		</div>
		<div id="DepartMentDialog" style="display: none">
			<table>
				<tr>
					<td style="display:none"  ><span><spring:message code="3000_16" /></span><span
						class="required_prompt">*</span></td>
					<td style="display:none" ><input type="text" id="DepartMentCode"
						name="DepartMent_Code" 
						class=" " /></td>
					<td><span><spring:message code="3000_17" /></span><span
						class="required_prompt">*</span></td>
					<td><input type="text" id="DepartMentName"
						name="DepartMent_Name"
						class="required   DepartMentDialog_needcheck" /></td>
				</tr>
			</table>
		</div>
		<div id="EmployeeDialog" style="display: none">
			<table>
				<tr>
					<td><span><spring:message code="3000_18" /></span><span
						class="required_prompt">*</span></td>
					<td><input type="text" id="EmployeeCode" name="Employee_Code"
						class="required  EmployeeDialog_needcheck" /></td>
					<td><span><spring:message code="3000_19" /> </span><span
						class="required_prompt">*</span></td>
					<td><input type="text" id="EmployeeName" name="Employee_Name"
						class="required   EmployeeDialog_needcheck" /></td>
				</tr>
			</table>
		</div>
		<div id="setParamDialog" style="display: none">
			<div id="subPage"></div>
		</div>
		<div id="addAuthorityDialog" style="display: none">
			<table>
				<tr>
					<td><span><spring:message code="3000_20" /></span><span
						class="required_prompt">*</span></td>
					<td><select id="AuthorityGroup_Combobox" class="combobox">
							<option value="---<spring:message code='auto_626'/> ---"></option>
							<option value="<spring:message code='2001_0'/>"></option>
							<option value="<spring:message code='auto_620'/>"></option>
							<option value="-<spring:message code='1000_employeemgr'/>"></option>
					</select></td>
					<td><span><spring:message code="3000_21" /></span><span
						class="required_prompt">*</span></td>
					<td><select id="AuthorityItem_Combobox" class="combobox">
							<option value="<spring:message code='auto_627'/>"></option>
							<option value="<spring:message code='auto_628'/>"></option>
							<option value="<spring:message code='auto_629'/>"></option>
							<option value="<spring:message code='auto_630'/>"></option>
					</select> <input type="text" id="AuthorityItem_Id" style="display: none"
						value="34980be7-19ca-4c0f-9730-9a6247174701"></input></td>
				</tr>
			</table>
		</div>

		



		<div id="MemberManager" class="tabbable" id="tabs-210004"
			style="display: none">
			<ul class="nav nav-tabs">
				<li id="DepartMentManage" class="active"><a
					href="#panel-888830" data-toggle="tab"><spring:message
							code="3000_22" /></a></li>
				<li><a href="#panel-372648" data-toggle="tab"><spring:message
							code="3000_23" /></a></li>
				<li><a href="#panel-visitorCom" data-toggle="tab"><spring:message code="auto_631"/></a></li>
				<li><a href="#panel-visitor" data-toggle="tab"><spring:message code="3000_200"/></a></li>
				<li><a href="#panel-position" data-toggle="tab"><spring:message code="1000_Positionmgr"/></a></li>

			</ul>
			<div class="tab-content">
				<div class="tab-pane active" id="panel-888830">
					<p>
						<spring:message code="3000_24" />
					</p>
					<table id="grid-table"></table>
					<div id="grid-pager"></div>
				</div>
				<div class="tab-pane" id="panel-372648">
					<p>
						<spring:message code="3000_25" />
					</p>
					<table id="gridEmployee-table"></table>
					<div id="gridEmployee-pager"></div>
				</div>
				<div class="tab-pane" id="panel-visitorCom">
					<p>
						<spring:message code="auto_632"/>
					</p>
					<table id="gridVisitorCom-table"></table>
					<div id="gridVisitorCom-pager"></div>
				</div>
				
				<div class="tab-pane" id="panel-visitor">
					<p>
						<spring:message code="auto_633"/>
					</p>
					<table id="gridVisitor-table"></table>
					<div id="gridVisitor-pager"></div>
				</div>
					
				<div class="tab-pane" id="panel-position">
					<p>
						<spring:message code="auto_634"/>
					</p>
					<table id="gridPosition-table"></table>
					<div id="gridPosition-pager"></div>
				</div>
				
			</div>
		</div>
	</div>

	<script type="text/javascript">//过滤查询函数
		var Layout=null;
		$(function(){
			$(".batchSet_courseDepRange").hide();
			
			$("#batchSetDataRange").change(function(){
				 
				if($("#batchSetDataRange").val() =="4"){
					$(".batchSet_courseDepRange").show();
				}else{
					$(".batchSet_courseDepRange").hide();
				}
			})
			
			
			$("#batchSetSelectDep,#batchSetSelectDep_dep").click(function(){
				OpenSelecteMulDep(function(data) {
					 
					var ids = "";
					var names = "";
					
					//插入一行
					for(var i=0;i<data.length;i++){
						if(ids == ""){
							ids = data[i].id;
							names  =  data[i].value;
						}else{
							ids  = ids +","+data[i].id;
							names  = names +","+data[i].value;
						}
					}
					
					$("#batchSetSelectDep_dep").val(names);
					$("#batchSetSelectDep_depid").val(ids);
				},$("#batchSetSelectDep_depid").val());
			});
			
			$("#batchSetDlg").dialog(
					{ //成员管理窗口
						 
						autoOpen : false,
						title: "<spring:message code='auto_990'/>",
						width : 600,
						modal : true,
						appendTo : "form",
						resizable: false,
						//show: 'fade',
						////hide: 'fade',
						buttons : [
								{
									text : "<spring:message code='3000_26'/>",
									"class" : "btn btn-primary btn-minier",
									click : function() {
										var $grid = $("#gridAuthority-table");
										var ids = $grid.jqGrid('getGridParam', 'selarrrow');
										
										var data = {};
										data["authoids"] = JSON.stringify( ids);
										data["type"] = $("#batchSetDataRange").val();
										data["roleId"]=$("#AuthorityTree").jstree("get_selected").data("id");
										 
										 
										if($("#batchSetSelectDep_depid").val() != ""){
											 
											 var ids = $("#batchSetSelectDep_depid").val().split(",");
											 var names = $("#batchSetSelectDep_dep").val().split(",");
											 debugger;
											 var t = [];
											 
											 for(var i=0; i<ids.length; i++)
												 {
												 t.push({ "id":ids[i], "name":names[i] })
												 }
											 data["depid"] = JSON.stringify( {"data":  JSON.stringify( t)});
												
										}
										 
										
										PostRequestPlugin({
											src: "/mainFrame/authorityWeb/batchUpdateAuthrityRange",
											needshowloading: true,
											data: data,
											callback: function(data){
													
												reloadjqgrid();
											}
										});
										
											
											
										$(this).dialog("close");
									}
								}, {
									text : "<spring:message code='3000_27'/>",
									"class" : "btn btn-primary btn-minier",
									click : function() {
										$(this).dialog("close");
									}
								} ],
						close : function() {
							
						}
					});
			
			
			
			
			Layout = new Vue({
				el: "#pagesWrap",
				data: function() {
					return {
						dVisible:false,
						curItem:'',
						rangeSet:{
							self:true,
							join:false,
							depart:{
								ids:[],
								names:''
							}
						}
					}
				},
				methods: {
					resize() {
						setTimeout(function() {
							$("#gridAuthority-table").setGridWidth( $("#Iteminfo").width());
							resizectrl();
						}, 100)
					},
					enterRangeSet:()=>{	
						//添加权限范围参数
						
						PostRequestPlugin({
								src: "/mainFrame/authorityWeb/updateAuthrityRange",
								needshowloading: true,
								data: {
									"id" : Layout.curItem,
									"roleId":$("#AuthorityTree").jstree("get_selected").data("id"),
									"data" : JSON.stringify(Layout.rangeSet)
								},
								callback: function(data){
									Layout.dVisible=false;
									reloadjqgrid();
								}
							});
						
					},
					choiceDepart:()=>{
						//选择部门
						window.parent.OpenSelecteMulDep((res)=>{
							let ids=[];
							let names=[];
							 
							res.forEach(e=>{
								ids.push(e.id);
								names.push(e.value);
							})
							Layout.rangeSet.depart.ids=ids;
							Layout.rangeSet.depart.names=names.toString();
						},{isMult:1});
					}
				}
			})
			formValidation();
		})
		function openRangeParam(target){
			//查询详情
			PostRequestPlugin({
					src: "/mainFrame/authorityWeb/selAuthorityRangeInfo",
					needshowloading: true,
					data:{
							"id" :$(target).attr("rowid"),
							"roleId":$("#AuthorityTree").jstree("get_selected").data("id"),
							"data" : JSON.stringify(Layout.rangeSet)
					},
					callback: function(data){
						if(data.result){
							OpenMsgDlg(getLanguage("auto_595"));
							return;
						}
						Layout.rangeSet={...Layout.rangeSet,...data};
						Layout.curItem=$(target).attr("rowid");
						Layout.dVisible=true;
					}
				});

		}
		function resizeGirdHeight(){
			$(".ui-jqgrid-bdiv", "#gview_gridAuthority-table").css("height", getClientHeight() - 
					$(".ui-jqgrid-bdiv", "#gview_gridAuthority-table").offset().top -40 - 50);

			$("#AuthorityTree").css("height", $("#Iteminfo").css("height"));
		}
		function formValidation(){
		
			$('#Validation-Authority-Fiiter').validate({
				errorElement: 'div',
				errorClass: 'help-block',
				focusInvalid: false,
				ignore: "" ,
				
				
				highlight: function (e) {
					event.preventDefault();   /* 取消当前操作 */
					$(e).closest('.form-group').removeClass('has-info').addClass('has-error');
				},
				success: function (e) {
					$(e).closest('.form-group').removeClass('has-error');//.addClass('has-info');
					$(e).remove();
				},
				errorPlacement: function (error, element) {
					if(element.is('input[type=checkbox]') || element.is('input[type=radio]')) {
						var controls = element.closest('div[class*="col-"]');
						if(controls.find(':checkbox,:radio').length > 1) controls.append(error);
						else error.insertAfter(element.nextAll('.lbl:eq(0)').eq(0));
					}
					else if(element.is('.select2')) {
						error.insertAfter(element.siblings('[class*="select2-container"]:eq(0)'));
					}
					else if(element.is('.chosen-select')) {
						error.insertAfter(element.siblings('[class*="chosen-container"]:eq(0)'));
					}
					else {
						console.log("suck");
						error.css("font-size",10);
						error.css("color","#FF0000")
						error.insertAfter(element);
					}
				},
			});
		};
		function searchButtonClick(){
			if(nowNodeId==null){
				return OpenMsgDlg(""+getLanguage("auto_635")+"");
			}
			var fliterParam={
				"groupName":$("#fliterGroup").val(),
				"itemName":$("#fliterItem").val(),
				"pageName":$("#fliterPage").val(),
				"nodeId":nowNodeId,
				"userId":$("#fliterUserId").val(),
			};
			$("#gridAuthority-table").jqGrid('setGridParam', {
				url:"/mainFrame/authorityWeb/queryAuthorityByRoleID",
				datatype: 'json',
				postData: fliterParam, //传入节点id
			}).trigger('reloadGrid');
	    };
	</script>

	<script type="text/javascript">//树节点事件函数
		var nowNodeId=$("#AuthorityTree").jstree("get_selected").data("id");
		function select_Node_Event_CallBack(){
			//选择节点刷新右侧权限表格，将对应权限打勾
					nowNodeId=$("#AuthorityTree").jstree("get_selected").data("id");
					console.log(nowNodeId);
			//传入当前角色id返回选择项参数 ,返回选择项的ID数组? 或者 表格序号
					//$("#gridAuthority-table").jqGrid("clearGridData",false);
				$("#gridAuthority-table").jqGrid('setGridParam', {
						url:"/mainFrame/authorityWeb/queryAuthorityByRoleID",
						datatype: 'json',
						postData: {"nodeId":nowNodeId}, //传入节点id
						}).trigger('reloadGrid');
		};
		function ajaxRequest(dType,url,JsonData,callback){

			PostRequestPlugin({
					src: url,
					needshowloading: true,
					data:JsonData,
					dataType: dType,
					callback: function(data){
						if(callback!=null)
							{
								callback(data);
							}
					}
				});
		};
		//增加iframeResizeLoad事件， resize的时候调用
		function iframeResizeLoad() {
			resizeGirdHeight();
			$("#gridAuthority-table").setGridWidth( $("#Iteminfo").width());
		} 
	</script>

	<script type="text/javascript">//树 按钮和弹窗
	function InitTree() {   
	 $("#AuthorityDialog").dialog({
		    closeText:"<spring:message code='3000_40'/>",
	        autoOpen: false,
	        width: 800,
	        modal: true,
	        title:"<spring:message code='auto_990'/>",
	        appendTo: "form",
	        //show: 'fade',
	        ////hide: 'fade',
	        buttons:
	        	  [{
	                  text: "<spring:message code='3000_26'/>",
	                  "class": "btn btn-primary btn-minier",
	                  click: function (data) {
	                	  var Title = $("#AuthorityDialog").dialog("option", "title");//设置或者设置属性，这里获取title，没有参数就是获取
	                	  
		                    if (Title == g_add) {
							                        var selectedNode = ($("#AuthorityTree").jstree("get_selected"));
							                        ShowLoading();
							                        PostRequest("/mainFrame/authorityWeb/addOrEditRoleGroups", function(data)
									                        {
							                        	HidenLoading();
							                        			if(data["result"]!= "success")
							                        				{
							                        				OpenMsgDlg(data["param"]);
							                        					return;
							                        				}
									                        	var selectedNode = ($("#AuthorityTree").jstree("get_selected"));	
									                            var js = {
									                                data: $("#RoleCode").val()+":"+ $("#RoleName").val()
									                            };
									                            var NewNode = $("#AuthorityTree").jstree("create_node", selectedNode, "last", js,createFunction(), true);//加入到最后
									                            $(NewNode).data("id", data["id"]);
									                            $("#AuthorityTree").jstree("open_node", selectedNode);  //展开节点
									                            $("#AuthorityDialog").dialog("close");
									                        }, 
								                        {"parentid": $(selectedNode).data("id"), "name": $("#RoleName").val(), "code": $("#RoleCode").val() } 
								                        );//发送给服务器的数据
		                    						}
		                    						else if (Title == g_edit)
			                    					{
			                      								 var selectedNode = ($("#AuthorityTree").jstree("get_selected"));
			                      								ShowLoading();
			                      								 PostRequest(  "/mainFrame/authorityWeb//addOrEditRoleGroups",function(data)
										                        {
			                      									 HidenLoading();
								                                		if(data["result"]!= "success")
								                        				{
								                                			OpenMsgDlg(data["param"]);
								                        					return;
								                        				}
										                        	 var selectedNode = ($("#AuthorityTree").jstree("get_selected"));
										                             var jsondata = $("#AuthorityTree").jstree("rename_node", selectedNode, $("#RoleCode").val()+":"+ $("#RoleName").val(),updateFunction());
										                             $("#AuthorityDialog").dialog("close");
										                        },
								                        {"id": $(selectedNode).data("id"), "name": $("#RoleName").val(), "code": $("#RoleCode").val() } );
		                  						    }
	                  }
		    	  },
		    	  {
	              text: "<spring:message code='3000_27'/>",
	              "class": "btn btn-primary btn-minier",
	              click: function () {
	            	  $(this).dialog("close");
	              }
		  		}
	    	  ],   
	        close: function () {
	        },
	        loadComplete : function() {
			} 
	    }); 
	function createFunction(){
		 //修改节点后刷新树结构
		$("#AuthorityTree").jstree("refresh");
		 console.log("refresh");
	};
	function updateFunction(){
		//这里写错误提示
		$("#AuthorityTree").jstree("refresh");
	}
	 //########################################### 右键操作
    var menuitems = {};
	 
	 
     
    	if (hasRight("100011") ) {
        menuitems["create"] = {
            "separator_before": false,
            "separator_after": true,
            "label": "<spring:message code='3000_43'/>",
            "icon": "../commonResource/js/jstree/jstreeicon/page_white_add.png",
            "action": function (obj) { 
            	$(".AuthorityDialog_cell").val("");
            	$("#AuthorityDialog").dialog("option","title",g_add);  //设置右键标题为g_add
            	$("#AuthorityDialog").dialog("open");  
            }
        };
    }
    else {
        menuitems["create"] = null;
    }
	var ooo=hasRight("100013") ;
    if (ooo) {
        menuitems["rename"] = {
            "separator_before": false,
            "separator_after": true,
            "label": "<spring:message code='3000_45'/>",
            "icon": "images/jstreeicon/page_white_edit.png",
            "action": function (obj) {  
            	$("#AuthorityDialog").dialog("option","title",g_edit); 
            	 var SelectedNode = $("#AuthorityTree").jstree("get_selected");
            	    var text = $("#AuthorityTree").jstree("get_text", SelectedNode);
            	    var Code = text.substring(0, text.indexOf(":"));
            	    var Name = text.substring(text.indexOf(":") + 1);
            	    $("#RoleCode").val(Code);
            	    $("#RoleName").val(Name);
            $("#AuthorityDialog").dialog("open");  
            }
        };
    }
    else {
        menuitems["rename"] = null;
    }
    if (hasRight("100012") ) {
        menuitems["remove"] = {
            "separator_before": false,
            "separator_after": true,
            "label": "<spring:message code='3000_44'/>",
            "icon": "images/jstreeicon/cut.png",
            "action": function (obj) {   
				OpenConfirmDlg(""+getLanguage("auto_1994")+"", function(res){
            
					var selectedNode = ($("#AuthorityTree").jstree("get_selected"));
					ShowLoading();
					PostRequest("/mainFrame/authorityWeb/delRoleGroup",function(data){
						HidenLoading();
						if(data["result"] == "success"){
							var selectedNode = ($("#AuthorityTree").jstree("get_selected"));
							var jsondata = $("#AuthorityTree").jstree("delete_node", selectedNode);		
						}else{
							OpenMsgDlg(data["param"]);
						}
					},{  "id": $(selectedNode).data("id") } );
					
				});
					
			}
        };
    }
    else {
        menuitems["remove"] = null;
    }
    {
      menuitems["import"] = null;
  }
    if (hasRight("100014")  ) {
				menuitems["RoleManager"] = {
					"separator_before" : false,
					"separator_after" : true,
					"label" : "<spring:message code='3000_5'/>",
					"icon" : "images/jstreeicon/cut.png",
					"action" : function(obj) { //打开成员管理窗口
						$("#MemberManager").dialog("option", "title",
								"<spring:message code='3000_42'/>"); //设置右键标题为g_add
						/* 	 $("#RoleCode").val(""); 设置初始值
						    $("#RoleName").val(""); */
						EmployeeTableInit();
						DepartmentSetParam();
						VisitorCompanyTableInit();
						VisitorCompanySetParam();
						VisitorTableInit();
						PositionInit();
						$("#MemberManager").dialog("open");
					}
				};
			} else {
				menuitems["RoleManager"] = null;
			}
			menuitems["ccp"] = null;
			menuitems["reflashtree"] = {
				"separator_before" : false,
				"separator_after" : true,
				"label" : "<spring:message code='3000_47'/>",
				"icon" : "images/jstreeicon/door.png",
				"action" : function(obj) {
				}
			};
			//########################################### 右键操作 endregion_
			$("#AuthorityTree")
					// call `.jstree` with the options object
					.jstree(
							{
								// the `plugins` array allows you to configure the active plugins on this instance
								// it makes sense to configure a plugin only if overriding the defaults
								"multipel":false,
								"json_data" : {
									"ajax" : {
										"type" : "post",
										"url" : "/mainFrame/authorityWeb/queryRoleGroups",
										"dataType" : "json",
										"data" : {
											"filter" : "all",
											"needcode" : true,
											"token":sGet("token")
										}
									}
								},
								"contextmenu" : {
									select_node : true,
									items : menuitems
								},
								"themes" : {
									"theme": "apple",
								},
								
								"plugins" : [ "themes", "json_data", "ui",
										"contextmenu"  ]
							}).bind("select_node.jstree", select_Node_Event_CallBack)
					.bind("load_node.jstree", function(e, data) {
						console.log('data',data);
						data.inst.open_all(-1);
					}).bind("loaded.jstree",function(e,data){
						var instant=data.inst;
						console.log(data);
						var obj=instant._get_node(e.target.firstChild.firstChild.lastChild);
						instant.select_node(obj);
					});
		}
		$(function() { //匿名函数，页面加载完后调用
			InitTree();
		});
	</script>

	<script type="text/javascript">//成员管理窗口
		$(function() {
			 
			//##########################################成员管理弹窗
			$("#MemberManager").dialog(
					{ //成员管理窗口
						closeText : "<spring:message code='3000_40'/>",
						autoOpen : false,
						height : 720,
						width : getContentWidth() - 30,
						modal : true,
						title:"<spring:message code='auto_990'/>",
						appendTo : "form",
						resizable: false,
						//show: 'fade',
						////hide: 'fade',
						buttons : [
								{
									text : "<spring:message code='3000_26'/>",
									"class" : "btn btn-primary btn-minier",
									click : function() {
										var Title = $("#MemberManager").dialog(
												"option", "title");
										$(this).dialog("close");
									}
								}, {
									text : "<spring:message code='3000_27'/>",
									"class" : "btn btn-primary btn-minier",
									click : function() {
										$(this).dialog("close");
									}
								} ],
						close : function() {
							
						}
					});
		});
	</script>

	<script type="text/javascript">//部门管理窗口
		$(function() { //部门管理窗口
			$("#grid-table").jqGrid({
				url : '/mainFrame/authorityWeb/queryDepartmentByRoleID',
				datatype : 'local',
				mtype : 'post',
				height : 340,
				width : 800,
				postData : {
					"querycolumn" : JSON.stringify([ 'id', "code", 'name','ownerDep' ]),
					"idcolumn" : "id"
				},
				colNames : [ 'ID',"<spring:message code='h_code'/>", "<spring:message code='3000_39'/>","<spring:message code='z_0660'/>" ],
				colModel : [ {
					name : 'id',
					width : 60,
					hidden : true,
					sorttype : "int",
					editable : true
				}, {
					name : 'code',
					width : 100
				} , {
					name : 'name',
					width : 100
				} 
				, {
					name : 'ownerDep',
					width : 100
				} 
				],
				toolbar : [ true, "bottom" ],
				viewrecords : true,
				rowNum : 100,
				rowList : [ 100, 200, 300 ],
				pager : $("#grid-pager"),
				multiselect : true,
				loadComplete : function() {
					var table = this;
					setTimeout(function() {
						updatePagerIcons(table);
					}, 0);
				}
			});
			$("#grid-table").jqGrid(
							'navGrid',
							"#grid-pager",
							{ //navbar options
								edit : false,
								editicon : 'ace-icon fa fa-pencil blue',
								add : true,
								addicon : 'ace-icon fa fa-plus-circle purple',
								search : false,
								searchicon : 'ace-icon fa fa-plus-circle purple',
								editfunc : function() {
									var $jqgried = $("#grid-table");
									var selectid = $jqgried.jqGrid(
											'getGridParam', 'selarrrow');
									if (selectid.length == 0) {
										return;
									}
									var rowData = $jqgried.jqGrid('getRowData',
											selectid[0]);
									/* 			 $("#editEmployeeDlg_code").val(rowData["code"]);
												 $("#editEmployeeDlg_name").val(rowData["name"]);
												 $("#editEmployeeDlg_userName").val(rowData["userName"]);
												 $("#editEmployeeDlg_password").val("********");				
												$("#editEmployeeDlg").dialog("option","title",g_edit);
												$("#editEmployeeDlg").dialog("open"); */
								},
								addfunc : function() {
									var nowNodeId = $("#AuthorityTree").jstree(
											"get_selected").data("id");
									OpenSelecteMulDep(function(data) {
										PostRequestPlugin({
											src: "/mainFrame/authorityWeb/addDepartmentToRole",
											needshowloading: true,
											data: {
												"depId" : JSON.stringify(data),//支持多选
												"nodeId" : nowNodeId
											},
											callback: function (data) {
												if (data["result"] != "success") {
													OpenMsgDlg(data["param"]);
													return;
												}
												$("#grid-table").trigger('reloadGrid');
									          }
										})
										
										/* 				$("#DepartMentCode").val(data["ID"]) ;
										 $("#DepartMentName").val(data["Name"]) ; */
									});
									//$("#DepartMentDialog").dialog("open");
								},
								del : true,
								delfunc : function() {
									var $jqgried = $("#grid-table");
									var selectid = $jqgried.jqGrid(
											'getGridParam', 'selarrrow');
									if (selectid.length == 0) {
										return;
									}
									var param = {
										"nodeId" : nowNodeId,
										"depId" : JSON.stringify(selectid)
									};
									var url = "/mainFrame/authorityWeb/delDepartmentInRoleGroup";
									ajaxRequest("text", url, param, function() {
										/* $("#grid-table")
										.trigger(
												'reloadGrid'); */
										$('#grid-table').jqGrid("clearGridData");
										$("#grid-table").jqGrid('appendPostData', param);
										$("#grid-table").jqGrid('setGridParam', {
											datatype : 'json'
										}).trigger('reloadGrid');
									});
								},
								delicon : 'ace-icon fa fa-trash-o red',
								refresh : true,
								refreshicon : 'ace-icon fa fa-refresh green'
							}
					);
			setJqgridWidthAutoAttr("grid-table", "grid-pager");
			reloadjqgrid();
		});
		function reloadjqgrid() {

			$("#grid-table").jqGrid('setGridParam', {
				datatype : 'json'
			}).trigger('reloadGrid');
		}
		function DepartmentSetParam() {
			var nowNodeId = $("#AuthorityTree").jstree("get_selected").data(
					"id");//	当前所选节点id
			$("#grid-table").jqGrid('setGridParam', {
				url : "/mainFrame/authorityWeb/queryDepartmentByRoleID",
				datatype : 'json',
				'page':1,//初始化起始页到第一页
				postData : {
					"nodeId" : nowNodeId
				}, //传入节点id
			}).trigger('reloadGrid');
		}
		function VisitorCompanySetParam() {
			var nowNodeId = $("#AuthorityTree").jstree("get_selected").data(
					"id");//	当前所选节点id
			$("#gridVisitorCom-table").jqGrid('setGridParam', {
				url : "/mainFrame/authorityWeb/queryVisitorCompanyByRoleID",
				datatype : 'json',
				'page':1,//初始化起始页到第一页
				postData : {
					"nodeId" : nowNodeId
				}, //传入节点id
			}).trigger('reloadGrid');
		}
	</script>

	<script type="text/javascript">//添加成员窗口
		function VisitorCompanyTableInit(){
		 
		$("#gridVisitorCom-table").jqGrid({
			url : '/mainFrame/authorityWeb/queryVisitorCompanyByRoleID',
			datatype : 'local',
			mtype : 'post',
			height : 340,
			width : 800,
			postData : {
				"querycolumn" : JSON.stringify([ 'id', 'name' ]),
				"idcolumn" : "id"
			},
			colNames : [ 'ID', ""+getLanguage("auto_636")+"" ],
			colModel : [ {
				name : 'id',
				width : 60,
				hidden : true,
				sorttype : "int",
				editable : true
			}, {
				name : 'name',
				width : 100
			} ],
			toolbar : [ true, "bottom" ],
			viewrecords : true,
			rowNum : 100,
			rowList : [ 100, 200, 300 ],
			pager : $("#gridVisitorCom-pager"),
			multiselect : true,
			loadComplete : function() {
				var table = this;
				setTimeout(function() {
					updatePagerIcons(table);
				}, 0);
			}
		});
		$("#gridVisitorCom-table").jqGrid(
						'navGrid',
						"#gridVisitorCom-pager",
						{ //navbar options
							edit : false,
							editicon : 'ace-icon fa fa-pencil blue',
							add : true,
							addicon : 'ace-icon fa fa-plus-circle purple',
							search : false,
							searchicon : 'ace-icon fa fa-plus-circle purple',
							addfunc : function() {
								var nowNodeId = $("#AuthorityTree").jstree(
										"get_selected").data("id");
								OpenSelecteMulVisitorCompany(function(data) {
									 PostRequestPlugin({
											src: "/mainFrame/authorityWeb/addVisitorCompanyToRole",
											needshowloading: true,
											data: {
												"depId" : JSON.stringify(data),//支持多选
												"nodeId" : nowNodeId
											},
											callback: function (data) {
												if (data["result"] != "success") {
													OpenMsgDlg(data["param"]);
													return;
												}
												$("#gridVisitorCom-table").trigger('reloadGrid');
									          }
										})  
								});
							},
							del : true,
							delfunc : function() {
								var $jqgried = $("#gridVisitorCom-table");
								var selectid = $jqgried.jqGrid(
										'getGridParam', 'selarrrow');
								if (selectid.length == 0) {
									return;
								}
								var param = {
									"nodeId" : nowNodeId,
									"depId" : JSON.stringify(selectid)
								};
								var url = "/mainFrame/authorityWeb/delVisitorCompanyInRoleGroup";
								ajaxRequest("text", url, param, function() {
								/* 	$("#gridVisitorCom-table")
									.trigger(
											'reloadGrid'); */
									$('#gridVisitorCom-table').jqGrid("clearGridData");
									$("#gridVisitorCom-table").jqGrid('appendPostData', param);
									$("#gridVisitorCom-table").jqGrid('setGridParam', {
										datatype : 'json'
									}).trigger('reloadGrid');	
								});
							},
							delicon : 'ace-icon fa fa-trash-o red',
							refresh : true,
							refreshicon : 'ace-icon fa fa-refresh green'
						}
				);
		setJqgridWidthAutoAttr("gridVisitorCom-table", "gridVisitorCom-pager");
	}
		function VisitorTableInit() {
		$("#gridVisitor-table").jqGrid(
				{ //添加成员窗口
					url : "/mainFrame/authorityWeb/queryVisitorByRoleID",
					datatype : 'local',
					mtype : 'post',
					height : 340,
					width : 800,
					postData : {
						"querycolumn" : JSON.stringify([ 'id', 'name',
								'code', 'company', 'companyid' ]),
						"idcolumn" : "id"
					},
					colNames : [ 'ID', "<spring:message code='3000_35'/>",
						 "<spring:message code='3000_11'/>",
						 ""+getLanguage("auto_637")+"",
						 "companyid" ],
					colModel : [
					{
						name : 'id',
						width : 60,
						hidden : true,
						sorttype : "int",
						editable : true
					}, {
						name : 'name',
						width : 100
					}, {
						name : 'code',
						width : 50
					}, {
						name : 'company',
						width : 50
					}, {
						name : 'companyid',
						hidden : true,
						width : 50
					}],
					toolbar : [ true, "bottom" ],
					viewrecords : true,
					rowNum : 100,
					rowList : [ 100, 200, 300 ],
					pager : $("#gridVisitor-pager"),
					multiselect : true,
					loadComplete : function() {
						var table = this;
						setTimeout(function() {
							updatePagerIcons(table);
						}, 0);
					}
				});
		
		$("#gridVisitor-table")
				.jqGrid(
						'navGrid',
						"#gridVisitor-pager",
						{ //navbar options
							edit : false,
							editicon : 'ace-icon fa fa-pencil blue',
							add : true,
							addicon : 'ace-icon fa fa-plus-circle purple',
							search : false,
							searchicon : 'ace-icon fa fa-plus-circle purple',
							addfunc : function() {
								addVisitor();
							},
							del : true,
							delfunc : function() {
								var $jqgried = $("#gridVisitor-table");
								var selectid = $jqgried.jqGrid(
										'getGridParam', 'selarrrow');
								if (selectid.length == 0) {
									return;
								}
								var param = {
									"nodeId" : nowNodeId,
									"emId" :  JSON.stringify(selectid)
								};
								var url = "/mainFrame/authorityWeb/delVisitorInRoleGroup";
								ajaxRequest("text", url, param, function() {
								/* 	$("#gridVisitor-table").trigger(
											'reloadGrid'); */
									$('#gridVisitor-table').jqGrid("clearGridData");
									$("#gridVisitor-table").jqGrid('appendPostData', param);
									$("#gridVisitor-table").jqGrid('setGridParam', {
										datatype : 'json'
									}).trigger('reloadGrid');	
								});
							},
							delicon : 'ace-icon fa fa-trash-o red',
							refresh : true,
							refreshicon : 'ace-icon fa fa-refresh green'
						}
				);
		setJqgridWidthAutoAttr("gridVisitor-table", "gridVisitor-pager");
		 resizeGirdHeight( );
		 
		 $("#gridVisitor-table").jqGrid('setGridParam', {
				url : "/mainFrame/authorityWeb/queryVisitorByRoleID",
				datatype : 'json',
				'page':1,//初始化起始页到第一页
				postData : {
					"nodeId" : nowNodeId,
				}, //传入节点id
			}).trigger('reloadGrid');
	};
		function EmployeeTableInit() {
			$("#gridEmployee-table").jqGrid(
					{ //添加成员窗口
						url : "/mainFrame/authorityWeb/queryEmployeeByRoleID",
						datatype : 'local',
						mtype : 'post',
						height : 340,
						width : 800,
						postData : {
							"querycolumn" : JSON.stringify([ 'id', 'name',
									'code', 'dep', 'depid', 'postion' ]),
							"idcolumn" : "id"
						},
						colNames : [ 'ID', "<spring:message code='3000_35'/>",
							 "<spring:message code='3000_11'/>",
							 "<spring:message code='3000_36'/>",
							 "<spring:message code='3000_35'/>",
							 "<spring:message code='3000_38'/>" ],
						colModel : [
						{
							name : 'id',
							width : 60,
							hidden : true,
							sorttype : "int",
							editable : true
						}, {
							name : 'name',
							width : 100
						}, {
							name : 'code',
							width : 50
						}, {
							name : 'dep',
							width : 50
						}, {
							name : 'depid',
							hidden : true,
							width : 50
						}, {
							name : 'postion',
							width : 50
						} ],
						toolbar : [ true, "bottom" ],
						viewrecords : true,
						rowNum :100,
						rowList : [ 100, 200, 300 ],
						pager : $("#gridEmployee-pager"),
						multiselect : true,
						loadComplete : function() {
							var table = this;
							setTimeout(function() {
								updatePagerIcons(table);
							}, 0);
						}
					});
			$("#gridEmployee-table").jqGrid('setGridParam', {
				url : "/mainFrame/authorityWeb/queryEmployeeByRoleID",
				datatype : 'json',
				'page':1,//初始化起始页到第一页
				postData : {
					"nodeId" : nowNodeId
				}, //传入节点id
			}).trigger('reloadGrid');
			$("#gridEmployee-table")
					.jqGrid(
							'navGrid',
							"#gridEmployee-pager",
							{ //navbar options
								edit : false,
								editicon : 'ace-icon fa fa-pencil blue',
								add : true,
								addicon : 'ace-icon fa fa-plus-circle purple',
								search : false,
								searchicon : 'ace-icon fa fa-plus-circle purple',
								editfunc : function() {
									var $jqgried = $("#gridEmployee-table");
									var selectid = $jqgried.jqGrid(
											'getGridParam', 'selarrrow');
									if (selectid.length == 0) {
										return;
									}
									var rowData = $jqgried.jqGrid('getRowData',
											selectid[0]);
								},
								addfunc : function() {
									addEmployee();
								},
								del : true,
								delfunc : function() {
									var $jqgried = $("#gridEmployee-table");
									var selectid = $jqgried.jqGrid(
											'getGridParam', 'selarrrow');
									if (selectid.length == 0) {
										return;
									}
									var param = {
										"nodeId" : nowNodeId,
										"emId" :  JSON.stringify(selectid)
									};
									var url = "/mainFrame/authorityWeb/delEmployeeInRoleGroup";
									ajaxRequest("text", url, param, function() {
										
										$('#gridEmployee-table').jqGrid("clearGridData");
										$("#gridEmployee-table").jqGrid('appendPostData', param);
										$("#gridEmployee-table").jqGrid('setGridParam', {
											datatype : 'json'
										}).trigger('reloadGrid');
									});
								},
								delicon : 'ace-icon fa fa-trash-o red',
								refresh : true,
								refreshicon : 'ace-icon fa fa-refresh green'
							}
					);
			setJqgridWidthAutoAttr("gridEmployee-table", "gridEmployee-pager");
			 resizeGirdHeight( );
			// reloadjqgrid();
		};		
		function PositionInit() {
			
			$("#gridPosition-table").jqGrid(
					{ //添加成员窗口
						url : "/mainFrame/authorityWeb/queryQuartersByRoleID",
						datatype : 'local',
						mtype : 'post',
						height : 340,
						width : 800,
						postData: { "querycolumn": JSON.stringify(['quarterscode', 'quartersname', 'Des', 'rzyqDesc', 'gzyq', 'id', 'position', 'positionid', 'positiontype', 'positiontypeid']), "idcolumn": "id" },
		                colNames: [''+getLanguage('auto_638')+'', ''+getLanguage('4000_42')+'', ''+getLanguage('auto_639')+'', ''+getLanguage('auto_640')+'', ''+getLanguage('auto_641')+'', 'id', ''+getLanguage('auto_642')+'', ''+getLanguage('auto_643')+'', ''+getLanguage('auto_644')+'', ''+getLanguage('auto_645')+''],
		                colModel: [
		                 { name: 'quarterscode', index: 'quarterscode', align: 'left', sorttype: "text", sortable: false },
		                 { name: 'quartersname', index: 'quartersname', align: 'left',  sorttype: "text", sortable: false},
		                 { name: 'Des', index: 'Des', sorttype: "text", sortable: false, editable: true, align: 'left' },
		                 { name: 'rzyqDesc', align: 'left' },
		                 { name: 'gzyq', align: 'left' },
		                                { name: 'id', hidden: true, hidedlg: true },
		                                 { name: 'position', align: 'left' },
		                         { name: 'positionid', align: 'left', hidden: true, hidedlg: true },
		                         { name: 'positiontype', align: 'left', hidden: true, },
		                         { name: 'positiontypeid', align: 'left', hidden: true, hidedlg: true },
		                    ],
						toolbar : [ true, "bottom" ],
						viewrecords : true,
						rowNum : 100,
						rowList : [ 100, 200, 300 ],
						pager : $("#gridPosition-pager"),
						multiselect : true,
						loadComplete : function() {
							var table = this;
							setTimeout(function() {
								updatePagerIcons(table);
							}, 0);
						}
					});
			
			$("#gridPosition-table")
					.jqGrid(
							'navGrid',
							"#gridPosition-pager",
							{ //navbar options
								edit : false,
								editicon : 'ace-icon fa fa-pencil blue',
								add : true,
								addicon : 'ace-icon fa fa-plus-circle purple',
								search : false,
								searchicon : 'ace-icon fa fa-plus-circle purple',
								addfunc : function() {
									addQuarters();
								},
								del : true,
								delfunc : function() {
									var $jqgried = $("#gridPosition-table");
									var selectid = $jqgried.jqGrid(
											'getGridParam', 'selarrrow');
									if (selectid.length == 0) {
										return;
									}
									var param = {
										"nodeId" : nowNodeId,
										"qId" :  JSON.stringify(selectid)
									};
									var url = "/mainFrame/authorityWeb/delQuartersInRoleGroup";
									ajaxRequest("text", url, param, function() {
									/* 	$("#gridVisitor-table").trigger(
												'reloadGrid'); */
										$('#gridPosition-table').jqGrid("clearGridData");
										$("#gridPosition-table").jqGrid('appendPostData', param);
										$("#gridPosition-table").jqGrid('setGridParam', {
											datatype : 'json'
										}).trigger('reloadGrid');	
									});
								},
								delicon : 'ace-icon fa fa-trash-o red',
								refresh : true,
								refreshicon : 'ace-icon fa fa-refresh green'
							}
					);
			setJqgridWidthAutoAttr("gridPosition-table", "gridPosition-pager");
			 resizeGirdHeight( );
			 
			 $("#gridPosition-table").jqGrid('setGridParam', {
					url : "/mainFrame/authorityWeb/queryQuartersByRoleID",
					datatype : 'json',
					'page':1,//初始化起始页到第一页
					postData : {
						"nodeId" : nowNodeId,
					}, //传入节点id
				}).trigger('reloadGrid');
		};
		function addEmployee() {
			OpenselecteEmployee(function(data) { //打开成员选择窗口
				var param = {
					"data" : JSON.stringify(data),
					"nodeId" : nowNodeId
				};
				var obj = JSON.stringify(param);

				PostRequestPlugin({
						src: "/mainFrame/authorityWeb/addEmployeeToRole",

						needshowloading: true,
						data: param,
						callback: function(data){

							if (data["result"] != "success") {
								OpenMsgDlg(data["param"]);
								return;
							}
							$("#gridEmployee-table").trigger('reloadGrid');
						}
					})  
			});
		}
		function addVisitor() {
			OpenselecteVisitor(function(data) { //打开访客选择窗口
				var param = {
					"data" : JSON.stringify(data),
					"nodeId" : nowNodeId
				};
				var obj = JSON.stringify(param);

				 PostRequestPlugin({
						src: "/mainFrame/authorityWeb/addVisitorToRole",
						needshowloading: true,
						data: param,
						callback: function(data){

							if (data["result"] != "success") {
								OpenMsgDlg(data["param"]);
								return;
							}
							$("#gridVisitor-table").trigger('reloadGrid');
						}
					})  
			});
		}
		function addQuarters() {
				 
			
			 OpenselecteQuarters(function(datas) { //打开访客选择窗口
				 if(datas.length == 0)
					 {
					 return;
					 }
				var param = {
					"data" : JSON.stringify(datas),
					"nodeId" : nowNodeId
				};
				var obj = JSON.stringify(param);

				 PostRequestPlugin({
						src: "/mainFrame/authorityWeb/addQuartersToRole",
						needshowloading: true,
						data: param,
						callback: function(data){

							if (data["result"] != "success") {
								OpenMsgDlg(data["param"]);
								return;
							}
							$("#gridPosition-table").trigger('reloadGrid');
						}
					})  
			}, {"isMult":"1"});
		
		 
		}
	</script>

	<script type="text/javascript">//初始化右侧表格
		$(function() {
			$('#fliterUser').click(function() {
				
				window.top.OpenselecteEmployee(function(data) {
					if(data){
						$('#fliterUser').val(data.name)
						$('#fliterUserId').val(data.id)
					}
				},null,false);
								
			})

			$("#batchSet").click(function(){
				
				 var $grid = $("#gridAuthority-table");
					
				 var ids = $grid.jqGrid('getGridParam', 'selarrrow');
				 
				 if(ids.length == 0)
					 {
					 OpenMsgDlg(getLanguage("z_0661") );
					 return;
					 }
				 
				 $("#batchSetDataRange").val("0");
				 
				 $("#batchSetSelectDep_dep").val("");
				 $("#batchSetSelectDep_depid").val("");
				 $("#batchSetDlg").dialog("open");
				 
			})
			gridInit("/mainFrame/authorityWeb/queryAuthoritys", "id");
		});

 		var selectedRowPosition=null;//记录滚动条的位置
		var groupStates = {};// 保存组的展开状态
		function reloadjqgrid() {
			 

 			var scrollDiv= $("#gridAuthority-table").closest(".ui-jqgrid-bdiv")[0];
			if(scrollDiv){
				selectedRowPosition = scrollDiv.scrollTop;
			}

			$("#gridAuthority-table").jqGrid('setGridParam', {
				datatype : 'json'
			}).trigger('reloadGrid');

		 
			 

		};
		//var ids=$("#gridAuthority-table").jqGrid('getGridParam','selrow');
		//表格初始化
		function gridInit(urlString, idString) {
			
			$("#clear").click(function(){
				$(".filter_cell").val("");	
			});

			$("#gridAuthority-table").jqGrid( {  
				url : urlString,
				datatype : 'local',//服务器返回的数据类型
				mtype : 'post', //ajax提交方式
				height:"auto",
				shrinkToFit: true,
				autowidth: false,
				forceFit: true,
				width:$("#Iteminfo").width(),
				postData : {
					"querycolumn" : JSON.stringify([ 
							'id',
							'authoritySet', 
							'AuthorityItem',
							"PageName", 'parameter',
							"GroupName",
							"AuthorityID", 
							'DataAuthorityRange',
							'DataAuthority',
							'DataAuthorityParam',
							"AuthorityRange",
							"HasRight",
							"AuthoritySource",
							'remark']),
					"idcolumn" : "id"
				}, //此数组内容直接赋值到url
				colNames : [ 'ID',
						"<spring:message code='3000_30'/>","<spring:message code='3000_28'/>",
						""+getLanguage("auto_625")+"",
						"<spring:message code='3000_29'/>",									
						"<spring:message code='3000_31'/>",
						"<spring:message code='3000_32'/>",
						"<spring:message code='z_0662'/>",
						"<spring:message code='z_0662'/>",
						"<spring:message code='z_0663'/>",
						"<spring:message code='z_0655'/>", 
						"<spring:message code='z_0664'/>",
						"<spring:message code='z_0665'/>",
						"<spring:message code='h_nodes'/>"
							],
				colModel : [
						{
							name : 'id',
							index : "id",
							hidden : true,
							sorttype : "int",
							editable : true
						}, //id项隐藏
						{
							name : 'authoritySet',
							hidden:true,
							search : false,
							editable : true,
							edittype : "checkbox",
							formatter : checkFormat 
						}, 
						{
							name : 'AuthorityItem' ,width:80
						},
						{
							name : 'PageName',width:80
						},		
						{
							name : 'parameter',hidden:true,
							search : false,
							formatter : function(cellvalue,options, rowObject) {
								if(IsNull(cellvalue)){
										return "";
								}
								var pSet = "<spring:message code='3000_33'/>";
								var detail = "<button class='btn btn-primary' style='height:auto' type='button' onclick='btn_ParamSet(\""
										+ options.rowId
										+ '","'
										+ cellvalue														
										+ "\")'   >" + pSet +"</button>";
								return detail;
							} 
						},
						{
							name : 'GroupName',
						}, {
							name : 'AuthorityID',
							hidden : true,
						},{
									name: 'DataAuthorityRange', width: 100, align: 'center', editable: true,
									edittype: 'custom',   title: true,
									formatter: function (cellvalue, options, rowObject) {


										//兼容老版本，硬编码过滤
										if(options.rowId == "2001_OTSmgr_2"||
											options.rowId == "2001_OTSmgr_6"||
											options.rowId == "2001_OTSmgr_7"||
											options.rowId == "2001_OTSmgr_8"  
										//   options.rowId == "2001_OTSmgr_4" ||
										//   options.rowId == "2001_OTSmgr_15" ||
										//   options.rowId == "2001_OTSmgr_16" ||
										//   options.rowId == "2001_OTSmgr_17"										  
												
											)
											{
											return "";
											}

										if (cellvalue != null && typeof (cellvalue) != 'undefined' &&
												cellvalue.length > 0) {
											
																									
											var ret = "";
											$.each(cellvalue, function(i,v){
												
												if(v["value"] == rowObject[8])
													{
													ret += "<option selected value=\'" + v["value"] + "\' >" + v["name"] +"</option>";
													}
												else
													{
													ret += "<option value=\'" + v["value"] + "\' >" + v["name"] +"</option>";
													}
											
											});
											
											return "<select  style='height:28px;width:100%;padding:0' id="+ options.rowId +"DataAuthorityRange  onchange=changeDataAuthorityRange(\'"+options.rowId+"\')>"+ret +"</select>" ;
										}

										return "";


									}
								},
						{
							name : 'DataAuthority',hidden:true
							
						},{
							name : 'DataAuthorityParam',
							
							formatter : function(cellvalue,options, rowObject) {
								
									
									var disableStyle="display:none";
									var paramUrl = "";
									if(rowObject[8] >= 4) //自定义范围
										{ 
											disableStyle = ""; 
										}
										
									$.each( rowObject[7],function(i,v){
										
										if(v["value"] >= 4)
											{
											paramUrl = v["url"];
											}
									});
									
									if(IsNull(paramUrl)){
										return "";
								}
								
								var pSet = "<spring:message code='3000_33'/>";
								var detail = "<button  id="+ options.rowId 
								+"DataAuthorityParam class='btn btn-primary' style='height:auto;"
								+disableStyle+"' type='button' onclick='btn_ParamSet(\""
										+ options.rowId
										+ '","'
										+ paramUrl														
										+ "\")'   >" + pSet +"</button>";
										
										// console.log(detail);
								return detail;
									
									
							} 
						
								
						}, {
							name : 'AuthorityRange',hidden:true,
							formatter : function(cellvalue,options, rowObject) {
								
								const enderContent = "onclick=openRangeParam(this)";
								let content=getLanguage("x_0004");
								if(cellvalue.ranged){
									if(cellvalue.self){
										content=getLanguage("z_0656");
									}else if(cellvalue.depart){
										content=cellvalue.depart.names;
									}
								}else{
									return '';
								}
								const detail = "<a  rowid= '" + options.rowId +"' "+ enderContent + " >"
													+content
												+"</a>"
								return detail;
							} 
						},{
							name:"HasRight",
							formatter:'select',
							editoptions:{value:"1:"+getLanguage("auto_676")+";0:"+getLanguage("auto_677")+""}	
 						},{
							name:"AuthoritySource",
						},
						{
							name : 'remark'
						}
						
					],
				beforeSelectRow : function(rowid, e) {
					return;
						
				},
				onSelectAll: function (aRowids, status) {

					OpenConfirmDlg(getLanguage("z_0666"), function(param){
						if(param != 'cancle') {
							if(status) {
								btn_Add(aRowids,true);
							} else {
								btn_Delete(aRowids);
							}
						} else {
							reloadjqgrid();
						}
						
					}, {"needCancleBack":true})
				},
				onSelectRow: function (id, status) {
					OpenConfirmDlg(getLanguage("z_0666"), function(param){
						if(param != 'cancle') {
							if(status) {
								btn_Add([id],true);
							} else {
								btn_Delete([id]);
							}
						} else {
							reloadjqgrid();
						}
					}, {"needCancleBack":true})
				},     							        
				toolbar : [ true, "bottom" ],
				viewrecords : true,
				rowNum :500,
				rowList : [ 300, 500, 1000 ],
				pager : $("#gridAuthority-pager"),
				multiselect : true,
				sortname: "PageName",
				sortorder: "asc",
				loadComplete : function(data) {
					setTimeout(function() {
						$("#gridAuthority-table").setGridWidth( $("#Iteminfo").width());
					}, 10)
					var table = this;
					setTimeout(function() {
						updatePagerIcons(table);
					}, 0);
					
					var $jqgrid =$("#gridAuthority-table");
					var ids = $jqgrid.jqGrid('getDataIDs');
						
					$jqgrid.jqGrid('resetSelection');
					var selectCount = 0;
					$.each(ids, function(i,id){
						
						var rowdata = $jqgrid.jqGrid('getRowData', id);
						if($(rowdata["authoritySet"]).is(":checked")) {
							$jqgrid.jqGrid('setSelection', id, false);
							selectCount++;
						}
					});

					if(ids.length == selectCount) {
						$("#cb_gridAuthority-table").prop("checked",true);
					}
						
					bindChange();
					

					// 遍历每一行数据
					for (var i = 0; i < data.length; i++) {
						var rowData = data[i];
						
						// 获取当前行所属组的标识符（例如，组名）
						var groupId = GetGroupId(rowData);
						
						// 检查该组的展开状态是否已经保存
						if (groupStates.hasOwnProperty(groupId)) {
							// 从保存的状态中获取该组的展开状态
							var isExpanded = groupStates[groupId];
							
							// 根据展开状态设置该组的显示/隐藏
							if (isExpanded) {
								$(this).jqGrid('groupingToggle', groupId);
							}
						}
					}

				},
				// 在行数据发生变化时，更新组的展开状态
				afterSaveCell: function (rowid, cellname, value, iRow, iCol) {
					// 获取当前行的数据
					var rowData = $(this).jqGrid('getRowData', rowid);
					
					// 获取当前行所属组的标识符（例如，组名）
					var groupId = GetGroupId(rowData);
					
					// 获取当前组的展开状态
					var isExpanded = $(this).jqGrid('getGroupState', groupId);
					
					// 保存该组的展开状态
					groupStates[groupId] = isExpanded;
				},
				gridComplete : function() {
					
					var grid = jQuery('#gridAuthority-table');
					var groupHeaders=grid.find(".groupHeader");//找到所有的表头
					if(groupHeaders.length == 0){
						return;
					}
					
						
					if(selectedRowPosition && $('#gridAuthority-table').closest('.ui-jqgrid-bdiv')[0]){
						$('#gridAuthority-table').closest('.ui-jqgrid-bdiv')[0].scrollTop=selectedRowPosition;	
					}


					groupHeaders.each(function(index, value){
					
						var isAllSelect=true;
						var checkboxes = $(value).closest('tr').nextUntil('tr.gridAuthority-tableghead_0').find('.hbox[type="checkbox"]');
						checkboxes.each(function(index, value){
								if (!value.checked){//未选中该项
									isAllSelect=false;
									return false;//结束循环
								}  		             
						
							});
						if(isAllSelect){//全选,勾选表头
							$(value).prop("checked",true);
						}else{//取消勾选
							$(value).prop("checked",false);
						}
					});														
				},
				grouping : true,
				groupingView : {
					groupField : [ "GroupName" ],
					groupCollapse: true,//默认折叠所有项
					groupText:['<input type="checkbox" class="groupHeader"/><b> {0} </b>'],
					groupColumnShow : [ false ]  //是否显示用来分组的列
				},
	
			});
			resizeGirdHeight();
		};

		var checkFormat = function(cellvalue, options, rowObject) {
			if (cellvalue == true) {
				return "<input type='checkbox' checked='" + true
						+ "' class='hbox' onChange='btn_Delete(\"" + options.rowId + '","'
						+ cellvalue + "\")'/>"; //cellvalue为初始化的值
			} else {
				return "<input type='checkbox' class='hbox' onChange='btn_Add(\""
						+ options.rowId + '","' + cellvalue + "\")'/>";
			}//cellvalue为初始化的值
		}


		function btn_ParamSet(a_ItemId, paramUrl) {
			event.stopPropagation();//阻止事件冒泡，防止行被选中
			//打开一个参数设置窗口
			$.get(paramUrl, function(ret) { //"/mainFrame/authorityWeb/addAuthorityParam.jsp"
				 

				$("#subPage").html(ret);//div用毁掉数据ret覆盖
				 PostRequestPlugin({
						src:"/mainFrame/authorityWeb/queryParamData",
						needshowloading: true,
						data: {"itemId":a_ItemId,"roleId":nowNodeId},
						callback: function(data){
							if(data["result"] == "Failed")
		            		{
		            			OpenMsgDlg(data["param"]);
		            		}else{ 
			            		OpenSetParamDialog(a_ItemId);
			            		DialogInit(data);//调用子参数页面重写的弹窗函数，自定义弹出框
		            		}
						}
					});
				
			});
			//打开一个窗口
			//点击确认
			//调用subPage中的函数取得json存入数据库
			 
		};
		function btn_AuthRangeSet(a_ItemId, paramUrl){

		};
		//添加权限，传入权限项id
		function btn_Add(a_ItemId, isSelected) {

			PostRequestPlugin({
					src: "/mainFrame/authorityWeb/addAuthority",
					needshowloading: true,
					data: {
						"id" : JSON.stringify( a_ItemId),
						"roleId" : nowNodeId
					},
					callback: function(data){

					}
				})  
			$("#gridAuthority-table").jqGrid("setCell", a_ItemId, "authoritySet", true);

		};
		//删除权限
		function btn_Delete(a_ItemId, isSelected) {
			var delUrl = "/mainFrame/authorityWeb/deleteAuthority";
			var param = {
				"id" : JSON.stringify( a_ItemId),
				"roleId" : nowNodeId
			};
			PostRequestPlugin({
					src: delUrl,
					needshowloading: true,
					data: param,
					callback: function(data){
						// 修改后再触发reload会刷新表格，导致全部收起
						// reloadjqgrid();
					}
				}); 
			$("#gridAuthority-table").jqGrid("setCell", a_ItemId,
					"authoritySet", false);
		};
		
		function bindChange() {
			$("#gridAuthority-table").off("change", "input[type=checkbox]");
					
			$("#gridAuthority-table").on("change", "input[type=checkbox]", function (e) {   
				
			    var currentCB = $(this);
			    var grid = jQuery('#gridAuthority-table');
			    var isChecked = this.checked;
			    if (currentCB.is(".groupHeader")) { //if group header is checked, to check all child checkboxes       
			    	 var checkboxes = currentCB.closest('tr').nextUntil('tr.gridAuthority-tableghead_0').find('.cbox[type="checkbox"]');
			    	if(isChecked){ // 全选
			        	var ids = [];
			        
			        	checkboxes.each(function(){
			            	if (!this.checked  )      
			            		var id=$(this).closest('tr').attr('id');
			            		ids.push(id);
			           			grid.jqGrid('setSelection', id, false);
			             
			        		});
			        
			        	btn_Add(ids,true);
			        
		    		}else{  // 全不选
			    		var ids = [];
				        
			        	checkboxes.each(function(){
			            	if (this.checked  )      
			            		var id=$(this).closest('tr').attr('id');
			            		ids.push(id);
			           			grid.jqGrid('setSelection', id, false);
			             
			        		});
			        
			        	btn_Delete(ids );
				    }
			        
			    } 
			});  
		}
		
	</script>

	<script type="text/javascript">//参数设置窗口初始化
 
		function OpenSetParamDialog(itemId) {
			$("#setParamDialog").dialog({
				autoOpen : false,
				width : getClientWidth() - 500,
				 title:'<spring:message code="auto_990"/>',
				modal : true,
				appendTo : "form",
				draggable : true,
				resizeable : true,
				buttons : 
					[
		                {
		                    text: '<spring:message code="3000_26"/>',
		                    "class": "btn btn-primary btn-minier",
		                    click: function () {
		                    	var JSONData = getParamData();
								JSONData.id = itemId;
								JSONData.roleId = nowNodeId;
								//保存参数到authority中
								PostRequestPlugin({
										src: "/mainFrame/authorityWeb/saveAuthorityParam",
										needshowloading: true,
										data: JSONData,
										callback: function(data){

										}
									});
								$("#setParamDialog").dialog("close");
		                    }
		                },
						{
		                    text: '<spring:message code="3000_27"/>',
		                    "class": "btn btn-default btn-minier",
		                    click: function () {
		                        $(this).dialog("close");
		                    }
		                }
		            ],
				close : function() {
				}
			});
			$("#setParamDialog").dialog("open");
		}
	
		function changeDataAuthorityRange(rowId){

			OpenConfirmDlg(getLanguage("z_0666"), function(param){
				
				if(param != 'cancle'){
					var $grid = $("#gridAuthority-table");
						
						var ids = $grid.jqGrid('getGridParam', 'selarrrow');
						
						var isSelect = false;
						$.each(ids, function(i,id){
							if(id == rowId){
								isSelect=true;
								return false;
							}
						});

						if(!isSelect){
							
							setSelectIndexByValue(rowId+"DataAuthorityRange", "0");
							OpenMsgDlg(getLanguage("auto_595"));
							return;
						}

						var selectValue =  getSelectValue(rowId+"DataAuthorityRange");
						
						$grid.setCell(rowId, 'DataAuthority',selectValue);
						
						PostRequestPlugin({
							src: "/mainFrame/authorityWeb/saveAuthorityParam",
							needshowloading: true,
							data: {
								"roleId":nowNodeId,
								"id":rowId,
								"oper":"setDataAuthorityRange", "value":selectValue, "data":"[]"},
							callback: function(data){

							}
						});
						
						if(selectValue >=4){
							$("#"+rowId+"DataAuthorityParam").show();
						}else{
							$("#"+rowId+"DataAuthorityParam").hide();
						}

				}else{
					reloadjqgrid();
				}

				
			}, {"needCancleBack":true})
			
		}
		
	
 
	</script>
</form>
</body>
</html>
