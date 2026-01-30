<%@ page language="java" contentType="text/html; charset=utf-8"
	pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
<style>
.el-tag{
	margin-right: 8px !important;
	font-size: 12px !important;
	padding: 0 11px !important;
	border-radius: 15px !important;
}
.el-tag:hover{
	cursor: pointer;
}
.el-icon-loading {
	font-size: 18px !important;
	color: #409eff !important;
}
.iconLoad{
	padding-right: 10px !important;
}
.el-form-item {
	margin-bottom: 0 !important;
}
.el-form-item__content{
	line-height: 34px !important;
}
.el-form-item__label{
	line-height: 34px !important;
	font-weight: 500;
	color: black !important;

}
.taskDescDom{
	max-width: 400px;
}
.btn-primary[disabled]{
	opacity: 0.5;
	cursor: not-allowed;
}
.ui-dialog, .ui-jqdialog{
	border: none !important;
	border-radius: 12px !important;
}
.task_item{
	margin-right: 50px;
}
</style>

<template id="coursequestiontemplete">
<!-- <div class="box-container">
	<div class="item">
		<button type="button"
			class="el-button el-button--info el-button--medium is-plain is-round"
			style="float: right; position: relative;">
			<span v-on:click="answerEdit" v-bind:id='data.id'><spring:message code="auto_2109"/></span>e.target.id
		</button>

		<div class="head-title">
			<span title=" ssd" class="title pointer"> {{data.title}}</span>
			
		</div>
		<div class="content">
			<div class="text-content">
				<div v-for="(item, i) in data.answers">
					<span class="new-answer">{{item.content}}</span> <span class="user-name">/&nbsp;<spring:message code="auto_2110"/>{{item.name}} /&nbsp;<spring:message code="auto_2111"/>{{item.answertime}}</span>
				</div>
				<div class="answer-content rich-text">
					<span style="font-size:200%"> {{data.content}}</span>
				</div>

			</div>
			
		</div>
		<div class="item-bottom">
			<div class="answer-visit">
				<span class="answer-number mr-20">{{data.answerCount}}<spring:message code="auto_2112"/></span> 
				
			</div>
			<div class="name-time">
				<span class="pointer"><img
					src="data:image/png;base64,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"
					class="avatar"></span> <span class="answer-number name">
					{{data.creater}} </span> <span style="margin-left: 10px"
					class="time ml-20">{{data.createtime}}</span>
				
			</div>
		</div>
	</div>
</div> -->
<section class="box-container">
	<div class="item" style="padding: 10px 20px;">
		<div class="head-title" v-on:click="answerEdit" v-bind:id='data.id'>
			<span class="title pointer">{{data.title}}</span>
			<span class="info" style="display: block">{{data.content}}</span>
		</div>
		<div class="content-answer" v-if="data.answerCount ==0">
			<button type="button" style="width: auto"
				class="el-button el-button--info el-button--medium is-plain is-round"  v-on:click="answerEdit" v-bind:id='data.id'>
				<span><spring:message code="auto_2109"/></span>
			</button>
		</div>
		<div class="content" v-else>
			<div class="text-content">
					<section
						v-if="data.answers !== undefined && data.answers.length >0">
						<div>
								<span class="new-answer"><spring:message code="auto_2113"/>{{data.answers[data.answersLastestIndex].answertime}}</span> <span
								class="user-name">/&nbsp;{{data.answers[data.answersLastestIndex].name}}</span>
						</div>
						<div class="answer-content rich-text">
							<span>{{data.answers[data.answersLastestIndex].content}}</span>
						</div>
					</section>
			</div>
		</div>
		<div class="answers-wrap">
			<section
				v-if="data.answers !== undefined && data.answers.length >0">
				<div v-for='(answer, i) in data.answers' class="answerItemCom" v-if="i !== data.answersLastestIndex">
					<div class="selfInfo" >
						<span class="pointer"><img src="../img/people.png" class="iuser" /></span>
						<span class="user-name">&nbsp;{{answer.name}}</span>
						<span class="new-answer">{{answer.answertime}}</span> 
					</div>
					<div class="answer-content rich-text">
						<span>{{answer.content}}</span>
					</div>
				</div>
				
			</section>
		</div>
		<div class="item-bottom">
			<div class="answer-visit">
				<span class="answer-number mr-20">{{data.answerCount}} <spring:message code="auto_2112"/></span>
				<!---->
				<span class="answer-number ml-20"> </span>
				<!---->
			</div>
			<div class="name-time">
				<span class="pointer"><img src="../img/people.png"
					class="iuser" /></span> <span class="answer-number name" :title="data.creater" > {{data.creater}} </span> <span
					class="time ml-20" style="max-width: 220px;">{{data.createtime}}</span>
				<!---->
			</div>
		</div>
	
	<!---->
</section>

</template>
<!-- 课程任务详情页面，任务入口模板 -->
<template id="scormtemplete"> 
	<span style="padding-left: 40px"> 
		<svg style="width: 1em; height: 1em;"> </svg> 
		<span title=""><spring:message code="auto_1671"/>{{no}}<spring:message code="auto_1603"/>{{data.name}}</span>
	
		<button type="button" v-on:click="into"
			class="el-button el-button--info el-button--medium is-plain is-round"
			style="float: right; position: relative;">
			<span><spring:message code="auto_2114"/></span>
		</button> 
		<span style="margin-right: 200px; width: 200px; float: right;" title=""><spring:message code="auto_2072"/>: {{data.process}}%</span>
	</span> 
</template>


<!--  视频课件的处理 -->
<template id="videotemplete"> 
	<span style="padding-left: 40px"> 
		<svg style="width: 1em; height: 1em;"> </svg>
		<span title=""><spring:message code="auto_1671"/>{{no}}<spring:message code="auto_1603"/>{{data.name}}</span>
		<button type="button" v-on:click="into"
			class="el-button el-button--info el-button--medium is-plain is-round"
			style="float: right; position: relative;">
			<span><spring:message code="auto_2114"/></span>
		</button> <span style="margin-right: 200px; width: 200px; float: right;"
		title=""><spring:message code="auto_2072"/>: {{data.process}}%</span>
	</span> 
</template>
<template id="trainpanotasktemplate"> 
	<span style="padding-left: 40px"> 
		<svg style="width: 1em; height: 1em;"> </svg>
		<span title=""><spring:message code="auto_1671"/>{{no}}<spring:message code="auto_1603"/>{{data.name}}</span>
		<button type="button" v-on:click="into"
			class="el-button el-button--info el-button--medium is-plain is-round"
			style="float: right; position: relative;">
			<span><spring:message code="auto_2114"/></span>
		</button> <span style="margin-right: 200px; width: 200px; float: right;"
		title=""><spring:message code="auto_2072"/>: {{data.process}}%</span>
	</span> 
</template>

<template id="simtraintasktemplete"> 
	<ul class="content" style="padding: 15px 36px; margin-top: 20px;cursor: auto;">
		<li style="position: relative;">
			<div class="diF"> 
				<div><img src="../img/simtraintask.svg" class="iplay aligncenter" /></div> 
				<div class="taskDescDom">
					<div class="aligncenter taskName">
						<spring:message code="auto_1671"/>{{no}}<spring:message code="auto_1603"/>{{data.name}}
						<div v-if="data.startTime && data.endTime" class="taskTime">{{data.startTime}}~{{data.endTime}}</div>
					</div>
				</div>
				<div style="position: absolute; right: 0px;" class="statusDesc">
					<span class="status_0" v-if="data.taskStatusCode === 'status_0'"><spring:message code="auto_1202"/></span>
					<span class="status_1" v-if="data.taskStatusCode === 'status_1'"><spring:message code="4000_39"/></span>
					<span class="status_2" v-if="data.taskStatusCode === 'status_2'"><spring:message code="auto_1775"/></span>
					<span class="status_3" v-if="data.taskStatusCode === 'status_3'"><spring:message code="4000_38"/></span>
					<span class="status_4" v-if="data.taskStatusCode === 'status_4'"><spring:message code="auto_2115"/></span>
					<span class="status_0" v-if="data.taskStatusCode === 'status_5'"><spring:message code='x_0376'/></span>
					<span class="status_needsign" v-if="data.taskStatusCode === 'status_needsign'"><spring:message code="z_0275"/></span>

				</div>
			</div>
			<div v-if="data.taskStatusCode === 'status_1'" class="task_item">

				<button v-on:click="signTask" v-if="data.taskStatusCode === 'status_needsign'" type="button" class="el-button btn-primary text-button el-button--text el-button--medium">
					<span style="color: #f5f5f5;"> <spring:message code="z_0276"/></span>
				</button>

				<button v-on:click="into('1')" id="examination" type="button"  class="el-button btn-primary text-button el-button--text el-button--medium">
					<span style="color: #f5f5f5;"> <spring:message code="4000_41"/> </span>
				</button>
				<button v-on:click="into('0')" id="execise" type="button"  class="el-button text-button el-button--text el-button--medium">
					<span> <spring:message code="execisetask"/> </span>
				</button>
			</div>
			<div v-if="data.taskStatusCode === 'status_3' || data.taskStatusCode === 'status_needsign' " class="task_item">
				<button v-on:click="detail" id="examination" type="button"  class="el-button btn-primary text-button el-button--text el-button--medium">
					<span style="color: #f5f5f5;"> <spring:message code="auto_2008"/> </span>
				</button>
			</div>
		</li>
	</ul>
</template>
<template id="examinationtemplate"> 
	<ul class="content" style="padding: 15px 36px; margin-top: 20px;cursor: auto;">
		<li style="position: relative;">
			<div class="diF"> 
				<div><img src="../img/examinationtask.svg" class="iplay aligncenter" /></div> 
				<div class="taskDescDom">
					<div class="aligncenter taskName">
						<spring:message code="auto_1671"/>{{no}}<spring:message code="auto_1603"/>{{data.name}}
						<div v-if="data.startTime && data.endTime" class="taskTime">{{data.startTime}}~{{data.endTime}}</div>
					</div>
				</div>
				<div style="position: absolute; right: 0px;" class="statusDesc">
					<span class="status_0" v-if="data.taskStatusCode === 'status_0'"><spring:message code="auto_1202"/></span>
					<span class="status_1" v-if="data.taskStatusCode === 'status_1'"><spring:message code="4000_39"/></span>
					<span class="status_2" v-if="data.taskStatusCode === 'status_2'"><spring:message code="auto_1775"/></span>
					<span class="status_3" v-if="data.taskStatusCode === 'status_3'"><spring:message code="4000_38"/></span>
					<span class="status_4" v-if="data.taskStatusCode === 'status_4'"><spring:message code="auto_2115"/></span>
					<span class="status_0" v-if="data.taskStatusCode === 'status_5'"><spring:message code='x_0376'/></span>
					<span class="status_needsign" v-if="data.taskStatusCode === 'status_needsign'"><spring:message code="z_0275"/></span>

				</div>
			</div>
			<div class="task_item" >

				<button v-on:click="signTask" v-if="data.taskStatusCode === 'status_needsign'" type="button" class="el-button btn-primary text-button el-button--text el-button--medium">
					<span style="color: #f5f5f5;"> <spring:message code="z_0276"/></span>
				</button>

				<button 
					v-on:click="detail" 
					v-if="data.taskStatusCode === 'status_3' || data.taskStatusCode === 'status_needsign' "  type="button" class="el-button btn-primary text-button el-button--text el-button--medium">
					<span style="color: #f5f5f5;"> <spring:message code="auto_2008"/></span>
				</button>
				<button v-on:click="into" v-if="data.taskStatusCode === 'status_1' && !(data.type ==='examinationtask' && data.caninto === '0')"   type="button" class="el-button btn-primary text-button el-button--text el-button--medium">
					<span style="color: #f5f5f5;"> <spring:message code="4000_41"/></span>
				</button>
				<button  v-on:click="into" v-if="(data.taskStatusCode === 'status_3'|| data.taskStatusCode === 'status_needsign') && data.type ==='examinationtask' && data.caninto === '1'"   type="button" class="el-button btn-primary text-button el-button--text el-button--medium">
					<spring:message code="auto_2116"/>
				</button>
			</div>
		</li>
	</ul>
