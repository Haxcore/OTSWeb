Vue.component('text-input', {
	props: {
		label: { // input的label
			type: String,
			default: "", 
		},
		value: [String, Number],
		required: {
			type: Boolean,
			default: false,
		},
		placeholder: {
			type: String,
			default: "",
		}
	},
	template: `<div class="textInputCom">
			<label class="textInputlabel" class="inputLabel" v-if="label ? true: false"> 
				<div v-if="required" class="required-icon"></div>
				<div class="labelText">{{label}}</div>
			</label>
			<div class="inputCont">
				<input type="text" :placeholder="placeholder" @input="inputChanged($event)"  :value="value"></input>
			</div>
		</div>`, 
	methods: {
		inputChanged($event){
			this.$emit('input-cahnge', $event);
		}
	}
	
})