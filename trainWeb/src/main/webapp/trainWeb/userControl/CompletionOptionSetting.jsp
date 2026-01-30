<%@ page language="java" contentType="text/html; charset=utf-8"
	pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
<div id="completionOptionSettingDlg">
	<div id="completionOptionVue">
		<button type='button' class="btn btn-primary " @click="addLine">{{langConfig.vue_addline}}</button>
		<ul class="setContent">
			<li class="head diF">
				<div style="width: 60px;text-align: center">{{langConfig.vue_no}}</div>
				<div class="desc" >{{langConfig.vue_option}}</div>
				<div class="setting">{{langConfig.vue_setting}}</div>
				<div class="operation">{{langConfig.vue_operation}}</div>
			</li>
			<li v-for="(option, i) in list" class="diF">
				<div style="width: 60px;text-align: center; line-height: 32px;color:#666">{{i+1}}</div>
			    <div class="desc">
			    	<input v-model="option.item" type="text" @input="filterSpecialCharacters($event,i)" :class="{'repeatDesc': option.item && descMap[option.item] && descMap[option.item].length > 1}"/>
			    </div>
			    <div class="setting diF">
			    	<div v-if="answerType === '0'"><input type="checkbox" v-model="option.setting"  value="isAnswer" />{{langConfig.vue_isAnswer}}</div>
			    	<div><input type="checkbox" v-model="option.setting"  value="lineBreak" />{{langConfig.vue_lineBreak}}</div>	
			    </div>
			    <div class="operation">
			    	<div class="deleteBtn deleteBgIcon icon" @click="deleteItem(i)"></div>
			    </div>
			</li>
		</ul>
	</div>
