Vue.component('table-select-mode', {
	props: {
		label: {
			type: String,
			default:"", 
		},
		data: Object,
		bind: {
			type: String,
			default: "",
		},
		multiselect: {
			type: Boolean,
			default: true,
		}
	},
	data: function() {
		return {
			newData:{},
			labelStr: getLanguage("auto_1158")
		}
	},
	template: `<div class="selectInfoCom">
		<div class="title">{{labelStr+Object.keys(data).length}}</div>
		<ul class="">
			<li v-for="(value, key, index) in data">
				<div class="close-icon" v-on:click="function(e){deleteFunc(e, value)}"></div>
				<div class="tomit cont" v-html="value.title || value.name" ></div>
			</li>
		</ul>
	</div>`, 
	methods: {
		deleteFunc(e, item){
			if(!this.bind){
				return;
			}
			var newSelectData = Object.assign({},this.newData );
			delete newSelectData[item.cloneSourceId || item.id]			
			$(this.bind).setSelection(item.cloneSourceId || item.id, false);
			this.$emit('change-func', newSelectData);
		}, 
		formatData(ids, status) {
			if(!this.bind){
				return;
			}
			var newSelectData = Object.assign({},this.newData );
			if(this.multiselect){
				if (status) { // 每一次取消选中时，将该行id添加到SelectList中
					 if(Array.isArray(ids)){
						  for (var i = 0; i < ids.length; i++) {
					        	var rowid = ids[i];
					            if (!newSelectData[rowid]) {//每一次勾选时，检查该行是否在SelectList中，
					            	var rowData = $(this.bind).jqGrid('getRowData', rowid);
					            	newSelectData[rowid] = rowData;
					            }
					        }
					 }else{
						  if (!newSelectData[ids]) {//每一次勾选时，检查该行是否在SelectList中，
				        	  var rowData = $(this.bind).jqGrid('getRowData', ids);
				        	  newSelectData[ids] = rowData;
				          }
					 }
			    } else {
			    	if(Array.isArray(ids)){
			    		for (var i = 0; i < ids.length; i++) {
				        	var rowid = ids[i];
				            if (newSelectData[rowid]) {//每一次勾选时，检查该行是否在SelectList中，
				            	 delete newSelectData[rowid];
				            }
				        }
			    	}else{
			    		if (newSelectData[ids]) {//每一次勾选时，检查该行是否在SelectList中，
				            delete newSelectData[ids];
				        }
			    	}
			    }	
			}else{
				var rowData = $(this.bind).jqGrid('getRowData', ids);
				newSelectData = {};
	        	newSelectData[ids] = rowData;
			}
			this.$emit('change-func', newSelectData);
			
		},
		gridComplete: function() {

			if(!this.bind){
				return;
			}
			var newSelectData = Object.assign({},this.newData );
			var ids =  $(this.bind).jqGrid('getDataIDs');

			//# 标签中删除未刷新影响题目中题目的保留
			//判断已选中的行是否在表格数据中，若不存在则删除不存在的行数据
			// if(ids.length > 0){			
			// 	var keys=Object.keys(newSelectData);
			// 	for(var i = keys.length -1 ; i>=0; i--){
			// 		var id = keys[i];
			// 		if(!ids.includes(id)){
			// 			delete newSelectData[id];
			// 		}	
			// 	}
			// 	this.$emit('change-func', newSelectData);
			// }

			for(var i = 0; i< ids.length; i++){
				var id = ids[i];
				if(newSelectData[id]){
					 $(this.bind).jqGrid('setSelection', id)
				}
				
			}
		},
		getValue: function() {
			var newSelectData = Object.assign({},this.newData );
			var select = [];
	    	for(var key in newSelectData){
	    		select.push(newSelectData[key])
	    	}
	    	return select;
		} 
		
	},
	watch:{
		data:function(newData, oldData){
			this.newData = Object.assign({}, newData); 
		},
		label: function(newLabel, oldLabel){
			if(newLabel){
				this.labelStr = newLabel;
			}
		}
	}
	
})