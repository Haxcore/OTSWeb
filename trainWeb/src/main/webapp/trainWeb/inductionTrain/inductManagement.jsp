<%@ page language="java" contentType="text/html; charset=utf-8"
	pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="utf-8">
<title></title>
<link rel="stylesheet" href="/mainFrame/commonResource/css/inputFile.css">
<style>
    html, body, form, #pagesWrap{
    	height: 100%
    }
    #pagesWrap{
    	background-color: #ecf0f5;
    }
    .ptype-wrap{
    	flex-direction: column;
    	height: 95%;
    }
    .ptype-wrap .treeWrap::-webkit-scrollbar{
    	width: 6px;
    	height: 6px;
    }
    .fd-wrap-filter-type{
   	    height: 100%;
	    width: 100%;
    	overflow: hidden;
    	padding-left: 15px;
    }
    .fd-wrap-filter-type .title{
    	display: block;
	    width: 100%;
	    padding: 0;
	    margin-bottom: 20px;
	    font-size: 21px;
	    line-height: inherit;
	    color: #333333;
	    border: 0;
	    border-bottom: 1px solid #e5e5e5;
	    padding-top: 15px;
    }
	.form-group > div[class*="col-"] {
		margin-bottom: 10px;
	}
	.form-group > div[class*="col-"] {
		margin-bottom: 10px;
	}
	.el-form-item{
		margin-bottom: 15px !important;
	}
	.el-form-item__label{
		width: 100px;
	}
	.el-form-item__content{
		margin-left: 100px;
	}
	.el-input{
		width: 45% !important;
	}
	.el-form-item__error {
    	padding-top: 1px;

	}
	.inductDlg .el-input__suffix{
		right: -40px;
	}
</style>
</head>
<body>
	<form>
	<%@ include file="../../commonResource/jsp/head.jsp"%>
	<script type="text/javascript" src="/mainFrame/commonResource/js/vueComponent/FilterFormGroup.js" ></script>
	<script type="text/javascript" src="./dialogUtil.js" ></script>
	<div id="pagesWrap">
		<two-layout v-on:resize-func = "resize">
			<template  v-slot:left>
	      		<div class="fd-wrap fd-wrap-filter-type">
	   				<div class="diF ptype-wrap">
	   					 <div class="title"><spring:message code='auto_1667'/></div>
		                 <div style="width: 100%; height: 99%; overflow: auto; flex:1;" class="treeWrap">
		                    <div id="PositionTree" style="margin-top: 10px; margin-left: 10px;">
		                    </div>
		                 </div>
	   				</div> 
	    		</div>
	   		</template>
	       	<template  v-slot:right> 
	       		<div id="filter" class="row-fluid container-fluid  form-horizontal">
					<filter-form-gronp :config="configData" @search="filterSearch"></filter-form-gronp>
				</div>
				<table id="inductSystem-table"></table>
				<div id="induct-pager"></div>
	   		</template>
	   	</two-layout>
		<template>
			<div title="<spring:message code='x_0478'/>" class="inductDlg" id="inductDlg" width="40%">
					<el-form :model="inductSet" :rules="rules" ref="inductSet">
						<el-form-item label='<spring:message code="4000_16"/>' prop="name" >
							<el-input v-model="inductSet.name"></el-input>
						</el-form-item>
						<el-form-item label="<spring:message code='auto_2349'/>">
							<el-select v-model="inductSet.type" @change="trainTypeChanged">
								<!--  <el-option label="<spring:message code='c_0007'/>" value="exam"></el-option> -->
								<el-option label="<spring:message code='c_0005'/>" value="course"></el-option>
							</el-input>
						</el-form-item>
						<el-form-item label="<spring:message code='2001_10'/>" prop="currentDepart.name">
							<el-input readonly @click.native="choiceDepart" v-model="inductSet.currentDepart.name"></el-input>
						</el-form-item>
						<el-form-item label="<spring:message code='3000_38'/>">
							<el-input readonly @click.native="choiceWork" v-model="inductSet.currentWork.name">
								<el-button @click.native="clearWork" style="padding-right:5px" slot="suffix" type="text" ><spring:message code='0000_clear'/></el-button>
							</el-input>
						</el-form-item>
						<el-form-item label="<spring:message code='z_0657'/>">
							<el-switch id="checkbox" v-model="inductSet.isExtend">
						</el-form-item>
						<!-- <el-form-item label='转岗后无效'>
							<el-switch v-model="inductSet.expired">
						</el-form-item> -->
						<el-form-item label="<spring:message code='x_0479'/>">
							<el-switch v-model="inductSet.copyOrCreat"  @change="copyChange">
						</el-form-item>
						<el-form-item v-if="!inductSet.copyOrCreat" label="<spring:message code='auto_622'/>" prop="content.name">
							<el-input v-model="inductSet.content.name" placeholder="<spring:message code='x_0480'/>" ></el-input>
							<el-input readonly v-model="inductSet.content.type" @click.native="choiceContentType" placeholder="<spring:message code='z_0431'/>" ></el-input>
						</el-form-item>
						<el-form-item v-if="inductSet.copyOrCreat" label="<spring:message code='auto_699'/>" prop="content.name">
							<el-input readonly @click.native="copyContent" placeholder="<spring:message code='x_0481'/>"  v-model="inductSet.content.name"></el-input>
						</el-form-item>
						<el-form-item label="<spring:message code='x_0473'/>" prop="liveDate">
							<el-input type="number" min="0" v-model="inductSet.liveDate" oninput="value=value.replace(/[^\d]/g,'')"></el-input>
						</el-form-item>
					</el-form>
			</div>
		</template>
		<template>
			<div id="nodeDlg">
				<table>
					<tr>
						<td><span><spring:message code="auto_638"/>: </span> </td>
						<td class="form-group">
							<input type="text" v-model="currentNode.code"  placeholder="<spring:message code='auto_1546'/>"/>
						</td>
						<td>
							<span>
								<spring:message code='4000_16'/>: 
							</span>
							<span class="required_prompt" style="color: red">*</span>
						</td>
						<td class="form-group">
							<input type="text" v-model="currentNode.name"  class="required _needcheck" />
						</td>
					</tr>
				</table>
			</div>
		</template>
	  </div>
	</form>
	<script type="text/javascript" src="/mainFrame/trainWeb/css/eui.js"></script>
	<link rel="stylesheet" href="/mainFrame/trainWeb/css/eui.css" type="text/css" /> 
