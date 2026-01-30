<%@ page language="java" contentType="text/html; charset=utf-8"
    pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
 
<div id="setParamDialog">
	<input id="addEnable" type="checkbox" />
	<input id="param2"/>
	<input id="param3"/>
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
						$("#addEnable").prop("checked",data["addEnable"]);
						$("#param2").val(data["param2"]);
						$("#param3").val(data["param3"]);
	            },
	            cache: false,
	            async: true,
	            error: function (e) {    
	            }
	        });
};
function getParamData(){
		var isChecked=$("#addEnable").prop('checked');
		return {"addEnable":isChecked,"param2":$("#param2").val(),"param3":$("#param3").val()};
};
</script>

