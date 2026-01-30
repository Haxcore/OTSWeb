<%@ page language="java" contentType="text/html; charset=utf-8"
	pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
 <script type="text/javascript"   src="/mainFrame/commonResource/table/tableoper.js?v=<spring:message code='jsVersion'/>"  ></script>
<div id="ApplyChangeImpPlanTable" title="<spring:message code='ApplyChangeImpPlanTable'/>" style="display: none">
    
        <div>
            <fieldset style="width: 100%; margin: 0px; padding: 0px; border-width: 0px !important">
                <legend ><span id="ApplyChangeImpPlanTable_title"></span><span class="TableNo"></span>
                <span class="hasBalance"></span></legend>
                <table cellspacing="5px" style="width: 100%;  border-collapse: separate !important;    border-spacing: 5px;  ">
                    <tr>
                        <td style="width: 60px">
                            <span><spring:message code="auto_1517"/>:</span>
                        </td>
                        <td>
                            <input id="ApplyChangeImpPlan_EmployeeName" type="text" class="TextBoxStyle" readonly="readonly" />
                            <input id="ApplyChangeImpPlan_EmployeeNameid" type="hidden" class="TextBoxStyle" />
                        </td>
                            <span><spring:message code="auto_1521"/>:</span>
                        <td style="width: 140px">
                        </td>
                        <td>
                            <input id="ApplyChangeImpPlan_DepName" type="text" class="TextBoxStyle" readonly="readonly" />
                        </td>
                        <td style="width: 100px">
                            <span><spring:message code="auto_1522"/>:</span>
                        </td>
                        <td>
                            <input id="ApplyChangeImpPlan_InitData" type="text" class="TextBoxStyle" readonly="readonly" />
                        </td>
                    </tr>
                     

					<tr>
						<td>
					
							<spring:message code="auto_1518" />
					
						</td>
						<td>
					
							<input id="ApplyChangeImpPlan_ApplyEmployee" name="ApplyChangeImpPlan_ApplyEmployee" type="text" class="TextBoxStyle"
								placeholder="<spring:message code='0000_clickselect'/>"/>
							<input id="ApplyChangeImpPlan_ApplyEmployeeid" type="text" class="TextBoxStyle" style="display:none" />			
					
						</td>
					
					
						
					
					</tr>
				                   
                    <tr>
                        <td style="width: 60px">
                            <spring:message code="auto_1600"/>
                        </td>
                        <td colspan="7">
                            <textarea id="ApplyChangeImpPlan_TextBox_Reason" rows="2" cols="76" class="  tablecell"
                                style="width: 95%"></textarea>
                        </td>
                    </tr>
                    
                    
                </table>
                <div class="form-inline">
                       <p class="hightlight" style="margin-bottom: 5px">
                  		  <spring:message code="auto_2518"/>:
						</p>
						<button  type='button'  id="addImpPlanRowBtn" class="btn btn-primary btn-sm" ><spring:message code="3000_43"/></button> 
	                   <!-- <button  type='button'  id="import" class="btn btn-primary btn-sm"><spring:message code="auto_1525"/></button>  -->
                </div>

                <table id="ApplyChangeImpPlan_listtable">
                </table>
                <div id="ApplyChangeImpPlan_listtable_nav">
                </div>
                <div style="display: block; height: 10px;">
                </div>
              
            </fieldset>
        </div>
        <div style="padding-top: 5px">
            <fieldset class="hislogarea" id="ApplyChangeImpPlan_hislogarea" style="width: 100%;
                margin: 0px; padding: 0px; border-width: 0px !important">
             

                       <button  type='button'  id="toggle_ApplyChangeImpPlan__hislog" class="btn btn-primary btn-sm">  <spring:message code="auto_1601"/> </button> 
                <div style="width:100%; height:100%; display:none" id="assess_ApplyChangeImpPlan_content">
                    <table class="hislogtable" border="0" cellspacing="0" cellpadding="0" width="100%"></table>
                </div>


            </fieldset>
        </div>
  		<div id="trainPlan_import" style="display: none">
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
													<p data-v-cbc705a8=""><spring:message code="z_0175"/></p>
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
													<p data-v-cbc705a8=""><spring:message code="z_0176"/>xls<spring:message code="auto_1529"/>xlsx<spring:message code="auto_1530"/></p>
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

 

    var ApplyChangeImpPlan_tableoper = null;
  
    
    function ApplyChangeImpPlanInit() {

    	    	
        initOperArea("ApplyChangeImpPlan_hislogarea");
		
        $("#toggle_ApplyChangeImpPlan__hislog").click(function (e) {
             $("#assess_ApplyChangeImpPlan_content").toggle();
             
            if ($("#toggle_ApplyChangeImpPlan__hislog").hasClass("ui-icon-triangle-1-s")) {

                $("#toggle_ApplyChangeImpPlan__hislog").removeClass("ui-icon-triangle-1-s");
                $("#toggle_ApplyChangeImpPlan__hislog").addClass("ui-icon-triangle-1-n")
            }
            else if ($("#toggle_ApplyChangeImpPlan__hislog").hasClass("ui-icon-triangle-1-n")) {
                $("#toggle_ApplyChangeImpPlan__hislog").removeClass("ui-icon-triangle-1-n");
                $("#toggle_ApplyChangeImpPlan__hislog").addClass("ui-icon-triangle-1-s")
            }
            return false;
		});
		$("#addImpPlanRowBtn").click(function(){
			if(!ApplyChangeImpPlan_tableoper.canedit)
        	{
        		OpenMsgDlg(""+getLanguage("0000_permission")+"");
        		return;
			}

			OpenselecteTrainImpPaln(function(data){
				
				if(data.mgrstate == '1'){
					OpenMsgDlg(getLanguage("z_0120")+":"+data.item+"("+getLanguage("auto_2353")+":"+data.planCode+","+ getLanguage("z_0118")+":"+data.plan+")"+getLanguage("z_0190"));
					return;
				}
			
				//判断行id是否存在
				if(!IsNull($("#ApplyChangeImpPlan_listtable").jqGrid("getRowData", data.id).id)){
					OpenMsgDlg(getLanguage("auto_1462"));
					return;
				}

				$("#ApplyChangeImpPlan_listtable").jqGrid("addRowData", data.id, data);
			});
			
		});

        $("#import").click(function(){
        	
        	if(!ApplyChangeImpPlan_tableoper.canedit)
        	{
        		OpenMsgDlg(""+getLanguage("0000_permission")+"");
        		return;
        	}
        	$('#chooseFile').val('');
    		$("#uploadList").empty();
    		$("#trainPlan_import").dialog("open");
        });
   	 	$("#alinkdownModule").click(function() {
			$("#alinkdownModule").attr('href',"/mainFrame/trainWeb/plan/downloadImpleApplyDetailModule");			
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
        $("#trainPlan_import").dialog({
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
				"class" : "btn btn-primary btn-minier btn-applychangeimpplan-ok",
				click : function() { 
					$(".btn-applychangeimpplan-ok").attr("disabled",true);
					if (IsNull($('#chooseFile').val())) {
						OpenMsgDlg(""+getLanguage("auto_1539")+"");
						$(".btn-applychangeimpplan-ok").removeAttr("disabled");
						return;
					}
					
					var file = document.querySelector('#chooseFile');
					var formData = new FormData();
					formData.append("fromFile", file.files[0]);
					formData.append("token", sGet("token"));
					
					var postParm={
							src:"/mainFrame/trainWeb/plan/importImplePlanApplyDetail",
							data: formData,
							callback: function(data) {
								$(".btn-applychangeimpplan-ok").removeAttr("disabled");
								if (data["result"] == 'Failed') {
									OpenBigMsgDlg(data["param"]);

								} else if (data["result"] == 'success') {
									//新增有效数据行
									var arrays=JSON.parse(data["param"]);
									for(var i=0;i<arrays.length;i++){
										
										var id = guidGenerator();
										arrays[i]["id"]=id;
								        $("#ApplyChangeImpPlan_listtable").jqGrid("addRowData", id, arrays[i]);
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
        ApplyChangeImpPlan_tableoper = new ApplyChangeImpPlanTableOper("ApplyChangeImpPlanTable");
        ApplyChangeImpPlan_tableoper.TableHisLog.InitHislogTable("ApplyChangeImpPlan_hislogarea", "ApplyChangeImpPlanhislogtable");
        ApplyChangeImpPlan_tableoper.TableHisLog.resizeHislogTable("ApplyChangeImpPlan_hislogarea", "ApplyChangeImpPlanhislogtable", getClientWidth() - 130);
         

        
    	$("#ApplyChangeImpPlan_listtable").jqGrid(
				{
					 
					datatype : 'local',
					mtype : 'post',
					height : 250,
					width : getContentWidth() - 130,
					shrinkToFit: false,
					
					colNames : [  
						'id',
						getLanguage("z_0119")+'('+getLanguage('auto_700')+')',
						'projectid',
						getLanguage("z_0118")+'('+getLanguage('auto_700')+')',
						'planid',
						getLanguage("z_0120"),
						getLanguage("z_0121"),
						'implementerids',
						getLanguage('z_0122'),
						'traineeids',
						getLanguage('z_0284'),
						'traineedepids',
						getLanguage('z_0123'),
						getLanguage('4000_44'),
						getLanguage('auto_2669'),
					 ],
					colModel : [
						{
							name : 'id',
							editable:true,  
							hidden:true,
 						},
						{
							name : 'project',
							editable:true,  
							width : 150
						},
						{
							name : 'projectid',
							editable:true,  
							hidden:true,
						},
						{
							name : 'plan',
							editable:true,  
							width : 150
						},
						{
							name : 'planid',
							editable:true,  
							hidden:true,
						},
						{
							name : 'item',
							editable:true,  
							width : 150
						},
						{
							name : 'implementer',
							editable:true,  
							width : 150
						},
						{
							name : 'implementerids', 
							editable:true,  
							hidden:true,
						},
						{
							name : 'trainee',
							editable:true,  
							width : 150
						},
						{
							name : 'traineeids', 
							editable:true,  
							hidden:true,
						},
						{
							name : 'traineedep', 
							editable:true,  
 						},
						{
							name : 'traineedepids', 
							editable:true,  
							hidden:true,
						},
						{
							name : 'schedule',
							editable:true,  
							width : 150
						},
						{
							name : 'remark',
							editable:true,  
							width : 200
						},
						{
						name : 'delete',editable:true,
						edittype:'checkbox',
						formatter:"checkbox",
						// formatoptions:{disabled:false},
						width : 100
						}
				 
				   
					],
					viewrecords : true,
					 rowList: [],
			            pgbuttons: false,
			            pginput: false,
					pager : $("#ApplyChangeImpPlan_listtable_nav"),
					   sortname: "createTime",
		                sortorder: "desc",
		                onSelectRow: function (id){
		                        if(!ApplyChangeImpPlan_tableoper.canedit){
		                        	return;
								}
		                        var $jqgrid = $("#ApplyChangeImpPlan_listtable")
		                        $jqgrid.saveRow(lastsel, "false", "clientArray");
		                       // TryAddNewRow("ApplyChangeImpPlan_listtable", "code");
		                        $jqgrid.jqGrid("editRow", id, {
		                            keys: true,
									restoreAfterError: true,
									url: "clientArray",
		                            aftersavefunc: function (rowid, res) {		                            	
		                                //TryAddNewRow("ApplyChangeImpPlan_listtable", "code");
		                                return true;
		                            }
		                        });
		                         lastsel = id;		                         		                         
		                         
		                         $("#" + id + "_project").attr("readonly","readonly").attr("placeholder", getLanguage("0000_clickselect")).click(function( ){
		                        	
									openSelecteTrainPlanInTableDlg(function(data){
										$("#" + id + "_project").val(data["trainPlanName"]);
										var beforeId=$("#" + id + "_projectid").val();
										$("#" + id + "_projectid").val(data["trainPlanId"]);

										if( beforeId != data["trainPlanId"]){//培训计划变化，清空培训项目的信息

											$("#" + id + "_plan").val("");
											$("#" + id + "_planid").val("");
										}									
									})
			                        	 
								 });

								 $("#" + id + "_plan").attr("readonly","readonly").attr("placeholder", getLanguage("0000_clickselect")).click(function( ){
									
									if(IsNull($("#" + id + "_projectid").val())){
										OpenMsgDlg(getLanguage("z_0125"));
										return;
									}

									OpenselecteTrainPaln(function(data){
																				
										$("#" + id + "_plan").val(data["name"]);
										$("#" + id + "_planid").val(data["id"]);
										$("#" + id + "_item").val(data["name"]);

									},{"parentId":$("#" + id + "_projectid").val(),"tablePlanType" :"plan"})
								 });
								//  if(IsNull($("#" + id + "_item").val())){
								// 	$("#" + id + "_item").val(getLanguage("z_0118"));
								//  }

								 $("#" + id + "_implementer").attr("readonly","readonly").attr("placeholder", getLanguage("0000_clickselect")).click(function( ){
									OpenselecteEmployee(function(data) {
										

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
		                     				
		                     				 $("#" + id + "_implementer").val(names);
			                        		 $("#" + id + "_implementerids").val(ids);
		                     				}
		                     			
		                      
									});

								});

								$("#" + id + "_trainee").attr("readonly","readonly").attr("placeholder", getLanguage("0000_clickselect")).click(function( ){

									OpenselecteEmployee(function(data) {
										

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
		                     				
		                     				 $("#" + id + "_trainee").val(names);
			                        		 $("#" + id + "_traineeids").val(ids);
		                     				}
		                     			
		                      
									});
										 

								});


								$("#" + id + "_traineedep").attr("readonly","readonly").attr("placeholder", getLanguage("0000_clickselect")).click(function( ){

									OpenSelecteMulDep(function(data) {
										if(data.length > 0)
										{ 
											
											var names="";
											var ids="";
											for(var i=0;i<data.length;i++){
												if(names !=""){
													names+=";"+data[i]["value"];
												}else{
													names+= data[i]["value"];
												}
												
												if(ids !=""){
													ids+=";"+data[i]["id"];
												}else{
													ids+=data[i]["id"];
												}
											}
											
											$("#" + id + "_traineedep").val(names);
											$("#" + id + "_traineedepids").val(ids);
											}
										
									});


								});

								$("#" + id + "_schedule").attr("readonly","readonly").attr("placeholder", getLanguage("0000_clickselect")).click(function( ){

									openSelecteCronsTask(function(data){
										if(!IsNull(data))
										{ 
 											$("#" + id + "_schedule").val(data);
										}
									},$("#" + id + "_schedule").val())
								});
								 
								 
		                         
		                    },
					multiselect : true,
					loadComplete : function() {
						var table = this;
						setTimeout(function() {
							updatePagerIcons(table);
						}, 0);
					}
				},"ApplyChangeImpPlan_listtable_cache");
		$("#ApplyChangeImpPlan_listtable")
				.jqGrid(
						
						'navGrid',
						"#ApplyChangeImpPlan_listtable_nav",
						{ //navbar options
							edit : false,
							editicon : 'ace-icon fa fa-pencil blue',
							add : false,
							addicon : 'ace-icon fa fa-plus-circle purple',
							search : false,
							editfunc : function() {
								
							},
							addfunc : function() {
								TryAddNewRow("ApplyChangeImpPlan_listtable", "id");
							},
							del : true,
							delfunc : function() {
								var $jqgried = $("#ApplyChangeImpPlan_listtable");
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
		setJqgridWidthAutoAttr("ApplyChangeImpPlan_listtable", "ApplyChangeImpPlan_listtable_nav");

        ApplyChangeImpPlan_tableoper.init();
      
    };
 var lastsel = null;
   
    var g_ApplyChangeImpPlanInit_IsInit = false;
    function openApplyChangeImpPlanDlgInner(option) {

        if (!g_ApplyChangeImpPlanInit_IsInit) {
            g_ApplyChangeImpPlanInit_IsInit = true;
            ApplyChangeImpPlanInit();
		}
        
        option["tabletype"] = "ApplyChangeImpPlanTable";

        ApplyChangeImpPlan_tableoper.open(option);

    }
	function openLocalFile() {
		 $("#chooseFile").trigger("click");			
		}
    function ApplyChangeImpPlanTableOper(tableoperdlgid) {
    	this.baseTaleconstruct = SimpleTableOper;

    	this.baseTaleconstruct(tableoperdlgid);
    	delete this.baseTaleconstruct;
    	this.preViewCallback = null;
    	var tableoper = this;
    	var that = this;
    	this.fieldvaludchange = function (id) {
			if(id == 'ApplyChangeImpPlan_DepType'){
            }
    	}

    	this.initctrlstateinner = function (data) {
    		var that = this;

    		 ApplyChangeImpPlan_tableoper.canedit = false;
    	 

    		 $("#add_ApplyChangeImpPlan_listtable").hide();
    		 $("#del_ApplyChangeImpPlan_listtable").hide();



    	 {


    			$.each(data["canedit"], function (index, value) {
    				if ("ApplyChangeImpPlan_listtable" == value["ctrlid"]) {
    					 ApplyChangeImpPlan_tableoper.canedit = true;
    					//  $("#add_ApplyChangeImpPlan_listtable").show();
    		    		 $("#del_ApplyChangeImpPlan_listtable").show();

    				}


    			});

    		}

    	}
    	
    	
    	this.getApplyEmployeeCtrlID = function () {
    		return "ApplyChangeImpPlan_ApplyEmployeeName";
    	}
    	//申请部门ID

    	
    	this.getApplyDepCtrlID = function () {
    		return "ApplyChangeImpPlan_ApplyDepName";
    	}



    	this.dataIsVaild = function()
    	{
    	   //debugger;
    	   
    	   var $jqgrid = $("#ApplyChangeImpPlan_listtable");
    	   if(IsNull($jqgrid.attr("canedit")) ||  $jqgrid.attr("canedit") != 'true'){//不可编辑，不做判断列表是否为空
				return true;
			}
    	   
    	   
 		   var ids = $jqgrid.jqGrid('getDataIDs');   		
 		   
 		   if(ids.length  == 0){
 			  OpenMsgDlg(getLanguage("auto_1602"));
 			   return false;
 		   }
 		   
    	   
 		   var isVaild=true;
 		   var row=1;//行数
 		   var error="";//错误提示
			$.each(ids, function (index, value) {		
				var rowError="";
		       if ($("#jqg_ApplyChangeImpPlan_listtable_" + value).prop("checked")) {//取消选中
		    		$jqgrid.jqGrid("setSelection", value, false);		
				}  

		       $jqgrid.saveRow(value, "false", "clientArray");
		       
				var rowdata = $jqgrid.jqGrid('getRowData', value);


				if( IsNull(rowdata["projectid"] )){//必填项
					isVaild=false;
					rowError +=""+getLanguage("auto_1451")+""+row+""+getLanguage("auto_2522")+"<span style='color:#FF0000;font-weight:bold;'>"+getLanguage("z_0119")+"</span>"+getLanguage("auto_2523")+"";
				}


				if( IsNull(rowdata["planid"] )){//必填项
					isVaild=false;
					rowError +=""+getLanguage("auto_1451")+""+row+""+getLanguage("auto_2522")+"<span style='color:#FF0000;font-weight:bold;'>"+getLanguage("z_0118")+"</span>"+getLanguage("auto_2523")+"";
				}

			
				
			  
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
    		return "ApplyChangeImpPlan_InitData";
    	}

    	this.otherresize = function () {

    	}


    	this.canCloseDlg = function () {
    		 
    		return false;
    	}
    	this.gethislogparentid = function () {
    		return "ApplyChangeImpPlan_hislogarea";
    	}
    	this.gethislogtableid = function () {
    		return "ApplyChangeImpPlanhislogtable";
    	}

    	this.checkotherdata = function () { 
    	}
  
      	this.getTabledata = function () { 
			var $jqgrid = $("#ApplyChangeImpPlan_listtable")
			$jqgrid.saveRow(lastsel, "false", "clientArray");
    		var rows = [];  		
    		var ids = $jqgrid.jqGrid('getDataIDs');
			$.each(ids, function (index, value) {
				
				var rowdata = $jqgrid.jqGrid('getRowData', value);
				if(!IsNull(rowdata["projectid"])){
					rows.push(rowdata);	
				}
					
			});
		
    		var data = { 
            		"ApplyEmployeeid":$("#ApplyChangeImpPlan_ApplyEmployeeid").val( ), 
            		"items":JSON.stringify(rows),
    			    "remark": $("#ApplyChangeImpPlan_TextBox_Reason").val() ,   			 
			};
			
			return data;

    		
		}
		


    	this.getEmployeeID = function () {

    		return "ApplyChangeImpPlan_EmployeeName";
    	}

    	this.getDepNameID = function () {

    		return "ApplyChangeImpPlan_DepName";
    	}


    	this.clearTable = function () {
			
    		$("#ApplyChangeImpPlan_ApplyEmployee").val(getEmployeeName());
			$("#ApplyChangeImpPlan_ApplyEmployeeid").val(getEmployeeId());
		        
    		this.clearoperbutton();
    	 
    	}

	 

    	this.resizeDlg = function () {
    		$("#" + this.ID).dialog("option", "width", getClientWidth() - 100); 

    		$('#ApplyChangeImpPlan_listtable').setGridWidth(getClientWidth() - 140);

    		ApplyChangeImpPlan_tableoper.TableHisLog.resizeHislogTable("ApplyChangeImpPlanhislogarea", "ApplyChangeImpPlanhislogtable", getClientWidth() - 140);
    		 

    	}
    	this.getVaildGroupName = function () {
    		return "ApplyChangeImpPlan_needcheck";
    	}
    	//设置表单数据

    	this.getCreateEmployeeID = function () {

    		return "ApplyChangeImpPlan_EmployeeName";
    	}

    	this.getCreateEmployeeDepID = function () {
    		return "ApplyChangeImpPlan_DepName";
    	}
    	this.getEmployeeHiddenID = function () {

    		return "ApplyChangeImpPlan_EmployeeNameid";
    	}

		this.InitTableInner=function(data){ 
			
	
		}
		
		this.InitMenuState = function (data) { 
    	};
		
		this.getMenuItem = function () { 

    	}
		
		this.MenuSelectCallback = function (selectmenuid) { 
		}
		
		this.InitTable = function (data) {

    		$("#" + this.getCreateEmployeeID()).val(data["creater"]);
    		$("#" + this.getCreateEmployeeDepID()).val(data["createdep"]);
    		$("#" + this.getInitTimeID()).val(data["inittimie"]);	  
    		 
    		$("#ApplyChangeImpPlan_TextBox_Reason").val(data["remark"]);
    		
    		$("#ApplyChangeImpPlan_ApplyEmployee").val(data["ApplyEmployee"]);
			$("#ApplyChangeImpPlan_ApplyEmployeeid").val(data["ApplyEmployeeid"]);

			var $jqgrid = $('#ApplyChangeImpPlan_listtable');
			$jqgrid.jqGrid("clearGridData");

				 
	        $jqgrid.jqGrid("addRowData",  "id" , eval(data["items"]));

        
    		this.InitTableInner(data);   		

    		 
    	}

    }

</script>