</template>
<template id="taskblocktemplete"> 
<!-- 	<div title="" class="title  ">{{data.name}}</div> --><!--childTasklist  -->
	<span>
	<h3 class="title ellipsis">{{data.name}}</h3>
	<ul class=""  v-if= "data.childTasklist !== undefined && data.childTasklist.length >0">
		<li class="item box-container"  v-bind:style="{'pointer-events':item.type!='virtualtask'?'auto':'none'}" 
			v-for="(item, i) in data.childTasklist" :key="i"
			class="item box-container">
			<component 
				:is="item.type"
				:data=item 
				:no=i
				:isclose="isclose">
			</component>
		</li>
		
		<!-- 
		<li  v-for="(item, i) in data.childTasklist" :key="i"  style="position: relative;" v-on:click="into(item)"><span> 
		<span><img src="../img/play.jpg" class="iplay" /></span> 
		<span class="ellipsis"><spring:message code="auto_1671"/>{{i+1}}<spring:message code="auto_1603"/>{{item.name}}</span>
		<span style="position: absolute; right: 0px;"><i  :class="0==item.process ? 'iunstart' : 100 ==item.process ? 'ifinish' : 'iprogress' "></i></span>
		</span>
		</li> -->	
	</ul>
</span>
</template>
<!-- 任务的渲染模板 -->
<template id="tasktemplete"> 
	<ul class="content" style="padding: 15px 36px; margin-top: 20px;">
		<li style="position: relative;">
			<div class="diF"> 
				<div>
					<img v-if="data.type==='execisetask'" src="../img/execisetask.svg" class="iplay aligncenter" />
					<img v-if="data.type==='scormtask'" src="../img/scormtask.svg" class="iplay aligncenter" />
					<img v-if="data.type==='wordtask'" src="../img/wordtask.svg" class="iplay aligncenter" />
					<img v-if="data.type==='videotask'" src="../img/videotask.svg" class="iplay aligncenter" />
					<img v-if="data.type==='offlinetask'" src="../img/offlinetask.svg" class="iplay aligncenter" />
					<img v-if="data.type==='virtualtask'" src="../img/virtualtask.svg" class="iplay aligncenter" />
					<img v-if="data.type==='simtraintask'" src="../img/simtraintask.svg" class="iplay aligncenter" />
					<img v-if="data.type==='trainPanoTask'" src="../img/otstraintask.svg" class="iplay aligncenter" />
				</div> 
				<div class="taskDescDom">
					<div class="aligncenter taskName">
						<spring:message code="auto_1671"/>{{no}}<spring:message code="auto_1603"/>{{data.name}}
						<div v-if="data.startTime && data.endTime" class="taskTime">{{data.startTime}}~{{data.endTime}}</div>
					</div>
				</div>
				<div style="position: absolute; right: 0px;" class="statusDesc">
					<span class="status_0" v-if="data.taskStatusCode === 'status_0'"><spring:message code="auto_1202"/></span>
					<span class="status_0" v-if="data.taskStatusCode === 'status_5'"><spring:message code='x_0376'/></span>
					<span class="status_1" v-if="data.taskStatusCode === 'status_1'"><spring:message code="4000_39"/></span>
					<span class="status_2" v-if="data.taskStatusCode === 'status_2'"><spring:message code="auto_1775"/></span>
					<span class="status_3" v-if="data.taskStatusCode === 'status_3'"><spring:message code="4000_38"/></span>
					<span class="status_4" v-if="data.taskStatusCode === 'status_4'"><spring:message code="auto_2115"/></span>
					<span class="status_needsign" v-if="data.taskStatusCode === 'status_needsign'"><spring:message code="z_0275"/></span>
					
				</div>
			</div>
			<div class="task_item">

				<button v-on:click="signTask" v-if="data.taskStatusCode === 'status_needsign'" type="button" class="el-button btn-primary text-button el-button--text el-button--medium">
					<span style="color: #f5f5f5;"> <spring:message code="z_0276"/></span>
				</button>

				<button v-on:click="detail" v-if="data.taskStatusCode === 'status_3' || data.taskStatusCode === 'status_needsign' " type="button" class="el-button btn-primary text-button el-button--text el-button--medium">
					<span style="color: #f5f5f5;"> <spring:message code="auto_2008"/></span>
				</button>
				<button v-on:click="into" v-if="data.taskStatusCode === 'status_1' && data.type !== 'offlinetask'" type="button" class="el-button btn-primary text-button el-button--text el-button--medium">
					<span style="color: #f5f5f5;"> <spring:message code="4000_41"/></span>
				</button>
			</div>
		</li>
	</ul>
</template>

<template id="virtualtasktemplete"> 
	<ul class="content" style="padding: 15px 36px; margin-top: 20px;">
		<li style="position: relative;">
			<div class="diF"> 
				<div><img src="../img/virtualtask.svg" class="iplay aligncenter" /></div> 
				<div class="taskDescDom">
					<div class="aligncenter taskName">
						<spring:message code="auto_1671"/>{{no}}<spring:message code="auto_1603"/>{{data.name}}
						<div v-if="data.startTime && data.endTime" class="taskTime">{{data.startTime}}~{{data.endTime}}</div>
					</div>
				</div>
				<div style="position: absolute; right: 0px;" class="statusDesc">
					<span class="status_0" v-if="data.taskStatusCode === 'status_0'"><spring:message code="auto_1202"/></span>
					<span class="status_1" v-if="data.taskStatusCode === 'status_1'"><spring:message code="4000_39"/></span>
					<span class="status_2" v-if="data.taskStatusCode === 'status_2'"><spring:message code="auto_1775"/></span>
					<span class="status_3" v-if="data.taskStatusCode === 'status_3'"><spring:message code="4000_38"/></span>
					<span class="status_4" v-if="data.taskStatusCode === 'status_4'"><spring:message code="auto_2115"/></span>
					<span class="status_0" v-if="data.taskStatusCode === 'status_5'"><spring:message code='x_0376'/></span>
					<span class="status_needsign" v-if="data.taskStatusCode === 'status_needsign'"><spring:message code="z_0275"/></span>

				</div>
			</div>
			<div class="task_item" >
				<button v-on:click="signTask" v-if="data.taskStatusCode === 'status_needsign'" type="button" class="el-button btn-primary text-button el-button--text el-button--medium">
					<span style="color: #f5f5f5;"> <spring:message code="z_0276"/></span>
				</button>

				<button v-on:click="detail" v-if="data.taskStatusCode === 'status_3' || data.taskStatusCode === 'status_needsign' "  type="button" class="el-button btn-primary text-button el-button--text el-button--medium">
					<span style="color: #f5f5f5;"> <spring:message code="auto_2008"/></span>
				</button>
			</div>
		</li>
	</ul>
</template>

<template id="courselecturertemplete">
<section>
	<span class="avatar" style="float: left;"><img src="../img/people.png" alt=""></span>
	<div class="info" style="float: left; padding: 5px; ">
		<p class="pointer hover-blue">{{data.teacherName}}</p>
		<p>{{data.teacherType}}</p>
	</div>
</section>
</template>

<template id="coursemarktemplete">
<!-- <div class=" box-container"
	style="width: 840px; margin: auto; margin-top: 10px; margin-botom: 10px">
	<div class="list-item">
		<div style="clear: both"></div>
		<div class="el-row" style="margin-left: -5px; margin-right: -5px;">
			<div class="el-col el-col-2"
				style="padding-left: 5px; padding-right: 5px;">
				<a href="#/u/achievement/K39VU6IO2Q8000" class="" target="_blank"><img
					alt="" class="aside-avatar"
					src="data:image/png;base64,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"></a>
			</div>
			<div class="el-col el-col-22"
				style="padding-left: 5px; padding-right: 5px;">
				<div class="name-time">
					<a href="#" class=""><div class="name">{{data.creater}}</div></a>
					<div class="time">{{data.createtime}}</div>
				</div>

				<div class="mt-20 rich-text">
					<div class="ellipsis-wrapper">
						<div class="text">{{data.title}}</div>
						<div class="text">{{data.content}}</div>
					</div>
				</div>
				<div v-if="data.editable" class="like-edit">
				<button type="button" class="btn-primary"><spring:message code="auto_2117"/>
						<i class="el-icon-edit"></i>
						<span v-on:click="editMark" v-bind:id='data.id' v-bind:content='data.content' v-bind:title='data.title' > <spring:message code="0000_title_edit"/></span>
				</button>
				<button type="button" class="btn-normal" ><spring:message code="auto_2117"/>
						<i class="el-icon-edit" ></i>
						<span v-on:click="deleteMark" v-bind:id='data.id'> <spring:message code="0000_title_del"/></span>
				</button>
					<div>
					</div>
				</div>
			</div>
		</div>
		<div style="clear: both"></div>
	</div>
</div> -->
<div class="el-row" style="margin-left: -5px; margin-right: -5px;">
	<div class="el-col el-col-2"
		style="padding-left: 5px; padding-right: 5px;">
		<a href="javascript:void(0)" class="" ><img data-v-d2f7695e=""
			alt="" class="aside-avatar" src="../img/people.png"> </a>
	</div>
	<div class="el-col el-col-22"
		style="padding-left: 5px; padding-right: 5px;">
		<div class="name-time">
			<a href="javascript:void(0)" class=""><div data-v-d2f7695e=""
					class="name">{{data.creater}}</div></a>
			<div class="time">{{data.createtime}}</div>
		</div>
		<div class="mt-20 rich-text">
			<div class="ellipsis-wrapper">
				<div class="title" v-if="data.title"  style="font-size: 16px; color: #222">{{data.title}}</div>
				<div class="text"  v-if="data.content" style="color: #666">{{data.content}}</div>
				<!---->
			</div>
		</div>
		<div class="like-edit" style="padding:0px; position: relative;float: right;" v-if="data.editable">

			<div >
				<button type="button"
					class="el-button text-button mr-20 el-button--text el-button--medium"  v-on:click="editMark" v-bind:id='data.id' v-bind:content='data.content' v-bind:title='data.title' >
					<span> <spring:message code="0000_title_edit"/> </span>
				</button>
				<button type="button"
					class="el-button text-button el-button--text el-button--medium" v-on:click="deleteMark" v-bind:id='data.id'>
					<span> <spring:message code="0000_title_del"/> </span>
				</button>
			</div>
		</div>

	</div>
