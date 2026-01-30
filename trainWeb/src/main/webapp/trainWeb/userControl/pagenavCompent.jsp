
<%@ page language="java" contentType="text/html; charset=utf-8"
	pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
<template id="pagenavTemplate">
<div class="row pagination-wrap text-center"
	style="margin: 0px; padding: 0px">
	<ul class="pagination" id="nav">
		<li style="cursor: pointer;"><a v-on:click='reload' v-bind:id="id+'-1'"
			oper="pre" style="cursor: pointer;"><span v-on:click='reload'
				v-bind:id="id+'0'" class="fa fa-chevron-left"></span>&nbsp;{{prev}} </a></li>


		<li style="cursor: pointer;" v-for="(item ,i) in data" :key="i"><a
			v-bind:id="id+'+'+ item" style="cursor: pointer;"
			:class="!hasselect(item)?'':'navActive'" v-on:click='reload'>{{item}}</a></li>

		<li style="cursor: pointer;"><a v-on:click='reload' v-bind:id="id+'-2'"
			style="cursor: pointer;">{{next}} <span v-on:click='reload' v-bind:id="id+'-3'"
				class="fa fa-chevron-right"></span></a></li>
	</ul>
</div>

</template>
<style>
.navActive {
	color: #1c6ca2 !important;
	background-color: #eaeff2 !important;
	border-color: #c1d1d7 !important;
	z-index: 1;
}
</style>

<script type="text/javascript">
	var g_Initpagenav = false;

	function InitpagenavInner() {

		if (!g_Initpagenav) {
			g_Initpagenav = true;

			Vue.component('pagenav'/*名字不能有大寫*/, {
				template : $('#pagenavTemplate').html(),
				props : {
					data : null,
					reloadcallback : null,
					total : 0,
					id : "",

				},
				data(){
					return{
						prev:''+getLanguage('y_0043'),
						next:''+getLanguage('y_0044'),
					}
				},
				computed : {
					hasselect : function() {
						return function(e) {
							if (typeof (this.cur) == 'undefined') {
								this.cur = 1;
							}
							return parseInt(e) == parseInt(this.cur);
						}
					}
				},
				methods : {
					reload : function(e) {

						if (IsNull(e.target.id)) {

							return;
						}
						if (e.target.id == this.id+'-1' || e.target.id == this.id+'0') {

							if (parseInt(this.cur) > 1) {
								this.reloadcallback(parseInt(this.cur) - 1);
								this.cur = parseInt(this.cur) - 1;

							}
							return;
						}
						if (e.target.id == this.id+'-2' || e.target.id == this.id+'-3') {

							if (parseInt(this.cur) < this.total) {
								this.reloadcallback(parseInt(this.cur) + 1);
								this.cur = parseInt(this.cur) + 1;

							}
							return;
						}
						
						var t = e.target.id.split("+");
			 
						this.reloadcallback(t[1]);
						this.cur = t[1];

					}
				}

			});

		}

	}
</script>
