<%@ page language="java" contentType="text/html; charset=utf-8"
    pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<style>
    #captchaControlDlg{
        padding: 0 30px;
        margin-bottom: 35px;
    }
    #captchaCanvas {
        border: 1px solid #ccc;
        margin-top: 20px;
        width: 200px;
        height: 80px;
        margin-right: 20px;
    }
    .captcha_container{
        display: flex;
        align-items: center;
        margin-bottom: 20px;
    }
    #refreshBtn{
        background: #ecf5ff !important;
        color: #409EFF !important;
        border-color: #b3d8ff !important;
        border-radius: 15px;
        border-width: 1px !important;
        box-shadow: 1px 2px 4px 3px rgba(0,0,0,0.1) !important;
    }
    .ui-dialog-titlebar-close {
      display: none; /* Hide the close button */
    }
</style>
<div id="captchaControlDlg" class="row-fluid">
    <div class="captcha_container">
        <canvas id="captchaCanvas"></canvas>
        <button type='button' class="btn btn-primary btn-minier" id="refreshBtn"><spring:message code='x_0676'/></button>
    </div>
    
    <input type="text" id="captchaInput" placeholder="<spring:message code='z_0738'/>" style="width: 200px;"> 
 


</div>

<script type="text/javascript" language="javascript">
    var captchaControlFlag = false
    var captchaControlCallBack = null;
	var captchaControlParam = false;
	var captchaControlDlg = false;
    var codetxt = ''

    function openCaptchaControlDlgInner(param, callBack) {

        selectCourseCallBack = callBack;
        captchaControlParam = param;
        console.log('----------openCaptchaControlDlgInner------------------');
        if (!captchaControlFlag) {
        	captchaControlFlag = true;

            captchaControlDlg = $("#captchaControlDlg").dialog({
                autoOpen: false,
                closeOnEscape:false, // 设置关闭按钮不可见
            	width:400,
                title: ""+getLanguage("y_0105")+"",
                modal: true,
                appendTo: "form",
                draggable: true,
                resizeable: true,
                buttons:
                	[
                        {
                        	text:"<spring:message code='0000_ok'/>",
                            "class": "btn btn-primary btn-minier",
                            click: function () { 
                                checkCaptcha()

                            }
                        }
                    ],
            });
        } 

        // 初始化验证码
        codetxt = generateCode();
        drawCode();

        captchaControlDlg.dialog("open");
        return false;

    }

    // 生成随机验证码
    function generateCode() {
        var chars = "0123456789ABCDEFGHIJKLMNOPQRSTUVWXTZabcdefghiklmnopqrstuvwxyz";
        var codeLength = 4;
        var code = "";
        for (var i = 0; i < codeLength; i++) {
            var randomIndex = Math.floor(Math.random() * chars.length);
            code += chars.charAt(randomIndex);
        }
        return code;
    }

    // 在Canvas上绘制验证码
    function drawCode() {
        var canvas = document.getElementById("captchaCanvas");
        var ctx = canvas.getContext("2d");
        ctx.clearRect(0, 0, canvas.width, canvas.height);
        ctx.font = "44px Arial";
        ctx.fillStyle = "#3d3d3d";
        // 设置字体变形效果
        ctx.transform(1, 0, 0.5, 1, 0, 0); // 水平方向压缩变形

        var textWidth = ctx.measureText(codetxt).width;
        var posX = (canvas.width - textWidth) / 2; // 居中计算
        var posY = canvas.height / 2; // 垂直居中
        
        ctx.fillText(codetxt, posX, posY);

        // 添加干扰线
        for (var i = 0; i < 15; i++) {
            ctx.beginPath();
            ctx.moveTo(Math.random() * canvas.width, Math.random() * canvas.height);
            ctx.lineTo(Math.random() * canvas.width, Math.random() * canvas.height);
            ctx.strokeStyle = '#'+Math.floor(Math.random()*16777215).toString(16);
            ctx.stroke();
        }

          // 恢复canvas的变形状态
        ctx.setTransform(1, 0, 0, 1, 0, 0);
    }

    $('#refreshBtn').click(function() {
        codetxt = generateCode();
        drawCode();
    });

    function checkCaptcha(){
        var inputCaptcha = $('#captchaInput').val();
        if(IsNull(inputCaptcha)){
            OpenMsgDlg(getLanguage('z_0738'))
            return
        }
        if (inputCaptcha === codetxt.toLocaleLowerCase()) {
            if(selectCourseCallBack){
                selectCourseCallBack('success')
            }
            $('#captchaInput').val('')
            captchaControlDlg.dialog("close");
            OpenMsgDlg(getLanguage('x_0677'))
            return

        } else {
            $('#captchaInput').val('')
            OpenMsgDlg(getLanguage('x_0678'))
            codetxt = generateCode();
            drawCode();
            return
        }

        
    }
   

	
</script>