</div>
</template>
<template id="coursequestionanswertemplete">
<div class="el-row" style="margin-left: -5px; margin-right: -5px;">
	<div class="el-col el-col-2"
		style="padding-left: 5px; padding-right: 5px;">
		<a href="#" class="" target="_blank"><img alt=""
			class="aside-avatar" src="../img/people.png"> </a>
	</div>
	<div class="el-col el-col-22"
		style="padding-left: 5px; padding-right: 5px;">
		<div class="name-time">
			<a href="#" class="" target="_blank"><div 
					class="name">{{data.name}}</div></a>
			<div class="time">{{data.answertime}}</div>
		</div>
		<div class="mt-20 rich-text">
			<div class="ellipsis-wrapper">
				<div class="text">{{data.content}}</div>

			</div>
		</div>
	</div>
	<div v-if="data.editable" class="like-edit"
		style="padding: 0px; position: relative; float: right;">

		<div>
			<button type="button"
				class="el-button text-button el-button--text el-button--medium"
				v-on:click="editAnswer" v-bind:id='data.id'>
				<span> <spring:message code="0000_title_edit"/> </span>
			</button>
			<button type="button"
				class="el-button text-button el-button--text el-button--medium"
				v-on:click="deleteAnswer" v-bind:id='data.id'>
				<span> <spring:message code="0000_title_del"/> </span>
			</button>
		</div>
	</div>
</div>
</template>

<template id="coursecommenttemplete">
<div class="comment-data box-container" style="margin-bottom: 15px;">
	<div class="comment-item el-row"
		style="margin-left: -10px; margin-right: -10px;">
		<div class="el-col el-col-2"
			style="padding-left: 20px; padding-right: 10px;">
			<a href="javascript:void(0)"><img alt="" src="../img/people.png"
				class="aside-avatar"></a>
		</div>
		<div class="el-col el-col-22"
			style="padding-left: 10px; padding-right: 20px;">
			<div class="name-time">
				<a href="javascript:void(0)"><div class="name">{{data.creater}}</div></a>
				<div class="time">{{data.createtime}}</div>
			</div>
			<div>
				<div role="slider" class="el-rate score-rate">
					<el-rate  v-model="rate" disabled allow-half></el-rate><!--v-model="data.overallRate"  -->
				</div>
			</div>
			<div class="content">{{data.content}}</div>
			<div class="like-edit"
				style="padding: 0px; position: relative; float: right;">
				<div v-if="data.editable">
					<button type="button"
						class="el-button text-button el-button--text el-button--medium" v-on:click="deleteComment" v-bind:id='data.id'> 
						<span> <spring:message code="0000_title_del"/> </span>
					</button>
				</div>
			</div>
		</div>
	</div>
</div>
</template>


