<%@ page language="java" contentType="text/html; charset=utf-8"
    pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<link rel="stylesheet"  type="text/css" media="screen" href="/mainFrame/webchat/dist/converse.min.css" />
<script type="text/javascript" charset="utf-8" src="/mainFrame/webchat/dist/converse.min.js"></script>

<div id="selectWebChatDlg" class="row-fluid">
	 
	<!-- <div class="web-container" style="display: flex;flex: 1;">
        <converse-root></converse-root>
	</div>  -->
 
	<iframe scrolling="auto" frameborder="0" id="webChatPage"  style="display: none;width: 100%;height:100%;"></iframe>

</div>

<script type="text/javascript" language="javascript">

	var selectWebChatDlgCallBack = null;
	var selectWebChatDlgParams = null;
	var g_openSelecteWebChatInner = false;

    function openSelecteWebchatInner(params,callBack) {
 
        selectWebChatDlgCallBack = callBack;
		selectWebChatDlgParams=params;

		
        if (!g_openSelecteWebChatInner) {
			g_openSelecteWebChatInner = true;
			
			 

			$("#selectWebChatDlg").dialog({
                autoOpen: false,
                title: "聊天室",
                modal: true,
                appendTo: "form",
                draggable: true,
				resizeable: true,
				closeOnEscape:true,
				open:function(e,ui){
					$(".ui-dialog-titlebar-close").show();
				},
				height: getContentHeight()/1.11,
				width: getClientWidth()/1.3,
                //show: 'fade',
                ////hide: 'fade',
                buttons:
                	[
         				// {
                        // 	  text:"<spring:message code='3000_40'/>",
                        //     "class": "btn btn-default btn-minier",
                        //     click: function () {
                        //         $(this).dialog("close");
                        //     }
                        // }
                    ],/* 按钮 */
                close: function () {

                }
            });
		}
		
		$("#webChatPage").attr("height", (getContentHeight()) + "px");
		$("#webChatPage").attr("src","/mainFrame/mainFrame/webchat.jsp");
		$("#webChatPage").show();//解决对话框中iframe在不同页面打开后，打开时display=none的问题

        $("#selectWebChatDlg").dialog("open");
        return false;
    }
 
   
</script>
