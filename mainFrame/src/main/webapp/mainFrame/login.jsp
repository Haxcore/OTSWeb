<%@ page language="java" contentType="text/html; charset=utf-8"
	pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="description" content="User login page" />
    <meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=1.0" />
    <title>Login Page - SUPCON OTS</title>

    <%@ include file="../commonResource/jsp/head.jsp"%>
    <script src="/mainFrame/commonResource/js/JqueryUI/js/jquery.cookie.js"></script>
    <script src="/mainFrame/commonResource/theme/assets/js/jqGrid/i18n/grid.locale-cn.js" ></script>


    <script type="text/javascript" src="/mainFrame/commonResource/js/vueComponent/LoginPage.js?v=<spring:message code='jsVersion'/>"></script>
    <link rel="stylesheet" href="/mainFrame/commonResource/css/login.css" />

    <script type="text/javascript" src="/mainFrame/trainWeb/css/eui.js"></script>
    <link rel="stylesheet" href="/mainFrame/trainWeb/css/eui.css" type="text/css" /> 

    <script type="text/javascript" src="/mainFrame/commonResource/js/crypto-js.min.js" ></script>

    <style>
        .login-container{
            margin: 0 auto;
        }
    </style>
</head>
<body>
    <form enctype="multipart/form-data">
        <div class="web-container">
            <div id="login-container">
                <login-page></login-page>
            </div>
        </div>
    
    </form>
    

<script type="text/javascript">
    $(function() {

        login_BarVue = new Vue({
        el: "#login-container",
        data() {
            return {}
        },
        methods: {
        }


        });
    });
</script>  
</body>
</html>