<template id="coursecommentoveralltemplete">
	<div class="comment-data box-container" style="margin-bottom: 15px;">

		<div  class="like-edit" style="padding: 0px; position: relative;">
		
			<div v-if="!canedit" style="float:right;padding: 5px;display: flex; flex-direction: column;">
				<div style="padding: 5px 0;">
					<div class="el-col el-col-2" style="width: 40px;">
						<a href="javascript:void(0)"><img alt="" src="../img/people.png" class="aside-avatar" style="width:30px;height: 30px;"></a>
					</div>
					<div style="float: left;padding: 7px 10px 0 10px;">
						 <span style="font-weight: bold;font-size: medium;">{{data.creater}}</span>
					</div>
					<div style="float:left;font-size: small;padding:7px 10px 0 100px;">
						<spring:message code="auto_2108" />:
						<span style="font-weight: bold;font-size: medium;">{{data.createtime}}</span>
					</div>
				</div>
				<div style="display: flex;flex-direction: column;">
				
					<div style="flex: 1; padding: 5px 0;display: flex;flex-direction: row;">
						<span style="font-weight: bold;font-size: medium;padding-top: 4px;"><spring:message code="z_0333"/>:</span>
 						<span class="row-rate-display" style=" padding-left: 10px;" ><el-rate v-model="data.avgOverRate" disabled :show-score="true" allow-half></el-rate></span>
					</div>

					<div style="flex: 1; padding: 5px 0;display: flex;flex-direction: row;">
						<span style=" font-size: medium;padding-top: 4px;"><spring:message code="z_0334"/>:</span>
 						<span class="row-rate-display" style=" padding-left: 10px;" ><el-rate v-model="data.avgTaskConentItems" disabled :show-score="true" allow-half></el-rate></span>
					</div>

					<div v-if="data && data.hasLecturers " style="flex: 1; padding: 5px 0;display: flex;flex-direction: row;">
						<span style=" font-size: medium;padding-top: 4px;"><spring:message code="z_0335"/>:</span>
 						<span class="row-rate-display" style=" padding-left: 10px;" ><el-rate v-model="data.avgTeachConentItems"  disabled :show-score="true" allow-half></el-rate></span>
					</div>

					<div style="flex: 1; padding: 5px 0;display: flex;flex-direction: row;">
						<span style=" font-size: medium;padding-top: 4px;"><spring:message code="z_0336"/>:</span>
 						<span class="row-rate-display" style=" padding-left: 10px;" ><el-rate v-model="data.avgManageRate" disabled :show-score="true" allow-half></el-rate></span>
					</div>

				 
					 
				</div>
			</div>

			<div v-if="!canedit && data.editable" style="float:right;">
				<button type="button" class="el-button text-button el-button--text el-button--medium" v-on:click="deleteComment">
					<span> <spring:message code="3000_44"/> </span>
				</button>
			</div>

		</div>

		<div v-if="canedit || data.showDetail !== undefined &&  !data.showDetail">
			<div class="el-row" style="margin-left: -10px; margin-right: -10px; min-height: 20px; padding: 10px;">
		
				<div style="padding: 5px 0;">
					<span style="font-weight: bold;font-size: 17px;"><spring:message code="z_0315"/></span>
					<span v-if="canedit">
						<el-button type="primary" icon="el-icon-plus" size="mini" class="el_btn_add"
							v-on:click="addCourseTaskEvu"><spring:message code="3000_43"/></el-button>
					</span>
					<span v-else role="slider" class="el-rate score-rate">
						<span style="padding-left: 100px;font-size: medium;"><spring:message code="auto_2103"/>: </span>
						<span style=" padding-left: 10px;color: gold; font-weight: bold;font-size: 18px;">{{data.avgTaskConentItems}}</span>
					</span>
				</div>
				<div v-if="data && data.taskConentItems">
					<div v-for="(item, i) in data.taskConentItems" :key="i" class="card-rate-dis">
						<div style="flex:1">
							<div style="padding: 0 10px 20px 0;width:auto;">
								<span class="score-name"><spring:message code="auto_2071"/><span class="red">*</span>：<span v-if="!canedit">{{item.taskName}}
									</span></span>
								<div v-if="canedit" role="slider" class="el-rate score-rate">
		
		
									<el-select v-model="item.taskid" clearable placeholder="<spring:message code='auto_626'/>">
										<el-option v-for="(item ,i) in data.allCourseTaskArray" :key="item.id"
											:label="item.name" :value="item.id" :disabled="disabledTaskChoose(item)">
											<span style="float: left; color:#8492a6;font-size: 13px;">{{item.name}}</span>
											<span style="float: right; color:#8492a6;font-size: 13px;">{{item.typeText}}</span>
										</el-option>
									</el-select>
		
		
								</div>
								<span v-if="item.error && !item.taskid" style="color:#F00">{{item.error }}</span>
							</div>
							<div style="display: flex; flex-direction: column;">
								<div class="rate-content-show">
		
									<div class="score-name row-title-display"><spring:message code="z_0294"/></div>
									<div v-if="canedit" role="slider" class="row-rate-display">
										<el-rate v-model="item.necessityRate" allow-half></el-rate>
									</div>
									<div v-else role="slider" class="row-rate-display">
										<el-rate v-model="item.necessityRate" disabled allow-half></el-rate>
									</div>
								</div>
								<div class="rate-content-show">
									<div class="score-name row-title-display"><spring:message code="z_0295"/></div>
									<div v-if="canedit" role="slider" class="row-rate-display">
										<el-rate v-model="item.pertinenceRate" allow-half></el-rate>
									</div>
									<div v-else role="slider" class="row-rate-display">
										<el-rate v-model="item.pertinenceRate" disabled allow-half></el-rate>
									</div>
								</div>
								<div class="rate-content-show">
									<div class="score-name row-title-display"><spring:message code="z_0296"/></div>
									<div v-if="canedit" role="slider" class="row-rate-display">
										<el-rate v-model="item.processRate" allow-half></el-rate>
									</div>
									<div v-else role="slider" class="row-rate-display">
										<el-rate v-model="item.processRate" disabled allow-half></el-rate>
									</div>
								</div>
							</div>
						</div>
						<div style="padding-top:33.5px">
							<span v-if="canedit">
								<el-button type="primary" class="el_btn_del" icon="el-icon-delete" size="mini"
									v-bind:id='item.id' plain v-on:click="delCourseTaskEvu"><spring:message code="3000_44"/>
								</el-button>
							</span>
							<span v-else>
								<span style="padding-left: 100px;font-size: medium;"><spring:message code="auto_2144"/> </span>
								<span
									style=" padding-left: 10px;color: gold; font-weight: bold;font-size: 18px;">{{item.avgTaskContentRate}}</span>
							</span>
						</div>
		
					</div>
				</div>
			</div>
		
			<div v-if="data && data.hasLecturers " class="el-row" style="margin-left: -10px; margin-right: -10px; min-height: 20px; padding: 10px;">
				<div style="padding: 5px 0;">
					<span style="font-weight: bold;font-size: 17px;"><spring:message code="z_0316"/></span>
					<span v-if="canedit">
						<el-button type="primary" class="el_btn_add" icon="el-icon-plus" size="mini"
							v-on:click="addCourseTeacherEvu"><spring:message code="3000_43"/></el-button>
					</span>
					<span v-else role="slider" class="el-rate score-rate">
						<span style="padding-left: 100px;font-size: medium;"><spring:message code="auto_2103"/>: </span>
						<span style=" padding-left: 10px;color: gold; font-weight: bold;font-size: 18px;">{{data.avgTeachConentItems}}</span>
					</span>
				</div>
				<div v-if="data && data.teachConentItems">
					<div v-for="(item, i) in data.teachConentItems" :key="i" class="card-rate-dis">
						<div style="flex:1">
							<div style="padding: 0 10px 20px 0;width:auto;">
								<span class="score-name"><spring:message code="auto_1659"/><span class="red">*</span>：<span v-if="!canedit">{{item.lecturer}}
									</span></span>
								<div v-if="canedit" role="slider" class="el-rate score-rate">
									<el-select v-model="item.tid" clearable placeholder="<spring:message code='auto_626'/>">
										<el-option v-for="(item ,i) in data.allCourseTeacherArray" :key="item.id"
											:label="item.teacherName" :value="item.id" :disabled="disabledTeacherChoose(item)">
											<span style="float: left;">{{item.teacherName}}</span>
											<span
												style="float: right; color:#8492a6;font-size: 13px;">{{item.teacherType}}</span>
										</el-option>
									</el-select>
								</div>
		
								<span v-if="item.error && !item.tid" style="color: #F00;">{{item.error }}</span>
							</div>
							<div style="display: flex; flex-direction: column;">
								<div class="rate-content-show">
		
									<div class="score-name row-title-display"><spring:message code="z_0298"/></div>
									<div v-if="canedit" role="slider" class="row-rate-display">
										<el-rate v-model="item.knowledgeRate" allow-half></el-rate>
									</div>
									<div v-else role="slider" class="row-rate-display">
										<el-rate v-model="item.knowledgeRate" disabled allow-half></el-rate>
									</div>
								</div>
								<div class="rate-content-show">
									<div class="score-name row-title-display"><spring:message code="z_0299"/></div>
									<div v-if="canedit" role="slider" class="row-rate-display">
										<el-rate v-model="item.attitudeRate" allow-half></el-rate>
									</div>
									<div v-else role="slider" class="row-rate-display">
										<el-rate v-model="item.attitudeRate" disabled allow-half></el-rate>
									</div>
								</div>
								<div class="rate-content-show">
									<div class="score-name row-title-display"><spring:message code="z_0300"/></div>
									<div v-if="canedit" role="slider" class="row-rate-display">
										<el-rate v-model="item.interactionRate" allow-half></el-rate>
									</div>
									<div v-else role="slider" class="row-rate-display">
										<el-rate v-model="item.interactionRate" disabled allow-half></el-rate>
									</div>
								</div>
		
								<div class="rate-content-show">
									<div class="score-name row-title-display"><spring:message code="z_0301"/></div>
									<div v-if="canedit" role="slider" class="row-rate-display">
										<el-rate v-model="item.flexibleRate" allow-half></el-rate>
									</div>
									<div v-else role="slider" class="row-rate-display">
										<el-rate v-model="item.flexibleRate" disabled allow-half></el-rate>
									</div>
								</div>
								<div class="rate-content-show">
									<div class="score-name row-title-display"><spring:message code="z_0302"/></div>
									<div v-if="canedit" role="slider" class="row-rate-display">
										<el-rate v-model="item.explainRate" allow-half></el-rate>
									</div>
									<div v-else role="slider" class="row-rate-display">
										<el-rate v-model="item.explainRate" disabled allow-half></el-rate>
									</div>
								</div>
							</div>
						</div>
						<div style="padding-top:53.5px">
							<span v-if="canedit">
								<el-button type="primary" class="el_btn_del" icon="el-icon-delete" size="mini" plain
									v-bind:id='item.id' v-on:click="delCourseTeacherEvu"><spring:message code="3000_44"/></el-button>
							</span>
							<span v-else>
								<span style="padding-left: 100px;font-size: medium;"><spring:message code="auto_2144"/> </span>
								<span
									style=" padding-left: 10px;color: gold; font-weight: bold;font-size: 18px;">{{item.avgTeacherRate}}</span>
							</span>
						</div>
		
		
					</div>
				</div>
			</div>
		
			<div class="el-row" style="margin-left: -10px; margin-right: -10px; min-height: 20px; padding: 10px;">
				<div>
					<span v-if="data && data.hasLecturers " style="font-weight: bold;font-size: 17px;padding: 5px 0;">
						<spring:message code="z_0317"/>
					</span>
					<span v-else style="font-weight: bold;font-size: 17px;padding: 5px 0;">
						<spring:message code="z_0509"/>
					</span>
				
					<span v-if="!canedit" role="slider" class="el-rate score-rate">
						<span style="padding-left: 100px;font-size: medium;"><spring:message code="auto_2103"/>: </span>
						<span style=" padding-left: 10px;color: gold; font-weight: bold;font-size: 18px;">{{data.avgManageRate}}</span>
					</span>
				
				</div>
		
				<div style="display:flex;flex-direction: row;border-radius: 10px;padding: 10px 20px;">
					<div style="display: flex; flex-direction: column; flex:1;">
						<div class="rate-content-show">
		
							<div class="score-name row-title-display"><spring:message code="z_0303"/></div>
							<div v-if="canedit" role="slider" class="row-rate-display">
								<el-rate v-model="data.arrangeRate" allow-half></el-rate>
							</div>
							<div v-else role="slider" class="row-rate-display">
								<el-rate v-model="data.arrangeRate" disabled allow-half></el-rate>
							</div>
						</div>
						<div class="rate-content-show">
							<div class="score-name row-title-display"><spring:message code="z_0304"/></div>
							<div v-if="canedit" role="slider" class="row-rate-display">
								<el-rate v-model="data.serviceRate" allow-half></el-rate>
							</div>
							<div v-else role="slider" class="row-rate-display">
								<el-rate v-model="data.serviceRate" disabled allow-half></el-rate>
							</div>
						</div>
						<div class="rate-content-show">
							<div class="score-name row-title-display"><spring:message code="z_0305"/></div>
							<div v-if="canedit" role="slider" class="row-rate-display">
								<el-rate v-model="data.materialsRate" allow-half></el-rate>
							</div>
							<div v-else role="slider" class="row-rate-display">
								<el-rate v-model="data.materialsRate" disabled allow-half></el-rate>
							</div>
						</div>
		
						<div class="rate-content-show">
		
							<div class="score-name row-title-display"><spring:message code="z_0306"/></div>
							<div v-if="canedit" role="slider" class="row-rate-display">
								<el-rate v-model="data.siteFacilityRate" allow-half></el-rate>
							</div>
							<div v-else role="slider" class="row-rate-display">
								<el-rate v-model="data.siteFacilityRate" disabled allow-half></el-rate>
							</div>
						</div>
		
						<div class="rate-content-show">
		
							<div class="score-name row-title-display"><spring:message code="z_0307"/></div>
							<div v-if="canedit" role="slider" class="row-rate-display">
								<el-rate v-model="data.teachOrganizationRate" allow-half></el-rate>
							</div>
							<div v-else role="slider" class="row-rate-display">
								<el-rate v-model="data.teachOrganizationRate" disabled allow-half></el-rate>
							</div>
						</div>
						<div class="rate-content-show">
							<div class="score-name row-title-display"><spring:message code="z_0308"/></div>
							<div v-if="canedit" role="slider" class="row-rate-display">
								<el-rate v-model="data.helpfulnessRate" allow-half></el-rate>
							</div>
							<div v-else role="slider" class="row-rate-display">
								<el-rate v-model="data.helpfulnessRate" disabled allow-half></el-rate>
							</div>
						</div>
						<div class="rate-content-show">
							<div class="score-name row-title-display"><spring:message code="z_0309"/></div>
							<div v-if="canedit" role="slider" class="row-rate-display">
								<el-rate v-model="data.strictRate" allow-half></el-rate>
							</div>
							<div v-else role="slider" class="row-rate-display">
								<el-rate v-model="data.strictRate" disabled allow-half></el-rate>
							</div>
						</div>
		
						<div class="rate-content-show">
		
							<div class="score-name row-title-display"><spring:message code="z_0310"/></div>
							<div v-if="canedit" role="slider" class="row-rate-display">
								<el-rate v-model="data.recommendabilityRate" allow-half></el-rate>
							</div>
							<div v-else role="slider" class="row-rate-display">
								<el-rate v-model="data.recommendabilityRate" disabled allow-half></el-rate>
							</div>
						</div>
					</div>

					<div >
						<span v-if="!canedit">
							<span style="padding-left: 100px;font-size: medium;"><spring:message code="auto_2144"/> </span>
							<span style=" padding-left: 10px;color: gold; font-weight: bold;font-size: 18px;">{{data.avgManageRate}}</span>
						</span>
					
					</div>
		
				</div>
			</div>
		
			<div class="el-row" style="margin-left: -10px; margin-right: -10px; min-height: 20px; padding: 10px;">
				<span v-if="data && data.hasLecturers " style="font-weight: bold;font-size: 17px;padding: 5px 0;">
					<spring:message code="z_0318"/>
				</span>
				<span v-else style="font-weight: bold;font-size: 17px;padding: 5px 0;">
					<spring:message code="z_0510"/>
				</span>


				<div class="el-row"
					style="margin-left: -10px; margin-right: -10px; margin-top: 10px;display: flex;flex-direction: row;">
					<div class="el-col el-col-2" style="padding-left: 20px; padding-right: 10px;width: 80px;">
						<a href="javascript:void(0)"><img alt="" src="../img/people.png" class="aside-avatar"></a>
					</div>
					<div class="el-col el-col-22" style="padding-left: 10px; padding-right: 20px;flex: 1;">
						<div v-if="canedit" class="el-textarea el-input--medium">
							<textarea autocomplete="off" placeholder="<spring:message code='z_0319'/>" maxlength="500"
								class="el-textarea__inner" id="postTextarea_content" v-model="data.impressionContent"
								style="min-height: 110px; height: 110px;"></textarea>
						</div>
						<div v-else class="el-textarea el-input--medium">
							<textarea autocomplete="off" placeholder="<spring:message code='z_0319'/>" maxlength="500"
								class="el-textarea__inner" id="postTextarea_content" v-model="data.impressionContent"
								style="min-height: 110px; height: 110px;" disabled></textarea>
						</div>
					</div>
				</div>
			</div>
		
			<div class="el-row" style="margin-left: -10px; margin-right: -10px; min-height: 20px; padding: 10px;">
				<span v-if="data && data.hasLecturers " style="font-weight: bold;font-size: 17px;padding: 5px 0;">
					<spring:message code="z_0320"/>
				</span>
				<span v-else style="font-weight: bold;font-size: 17px;padding: 5px 0;">
					<spring:message code="z_0511"/>
				</span>

				<div class="el-row"
					style="margin-left: -10px; margin-right: -10px; margin-top: 10px;display: flex;flex-direction: row;">
					<div class="el-col el-col-2" style="padding-left: 20px; padding-right: 10px;width: 80px;">
						<a href="javascript:void(0)"><img alt="" src="../img/people.png" class="aside-avatar"></a>
					</div>
					<div class="el-col el-col-22" style="padding-left: 10px; padding-right: 20px;flex: 1;">
						<div v-if="canedit" class="el-textarea el-input--medium">
							<textarea autocomplete="off" placeholder="<spring:message code='z_0321'/>" maxlength="300"
								v-model="data.suggestionsContent" class="el-textarea__inner" id="postTextarea_content"
								style="min-height: 110px; height: 110px;"></textarea>
						</div>
						<div v-else class="el-textarea el-input--medium">
							<textarea autocomplete="off" placeholder="<spring:message code='z_0321'/>" maxlength="300" disabled
								v-model="data.suggestionsContent" class="el-textarea__inner" id="postTextarea_content"
								style="min-height: 110px; height: 110px;"></textarea>
						</div>
					</div>
				</div>
			</div>
		
			<div style="margin-left: -10px; margin-right: -10px; margin-top: 10px;display: flex;flex-direction: column;">
		
		
				<div class="el-col">
		
					<div v-if="canedit" class="like-edit" style="padding: 0px; position: relative; float: right;">
						<button type="button" class="el-button text-button el-button--text el-button--medium"
							v-on:click="postComment">
							<span>
								<spring:message code="auto_2146" />
							</span>
						</button>
					</div>
				</div>
			</div>
		</div>

		<div v-if="!canedit" style="text-align: center;">
			<el-button  v-if="data.showDetail == undefined ||  data.showDetail" v-on:click="changeShow"> <spring:message code="z_0322" /> </el-button>
			<el-button  v-else v-on:click="changeShow"> <spring:message code="z_0323" /> </el-button>
			</el-button>
		</div>
	</div>