</div>
<script type="text/javascript" language="javascript">
	var openCompletionOptionSettingInner;
	
	(function(win) {
		// 多语言文案统一维护
		var langConfig = {
			"dialog_title": getLanguage("s_completion_0001"), // 选项设置
			"dialog_confirm": getLanguage("0000_ok"),
			"dialog_cancel":  getLanguage("0000_cancle"),
			"vue_no": getLanguage("4000_15"), // 序号
			"vue_addline": getLanguage("s_completion_0002"), // 新增选项
			"vue_option": getLanguage("s_completion_0003"), // 选项
			"vue_setting": getLanguage("s_completion_0004"), // 设置
			"vue_operation": getLanguage("s_completion_0005"), // 操作
			"vue_isAnswer": getLanguage("s_completion_0006"), // 答案项
			"vue_lineBreak": getLanguage("s_completion_0007"), // 添加换行
			"vue_error_repeat": getLanguage("s_completion_0008"), // 存在重复的答案项
		}
		var settingCallBack;
		//格式化成可以提交的数据
		function confirmFormat(list) {
			var answerStr = "";
			$.each(list, function(i, option){
				if(option.item){
					if(option.setting && option.setting.length > 0 && option.setting.indexOf("isAnswer") > -1) {
						answerStr = answerStr ? answerStr + ";" +option.item : option.item;
						// 删除isAnswer的标识
						list[i].setting.splice(option.setting.indexOf("isAnswer"), 1);
					}
				}
			})
			var obj = {
				"answerOptions": list,
				"answerStr":answerStr,
				"answerType": completionOptionVue.answerType
			}
			return obj;
		}
		// 把提交的数据格式化成组件可以识别的格式
		function initList(params) {
			var list = [];
			var str = params.data;
			var answerType = params.answerType || "0";
			var answer= params.answer;
			if(str){
				// 判断是否是对象， 不是字符串，则考虑是数组对象
				try{
					list = JSON.parse(str);
					var answerArr = answer.split(";");
					console.error("开启格式化答案项")
					// 格式化答案项
					$.each(list, function(i, option) {
						if(answerArr.indexOf(option.item) > -1){
							list[i].setting.push("isAnswer");
						}
					})
				}catch(e) {
					var arr = str.split(";")
					var answerArr = answer.split(";");
					for(var i=0; i < arr.length; i++){
						 if(arr[i] !== "<br/>"){
							 var obj = {
								"item": arr[i],
								"setting": [],
							 }
							 if(answerType === "0" && answerArr.length > 0){
								 if(answerArr.indexOf(arr[i]) > -1){
									 obj.setting.push("isAnswer");
								 }
							 }
							 if(arr[i+1] === "<br/>"){
								 obj.setting.push("lineBreak");
								 i = i + 1;
							 }
							 list.push(obj)
						 }
					}
				}
				
			}else{
				var defaultItem = Object.assign({}, completionOptionVue.defaultItem);
				list.push(defaultItem);
			}
			completionOptionVue.list = [];
			completionOptionVue.list = list;
			completionOptionVue.answerType = answerType;
		}
		var completionOptionVue = new Vue({
			el: "#completionOptionVue",
			data: function() {
				return {
					langConfig: langConfig,
					defaultItem: {
						"item": "",
						setting: []
					},
					list: [
						{
							"item": "",
							setting: []
						}
					],
					answerType: "0", // 0代表简单类型， 可以设置答案项
					descMap: {},
				}
			},
			methods: {
				addLine: function() {
					var _this = this;
					var newItem = Object.assign({}, _this.defaultItem);
					_this.list.push(newItem);
				},
				deleteItem: function(i) {
					this.list.splice(i, 1)
				},
				filterSpecialCharacters: function(e, i) {
					var _this = this;
				    var value = e.target.value;
					if(value){
						value = value.replace(/[\-\!\"\'\?<>+]/g, "");
					}
					var newItem = Object.assign({}, _this.list[i]);
					newItem.item = value;
					_this.$set(_this.list, i, newItem);
					_this.checkValid();
				},
				checkValid: function() {
					// 校验：1. 是否存在重复的选项
					var _this = this;
					var descMap =  {};
					var flag = true;
					if(_this.list && _this.list.length > 0){
						// 遍历出所有的重复项
						$.each(_this.list, function(i, option) {
							if(option.item){
								if(descMap[option.item]){
									flag = false; 
									descMap[option.item].push(i)
								}else{
									descMap[option.item] = [i]
								}
							}
						})
					}
					_this.descMap = descMap;
					return flag;
				}
			}
		})
		$("#completionOptionSettingDlg").dialog({
			autoOpen : false,
			minWidth : 600,
			minHeight: 600,
			maxWidth: getContentWidth()/1.6,
			maxHeight: getContentHeight()/1.4,
			title : langConfig.dialog_title,
			modal : true,
			appendTo : "form",
			draggable : true,
			resizable : false,
			buttons : [{
				"text":langConfig.dialog_confirm,
				"class": "btn btn-primary btn-minier",
				"click": function() {
					var _this = completionOptionVue;
					var res = confirmFormat(_this.list);
					if(_this.checkValid()){
						settingCallBack(res);
						$(this).dialog("close");
					}else{
						OpenMsgDlg(langConfig.vue_error_repeat);
					}
				}
			},
			{
				"text": langConfig.dialog_cancel,
				"class" : "btn btn-default btn-minier",
				"click": function() {
					$(this).dialog("close");
				}
			} ],
			close : function() {
			}
		});
		openCompletionOptionSettingInner = function(params, callBack) {
			settingCallBack = callBack;
			initList(params);
			$("#completionOptionSettingDlg").dialog("open");
		}
	})(window)
	
</script>
<style>
	#completionOptionVue .setContent li{
		padding: 5px 0px;
	}
	#completionOptionVue .setContent .head div{
		font-weight: 700;
	    color: #3c4353;
	    line-height: 34px;
	    font-size: 14px;
	}
	#completionOptionVue .desc{
		flex: 1;
	    padding: 0 5px;
	}
	#completionOptionVue .desc input{
		width: 95%;
	}
	#completionOptionVue .setting{
		width: 160px;
	    padding: 0 5px;
        flex-wrap: wrap;
	}
	#completionOptionVue .setting>div{
		padding-right: 10px;
	}
	#completionOptionVue .operation {
		width: 60px;
	}
	#completionOptionVue .btn {
	    padding-top: 0px;
	    padding-bottom: 0px;
	    position: relative;
	    left: 100%;
	    transform: translateX(-100%);
	}
	#completionOptionVue .setContent .head{
		padding-top: 0px;
	}
	#completionOptionVue .setting input{
		position: relative;
		top: 2px;
	}
	#completionOptionVue .desc .repeatDesc{
		border-color: red;
	}
</style>