</body>
<script type="text/javascript">
var g_sortname = "";
var g_sortorder = "";
var g_rows = 10;
var LayoutInduct = null;
//返回处理函数
function callback(data) {
	//解决没有返回数据时data为undenifiend
    if(IsNull(data)){
        return;
    }
    if (data["result"] == "success") {
        $("#inductSystem-table").trigger("reloadGrid");
    } else {
        OpenMsgDlg(data["param"]);
    }
}
//向模态框传值
function openDeleteDlg(target) {
    var ids = [];
    ids.push($(target).attr("rowid"));
    var param = {
         "ids" :JSON.stringify(ids),//多选删除
     };
     OpenConfirmDlg(""+getLanguage("auto_1994")+"", function(data){
        PostRequest("",callback, param);
     }, param);
}

//初始化
(function() {	 
	// 初始化两侧兰栏
	LayoutInduct = new Vue({
       	el: "#pagesWrap",
       	data: function() {
       		return {
       			configData: [
					{
						type: "text", //培训名称
						label: getLanguage('x_0354'),
						key: "name",
						placeholder: ""+getLanguage("auto_2531")+""
					},
				],
				filterData: {},
				selNode:"804",
				typeState:false,
				currentNode:{
					id:"",
					name:"",
					code:""
				},
				inductSet:{
					name:"",
					profile:"",
					liveDate:0,
					type:'course',
					isExtend:true,
					expired:true,
					copyOrCreat:false,
					hidden:1,
					content:{
						id:"",
						name:"",
						type:"",
						typeid:""
					},
					currentDepart:{
						name:"",
						ids:[]
					},
					currentWork:{
						name:"",
						ids:[]
					},
				},
				dVisible:false,
				treeDlgVisible:false,
				rules: { 
						name: [
							{ required: true, message: getLanguage('0000_required'), trigger: 'blur' },
							{ max:50,message: getLanguage('x_0482'), trigger: 'blur' },
						], 
						"currentNode.name": [
							{ required: true, message: getLanguage('0000_required'), trigger: 'change'}
						],
						"currentDepart.name": [
							{ required: true, message: getLanguage('0000_required'), trigger: 'change'}
						],
						"content.name":[
							{ required: true, message: getLanguage('0000_required'), trigger: 'change'}
						],
						"content.name":[
							{ required: true, message: getLanguage('0000_required'), trigger: 'change'},
							{ max:50,message: getLanguage('x_0482'), trigger: 'blur' },
						],
						liveDate: [
							{ required: true, message: getLanguage('0000_required'),trigger: 'change'}
						]
					}
       		}
       	},
       	created: function() {
       		
       	},
       	methods: {
       		filterSearch: function (data) {
       			this.filterData = Object.assign({}, data);
       			reload();
       			
			   },
			copyChange:function(){
				Object.assign(LayoutInduct.inductSet.content,LayoutInduct.$options.data().inductSet.content);
			},
			copyContent: function(data){
				console.log("复制");
				if(LayoutInduct.inductSet.type==="course"){
					window.parent.OpenselecteCourseTemplate(function(ret){
						debugger;
						if(ret){
							LayoutInduct.inductSet.content={...ret};
						}
					},{isMult:"0"});
				}else if(LayoutInduct.inductSet.type==="exam"){
					
					window.parent.OpenMsgDlg(getLanguage('x_0483'));
					// window.parent.openSelecteExam(function(ret){
					// 	debugger;
					// 	if(ret){
					// 		LayoutInduct.inductSet.content={...ret};
					// 	}
					// });
				}
				
			},
			choiceContent: function (key){
				switch (key) {
					case 0:
						console.log("打开考试选择");
						break;
					case 1:
						console.log("打开课程选择");
						window.parent.OpenselecteCourseTemplate(function(ret){
							//!复制选中的模板到复制表单中
							console.log(ret);
							//当前选择树节点
						},{isMult:"0"});
						break;
					case 2:
						console.log("打开问卷选择");
						break;
					default:
						break;
				}
			},
       		resize: function () {
       		},
			clear:function(){
				Object.assign(LayoutInduct.inductSet,LayoutInduct.$options.data().inductSet);
			},
			clearWork:function(){
				Object.assign(LayoutInduct.inductSet.currentWork,LayoutInduct.$options.data().inductSet.currentWork);
				//同时阻止冒泡和默认事件
				event.stopPropagation();
			},
       		createInduct:function(){

				if(!LayoutInduct.selNode){
					return OpenMsgDlg(getLanguage('x_0484'));
				}
				LayoutInduct.typeState=true;
				LayoutInduct.clear();
				LayoutInduct.$refs.inductSet.clearValidate()//清空校验
				$("#inductDlg").dialog("open");
       		},
			editInduct:function(id){
				const _this=this;
				PostRequest( "/mainFrame/Induction/selInductionSystemItemInfo", function (data) {
					if (data.param) {
						OpenMsgDlg(data.param)
						return;
					}
					_this.inductSet={..._this.inductSet,...data};
					$("#inductDlg").dialog("open");
				},{id:id});
				
			},
       		choiceInductType:function(){
       			
       		},
			enterTree:function(){                 	
				if(containsIllegalChar(LayoutInduct.currentNode.name)){//判断名称是否包含非负字符
					OpenMsgDlg(getLanguage("2001_10")+getLanguage("z_0011"));
					return;
				}
				var selectedNode = ($("#PositionTree").jstree("get_selected"));
				if (LayoutInduct.typeState) {
					PostRequest(
							"/mainFrame/trainWeb/addCommtree",
							function(data) {
								if(data.result==="Failed"){
									OpenMsgDlg(data.param)
									return;
								}
								LayoutInduct.refreshTree();
								$("#nodeDlg").dialog("close");
							},
							{
								"rootid":"804",
								"parentid" : $(selectedNode).data("id"),
								"Name" : LayoutInduct.currentNode.name,
								"Code" : LayoutInduct.currentNode.code
							});
				}else{
					PostRequest(
							"/mainFrame/trainWeb/editCommtree",
							function(data) {
								if(data.result==="Failed"){
									OpenMsgDlg(data.param)
									return;
								}
								LayoutInduct.refreshTree();
								$("#nodeDlg").dialog("close");
							},
							{"rootid":"804",
								"id" : $(selectedNode).data("id"),
								"Name" : LayoutInduct.currentNode.name,
								"Code" : LayoutInduct.currentNode.code
							}
					);
				}
			},
       		enterInduct:function(){
       			//创建确认后调用
				const _this=this;
				
				this.$refs["inductSet"].validate((valid)=>{
					if(valid){
						console.log("success");
						PostRequest( "/mainFrame/Induction/updateInductionSystem", function (data) {
							if (data.param) {
								OpenMsgDlg(data.param)
								return;
							}
							_this.$refs["inductSet"].resetFields();
							$("#inductDlg").dialog("close");
							reload();
						},{id:LayoutInduct.selNode,sid:this.typeState?null:this.inductSet.id,param:JSON.stringify(_this.inductSet)});
					}else{
						console.log("valid error");
						return false;
					}
				});
       		},
			choiceDepart:function(){
       			//选择部门
				const _this=this;
				window.parent.OpenSelecteMulDep((res)=>{
					let ids=[];
					let name=[];
					debugger;
					res.forEach(e=>{
						ids.push(e.id);
						name.push(e.value);
					})
					_this.inductSet.currentDepart.ids=ids;
					_this.inductSet.currentDepart.name=name.toString();
				},_this.inductSet.currentDepart.ids.toString());
       		},
			choiceWork:function(){
				const _this=this;
				window.parent.OpenselecteQuarters((res)=>{
					debugger;
					let ids=[];
					let name=[];
					res.forEach(e=>{
						ids.push(e.id);
						name.push(e.name);
					})
					_this.inductSet.currentWork.ids=ids;
					_this.inductSet.currentWork.name=name.toString();
				 }, {isMult:1, "selectData": {"ids":_this.inductSet.currentWork.ids.join(","), 
					                         "names":_this.inductSet.currentWork.name}}
				 );
			},
			choiceContentType:function(target){
				let type=3;
				if(this.inductSet.type==="course"){
					type=2;
				}
				parent.OpenselectCommonTree(function(data) {
					LayoutInduct.inductSet.content.typeid=data.id;
					LayoutInduct.inductSet.content.type=data.name;
				}, {
					"url" : "/mainFrame/trainWeb/queryTypeTree",
					"rootid" : type
				});
			},
			refreshTree:function(){
				$("#PositionTree").jstree("refresh", -1);
			},
			publicInduct:function(id){
				PostRequest(
							"/mainFrame/Induction/publicInductionSystem",
							function(data) {
								if (data["result"] == "success") {
									reload();
								} else {
									if(data.param==="weightError"){
										//提示任务权重分配不正确是否自动归一
										OpenConfirmDlg(
											getLanguage("weightError"),
											function(param) {
												if(param.needCancleBack){
													PostRequest("/mainFrame/Induction/autoConfiguration",
														function(data) {
															LayoutInduct.publicInduct(id);
													}, {"id":id});
												}
											},
											{"needCancleBack":true}, true
										);
										return;
									}
									OpenMsgDlg(data["param"]);
								}
							},
							{
								id : id,
							}
					);
			},
			deleteItem:function(ids){

				parent.OpenConfirmDlg(""+getLanguage("auto_2289")+"?", ()=>{
					PostRequest("/mainFrame/Induction/delInductionSystem", (data)=>{
							if(data.param){
								return;
							}
							reload();
					}, {"ids" :JSON.stringify(ids)});

				});
			},
			trainTypeChanged:function(e){
				debugger;
				Object.assign(this.inductSet.content,this.$options.data().inductSet.content);
			},
			enderTrainContent:function(e){
				//查询当前发布状态等信息
				PostRequest("/mainFrame/Induction/selContentPublicInfo", (data)=>{
						if(e.type==='exam'){
						//将考试管理界面iframe加入当前页面并切换
						sessionStorage.setItem("examinationId", e.id);
						sessionStorage.setItem("examPubState", data.public);
						window.parent.AddItem(`trainWeb/ExaminationPageFolder/exminationManagementPage.jsp?id=\${e.id}&type=\${"forInduction"}&pstate=false`,e.name,false);
						}else{
							sessionStorage.setItem("cPubState", data.public?1:0);
							window.parent.AddItem(`trainWeb/course/course.jsp?id=\${e.id}&type=\${"forInduction"}`,e.name,false);
						}
					}, {"id" :e.id});
			},
			activeInduct:function(e){
				parent.OpenConfirmDlg(getLanguage('x_0485') + "?", ()=>{

					PostRequest("/mainFrame/Induction/activeInductTrainSystem", (data)=>{
							if(data.param){
								return;
							}
							reload();
					}, {"id" : e});

				});
			},
			setNodeState:function(){
				if(sessionStorage.getItem("levelTrain")){
					this.selNode=sessionStorage.getItem("levelTrain");
					reload();
				}
			}
			
       	},
       	mounted: function() {
			   initTreeType();
			   initDllg();
       	}
	 })
	//初始化设置状态
	LayoutInduct.setNodeState();
	//弹窗初始化
	function initDllg(){
		//培训添加窗口
		$("#inductDlg").dialog({
			closeText : ""+getLanguage("0000_close")+"",
			autoOpen : false,
			width : 800,
			modal : true,
			appendTo : "form",
			resizable : true,
			title : "",
			buttons : [ {
				text : "<spring:message code='0000_ok'/>",
				"class" : "btn btn-primary btn-minier",
				click : function() { 
					LayoutInduct.$refs.inductSet.clearValidate()//清空校验
				    LayoutInduct.enterInduct();
				}
			}, {
				text : "<spring:message code='0000_cancle'/>",
				"class" : "btn btn-default btn-minier",
				click : function() {
					LayoutInduct.$refs.inductSet.clearValidate()//清空校验
					$(this).dialog("close");
				}
			} ],
			close : function() {
			}
		});
		//节点窗口
		$("#nodeDlg").dialog({
			closeText : ""+getLanguage("0000_close")+"",
			autoOpen : false,
			width : 500,
			modal : true,
			appendTo : "form",
			resizable : true,
			title : "",
			buttons : [ {
				text : "<spring:message code='0000_ok'/>",
				"class" : "btn btn-primary btn-minier",
				click : function() { 
					LayoutInduct.enterTree();
				}
			}, {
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
	//左边类别树初始化
	function initTreeType() {
		var menuitems = {};
		if (hasRight("l_0014_1") ) {
			menuitems["create"] = {
				"separator_before" : false,
				"separator_after" : true,
				"label" : ""+getLanguage("auto_1552")+"",
				"icon" : "../commonResource/js/jstree/jstreeicon/page_white_add.png",
				"action" : function(obj) {

					LayoutInduct.currentNode={id:'',name:'',code:''};
					LayoutInduct.typeState=true;
					$("#nodeDlg").dialog("option","title", getLanguage('0000_title_add'));
					$("#nodeDlg").dialog("open");
				}
			};
		} else {
			menuitems["create"] = null;
		}
		if (hasRight("l_0014_2")  ) {
			menuitems["rename"] = {
				"separator_before" : false,
				"separator_after" : true,
				"label" : ""+getLanguage("3000_45")+"",
				"icon" : "images/jstreeicon/page_white_edit.png",
				"action" : function(obj) {

					var SelectedNode = $("#PositionTree").jstree("get_selected");
					var text = $("#PositionTree").jstree("get_text",SelectedNode);
					var Code = text.substring(0, text.indexOf(":"));
					var Name = text.substring(text.indexOf(":") + 1);
					LayoutInduct.currentNode={id:"",name:Name,code:Code};
					LayoutInduct.typeState=false;
					$("#nodeDlg").dialog("option","title", getLanguage('0000_title_edit'));
					$("#nodeDlg").dialog("open");
				}
			};
		} else {
			menuitems["rename"] = null;
		}
		if (hasRight("l_0014_3")   ) {
			menuitems["remove"] = {
				"separator_before" : false,
				"separator_after" : true,
				"label" : ""+getLanguage("0000_title_del")+"",
				"icon" : "images/jstreeicon/cut.png",
				"action" : function(obj) {
					var selectedNode = ($("#PositionTree").jstree("get_selected"));
					PostRequest("/mainFrame/trainWeb/delCommtree",
							function(data) {
								if (data["result"] == "success") {
									var jsondata = $("#PositionTree").jstree("delete_node", selectedNode);
								} else {
									OpenMsgDlg(data["param"]);
								}
							}, {
								"id" : $(selectedNode).data("id") 
							});
				}
			};
		} else {
			menuitems["remove"] = null;
		}
		menuitems["ccp"] = null;
		menuitems["reflashtree"] = {
			"separator_before" : false,
			"separator_after" : true,
			"label" : ""+getLanguage("3000_47")+"",
			"icon" : "images/jstreeicon/door.png",
			"action" : function(obj) {
				LayoutInduct.refreshTree();
			}
		};
		var rootId = "804";
		$("#PositionTree").jstree({
	        "json_data":{
	            "ajax": {
	               	 "type": "post",
	                   "url":  "/mainFrame/trainWeb/queryTypeTree",
	                   "dataType": "json" ,
	                   "data": {"rootid": rootId,"token":sGet("token")}
	               }
	            },
			    "contextmenu" : {
							select_node : true,
							items : menuitems
				},
	            "themes":{
	               "theme": "apple"
	            },
	            "plugins": ["themes", "json_data", "ui","contextmenu", "dnd"]
	     }).bind("select_node.jstree", function () {
	   	   var oSelectNode = $("#PositionTree").jstree("get_selected");
		   LayoutInduct.selNode=oSelectNode.data("id");
		   sessionStorage.setItem("levelTrain",oSelectNode.data("id"));
	   	   reload();
	    }).bind("load_node.jstree", function (e, data) {
	       	 data.inst.open_all(-1); 
	    });
	}
	$("#inductSystem-table").jqGrid({
					url : '/mainFrame/Induction/inductionSystems',
					datatype : 'local',
					mtype : 'post',
					height : 250,
					autowidth : true,
					postData : {
						"querycolumn" : JSON.stringify([ 'id','name','type','content',"parent",'create','createtime',"operation"]),
						"idcolumn" : "id",
					},
					colNames : ['id',
							''+getLanguage('4000_42')+'',
							getLanguage('0000_root'),
							getLanguage('auto_2349'),
							getLanguage('x_0486'),
							''+getLanguage('4000_04')+'',
							''+getLanguage('4000_05')+'',
							''+getLanguage('4000_07')+'',
							],
					colModel : [
							{
								name : 'id',
								width : 60,
								editable : true,hidden:true
							},
							{
								name : 'name',
								width : 200,
								editable : false
							},
							{
								name : 'type',
								width : 50,
								formatter:'select',
								editoptions:{value:"exam:"+getLanguage("examinationtask")+";course:"+getLanguage("4000_30")+""},
								editable : false
							},{
								name : 'content',
								width : 200,
								editable : false,
								formatter : function(cellvalue,options, rowObject) {

									
									const create = "onclick=createContent(this)";
									const enderContent = "onclick=enderContent(this)";
									const copy = "onclick=copyFromTemp(this)";
									let content='<div class="btn-group" >' 
													+ "<a  rowid= '" + options.rowId + "' type= '"+rowObject[2]+ "' "
														+ create + " >"+" " + getLanguage('auto_622') + " "
													+"</a>"
													+ "<a rowid= '" + options.rowId + "' type= '"+rowObject[2]+ "' "
														+ copy + " >"+" " + getLanguage('auto_699') + " "
													+"</a>"
											+"</div>";
									if(cellvalue){
										 
										
										content="<a  rowid= '" + options.rowId + "' type= '"+rowObject[2]+ "' name= '"+cellvalue.contentValue+"' contentID= '"+cellvalue.contentID+"' "
														+ enderContent + " >"+cellvalue.contentValue
													+"</a>"
									}
									return content;
								}
							},
							{
								name : 'parent',
								width : 200,
								editable : false,
							},
							{
								name : 'create',
								width : 200,
								editable : false
							},	{
								name : 'createtime',
								width : 200,
								editable : false,
							},
							{
								name : 'operation',
								width : 300,
								title:false,
								formatter : function(cellvalue,options, rowObject) {

									const create = "onclick=editInductSystem(this)";
									const del = "onclick=deleteInductSystem(this)";
									const opublic = "onclick=publicInductSystem(this)";
									const active = "onclick=activeSystem(this)";
									let content='<div class="btn-group" >' 
									
									+(hasRight("l_0014_5")?( 
										 
													  "<button class='btn btn-primary btn-sm' rowid= '" + options.rowId + "' type= '"+rowObject[2]+ "' "
														+ opublic + " >"+(cellvalue.public ? " " + getLanguage('auto_2100') + " " : " " + getLanguage('z_0054') + " ")
													+"</button>"
													+ "<button class='btn btn-primary btn-sm' rowid= '" + options.rowId + "' type= '"+rowObject[2]+ "' "
														+ create + " >"+ " " + getLanguage('0000_title_edit') + " "
													+"</button>"
													):"")
													 
													
													
													+    (hasRight("l_0014_6")?  "<button class='btn btn-primary btn-sm' rowid= '" + options.rowId + "' type= '"+rowObject[2]+ "' "
														+ del + " >"+ " " + getLanguage('0000_title_del') + " "
													+"</button>"
													
													:"")
											+"</div>";
									return content;
								},
								editable : false
							}],
					pager : $("#induct-pager"),
					viewrecords : true,
					rowNum : 30,
					rowList : [ 30, 50, 100 ],
					sortname : "name",
					sortorder : 'asc',
					multiselect : true,
					loadComplete : function() {
						var table = this;
						setTimeout(function() {
							updatePagerIcons(table);
						}, 0);
						window.parent.resizeframe && window.parent.resizeframe();
					},
					gridComplete: function () {
						 g_rows = this.p.rowNum;
		                 g_sortname = this.p.sortname;
		                 g_sortorder = this.p.sortorder;
		            }
				});
	//培训列表初始化
	$("#inductSystem-table").jqGrid('navGrid',"#induct-pager",
	{	
		edit : false,//hasRight("l_0014_5"),
		del :hasRight("l_0014_6"),
		add : hasRight("l_0014_4"),
		addfunc:function(){
			LayoutInduct.createInduct();
		},
		search : false,
		delfunc : function() {
			
			var selectid =$("#inductSystem-table").jqGrid('getGridParam', 'selarrrow');
			if (selectid.length == 0) {
				OpenMsgDlg( getLanguage("auto_2671")  );
				return;
			}
			LayoutInduct.deleteItem(selectid);
		},
		delicon : 'ace-icon fa fa-trash-o red',
		refresh : false,
		refreshicon : 'ace-icon fa fa-refresh green'
	});
	//setJqgridWidthAutoAttr("inductSystem-table", "induct-pager");
	
	reload();
	//搜索
	$("#select").click(function() {
		//模糊搜索
		$("#inductSystem-table").jqGrid('setGridParam', {
			datatype : 'json',
			postData : {
				"name" : $("#selectFilterText").val(),
				"id":LayoutInduct.selNode
			}
		}).trigger('reloadGrid');
	})

    resizeGirdHeight("inductSystem-table");	
	})(); 
	//重新加载
	function reload() {
		$('#inductSystem-table').jqGrid("clearGridData");
		
		LayoutInduct.filterData["auth_range"] = "_Train_INDUCTION_MGR";
		$("#inductSystem-table").jqGrid('appendPostData', {filters:
			JSON.stringify(LayoutInduct.filterData),
			id:LayoutInduct.selNode});
		$("#inductSystem-table").jqGrid('setGridParam', {
			datatype : 'json'
		}).trigger('reloadGrid');

	}
	function createContent(){
			alert(getLanguage('4000_11'));
	}
	function copyFromTemp(target){

		console.log("复制");
		window.parent.OpenselecteCourseTemplate(function(ret){
				//!复制选中的模板到复制表单中
				PostRequest( "/mainFrame/Induction/addInductionSystemContent", function (data) {
					if (data.param) {
						OpenMsgDlg(data.param)
						return;
					}
					reload();
				},{id:$(target).attr("rowid"),type:LayoutInduct.content.type,content:ret});
		},{isMult:"0"});
	}
	const enderContent=(target)=>{
		if(!hasRight("l_0014_5"))
			{
			OpenMsgDlg(getLanguage('x_0487'));
			return;
			}
		debugger;
		const id=$(target).attr("contentID");
		const type=$(target).attr("type");
		const name=$(target).attr("name");
		LayoutInduct.enderTrainContent({id:id,type:type,name:name});
	}
	//删除培训
	function deleteInductSystem(target){

		LayoutInduct.deleteItem([$(target).attr("rowid")]);
	}
	//编辑培训
	function editInductSystem(target){
		LayoutInduct.typeState=false;
		LayoutInduct.inductSet.copyOrCreat=true;
		LayoutInduct.editInduct($(target).attr("rowid"));
	}
	//发布培训任务
	function publicInductSystem(target){
		LayoutInduct.publicInduct($(target).attr("rowid"));
	}
	//结案或激活培训任务
	function activeSystem(target){
		LayoutInduct.activeInduct($(target).attr("rowid"));
	}
</script>
</html>