</template>

<!-- OTS培训 && OTS培训练习 -->
<template id="otstraintasktemplate">
	<ul class="content" style="padding: 15px 36px; margin-top: 20px;cursor: auto;">
		<li style="position: relative;">
			<div class="diF"> 
				<div>
					<img v-if="data.type=='otstraintask'" src="../img/otstraintask.svg" class="iplay aligncenter" />
					<img v-if="data.type=='otstraintaskpractice'" src="../img/otstraintaskpractice.svg" class="iplay aligncenter" />
				</div> 
				<div class="taskDescDom">
					<div class="aligncenter taskName">
						<spring:message code="auto_1671"/>{{no}}<spring:message code="auto_1603"/>{{data.name}}
						<div v-if="data.startTime && data.endTime" class="taskTime">{{data.startTime}}~{{data.endTime}}</div>
					</div>
				</div>
				<div style="position: absolute; right: 0px;" class="statusDesc">
					<span class="status_1" v-if="data.taskStatusCode === 'status_1'"><spring:message code="4000_39"/></span><!--未完成-->
					<span class="status_3" v-if="data.taskStatusCode === 'status_3'"><spring:message code="4000_38"/></span><!--已完成-->
					<span class="status_0" v-if="data.taskStatusCode === 'status_0'"><spring:message code="auto_1202"/></span><!--未开始-->
					<span class="status_2" v-if="data.taskStatusCode === 'status_2'"><spring:message code="auto_1775"/></span><!--待批阅-->
					<span class="status_4" v-if="data.taskStatusCode === 'status_4'"><spring:message code="auto_2115"/></span><!--已结束-->
					<span class="status_0" v-if="data.taskStatusCode === 'status_5'"><spring:message code='x_0376'/></span>
					<span class="status_needsign" v-if="data.taskStatusCode === 'status_needsign'"><spring:message code="z_0275"/></span><!--待补签-->
					
				</div>
			</div>
			
			<div class="task_item" >

				<span v-if="(data.type ==='otstraintaskpractice' && data.taskStatusCode !== 'status_5') || data.taskStatusCode === 'status_1' || data.taskStatusCode === 'status_3'">
					<span  v-if="islocalenviroment" >
						<span v-if="isotsconfiguration == null" class="iconLoad"><i class="el-icon-loading"></i><spring:message code='x_0377'/></span>
						<el-tag v-else :type=" isotsconfiguration ? constent!=-1? 'success':'warning':'danger'">
							{{ isotsconfiguration ? constent!=-1 ? testpass : hasupdate  :noconfig}}
						</el-tag>
					</span> 
					<button v-if="checkNeedUpdate()" @click="onClickSoftware" type="button" class="el-button btn-primary text-button el-button--text el-button--medium">
						<span style="color: #f5f5f5;"><spring:message code='x_0381'/></span>
					</button>
				</span>

				<button v-on:click="detail" v-if="data.taskStatusCode === 'status_3' || data.taskStatusCode === 'status_needsign' " type="button" class="el-button btn-primary text-button el-button--text el-button--medium">
					<span style="color: #f5f5f5;"> <spring:message code="auto_2008"/></span><!--查看详情-->
				</button>
				<button v-on:click="signTask" v-if="data.taskStatusCode === 'status_needsign'" type="button" class="el-button btn-primary text-button el-button--text el-button--medium">
					<span style="color: #f5f5f5;"> <spring:message code="z_0276"/></span><!--待补签-->
				</button>
				<button type="button" class="el-button btn-primary text-button el-button--text el-button--medium"
					:disabled="lockedid == data.id || checkNeedUpdate()"
					v-if="(data.type ==='otstraintask' && data.taskStatusCode === 'status_1') || (data.type ==='otstraintaskpractice' && data.taskStatusCode !== 'status_5')"
					@click="intoOTSExam"  >
					<span style="color: #f5f5f5;"> <spring:message code="4000_41"/></span>
				</button>
				<button  v-on:click="intoOTSExam('reExam')" 
					:disabled="lockedid == data.id || checkNeedUpdate()"
					v-if="(data.taskStatusCode === 'status_3'|| data.taskStatusCode === 'status_needsign') && data.type ==='otstraintask' && data.caninto === '1' "  
					type="button" class="el-button btn-primary text-button el-button--text el-button--medium">
					<spring:message code="auto_2116"/>
				</button>
			</div>
			
		</li>
	</ul>

</template>


<div id="otspracticeDlg" style="display: none;">
	<div id="otstraintaskDetail" style="padding-top:15px;display: flex;justify-content: center;">
		<el-form label-width="120px">
			<!-- <el-form-item label="<spring:message code='4000_07'/>：">
				<el-tag type="primary" size="medium" @click="gotoOTSStepDetail">详情</el-tag>
			</el-form-item> -->
			<el-form-item label="<spring:message code='0000_starttime'/>：">{{list[0]?.cell[2]}} </el-form-item>
			<el-form-item label="<spring:message code='0000_endtime'/>：">{{list[0]?.cell[3]}} </el-form-item>
			<el-form-item label="<spring:message code='3000_35'/>：">{{list[0]?.cell[4]}} </el-form-item>
			<el-form-item label="<spring:message code='2001_17'/>：">{{list[0]?.cell[5]}} </el-form-item>
			<el-form-item label="<spring:message code='2001_18'/>：">{{list[0]?.cell[6]}} </el-form-item>
			<el-form-item label="<spring:message code='2001_19'/>：">{{list[0]?.cell[7]}}</el-form-item>
			<el-form-item label="<spring:message code='2001_20'/>：">{{list[0]?.cell[8]}} </el-form-item>
			<el-form-item label="<spring:message code='2001_22'/>：">{{list[0]?.cell[9]}} </el-form-item>
			<el-form-item label="<spring:message code='auto_1170'/>：">{{list[0]?.cell[10]}} </el-form-item>
			<el-form-item label="<spring:message code='2001_21'/>：">{{list[0]?.cell[11] }}</el-form-item>
			<el-form-item label="<spring:message code='auto_2759'/>：">{{list[0]?.cell[12]}} </el-form-item>
		</el-form>
	</div>
	
</div>



