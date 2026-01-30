<%@ page language="java" contentType="text/html; charset=utf-8"
    pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>

<div id="courseMsgDlg" class="row-fluid">
	<iframe scrolling="auto" frameborder="0" id="contentpage"
		class="contentframe" width="100%"></iframe>
</div>

<script type="text/javascript" language="javascript">

    var courseDlgCallBack = null;
    var g_OpenCourseMgrDlgInner = false;
    var g_cid="";
    var g_cstate="";
    var g_backid="";
    var g_iclass="";
    var g_type="";

    function openCourseMgrDlgInner(params,callBack) {

        g_cid=params.id;
        g_cstate=params.pstate; 
        g_backid=params.backid;
        g_iclass=params.iclass;
        g_type=params.type;
    	
        courseDlgCallBack = callBack;
        
        if (!g_OpenCourseMgrDlgInner) {
        	g_OpenCourseMgrDlgInner = true;
        	  	
        
            $("#courseMsgDlg").dialog({
                autoOpen: false,
            	width:getClientWidth()-200,
            	height:getClientHeight()-200,
                title: ""+getLanguage("3000_90")+"",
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
                	courseDlgCallBack();
                }
            });
        	$("#contentpage").css("height", (getClientHeight()- 331 )+"px");
        } 
        sessionStorage.setItem("cPubState","0");
        $("#contentpage").attr("src","/mainFrame/trainWeb/course/course.jsp?id="+g_cid+"&from=ApplyTrainPlanActive&backid=" + g_backid +  "&type="+g_type+"&iclass=" + g_iclass);                

         $("#contentpage").show();//解决对话框中iframe在不同页面打开后，打开时display=none的问题
    	
        $("#courseMsgDlg").dialog("open");
        return false;
    }
	 
    
   
</script>
