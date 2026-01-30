<%@ page language="java" contentType="text/html; charset=utf-8"
	pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="utf-8">
<title>Insert title here</title>
</head>
<body>

	<template id="routerTemplate">



		<div class="el-breadcrumb">
			<span  style="cursor: pointer" v-on:click='gotoroute' v-bind:href=item.url
				v-for="(item , i) in data"> {{item.title}} </span>
		</div>
 
	</div>
	</template>

	<script type="text/javascript">
		function InitrouterTemplate() {

			Vue.component('router'/*名字不能有大寫*/, {
				template : $('#routerTemplate').html(),
				props : {
					data : null
				} 
				,
				methods : {

					gotoroute : function(e) {
						 var url = $(e.target).attr("href");
						if(!IsNull(url))
					 { 
						parent.AddItem(url);
					 }
					}
				}
			});
		}
	</script>
</body>
</html>
