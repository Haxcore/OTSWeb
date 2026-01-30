<%@ page language="java" contentType="text/html; charset=utf-8"
	pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
 <script type="text/javascript"   src="/mainFrame/commonResource/table/tableoper.js?v=<spring:message code='jsVersion'/>"  ></script>
<div id="ApplyChangePlanTable" title="<spring:message code='ApplyChangePlanTable'/>" style="display: none">
    
        <div>
            <fieldset style="width: 100%; margin: 0px; padding: 0px; border-width: 0px !important">
                <legend ><span id="ApplyChangePlanTable_title"></span><span class="TableNo"></span>
                <span class="hasBalance"></span></legend>
                <table cellspacing="5px" style="width: 100%;  border-collapse: separate !important;    border-spacing: 5px;  ">
                    <tr>
                        <td style="width: 60px">
                            <span><spring:message code="auto_1517"/>:</span>
                        </td>
                        <td>
                            <input id="ApplyChangePlan_EmployeeName" type="text" class="TextBoxStyle" readonly="readonly" />
                            <input id="ApplyChangePlan_EmployeeNameid" type="hidden" class="TextBoxStyle" />
                        </td>
                        <td style="width: 140px">
                            <span><spring:message code="auto_1521"/>:</span>
                        </td>
                        <td>
                            <input id="ApplyChangePlan_DepName" type="text" class="TextBoxStyle" readonly="readonly" />
                        </td>
                        <td style="width: 100px">
                            <span><spring:message code="auto_1522"/>:</span>
                        </td>
                        <td>
                            <input id="ApplyChangePlan_InitData" type="text" class="TextBoxStyle" readonly="readonly" />
                        </td>
                    </tr>
                     

					<tr>
						<td>
					
							<spring:message code="auto_1518" />
					
						</td>
						<td>
					
							<input id="ApplyChangePlan_ApplyEmployee" name="ApplyChangePlan_ApplyEmployee" type="text" class="TextBoxStyle"
								placeholder="<spring:message code='0000_clickselect'/>" readonly="readonly" />
							<input id="ApplyChangePlan_ApplyEmployeeid" type="text" class="TextBoxStyle" style="display:none" />			
					
						</td>
					
					
						<td>
							<spring:message code="z_0124" />
					
						</td>
						<td>
					
					
							<input id="ApplyChangePlan_ProjectName" name="ApplyChangePlan_ProjectName" type="text" class="TextBoxStyle" readonly/>
							<input id="ApplyChangePlan_ProjectNameid" name="ApplyChangePlan_ProjectNameid" type="hidden" class="TextBoxStyle" readonly/>
						</td>

						<td>
							<spring:message code="z_0103" />
					
						</td>
						<td>
						<select id="ApplyChangePlan_NeedReview" style="width: 159px" readonly>
								<option value="1" selected="selected"><spring:message code="auto_676"/></option>
								<option value="0" ><spring:message code="auto_677"/></option>

						</select>					
						</td>
					
					</tr>


                   
                    <tr>
                        <td style="width: 60px">
                            <spring:message code="auto_1600"/>
                        </td>
                        <td colspan="7">
                            <textarea id="ApplyChangePlan_TextBox_Reason" rows="2" cols="76" class="  tablecell"
                                style="width: 95%"></textarea>
                        </td>
                    </tr>
                    
                    
                </table>
                <div class="form-inline">
                       <p class="hightlight" style="margin-bottom: 5px">
                  		  <spring:message code="auto_2518"/>:
						</p>
						<button  type='button'  id="addRowBtn" class="btn btn-primary btn-sm" ><spring:message code="3000_43"/></button> 
	                   <button  type='button'  id="import" class="btn btn-primary btn-sm" style="display:none"><spring:message code="auto_1525"/></button> 
                </div>

                <table id="ApplyChangePlan_listtable">
                </table>
                <div id="ApplyChangePlan_listtable_nav">
                </div>
                <div style="display: block; height: 10px;">
                </div>
              
            </fieldset>
        </div>
        <div style="padding-top: 5px">
            <fieldset class="hislogarea" id="ApplyChangePlan_hislogarea" style="width: 100%;
                margin: 0px; padding: 0px; border-width: 0px !important">
             

                       <button  type='button'  id="toggle_ApplyChangePlan__hislog" class="btn btn-primary btn-sm">  <spring:message code="auto_1601"/> </button> 
                <div style="width:100%; height:100%; display:none" id="assess_ApplyChangePlan_content">
                    <table class="hislogtable" border="0" cellspacing="0" cellpadding="0" width="100%"></table>
                </div>


            </fieldset>
        </div>
  		<div id="changePlan_import" style="display: none">
			<table class=""
				style="border-collapse: separate; border-spacing: 0px 0px; width: 100%"
				cellspacing="10">
				<tr>
					<td>
						<div role="dialog" aria-modal="true" aria-label="<spring:message code='auto_1525'/>"
							class="el-dialog el-dialog-pt-0"
							style="width: 772px; height: 250px;">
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

															<div class="el-step__icon-inner">1</div>
														</div>
													</div>
													<div class="el-step__main">
														<div class="el-step__title is-finish"></div>
														<div class="el-step__description is-finish"></div>
													</div>
												</div>
												<div data-v-cbc705a8="" class="el-step-content ml-10">
													<p data-v-cbc705a8=""><spring:message code="auto_2519"/></p>
													<a href="javascript:void(0)" id="alinkdownModule"
														class="mt-10 inlineBlock">
														<button type="button" id="down"
															class="el-button el-button--primary el-button--mini">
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

															<div class="el-step__icon-inner">2</div>
														</div>
													</div>
													<div class="el-step__main">
														<div class="el-step__title is-finish"></div>
														<div class="el-step__description is-finish"></div>
													</div>
												</div>
												<div data-v-cbc705a8="" class="el-step-content ml-10">
													<p data-v-cbc705a8=""><spring:message code="auto_2520"/>xls<spring:message code="auto_1529"/>xlsx<spring:message code="auto_1530"/></p>
													<div data-v-cbc705a8="" class="mt-10">
														<div tabindex="0" class="el-upload el-upload--text">
															<form method="post" enctype="multipart/form-data"
																id="eform">
																<button data-v-cbc705a8="" type="button" id="choose" onclick="openLocalFile();"
																	class="el-button el-button--primary el-button--small">


																	<span><spring:message code="auto_1531"/></span>
																</button>
																<input type="file" name="fileData" id="chooseFile"
																	accept=".xls,.xlsx" class="el-upload__input">
															</form>
														</div>
														<ul class="el-upload-list el-upload-list--text"
															id="uploadList">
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
</div>


