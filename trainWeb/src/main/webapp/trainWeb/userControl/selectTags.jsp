<%@ page language="java" contentType="text/html; charset=utf-8"
	pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
<script type="text/javascript" src="/mainFrame/trainWeb/css/eui.js"></script>
<link rel="stylesheet" href="/mainFrame/trainWeb/css/eui.css" type="text/css" />

<template id="tagselect">
	<div style="margin-left:-20px">
		<el-select v-model="data.values"  multiple collapse-tags style="margin-left: 20px;" placeholder="<spring:message code='auto_626'/>">
		    <el-option
		      v-for="item in data.options"
		      :key="item.value"
		      :label="item.label"
		      :value="item.value">
		    </el-option>
	  </el-select>
  	</div>
</template>
<script type="text/javascript" language="javascript">
	Vue.component('tags', {
		template : $('#tagselect').html(),
		props:['data'],
/* 		mounted: function () {
			var obj=this;
			PostRequest("/mainFrame/trainWeb/queryTrainTags",
					function(data) {
				debugger;
				obj.$parent.$set(obj.$parent,'tag',data);
					});
		} */
	});

</script>
