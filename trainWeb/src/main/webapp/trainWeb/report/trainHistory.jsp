<%@ page language="java" contentType="text/html; charset=utf-8"
	pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="utf-8">
<title>Insert title here</title>
<%@ include file="../../commonResource/jsp/head.jsp"%>
<script type="text/javascript" src="../css/eui.js"></script>
<script type="text/javascript" src="/mainFrame/commonResource/js/element-ui/locale/en.js"></script>
<script type="text/javascript" src="/mainFrame/commonResource/js/CacheGrid.js"></script>
<link rel="stylesheet" href="../css/eui.css" />
<style>
    .differentFlag {
        color:#FF0000;
    }
</style>
</head>
<body>
	<form>
	<%@ include file="../../commonResource/jsp/head.jsp"%>
		<div id=trainHistory>
			<div class="container-fluid  form-horizontal " style="margin-top: 5px; margin-bottom: 10px;">
				<div class="row-fluid" style="display: flex;flex-wrap: wrap;">
					<div v-if="!self" style="width: 20%;">
						<div class="row-fluid ">
							<label class="col-md-4 control-label no-padding-right">
								 <spring:message code="z_0024" />
							</label>
							<div class="col-md-8">
								<input type="text" id="filter_name" v-model="name" class="col-md-12 filter_cell" />
							</div>
						</div>
					</div>
					<div v-if="!self" style="width:20%;margin-bottom: 10px">
						<div class="row-fluid ">
							<label class="col-md-2 control-label no-padding-right"> 
								<spring:message code="auto_1763"/>
							</label>
							<div class="col-md-9">
								<input type="text" id="filter_name" v-model="userName" readonly="readonly" v-on:click="selectUser"
									class="col-md-12 filter_cell" />
							</div>
						</div>
					</div>
					<div v-if="!self" style="width:20%;margin-bottom: 10px">
						<div class="row-fluid">
							<label class="col-md-4 control-label no-padding-right"> 
									<spring:message code="2001_10"/>
							</label>
							<div class="col-md-8">
								<input type="text" id="filter_dep" v-model="depName" readonly="readonly" v-on:click="selectDep"
									class="col-md-12 filter_cell" />
							</div>
						</div>
					</div>
				
					<div v-if="!self"  style="width:20%;margin-bottom: 10px">
						<div class="row-fluid ">
							<label class="col-md-2 control-label no-padding-right"> 
									<spring:message code="auto_1695"/>
							</label>
							<div class="col-md-9">
								<input type="text" id="filter_visitorName" v-model="visitorName" readonly="readonly" v-on:click="selectVisitor"
									class="col-md-12 filter_cell" />
							</div>
						</div>
					</div>
					<div  style="width:20%;margin-bottom: 10px">
						<div class="row-fluid " >
							<label class="col-md-4 control-label no-padding-right"> 
								<spring:message code='z_0592'/>
							</label>
							<div class="col-md-8">
								<select  style="width: 100%" v-model="complete">
									<option value="-1"><spring:message code="auto_1263"/></option>
									<option value="0" ><spring:message code='4000_38'/></option>
									<option value="1"><spring:message code='4000_39'/></option>
								</select>
							</div>
						</div>
					</div>
					<div v-if="!self" style="width:20%;margin-bottom: 10px">
						<div class="row-fluid ">
							<label class="col-md-4 control-label no-padding-right"> 
									<spring:message code="auto_2163"/>
							</label>
							<div class="col-md-8">
								<input type="text" id="filter_company" v-model="companyName" readonly="readonly" v-on:click="selectCompany"
									class="col-md-12 filter_cell" />
							</div>
						</div>
					</div>
					
					<div v-if="false"  style="width:20%;margin-bottom: 10px">
						<div class="row-fluid ">
							<label class="col-md-2 control-label no-padding-right">
								<spring:message code="auto_1809"/>: </label>
							<div class="col-md-9">
								<el-date-picker v-model="endTime" type="date" name="endTime" placeholder="<spring:message code='0000_starttime'/>"  :picker-options="pickerOptions0"></el-date-picker>
							</div>
						</div>
					</div>
				

					<div  style="width:20%;margin-bottom: 10px">
						<div class="row-fluid ">
							<label class="col-md-2 control-label no-padding-right"> 
								<spring:message code="0000_root"/>
							</label>
							<div class="col-md-9">
								<select id="filter_type" style="width: 100%" v-model="type">
	
									<option value="-1"><spring:message code="4000_08" /></option>
									<option value="2"><spring:message code="4000_00"/></option>
									<option value="1"><spring:message code="z_0009"/></option>
									<option value="0"><spring:message code="4000_30"/></option>
								</select>
							</div>
						</div>
					</div>

					<div  style="width:20%;margin-bottom: 10px">
						<div class="row-fluid ">
							<label class="col-md-4 control-label no-padding-right"> 
								<spring:message code="auto_1991"/>
							</label>
							<div class="col-md-8">
								<select id="filter_sourceType" style="width: 100%" v-model="sourceType">
	
									<option value="-1"><spring:message code="4000_08" /></option>								
									<option value="0"><spring:message code="4000_30"/></option>
									<option value="1"><spring:message code="z_0009"/></option>
									<option value="2"><spring:message code="4000_00"/></option>
									<option value="5"><spring:message code="3000_78"/></option>
									<option value="6"><spring:message code="x_0158"/></option>
									<option value="3"><spring:message code="z_0572"/></option>
									<option value="4"><spring:message code="y_0072"/></option>
								</select>
							</div>
						</div>
					</div>
					
					<div v-if="!self"  style="width:20%;margin-bottom: 10px">
						<div class="row-fluid " >
							<label class="col-md-2 control-label no-padding-right"> 
								<spring:message code="4000_28"/>
							</label>
							<div class="col-md-9">
								<select  style="width: 100%" v-model="estate">
									<option value="-1"><spring:message code="auto_1263"/></option>
									<option value="0" ><spring:message code="1000_incumbency"/></option>
									<option value="1"><spring:message code="1000_dimission"/></option>
								</select>
							</div>
						</div>
					</div>
					<div v-if="!self"  style="width:20%;margin-bottom: 10px">
						<div class="row-fluid ">
							<label class="col-md-4 control-label no-padding-right"> 
								<spring:message code='auto_1694'/>
							</label>
							<div class="col-md-8">
								<input type="text" id="filter_cree" v-model="cree" readonly="readonly" v-on:click="selectCree"
									class="col-md-12 filter_cell" />
							</div>
						</div>
					</div>
					
				</div>
				<div class="row-fluid" style="display: flex;flex-wrap: wrap;">
					<div style="width:100%;float: right;">
						<div class="btn-group pull-right">
							<button class="btn btn-primary " type='button'  v-on:click="query"><spring:message code="0000_query"/></button>
							<button class="btn btn-default " type='button'  v-on:click="clear"><spring:message code="0000_clear"/></button>
							<button class="btn btn-primary"  type='button'  v-on:click="exportData"><spring:message code="z_0026"/></button>
							<button class="btn btn-primary"  type='button'  v-on:click="print"><spring:message code="auto_841"/></button>
						</div>
					</div>
				</div>
			</div>
		</div>
	</form>
	
	<div>
		<table id="grid-table"></table>
		<div id="grid-pager"></div>
	</div>
	<script type="text/javascript">
		$(function() {
			var langStr = getLangCode();
			if (langStr === "EN") {
				ELEMENT.locale(ELEMENT.lang.en);
			}
			// 表格的一些配置项
			var postUrl = "/mainFrame/trainWeb/queryTrainHistoryList";
			var postData = {
					"querycolumn" : JSON.stringify([ 'id','dep','userid', 'user', 'name', 'type','sourceType','source','end','state',"score",'useTime','isAnonymous','tTime','weight','option','realid' ]),
					"idcolumn" : "realid"
				};

			var isSelf=!IsNull(GetRequest()["self"]);
			var app=new Vue({
				el:"#trainHistory",
				data:function(){
					return {
						rows:0,
						order:"",
						sortname:"",
						type:"-1",
						sourceType:"-1",
						estate:"0",
						complete:-1,
						userName:"",
						name:"",
						user:[],
						endTime:"",
						pickerOptions0:{},
						self:isSelf,
						depName:"",
						deps:[],
						visitorName:"",
						visitor:[],
						companyName:"",
						company:[],
						cree:"",
						creeid:""
					}
				},
				methods:{
					selectCree:function(){
						var _this=this;
						OpenselecteQuarters(function(data) {

							if (data == null) {
								return;
							}
							 
							_this.cree=data.name;
							_this.creeid=data.id;

						}, {"isMult":"0"});
					},
					selectUser:function(e){
						var _this=this;
						const IDS = _this.user.map(el=>{return el.id})
						const NAMES = _this.user.map(el=>{return el.name})
	        			OpenselecteEmployee(function(data){
							_this.user=data;
	        				var names="";
	        				for(var i=0;i<data.length;i++){
	        					names+= data[i]["name"]+";";
	        				}
	        				_this.userName=names;
	        			}, null, true,IDS,NAMES,[],"_Study_History_REPORT_MGR");
					},
					selectDep:function(e){
						var _this=this;
						OpenSelecteMulDep(function(data) {
							 
							if(IsNull(data)){
								_this.depName="";
								_this.deps=[];
								return;
							}
							_this.deps=data;
							_this.depName="";
							for(var i=0;i<data.length;i++){
								_this.depName+=data[i]["value"]+";";
								
							}
						});
					},
					selectVisitor:function(e){
						var _this=this;
	        			OpenselecteVisitor(function(data){
	        				 
							_this.visitor=data;
	        				var names="";
	        				for(var i=0;i<data.length;i++){
	        					names+=data[i]["name"]+";";
	        				}
	        				_this.visitorName=names;
	        				
						});/* 打开人员选择窗口 */ 
					},	
					selectCompany:function(e){
						var _this=this;
						OpenSelecteMulVisitorCompany(function(data) {
							if(IsNull(data)){
								_this.companyName="";
								_this.company=[];
								return;
							}
							_this.company=data;
							_this.companyName="";
							for(var i=0;i<data.length;i++){
								_this.companyName+=data[i]["value"]+";";
								
							}
						});
					},
					query:function(e){
						this.reload();
					},
					clear:function(e){

						Object.assign(this.$data,this.$options.data());
					},
					exportData:function(e){
						var _this=this;
						if(!isSelf){
							if(!(this.name && this.name.length > 0)&&
									!(this.user && this.user.length > 0)
									&&!(this.deps && this.deps.length > 0)
									&&!(this.visitor && this.visitor.length > 0)
									&&!(this.company && this.company.length > 0)){
								OpenMsgDlg(""+getLanguage("auto_2404")+"");
								return;
							}
						}
						
						window.top.OpenExportDlg(function(param){
							  var filter = {
							 	"name" : _this.name,
							 	"type" : _this.type,
								"sourceType" : _this.sourceType,
							 	"estate":_this.estate,
								"complete":_this.complete,
							 	"user":JSON.stringify(_this.user),
							 	"self":_this.self,
							 	"deps":JSON.stringify(_this.deps),
							 	"visitor":JSON.stringify(_this.visitor),
							 	"company":JSON.stringify(_this.company),
								creeid:_this.creeid
							 };
	
			                  filter["sord"] = _this.order;
			                  filter["sidx"] = _this.sortname;
			                  //filter["type"] = param["type"];
			                  if (param["type"] != "all") { 
			                	  filter["end"] =  param["end"] ;
			                     filter["start"] =  param["start"] ;
			                     filter["rows"] =  parseInt(_this.rows) //* (parseInt(param["end"]) - parseInt(param["start"]) + 1);    
			                  }
			                  //else{
							  //		filter["page"] =  1;
			                  //   	filter["rows"] =  10000;  
						  	 // };
			                  turnpage('/mainFrame/trainWeb/exportTrainHistoryForm', filter);
						});
					},
					print: function() {
						var _this = this;
						
						if(!isSelf){
							if(!(this.name && this.name.length > 0)&&
									!(this.user && this.user.length > 0)&&
									!(this.deps && this.deps.length > 0) &&
									!(this.visitor && this.visitor.length > 0)&&
									!(this.company && this.company.length > 0)){
								OpenMsgDlg(""+getLanguage("auto_2404")+"");
								return;
							}
						}
						
						
						console.error(""+getLanguage("auto_2405")+"")
						 // window.open(  "/mainFrame/trainWeb/print.jsp");
						window.top.OpenExportDlg(function(param){
							var filter = {
							 	"name" : _this.name,
							 	"type" : _this.type,
								"sourceType" : _this.sourceType,
							 	"estate":_this.estate,
								"complete":_this.complete,
							 	"user":JSON.stringify(_this.user),
							 	"self":_this.self,
							 	"deps":JSON.stringify(_this.deps),
							 	"visitor":JSON.stringify(_this.visitor),
							 	"company":JSON.stringify(_this.company),
								 creeid:_this.creeid
							 	
							 };
			                 filter["sord"] = _this.order;
			                 filter["sidx"] = _this.sortname;
			              // 选择打印全部
						  	if(param.type !== "all"){
						  		// 选择打印部分
						  		filter["start"] =  param["start"] ;
						  		filter["end"] =  param["end"] ;
		                     	filter["rows"] =  parseInt(_this.rows);  
						  	} 
						  	var colNames = [ 'id',''+getLanguage('2001_10')+'/'+getLanguage('1000_2')+'','userid', ''+getLanguage('auto_1763')+'/'+getLanguage('auto_1695')+'', 
                              ''+getLanguage('4000_42')+'', ''+getLanguage('0000_root')+'',''+getLanguage('auto_1991')+'',getLanguage('auto_1992'), 
                              ''+getLanguage('auto_1809')+'',''+getLanguage('auto_2411')+'('+getLanguage('auto_2412')+'%)',""+getLanguage("4000_31")+"", 
                              getLanguage("auto_2410"), getLanguage('auto_2763'), getLanguage('y_0024')];
							var colModel = [
								{name : 'id',hidden : true,width : 100},	
								{
									name : 'dep',
									width : 80  
									 
								},
								{
									name : 'userid',hidden : true,
									width : 100 
								},
								{
									name : 'user',
									width : 80 
								},
								{
                                    name : 'name',
                                    width : 80,
                                    sortable: false
                                }, 
								{
									name : 'type',
									width: 80,
									formatter : function(cellvalue,options, rowObject) {
										if(cellvalue==="exam"){
											return ""+getLanguage("z_0009")+"";
										}else if(cellvalue==="course"){
											return ""+getLanguage("4000_30")+"";
										}else if(cellvalue==="naire"){
											return ""+getLanguage("4000_00")+"";
										}else if(cellvalue==="induction"){
											return getLanguage("l_0015");//等级培训
										}
										return "";
									},
								},{
									name : 'sourceType',
									//sortable:false,
									formatter : function(cellvalue,options, rowObject) {
						
										if(cellvalue==="0"){
											return getLanguage("4000_30");
										}else if(cellvalue==="1"){
											return getLanguage("c_0007");
										}else if(cellvalue==="2"){
											return getLanguage("4000_00");
										}else if(cellvalue==="3"){
											return getLanguage("z_0572");
										}else if(cellvalue==="4"){
											return getLanguage("y_0072");
										}else if(cellvalue==="5"){
											return getLanguage("3000_78");											
										}else if(cellvalue==="6"){
											return getLanguage("x_0158");											
										}
										return "";
									},
									width : 80,
								},{
									name : 'source',
									width: 80,
									sortable: false,
									classes: "tomit",
								},{
									name : 'end',
								},{
									name : 'state',
									width: 80,
								},{
									name : 'score',
 									sortable:false,
									width : 80,
								},{
									name : 'useTime',
									width: 80,
									formatter : function(cellvalue,options, rowObject) {
										return  formatSeconds(cellvalue);
									},
								},{
									name : 'tTime',
									width: 80,
								},{
									name : 'weight',
									width: 80,
								},
							];
							
						  	// 表格的配置项也需要传递过去
						  	var gridConfig = {
					  			colNames: colNames,
					  			colModel: colModel,
					  			postData: postData
						  	}
						  	
						  	var time =  new Date().getTime();
						  	// 因为数据量过大，所以使用localstorage传值
						  	window.top.openPrintPage({
						  		"url": postUrl,
						  		"filter": filter,
						  		"gridConfig": gridConfig
						  	}, time)
					  	 	window.open(  "/mainFrame/trainWeb/print.jsp?v="+time);
						});
					},
					reload:function(){
						 
						// if(!isSelf){
						// 	if(!(this.name && this.name.length > 0)&&
						// 			!(this.user && this.user.length > 0)&&
						// 			!(this.deps && this.deps.length > 0) &&
						// 			!(this.visitor && this.visitor.length > 0)&&
						// 			!(this.company && this.company.length > 0)){
						// 		OpenMsgDlg(""+getLanguage("auto_2404")+"");
						// 		return;
						// 	}
						// }
						
						var param = {
							"user":JSON.stringify(this.user),
							"name" : this.name,
							"end" : this.endTime,
							"type":this.type,
							"sourceType" : this.sourceType,
							"estate":this.estate,
							"complete":this.complete,
							"self":this.self,
							"deps":JSON.stringify(this.deps),
							"visitor":JSON.stringify(this.visitor),
							"company":JSON.stringify(this.company),
							"creeid":this.creeid
						};
						$('#grid-table').jqGrid("clearGridData");
						$("#grid-table").jqGrid('appendPostData', param);
						$("#grid-table").jqGrid('setGridParam', {
							datatype : 'json'
						}).trigger('reloadGrid');
					}
				}
			});
			
			$("#grid-table").cacheGrid({
				url : postUrl,
				datatype : 'local',
				mtype : 'post',
				height : 250,
				width : getContentWidth() - 30,
				postData : postData,
				colNames : [ 'id',''+getLanguage('2001_10')+'/'+getLanguage('1000_2')+'', 'userid',''+getLanguage('auto_1763')+'/'+getLanguage('auto_1695')+'', 
                ''+getLanguage('4000_42')+'', getLanguage('0000_root'),''+getLanguage('auto_1991')+'',getLanguage('auto_1992'),''+getLanguage('auto_1809')+'', 
                ''+getLanguage('auto_2411')+'('+getLanguage('auto_2412')+'%)',""+getLanguage("4000_31")+"",getLanguage("auto_2410"),'isAnonymous', 
                getLanguage('auto_2763'), getLanguage('y_0024'), ''+getLanguage('4000_07')+''],
				colModel : [ {
					name : 'id',
					hidden : true,
					width : 100
				},
				{
					name : 'dep',
					sortable:false,
				},{
					name : 'userid',hidden : true,
					width : 100 
				},
				{
					name : 'user',
					sortable:false,
					width : 100 
				},{
					name : 'name',
					width : 100,
					sortable: false,
					classes: "tomit",
				}, {
					name : 'type',
					width: 100,
					//sortable:false,
					formatter : function(cellvalue,options, rowObject) {
						
						if(cellvalue==="exam"){
							return ""+getLanguage("z_0009")+"";
						}else if(cellvalue==="course"){
							return ""+getLanguage("4000_30")+"";
						}else if(cellvalue==="naire"){
							return ""+getLanguage("4000_00")+"";
						}else if(cellvalue==="induction"){
							return getLanguage("l_0015");//等级培训
						}
						return "";
					},
					width : 100,
				}, {
					name : 'sourceType',
					width: 100,
					//sortable:false,
					formatter : function(cellvalue,options, rowObject) {
						
						if(cellvalue==="0"){
							return getLanguage("4000_30");
						}else if(cellvalue==="1"){
							return getLanguage("c_0007");
						}else if(cellvalue==="2"){
							return getLanguage("4000_00");
						}else if(cellvalue==="3"){
							return getLanguage("z_0572");
						}else if(cellvalue==="4"){
							return getLanguage("y_0072");
						}else if(cellvalue==="5"){
							return getLanguage("3000_78");											
						}else if(cellvalue==="6"){
							return getLanguage("x_0158");											
						}
						return "";
					},
					width : 100,
				},{
					name : 'source',
					width: 100,
					sortable: false,
					classes: "tomit",
				},{
					name : 'end',
					width: 100,
					//sortable:false,
					classes: "tomit",
				},{
					name : 'state',
					width: 100,
					sortable:false,
					width : 100,
					classes: "tomit",
				},{
					name : 'score',
					width: 100,
					sortable:false,
					width : 100,
				},{
					name : 'useTime',
					width: 100,
					//sortable:false,
					width : 100,
					formatter : function(cellvalue,options, rowObject) {
						return  formatSeconds(cellvalue);
					},
				},{
					name : 'isAnonymous',hidden : true
				},{
					name : 'tTime',
					width : 100,
					sortable:false,
				},{
					name : 'weight',
					width : 100,
					sortable:false,
				},{
					name : 'option',
					width : 100,
					sortable:false,
					formatter : function(cellvalue,options, rowObject) {
						var user=rowObject[2];
						var type=rowObject[5];
						
						if (type == "naire" && !IsNull(rowObject[12]) && rowObject[12] == true) {//匿名问卷
						    return getLanguage('x_0565');
						}
						
						
						var parent=cellvalue["parentId"];
						var checkPermission=cellvalue["check"];
						var checkScore=cellvalue["checkScore"]
						var detailFunc="onclick=openDetail(this)";
						var editBtn = "<div class=''> "
								+ "<button   type='button' class='btn btn-primary btn-sm'" + detailFunc + " rowCheck= '"+checkPermission+ "' rowCheckScore= '"+checkScore+ "' rowType= '"+type+"' rowUser= '"+user+ "' rowParent= '"+parent+ "' answerid= '"+cellvalue.answerid+"'rowid= '" + rowObject[0] + "'>"+getLanguage("auto_2008")+"</button>"
								+ "</div>";

						return editBtn;
					}
				}],
				toolbar : [ false, "top" ],
				viewrecords : true,
				rowNum : 30,
				rowList : [ 30, 50, 100 ],
				pager : $("#grid-pager"),
				multiselect : false,
				sortname: "end",
				sortorder: "desc",
				loadComplete : function(res) {
					var table = this;
					setTimeout(function() {
						updatePagerIcons(table);
					}, 0);
					//获取这一页所有的id
					var ids = $("#grid-table").jqGrid("getDataIDs");
					//如果id存在
					if(res.rows){
							//循环id
							for(var i=0; i<res.rows.length; i++){
								//指定id行的数据
								for(var j=0; j<ids.length; j++){

								if(res.rows[i].id===ids[j]){
									var rowData = res.rows;
										
									if(res.rows[i].cell[5]==="course"&&res.rows[i].cell[9]!='100.0'){//未完成标红
										//插入样式，注意：当一个页面中包含多个jqgrid的时候，addClass的时候不能只根据id来添加，需要在id之前加上tableId
										//$('#grid-table'+'#'+ids[i]).find("td").addClass("differentFlag"); 
										$('#grid-table '+'#'+ids[j]).addClass("differentFlag"); 
									}else{
										//  $('#grid-table'+'#'+ids[i]).find("td").removeClass("differentFlag"); 
										$('#'+ids[j]).removeClass("differentFlag"); 
									}
								}
								}
							
							}
						}
				},
				gridComplete: function () {
					//合并单元格
						app.rows = this.p.rowNum;
						app.sortname = this.p.sortname;
						app.order = this.p.sortorder;
				}
			}, "report_train_history_cache");
			$("#grid-table").jqGrid('navGrid', "#grid-pager", { //navbar options
				edit : false,
				add : false,
				search : false,
				del : false,
				refresh : true,
				refreshicon : 'ace-icon fa fa-refresh green'
			});

			app.reload();
			
			setJqgridWidthAutoAttr("grid-table", "grid-pager");
			resizeGirdHeight("grid-table");
		});
		function openDetail(target){
			//打开详情页面
			var type=$(target).attr("rowType");
			if(type==="exam"){
				if($(target).attr("rowCheck")==="false"){
					
					//、、OpenMsgDlg(""+getLanguage("auto_2395")+"");
					//return;
				}
				var param={
							"id":$(target).attr("rowid"),
							"memberId":"",
							"canlookanswer": $(target).attr("rowCheck") || "1",
							"canlookscore": $(target).attr("rowCheckScore") || "1"
						};
				window.top.openExaminationReport(param);
			}else if(type==="course"||type==="induction"){
				OpenCoursecourseTaskList({
					"id" : $(target).attr("answerid"),
					"courseId" : $(target).attr("rowParent"),
					"userid":$(target).attr("rowUser"),
					"userCheck":true
				});
			}else if(type==="naire"){
				
				openQuestionnarieView({"id" : $(target).attr("rowParent") ,"answerid":  $(target).attr("rowid")});
			}

		}
		 
		// 增加iframeResizeLoad事件， resize的时候调用
		function iframeResizeLoad() {
			$("#grid-table").setGridWidth(getContentWidth() - 30)
			setJqgridWidthAutoAttr("grid-table", "grid-pager");
			resizeGirdHeight("grid-table");
			$(".ui-jqgrid-hbox table").css("width", "100%")
		}
	</script>
</body>
</html>
