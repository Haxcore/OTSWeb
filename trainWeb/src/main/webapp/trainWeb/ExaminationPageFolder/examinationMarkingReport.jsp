<%@ page language="java" contentType="text/html; charset=utf-8" pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
<div id="MarkingReportDlg">
	 <iframe  id="MarkingReportDlg_iframe" style="width:99%;height:99%"/>
</div>
 	 
<script type="text/javascript">
 	 	var isOpen=false;
 	 	var g_openExaminationMarkingReportInnerFun_callback = null;
 	 	
 	 	function openExaminationMarkingReportInnerFunc_closedlg()
 	 	{
 	 		if(g_openExaminationMarkingReportInnerFun_callback != null)
 	 			{
 	 			g_openExaminationMarkingReportInnerFun_callback();
 	 			}
 	 			$("#MarkingReportDlg").dialog("close");
 	 	}
 	 	function openExaminationMarkingReportInnerFunc(param,callback)
		{ 
 	 		g_openExaminationMarkingReportInnerFun_callback = callback;
 	 		if(!isOpen)
 	 			{
 	 				openExaminationMarkingReportInner=true;
	 	 			$("#MarkingReportDlg").dialog({
 							closeText : ""+getLanguage("0000_close")+"",
 							autoOpen : false,
 							height :getClientHeight() - 200,
 							width : getClientWidth() - 130,
 							modal : true,
 							appendTo : "form",
 							resizable : true,
 							//show: 'fade',
 							////hide: 'fade',
 							title:""+getLanguage("auto_1799")+"",
 						 
 							buttons : [
 									{
 										text : "<spring:message code='0000_close'/>",
 										"class" : "btn btn-primary btn-minier",
 										click : function() {

 											$("#MarkingReportDlg").dialog("close");
 										 
 										}
 									}  ],
 									
 							close : function() {
 								g_openExaminationMarkingReportInnerFun_callback();
 							},
 							gridComplete : function() { 
 							
 							},
 						});/* $("#MarkingReportDlg").dialog */
 	 				$("#MarkingReportDlg_iframe").attr("src", "/mainFrame/trainWeb/class/examinationMarkingReport.jsp?id="+param['id']+"&tableid="+param['tableid']+"&wfid="+param['wfid']+"&readonly=1&backtype=function&backfun=openExaminationMarkingReportInnerFunc_closedlg");//+"&memid="+param["memid"]);
					$("#MarkingReportDlg").dialog("open");
	 	 			}/* if(!openExaminationMarkingReportInner) */
				}/* openExaminationMarkingReportInnerFunc */
	</script>	
