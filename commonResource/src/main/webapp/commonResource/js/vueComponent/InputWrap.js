Vue.component('input-wrap', {
	props: {
		label: { // input的label
			type: String,
			default: "", 
		},
		required: {
			type: Boolean,
			default: false,
		}
	},
	template: `<div class="inputWrapCom2 inputWrapCom">
			<div  class="inputLabel" > 
				<span v-if="required" class="required-icon">*</span>
				<slot v-if="!label" name="input-label"></slot>
				<span v-else-if="label" class="labelName">{{label}}</span>
			</div>
			<div class="inputCont">
				<slot name="input-info"></slot>
			</div>
		</div>`, 
	methods: {
	}
	
})