Vue.component('select-input', {
	props: {
		selectdata: {
			type: Object,
			default: function() {
				return {}
			},
		},
		search: {
			type: Boolean,
			default: true, //search和 select 两种形式
		},
		required: {
			type: Boolean,
			default: false,
		},
		placeholder: {
			type: String,
			default: "",
		},
		optionsarray: {
			type: Array,
			default: function() {
				return []
			},
		}
	},
	data() {
		return {
			showOptions: false,
			searchText: "",
			originText: "",
			optionsList: [],
		}
	},
	template: `<div class="selectCom">
			<div class="selectWrap">
				<div class="selectInputInfo">
					<input 
						type="text" 
						:readonly="!search"  
						:placeholder="placeholder" 
						v-model="searchText" 
						@input="inputChanged($event)" 
						@focus="inputFocus($event)" 
						@blur="inputBlur" 
						@click="inputClick"/>
				</div>
				<ul class="options" v-if="showOptions && search">
					<li  v-for="(option, i) in optionsList" >
						<div @click="function(e) {select(e, option, i)}">{{option.label}}</div>
					</li>
				</ul>
				<ul class="options" v-if="showOptions && !search">
					<li  v-for="(option, i) in optionsarray" >
						<div @click="function(e) {select(e, option, i)}">{{option.label}}</div>
					</li>
				</ul>
			</div>
		</div>`, 
	watch: {
		"selectdata": {
			handler (newVal, oldVal) {
				this.searchText = newVal.label || "";
				this.originText = newVal.label || "";
			},
			deep: true,
			immediate: true
		},
		"optionsarray": function(newVal, oldVal) {
			if(newVal && newVal.length > 0){
				this.optionsList = [];
				this.optionsList = newVal;
			}
		}
	},
	methods: {
		/**
		 * 格式化数据
		 * 1. 去掉不支持的类型 （需要确定筛选项是否可以增加批量筛选）
		 * 2. 格式化成可渲染的样式 
		 * */
		formatDataList(mapArr, list){
			var that = this;
			var array = [];
			for(var i=0; i < list.length; i++){
				var option = list[i];
				var obj = {
					label: "",
					value: {}
				};
				if(option.cell[3] === ""+getLanguage("4000_22")+"" || option.cell[3] === ""+getLanguage("4000_judgeQuetion")+""){
					for(var t=0; t < mapArr.length; t++ ){
						var name = mapArr[t];
						obj.value[name] = option.cell[t];
						if(name === "name"){
							obj.label =  option.cell[t]
						}
					}
					array.push(obj);
				}
			}
			that.optionsList = [];
			that.optionsList = array;
		},
		searchData (name) {
			var that  = this;
			name = name || '';
			var formData = new FormData();
			formData.append("querycolumn", '["id","code","name","type" ]');
			formData.append("idcolumn", "id");
			formData.append("id", "149c90e4-a674-49b8-bae5-b700848e266b");
			formData.append("type", "forCourse");
			formData.append("rows", 30);
			formData.append("page", 1);
			formData.append("name", name);
			formData.append("_search", false);
			formData.append("nd", new Date().getTime());
			formData.append("sidx", "name");
			formData.append("sord", "asc");
			formData.append("filter", -1);
			formData.append("token", sGet("token"));
			$.ajax({
				url : "/mainFrame/trainWeb/selectRepositoryQuestion",
				type : "post",
				data : formData,
				dataType : "json",
				success : function(data) {
					if(data && data.rows.length > 0){
						that.formatDataList(["id","code","name","type" ], data.rows);
					}else{
						that.optionsList = [];
					}
				},
				processData : false, // jQuery不要去处理发送的数据
				contentType : false, // jQuery不要去设置Content-Type请求头
				async : true,
				error : function(data) {
					console.error(""+getLanguage("auto_1156")+"  error",data)
				}
			}); 
		},
		inputChanged($event){
			var that = this;
			if(that.search){
				that.searchTimeout && clearTimeout(this.searchTimeout);
				// 延迟500ms进行请求
				that.searchTimeout = setTimeout(function() {
					that.searchData($event.target.value)
				}, 300)
			}
			
		},
		inputFocus() {
			this.showOptions = true;
			var that = this;
			if(that.search){
				this.searchText = "";
				that.searchTimeout && clearTimeout(this.searchTimeout);
				// 延迟500ms进行请求
				that.searchTimeout = setTimeout(function() {
					that.searchData()
				}, 300)
			}
			
		},
		inputBlur() {
			var that = this;
			setTimeout(function() {
			 	that.showOptions = false;
				that.searchText = that.originText;
			}, 300)
		},
		inputClick() {
			console.error(""+getLanguage("auto_1157")+"")
		},
		select (e, option, i) {
			 this.$emit('select', option);
			
		}
	}
	
})