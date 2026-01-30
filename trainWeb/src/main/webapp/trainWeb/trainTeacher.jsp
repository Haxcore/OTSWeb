<%@ page language="java" contentType="text/html; charset=utf-8"
	pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="utf-8">
<title></title>
<link rel="stylesheet"   href="/mainFrame/commonResource/css/inputFile.css">
<style>
	.btnBox .btn{
		margin-right: 5px;
	}
</style>
</head>
<body>
	<form style="overflow-x: hidden">
	<%@ include file="../commonResource/jsp/head.jsp"%>
	<script type="text/javascript" src="/mainFrame/commonResource/js/vueComponent/FilterFormGroup.js" ></script>
	<div id="inputEmployeesDlg" style="display: none">
			<table class=""
				style="border-collapse: separate; border-spacing: 0px 0px; width: 100%"
				cellspacing="10">
				<tr>					
					<td>
						<div role="dialog" aria-modal="true" aria-label="<spring:message code='auto_1525'/>"
							class="el-dialog el-dialog-pt-0"
							style="width: 772px;height:250px;">
							<div class="el-dialog__body">
								<section data-v-cbc705a8="" style="height: 210px;">
									<div data-v-cbc705a8=""
										class="h-100 mt-10 el-col el-col-23 el-col-offset-1">
										<div data-v-cbc705a8=""
											class="el-steps el-step-groups el-steps--vertical">
											<div data-v-cbc705a8="" class="el-step-group">
												<div data-v-cbc705a8="" class="el-step is-vertical"
													style="flex-basis: 100%;">
													<div class="el-step__head is-finish">
														<div class="el-step__line" style="margin-right: 0px;">
															<i class="el-step__line-inner"
																style="transition-delay: 0ms; border-width: 1px; height: 100%;"></i>
														</div>
														<div class="el-step__icon is-text">
															<!---->
															<div class="el-step__icon-inner">1</div>
														</div>
													</div>
													<div class="el-step__main">
														<div class="el-step__title is-finish"></div>
														<div class="el-step__description is-finish"></div>
													</div>
												</div>
												<div class="el-step-content ml-10">
													<p><spring:message code="auto_2500"/></p>
												    <a  href="/mainFrame/trainWeb/downloadLecturerModule" class="mt-10 inlineBlock"  >											
														<button  type="button"  id="down"
															class="el-button el-button--primary el-button--mini">
															<!---->
															<!---->
															<span> <spring:message code="auto_1527"/> </span>
														</button>
													 </a> 
													
												</div>
											</div>
											<div data-v-cbc705a8="" class="el-step-group">
												<div data-v-cbc705a8="" class="el-step is-vertical is-flex"
													style="flex-basis: 100%;">
													<div class="el-step__head is-finish">
														<div class="el-step__line">
															<i class="el-step__line-inner"> </i>
														</div>
														<div class="el-step__icon is-text">
															<!---->
															<div class="el-step__icon-inner">2</div>
														</div>
													</div>
													<div class="el-step__main"> 
														<div class="el-step__title is-finish"></div>
														<div class="el-step__description is-finish"></div>
													</div>
												</div>
												<div data-v-cbc705a8="" class="el-step-content ml-10">
													<p data-v-cbc705a8=""><spring:message code="auto_1571"/>xls<spring:message code="auto_1529"/>xlsx<spring:message code="auto_1530"/></p>
													<div data-v-cbc705a8="" class="mt-10">
														<div tabindex="0" class="el-upload el-upload--text">
															<form method="post" enctype="multipart/form-data" id="eform">
																<button data-v-cbc705a8="" type="button" id="choose"
																	class="el-button el-button--primary el-button--small">
																	<!---->
																	<!---->
																	<span><spring:message code="auto_1531"/></span>
																</button>
																<input type="file" name="fileData" id="chooseFile"  accept=".xls,.xlsx" class="el-upload__input">
															</form>
														</div>
														<ul class="el-upload-list el-upload-list--text" id="uploadList">															 
														</ul>
													</div>
												</div>
											</div>
										</div>
									</div>
								</section>
							</div>
						</div>
					</td>
				</tr>		
			</table>
		</div>
	
	<div class="container-fluid  form-horizontal "  id="filter">
		<filter-form-gronp :config="configData" @search="filterSearch"></filter-form-gronp>
	</div>
	
	
	
	<div class="btn-group" style="width: 100%">
		<button   type='button' id="addBtn" class="btn btn-primary btn-sm"><spring:message code="3000_104"/></button> 
		<button class="btn btn-primary btn-sm"  type='button' id="inputPeople"><spring:message code="auto_1525"/></button>
		<button class="btn btn-primary btn-sm"  type='button' id="outputPeople"><spring:message code="auto_1532"/></button>
	</div>	
	<div class="table-wrap">
		<table id="trainTeacher-table"></table>
		<div id="trainTeacher-pager"></div>
	</div>
	<!-- 删除模态框（Modal） -->
	<div id="deleteModal" style="display: none">
		<div id="deleteRowId" ><spring:message code="auto_2249"/>(ESC<spring:message code="auto_2250"/>)</div>
	</div>
		<!-- /.modal -->
	</form>
