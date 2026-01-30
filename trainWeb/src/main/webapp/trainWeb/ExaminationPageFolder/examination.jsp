<%@ page language="java" contentType="text/html; charset=utf-8" pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
<div id="examinationDlg">
	 <iframe  id="examinationDlg_iframe" style="width:99%;height:99%"/>
</div>
 	 
<script type="text/javascript">

 	 	var isOpen=false;
 	 	
 	 	function openExaminationInnerFunc(param)
		{
 	 		if(!isOpen)
 	 			{
 	 				openExaminationInner=true;
	 	 			$("#examinationDlg").dialog({
 							closeText : ""+getLanguage("0000_close")+"",
 							autoOpen : false,
 							height :getClientHeight() - 100,
 							width : getClientWidth() - 80,
 							closeOnEscape:false,
 							modal : true,
 							appendTo : "form",
 							resizable : true,
 							//show: 'fade',
 							////hide: 'fade',
 							title:param['title'],
 						 
 							buttons : [
 									{
 										text : "<spring:message code='0000_close'/>",
 										"class" : "btn btn-primary btn-minier",
 										click : function() {
 											
 											OpenConfirmDlg(""+getLanguage("auto_2274")+"", function(data) {
												
 			 									$("#examinationDlg").dialog("close");
 			 									
 			 								}, null);
 										 
 										}
 									}  ],
 									
 							close : function() {

								var refExamVue = document.getElementById("examinationDlg_iframe").contentWindow.getCurrnetVue();
								if (refExamVue) {
									refExamVue.$destroy();//主动销毁vue
								}
								document.getElementById("examinationDlg_iframe").contentWindow.closed();
								$("#examinationDlg").dialog("close");


 							},
 							gridComplete : function() { 
 							
 							},
 							open:function(event,ui){
 								$('.ui-dialog-titlebar-close').hide();
 							}
 						});/* $("#ExaminationDlg").dialog */
 					var srcUrl="/mainFrame/trainWeb/class/examinationExam.jsp?paperId="+param['paperId']+"&parentId="+param["parentId"]+
							 "&rootId="+param["rootId"]+"&memid="+param["memid"]+"&back="+param["back"]+"&type="+param["type"]+
							 "&switchTime="+param["switchTime"]+"&canSwitch="+param["canSwitch"]+"&canCheckOnline="+param["canCheckOnline"]+"&checkOnlineTime="+param["checkOnlineTime"];
 	 				if(!IsNull(param["isExercise"])){
 	 					srcUrl=srcUrl+"&isExercise="+param["isExercise"];
 	 				}
 					$("#examinationDlg_iframe").attr("src", 
 	 						srcUrl);
					$("#examinationDlg").dialog("option","title", param['title']).dialog("open");
	 	 			}/* if(!openExaminationViewInner) */
				}/* openExaminationViewInnerFunc */
	</script>	
