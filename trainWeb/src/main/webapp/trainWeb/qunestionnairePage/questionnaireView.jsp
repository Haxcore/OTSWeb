
<%@ page language="java" contentType="text/html; charset=utf-8"
	pageEncoding="utf-8"%>
	<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
 
 	 <div id="QuestionnarieViewDlg">
 	 <iframe  id="QuestionnarieViewDlg_iframe" style="width:99%;height:99%"/>
 	 </div>
 	 
 	 
 	 	<script type="text/javascript">
 	 	
 	 	var g_openQuestionnarieViewInner=false;
 	 	function openQuestionnarieViewInner( param)
		{ 
 	 		if(!g_openQuestionnarieViewInner)
 	 			{
 	 		 
 	 			g_openQuestionnarieViewInner=true;
 	 			$("#QuestionnarieViewDlg").dialog(
 						{
 							closeText : ""+getLanguage("0000_close")+"",
 							autoOpen : false,
 							height :getClientHeight() - 200,
 							width : getClientWidth() - 130,
 							modal : true,
 							appendTo : "form",
 							resizable : true,
 							//show: 'fade',
 							////hide: 'fade',
 							title:""+getLanguage("4000_00")+"",
 						 
 							buttons : [
 									{
 										text : "<spring:message code='0000_close'/>",
 										"class" : "btn btn-primary btn-minier",
 										click : function() {

 											$("#QuestionnarieViewDlg").dialog("close");
 										 
 										}
 									}  ],
 							close : function() {
 							}
 						});
 	 			
 	 		 
 	 			}
 	 		
 	 		$("#QuestionnarieViewDlg_iframe").attr("src", "/mainFrame/trainWeb/class/questionnaireExam.jsp?id="+param['id']+"&readonly=1"+"&memid="+param["memid"]+"&answerid="+param["answerid"]+"&pre=true");
			$("#QuestionnarieViewDlg")
			.dialog("open");
		}
 	 	
 	 	
 	 	</script>	