<script type="text/javascript"> 

	/** type和任务的对应关系 
	 *  taskblock          章节
	 *  examinationtask    考试
	 *  offlinetask        线下任务
	 *  Questionnairetask  问卷
	 *  scormtask          scorm课件
	 *  simtraintask       仿真实训
	 *  videotask          视频
	 *  virtualtask        半实物仿真
	 *  wordtask           文档
	 * 	otstraintask       OTS培训
	 * 	otstraintaskpractice	OTS培训练习
	 */
	var OTSDetailDlg = null
	var OTSDetailVue = null
	// 章节
	Vue.component('taskblock'/*名字不能有大寫*/, {
		template : $('#taskblocktemplete').html(),
		props : {
			data : null,
			no : null,
			isclose: false
		},
		methods : {
			into : function(item) {
				if(item["finishtype"] == "2"){
					var today = new Date();
					var start = stringToDate(item["start"]);
					var end = stringToDate(item["end"]);
					if(start > today){
						OpenMsgDlg(""+getLanguage("auto_2118")+"");
						return;	 
					}
					if(end < today){
						OpenMsgDlg(""+getLanguage("auto_2119")+"");
						return; 
					}
				}
				if(item["process"] == "100"){
					OpenMsgDlg(""+getLanguage("auto_2120")+"");
					return;
				}
				console.log("taskID:" + item.id);
				parent.AddItem("trainWeb/course/taskDetail.jsp?courseid="
						+ g_courseID + "&taskid=" + item.id
						+ "&back=trainWeb/course/CourseDetail", item.name,
						false, {"cache":"0", "stopChange":""+getLanguage("auto_2121")+"?"});
			}
		}
	});
	// scorm课件的任务
	Vue.component('scormtask'/*名字不能有大寫*/, {
		template : $('#tasktemplete').html(),
		props : {
			data : null,
			no : null,
			isclose: false
		},
		methods : {
			into : function(e) { 
				var  _this = this;
				if(_this.isclose){
					OpenConfirmDlg(""+getLanguage("auto_2122")+"", function(){
						intoDetail(e, _this.data)
				    });
					return;
				}
				intoTask(e,_this.data);
			},
			detail: function(e, data) {
				intoDetail(e, this.data);
			},
			signTask: function(e) {
				signTask(e, this.data);
			},
		}
	});
	//360全景组件
	Vue.component("trainPanoTask"/*名字不能有大寫*/, {
		template : $('#tasktemplete').html(),
		props : {
			data : null,
			no : null,
			isclose: false,
 		},
		methods : {
			into : function(e) {
                
				if(this.isclose){
					OpenMsgDlg(""+getLanguage("auto_2123")+"");
					return;
				}
				var _this = this
				PostRequest('/mainFrame/trainPano/panoPractice/checkPanoPractice', function (data) {
                    let panoSceneStr = data.data.panoScenes;
                    let list = JSON.parse(panoSceneStr);
					if(list.length>0){
						let createTime = ''
						let num = 0
						for(let i=0;i<list.length;i++){
							let panoNodes = JSON.parse(list[i].panoNodes)
							for(let j=0;j<panoNodes.length;j++){
								if(!panoNodes[j].valve){
									if(createTime == '' || panoNodes[j].createTime<createTime){
										createTime = panoNodes[j].createTime
										num = i
									}
								}
							}
						}
						window.localStorage.setItem("trainDetail"+_this.data.panoramicTrainid, new Date().getTime())
						let url = "trainPractice/index.html#/pano/"+list[num].id+'/'+_this.data.panoramicTrainid+'/myTrain/myTrain_taskId_'+_this.data.id
						parent.AddItem(url, ""+getLanguage("h_scenarioDetail")+"" , false,
							{"cache":"0", "stopChange":""+getLanguage("auto_2121")+"?", "taskid": _this.data.id})	
					}
				}, {
					id: _this.data.panoramicTrainid
				});
				
			},
			detail: function(e) {
				var _this = this
				PostRequest('/mainFrame/trainPano/panoPractice/checkPanoPractice', function (data) {
					let panoSceneStr = data.data.panoScenes;
                    let list = JSON.parse(panoSceneStr);
					if(list.length>0){
						let url = "trainPractice/index.html#/pano/"+list[0].id+'/'+_this.data.panoramicTrainid+'/seeTrain/seeTrain_taskId_'+_this.data.id
						parent.AddItem(url, ""+getLanguage("h_scenarioDetail")+"" , false)	
					}
				}, {
					id: _this.data.panoramicTrainid
				});
			},
			signTask: function(e) {
				signTask(e, this.data);
			},
		}
	});
  // 视频课件
	Vue.component('videotask'/*名字不能有大寫*/, {
		template : $('#tasktemplete').html(),
		props : {
			data : null,
			no : null,
			isclose: false,
 		},
		methods : {
			into : function(e) {
				var  _this = this;
				if(_this.isclose){
					OpenConfirmDlg(""+getLanguage("auto_2122")+"", function(){
						intoDetail(e, _this.data)
				    });
					return;
				}
				// debugger
				//intoTask(e, _this.data);
				//_this.$parent.$parent.openVideoDetail && _this.$parent.$parent.openVideoDetail(e, _this.data);
				//_this.$parent.$emit("open-detail",e, _this.data)

				var count= 0;

				function getTopParent(obj,count){
 
					if(count >10){
						return null;
					}

					if(obj.openVideoDetail){
						obj.openVideoDetail(e, _this.data);
						return obj;
					}
					getTopParent(obj.$parent,++count);
				}

				getTopParent(_this,count);
			 


			},
			detail: function(e) {
 			var  _this = this;
			_this.data.watchMode="detail";
			var count= 0;
			function getTopParent(obj,count){

				if(count >10){
					return null;
				}

				if(obj.openVideoDetail){
					obj.openVideoDetail(e, _this.data);
					return obj;
				}
				getTopParent(obj.$parent,++count);
			}

			getTopParent(_this,count);
			// intoDetail(e, this.data)
			},
			signTask: function(e) {
				signTask(e, this.data);
			},
		}
	});
  // 文档课件
	Vue.component('wordtask'/*名字不能有大寫*/, {
		template : $('#tasktemplete').html(),
		props : {
			data : null,
			no : null,
			isclose: false
		},
		methods : {
			into : function(e) {
				var  _this = this;
				
				if(_this.isclose){
					OpenConfirmDlg(""+getLanguage("auto_2122")+"", function(){
						intoDetail(e, _this.data)
				    });
					return;
				}
				intoTask(e,_this.data);
			},
			detail: function(e) {
				intoDetail(e, this.data)
			},
			signTask: function(e) {
				signTask(e, this.data);
			},
		}
	});
  // 线下任务
	Vue.component('offlinetask'/*名字不能有大寫*/, {
		template : $('#tasktemplete').html(),
		props : {
			data : null,
			no : null
		},
		methods: {
			detail:function(e){
				intoDetail(e, this.data)
			},
			signTask: function(e) {
				signTask(e, this.data);
			},
		},
		
	});
  // 考试任务
	Vue.component('examinationtask'/*名字不能有大寫*/, {
		template : $('#examinationtemplate').html(),
		props : {
			data : null,
			no : null,
			isclose: false,
		},
		methods : {
			into : function(e) {
				var _this=this;
				if(this.isclose){
					OpenMsgDlg(""+getLanguage("auto_2123")+"");
					return;
				}
				PostRequest("/mainFrame/trainWeb/ExaminationPageFolder/startupBeforExamination",function(data) {			
					if(data["result"] == "success")	
					{		
						intoTask(e,_this.data);
					}else{
						OpenMsgDlg(data["param"]);
					}
				},{"parentId":_this.data.id,"type":"forCourse"});/* PostRequest  */


			},
			detail:function(e){
				intoDetail(e, this.data)
			},
			signTask: function(e) {
				signTask(e, this.data);
			},
		}
	});
	// 仿真实训
	Vue.component('simtraintask'/*名字不能有大寫*/, {
		template : $('#simtraintasktemplete').html(),
		props : {
			data : null,
			no : null,
			isclose: false,
		},
		methods : {
			into : function(e) {
				if(this.data["process"] == "100"){
					OpenMsgDlg(""+getLanguage("auto_2120")+"");
					return;
				}
				if(this.isclose){
					OpenMsgDlg(""+getLanguage("auto_2123")+"");
					return;
				}
				var StartApplicationRequestConfig ={'courseid': this.data.courseid, 'examid': this.data.examid,"taskid":this.data.taskid,"type":e};
				 
				PostRequest('/mainFrame/trainWeb/startupApplication',function(data) {
						if(!IsNull(data["param"])){
							OpenMsgDlg(data["param"]);
							return;
						}
						location.href = data.data;
						 
				},StartApplicationRequestConfig);

				//开始仿真考试练习与考试为同一接口 
				//alert(""+getLanguage("auto_2124")+"");
				/* var StartApplicationRequestConfig = JSON.stringify( { 'courseid': '1', 'examid': '7d38456946ed45a8b7e96a22e08bf004', 'userID': '123' });
				 $.ajax({
			            url: 'http://59.111.104.40/home/startupApplication',
			            type: "post",
			            dataType: "JSON",
			            data: StartApplicationRequestConfig,
			            success: function (data) {
			                location.href = data.data;
			            }
			        }); */
			},
			detail: function(e) {
				intoDetail(e, this.data);
				console.error(""+getLanguage("auto_2125")+"", this.data)
			},
			signTask: function(e) {
				signTask(e, this.data);
			},
		}

	});	
	// 练习
	Vue.component('execisetask'/*名字不能有大寫*/, {
		template : $('#tasktemplete').html(),
		props : {
			data : null,
			no : null,
			isclose: false
		},
		methods : {
			into : function(e) {
				if(this.isclose){
					OpenMsgDlg(""+getLanguage("auto_2123")+"");
					return;
				}
			 	//弹出考试练习新窗口
				intoTask(e, this.data);
			},
			detail: function(e) {
				intoDetail(e, this.data);
			},
			signTask: function(e) {
				signTask(e, this.data);
			},
		}
	});
	Vue.component('virtualtask'/*名字不能有大寫*/, {
		template : $('#virtualtasktemplete').html(),
		props : {
			data : null,
			no : null
		},
		methods : {
			into : function(e) {
			 	//弹出考试练习新窗口
				intoTask(e, this.data);
			},
			detail: function(e) {
				intoDetail(e, this.data);
			},
			signTask: function(e) {
				signTask(e, this.data);
			},
			
		}
	});
	
	// OTS培训
	Vue.component('otstraintask'/*名字不能有大寫*/, {
		template : $('#otstraintasktemplate').html(),
		props : {
			data : null,
			no : null,
			isclose: false,
			isotsenviroment:null,
			islocalenviroment:null,
			isotsconfiguration:null,
			websocket: null,
			usercode:null,
			constent:0,
			lockedid:''
		},
		data(){
			return{
				testpass:getLanguage('x_0378'),
				noconfig:getLanguage('x_0380'),
				hasupdate:getLanguage('x_0379'),
			}
		},
		watch:{
			data(){
			},
		},
		methods : {
			onClickSoftware(){
				let _this =  this
				installOrUpdateSoftware( 
					_this,
					_this.data,
					_this.isotsenviroment,
					_this.islocalenviroment,
					_this.isotsconfiguration,
					_this.websocket,
					_this.usercode,
					'otstraintask',
					_this.constent
				)
			},
			intoOTSExam(BtnType){
				let _this =  this
				
				if(this.isclose){
					OpenMsgDlg(""+getLanguage("auto_2123")+"");
					return;
				}
				intoExam_OTS(
					_this,
					_this.data,
					_this.isotsenviroment,
					_this.islocalenviroment,
					_this.websocket,
					_this.usercode,
					'otstraintask',
					BtnType
				)
			},
			signTask: function(e) {
				signTask(e, this.data);
			},
			checkNeedUpdate(){
				//检测环境通过,当存在验证不通过时显示安装升级软件环境
				// console.log(this.isotsenviroment,this.isotsenviroment,this.isotsconfiguration,this.constent);
				if(this.islocalenviroment===false || this.isotsenviroment===false || this.isotsconfiguration===false){
					return true;
				}
				if(this.constent==-1){

					return true;
				}
				return false;
			},
			detail(e, data) {
				intoDetail(e, this.data);
			}
		},
		mounted() {
			// 监听 myObject 对象中 name 属性的变化
			// this.$watch('data.isotsconfiguration', (newVal, oldVal) => {
			// 	// debugger
			// 	checkNeedUpdate();
			// }, { deep: true })
		}

	});

	// OTS培训练习
	Vue.component('otstraintaskpractice'/*名字不能有大寫*/, {
		template : $('#otstraintasktemplate').html(),
		props : {
			data : null,
			no : null,
			isclose: false,
			isotsenviroment:null,
			islocalenviroment:null,
			isotsconfiguration:null,
			websocket: null,
			usercode:null,
			constent:0,
			lockedid:''
		},
		data(){
			return{
				testpass:getLanguage('x_0378'),
				noconfig:getLanguage('x_0380'),
				hasupdate:getLanguage('x_0379'),
			}
		},
		watch:{
			data(){
			}
		},
		methods : {
			onClickSoftware(){
				let _this =  this
				installOrUpdateSoftware(
					_this,
					_this.data,
					_this.isotsenviroment,
					_this.islocalenviroment,
					_this.isotsconfiguration,
					_this.websocket,
					_this.usercode,
					'otstraintaskpractice',
					_this.constent
				)
			},
			intoOTSExam(){
				let _this =  this
				if(this.isclose){
					OpenMsgDlg(""+getLanguage("auto_2123")+"");
					return;
				}
				intoExam_OTS(
					_this,
					_this.data,
					_this.isotsenviroment,
					_this.islocalenviroment,
					_this.websocket,
					_this.usercode,
					'otstraintaskpractice'
				)
			},
			signTask: function(e) {
				signTask(e, this.data);
			},
			checkNeedUpdate(){
				//检测环境通过,当存在验证不通过时显示安装升级软件环境
				// console.log(this.isotsenviroment);
				if(this.islocalenviroment===false || this.isotsenviroment===false || this.isotsconfiguration===false){
					return true;
				}
				if(this.constent==-1){

					return true;  
				}
				return false;
			},
			detail(e, data) {
				intoDetail(e, this.data);
			}
		},
	});
	
	Vue.component('courselecturer'/*名字不能有大寫*/, {
		template : $('#courselecturertemplete').html(),
		props : {
			data : null
		},
		methods : {
			into : function(e) {
			}
		}
	});
	Vue.component('otsexam'/*名字不能有大寫*/, {
		template : $('#tasktemplete').html(),
		props : {
			data : null,
			no : null,
			isclose: false,
 		},
		methods : {
			into : function(e) {
				var count= 0;
				var _this=this;
				function getTopParent(obj, count) {
					if (count > 10) {
						return null;
					}
					if (obj.openOTSExamDetail) {
						obj.openOTSExamDetail(e, _this.data);
						return obj;
					}
					getTopParent(obj.$parent, ++count);
				}

				getTopParent(_this, count);
			},
			detail: function(e) {
				intoDetail(e, this.data)
			},
			signTask: function(e) {
				signTask(e, this.data);
			},
		}
	});
	
	Vue.component('task'/*名字不能有大寫*/, {
		template : $('#tasktemplete').html(),
		props : {
			data : null,
			no : null
		},
		methods : {
			into : function(e) {
				intoTask(e,this.data);
				/* if(this.data["finishtype"] == "2")
				{
					debugger;
					var today = new Date();
					var start = stringToDate(this.data["start"]);
					var end = stringToDate(this.data["end"]);
					
					if(start > today)
						{
						OpenMsgDlg(""+getLanguage("auto_2118")+"");
						return;	 
						}
					if(end < today)
					{
						OpenMsgDlg(""+getLanguage("auto_2119")+"");
						return;
						 
					}
			
				
				}
				
				if(this.data["process"] == "100")
					{
					OpenMsgDlg(""+getLanguage("auto_2120")+"");
					return;
					} */
			
				/* parent.AddItem("trainWeb/course/taskDetail.jsp?courseid="
						+ g_courseID + "&taskid=" + this.data.id
						+ "&back=trainWeb/course/CourseDetail", this.data.name,
						false, {"cache":"0", "stopChange":""+getLanguage("auto_2121")+"?"}); */
			}
		}

	});
   
	Vue.component('coursemark', {
		template : $('#coursemarktemplete').html(),
		props : {
			data : null
		},
		methods : {
			into : function(e) {

			},
			editMark : function(e) {
				editCourseMark(this.data.id,this.data.content);
			},
			deleteMark : function(e) {
				deleteCourseMark(this.data.id);
			}
		}

	});

	Vue.component('coursequestion', {
		template : $('#coursequestiontemplete').html(),
		props : {
			data : null,
			answer: {
				 type: Function,
				 default: function() {
					 parent.AddItem("trainWeb/course/courseTaskQuestion.jsp?tqId="
								+ this.data.id, this.data.title, false);
				 }
			}
		},
		methods : {
			into : function(e) {

			},
			answerEdit : function(e) {
				//打开问题编写窗口
				//openAnswerWindow(e.target.id);
				/* parent.AddItem("trainWeb/course/courseTaskQuestion.jsp?tqId="
						+ this.data.id, this.data.title, false); */
				this.$emit('answer', this.data);
			}
		}

	});
	
	Vue.component('coursequestionanswer', {
		template : $('#coursequestionanswertemplete').html(),
		props : {
			data : null
		},
		methods : {
			into : function(e) {

			},
			editAnswer : function(e) {
				editQuestionAnswer(this.data.id,this.data.content);
			},
			deleteAnswer : function(e) {
				deleteQuestionAnswer(this.data.id);
			}
		}

	});
	
	Vue.component('coursecomment', {
		template : $('#coursecommenttemplete').html(),
		props : {
			data : null,
			rate: 0
		},
		methods : {
			into : function(e) {

			},
			/* editMark : function(e) {
				editCourseMark(this.data.id,this.data.content);
			}, */
			deleteComment : function(e) {
				debugger
				deleteCourseComment(this.data.id);
			}
		}

	});

	Vue.component('courseoverallcomment', {
		template : $('#coursecommentoveralltemplete').html(),
		 props : {
		 	data : {
		 		"taskConentItems": [],
		 		"teachConentItems": [],
		 		"arrangeRate": 0,
		 		"serviceRate": 0,
		 		"materialsRate": 0,
		 		"siteFacilityRate": 0,
		 		"teachOrganizationRate": 0,
		 		"helpfulnessRate": 0,
		 		"strictRate": 0,
		 		"recommendabilityRate": 0,
		 		"impressionContent": "",
				"suggestionsContent": "",
			 },
			 canedit:true, 
		 },
	 
		methods: {
			into: function (e) {

			},

			changeShow: function (e) {
				if(this.data.showDetail === undefined ){
 					Vue.set(this.data, "showDetail", false); 
				 }else if(this.data.showDetail ){
 					Vue.set(this.data, "showDetail", false); 
				 }else{
					Vue.set(this.data, "showDetail", true); 
				 }
				  
			},


			addCourseTaskEvu: function (evt) {
				if (IsNull(this.data.taskConentItems)) {
 					Vue.set(this.data, "taskConentItems", []); //初始化[]
				}

				this.data.taskConentItems.push({
					"id": guidGenerator(),
					"taskid": "",
					"necessityRate": 0,
					"pertinenceRate": 0,
					"processRate": 0,
				});


			},
			disabledTaskChoose: function (item) {

				for (var i = 0; i < this.data.taskConentItems.length; i++) {
					if (this.data.taskConentItems[i].taskid == item.id) {
						return true;
					}
				}
				return false;

			},
			disabledTeacherChoose: function (item) {

				for (var i = 0; i < this.data.teachConentItems.length; i++) {
					if (this.data.teachConentItems[i].tid == item.id) {
						return true;
					}
				}
				return false;

			},
			postComment:function(){

				var hasError=false;
				var hasSameTask=false;

				

				if(this.data ){

					if (this.data.taskConentItems) {
						for (var i = 0; i < this.data.taskConentItems.length; i++) {
							if (!this.data.taskConentItems[i].taskid) {
								this.data.taskConentItems.splice(i, 1, { ...this.data.taskConentItems[i], error: getLanguage("auto_700") });//更新数据
								hasError = true;
							}
						}
					}
					if (this.data.teachConentItems) {
						for (var i = 0; i < this.data.teachConentItems.length; i++) {
							if (!this.data.teachConentItems[i].tid) {
								this.data.teachConentItems.splice(i, 1, { ...this.data.teachConentItems[i], error:  getLanguage("auto_700") });//更新数据
								hasError = true;
							}
						}
					}
				}

				if(hasError){
					OpenMsgDlg(getLanguage("auto_1453"));
					return;
				}							

				var that=this;
				var param = {
							"courseid":this.data.courseid,
						    "userOverallComment":JSON.stringify(this.data),
						};
						var url="/mainFrame/trainWeb/Course/postCourseOverallComment"; 	 	 
						PostRequest(url,function(data) {
							
									if(data["result"]=="Failed"){
										OpenMsgDlg(data["param"]);
										return;
									}else{
										that.data = {
											...data,
											"taskConentItems": [],
											"teachConentItems": [],
											"arrangeRate": 0,
											"serviceRate": 0,
											"materialsRate": 0,
											"siteFacilityRate": 0,
											"teachOrganizationRate": 0,
											"helpfulnessRate": 0,
											"strictRate": 0,
											"recommendabilityRate": 0,
											"impressionContent": "",
											"suggestionsContent": "",
										}																
											reloadPage();																																			 
											OpenMsgDlg(getLanguage("auto_2152"));
									}
						}, param);
						
					 },
			 

			delCourseTaskEvu: function (e) {
				var itemLength = this.data.taskConentItems.length;

				var targetid = e.target.id || e.target.parentElement.id;

				if (itemLength > 0) {
					for (var i = itemLength - 1; i >= 0; i--) {
						if (this.data.taskConentItems[i]["id"] == targetid) {
							this.data.taskConentItems.splice(i, 1);
							break;
						}
					}
				}

				var target = e.target;
				if (target.nodeName == "SPAN") {
					target = e.target.parentNode;
				}


			},
			addCourseTeacherEvu: function (evt) {
			 
				if (IsNull(this.data.teachConentItems)) {
 					Vue.set(this.data, "teachConentItems", []); //初始化[]

				}

				this.data.teachConentItems.push({
					"id": guidGenerator(),
					"tid": "",
					"knowledgeRate": 0,
					"attitudeRate": 0,
					"interactionRate": 0,
					"flexibleRate": 0,
					"explainRate": 0,
				});

				var target = evt.target;
				if (target.nodeName == "SPAN") {
					target = evt.target.parentNode;
				}

			},
			delCourseTeacherEvu: function (e) {

				var itemLength = this.data.teachConentItems.length;

				var targetid = e.target.id || e.target.parentElement.id;

				if (itemLength > 0) {
					for (var i = itemLength - 1; i >= 0; i--) {
						if (this.data.teachConentItems[i]["id"] == targetid) {
							this.data.teachConentItems.splice(i, 1);
							break;
						}
					}
				}

				var target = e.target;
				if (target.nodeName == "SPAN") {
					target = e.target.parentNode;
				}

			},
			deleteComment: function (e) {
				debugger;
				deleteCourseComment(this.data.id);
			}
			}

	});


	
	// 查看详情
	function intoDetail(e, data){
		console.log(""+getLanguage("auto_2126")+"", data.type, data)
		e.stopPropagation();
		/*parent.AddItem("trainWeb/course/taskDetail.jsp?courseid="
			+ g_courseID + "&taskid=" + data.id
			+ "&back=trainWeb/course/CourseDetail", data.name,
			false); */
		if(data.type === "examinationtask"){
			//打开详细报告
			e.stopPropagation();
			var param = {
				"id" :data.examinationReportid,
				"memberId" : "",
				"canlookanswer": data.canlookanswer || "1",
				"canlookscore": data.canlookscore || "1", 
			};
			console.error(""+getLanguage("auto_2127")+"", data.canlookanswer)
			window.top.openExaminationReport(param);
		}else if(data.type === "Questionnairetask"){
			openQuestionnarieView({
				"id" : data.questionnaireid,
				"answerid" : data.answerid
			});
		}else if(data.type === "execisetask"){ // 练习
			var param2={"id": data["examinationReportid"],"memberId":examinationMemberID};
			window.top.openExaminationReport(param2);
		}else if(data.type === "simtraintask" || data.type === "virtualtask") {
			var passScore = data.passRate / 100 * data.allScore;
			if(passScore > 0){
				passScore = passScore.toFixed(1);
			}
			var dOperation=data.detailOperation;
			var testStatusClass = data.currentScore >= passScore ? "test-pass" : "test-fail";
			var testStatusText = data.currentScore >= passScore ? ""+getLanguage("auto_1796")+"" : ""+getLanguage("auto_1797")+"";
			var htmlText = "";
			if(data.profile){
				htmlText += "<div class='item'>"+
					"<div class='detailLabel'>"+getLanguage("auto_2070")+":</div>"+
					"<div class='detailInfo'>"+data.profile+"</div>"+
				"</div>";
			}
			if(data.overTime){
				htmlText += "<div class='item'>"+
				"<div class='detailLabel'>"+getLanguage("auto_1809")+":</div>"+
				"<div class='detailInfo'>"+data.overTime+"</div>"+
			"</div>";
			}
			OpenBigMsgDlg(
				"<div class='offlineTaskDetailCom'>" +
					"<div class='item' >" +
						"<div class='detailLabel'>"+getLanguage("auto_2071")+":</div>" + 
						"<div class='detailInfo'>" + data.name+"</div>" +
					"</div>" +
					htmlText +
					"<div class='item "+testStatusClass+"'>"+getLanguage("auto_1170")+":" +data.allScore+" "+getLanguage("auto_2065")+":" +passScore+" "+getLanguage("auto_2024")+"<span class='text'>"+ data.currentScore.toFixed(1)+""+getLanguage("auto_1790")+"</span> "+getLanguage("4000_28")+"<span  class='text'>"+testStatusText+"</span></div>" +
					"<textarea rows='3' readonly cols='100'>"+dOperation+"</textarea>"+
				"</div>", 
				function() {}, 
				{
					"title": ""+getLanguage("auto_2019")+"",
					"height": 400
				})
		}else if(data.type === "offlinetask") {//将线下任务单独拿出来
			
			var passScore=0;//及格分
			if(data.rank == 0){
				passScore = data.passRate / 100 * data.allScore;
				if(passScore > 0){
					passScore = passScore.toFixed(1);
				}
			}	
			var isPass=!IsNull(data.isPass) ? data.isPass : false ;
			var isShowScore= data.rank == 0 ? "style='display:block;' ":"style='display:none;' ";
				 
			var testStatusClass = isPass ? "test-pass" : "test-fail";
			var testStatusText = isPass ? ""+getLanguage("auto_1796")+"" : ""+getLanguage("auto_1797")+"";
			var htmlText = "";
			if(data.profile){
				htmlText += "<div class='item'>"+
					"<div class='detailLabel'>"+getLanguage("auto_2070")+":</div>"+
					"<div class='detailInfo'>"+data.profile+"</div>"+
				"</div>";
			}
			if(data.overTime){
				htmlText += "<div class='item'>"+
				"<div class='detailLabel'>"+getLanguage("auto_1809")+":</div>"+
				"<div class='detailInfo'>"+data.overTime+"</div>"+
			"</div>";
			}
			OpenBigMsgDlg(
				"<div class='offlineTaskDetailCom'>" +
					"<div class='item' >" +
						"<div class='detailLabel'>"+getLanguage("auto_2071")+":</div>" + 
						"<div class='detailInfo'>" + data.name+"</div>" +
					"</div>" +
					htmlText +
					"<div class='item "+testStatusClass+"'><span "+isShowScore+">"+getLanguage("auto_1170")+":" +data.allScore+" "+getLanguage("auto_2065")+":" +passScore+"&nbsp;&nbsp;</span>"+" "+getLanguage('z_0058')+'/'+getLanguage('auto_1743')+":<span class='text'>"+ data.currentScore+"</span> "+getLanguage("4000_28")+":<span  class='text'>"+testStatusText+"</span></div>" +
				"</div>", 
				function() {}, 
				{
					"title": ""+getLanguage("auto_2019")+"",
					"height": 260
				})
		}else if(data.type === "otstraintaskpractice" || data.type === "otstraintask"){
			
			let postData={
				page:1,
				rows:10,
				querycolumn:JSON.stringify(["eid","oper","start","end","ename","code","stationNo","km","project","examno","totalScore","score","pecent","answerid"]),
				idcolumn:'eid',
				employeeids:localStorage.getItem('UserId') ,
				sidx:'start',
				sord:'desc',
				taskid:data.id,
				project:data.project,
				km:data.km,
			}
			PostRequest("/mainFrame/trainWeb/Course/queryOTSTrainScoreDetail",function(res) {			

				if(res?.result !=='Failed'){
					OTSDetailVue.list = res?.rows;
					OTSDetailVue.taskid = data.id;
					OTSDetailDlg.dialog("open");
				}
				
			},postData);

			
		}else{
			
			parent.AddItem("trainWeb/course/taskDetail.jsp?courseid="
					+ g_courseID + "&taskid=" + data.id + "&itemId=" + data.itemId
					+ "&back=trainWeb/course/CourseDetail&type=detail", data.name,
					false);
		}
	}
	function intoTask(e,data){

		e.stopPropagation();
		if(data.type === "execisetask"){
			var url=data.url;
			parent.AddItem(url+"&execise="+true + "&back=trainWeb/course/CourseDetail", data.name,false,  {"cache":"0", "stopChange":""+getLanguage("auto_2121")+"?"});
		}else{
			//在后台进行验证判断 (暂时屏蔽校验（0831）)
			/* PostRequest('/mainFrame/trainWeb/startupTask',function(e) {
				
				if(e["result"] == "success"){
					//进入任务详情
					parent.AddItem("trainWeb/course/taskDetail.jsp?courseid="
						+ g_courseID + "&taskid=" + data.id
						+ "&back=trainWeb/course/CourseDetail", data.name,
						false, {"cache":"0", "stopChange":""+getLanguage("auto_2121")+"?"});
				}
				else{
					
					OpenMsgDlg(e["param"]);
				}
				 
			},{"taskId":data.id,"courseId":g_courseID}); */
			
			let isFinished = data.taskStatusCode == 'status_3' ? true : false

			parent.AddItem("trainWeb/course/taskDetail.jsp?courseid="
					+ g_courseID + "&taskid=" + data.id+ "&tasktype=" + data.type+"&isFinished="+isFinished
					+ "&back=trainWeb/course/CourseDetail", data.name,
					false, {"cache":"0", "stopChange":""+getLanguage("auto_2121")+"?"});
		}
/* 		if(data["finishtype"] == "2")
		{
			
			var today =data.currentData;
			var start = stringToDate(data["start"]);
			var end = stringToDate(getNextDate(data["end"]));
			
			if(start > today)
				{
				OpenMsgDlg(""+getLanguage("auto_2118")+"");
				return;	 
				}

			
			if(end < today)
			{
				OpenMsgDlg(""+getLanguage("auto_2119")+"");
				return;
				 
			}
	
		
		}
		
		if(data["process"] == "100")
			{
			OpenMsgDlg(""+getLanguage("auto_2120")+"");
			return;
			} 
	
		parent.AddItem("trainWeb/course/taskDetail.jsp?courseid="
				+ g_courseID + "&taskid=" + data.id
				+ "&back=trainWeb/course/CourseDetail", data.name,
				false, {"cache":"0", "stopChange":""+getLanguage("auto_2121")+"?"});*/
	}
	function signTask(e,data) {

		OpenSignDlg(function (signUrl) {
				var param = {
					"signUrl": signUrl,
					"answerid": data.answerid
				};

				PostRequest("/mainFrame/trainWeb/Course/signCourseTask", function (data) {
					if (data["result"] == "success") {
						OpenMsgDlg(getLanguage("z_0277"));
						reloadPage();
					} else {
						OpenMsgDlg(getLanguage("z_0278"));
					}
				}, param);

			}, null, { title: data.name });

		}

	// OTS培训-安装或升级软件环境
	function installOrUpdateSoftware(that,data,isotsenviroment,islocalenviroment,isotsconfiguration,websocket,usercode,typeDlg,constent){

		openSoftwareDlg(
			function (params) {
				console.log(params);
				if(that.websocket.readyState !== WebSocket.OPEN){
					that.$emit('wsconnect','connect')
					alert('websocket' + getLanguage('x_0382'))
					return
				}
				const res1 = {
					...data,
					"host": "webClient",
					"type": "downloadOTS",
					"mes" : "",
					projectName:data.project,
					hmi:data.hmi,
					detailOperation:""
				}
				const res2={
					...data,
					"host": "webClient",
					"type" : "downloadOTSConfiguration",
					"mes" : "",
					"name": data.project,
					hmi:data.hmi,
					detailOperation:"",
				}
				let res = params === 'OTSsoftware' ? res1 : res2
				
				websocket.send(JSON.stringify(res)); //将消息发送到服务端
				
			},
			{ 
				type:'test', 
				type_Dlg:typeDlg,
				islocalenviroment:islocalenviroment,
				isotsenviroment:isotsenviroment,
				websocket:websocket,
				isotsconfiguration:isotsconfiguration,
				constent:constent
			},
		)
	}

	function canInto(that,data,isotsenviroment,islocalenviroment,websocket,usercode,typeDlg){
		openSoftwareDlg(
			function (params) {
				console.log(params);
				if(that.websocket.readyState !== WebSocket.OPEN){
					that.$emit('wsconnect','connect')
					alert('websocket' + getLanguage('x_0382'))
					return
				}
				const res ={
					"host": "webClient",
					"type" : "openClient",
					"mes" : "",
					"userCode":usercode,
					"project":data.project,
					"taskid":data.id,
					studentName:localStorage.getItem('UserName'),
					projectName: data.project,
					subject: data.km,
					scene: data.scene,
					examno: data.scene,
					remindertime: data.remindertime,
					examTime: data.minviewTime,
					hmi: data.hmi,
					reviewShow: data.type === "otstraintask" && data.reviewShow ? 1 : 0,//是否查看评分
                    canLoadSnapshot: data.type === "otstraintask" && data.canLoadSnapshot ? 1 : 0,    // 加载工况
                    canChangeKM: data.type === "otstraintask" && data.canChangeKM ? 1 : 0,    // 切换科目
					canReplay: data.type === "otstraintask" && data.canReplay ? 1 : 0,    // 重演
					dataConmmu: data.dataConmmu,
					subProcess: data.subProcess,
					maxSpeed: data.maxSpeed,
					studentCode: data.studentCode,
				}
				websocket.send(JSON.stringify(res));

				that.$emit('changestate')
				//新注册onmessge导致父组件onmessage失效
			},
			{type:'into',type_Dlg:typeDlg,data:data},
		)
	}

	// 进入OTS考试
	function intoExam_OTS(that,data,isotsenviroment,islocalenviroment,websocket,usercode,typeDlg,BtnType) {
		console.log('intoExam_OTS');
		let _this = this;
		if(isotsenviroment == null || islocalenviroment==null){
			OpenMsgDlg(getLanguage('x_0383'));
			return
		}else if(!isotsenviroment || !islocalenviroment || !data.isotsconfiguration){
			OpenMsgDlg(getLanguage('x_0384'));
			return
		}
		
		PostRequest("/mainFrame/trainWeb/Course/checkOTSTrainState",function(res) {			
			if(res?.param?.state == -2){//考试进行中
				OpenMsgDlg(getLanguage('x_0385'));

				// PostRequest("/mainFrame/trainWeb/Course/gainCourseOTSTrainResult", function (res) {
				// console.error(res);
				// },{
				// 	taskid:data.id,
				// 	ecode:localStorage.getItem('UserId'),
				// 	synscore:"1",
				// });			 
			}else if(res?.param?.state == -1){//已参与考试，不可重复考试
				OpenMsgDlg(getLanguage('x_0386'));
			}else if(typeDlg === 'otstraintaskpractice' || BtnType === 'reExam'){
				canInto(that,data,isotsenviroment,islocalenviroment,websocket,usercode,typeDlg);
			}else {
				canInto(that,data,isotsenviroment,islocalenviroment,websocket,usercode,typeDlg);
			}
		},{courseid :g_courseID, taskid :data.id});/* PostRequest  */
	}

	$(function() {
		OTSDetailVue = new Vue({
                el: "#otstraintaskDetail",
                data() {
                    return {
						list:[],
						taskid:"",
                    }
				},
				methods:{
					gotoOTSStepDetail(){
						let _this = this;
						PostRequest("/mainFrame/trainWeb/Course/checkStudentExanState",function(res) {			
							if(res?.param === "true"){//考试进行中
								OpenMsgDlg(getLanguage('x_0387'));
 		 
							}else{
								openCourseScoreStepDlg(function(params) {
			
								},{
									rowId:_this.list[0]?.cell[13],
									detailUrl:'/mainFrame/trainWeb/queryOTSTrainStepDetail',
									exportUrl:'/mainFrame/trainWeb/exportOTSTrainStepDetail',
									type:'otsTaskReport'
								})
							}
						},{taskid :_this.taskid});


						
					}
				}
            });			
                        
            
		OTSDetailDlg = $("#otspracticeDlg").dialog({
			autoOpen: false,
			width:getClientWidth()/3.9,
			height:getClientHeight()/1.3,
			modal: true,
			title:getLanguage('auto_2008'),
			appendTo: "form",
			draggable: true,
			resizeable: true,
			close: function () {
			}
		});
	})

</script>
