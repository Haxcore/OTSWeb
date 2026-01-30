Vue.component('add-questionnaire-dialog', {
	  data: function () {
	    return {
	      count: 0
	    }
	  },
	  template: '<button v-on:click="count++">You clicked me {{ count }} times.</button>'
	});
Vue.component('delete-dialog', {
	  data: function () {
	    return {
	      init:function(){
	    	  	console.log(" "+getLanguage("auto_2609")+" ");
				$("#d-dialog").dialog(
						{ //成员管理窗口
							closeText : "<spring:message code='3000_40'/>",
							autoOpen : false,
							height : 300,
							width : 400,
							modal : true,
							appendTo : "form",
							//show: 'fade',
							////hide: 'fade',
							buttons : [
									{
										text : ""+getLanguage("0000_ok")+"",
										"class" : "btn btn-primary btn-minier",
										click : function() {
											var Title = $("#d-dialog").dialog(
													"option", "title");
											$(this).dialog("close");
										}
									}, {
										text : ""+getLanguage("0000_cancle")+"",
										"class" : "btn btn-primary btn-minier",
										click : function() {
											$(this).dialog("close");
										}
									} ],
							close : function() {
								$(this).dialog("close");
							}
						});
	      }, 
	    }
	  },
	  template: '<div id="d-dialog"><form><button v-on:click="confirm">'+getLanguage('0000_ok')+'</button><button v-on:click="confirm">'+getLanguage('0000_cancle')+'</button></form></div>'
	});
