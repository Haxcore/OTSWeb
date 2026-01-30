<html>

<head>
	<title>任务记录表</title>
	<style>
		table{
			border:0;
			margin:0;
			border-collapse:collapse;
			font-family: Microsoft YaHei;
		}
		table td{
			padding:0;
		}
		.recordContent{
			height:200px
		}
		.recordTitle {
			text-align: center;
		}
		.recordData {
			text-align: right;
			font-size: 9pt;
		}
		.recordMainTable {}

		.recordTr td{
			border-color: black;
			border: 1px;
			border-style: solid;
			height: 20px;
			font-size: 9pt;
			vertical-align: middle;
			text-align: center;
			word-wrap: break-word;
    		word-break: break-word;
		}
		.recordTr img{
			max-width:60px;
			max-height:60px;
		}
	</style>
</head>

<body>

	<div class="recordDiv">
		<table class="recordMainTable" style="margin: 0px auto; width: 891px;">
			<colgroup>
				<col style="widtd: 150px;">
				<col style="widtd: 200px;">
				<col style="widtd: 100px;">
				<col style="widtd: 100px;">
				<col style="widtd: 100px;">
				<col style="widtd: 100px;">
				<col style="widtd: 100px;">
				<col style="widtd: 100px;">
			</colgroup>
			<tbody>
				<tr>
					<td class="recordTitle" colspan="8">任务记录表</td>
				</tr>
				<tr>
					<td class="recordData" colspan="8">
						日期:2022年 11月 8日
					</td>
				</tr>
				<tr  class="recordTr">
					<td >培训名称</td>
					<td colspan="7" >${trainName}</td>
				</tr>
				<tr  class="recordTr recordContent">
					<td >培训内容</td>
					<td colspan="7" >${content}</td>
				</tr>
				<tr  class="recordTr">
					<td >培训部门</td>
					<td colspan="3">${department}</td>
					<td >讲师</td>
					<td colspan="3">${lecturers}</td>
				</tr>
				<tr  class="recordTr">
					<td >培训时间</td>
					<td colspan="3">自${start}至${end}</td>
					<td >共计</td>
					<td colspan="3">${lecTime}小时</td>
				</tr>
				<tr class="recordTr">
					<td >部门</td>
					<td >姓名</td>
					<td >签名</td>
					<td >效果</td>
					<td >部门</td>
					<td >姓名</td>
					<td >签名</td>
					<td >效果</td>
				</tr>
				<#if studentTable??>
					<#list studentTable as student>
						<tr  class="recordTr">
							<td>
								${student.dep1}
							</td>
							<td>
								${student.name1}
							</td>
							<td>
								<img src="${student.signSrc1}" />
							</td>
							<td>
								${student.evaluation1}
							</td>
							<td>
								${student.dep2}
							</td>
							<td>
								${student.name2}
							</td>
							<td>
								<img src="${student.signSrc2}" />
							</td>
							<td>
								${student.evaluation2}
							</td>
						</tr>
					</#list>
				</#if>
				<tr  class="recordTr">
					<td>
						效果评价方式
					</td>
					<td colspan="7">
						<div>
							<input type="radio" <#if evtype == '1'>checked</#if>  name="evaluaClass" value="" />
							<label>提问/心得</label>
							<input type="radio" <#if evtype == '2'>checked</#if>  name="evaluaClass" value="" />
							<label>实操</label>
							<input type="radio" <#if evtype == '3'>checked</#if>  name="evaluaClass" value="" />
							<label>理论考试</label>
						</div>
					</td>
				</tr>
				<tr  class="recordTr">
					<td>
						培训要求效果
					</td>
					<td colspan="7">
						<input type="radio" <#if evtype == '1'>checked</#if>  name="reqResult" value="" />
						<label>A、优秀/能指导他人工作/(100~85)</label>
						<input type="radio" <#if evtype == '2'>checked</#if>  name="reqResult" value="" />
						<label>B、良好/能独立工作/(84~75)</label>
						<input type="radio" <#if evtype == '3'>checked</#if>  name="reqResult" value="" />
						<label>C、一般/能根据指导书操作/(74~60)</label>
						<input type="radio" <#if evtype == '4'>checked</#if> name="reqResult" value="" />
						<label>D、较差/尚不能操作/(59~0)</label>
					</td>
				</tr>
				<tr class="recordTr">
					<td >
						培训效果总结
					</td>
					<td colspan="7">
						<#if summary?? >
						<#list summary as sums>
							<p>${sums}</p>
						</#list>
						</#if>
					</td>
				
			<tbody>
	</div>
	</div>
</body>

</html>