 
 <%@ page language="java" contentType="text/html; charset=utf-8"
	pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
 
 	<div id="courseTaskListDlg" style="display: none">
			<table id="courseTaskDlg-table"></table>
			<div id="courseTaskDlg-table-pager"></div>
		</div>
		
 
 <script type="text/javascript" language="javascript">
 
 var g_OpenCoursecourseTaskListInner_isInit = false;
 var g_UserCheck=false;
 var g_param;
 
 function OpenCoursecourseTaskListInner_openDetailReport(target) {
	  
	 if($(target).attr("rowid")=="-1"){
		 
			OpenMsgDlg(""+getLanguage("auto_1765")+"");
			return;
	 }
	 
	 var rowdata = $("#courseTaskDlg-table").jqGrid('getRowData', $(target).attr("rowid"));
	 
	
	 if(rowdata["typecode"] == "CourseTaskExamination" )
		 {
		 	debugger;
			//打开详细报告
			var param = {
				"id" : $(target).attr("rowid"),
				"memberId" : "",
			};
			if(g_UserCheck){
				PostRequest('/mainFrame/trainWeb/queryExamTaskCheckPermission',function(data){
					param["canlookanswer"]=data["canlookanswer"];
					param["canlookscore"]=data["canlookscore"];
					window.top.openExaminationReport(param);
				},{"id" : $(target).attr("rowid")})
				
			}else{
				window.top.openExaminationReport(param);
			}

		 }else if(rowdata["typecode"]=="CourseTaskOffline"){
			 PostRequest('/mainFrame/trainWeb/Course/getOfflineMemberInfo',function(data){
				 debugger;
				 var passScore=0;
				if(data.rank == 0){
					passScore = data.passRate / 100 * data.allScore;
					if(passScore > 0){
						passScore = passScore.toFixed(1);
					}
				}
				
				var isPass=!IsNull(data.isPass) ? data.isPass : false ;
				var isShowScore= data.rank == 0 ? "style='display:block;' ":"style='display:none;' ";
				
				var testStatusClass = isPass ? "test-pass" : "test-fail";
				var testStatusText = isPass ? ""+getLanguage("auto_1796")+"" : ""+getLanguage("auto_1797")+"";
				var htmlText = "";
				 
					htmlText += "<div class='item'>"+
						"<div class='detailLabel'>"+getLanguage("auto_2070")+":</div>"+
						"<div class='detailInfo'>"+data.profile+"</div>"+
					"</div>";
					
					htmlText += "<div class='item'>"+
						"<div class='detailLabel'>"+getLanguage("auto_1809")+":</div>"+
						"<div class='detailInfo'>"+data.overTime+"</div>"+
					"</div>";
					
					OpenBigMsgDlg(
						"<div class='offlineTaskDetailCom'>" +
							"<div class='item' >" +
								"<div class='detailLabel'>"+getLanguage("auto_2071")+":</div>" + 
								"<div class='detailInfo'>" + data.name+"</div>" +
							"</div>" +
							htmlText +
							"<div class='item "+testStatusClass+"'><span "+isShowScore+">"+getLanguage("auto_1170")+":" +data.allScore+" "+getLanguage("auto_2065")+":" +passScore+"&nbsp;&nbsp;</span>"+" "+getLanguage('z_0058')+'/'+getLanguage('auto_1743')+":<span class='text'>"+ data.currentScore+""+"</span> "+getLanguage("4000_28")+":<span  class='text'>"+testStatusText+"</span></div>" +
						"</div>", 
						function() {}, 
						{
							"title": ""+getLanguage("auto_2019")+"",
							"height": 260
						})
							
				},{"taskId" : $(target).attr("rowid"),"parentId":g_param["courseId"],"memberId":$(target).attr("eid"),"answerid" :$(target).attr("answerid")})

		 }else{  
		 openQuestionnarieView({
				"id" :rowdata["id"],
				"answerid" :rowdata["answerid"]
			});
		 }

	}
	 
	
 function OpenCoursecourseTaskListInner(param)
 {
	 g_param=param;
	 g_UserCheck=!IsNull(param["userCheck"]);
	 if(!g_OpenCoursecourseTaskListInner_isInit)
	 {
		 g_OpenCoursecourseTaskListInner_isInit = true;

		 $("#courseTaskDlg-table")
			.jqGrid(
					{
						url : '/mainFrame/trainWeb/Course/queryTask_Member',
						datatype : 'local',
						mtype : 'post',
						autoWidth : true,
						height : parent.innerHeight - 325,
						width : parent.getContentWidth()-230,
						postData : {
							"querycolumn" : JSON
									.stringify([ 'id', "employeename",'type', 'name','weight',
											"process",'useTime','score','answerid','isAnonymous','typecode', 'oper','SignImg' ]),
							"idcolumn" : "id"
						},
						colNames : [ 'ID',''+getLanguage('2001_11')+'', ''+getLanguage('0000_root')+'', ''+getLanguage('4000_42')+'',getLanguage('z_0268'), ''+getLanguage('auto_2072')+'%',getLanguage('auto_2073'), getLanguage('2001_21'),'answerid','isAnonymous','typecode' ,''+getLanguage('4000_07')+'',getLanguage('x_0326')],
						colModel : [
								{
									name : 'id',
									hidden : true,
									sorttype : "int",
									editable : true,
								},
								{name:"employeename"},
								{
									name : 'type',
								},
								{
									name : 'name',
								},
								{
									name : 'weight',
								},
								{
									name : 'process',
								},{
									name : 'useTime',
									formatter : function(cellvalue,options, rowObject) {

										return  formatSeconds(cellvalue);
									},
								},
								{
									name : 'score',
								},
								{
									name : 'answerid',hidden : true
								},
								{
									name : 'isAnonymous',hidden : true
								},
								{
									name : 'typecode',hidden : true
								},
								{
									name : 'oper',
									formatter : function(cellvalue,
											options, rowObject) {
 										if ( rowObject[11] == "" || (rowObject[10] != "CourseTaskExamination" &&
												rowObject[10] != "CourseTaskQuestionnaire" 
												&& rowObject[9] != "CourseTaskOffline"
										)
												) {
											return '--';
										}
										
										if (rowObject[10] == "CourseTaskQuestionnaire" && !IsNull(rowObject[8]) && rowObject[8] == true
												) {//匿名问卷
											return '--';
										}
										
										//打开详细报告
										var detailFunc = "onclick=OpenCoursecourseTaskListInner_openDetailReport(this)";
										return '<div class="btn-group" >'
												+

												"<button  type='button'  class='btn btn-primary btn-sm'  " + detailFunc + " rowid= '"+ options.rowId+ "' eid= '"+ cellvalue.employeeId + "' answerid= '"+ cellvalue.answerid + "'  >"+getLanguage("auto_2008")+"</button></div>"
												+ "</div>";
									}
								}, 
								{
									name : 'SignImg',formatter:

										 function imageFormat(cellvalue, options, rowObject) {
											if(!IsNull(cellvalue)){
												  return '<img src="'+cellvalue+ '"  class="head-pic" style="width:30px;height:30px;border-radius: 50%;" />';
											}else
												 return '';
										}
								
								}
								
								
								],
						viewrecords : true,
						rowNum : 30,
						rowList : [ 30, 50, 100 ],
						sortname : "code",
						sortorder : 'asc',
						pager : $("#courseTaskDlg-table-pager"),
						 gridComplete: function () {
						     
					            $(".head-pic").each(function (index, value) {      	
					                $(value).qtip({
					                    content: {
					                        text: $("<img width=200 height=200 src=" + $(value).attr("src") + "  ></img>")
					                    }, style: {
					                        classes: 'qtip-light'
					                    }
					                });

					            });
					        }
						,
						loadComplete : function() {
							var table = this;
							setTimeout(function() {
								updatePagerIcons(table);
							}, 0);
						}
					});

	$("#courseTaskDlg-table").jqGrid('navGrid', "#courseTaskDlg-table-pager", { //navbar options
		edit : false,
		editicon : 'ace-icon fa fa-pencil blue',
		add : false,
		addicon : 'ace-icon fa fa-plus-circle purple',
		search : false,
		editfunc : function() {
		},
		addfunc : function() {

		},
		del : false,
		delfunc : function() {
		},
		delicon : 'ace-icon fa fa-trash-o red',
		refresh : true,
		refreshicon : 'ace-icon fa fa-refresh green'
	});
	
		 $("#courseTaskListDlg").dialog({
						closeText : ""+getLanguage("0000_close")+"",
						autoOpen : false,
						width :parent.getContentWidth()-200,
						height: parent.innerHeight - 100,
						modal : true,
						title: getLanguage('auto_655'),
						appendTo : "form",
						resizable : true,
						 
						buttons : [ {
							text : ""+getLanguage("0000_close")+"",
							"class" : "btn btn-default btn-minier",
							click : function() {
								$(this).dialog("close");
							}
						} ],
						close : function() {
						}
					});
		 }
 
	 
	    $("#courseTaskDlg-table").jqGrid('appendPostData', {
			"id" : param["id"],
			"courseId" : param["courseId"],
			"userid":param["userid"]?param["userid"]:''
		});
		$("#courseTaskDlg-table").jqGrid('setGridParam', {
			datatype : 'json',
			page:1
		}).trigger('reloadGrid');

		$("#courseTaskListDlg").dialog("open");
		
 }
 </script>
			
			
			
