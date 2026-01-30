<%@ page language="java" contentType="text/html; charset=utf-8"
    pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>

<div id="courseQuestionnaireMsgDlg" class="row-fluid">
	<iframe scrolling="auto" frameborder="0" id="contentQpage"
		class="contentframe" width="100%"></iframe>
</div>

<script type="text/javascript" language="javascript">

    var courseQDlgCallBack = null;
	var g_OpenCourseQuestionnaireMgrDlgInner = false;

    function openCourseQuestionnaireMgrDlgInner(src,callBack) {
 
    	
        courseQDlgCallBack = callBack;
        
        if (!g_OpenCourseQuestionnaireMgrDlgInner) {
        	g_OpenCourseQuestionnaireMgrDlgInner = true;
        	  	
        
            $("#courseQuestionnaireMsgDlg").dialog({
                autoOpen: false,
            	width:getClientWidth()-100,
            	height:getClientHeight()-100,
                title: ""+getLanguage("3000_131")+"",
                modal: true,
                appendTo: "form",
                draggable: true,
                resizeable: true,
                //show: 'fade',
                ////hide: 'fade',
                buttons:
                	[
                        {
                        	text:"<spring:message code='0000_ok'/>",
                            "class": "btn btn-primary btn-minier",
                            click: function () {
                            	$(this).dialog("close");
                            }
                        },/*button确定  */
         				 
                    ],/* 按钮 */
                close: function () {
                	if (courseQDlgCallBack != null && typeof this.courseQDlgCallBack != 'undefined') {
                	    courseQDlgCallBack();
                	}
                }
            });
        	$("#contentQpage").css("height", (getClientHeight()- 331 )+"px");
        } 
        sessionStorage.setItem("cPubState","0");
    	$("#contentQpage").attr("src",src);
        $("#courseQuestionnaireMsgDlg").dialog("open");
        return false;
    }
	 
    
   
</script>
