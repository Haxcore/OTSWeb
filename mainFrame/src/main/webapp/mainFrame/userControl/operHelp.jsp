<%@ page language="java" contentType="text/html; charset=utf-8"
	pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="utf-8">
<title>Insert title here</title>
</head>
<style>
.vertical-steps {
    display: flex;
    flex-direction: column;
    margin: 20px 50px;
}

.step {
    display: flex;
    align-items: center;
    margin-bottom: 30px;
    position: relative;
}

.step:before {
    content: '';
    position: absolute;
    left: 15px;
    top: 30px;
    height: 100%;
    width: 2px;
    background-color: rgba(64 158 255 / 80%);
}

.step:last-child:before {
    display: none;
}

.step-circle {
    width: 30px;
    height: 30px;
    color: #fff;
    background-color: rgba(64 158 255 / 80%);
    border-radius: 50%;
    display: flex;
    justify-content: center;
    align-items: center;
    font-weight: bold;
}

.step-title {
    margin-left: 10px;
    display: flex;
    align-items: center;
}
</style>
<body>

<form>

    <div id="operHelpDom" style="display: none;">
        <div class="vertical-steps">
            <div class="step">
                <div class="step-circle">1</div>
                <div class="step-title">
                    <span><spring:message code='z_1016'/></span>
                </div>
            </div>
            <div class="step">
                <div class="step-circle">2</div>
                <div class="step-title">
                    <span><spring:message code='z_1017'/></span>
                    <img src="/mainFrame/mainFrame/images/VxSwitchTool.ico" alt="<spring:message code='z_1018'/>" width="30">
                </div>
            </div>
            <div class="step">
                <div class="step-circle">3</div>
                <div class="step-title">
                    <span><spring:message code='z_1019'/></span>
                    <img src="/mainFrame/mainFrame/images/Factory.png" alt="<spring:message code='z_1020'/>" width="30">
                    <span><spring:message code='z_1021'/></span>
                </div>
            </div>
            <div class="step">
                <div class="step-circle">4</div>
                <div class="step-title">
                    <span><spring:message code='z_1022'/></span>
                    <img src="/mainFrame/mainFrame/images/run-sel.png" alt="<spring:message code='z_1023'/>" width="30">
                    <span><spring:message code='0000_ok'/><spring:message code='z_1024'/></span>
                </div>
            </div>
            <div class="step">
                <div class="step-circle">5</div>
                <div class="step-title">
                    <span><spring:message code='z_1025'/></span>
                    <img src="/mainFrame/mainFrame/images/stop-sel.png" alt="<spring:message code='auto_2100'/>" width="30">
                    <span><spring:message code='z_1026'/></span>
                </div>
            </div>
            <div class="step">
                <div class="step-circle">6</div>
                <div class="step-title">
                    <span><spring:message code='z_1027'/></span>
                </div>
            </div>
          </div>


        <div>

    </div>

</form>
    

<script type="text/javascript">

var  operHelpDlg = null
var  operHelpDlgParam = null
var  operHelpDlgInner = false


function openWuHanHelpInner (param) {
        
    if( !operHelpDlgInner){

         operHelpDlgInner = true
    
         operHelpDlg = $("#operHelpDom").dialog({
            autoOpen : false,
            width : getContentWidth()*0.3,
            height:getClientHeight()*0.6,
            modal : true,
            title:getLanguage("z_1015"),
            appendTo : "form",
            draggable : true,
            resizeable : false,
            buttons : [{
                    text : "<spring:message code='0000_ok'/>",
                    "class" : "el-button el-button--primary el-button--mini",
                    click : function() {
                        operHelpDlg.dialog("close");
                    }
                },
                {
                    text : "<spring:message code='0000_cancle'/>",
                    "class" : "el-button el-button--mini",
                    click : function() {
                        operHelpDlg.dialog("close");
                    }
                }
            ],
            close : function() {
                 operHelpDlg.dialog("close");
            },
        });
    }
   
     operHelpDlg.dialog("open");

	return false;
}


</script>
</body>
</html>
