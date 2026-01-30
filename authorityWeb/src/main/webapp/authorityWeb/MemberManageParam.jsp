<%@ page language="java" contentType="text/html; charset=utf-8"
    pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
 
<div id="setParamDialog">
	<span><spring:message code="auto_646"/>1: </span>
	<input id="departmentName" value="param"/>
	<span><spring:message code="auto_646"/>2: </span>
	<input id="employeeName" value="param"/>
</div>
<script type="text/javascript">
function DialogInit(itemId,roleId){
	//ajax请求   填写参数 if(isSelected){初始化请求}
	  $.ajax({
	            url: "/mainFrame/authorityWeb/queryParamData",
	            type: "post",
	            data:{"itemId":itemId,"roleId":roleId, "token":sGet("token")},
	            dataType: "json",
	            success: function (data) {
						$("#departmentName").val(data["departmentName"]);
						$("#employeeName").val(data["employeeName"]);
	            },
	            cache: false,
	            async: true,
	            error: function (e) {    
	            }
	        });
	        
	        
};
function getParamData(){
		return {"departmentName":$("#departmentName").val(),"employeeName":$("#employeeName").val()};
};
</script>

