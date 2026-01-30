// 工作中心的模块组件
Vue.component('upcoming-item', {
	props: {
		id: {
			type: String,
			default: "forStudy-upcoming"
		},
		type: {
			type: String,
			default: "forStudy" // 目前仅支持：forStudy forWofk
		},
		config: {
			type: Array,
			default: function () {
				return [
					[
						{//我的课程
							"type": "forMyCourse",
							"name": getLanguage('y_0096'),
							"list": [],
						}
					],
					[
						{//我的考试
							"type": "forMyExam",
							"name": getLanguage('auto_1990'),
							"list": [],
						}
					],
					[
						{//我的班级
							"type": "forMyTrainClass",
							"name": getLanguage('y_0097'),
							"list": [],
						}
					],
					[
						{//公共课
							"type": "forPublishCourse",
							"name": getLanguage("z_0406"),
							"list": {},

						}
					],
					[
						{//公共考试
							"type": "forPublishExam",
							"name": getLanguage('y_0076'),
							"list": {},
						}
					],
					[
						{
							"type": "forStudy",
							"name": getLanguage("auto_1164"),
							"list": {
								"course": {
									num: 0,
									name: getLanguage("auto_1165"),
									id: "courseUpcoming",
									data:[]
								}, // 课程
								"examination": {
									num: 0,
									name: getLanguage("auto_1166"),
									id: "examUpcoming",
									data:[]
								}, // 考试
								"questionnaire": {
									num: 0,
									name: getLanguage("auto_1167"),
									id: "questionaireUpcoming"
								}, //问卷
								"trainClass": {
									num: 0,
									name: getLanguage("auto_1168"),
									id: "classUpcoming",
									data:[]
								}, //班级
							}

						}
					],
					[
						{
							type: "forWork",
							name: getLanguage("auto_1159"),
							list: {
								"dayUpcoming": {
									num: 0,
									name: getLanguage("auto_1160"),
									id: "dayUpcoming",
									titleList:[],
								},
								"weekUpcoming": {
									num: 0,
									name: getLanguage("auto_1161"),
									id: "weekUpcoming"
								},
								"monthUpcoming": {
									num: 0,
									name: getLanguage("auto_1162"),
									id: "monthUpcoming"
								},
								"allUpcoming": {
									num: 0,
									name: getLanguage("auto_1163"),
									id: "allUpcoming"
								}
							}
						}
					],[
						{
							type: "forOTSTrain",
							name: getLanguage("simtraintask"),
							list: {
								"studyTimes": {
									num: 0,
									name: getLanguage("y_0196"),
									id: "studyTimes",
								},
								"totalUseTime": {
									num: 0,
									name: getLanguage("y_0197"),
									id: "totalUseTime"
								},
								"avgScore": {
									num: 0,
									name: getLanguage("y_0198"),
									id: "avgScore"
								},
								"avgPecent": {
									num: 0,
									name: getLanguage("y_0199"),
									id: "avgPecent"
								}
							}
						}
					],
				]
			}
		}
	},
	data: function () {
		return {
			workTitle:[],
			courseTitle:[],
			examTitle:[],
			questionaireTitle:[],
			classTitle:[],
			activeName:'first',
			url:location.origin,
			lang:{
				clickEnter:getLanguage("z_0407"),
				score:getLanguage("auto_1790"),
				totalscore:getLanguage("z_0751"),
				pass:getLanguage("z_0752"),
				noExamData:getLanguage("z_0753"),
				finish:getLanguage("4000_38"),
				course:getLanguage("c_0005"),
				exam:getLanguage("3000_79"),
				noClassData:getLanguage("z_0754"),
				courseUpComing:getLanguage("y_0077"),
				examUpComing:getLanguage("y_0078"),
				questionnaireUpComing:getLanguage("y_0098"),
				trainClassUpComing:getLanguage("y_0079"),
				noCourseData:getLanguage("z_0755"),
				remark:getLanguage("4000_44"),
				start:getLanguage('auto_1615'),
				end:getLanguage('auto_1203'),
			}
		}
	},
	template: `<div class="row" style="display: flex;flex-wrap: wrap;">
		<div v-for = "(rowsData, i) in config"  class="col-xs-12 col-sm-6 widget-container-col" :style="{float:i==1 ?'right' :'left'}" >
			<div class="widget-box" v-for = "(item, j) in rowsData"  :id="rowsData[j].type">
				<div class="todoList-header">
				
					<h5 :class="[item.type=='forWork'|| item.type=='forOTSTrain' ? 'workTitle': item.type=='forPublishCourse'? 'publicTitle' : item.type=='forPublishExam' ? 'examTitle' :'studyTitle']" class="todoList-title">{{item.name}}</h5>
					<div class="todoList-toolbar" style="display:flex">
						<div class="toolbar-more" v-if="rowsData[j].type == 'forPublishCourse' || rowsData[j].type == 'forPublishExam' ||rowsData[j].type == 'forMyExam' ||rowsData[j].type == 'forMyCourse' ||rowsData[j].type == 'forMyTrainClass' ">
							<a href="#" v-on:click="queryMore(rowsData[j].type)" :style="{'color': '#707070'}"> 
								{{rowsData[j].more}}>>
							</a>
						</div> 
						<img src="/mainFrame/commonResource/images/edit.png" alt="" v-on:click="editName(item.type)" :style="{'padding-left': '20px'}"/>
						<a href="#" v-on:click="deleteFunc(item.type)" :style="{'color': '#8c8c8c','padding-left': '5px'}"> 
						 	<i class="el-icon-close"></i>
						</a>
					</div>
				</div>
				<div class="todoList-body">
					<div v-if="item.type == 'forPublishCourse'" class="widget-main no-padding">
					
						<div class="table-hover pbc" style="padding: 10px 0">

							<div v-if="item.list != undefined && item.list.length > 0" style="display:flex;flex-wrap:wrap;margin-left:-10px;margin-right:-10px">
								
								<section class="myCard" v-for="(opera, key, t) in item.list" style="width:20%;padding-left:10px;padding-right:10px" >
									
									<div class="cover-bg cover-content-div" v-on:mouseenter="changeMask(opera.cell[0])" v-on:mouseleave="changeMask(opera.cell[0])">
										<img alt="" :src="opera.cell[9] ? opera.cell[9] :'/mainFrame/trainWeb/img/default.jpg'" style="width:100%;border-radius:3px;height:100px"/>

										<div class="content-right ml-10 mask-course-div formask" :id="['mask_'+opera.cell[0]]" style="display:none" 
											v-bind:cid="opera.cell[0]" v-bind:ctitle="opera.cell[1]" v-on:click="intoCourse(opera.cell[0],opera.cell[1])">
											<div class="content-enter">{{rowsData[j].click}}</div>
										</div>

									</div>
									<div class="class-container" style="margin-top:10px">
										<div class="content">
											<div class="oneline" style="font-weight:bold;color:#000" :title="opera.cell[1]">{{opera.cell[1]}}</div>
											<div class="oneline" style="margin-top:5px;display: flex;justify-content: space-between;">
												<span>{{rowsData[j].coursehour}}：{{opera.cell[13]}}</span>
												<span style="padding-right:10px">{{rowsData[j].score}}：{{opera.cell[14]}}</span>
											</div>
											<div class="oneline" style="margin-top:5px">
												{{rowsData[j].lecture}}：{{opera.cell[15]}}
											</div>	
											<div class="oneline" style="margin-top:5px">
												{{rowsData[j].state}}：
												<span v-if="opera.cell[12]" > {{rowsData[j].enter}}</span>
												<span v-else-if="opera.cell[16]" > {{rowsData[j].apply}}</span>
												<span v-else> {{rowsData[j].noenter}}</span>
											</div>											 
										</div>
									</div>
								</section>
							</div>
							<div v-else style="height:205px;display:flex;justify-content: center;align-items: center">
								<div>
									<img src="/mainFrame/commonResource/images/empty.png"/>
									<div style="margin-top:10px">{{rowsData[j].nocourse}}</div>
								</div>
								
							</div>
						</div>
						
					</div>
					<div v-else-if="item.type == 'forPublishExam'" class="widget-main no-padding">
						<div class="table-hover pbc" style="padding: 10px 0">

							<div v-if="item.list != undefined && item.list.length > 0" style="display:flex;flex-wrap:wrap;margin-left:-10px;margin-right:-10px">
								
								<section class="myCard" v-for="(opera, key, t) in item.list" style="width:20%;padding-left:10px;padding-right:10px" >
									
									<div class="cover-bg cover-content-div" v-on:mouseenter="changeMask(opera.cell[0])" v-on:mouseleave="changeMask(opera.cell[0])">
										<img :src="opera.cell[7] ? opera.cell[7] :'/mainFrame/trainWeb/img/default.jpg'" style="width:100%;border-radius:3px;height:100px"/>

										<div class="content-right ml-10 mask-course-div formask" :id="['mask_'+opera.cell[0]]" style="display:none" 
											v-bind:cid="opera.cell[0]" v-bind:ctitle="opera.cell[1]" v-on:click="intoExam(opera.cell[0],opera.cell[1],opera.cell[11],opera.cell[12])">
											<div class="content-enter">{{rowsData[j].click}}</div>
										</div>

									</div>
									<div class="class-container" style="margin-top:10px">
										<div class="content" style="color: #666;">
											<div class="oneline" style="font-weight:bold;color:#000" :title="opera.cell[1]">{{opera.cell[1]}}</div>
											<div class="oneline" style="margin-top:5px"> {{rowsData[j].totalscore}}：{{opera.cell[14]}} </div>
											<div class="oneline" style="margin-top:5px"> {{rowsData[j].passscore}}：{{opera.cell[13]}} </div>
 											 	
											<div class="oneline" style="margin-top:5px">
												{{rowsData[j].state}}：
												<span v-if="opera.cell[10]" > {{rowsData[j].enter}}</span>
 												<span v-else> {{rowsData[j].noenter}}</span>
											</div>											 
										</div>
									</div>
								</section>
							</div>
							<div v-else style="display:flex;justify-content: center;align-items: center">
								<div>
									<img src="/mainFrame/commonResource/images/empty.png"/>
									<div style="margin-top:10px">{{rowsData[j].noexam}}</div>
								</div>
								
							</div>
						</div>
					</div>
					<div v-else-if="item.type == 'forMyExam'" class="widget-main no-padding">
					
						<div class="table-hover pbc" style="padding: 10px 0">

							<div v-if="item.list != undefined && item.list.length > 0" style="display:flex;flex-wrap:wrap;margin-left:-10px;margin-right:-10px">
								
								<section class="myCard" v-for="(exam, key, t) in item.list" style="width:20%;padding-left:10px;padding-right:10px" >
									<div class="cover-bg cover-content-div" v-on:mouseenter="changeMask(exam.id)" v-on:mouseleave="changeMask(exam.id)">
										
										<img :src="exam.imgUrl ? exam.imgUrl :'/mainFrame/trainWeb/img/default.jpg'" width="100%" height="100" style="border-radius: 4px;"/>
										<div class="content-right ml-10 mask-course-div formask" :id="['mask_'+exam.id]" style="display:none" 
											v-bind:cid="exam.id" v-bind:ctitle="exam.name" v-on:click="intoMyExam(exam)">
											<div class="content-enter">{{lang.clickEnter}}</div>
										</div>

									</div>
									
									<div style="margin-top:10px;" class="oneline">{{exam.name}}</div>
									<div style="margin-top:5px;" :style="getStateStyle(exam,'exam')">
										{{exam.ExaminateState}}&nbsp;
										{{exam.pass ? exam.pass+''+lang.score :''}}
									</div>
									<div style="margin-top:5px;">{{lang.totalscore}}{{exam.totalscore}}</div>
									<div style="margin-top:5px;">{{lang.pass}}{{exam.passscore}}</div>
									
								</section>
							</div>
							<div v-else style="height:205px;display:flex;justify-content: center;align-items: center">
								<div>
									<img src="/mainFrame/commonResource/images/empty.png"/>
									<div style="margin-top:10px">{{lang.noExamData}}</div>
								</div>
								
							</div>
						</div>
						
					</div>
					<div v-else-if="item.type == 'forMyCourse'" class="widget-main no-padding">
					
						<div class="table-hover pbc" style="padding: 10px 0">

							<div v-if="item.list != undefined && item.list.length > 0" style="display:flex;flex-wrap:wrap;margin-left:-10px;margin-right:-10px">
								
								<section class="myCard" v-for="(course, key, t) in item.list" style="width:20%;padding-left:10px;padding-right:10px" >
									
									<div class="cover-bg cover-content-div" v-on:mouseenter="changeMask(course.id)" v-on:mouseleave="changeMask(course.id)">
										
										<img :src="course.imgUrl? course.imgUrl :'/mainFrame/trainWeb/img/default.jpg'" width="100%" height="100" style="border-radius: 4px;"/>
										<div class="content-right ml-10 mask-course-div formask" :id="['mask_'+course.id]" style="display:none" 
											v-bind:cid="course.id" v-bind:ctitle="course.title" v-on:click="intoMyCourse(course)">
											<div class="content-enter">{{lang.clickEnter}}</div>
										</div>

									</div>
									<div style="margin-top:10px" class="oneline">{{course.title}}</div>
									<div style="margin-top:5px" class="oneline">{{lang.remark}}:{{course.remark || ''}}</div>
									<div style="margin-top:5px" class="oneline">{{lang.start}}:{{course.start}}</div>
									<div style="margin-top:5px" class="oneline">{{lang.end}}:{{course.end}}</div>
								</section>
							</div>
							<div v-else style="height:195px;display:flex;justify-content: center;align-items: center">
								<div>
									<img src="/mainFrame/commonResource/images/empty.png"/>
									<div style="margin-top:10px">{{lang.noCourseData}}</div>
								</div>
								
							</div>
						</div>
						
					</div>
					<div v-else-if="item.type == 'forMyTrainClass'" class="widget-main no-padding">
					
						<div class="table-hover pbc" style="padding: 10px 0">

							<div v-if="item.list != undefined && item.list.length > 0" style="display:flex;flex-wrap:wrap;margin-left:-10px;margin-right:-10px">
								
								<section class="myCard" v-for="(tclass, key, t) in item.list" style="width:20%;padding-left:10px;padding-right:10px" >

									<div class="cover-bg cover-content-div" v-on:mouseenter="changeMask(tclass.id)" v-on:mouseleave="changeMask(tclass.id)">
										<img :src="tclass.imgUrl ? tclass.imgUrl :'/mainFrame/trainWeb/img/default.jpg'" width="100%" height="100" style="border-radius: 4px;"/>
										<div class="content-right ml-10 mask-course-div formask" :id="['mask_'+tclass.id]" style="display:none" 
											v-bind:cid="tclass.id" v-bind:ctitle="tclass.title" v-on:click="intoMyTrainClass(tclass)">
											<div class="content-enter">{{lang.clickEnter}}</div>
										</div>

									</div>
									<div style="margin-top:10px" class="oneline">{{tclass.title}}</div>
									<div style="margin-top:5px" :style="getStateStyle(tclass,'tclass')">{{lang.finish}}&nbsp;{{tclass.process}}%</div>
									<div style="margin-top:5px;">
										<span>{{lang.course}}&nbsp;{{tclass.classnumber}}</span>
										<span style="padding-left:15px">{{lang.exam}}&nbsp;{{tclass.examnumber}}</span>
									</div>
									<div style="margin-top:5px;height:20px" class="oneline">{{tclass.start.slice(0,10)}}{{tclass.start && tclass.end ?'~':''}}{{tclass.end.slice(0,10)}}</div>

								</section>
							</div>
							<div v-else style="height:205px;display:flex;justify-content: center;align-items: center">
								<div>
									<img src="/mainFrame/commonResource/images/empty.png"/>
									<div style="margin-top:10px">{{lang.noClassData}}</div>
								</div>
								
							</div>
						</div>
						
					</div>
					<div v-else class="todoList-main" >
						<div style="display:flex;justify-content: space-around;align-items: flex-start;margin-bottom:15px">
							<div class="todo-item" v-for="(opera, key, t) in item.list" style="text-align:center" >
								<div :class="[item.type=='forWork' ? ' num workNum' : item.type=='forOTSTrain'? 'num OTSTrainNum' :'num studyNum']" v-on:click="detail(key, opera, item.type )">{{opera.num}}</div>
								<div style="font-size:15px;font-weight:bold">
									{{opera.name}}
									<el-tooltip effect="dark" :content="opera.tip" placement="bottom">
										<i v-if="item.type=='forOTSTrain'" class="el-icon-question" style="color: #ff9900"></i>
									</el-tooltip>
									
								</div>
							</div>
						</div>
				
						<div v-if="item.type == 'forWork'"  style="padding: 0 20px">
							<div class="title-row" v-for="(_t, key) in  workTitle" :key="_t.tableid" @click="enterWork(_t)">
								<span style="font-weight:bold">{{_t.title}}</span>
								<div>
									<span style="padding-right:8px">{{_t.createtime}}</span>
									<i class="el-icon-arrow-right"/>
								</div>
							</div>
						</div>
						<div  v-if="item.type == 'forStudy'" style="padding: 0 20px;height:116px">
							<el-tabs v-model="activeName" >
								<el-tab-pane :label="lang.courseUpComing" name="first" :lazy="true" >
									<div class="title-row" v-for="(_t, key) in  item.list.course.data" :key="_t.id" @click="enterStudy(_t,1)">
										<span style="font-weight:bold">{{_t.title}}</span>
										<div>
											<span style="padding-right:8px">{{_t.createtime}}</span>
											<i class="el-icon-arrow-right"/>
										</div>
									</div>
								
								</el-tab-pane>
								<el-tab-pane :label="lang.examUpComing" name="second" :lazy="true">
									<div class="title-row" v-for="(_t, key) in  item.list.examination.data" :key="_t.id"  @click="enterStudy(_t,3)">
										<span style="font-weight:bold">{{_t.title}}</span>
										<div>
											<span style="padding-right:8px">{{_t.createtime}}</span>
											<i class="el-icon-arrow-right"/>
										</div>
									</div>
								</el-tab-pane>
								<el-tab-pane :label="lang.questionnaireUpComing" name="third" :lazy="true">
									<div class="title-row" v-for="(_t, key) in  questionaireTitle" :key="_t.id"  @click="enterStudy(_t,2)">
										<span style="font-weight:bold">{{_t.title}}</span>
										<div>
											<span style="padding-right:8px">{{_t.createtime}}</span>
											<i class="el-icon-arrow-right"/>
										</div>
									</div>
								</el-tab-pane>
								<el-tab-pane :label="lang.trainClassUpComing" name="fourth" :lazy="true">
									<div class="title-row" v-for="(_t, key) in  item.list.trainClass.data" :key="_t.id"  @click="enterStudy(_t,0)">
										<span style="font-weight:bold">{{_t.title}}</span>
										<div>
											<span style="padding-right:8px">{{_t.createtime}}</span>
											<i class="el-icon-arrow-right"/>
										</div>
									</div>
								</el-tab-pane>
							</el-tabs>
						</div>
						
	
					</div>
			
				</div>
			</div>
		</div>
	</div>`,
	mounted() {
		// this.queryWorkTitle();
		this.queryQuestionTitle();
		
	},
	methods: {
		getStateStyle(item,type ){
			if(type =='exam'){
				return {  
					"color": ( item.ExaminateState != getLanguage('z_0507') && item.pass=="0")|| item.ExaminateState == getLanguage('auto_1772')? "rgb(245, 108, 108)"  : "rgb(103, 194, 58)"
				};
			}else{
				return {  
					"color": item.process == 0 ? "rgb(245, 108, 108)"  : "rgb(103, 194, 58)"
				};
			}
			
		},
		detail(key, item, type) {
			var d = item;
			d.type = type;
			d.mode = key;
			this.$emit('detail-func', d);
		},
		deleteFunc(type) {
			this.$emit('delete-func', type);
		},
		editName(type) {
			this.$emit('edit-name', type);
		},
		changeMask(index) {
			this.$emit('change-mask', index);
		},
		queryMore(type) {
			this.$emit('query-more', type);
		},
		intoCourse(tid, title) {
			this.$emit('into-course', tid, title);
		},
		intoExam(tid, title,memid,paperId){
			this.$emit('into-exam', tid, title,memid,paperId);
		},
		intoMyExam(item){
			let routeid = guidGenerator();				
			AddItem("trainWeb/class/examinationDetail.jsp?parentId="+item.id 
					+"&memid="+item.memid
					+"&paperId="+item.paperId
					+"&routeid="+ routeid
					+"&rootId="+item.id,
					item.name,true,'','',true
			);
		},
		intoMyTrainClass(item){

			let routeid = guidGenerator();						
			AddItem("trainWeb/TrainClass/TrainClassDetail.jsp?parentId=" + item.id
				+ "&memid=" + item.Memberid
				+ "&routeid=" + routeid, 
				item.title , true,'','',true);
		},
		intoMyCourse(item){
			AddItem("trainWeb/course/CourseDetail.jsp?id=" + item.id + "&memid=" +item.memid,
				item.title,true,'','',true
			);
		},
		queryWorkTitle(){
			let _this=this
			_this.workTitle=[]
			$.ajax({
				url : "/mainFrame/queryWorkWaitingListx",
				type : "post",
				data : { "workwaitingstyle":"dayUpcoming","querycolumn" : JSON.stringify([ 'pendname',
				'class', 'id', 'postusername', 'createtime' ]),"idcolumn" : "id","rows": "30","page": "1","token":sGet("token"),"sidx": "createtime","sord": "desc"},
				dataType : "json",
				traditional:true,
				success : function(data) {
					$.each(data.rows, function(i, val) {
						if(i<3){
							_this.workTitle.push({
								title:val.cell[0],
								createtime:val.cell[4],
								tableid:val.cell[2],
								type:val.cell[1],
							});

						}
						
					});
				},
				cache : false,
				async : true,
				error : function(e) {
				}
			});
		},
		queryQuestionTitle(){
			let _this=this
			$.ajax({
				url : "/mainFrame/trainWeb/queryMyQuestionnaire?type=queryStudyWorking",
				type : "post",
				data : { "querycolumn":JSON.stringify(["id","memberid","title","createtime","start","end","paperId","disabled","examinated","isNotStart","isEnd","hasAnswer","answerid","option"]) ,  "idcolumn" : "id","rows": "30","page": "1","token":sGet("token"),},
				dataType : "json",
				traditional:true,
				success : function(data) {
					$.each(data.rows, function(i, val) {
						if(i<2){
							_this.questionaireTitle.push(val);
						}
						
					});
				},
				cache : false,
				async : true,
				error : function(e) {
				}
			});
		},
		enterStudy(param,type){
			const obj={
				parentId:param.id,
				id:param.id,
				memid:param.memberid,
				title:param.title,
				paperId:param.paperId,
				style:type,
				isNotStart:param.paperId ||'',
				isEnd:param.isEnd||'',
			}
			enterStudyWaiting(obj)
		},
		//刷新工作待办表格
		refreshWorkList() {
			this.$emit('refresh-worklist','');
			this.queryWorkTitle()
		},
		enterWork(param){
			openTable(param,this.refreshWorkList)
		}

	},

})