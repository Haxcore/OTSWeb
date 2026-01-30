<%@ page language="java" contentType="text/html; charset=utf-8"
	pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
 <script type="text/javascript"   src="/mainFrame/commonResource/table/tableoper.js?v=<spring:message code='jsVersion'/>"  ></script>
<div id="ApplyTrainPlanTable" title="<spring:message code='ApplyTrainPlanTable'/>" style="display: none">
    
        <div>
            <fieldset style="width: 100%; margin: 0px; padding: 0px; border-width: 0px !important">
                <legend ><span id="ApplyTrainPlanTable_title"></span><span class="TableNo"></span>
                <span class="hasBalance"></span></legend>
                <table cellspacing="5px" style="width: 100%;  border-collapse: separate !important;    border-spacing: 5px;  ">
                    <tr>
                        <td style="width: 60px">
                            <span><spring:message code="auto_1517"/>:</span>
                        </td>
                        <td>
                            <input id="ApplyTrainPlan_EmployeeName" type="text" class="TextBoxStyle" readonly="readonly" />
                            <input id="ApplyTrainPlan_EmployeeNameid" type="hidden" class="TextBoxStyle" />
                        </td>
                        <td style="width: 140px">
                            <span><spring:message code="auto_1521"/>:</span>
                        </td>
                        <td>
                            <input id="ApplyTrainPlan_DepName" type="text" class="TextBoxStyle" readonly="readonly" />
                        </td>
                        <td style="width: 100px">
                            <span><spring:message code="auto_1522"/>:</span>
                        </td>
                        <td>
                            <input id="ApplyTrainPlan_InitData" type="text" class="TextBoxStyle" readonly="readonly" />
						</td>
						<td>
							<spring:message code="auto_1518" />
						</td>
						<td>
							<input id="ApplyTrainPlan_ApplyEmployee" name="ApplyTrainPlan_ApplyEmployee" type="text" class="TextBoxStyle"
								placeholder="<spring:message code='0000_clickselect'/>" readonly="readonly" />
							<input id="ApplyTrainPlan_ApplyEmployeeid" type="text" class="TextBoxStyle" style="display:none" />			
						</td>
                    </tr>
                     

					<tr>
						<td>
							<spring:message code="z_0114" />
						</td>
						<td>
							<input id="ApplyTrainPlan_ProjectName" name="ApplyTrainPlan_ProjectName" type="text" class="TextBoxStyle" readonly/>
						</td>
						<td>
							<spring:message code="z_0103" />
						</td>
						<td>
							<select id="ApplyTrainPlan_NeedReview" style="width: 159px" readonly>
								<option value="1" selected="selected"><spring:message code="auto_676"/></option>
								<option value="0" ><spring:message code="auto_677"/></option>
							</select>					
						</td>
						<td>
							<spring:message code="z_0111" />
						</td>
						<td>
							<select id="ApplyTrainPlan_DepType" style="width: 159px" readonly>
								<option value="0" selected="selected"><spring:message code="z_0181" /></option>
								<option value="1" ><spring:message code="z_0182" /></option>
							</select>
						</td>
					</tr>
					<tr>
						
						<td class="ApplyTrainPlan_Department_show">
							<spring:message code="2001_10" />
						</td>
						<td class="ApplyTrainPlan_Department_show">
							<input id="ApplyTrainPlan_Department" name="ApplyTrainPlan_Department" type="text" class="TextBoxStyle"
								placeholder="<spring:message code='0000_clickselect'/>" readonly="readonly" />
							<input id="ApplyTrainPlan_Departmentid" type="text" class="TextBoxStyle" style="display:none" />
						</td>
					</tr>
                   
                    <tr>
                        <td style="width: 60px">
                            <spring:message code="auto_1600"/>
                        </td>
                        <td colspan="7">
                            <textarea id="ApplyTrainPlan_TextBox_Reason" rows="2" cols="76" class="  tablecell"
                                style="width: 95%"></textarea>
                        </td>
                    </tr>
                    
                    
                </table>
                <div class="form-inline">
                       <span class="hightlight" style="margin-bottom: 5px;padding-right: 7px;">
                  		  <spring:message code="auto_2518"/>:
                  	  </span>
	                   <button  type='button'  id="import" class="btn btn-primary btn-sm"><spring:message code="auto_1525"/></button> 
                </div>

                <table id="ApplyTrainPlan_listtable">
                </table>
                <div id="ApplyTrainPlan_listtable_nav">
                </div>
                <div style="display: block; height: 10px;">
                </div>
              
            </fieldset>
        </div>
        <div style="padding-top: 5px">
            <fieldset class="hislogarea" id="ApplyTrainPlan_hislogarea" style="width: 100%;
                margin: 0px; padding: 0px; border-width: 0px !important">
             

                       <button  type='button'  id="toggle_ApplyTrainPlan__hislog" class="btn btn-primary btn-sm">  <spring:message code="auto_1601"/> </button> 
                <div style="width:100%; height:100%; display:none" id="assess_ApplyTrainPlan_content">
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

 

    var ApplyTrainPlan_tableoper = null;
  
	var g_tyep="0:"+getLanguage("auto_1928")+";1:"+getLanguage("auto_1929")+";2:"+getLanguage("auto_1930")+"";
	var g_train="0:"+getLanguage("auto_1931")+";1:"+getLanguage("auto_1932")+"";
	var g_trainCategory="-1:;0:"+getLanguage("z_0106")+";1:"+getLanguage("z_0107")+";2:"+getLanguage("z_0108")+"";
	var g_evluation="-1:;1:1;2:2;3:3";
    
    function ApplyTrainPlanInit() {

    	    	
        initOperArea("ApplyTrainPlan_hislogarea");

		depTypeIsChange();
		
        $("#toggle_ApplyTrainPlan__hislog").click(function (e) {
             $("#assess_ApplyTrainPlan_content").toggle();
             
            if ($("#toggle_ApplyTrainPlan__hislog").hasClass("ui-icon-triangle-1-s")) {

                $("#toggle_ApplyTrainPlan__hislog").removeClass("ui-icon-triangle-1-s");
                $("#toggle_ApplyTrainPlan__hislog").addClass("ui-icon-triangle-1-n")
            }
            else if ($("#toggle_ApplyTrainPlan__hislog").hasClass("ui-icon-triangle-1-n")) {
                $("#toggle_ApplyTrainPlan__hislog").removeClass("ui-icon-triangle-1-n");
                $("#toggle_ApplyTrainPlan__hislog").addClass("ui-icon-triangle-1-s")
            }
            return false;
        });
        $("#import").click(function(){
        	
        	if(!ApplyTrainPlan_tableoper.canedit)
        	{
        		OpenMsgDlg(""+getLanguage("0000_permission")+"");
        		return;
        	}
        	$('#chooseFile').val('');
    		$("#uploadList").empty();
    		$("#trainPlan_import").dialog("open");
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
				"class" : "btn btn-primary btn-minier btn-applyplan-ok",
				click : function() { 
					
					$(".btn-applyplan-ok").attr("disabled",true);
					
					if (IsNull($('#chooseFile').val())) {
						OpenMsgDlg(""+getLanguage("auto_1539")+"");
						$(".btn-applyplan-ok").removeAttr("disabled");
						return;
					}
					
					var file = document.querySelector('#chooseFile');
					var formData = new FormData();
					formData.append("fromFile", file.files[0]);
					formData.append("token", sGet("token"));
					var postParm={
							src:"/mainFrame/trainWeb/plan/importTrainPlanApplyDetail",
							data: formData,
							callback: function(data) {
								
								$(".btn-applyplan-ok").removeAttr("disabled");
								
								if (data["result"] == 'Failed') {
									OpenBigMsgDlg(data["param"]);

								} else if (data["result"] == 'success') {
									//新增有效数据行
									var arrays=JSON.parse(data["param"]);
									for(var i=0;i<arrays.length;i++){
										
										var id = guidGenerator();
										arrays[i]["id"]=id;
								        $("#ApplyTrainPlan_listtable").jqGrid("addRowData", id, arrays[i]);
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
        ApplyTrainPlan_tableoper = new ApplyTrainPlanTableOper("ApplyTrainPlanTable");
        ApplyTrainPlan_tableoper.TableHisLog.InitHislogTable("ApplyTrainPlan_hislogarea", "ApplyTrainPlanhislogtable");
        ApplyTrainPlan_tableoper.TableHisLog.resizeHislogTable("ApplyTrainPlan_hislogarea", "ApplyTrainPlanhislogtable", getClientWidth() - 130);
         

        
    	$("#ApplyTrainPlan_listtable").jqGrid(
				{
					datatype : 'local',
					mtype : 'post',
					height : 200,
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
					''+getLanguage('auto_2367')+'','supervisorid', 
					''+getLanguage('4000_44')+'' 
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
						name : 'newTrainGoal',  
						width : 200,
						editable:false, 
						formatter:function(cellvalue, options, rowObject) {
							var bedisabled= "";
							var goalFunc = "onclick=selectGoal(\'"+rowObject.id+"\')";
							if(!ApplyTrainPlan_tableoper.canedit)
							{
							   bedisabled= "disabled";
							   goalFunc="";
							}
 							var value =IsNull(cellvalue) ? "": cellvalue;
							return '<div style="position: relative;display: flex;">'+
								'<input type="text" style="width:80%;" id=\"'+rowObject.id+'_newTrainGoal_temp\" name="newTrainGoal"  value=\"'+value+'\"  '+bedisabled+'></input>'+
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
						name : 'classification',editable:false,  
						width : 130,
						formatter:function(cellvalue, options, rowObject) {
							let bedisabled= "";
							let supFunc = "onclick=selectClassification(\'"+rowObject.id+"\')";
							let clearFunc = "onclick=clearClassification(event,this)";
							if(!ApplyTrainPlan_tableoper.canedit)
							{
							   bedisabled= "disabled";
							   supFunc="";
							   clearFunc="";
							}
							let value =IsNull(cellvalue) ? "": cellvalue;
							return '<div style="position: relative;display: flex;">'+
								'<input '+ supFunc +' type="text" style="width: 80%;readonly:readonly" id=\"'+rowObject.id+'_classification_temp\" name="classification"  value=\"'+value+'\"  '+bedisabled+'></input>'+
								'<span class="input-group-addon " style="cursor: pointer; width: auto;"'+clearFunc+' rowid='+rowObject.id+' ><i class=" fa fa-remove" ></i></span>'+
								// '<span class="input-group-addon " style="cursor: pointer; width: auto;" '+goalFunc +'><i class=" fa fa-remove"></i></span>'+
								'</div>';
						}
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
						name : 'trainTearcher',editable:false,
						width : 130,
						formatter:function(cellvalue, options, rowObject) {
							let bedisabled= "";
							let supFunc = "onclick=selectTrainTearcher(\'"+rowObject.id+"\')";
							let clearFunc = "onclick=clearTrainTearcher(event,this)";
							if(!ApplyTrainPlan_tableoper.canedit)
							{
							   bedisabled= "disabled";
							   supFunc="";
							   clearFunc="";
							}
							let value =IsNull(cellvalue) ? "": cellvalue;
							return '<div style="position: relative;display: flex;">'+
								'<input '+ supFunc +' type="text" style="width: 80%;readonly:readonly" id=\"'+rowObject.id+'_trainTearcher_temp\" name="trainTearcher"  value=\"'+value+'\"  '+bedisabled+'></input>'+
								'<span class="input-group-addon " style="cursor: pointer; width: auto;"'+clearFunc+' rowid='+rowObject.id+' ><i class=" fa fa-remove" ></i></span>'+
								// '<span class="input-group-addon " style="cursor: pointer; width: auto;" '+goalFunc +'><i class=" fa fa-remove"></i></span>'+
								'</div>';
						}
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
						name : 'address',editable:false,
						width : 180,
						formatter:function(cellvalue, options, rowObject) {
							let bedisabled= "";
							let supFunc = "onclick=selectAddress(\'"+rowObject.id+"\')";
							let clearFunc = "onclick=clearAddress(event,this)";
							if(!ApplyTrainPlan_tableoper.canedit)
							{
							   bedisabled= "disabled";
							   supFunc="";
							   clearFunc="";
							}
							let value =IsNull(cellvalue) ? "": cellvalue;
							return '<div style="position: relative;display: flex;">'+
								'<input '+ supFunc +' type="text" style="width: 80%;readonly:readonly" id=\"'+rowObject.id+'_address_temp\" name="address"  value=\"'+value+'\"  '+bedisabled+'></input>'+
								'<span class="input-group-addon " style="cursor: pointer; width: auto;"'+clearFunc+' rowid='+rowObject.id+' ><i class=" fa fa-remove" ></i></span>'+
								'</div>';
						}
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
						name : 'supervisor',  
						width : 200,
						editable:false, 
						formatter:function(cellvalue, options, rowObject) {
							let bedisabled= "";
							let supFunc = "onclick=selectSup(\'"+rowObject.id+"\')";
							let clearFunc = "onclick=clearSup(event,this)";
							if(!ApplyTrainPlan_tableoper.canedit)
							{
							   bedisabled= "disabled";
							   supFunc="";
							   clearFunc="";
							}
							let value =IsNull(cellvalue) ? "": cellvalue;
							return '<div style="position: relative;display: flex;">'+
								'<input '+ supFunc +' type="text" style="width: 80%;readonly:readonly" id=\"'+rowObject.id+'_supervisor_temp\" name="supervisor"  value=\"'+value+'\"  '+bedisabled+'></input>'+
								'<span class="input-group-addon " style="cursor: pointer; width: auto;"'+clearFunc+' rowid='+rowObject.id+' ><i class=" fa fa-remove" ></i></span>'+
								// '<span class="input-group-addon " style="cursor: pointer; width: auto;" '+goalFunc +'><i class=" fa fa-remove"></i></span>'+
								'</div>';
						}
					},
					{
						name : 'supervisorid',editable:true,hidden:true,
						width : 100
					},
					{
						name : 'remark',editable:true,
						width : 150
					}
					
							],
					viewrecords : true,
					 rowList: [],
			            pgbuttons: false,
			            pginput: false,
					pager : $("#ApplyTrainPlan_listtable_nav"),
					   sortname: "createTime",
		                sortorder: "desc",
		                onSelectRow: function (id){
		                        if(!ApplyTrainPlan_tableoper.canedit){
		                        	return;
								}
		                        var $jqgrid = $("#ApplyTrainPlan_listtable")
		                        $jqgrid.saveRow(lastsel, "false", "clientArray");
		                       // TryAddNewRow("ApplyTrainPlan_listtable", "code");
		                        $jqgrid.jqGrid("editRow", id, {
		                            keys: true,
									restoreAfterError: true,
									url: "clientArray",
		                            aftersavefunc: function (rowid, res) {		                            	
		                                //TryAddNewRow("ApplyTrainPlan_listtable", "code");
		                                return true;
		                            }
		                        });
		                         lastsel = id;		                         
		                         $("#" + id + "_evaluation").attr("placeholder", ""+getLanguage("auto_2521")+"");
		                         
		                         
		                        //  $("#" + id + "_trainTearcher").attr("readonly","readonly").attr("placeholder", ""+getLanguage("0000_clickselect")+"").click(function( ){
		                        	
								// 	const ids = $("#" + id + "_trainTearcherid").val().split("##")
								// 	const names = $("#" + id + "_trainTearcher").val().split(",")
								// 	openMulSelecteTeacher(function(data) { //打开多选讲师选择对话框窗口
								// 		console.log('openMulSelecteTeacher',data)
								// 		if(!data){
								// 			// $("#" + id + "_trainTearcher").val(""); //注释目的：避免每次打开都清空内容
			                    //     		// $("#" + id + "_trainTearcherid").val("");
								// 			let arr = {}
								// 			ids.map((val,index)=>{
								// 				names.map((_e,indey)=>{
								// 					if(val!='' && _e!='' && index==indey){
								// 						arr[val]={
								// 							id:val,
								// 							name:_e
								// 						}
								// 					}
								// 				})
								// 			})
								// 			console.log('arr',arr);
								// 			return arr
								// 		}
								// 		// $("#" + id + "_trainTearcher").val("");
			                    //     	// 	$("#" + id + "_trainTearcherid").val("");				
								// 		var param = {
								// 			"data" : JSON.stringify(data)
								// 		};
								// 		var jsonObj='';
								// 		var teachername='';
								// 		$.each(data, function(i,v){		
								// 			teachername +=v.name+",";
								// 			jsonObj  += v.id+"##";
								// 		});	
								// 		$("#" + id + "_trainTearcher").val(teachername);
			                    //     	$("#" + id + "_trainTearcherid").val(jsonObj);								
								// 	});
		                        	 
		                        //  });
		                         
		                        //  $("#" + id + "_address").attr("readonly","readonly").attr("placeholder", ""+getLanguage("0000_clickselect")+"").click(function( ){
		                        // //  $("#" + id + "_address").attr("readonly","readonly").attr("placeholder", ""+getLanguage("0000_clickselect")+"").click(function( ){
		                        // 	 OpenselecteTrainArea(function(data){
		                        // 		 $("#" + id + "_address").val(data["name"]);
		                        		 
		                        // 	 });
		                        	 
		                        //  });
		                         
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
		                         
		                        //  $("#" + id + "_supervisor").attr("readonly","readonly").attr("placeholder", ""+getLanguage("0000_clickselect")+"").click(function( ){
		                        	 
		                        // 	 OpenselecteEmployee(function(data){
		                     	// 		       debugger;          			
		                     	// 		if(data.length > 0)
		                     	// 			{ 
		                     				
		                     	// 			var names="";
		                     	// 			var ids="";
		        	        	// 			for(var i=0;i<data.length;i++){
		        	        	// 				if(names !=""){
		        	        	// 					names+=";"+data[i]["name"];
		        	        	// 				}else{
		        	        	// 					names+= data[i]["name"];
		        	        	// 				}
		        	        					
		        	        	// 				if(ids !=""){
		        	        	// 					ids+=";"+data[i]["id"];
		        	        	// 				}else{
		        	        	// 					ids+=data[i]["id"];
		        	        	// 				}
		        	        	// 			}
		                     				
		                     	// 			 $("#" + id + "_supervisor").val(names);
			                    //     		 $("#" + id + "_supervisorid").val(ids);
		                     	// 			}
		                     			
		                     	// 	});
		                                   
		                        	 
								//  });
								 
								 $("#" + id + "_trainGoal").attr("readonly","readonly").attr("placeholder", ""+getLanguage("0000_clickselect")+"").click(function( ){
		                        	
									 
									OpenselecteTrainGoal(function(data){
    			
										if(data != null)
										{ 
											$("#" + id + "_trainGoal").val(data["content"]);
											$("#" + id + "_trainGoalid").val(data["id"]);
										}
											
									});
																	 
							 });

							//  $("#" + id + "_classification").attr("readonly","readonly").attr("placeholder", ""+getLanguage("0000_clickselect")+"").click(function( ){
									
								

							// 	OpenselectCommonTree(function(data) {
 									
							// 		if(data != null)
							// 			{
							// 				$("#" + id + "_classification").val(data["name"]);
							// 				$("#" + id + "_classificationid").val(data["id"]);
							// 			}
							// 		}, {
							// 		"url" : "/mainFrame/trainWeb/queryTypeTree",
							// 		"rootid" : "trainPlanClassificationRoot"
							// 	});	 
																	 
							//  });

							 
		                         
		              
		                         
		                    },
					multiselect : true,
					loadComplete : function() {
						var table = this;
						setTimeout(function() {
							updatePagerIcons(table);
						}, 0);
					}
				},"ApplyTrainPlan_listtable_cache");
$("#ApplyTrainPlan_listtable")
		.jqGrid(
				
				'navGrid',
				"#ApplyTrainPlan_listtable_nav",
				{ //navbar options
					edit : false,
					editicon : 'ace-icon fa fa-pencil blue',
					add : true,
					addicon : 'ace-icon fa fa-plus-circle purple',
					search : false,
					editfunc : function() {
						 
					},
					addfunc : function() {
						TryAddNewRow("ApplyTrainPlan_listtable", "id");
					},
					del : true,
					delfunc : function() {
						var $jqgried = $("#ApplyTrainPlan_listtable");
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
setJqgridWidthAutoAttr("ApplyTrainPlan_listtable", "ApplyTrainPlan_listtable_nav");


        ApplyTrainPlan_tableoper.init();
      
    };
 var lastsel = null;
   
    var g_ApplyTrainPlanInit_IsInit = false;
    function openApplyTrainPlanDlgInner(option) {

        if (!g_ApplyTrainPlanInit_IsInit) {
            g_ApplyTrainPlanInit_IsInit = true;
            ApplyTrainPlanInit();
		}
		depTypeIsChange();
        
        option["tabletype"] = "ApplyTrainPlanTable";

        ApplyTrainPlan_tableoper.open(option);

    }
	function openLocalFile() {
		 $("#chooseFile").trigger("click");			
		}
    function ApplyTrainPlanTableOper(tableoperdlgid) {
    	this.baseTaleconstruct = SimpleTableOper;

    	this.baseTaleconstruct(tableoperdlgid);
    	delete this.baseTaleconstruct;
    	this.preViewCallback = null;
    	var tableoper = this;
    	var that = this;
    	this.fieldvaludchange = function (id) {
			if(id == 'ApplyTrainPlan_DepType'){
        	   depTypeIsChange(); 
           }
    	}

    	this.initctrlstateinner = function (data) {
    		var that = this;

    		 ApplyTrainPlan_tableoper.canedit = false;
    	 

    		 $("#add_ApplyTrainPlan_listtable").hide();
    		 $("#del_ApplyTrainPlan_listtable").hide();



    	 {


    			$.each(data["canedit"], function (index, value) {
    				if ("ApplyTrainPlan_listtable" == value["ctrlid"]) {
    					 ApplyTrainPlan_tableoper.canedit = true;
    					 $("#add_ApplyTrainPlan_listtable").show();
    		    		 $("#del_ApplyTrainPlan_listtable").show();

    				}


    			});

    		}

    	}
    	
    	
    	this.getApplyEmployeeCtrlID = function () {
    		return "ApplyTrainPlan_ApplyEmployeeName";
    	}
    	//申请部门ID

    	
    	this.getApplyDepCtrlID = function () {
    		return "ApplyTrainPlan_ApplyDepName";
    	}



    	this.dataIsVaild = function()
    	{
    	   //debugger;
    	   
    	   var $jqgrid = $("#ApplyTrainPlan_listtable");
    	   if(IsNull($jqgrid.attr("canedit")) ||  $jqgrid.attr("canedit") != 'true'){//不可编辑，不做判断列表是否为空
				return true;
			}
    	   
    	   
 		   var ids = $jqgrid.jqGrid('getDataIDs');   		
 		   
 		   if(ids.length  == 0){
 			  OpenMsgDlg(""+getLanguage("auto_1602")+"");
 			   return false;
 		   }
 		   
    	   
 		   var isVaild=true;
 		   var row=1;//行数
 		   var error="";//错误提示
			$.each(ids, function (index, value) {		
				var rowError="";
		       if ($("#jqg_ApplyTrainPlan_listtable_" + value).prop("checked")) {//取消选中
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
    		return "ApplyTrainPlan_InitData";
    	}

    	 

    	this.otherresize = function () {

    	}


    	this.canCloseDlg = function () {
    		 
    		return false;
    	}
    	this.gethislogparentid = function () {
    		return "ApplyTrainPlan_hislogarea";
    	}
    	this.gethislogtableid = function () {
    		return "ApplyTrainPlanhislogtable";
    	}

    	this.checkotherdata = function () { 
    	}
  
    	 




    	this.getTabledata = function () { 
    		  var $jqgrid = $("#ApplyTrainPlan_listtable")

			  $jqgrid.saveRow(lastsel, "false", "clientArray");
    		var rows = [];
    		
    		var ids = $jqgrid.jqGrid('getDataIDs');
    		    		
			$.each(ids, function (index, value) {
				
				var rowdata = $jqgrid.jqGrid('getRowData', value);
				if(!IsNull(rowdata["name"])){
					rowdata['newTrainGoal']=$("#"+rowdata.id+"_newTrainGoal_temp").val();
					rowdata['trainTearcher']=$("#"+rowdata.id+"_trainTearcher_temp").val();
					rowdata['supervisor']=$("#"+rowdata.id+"_supervisor_temp").val();
					rowdata['address']=$("#"+rowdata.id+"_address_temp").val();
					rowdata['classification']=$("#"+rowdata.id+"_classification_temp").val();
					rows.push(rowdata);	
				}
					
			});
		
    		var data = { 
            		"ApplyEmployeeid":$("#ApplyTrainPlan_ApplyEmployeeid").val( ), 
            		"items":JSON.stringify(rows),
    			    "remark": $("#ApplyTrainPlan_TextBox_Reason").val() ,
					"projectName": $("#ApplyTrainPlan_ProjectName").val(),
					"needReview": $("#ApplyTrainPlan_NeedReview").val(),
					"depType": $("#ApplyTrainPlan_DepType").val(),
					"depid": $("#ApplyTrainPlan_Departmentid").val(),
    			 
			};
			
			if($("#ApplyTrainPlan_NeedReview").val() === '0'){//不需要审核
				data["NOEMPLOYEE"]="true";
			}

			return data;

    		
		}
		


    	this.getEmployeeID = function () {

    		return "ApplyTrainPlan_EmployeeName";
    	}

    	this.getDepNameID = function () {

    		return "ApplyTrainPlan_DepName";
    	}


    	this.clearTable = function () {
			
    		$("#ApplyTrainPlan_ApplyEmployee").val(getEmployeeName());
			$("#ApplyTrainPlan_ApplyEmployeeid").val(getEmployeeId());
			$("#ApplyTrainPlan_ProjectName").val(""),
			$("#ApplyTrainPlan_NeedReview").val("1"),
			$("#ApplyTrainPlan_DepType").val("0"),
			$("#ApplyTrainPlan_Department").val(""),
			$("#ApplyTrainPlan_Departmentid").val("0"),
			

		//	$("#ApplyTrainPlan_TextBox_Reason").val("");
		//  $('#ApplyTrainPlan_listtable').jqGrid("clearGridData");
         
        
    		this.clearoperbutton();
    	 
    	}

	 

    	this.resizeDlg = function () {
    		$("#" + this.ID).dialog("option", "width", getClientWidth() - 100); 

    		$('#ApplyTrainPlan_listtable').setGridWidth(getClientWidth() - 140);

    		ApplyTrainPlan_tableoper.TableHisLog.resizeHislogTable("ApplyTrainPlanhislogarea", "ApplyTrainPlanhislogtable", getClientWidth() - 140);
    		 

    	}
    	this.getVaildGroupName = function () {
    		return "ApplyTrainPlan_needcheck";
    	}
    	//设置表单数据

    	this.getCreateEmployeeID = function () {

    		return "ApplyTrainPlan_EmployeeName";
    	}

    	this.getCreateEmployeeDepID = function () {
    		return "ApplyTrainPlan_DepName";
    	}
    	this.getEmployeeHiddenID = function () {

    		return "ApplyTrainPlan_EmployeeNameid";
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
 			 
			$("#ApplyTrainPlan_ProjectName").val(data["projectName"]);
			$("#ApplyTrainPlan_NeedReview").val(data["needReview"]);
			$("#ApplyTrainPlan_DepType").val(data["depType"]);

			depTypeIsChange();

			$("#ApplyTrainPlan_Department").val(data["depName"]);
			$("#ApplyTrainPlan_Departmentid").val(data["depid"]);
    		 
    		 
    		$("#ApplyTrainPlan_TextBox_Reason").val(data["remark"]);
    		
    		$("#ApplyTrainPlan_ApplyEmployee").val(data["ApplyEmployee"]);
			$("#ApplyTrainPlan_ApplyEmployeeid").val(data["ApplyEmployeeid"]);

			var $jqgrid = $('#ApplyTrainPlan_listtable');
			$jqgrid.jqGrid("clearGridData");

				 
	        $jqgrid.jqGrid("addRowData",  "id" , eval(data["items"]));

        
    		this.InitTableInner(data);   		

    		 
    	}

    }
 
	//部门类型改变
	function depTypeIsChange() {

		$("#ApplyTrainPlan_Department").val("");
		$("#ApplyTrainPlan_Departmentid").val("");

		if ($("#ApplyTrainPlan_DepType").val() == "1") {
			$(".ApplyTrainPlan_Department_show").show();
			$("#ApplyTrainPlan_Department").rules("add", {
				required : true
			})
		} else {
			$(".ApplyTrainPlan_Department_show").hide();
			$("#ApplyTrainPlan_Department").rules("add", {
				required : false

			})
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

	function selectSup(id){
		OpenselecteEmployee(function(data){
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
					$("#"+id+"_supervisor_temp").val(names);
			        $("#" + id + "_supervisorid").val(ids);
		        }
		                     			
		
			});
	}

	function clearSup(event,target){
		event.stopPropagation();
		let id = $(target).attr('rowid')
		$("#" + id + "_supervisor").val('');
		$("#" + id + "_supervisorid").val('');
		$("#"+id+"_supervisor_temp").val('');
		// return false
	}


	function selectAddress(id){
		OpenselecteTrainArea(function(data){
		    $("#" + id + "_address").val(data["name"]);
			$("#"+id+"_address_temp").val(data["name"]);
		                        		 
		});
	}

	function clearAddress(event,target){
		event.stopPropagation();
		let id = $(target).attr('rowid')
		$("#" + id + "_address").val('');
		$("#"+id+"_address_temp").val('');
		return false
	}

	function selectClassification(id){
		OpenselectCommonTree(function(data) {
 									
			if(data != null)
			{
				$("#" + id + "_classification").val(data["name"]);
				$("#"+id+"_classification_temp").val(data["name"]);
				$("#" + id + "_classificationid").val(data["id"]);
			}
		}, {
		"url" : "/mainFrame/trainWeb/queryTypeTree",
		"rootid" : "trainPlanClassificationRoot"
		});	
	}

	function clearClassification(event,target){
		event.stopPropagation();
		let id = $(target).attr('rowid')
		$("#" + id + "_classification").val('');
		$("#"+id+"_classification_temp").val('');
		$("#" + id + "_classificationid").val('');
		return false
	}

	function selectTrainTearcher(id){
		const ids = $("#" + id + "_trainTearcherid").val()?.split("##")?$("#" + id + "_trainTearcherid").val()?.split("##"):[]
		const names = $("#" + id + "_trainTearcher_temp").val().split(",")
		openMulSelecteTeacher(function(data) { //打开多选讲师选择对话框窗口
			console.log('openMulSelecteTeacher',data)
			if(!data){
				// $("#" + id + "_trainTearcher").val(""); //注释目的：避免每次打开都清空内容
				// $("#" + id + "_trainTearcherid").val("");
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
			// $("#" + id + "_trainTearcher").val("");
			// 	$("#" + id + "_trainTearcherid").val("");				
			var param = {
				"data" : JSON.stringify(data)
			};
			var jsonObj='';
			var teachername='';
			$.each(data, function(i,v){		
				teachername +=v.name+",";
				jsonObj  += v.id+"##";
			});	
			$("#" + id + "_trainTearcher").val(teachername);
			$("#"+id+"_trainTearcher_temp").val(teachername);
			$("#" + id + "_trainTearcherid").val(jsonObj);								
		});
	}

	function clearTrainTearcher(event,target){
		event.stopPropagation();
		let id = $(target).attr('rowid')
		$("#" + id + "_trainTearcher").val('');
		$("#"+id+"_trainTearcher_temp").val('');
		$("#" + id + "_trainTearcherid").val('');
		return false
	}
								

	
</script>