<script type="text/javascript">

 

    var ApplyChangePlan_tableoper = null;
  
	var g_tyep="0:"+getLanguage("auto_1928")+";1:"+getLanguage("auto_1929")+";2:"+getLanguage("auto_1930")+"";
	var g_train="0:"+getLanguage("auto_1931")+";1:"+getLanguage("auto_1932")+"";
	var g_trainCategory="-1:;0:"+getLanguage("z_0106")+";1:"+getLanguage("z_0107")+";2:"+getLanguage("z_0108")+"";
	var g_evluation="-1:;1:1;2:2;3:3";
    
    function ApplyChangePlanInit() {

    	    	
        initOperArea("ApplyChangePlan_hislogarea");

		
        $("#toggle_ApplyChangePlan__hislog").click(function (e) {
             $("#assess_ApplyChangePlan_content").toggle();
             
            if ($("#toggle_ApplyChangePlan__hislog").hasClass("ui-icon-triangle-1-s")) {

                $("#toggle_ApplyChangePlan__hislog").removeClass("ui-icon-triangle-1-s");
                $("#toggle_ApplyChangePlan__hislog").addClass("ui-icon-triangle-1-n")
            }
            else if ($("#toggle_ApplyChangePlan__hislog").hasClass("ui-icon-triangle-1-n")) {
                $("#toggle_ApplyChangePlan__hislog").removeClass("ui-icon-triangle-1-n");
                $("#toggle_ApplyChangePlan__hislog").addClass("ui-icon-triangle-1-s")
            }
            return false;
        });
        $("#import").click(function(){
        	
        	if(!ApplyChangePlan_tableoper.canedit)
        	{
        		OpenMsgDlg(""+getLanguage("0000_permission")+"");
        		return;
        	}
        	$('#chooseFile').val('');
    		$("#uploadList").empty();
    		$("#changePlan_import").dialog("open");
        });
   	 	$("#alinkdownModule").click(function() {
			$("#alinkdownModule").attr('href',"/mainFrame/trainWeb/plan/downloadApplyDetailModule");			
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
        $("#changePlan_import").dialog({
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
				"class" : "btn btn-primary btn-minier btn-applychangeplan-ok",
				click : function() { 
					$(".btn-applychangeplan-ok").attr("disabled",true);
					if (IsNull($('#chooseFile').val())) {
						OpenMsgDlg(""+getLanguage("auto_1539")+"");
						$(".btn-applychangeplan-ok").removeAttr("disabled");
						return;
					}
					
					var file = document.querySelector('#chooseFile');
					var formData = new FormData();
					formData.append("fromFile", file.files[0]);
					formData.append("token", sGet("token"));
					var postParm={
							src:"/mainFrame/trainWeb/plan/importChangePlanApplyDetail",
							data: formData,
							callback: function(data) {
								$(".btn-applychangeplan-ok").removeAttr("disabled");
								if (data["result"] == 'Failed') {
									OpenBigMsgDlg(data["param"]);

								} else if (data["result"] == 'success') {
									//新增有效数据行
									var arrays=JSON.parse(data["param"]);
									for(var i=0;i<arrays.length;i++){
										
										var id = guidGenerator();
										arrays[i]["id"]=id;
								        $("#ApplyChangePlan_listtable").jqGrid("addRowData", id, arrays[i]);
									}
									OpenMsgDlg(""+getLanguage("auto_1474")+"");
								}
								$('#chooseFile').val('');
								$("#uploadList").empty();
							},
							processData : false, // jQuery不要去处理发送的数据
							contentType : false, // jQuery不要去设置Content-Type请求头
							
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
        ApplyChangePlan_tableoper = new ApplyChangePlanTableOper("ApplyChangePlanTable");
        ApplyChangePlan_tableoper.TableHisLog.InitHislogTable("ApplyChangePlan_hislogarea", "ApplyChangePlanhislogtable");
        ApplyChangePlan_tableoper.TableHisLog.resizeHislogTable("ApplyChangePlan_hislogarea", "ApplyChangePlanhislogtable", getClientWidth() - 130);
         

        
    	$("#ApplyChangePlan_listtable").jqGrid(
				{
					 
					datatype : 'local',
					mtype : 'post',
					height : 250,
					width : getContentWidth() - 130,
					shrinkToFit: false,
					
					colNames : [  'id',
						''+getLanguage('auto_2353')+'('+getLanguage('auto_700')+')',//计划编码
							''+getLanguage('auto_2354')+'('+getLanguage('auto_700')+')',//计划名称
							getLanguage('z_0104'),//计划类型
							getLanguage('3000_135')+'('+getLanguage('auto_700')+')',//计划目标--手写
							getLanguage('3000_135'),//计划目标
							getLanguage('3000_135'),//计划目标id
							getLanguage('z_0105'),//计划分类
							getLanguage('z_0105'),//计划分类id
							getLanguage('z_0112'),//上级计划编码
							''+getLanguage('auto_2355')+'',
							''+getLanguage('auto_2356')+'',
							''+getLanguage('auto_2358')+'',
							''+getLanguage('auto_2359')+'',	''+getLanguage('auto_2359')+'id',
							''+getLanguage('auto_2360')+'',
							 ''+getLanguage('auto_2361')+'',
							 ''+getLanguage('auto_2362')+'',
							''+getLanguage('auto_2363')+'',
							''+getLanguage('auto_2364')+'('+getLanguage('auto_2365')+')',
							''+getLanguage('auto_1931')+'/'+getLanguage('auto_2366')+'',
					 ''+getLanguage('auto_2368')+'('+getLanguage('auto_2369')+')',
					 ''+getLanguage('auto_2344')+'',
					 ''+getLanguage('auto_2084')+'',
					 ''+getLanguage('z_0113')+'',
					''+getLanguage('auto_2367')+'',
					'supervisorid', 
					 getLanguage('4000_44'),
					 getLanguage('auto_2669')
					],
					colModel : [
						{
							 
							name : 'id',hidden:true,
							width : 100
						},
						{
						name : 'code',editable:true,  
						width : 150
					},
					{
						name : 'name', editable:true,
						width : 150
					},
					{
						name : 'trainCategory',editable:true, edittype: "select",formatter: "select", editoptions: { value: g_trainCategory }, 
						width : 100
					},
					{
						name : 'newTrainGoal',editable:true,  
						width : 200,
						editable:false, 
						formatter:function(cellvalue, options, rowObject) {
							var bedisabled= "";
							var goalFunc = "onclick=selectGoal(\'"+rowObject.id+"\')";
							if(!ApplyChangePlan_tableoper.canedit)
							{
							   bedisabled= "disabled";
							   goalFunc="";
							}
 							var value =IsNull(cellvalue) ? "": cellvalue;
							return '<div style="position: relative;display: flex;">'+
								'<input type="text" style="width: -webkit-fill-available;" id=\"'+rowObject.id+'_newTrainGoal_temp\" name="newTrainGoal"  value=\"'+value+'\"  '+bedisabled+'></input>'+
								'<span class="input-group-addon " style="cursor: pointer; width: auto;" '+goalFunc +'><i class=" fa fa-search"></i></span>'+
								'</div>';
						}
					},
					{
						name : 'trainGoal',editable:true,hidden:true,
						width : 100
					},
					{
						name : 'trainGoalid',editable:true,hidden:true,
						width : 100
					},
					{
						name : 'classification',editable:true,  
						width : 100
					},
					{
						name : 'classificationid',editable:true,hidden:true,
						width : 100
					},
					{
						name : 'parentCode',editable:true,  
						width : 150
					},
					
					{
						name : 'trainFlock', editable:true,
						width : 150
					},{
						name : 'evaluation', editable:true, edittype: "select",formatter: "select", editoptions: { value: g_evluation }, 
						width : 100
					},		 
					{
						name : 'traintype',editable:true,edittype: "select",formatter: "select", editoptions: { value: g_tyep }, 
						width : 150
					},
					{
						name : 'trainTearcher',editable:true,
						width : 100
					}, {
						name : 'trainTearcherid',editable:true,hidden:true,
						width : 100
					}, 
					{
						name : 'lessonPre', editable:true,
						width : 100
					},
					{
						name : 'start',editable:true,readonly:true,
						width : 150
					} , 
					{
						name : 'end',editable:true,readonly:true,
						width : 150
					}, 
					{
						name : 'studentnumber',editable:true,
						width : 100
					}, 
					{
						name : 'hours',editable:true,
						width : 100
					}, 
					{
						name : 'interOrExterTrain',editable:true,edittype: "select",formatter: "select", editoptions: { value: g_train }, 
						width : 100
					}, 
					{
						name : 'cost',editable:true,
						width : 150
					} , 
					{
						name : 'address',editable:true,
						width : 180
					} , 
					
					{
						name : 'goal',editable:true,hidden:true,
						width : 100
					} , 
					{
						name : 'organizer', editable:true,
						width : 100
					},
					{
						name : 'supervisor',editable:true,
						width : 150
					},
					{
						name : 'supervisorid',editable:true,hidden:true,
						width : 100
					},
					{
						name : 'remark',editable:true,
						width : 150
					},
					{
						name : 'delete',editable:true,
						edittype:'checkbox',
						formatter:"checkbox",
						// formatoptions:{disabled:false},
						width : 100
					}
					// {
					// 	name : 'oper',editable:false,
					// 	width : 150,
					// 	formatter:function(cellvalue, options, rowObject){
  
					// 		var checked= rowObject.delete != undefined && rowObject.delete == 'true' ? "checked='checked'" : "";
					// 		return  "<input type='checkbox' name='myname' rowid='"+rowObject.id+"' "+checked+" onchange='chooseDelete(this)' />";
							 
					// 	}
					
					// }
					],
					viewrecords : true,
					rowList: [],
					pgbuttons: false,
					pginput: false,
					pager : $("#ApplyChangePlan_listtable_nav"),
					sortname: "createTime",
					sortorder: "desc",
					onSelectRow: function (id){
							if(!ApplyChangePlan_tableoper.canedit){
								return;
							}
							var $jqgrid = $("#ApplyChangePlan_listtable")
							$jqgrid.saveRow(lastsel, "false", "clientArray");
						
							$jqgrid.jqGrid("editRow", id, {
								keys: true,
								restoreAfterError: true,
								url: "clientArray",
								aftersavefunc: function (rowid, res) {		                            	
						
									return true;
								}
							});
								lastsel = id;		                         
								$("#" + id + "_evaluation").attr("placeholder", ""+getLanguage("auto_2521")+"");
								
								
								$("#" + id + "_trainTearcher").attr("readonly","readonly").attr("placeholder", ""+getLanguage("0000_clickselect")+"").click(function( ){
								
									const ids = $("#" + id + "_trainTearcherid").val().split("##")
									const names = $("#" + id + "_trainTearcher").val().split(",")

									openMulSelecteTeacher(function(data) { //打开讲师选择对话框窗口
										if(!data){
											$("#" + id + "_trainTearcherid").val('');
											$("#" + id + "_trainTearcher").val('');	
											let arr = {}
											ids.map((val,index)=>{
												names.map((_e,indey)=>{
													if(val!='' && _e!='' && index==indey){
														arr[val]={
															id:val,
															name:_e
														}
													}
												})
											})
											console.log('arr',arr);
											return arr
										}
										$("#" + id + "_trainTearcherid").val('');
										$("#" + id + "_trainTearcher").val('');						
										var param = {
											"data" : JSON.stringify(data)
										};
										var jsonObj='';
										var teachername='';
										$.each(data, function(i,v){		
											teachername +=v.name+",";
											jsonObj  += v.id+"##";
										});									
										$("#" + id + "_trainTearcherid").val(jsonObj);
										$("#" + id + "_trainTearcher").val(teachername);
									});

								});
								
								$("#" + id + "_address").attr("readonly","readonly").attr("placeholder", ""+getLanguage("0000_clickselect")+"").click(function( ){
									OpenselecteTrainArea(function(data){
										$("#" + id + "_address").val(data["name"]);
										
									});
									
								});
								
								var langStr = getLangCode();
								$("#" + id + "_start").attr("placeholder", "yyyy-MM").datepicker({
									changeMonth: true,
									changeYear: true,
									yearRange: "c-70:c+10", showWeek: false,
									startView:1,
									minViewMode:1,
									maxViewMode:1,
									language : langStr === "en" ? "en-US" :  'zh-CN',
									format: "yyyy-mm"
								});
								
								$("#" + id + "_end").attr("placeholder", "yyyy-MM").datepicker({
									changeMonth: true,
									changeYear: true,
									yearRange: "c-70:c+10", showWeek: false,
									startView:1,
									minViewMode:1,
									maxViewMode:1,
									language : langStr === "en" ? "en-US" :  'zh-CN',
									format: "yyyy-mm"
								});  
								
								$("#" + id + "_supervisor").attr("readonly","readonly").attr("placeholder", ""+getLanguage("0000_clickselect")+"").click(function( ){
									
									OpenselecteEmployee(function(data){
											debugger;          			
									if(data.length > 0)
										{ 
										
										var names="";
										var ids="";
										for(var i=0;i<data.length;i++){
											if(names !=""){
												names+=";"+data[i]["name"];
											}else{
												names+= data[i]["name"];
											}
											
											if(ids !=""){
												ids+=";"+data[i]["id"];
											}else{
												ids+=data[i]["id"];
											}
										}
										
											$("#" + id + "_supervisor").val(names);
											$("#" + id + "_supervisorid").val(ids);
										}
									
								});
										
									
								});
								
								$("#" + id + "_trainGoal").attr("readonly","readonly").attr("placeholder", ""+getLanguage("0000_clickselect")+"").click(function( ){
								
								
								OpenselecteTrainGoal(function(data){
			
									if(data != null)
									{ 
										$("#" + id + "_trainGoal").val(data["content"]);
										$("#" + id + "_trainGoalid").val(data["id"]);
									}
										
								});
																	
							});

							$("#" + id + "_classification").attr("readonly","readonly").attr("placeholder", ""+getLanguage("0000_clickselect")+"").click(function( ){
								
							

							OpenselectCommonTree(function(data) {

								if(data != null)
									{
										$("#" + id + "_classification").val(data["name"]);
										$("#" + id + "_classificationid").val(data["id"]);
									}
								}, {
								"url" : "/mainFrame/trainWeb/queryTypeTree",
								"rootid" : "trainPlanClassificationRoot"
							});	 
																	
							});
		
					},
					multiselect : true,
					loadComplete : function() {
						var table = this;
						setTimeout(function() {
							updatePagerIcons(table);
						}, 0);
					},
					
				},"ApplyChangePlan_listtable_cache");
		$("#ApplyChangePlan_listtable")
		.jqGrid(
				
				'navGrid',
				"#ApplyChangePlan_listtable_nav",
				{ //navbar options
					edit : false,
					editicon : 'ace-icon fa fa-pencil blue',
					add : false,
					addicon : 'ace-icon fa fa-plus-circle purple',
					search : false,
					editfunc : function() {
						 
					},
					addfunc : function() { 
						TryAddNewRow("ApplyChangePlan_listtable", "id");
					},
					del : true,
					delfunc : function() {
						var $jqgried = $("#ApplyChangePlan_listtable");
						var selectid = $jqgried.jqGrid('getGridParam',
									'selarrrow');
						if (selectid.length == 0) {
								return;
							} 			
							OpenConfirmDlg(""+getLanguage("auto_1538")+"?", function() {
								
							   var ids = $jqgried.jqGrid('getGridParam', 'selarrrow');//支持多选
								var v;
								for(var i=ids.length-1;i>=0;i--){		
								 
										var v=ids[i];
										var rowData = $jqgried.jqGrid('getRowData',v);
										$jqgried.jqGrid("delRowData", v);	 
									};							
							});
					},
					delicon : 'ace-icon fa fa-trash-o red',
					refresh : false,
					refreshicon : 'ace-icon fa fa-refresh green'
				});
				setJqgridWidthAutoAttr("ApplyChangePlan_listtable", "ApplyChangePlan_listtable_nav");

		$.contextMenu({
			trigger : 'left',
			selector : '#addRowBtn',

			build : function($trigger, e) {
				
				var itemsAry = {};
				itemsAry["_1"] = {
					name : ""+getLanguage("z_0187")+"",
					icon : "sendemail"
				};
				itemsAry["_2"] = {
					name : ""+getLanguage("z_0188")+"",
					icon : "sendemail"
				};

				return {
					callback : function(key, options) {
						
						if(!ApplyChangePlan_tableoper.canedit)
						{
							OpenMsgDlg(""+getLanguage("0000_permission")+"");
							return;
						}
							
						if (key == "_2") {//新建
							TryAddNewRow("ApplyChangePlan_listtable", "id");
						}
						if (key == "_1") {//从计划内选择
							if(IsNull($("#ApplyChangePlan_ProjectNameid").val())){
								OpenMsgDlg(getLanguage("z_0125"));
								return;
							}
							OpenselecteTrainPaln(function(data){
																				
				
								if(data.mgrstate == '1'){
									OpenMsgDlg(getLanguage("auto_2353")+":"+data.code+","+ getLanguage("auto_2354")+":"+data.name+","+getLanguage("z_0190"));
									return;
								}


								//转化数据格式
								data.newTrainGoal=data.goal;
								data.trainTearcherid=data.teacherIds;
								//判断行id是否存在
								if(!IsNull($("#ApplyChangePlan_listtable").jqGrid("getRowData", data.id).id)){
									OpenMsgDlg(getLanguage("auto_1462"));
									return;
								}


								$("#ApplyChangePlan_listtable").jqGrid("addRowData", data.id, data);


							},{"parentId":$("#ApplyChangePlan_ProjectNameid").val(),"tablePlanType" :"plan"})
						}
						
					},
					items : itemsAry

				};
			
			}
		});



        ApplyChangePlan_tableoper.init();
      
	};

	var lastsel = null;
   
    var g_ApplyChangePlanInit_IsInit = false;
    function openApplyChangePlanDlgInner(option) {

        if (!g_ApplyChangePlanInit_IsInit) {
            g_ApplyChangePlanInit_IsInit = true;
            ApplyChangePlanInit();
		}
        
        option["tabletype"] = "ApplyChangePlanTable";

		ApplyChangePlan_tableoper.open(option);
		
    }
	function openLocalFile() {
		 $("#chooseFile").trigger("click");			
	}

    function ApplyChangePlanTableOper(tableoperdlgid) {
    	this.baseTaleconstruct = SimpleTableOper;

    	this.baseTaleconstruct(tableoperdlgid);
    	delete this.baseTaleconstruct;
    	this.preViewCallback = null;
    	var tableoper = this;
    	var that = this;
    	this.fieldvaludchange = function (id) {
			 
    	}

    	this.initctrlstateinner = function (data) {
    		var that = this;

    		 ApplyChangePlan_tableoper.canedit = false;
    	 

    		 $("#add_ApplyChangePlan_listtable").hide();
    		 $("#del_ApplyChangePlan_listtable").hide();



    	 {


    			$.each(data["canedit"], function (index, value) {
    				if ("ApplyChangePlan_listtable" == value["ctrlid"]) {
    					 ApplyChangePlan_tableoper.canedit = true;
    					//  $("#add_ApplyChangePlan_listtable").show();
    		    		 $("#del_ApplyChangePlan_listtable").show();

    				}


    			});

    		}

    	}
    	
    	
    	this.getApplyEmployeeCtrlID = function () {
    		return "ApplyChangePlan_ApplyEmployeeName";
    	}
    	//申请部门ID

    	
    	this.getApplyDepCtrlID = function () {
    		return "ApplyChangePlan_ApplyDepName";
    	}



    	this.dataIsVaild = function() {
    	   
    	   var $jqgrid = $("#ApplyChangePlan_listtable");
    	   if(IsNull($jqgrid.attr("canedit")) ||  $jqgrid.attr("canedit") != 'true'){//不可编辑，不做判断列表是否为空
				return true;
			}
    	   
    	   
 		   var ids = $jqgrid.jqGrid('getDataIDs');   		
 		   
 		   if(ids.length  == 0){
 			   OpenMsgDlg(""+getLanguage("auto_1602")+"");
 			   return false;
			}
			
			if(JSON.parse(that.getTabledata().items).length<=0){
			   OpenMsgDlg(getLanguage('x_0672'));
 			   return false;
			}
 		   
    	   
 		   var isVaild=true;
 		   var row=1;//行数
 		   var error="";//错误提示
			$.each(ids, function (index, value) {		
				var rowError="";
		       if ($("#jqg_ApplyChangePlan_listtable_" + value).prop("checked")) {//取消选中
		    		$jqgrid.jqGrid("setSelection", value, false);		
				}  
		       //  $jqgrid.restoreRow(value);//取消编辑状态
		       $jqgrid.saveRow(value, "false", "clientArray");
		       
			 var rowdata = $jqgrid.jqGrid('getRowData', value);

			 if( IsNull(rowdata["code"] )){//必填项
				 isVaild=false;
				 rowError +=""+getLanguage("auto_1451")+""+row+""+getLanguage("auto_2522")+"<span style='color:#FF0000;font-weight:bold;'>"+getLanguage("auto_2353")+"</span>"+getLanguage("auto_2523")+"";
			 }

		 
			 if( IsNull(rowdata["name"] )){//必填项
				 isVaild=false;
				 rowError +=""+getLanguage("auto_1451")+""+row+""+getLanguage("auto_2522")+"<span style='color:#FF0000;font-weight:bold;'>"+getLanguage("auto_2354")+"</span>"+getLanguage("auto_2523")+"";
			 }

			 if( IsNull($("#"+rowdata.id+"_newTrainGoal_temp").val())){//培训目标必填项
				 isVaild=false;
				 rowError +=""+getLanguage("auto_1451")+""+row+""+getLanguage("auto_2522")+"<span style='color:#FF0000;font-weight:bold;'>"+getLanguage("3000_135")+"</span>"+getLanguage("auto_2523")+"";
			 }
			 


			//  if( IsNull(rowdata["trainCategory"] )){//必填项 计划类型
			// 	 isVaild=false;
			// 	 rowError +=""+getLanguage("auto_1451")+""+row+""+getLanguage("auto_2522")+"<span style='color:#FF0000;font-weight:bold;'>"+getLanguage("z_0104")+"</span>"+getLanguage("auto_2523")+"";
			//  }

			 var reg=/^-?[0-9]\d*$/; //由 0-9开头 的正则表达式
			 
			  if(!IsNull(rowdata["evaluation"]) && !RegExp(reg).test(rowdata["evaluation"])){
			    	 isVaild=false;
			    	 rowError +=""+getLanguage("auto_1451")+""+row+""+getLanguage("auto_2524")+"<span style='color:#FF0000;font-weight:bold;'>"+getLanguage("auto_2356")+"</span>"+getLanguage("auto_2525")+"";
			     }	
			 
			 
			 //培训人数
		     if(!IsNull(rowdata["studentnumber"]) && !RegExp(reg).test(rowdata["studentnumber"])){
		    	 isVaild=false;
		    	 rowError +=""+getLanguage("auto_1451")+""+row+""+getLanguage("auto_2524")+"<span style='color:#FF0000;font-weight:bold;'>"+getLanguage("auto_2363")+"</span>"+getLanguage("auto_2525")+"";
		     }		
		     var regnum="^\\d+(\\.\\d+)?$";
		     
		 
		     
			 //培训费用
			 if(!IsNull(rowdata["cost"]) && !RegExp(regnum).test(rowdata["cost"])){
		         isVaild=false;
		         rowError +=""+getLanguage("auto_1451")+""+row+""+getLanguage("auto_2526")+"<span style='color:#FF0000;font-weight:bold;'>"+getLanguage("auto_2368")+"</span>"+getLanguage("auto_2525")+"";
		     }		
			 

			 if(!IsNull(rowdata["hours"]) && !RegExp(regnum).test(rowdata["hours"])){
		         isVaild=false;
		         rowError +=""+getLanguage("auto_1451")+""+row+""+getLanguage("auto_2526")+"<span style='color:#FF0000;font-weight:bold;'>"+getLanguage("auto_2364")+"</span>"+getLanguage("auto_2525")+"";
		     }		
			 //计划开始日期和计划结束日期
			 var startDate=rowdata["start"];
			 var endDate=rowdata["end"];
			  if(!IsNull(startDate) &&!IsNull(endDate) && (new Date(Date.parse(startDate.replace("-", "/"))) > new Date(Date.parse(endDate.replace("-", "/"))))){
		         isVaild=false;
		         rowError +=""+getLanguage("auto_1451")+""+row+""+getLanguage("auto_2522")+"<span style='color:#FF0000;font-weight:bold;'>"+getLanguage("auto_2362")+"</span>"+getLanguage("auto_2527")+"<span style='color:#FF0000;font-weight:bold;'>"+getLanguage("auto_2361")+"</span>"+getLanguage("auto_2525")+"";
			 }	
			 
			 //判断实施状态和关联的培训拆解计划数目
			//  if(rowdata.mgrstate == '1'){
			// 	isVaild=false;
		    //     rowError +=""+getLanguage("auto_1451")+""+row+""+getLanguage("auto_2522")+"<span style='color:#FF0000;font-weight:bold;'>"+getLanguage("z_0190")+"</span>";
			//  }

			//  if(!IsNull(rowdata.impPlanNum)){ 
			// 	isVaild=false;
		    //     rowError +=""+getLanguage("auto_1451")+""+row+""+getLanguage("auto_2522")+"<span style='color:#FF0000;font-weight:bold;'>"+getLanguage("z_0190")+"</span>";
			
			//  }



			  if(!IsNull(rowError)){
				  error+=rowError+"<br>";
			  }
			 row++;
			});		

			if(isVaild){
				return true;
			}else{
				//弹出对话框，错误提示信息
				OpenBigMsgDlg(error);
				return false;
			}
    		
    	}

    	this.getInitTimeID = function () {
    		return "ApplyChangePlan_InitData";
    	}

    	 

    	this.otherresize = function () {

    	}


    	this.canCloseDlg = function () {
    		 
    		return false;
    	}
    	this.gethislogparentid = function () {
    		return "ApplyChangePlan_hislogarea";
    	}
    	this.gethislogtableid = function () {
    		return "ApplyChangePlanhislogtable";
    	}

    	this.checkotherdata = function () { 
    	}
  
    	this.getTabledata = function () { 
				var $jqgrid = $("#ApplyChangePlan_listtable")

				$jqgrid.saveRow(lastsel, "false", "clientArray");
			var rows = [];
			
			var ids = $jqgrid.jqGrid('getDataIDs');
						
			$.each(ids, function (index, value) {
				
				var rowdata = $jqgrid.jqGrid('getRowData', value);
				if(!IsNull(rowdata["name"]) && rowdata["delete"]!=='Yes'){
					rowdata['newTrainGoal']=$("#"+rowdata.id+"_newTrainGoal_temp").val();
					rows.push(rowdata);	
				}
					
			});
			var data = { 
					"ApplyEmployeeid":$("#ApplyChangePlan_ApplyEmployeeid").val( ), 
					"items":JSON.stringify(rows),
					"remark": $("#ApplyChangePlan_TextBox_Reason").val() ,
					"projectid": $("#ApplyChangePlan_ProjectNameid").val(),
					"needReview": $("#ApplyChangePlan_NeedReview").val(),    			 
			};
			
			if($("#ApplyChangePlan_NeedReview").val() === '0'){//不需要审核
				data["NOEMPLOYEE"]="true";
			}

			return data;

    		
		}
		


    	this.getEmployeeID = function () {

    		return "ApplyChangePlan_EmployeeName";
    	}

    	this.getDepNameID = function () {

    		return "ApplyChangePlan_DepName";
    	}


    	this.clearTable = function () {
			
    		$("#ApplyChangePlan_ApplyEmployee").val(getEmployeeName());
			$("#ApplyChangePlan_ApplyEmployeeid").val(getEmployeeId());
			$("#ApplyChangePlan_ProjectName").val(""),
			$("#ApplyChangePlan_ProjectNameid").val(""),
			$("#ApplyChangePlan_NeedReview").val("1"),
			
        
    		this.clearoperbutton();
    	 
    	}

	 

    	this.resizeDlg = function () {
    		$("#" + this.ID).dialog("option", "width", getClientWidth() - 100); 

    		$('#ApplyChangePlan_listtable').setGridWidth(getClientWidth() - 140);

    		ApplyChangePlan_tableoper.TableHisLog.resizeHislogTable("ApplyChangePlanhislogarea", "ApplyChangePlanhislogtable", getClientWidth() - 140);
    		 

    	}
    	this.getVaildGroupName = function () {
    		return "ApplyChangePlan_needcheck";
    	}
    	//设置表单数据

    	this.getCreateEmployeeID = function () {

    		return "ApplyChangePlan_EmployeeName";
    	}

    	this.getCreateEmployeeDepID = function () {
    		return "ApplyChangePlan_DepName";
    	}
    	this.getEmployeeHiddenID = function () {

    		return "ApplyChangePlan_EmployeeNameid";
    	}

		this.InitTableInner=function(data){ 
			
	
		}
		
		this.InitMenuState = function (data) { 
    	}
		
		this.getMenuItem = function () { 

    	}
		
		this.MenuSelectCallback = function (selectmenuid) { 
		}
    	this.InitTable = function (data) {

    		$("#" + this.getCreateEmployeeID()).val(data["creater"]);
    		$("#" + this.getCreateEmployeeDepID()).val(data["createdep"]);
    		$("#" + this.getInitTimeID()).val(data["inittimie"]);
 			 
			$("#ApplyChangePlan_ProjectName").val(data["projectName"]);
			$("#ApplyChangePlan_ProjectNameid").val(data["projectid"]);

			$("#ApplyChangePlan_NeedReview").val(data["needReview"]);    		 
    		 
    		$("#ApplyChangePlan_TextBox_Reason").val(data["remark"]);
    		
    		$("#ApplyChangePlan_ApplyEmployee").val(data["ApplyEmployee"]);
			$("#ApplyChangePlan_ApplyEmployeeid").val(data["ApplyEmployeeid"]);

			var $jqgrid = $('#ApplyChangePlan_listtable');
			$jqgrid.jqGrid("clearGridData");

				 
	        $jqgrid.jqGrid("addRowData",  "id" , eval(data["items"]));

        
    		this.InitTableInner(data);   		

    		 
    	}

    }

	function selectGoal(id){
		OpenselecteTrainGoal(function(data){
			 
			if(data != null)
			{ 

				var content="";
				if(data.title){
					content += getLanguage("auto_964") +":" + data.title +";";
				}
				if(data.content){
					content += getLanguage("auto_2349") +":" + data.content +";";
				}
				if(data.standard){
					content += getLanguage("auto_2350") +":" +data.standard +";";
				}
				if(data.condition){
					content += getLanguage("auto_2351") +":" +data.condition +";";
				}
				if(data.remark){
					content += getLanguage("4000_44") +":" +data.remark +";";
				}


				$("#" + id + "_newTrainGoal_temp").val(content);
			}
					
		});
	}

</script>
