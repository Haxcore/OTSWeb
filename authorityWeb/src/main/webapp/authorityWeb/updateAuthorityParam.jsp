<%@ page language="java" contentType="text/html; charset=utf-8"
    pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
 
<div id="setParamDialog">
 	<span><spring:message code="auto_646"/>1: </span><span class="required_prompt">*</span>
	<input id="canAdd"/>
	<span><spring:message code="auto_646"/>2: </span><span class="required_prompt">*</span>
	<input id="whoCan"/>
</div>
<script type="text/javascript">
function getParamData(){
		return {"param1":"true","param2":"All","whatCanAdd":"All"};
}
</script>

