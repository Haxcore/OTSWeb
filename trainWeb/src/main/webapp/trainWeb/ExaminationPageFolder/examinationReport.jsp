<%@ page language="java" contentType="text/html; charset=utf-8" pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
<div id="reportDlg">
	 <iframe  id="reportDlg_iframe" style="width:99%;height:99%"/>
</div>
 	 
<script type="text/javascript">
 	 	var openExaminationReportInner=false;
 	 	var g_openExaminaReportCB ;
		var param={};
 	 	function openExaminationReportInnerFunc(_param, callBack){ 
			param=_param;
 	 		g_openExaminaReportCB = callBack || "";
			var  canlookanswer = param["canlookanswer"] || "1";
 	 		var canlookscore = param["canlookscore"] || '1';
 	 		var canChange = param["canChange"] || "0";
 	 		if(!openExaminationReportInner){
 	 				openExaminationReportInner=true;
	 	 			$("#reportDlg").dialog({
 							closeText : ""+getLanguage("0000_close")+"",
 							autoOpen : false,
 							height :getClientHeight() - 150,
 							width : getClientWidth() - 100,
 							modal : true,
 							appendTo : "form",
 							resizable : true,
 							title:""+getLanguage("auto_2019")+"",
 							buttons : [
								{
									text : "<spring:message code='0000_close'/>",
									"class" : "btn btn-primary btn-minier",
									click : function() {
										g_openExaminaReportCB && g_openExaminaReportCB();
										$("#reportDlg").dialog("close");
									 
									}
								},
								{
									text : getLanguage('auto_1532'),
									class : "btn btn-primary btn-minier",
									click : function() {
										if(!canlookanswer||canlookanswer==="0"){
											OpenMsgDlg(getLanguage('x_0454'));
											return;
										}
										if(!canlookscore||canlookscore==="0"){
											OpenMsgDlg(getLanguage('x_0455'));
											return;
										}
										//导出成绩
										turnpage('/mainFrame/trainWeb/exportExaminationReport', {id:param['id']});
									}
								}
							],
 									
 							close : function() {
 								g_openExaminaReportCB && g_openExaminaReportCB();
 							},
 							gridComplete : function() { 
 							
 							},
 						});/* $("#reportDlg").dialog */
 	 				
	 	 			}
 	 		
 	 		$("#reportDlg_iframe").attr("src", "/mainFrame/trainWeb/class/examinationReport.jsp?id="+param['id']
 	 								+"&readonly=1"
 	 								+"&canlookanswer="+canlookanswer
 	 								+"&canlookscore="+canlookscore
 	 								+"&memberId="+param["memberId"]
 									+"&canChange="+canChange);
			$("#reportDlg").dialog("open");
			
			/* if(!openExaminationreportInner) */
				}/* openExaminationreportInnerFunc */
	</script>	