</body>
<script type="text/javascript">
var g_sortname = "";
var g_sortorder = "";
var g_rows = 10;
function getfilterdata(){
	return filterVue.filterData;
}

var filterVue = new Vue({
	el: "#filter",
	data: function() {
		return  {
			configData: [
				{
					type: "text",
					label: ""+getLanguage("auto_1958")+"",
					key: "name",
					placeholder: ""
				},
				{
					type: "select",
					label: ""+getLanguage("auto_1957")+"",
					key: "type",
					placeholder: "",
					defaultValue: "0",
					options: [
						{"label": ""+getLanguage("auto_2501")+"", value: "0"},
						{"label": ""+getLanguage("auto_1655")+"", value: "1"},
						{"label": ""+getLanguage("auto_1965")+"", value: "2"}
					]
				},
				{
					type: "text",
					label: ""+getLanguage("3000_39")+"",
					key: "dep",
					placeholder: ""
				},
				{
					type: "text",
					label: ""+getLanguage("auto_2496")+"",
					key: "ins",
					placeholder: ""
				},
				{
					type: "professionalTypeLevel",
					label: ""+getLanguage("x_0090")+"",
					key: "professionalTypeLevel",
					treeid: 'professionalType',
					typeids: 'lecturerLevel',
					placeholder: "",
					defaultValue: "",
				}
			],
			filterData: {}
		}
	},
	methods: {
		filterSearch: function (data) {
   			this.filterData = Object.assign({}, data);
			if(this.filterData.professionalTypeLevel !=undefined){
				delete this.filterData.professionalTypeLevel
			}
   			refreshGrid("1");
   		}
	}
})
	$("#deleteModal").dialog({
		closeText : ""+getLanguage("0000_close")+"",
		title:""+getLanguage("3000_106")+"",
		autoOpen : false,
		width : 600,
		modal : true,
		resizable : true,
		buttons : [
				{
					text : "<spring:message code='0000_ok'/>",
					"class" : "btn btn-primary btn-minier",
					click : function() {
						var selectid = $("#deleteRowId").val();
						var datas=[];
						datas.push(selectid);//数组
						//删除
						PostRequest("deleteLecturer", function(data){
									callback(data,"#deleteModal");	
								/* 	$(this).dialog("close"); */
						},{"id":JSON.stringify(datas)});
					}
				},
				{
					text : "<spring:message code='0000_cancle'/>",
					"class" : "btn btn-default btn-minier",
					click : function() {
						$(this).dialog("close");
					}
				} ],
	});
	

	$("#inputEmployeesDlg").dialog({
		closeText : ""+getLanguage("0000_close")+"",
		autoOpen : false,
		width : 800,
		modal : true,
		appendTo : "form",
		resizable : true,
		//show: 'fade',
		////hide: 'fade',
		title : ""+getLanguage("auto_1525")+"",
		buttons : [ {
			text : "<spring:message code='0000_ok'/>",
			"class" : "btn btn-primary btn-minier btn-trainTeacher-ok",
			click : function() {
				$(".btn-trainTeacher-ok").attr("disabled",true);
				
				if (IsNull($('#chooseFile').val())) {
					OpenMsgDlg(""+getLanguage("auto_1539")+"");
					$(".btn-trainTeacher-ok").removeAttr("disabled");
					return;
				}
				
				var file = document.querySelector('#chooseFile');
				var formData = new FormData();
				formData.append("fromFile", file.files[0]);
				console.log(formData);
				formData.append("token", sGet("token"));
				var postParm={
						src: "/mainFrame/trainWeb/importLecturersDataFile",
						data: formData,
						callback:function(data) {
							/* 	callback(data,"#addModal"); */
							$(".btn-trainTeacher-ok").removeAttr("disabled");
							if (data["result"] == 'Failed') {
								OpenBigMsgDlg(data["param"]);

							} else if (data["result"] == 'success') {
								
								refreshGrid();

								OpenMsgDlg(""+getLanguage("auto_1474")+"");
							}

							$('#chooseFile').val('');
							$("#uploadList").empty();
						},	
						processData : false, // jQuery不要去处理发送的数据
						contentType : false, 
						
				};
				PostRequestPlugin(postParm);	
				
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
</script>
<script type="text/javascript">
$("#trainTeacher-table").jqGrid({
			url : "selectLecturer",
			datatype : 'json',/* local不加载数据 xml/json加载数据 */
			mtype : 'post',
			autowidth : true,
			height: getClientHeight() - 130,
			postData : {
				"querycolumn" : JSON.stringify([ 'id', "name",'ownerInstitution','ownerInstitutionid','workcode',
						"specility","type","professionalType","professionalTypeId","lecturerLevel","lecturerLevelId","remark",'typeid']),
				"idcolumn" : "id",
			},
			colNames : [ 'ID', ""+getLanguage("auto_1958")+"",""+getLanguage("auto_1959")+"/"+getLanguage("2001_10")+"","ownerInstitutionid",getLanguage("4000_43"),""+getLanguage("auto_2508")+"",""+getLanguage("auto_1957")+"",""+getLanguage("1000_professionalType"),""+getLanguage("1000_professionalType"),""+getLanguage("x_0090"),""+getLanguage("x_0090"),""+getLanguage("4000_44")+"","typeid",""+getLanguage("4000_07")+"" ],
			colModel : [
					{
						name : 'id',
						index : "id",
						hidden : true,
						sortType : "int",
						width : 0
					},
					{
                        name : 'name',
                        sortable: false
					},
					{
						name : 'ownerInstitution',sortable:false
					},{
						name : 'ownerInstitutionid',hidden:true
					},{
						name : 'workcode',sortable:true
					},
					{
						name : 'specility',
					},
					{
						name : 'type',
					},
					{
						name : 'professionalType',sortable:false,hidden:false
					},
					{
						name : 'professionalTypeId',sortable:false,hidden:true
					},
					{
						name : 'lecturerLevel',sortable:false,hidden:false
					},
					{
						name : 'lecturerLevelId',sortable:false,hidden:true
					},
					{
                        name : 'remark',
                        sortable: false
					},
					{
						name: 'typeid',hidden:true
					},
					{
						name:"operation",sortable:false,title:false
					}],
			loadComplete : function() {
				var table = this;
				setTimeout(function() {
					updatePagerIcons(table);
				}, 0);
			},
			beforeSelectRow : function(rowid, e) {
				 
			},
			onSelectRow:function(rowID){
				console.log(rowID);
			},
			viewrecords : true,
			rowNum : 30,
			rowList : [ 30, 50, 100 ],			
			pager : $("#trainTeacher-pager"),
			multiselect : true,
			gridComplete : function() { // 第二步：数据加载完成后 添加操作按钮  
	            var ids = $("#trainTeacher-table").jqGrid('getDataIDs'); //获取表格的所有列
	            for (var i = 0; i < ids.length; i++) {
	                var id = ids[i];	                
	                var editBtn = "<div class='btnBox'> "
	                	   + "<button type='button' class='btn btn-primary'  onclick=\"setUpdateValue('" + id +"')\">"+getLanguage("3000_45")+"</button>"  //\后面双引号与单引号要分开
                           + "<button type='button' class='btn btn-normal'  onclick=\"setDeleteValue('" + id + "')\">"+getLanguage("0000_title_del")+"</button></div>"

	                $("#trainTeacher-table").jqGrid('setRowData',ids[i], {operation : editBtn}); //给每一列添加操作按钮

	           	 g_rows = this.p.rowNum;
                 g_sortname = this.p.sortname;
                 g_sortorder = this.p.sortorder;
	            
	            }//end for (var i = 0; i < ids.length; i++)
	        }
		});
		$("#trainTeacher-table").jqGrid('navGrid',"#trainTeacher-pager",{
			edit : false,
			del : hasRight("2001_OTSmgr_53") ,
			add : false,
			search : false,
			delfunc : function() {
				 OpenConfirmDlg(""+getLanguage("auto_1994")+"", function(){
					 
					 var $jqgried = $("#trainTeacher-table");
						var selectid = $jqgried.jqGrid(
								'getGridParam', 'selarrrow');
						if (selectid.length == 0) {
							return;
						}
						var param = {
							"id" : JSON.stringify(selectid)
						};
						PostRequest("deleteLecturer",function(data) {
									if (data["result"] != 'success') {
										OpenMsgDlg(data["result"]);
									}
									refreshGrid();
								}, param);
				 });
			},
			delicon : 'ace-icon fa fa-trash-o red',
			refresh : true,
			refreshicon : 'ace-icon fa fa-refresh green'
		});
setJqgridWidthAutoAttr("trainTeacher-table", "trainTeacher-pager");
resizeGirdHeight("trainTeacher-table",140);

		//返回处理函数
		function callback(data,target){
			
			if(IsNull(data)){
				return;
			}
			if(data["result"]=="success")
			{
				refreshGrid();

				$(".input_cell").val("");
				$(target).dialog("close");
			}else{
				$(target).dialog("close");
				OpenMsgDlg(data["result"]);
			}
		}
		//向模态框传值
		function setDeleteValue(id){
			if (!hasRight("2001_OTSmgr_53")    ) {
				OpenMsgDlg("<spring:message code='0000_permission'/>");
				 return;
			 }
			$("#deleteRowId").val(id);
		    OpenConfirmDlg(""+getLanguage("auto_1994")+"", function(){
				 
		    	var selectid = $("#deleteRowId").val();
				var datas=[];
				datas.push(selectid);//数组
				//删除
				PostRequest("deleteLecturer", function(data){
							callback(data,"#deleteModal");	

				},{"id":JSON.stringify(datas)});
			});
			//$("#deleteModal").dialog("open");
		}
		//向修改模态框传值
		function setUpdateValue(id){
			 if (!hasRight("2001_OTSmgr_52")  ) {
				 OpenMsgDlg("<spring:message code='0000_permission'/>");
				 return;
			 }

			var rowData = $("#trainTeacher-table").jqGrid('getRowData',id);
			
			OpenAddOrEditTeacherSelecte(function () {
				refreshGrid();
			}, rowData);
		}
	
		$("#addBtn").click(function(){
			 if (!hasRight("2001_OTSmgr_51") ) {
				 OpenMsgDlg("<spring:message code='0000_permission'/>");
				 return;
			 }
			OpenAddOrEditTeacherSelecte(function () {
				refreshGrid()
			}, null);
		})

		$(".selectEmployee").click(function(){
			//$(".teacherProperty").attr("disabled",true);
			//添加教师
			OpenselecteEmployee(function(data) { //打开成员选择窗口
					console.log(data);
					$("#employeeID").val(data["name"]);
					$("#employeeID").attr("name",data["id"]);
					$("#depName").val(data["dep"]);
					$("#innerTeacherCode").val(data["code"]);
			},null,false);
		})
		$("#selectOutOrInner").change(function(e){//select改变事件
					var optionValue=$("#selectOutOrInner").val();
					if(optionValue=="inner"){
						//隐藏机构
						$(".innerTeacherProperty").show();
						$(".outTeacherProperty").hide();
						$("#innerTeacherCode").show();
						$("#outterTeacherCode").hide();
						
					}else{
						//显示机构
						$(".innerTeacherProperty").hide();
						$(".outTeacherProperty").show();
						$("#innerTeacherCode").hide();
						$("#outterTeacherCode").show();
					}
			});
		$("#inputPeople").click(function() {		
			 if (!hasRight("2001_OTSmgr_Import_teacher")  ) {
				 OpenMsgDlg("<spring:message code='0000_permission'/>");
				 return;
			 }
			$('#chooseFile').val('');
			$("#uploadList").empty();
			$("#inputEmployeesDlg").dialog("open");
		});
		$("#outputPeople").click(function() {
			 if (!hasRight("2001_OTSmgr_Export_teacher") ) {
				 OpenMsgDlg("<spring:message code='0000_permission'/>");
				 return;
			 }
			getExportEmplpyeesFileData();
		});
		$(function(){
			
			$("#choose").click(function() {
				$("#chooseFile").trigger("click");
			});
			
			 $("#chooseFile").on('change',function() {
				 var file=$("#chooseFile").val();
				var fileName=getFileName(file);
					function getFileName(o){
						var pos=o.lastIndexOf("\\");
						return o.substring(pos+1);
					}			
					$("#uploadList").empty();
					$(	"<li tabindex='0' class='el-upload-list__item is-ready' id='showFileName'>"+												 
							"<a class='el-upload-list__item-name'>"+
					      "<i class='el-icon-document'></i>"+
					      "<span >"+fileName+"</span> </a>"+													
					     "</li> ").appendTo($("#uploadList"));	
			 });
			reload();
		})
		function reload(){
			PostRequest("/mainFrame/trainWeb/selectTrainInstitutionList", function(data){
				var tilist=data["child"];
				$("#selectInstitution").empty();
				$("#update_selectInstitution").empty();
				//遍历数据，append到select标签中
				
				for(var i=0; i<tilist.length;i++)
				{
					var ti=tilist[i];
					var id=ti["id"];
					var name=ti["name"];
					$("#selectInstitution").append("<option value='"+id+"'>"+name+"</option>");
					$("#update_selectInstitution").append("<option value='"+id+"'>"+name+"</option>");
				}		
			 
				
			}, null); 
		}
		
		function getExportEmplpyeesFileData() {
			/* var alink=document.createElement('a');
			alink.href="/mainFrame/trainWeb/exportLecturersDataFile";
			document.body.appendChild(alink);
			alink.click();
			document.body.removeChild(alink);	 */
			//根据表格筛选导出
			OpenExportDlg(function(param){
			  var filter = getfilterdata();
			  
              filter["sord"] = g_sortorder;
              filter["sidx"] = g_sortname;
              var url = "";
              if (param["type"] != "all") { 
            	  filter["rows"] =g_rows;
                 filter["start"] =  param["start"] ;
                 filter["end"] =  param["end"] ;
              } 
              turnpage('/mainFrame/trainWeb/exportLecturersDataFile', filter);
			
			});
		}

		function refreshGrid(page=null) {
                $('#trainTeacher-table').jqGrid("clearGridData");
				if (!page) {
					$("#trainTeacher-table").jqGrid('setGridParam', {
						datatype: 'json',
						postData: getfilterdata(),
					}).trigger('reloadGrid');
				} else {
					$("#trainTeacher-table").jqGrid('setGridParam', {
						datatype: 'json',
						postData: getfilterdata(),
						page: 1
					}).trigger('reloadGrid');
				}

			}
		
		
</script>
</html>
