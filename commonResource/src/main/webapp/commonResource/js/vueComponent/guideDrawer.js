// 帮助说明模块
Vue.component('guide-drawer', {
	props:{
		tour:Object,
	},
	data: function() {
		return {
			activeName:'1',
			filterText:'',
			drawerOption:false,
			drawervisible:true,
			data: [],
			detailsList:[],
			treeStepDetail: {},
			pageFrame:'',
			defaultProps: { children: 'children', label: 'label' },
			ifShowDom: '',
			guidingStart: false,
			guidingWay:false,
			isGuiding:false,
			list: [],
			curWin:null,
			z_0713:getLanguage("z_0713"),
			z_0714:getLanguage("z_0714"),
			z_0715:getLanguage("z_0715"),
			z_0716:getLanguage("z_0716"),
		}
	},
	template: `<div>
		<el-container  class="guide-drawer-container">
			<el-header class="guide-drawer-header" id="guide-one">
				<span> {{z_0713}} </span>
				<el-button type="danger" @click="onQuite">{{z_0714}}</el-button>
			</el-header>
			<el-main class="guide-drawer-main" id="guide-two">
				<el-input :placeholder='z_0715' v-model="filterText"> </el-input> 
				<div class="guide-drawer-tree">
					<el-tree class="filter-tree" 
						:data="data" 
						:props="defaultProps" 
						default-expand-all 
						:check-on-click-node="drawervisible"
						:highlight-current="drawervisible"
						:filter-node-method="filterNode" 
						@node-click="clickTreeNode"
						:load="treeLoad"
						ref="tree"> 
					</el-tree>
				</div>
			</el-main>
			<div class="guide-drawer-steps">
			{{z_0716}}
			</div>
			<el-footer class="guide-drawer-footer" id="guide-three">
			<div class="guide-drawer-step-details">
			<el-collapse v-model="activeName" accordion @change="changeCollapse"> 
				<el-collapse-item v-for="(item,i) in detailsList" :title="item.title" :name="item.id" :key="item.id"> 
					<div>{{item.detailText}}</div> 
				</el-collapse-item> 
			</el-collapse>
			</div>
			</el-footer>
		</el-container>
		
	</div>`, 

	mounted() {
		PostRequest("getGuideMainData",(response)=>{
			let newData = response.data;
			this.localizeData(newData);
			console.log('getGuideMainData--1',newData);
			this.data = newData

		})
	},
	destroyed() {
		console.log('销毁？')
	},
	watch: {
		filterText(val) {
			this.$refs.tree.filter(val);
		},
		activeName(val) {
		},
		
		guidingStart(val) {
			this.isGuiding = val && !this.guidingWay
		},
		guidingWay(val) {
			this.isGuiding = !val && this.guidingStart
		},
		isGuiding() {
			let guidingFlg = this.guidingStart && !this.guidingWay
			window.postMessage(
				{ msg: {
					isGuiding:guidingFlg
				} },'*'
			)
			return guidingFlg
			
		}
	},
	methods: {
		localizeData(data) {
			Object.keys(data).forEach(key => {
			  if (Array.isArray(data[key])) {
				data[key].forEach(item => {
				  this.localizeData(item); // 递归处理嵌套结构
				});
			  } else if (typeof data[key] === 'object') {
				this.localizeData(data[key]); // 递归处理嵌套结构
			  } else if (typeof data[key] === 'string' && ( key === 'label'  || key === 'title' ||  key === 'text' || key === 'detailText')) {
				data[key] = getLanguage(data[key]); // 进行国际化处理
			  }
			});
		},

		// 退出引导
		onQuite() {
			this.$emit('quitguide',true)
		},
		filterNode(value, data) { 
			if (!value) return true; return data.label.indexOf(value) !== -1;
		},
		setDom (val) {
			this.ifShowDom = val
		},

		treeLoad(node,resolve) {
		},

		handle(dom,type,pageFrame,realPageFrame,btnPosition,beforeElement,beforeEvent) {
			
			if(type == 'mouseenter') {
				$(dom).on('mouseenter',()=> {
					$(dom).off()
					if(this.guidingStart) {
						let index = 0
						this.tour.myComplete()
						this.detailsList.find((item,i) => {
							if(this.detailsList[i]?.attachTo?.element && this.detailsList[i]?.attachTo.element == dom.toString()) {
								index = this.detailsList[i+1].id
							}
						})
						this.tour.show(index)
					}
				})
			}else if(type == 'iframe') {
				this.guidingWay = true
				let curDom = btnPosition== 'current' ? $(realPageFrame).contents().find(dom) : $(dom)
				// 解决鼠标移出时菜单消失的问题
				if(beforeEvent && beforeEvent == 'mouseenter'){
					curDom[0].addEventListener('mouseenter', (event) => {
						sessionStorage.setItem('ifGuiding',1)
					});
				}

				curDom.on('click',()=> {
					this.tour.myComplete()
					
					setTimeout(() => {
						curDom.off()
						
						this.curWin = $(pageFrame)[0].contentWindow

						if(this.curWin.frameTour && this.guidingStart) {
							this.curWin.frameTour?.myComplete()
							// if(!this.curWin.frameTour.steps?.length) {
								this.curWin.frameTour.addSteps(this.treeStepDetail[pageFrame])
							// }
							this.curWin?.frameTour.show(0)
							this.curWin?.frameTour.on('cancel',this.guideCancel)
							this.guidingWay = false
						}
					}, 600);
				})

			}else if(type == 'contextClick') {
				let domNode = pageFrame == 'main'?$(dom):$(pageFrame).contents().find(dom)
				domNode.mousedown((e)=> {
					domNode.off()

					setTimeout(() => {
						if(e.which == 1) {
							if(this.curWin.frameTour && this.guidingStart) {
								this.curWin.frameTour.myComplete()
								this.detailsList.find((item,i) => {
									if(this.detailsList[i]?.attachTo?.element && this.detailsList[i]?.attachTo.element == dom.toString()) {
										index = this.detailsList[i+1].id
									}
								})
								this.curWin.frameTour.show(index)
							}
						}
					}, 300);
					
				})
				
			}
			
		},

		findTreeKey(tree) {
			let result = []
			let node = tree
			while(node.parent){
				result.push(node.data.id)
				node = node.parent
			}
			return result
		},

		// 格式化引导步骤
		getStepFormat(item,ifEnd) {
			let obj = {
				id: item.id,
				title: item.title,   
				text: item.text,
				pageFrame: item.pageFrame,
				detailText: item.detailText,
				attachTo: { element: item.element,on: 'auto'},
			}

			// 创建鼠标悬浮事件监听
			const hoverFunc = (item) => {
				return new Promise((resolve,reject) => {
					if(!$(item.element)[0]) {
						this.$message.close()
						this.$message(getLanguage("z_0717"))
					}else {
						// $(item.element).trigger("mouseleave",'11guide')
						let id = item.pageFrame === 'main'?this.tour.currentStep?.id:this.curWin?.frameTour?.currentStep?.id
						this.pageFrame = item.pageFrame
						this.changeDetail(id)
						this.handle(item.element,item.event.eventType,item.pageFrame)
						resolve()
					}
				})
			}

			// 创建右键事件监听
			const contextClickFunc = (item) => {
				return new Promise((resolve,reject) => {
					// 等待菜单弹出并创建完成，所以加延时
					setTimeout(() => {
						if(!$(item.element)[0] &&( !$(item.pageFrame).contents().find(item.element)[0] || $(item.pageFrame).contents().find(item.element)[0]?.offsetTop<1)) {
							this.$message.close()
							this.$message(getLanguage("z_0717"))
						}else {
							$(item.event?.beforeElement).trigger(item.event?.beforeEvent,'22guide')
							let id = item.pageFrame === 'main'?this.tour.currentStep?.id:this.curWin?.frameTour?.currentStep?.id
							this.pageFrame = item.pageFrame
							this.changeDetail(id)
							this.handle(item.element,item.event.eventType,item.pageFrame)
							resolve()
						}
					}, 600);
					
				})
			}

			// 创建跳转新的iframe事件监听
			const changeRouteFunc = (item) => {
				return new Promise((resolve) => {
					let dom  = $(item.element)[0] || $(item.pageFrame).contents().find(item.element)[0]
					if(!dom) {
						this.$message.close()
						this.$message(getLanguage("z_0717"))
						this.tour.cancel()
					}else{
						$(item.event?.beforeElement).trigger(item.event?.beforeEvent,'guide')
						let id = item.pageFrame === 'main' ? this.tour.currentStep?.id : this.curWin?.frameTour?.currentStep?.id
						this.pageFrame = item.pageFrame
						this.changeDetail(id)
						this.handle(item.element,'iframe',item.nextFrame.pageId,item.pageFrame,item.btnPosition,item.event?.beforeElement,item.event?.beforeEvent)
						resolve()
					}					
					
				})
			}

			const normalFunc = (item) => {
				return new Promise((resolve) => {
					setTimeout(() => {
						if(item.pageFrame !== 'main') {
							// if(!$(item.pageFrame).contents().find(item.element)[0] || $(item.pageFrame).contents().find(item.element)[0]?.offsetTop<1) {
							// if(!$(item.pageFrame).contents().find(item.element)[0]) {
							// 	this.$message.close()
							// 	this.$message('请确认是否已进行之前的步骤！')
							// 	this.curWin.frameTour.cancel()
							// }else {
								let id = item.pageFrame === 'main'?this.tour.currentStep?.id:this.curWin?.frameTour?.currentStep?.id
								this.pageFrame = item.pageFrame
								this.changeDetail(id)
								resolve()
							// }
						}else {
							if(!$(item.element)[0]) {
								this.$message.close()
								this.$message(getLanguage("z_0717"))
								this.tour.cancel()
							}else {
								let id = item.pageFrame === 'main'?this.tour.currentStep?.id:this.curWin?.frameTour?.currentStep?.id
								this.pageFrame = item.pageFrame
								this.changeDetail(id)
								resolve()
							}
						}
					},300)
						
				})
					
			}
			if(item.event?.eventType == "mouseenter") {
				obj.beforeShowPromise = () => hoverFunc(item)
			}else if(item.event?.eventType == "click"){
				obj.advanceOn = {selector: item.element, event: item.event.eventType}
				if(item.nextFrame) { // 若下一步需要跳转iframe
					obj.beforeShowPromise = () => changeRouteFunc(item)
				}else {
					obj.beforeShowPromise = () =>normalFunc(item)
				}
			}else if(item.event?.eventType == "contextClick"){
				obj.advanceOn = {selector: item.element, event: item.event.eventType}
				if(item.nextFrame) { // 若下一步需要跳转iframe
					obj.beforeShowPromise = () => changeRouteFunc(item)
				}else {
					obj.beforeShowPromise = () =>contextClickFunc(item)
				}
			}else{
				obj.beforeShowPromise = () =>normalFunc(item)
			}

			if(ifEnd === 'end') { // 添加结束步骤的按钮
				obj.buttons = [{
					text:"z_0718",
					action: ()=>{			
						this.detailsList = []
						window.location.reload()
						if(item.pageFrame === 'main') {
							return this.tour.cancel()
						}else {
							return this.curWin.frameTour.cancel()
						}
					}
				}]
			}

			return obj
		},

		// 树节点被点击
		clickTreeNode(nodeObj,nodeItem,nodeSelf) {

			// 清空所有tour
			this.tour.on('cancel',this.guideCancel)
			this.tour.myComplete()
			this.curWin?.frameTour?.myComplete()

			let keys = Object.keys(this.treeStepDetail)
			if(this.curWin?.frameTour?.steps.length) {
				keys.map(key => {
					this.treeStepDetail[key].map(item => {
						this.curWin.frameTour.removeStep(item.id)
					})
				})
			}
			let mainSteps = this.treeStepDetail['main']
			if(mainSteps?.length){
				mainSteps.map(el=>{
					this.tour.removeStep(el.id)
				})
			}
			
			if(nodeObj.children) {
				this.$message.close()
				this.$message.warning(getLanguage("z_0719"))
				return
			}

			this.curWin = null
			this.guidingStart = true

			let treeKey = this.findTreeKey(nodeItem)
			treeKey = treeKey.reverse().join('.')

			

			PostRequest("getGuideNodeData",(response)=>{
				let treeDetail = {}
				let arr = []

				response[treeKey] && response[treeKey].map((item,index) => {
					let sonItem = null
					if(index === response[treeKey].length-1) {
						sonItem = this.getStepFormat(item,'end')
					}else {
						sonItem = this.getStepFormat(item)
					}
					
					arr.push(sonItem)
				})

				let pageFrameLists = arr?.map(el=>{return el.pageFrame})
				
				arr && arr.map((item,index) => { //分iframe取得步骤
					let ikey = pageFrameLists[index]
					if(!treeDetail[ikey]){
						treeDetail[ikey] = []
						treeDetail[ikey].push(item)
					}else{
						treeDetail[ikey].push(item)
					}
				})

				let newData = arr;
				this.localizeData(newData);
				console.log('getGuideNodeData--1',newData);
				this.detailsList = newData
				this.treeStepDetail = treeDetail
				this.activeName = treeDetail['main'][0].id;
				this.pageFrame = 'main'
				this.tour.addSteps(treeDetail['main'])
				this.tour.start(); 
			},{id:treeKey})
			
		
		},

		guideCancel() {
			this.guidingStart = false
			let keys = Object.keys(this.treeStepDetail)
			if(this.curWin?.frameTour?.steps.length) {
				keys.map(key => {
					this.treeStepDetail[key].map(item => {
						this.curWin.frameTour.removeStep(item.id)
					})
				})
				
			}
			this.tour.complete()
			this.curWin?.frameTour?.complete()
			this.detailsList = []
			window.location.reload()
		},
		
		changeDetail(names,e) {
			this.activeName = names;
			setTimeout(() => {
				let dom = $('.el-collapse-item__header.is-active')[0]
				dom?.scrollIntoView(true)
			}, 500);
			
		},


		// 步骤详情节点被点击
		changeCollapse(names,e) {
			if(!names) {
				return
			}
			if(!this.guidingStart) {
				this.$message.close()
				this.$message.error(getLanguage('z_0720'))
				return
			}
			let step = this.detailsList.find(i => i.id === names)
			// console.log('.ui-widget-overlay[0].offsetTop',$(step.pageFrame).contents().find('.ui-widget-overlay')[0]?.offsetTop,$(step.pageFrame).contents().find('.ui-widget-overlay')[0]);
			// if($(step.pageFrame).contents().find('.ui-widget-overlay')[0]?.offsetTop > 0) {
			// 	this.$message.close()
			// 	this.$message.error('请关闭当前打开的遮罩窗口再进行引导操作！')
			// 	return
			// }
			this.guidingStart = true
			let frameName = step.pageFrame
			if(step.pageFrame!== 'main' && !$(frameName)[0] ) {
				this.$message.close()
				this.$message.error(getLanguage('z_0721'))
				return
			}else {
				if(step.pageFrame === 'main') {
					if(this.pageFrame !== step.pageFrame) {
						this.curWin?.frameTour?.myComplete()
					}
					if(this.tour.steps.length<1) {
						this.tour.addSteps(this.treeStepDetail['main'])
					}
					this.tour.show(names)
				}else {
					if(this.pageFrame === 'main') {
						this.tour.myComplete()
					}
					let keys = Object.keys(this.treeStepDetail)
					if(this.curWin?.frameTour?.steps.length) {
						keys.map(key => {
							this.treeStepDetail[key].map(item => {
								this.curWin.frameTour.removeStep(item.id)
							})
						})
						
					}
					// if(this.curWin?.frameTour?.steps.length<1) {
						this.curWin?.frameTour?.addSteps(this.treeStepDetail[step.pageFrame])
					// }
					this.curWin?.frameTour?.show(names)
				}
				this.activeName = names;
				this.pageFrame = step.pageFrame
			}
			
		},

	},
	
})
