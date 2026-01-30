Vue.component('two-layout', {
	props: {
		id: {
			type: String,
			default: "container-workflow"
		}
	},
	data: function() {
		return {
			initWidth: 0,
			width: 5,
		}
	},
	template: `<div class="twolayoutCom" id="id">
		<div class="two-layout-left">
			<slot name="left"></slot>
			<div class="dragIcon" v-on:click="changeBox"></div>
		</div>
		<div class="two-layout-right">
			<slot name="right"></slot>
		</div>
	</div>`, 
	methods: {
		changeBox(){
			var t = this;
			if(!this.initWidth){
				this.width = $(".dragIcon").parent().width();
				this.initWidth = $(".dragIcon").parent().width();
			}
			if(this.width === 5){
				$(".dragIcon").removeClass("dragIconClose");
				$(".dragIcon").parent().animate({ width: `${this.initWidth}px` }, 0, function() {
					t.$emit('resize-func', "open");
				});
				this.width = this.initWidth;
			}else{
				$(".dragIcon").addClass("dragIconClose");
				$(".dragIcon").parent().animate({ width: `5px` }, 0, function() {
					t.$emit('resize-func', 'close');
				});
				this.width = 5;
			}
			
		}
	},
	
})