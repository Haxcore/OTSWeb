<%@ page language="java" contentType="text/html; charset=utf-8"
	pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="utf-8">
<title>Insert title here</title>
</head>
<body>
	<form>
		<div class="container-fluid  form-horizontal "
			style="margin-top: 5px;">
			<div>
				<div class="row-fluid form-group">
					<div class="col-md-3">
						<div class="row-fluid ">
							<label class="col-md-3 control-label no-padding-right">
								<spring:message code="auto_1659"/>: </label>
							<div class="col-md-8">
								<input type="text" id="filter_name" class="col-md-12 filter_cell"
									placeholder="<spring:message code='0000_clickselect'/>" readonly />
								<input type='hidden' id="filter_name_id" class=" filter_cell" />
							</div>
						</div>
					</div>
					<div class="col-md-3">
						<div class="row-fluid ">
							<label class="col-md-3 control-label no-padding-right"> 
									<spring:message code="auto_2503"/>
							</label>
							<div class="col-md-8">
								<div>
									<select id="filter_type" class="col-md-12 filter_cell">
										<option value="-1"><spring:message code="auto_1263"/></option>
										<option value="0" ><spring:message code="auto_1655"/></option>
										<option value="1"><spring:message code="auto_1965"/></option>
									</select>
								</div>
							</div>
						</div>
					</div>
					<!-- <div class="col-md-3">
						<div class="row-fluid ">
							<label class="col-md-3 control-label no-padding-right">
								<spring:message code="x_0085"/>: </label>
							<div class="col-md-8">
								<input type="text" readonly id="filter_professionalType" placeholder="<spring:message code='1000_professionalType'/>"
									class="col-md-12 filter_cell" @click="chooseProfessionalType" />
							</div>
						</div>
                    </div> -->
                    <div class="col-md-3">
						<div class="row-fluid ">
							<label class="col-md-3 control-label no-padding-right">
								<spring:message code="x_0090"/>: </label>
							<div class="col-md-8" onclick="chooseLecturerLevel()">
								<input type="text" readonly id="filter_lecturerLevel" placeholder="<spring:message code='z_0032'/>" class="col-md-12 filter_cell" />
								<input type="hidden" id="filter_lecturerLevelId" class="col-md-12 filter_cell" />
							</div>
						</div>
					</div>
					<div class="col-md-3">
						<div class="btn-group">
							<button type='button' class="btn btn-primary " id="query">
								<spring:message code="0000_query" />
							</button>
							<button type='button' class="btn btn-default " id="clear">
								<spring:message code="0000_clear" />
							</button>
						</div>
					</div>
				</div>
                <div class="row-fluid form-group">
					<div class="col-md-3">
						<div class="row-fluid ">
							<label class="col-md-3 control-label no-padding-right">
								<spring:message code="2001_12"/>: </label>
							<div class="col-md-8">
								<input type="text" id="filter_startTime" placeholder="yyyy-MM-dd"
									class="col-md-12 filter_cell needtime" />
							</div>
						</div>
					</div>
					<div class="col-md-3">
						<div class="row-fluid ">
							<label class="col-md-3 control-label no-padding-right">
								<spring:message code="2001_13"/>: </label>
							<div class="col-md-8">
								<input type="text" id="filter_endTime" placeholder="yyyy-MM-dd"
									class="col-md-12 filter_cell needtime" />
							</div>
						</div>
					</div>
					
				</div>
			</div>
		</div>

		<table id="grid-table"></table>
		<div id="grid-pager"></div>
		<%@ include file="../commonResource/jsp/asynhead.jsp"%>
	</form>
	<script type="text/javascript">
		g_docReady = (function() {
			var langStr = getLangCode();
			
			$("#filter_name").click(function() {

				const ids = $("#filter_name_id").val().split("##")
				const names = $("#filter_name").val().split(",")
				openMulSelecteTeacher(function(data) { //打开多选讲师选择对话框窗口
					if(!data){
						let arr = {}
						ids.map((val,index)=>{
							names.map((_e,indey)=>{
								if(val!='' && _e!='' && index==indey){
									arr[val]={
										id:val,
										name:_e
									}
								}
							})
						})
						console.log('arr',arr);
						return arr
					}				
					var param = {
						"data" : JSON.stringify(data)
					};
					var jsonObj='';
					var teachername='';
					$.each(data, function(i,v){		
						teachername +=v.name+",";
						jsonObj  += v.id+"##";
					});									
					$("#filter_name_id").val(jsonObj);
					$("#filter_name").val(teachername);
				});

			});

			$('.needtime').datepicker({
				language : langStr === "en" ? "en-US" : 'zh-CN',
				autoclose : true,
				todayHighlight : true,
				format : "yyyy-mm-dd"
			})

			$("#clear").click(function() {
				$(".filter_cell").val("");
			});

			$("#query").click(reloadjqgrid);

			$("#grid-table").jqGrid({
				url : '/mainFrame/trainWeb/selectLectureCourse',
				datatype : 'local',
				mtype : 'post',
				height : 250,
				width : getContentWidth() - 30,
				postData : {
					"querycolumn" : JSON.stringify([ 'id','cid', 'lecturer','lecturerids', 'ltype', 'professionalType',
					 'lecturerLevel', 'lecPassRate', 'lecCompleteRate', 'name', 'type', 'score','isopen',
					 'isopentext', 'creater','creatertime', "typeid", 'start', 'end','stuno', 'unMarked', 'coursePassRate',
					  'courseCompleteRate']),
					"idcolumn" : "id"
				},
				colNames : [ 'ID','cid', ''+getLanguage('auto_1659')+'', ''+getLanguage('auto_1659')+'', ''+getLanguage('auto_1957')+'', 
						''+getLanguage('x_0085')+'', ''+getLanguage('x_0090')+'', ''+getLanguage('x_0100')+'', ''+getLanguage('x_0101')+'', 
						''+getLanguage('auto_2028')+'','<spring:message code="4000_02"/>', ''+getLanguage('4000_31')+'',
						 ''+getLanguage('auto_2082')+'',''+getLanguage('auto_2082')+'', '<spring:message code="4000_04"/>',
						'<spring:message code="4000_05"/>','typeid', ''+getLanguage('0000_starttime')+'', 
						''+getLanguage('0000_endtime')+'', ''+getLanguage('auto_2197')+'',''+getLanguage('auto_2198')+'', 
						''+getLanguage('x_0100')+'', ''+getLanguage('x_0101')+''],
				colModel : [ {
					name : 'id',
					width : 60,
					hidden : true,
				},{
					name : 'cid',
					width : 60,
					hidden : true,
					cellattr: function(rowId, tv, rawObject, cm, rdata){
						return 'id=\'cid' + rowId + "\'"
					}
				},  
				{
					name : 'lecturer',
					width : 100,
                    sortable: false,
					cellattr: function(rowId, tv, rawObject, cm, rdata){
						return 'id=\'lecturer' + rowId + "\'"
					}
				}, {
					name : 'lecturerids',
					hidden : true,
					width : 100,
					cellattr: function(rowId, tv, rawObject, cm, rdata){
						return 'id=\'lecturerids' + rowId + "\'"
					}
				}, {
					name : 'ltype',
					width : 100,
                    sortable: false,
					cellattr: function(rowId, tv, rawObject, cm, rdata){
						return 'id=\'ltype' + rowId + "\'"
					}
				},
				{
					name : 'professionalType',
					width : 100,
                    sortable: false,
					cellattr: function(rowId, tv, rawObject, cm, rdata){
						return 'id=\'professionalType' + rowId + "\'"
					}
				},
				{
					name : 'lecturerLevel',
					width : 100,
                    sortable: false,                    
					cellattr: function(rowId, tv, rawObject, cm, rdata){
						return 'id=\'lecturerLevel' + rowId + "\'"
					}
				},
				{
					name : 'lecPassRate',
					width : 100,
                    sortable: false,
					cellattr: function(rowId, tv, rawObject, cm, rdata){
						return 'id=\'lecPassRate' + rowId + "\'"
					}
				},
				{
					name : 'lecCompleteRate',
					width : 100,
                    sortable: false,
					cellattr: function(rowId, tv, rawObject, cm, rdata){
						return 'id=\'lecCompleteRate' + rowId + "\'"
					}
				},
				{
					name : 'name',
					width : 100,
					sortable: false,
					cellattr: function(rowId, tv, rawObject, cm, rdata){
						return 'id=\'name' + rowId + "\'"
					}
				}, {
					name : 'type',
					width : 100,
					sortable: false,
					cellattr: function(rowId, tv, rawObject, cm, rdata){
						return 'id=\'type' + rowId + "\'"
					}
				},
				{
					name : 'score',
					width : 100,
					sortable: false,
					cellattr: function(rowId, tv, rawObject, cm, rdata){
						return 'id=\'score' + rowId + "\'"
					}
				},
				{
					name : 'isopen',
					width : 100,
					hidden : true,
					cellattr: function(rowId, tv, rawObject, cm, rdata){
						return 'id=\'isopen' + rowId + "\'"
					}
				}, {
					name : 'isopentext',
					width : 60,
					sortable: false,
					cellattr: function(rowId, tv, rawObject, cm, rdata){
						return 'id=\'isopentext' + rowId + "\'"
					}
				}, {
					name : 'creater',
					width : 100,
					sortable: false,
					cellattr: function(rowId, tv, rawObject, cm, rdata){
						return 'id=\'creater' + rowId + "\'"
					}
				}, {
					name : 'creatertime',
					width : 150,
					sortable: false,
					cellattr: function(rowId, tv, rawObject, cm, rdata){
						return 'id=\'creatertime' + rowId + "\'"
					}
				}, {
					name : 'typeid',
					hidden : true,
					cellattr: function(rowId, tv, rawObject, cm, rdata){
						return 'id=\'typeid' + rowId + "\'"
					}
				}, {
					name : 'start',
					width : 100,
					sortable: false,
					cellattr: function(rowId, tv, rawObject, cm, rdata){
						return 'id=\'start' + rowId + "\'"
					}
				}, {
					name : 'end',
					width : 100,
					sortable: false,
					cellattr: function(rowId, tv, rawObject, cm, rdata){
						return 'id=\'end' + rowId + "\'"
					}
				}, {
					name : 'stuno',
					width : 100,
					sortable: false,
					cellattr: function(rowId, tv, rawObject, cm, rdata){
						return 'id=\'stuno' + rowId + "\'"
					}
				}, {
					name : 'unMarked',
					width : 100,
					sortable: false,
					cellattr: function(rowId, tv, rawObject, cm, rdata){
						return 'id=\'unMarked' + rowId + "\'"
					}
				},{
					name : 'coursePassRate',
					width : 100,
					sortable: false,
					cellattr: function(rowId, tv, rawObject, cm, rdata){
						return 'id=\'coursePassRate' + rowId + "\'"
					}
				},{
					name : 'courseCompleteRate',
					width : 100,
					sortable: false,
					cellattr: function(rowId, tv, rawObject, cm, rdata){
						return 'id=\'courseCompleteRate' + rowId + "\'"
					}
				}],
				viewrecords : true,
				rowNum : 30,
				rowList : [ 30, 50, 100 ],
				pager : $("#grid-pager"),
				sortname : "lecturer",
				sortorder : "asc",
				multiselect : false,
				loadComplete : function() {
					var table = this;
					setTimeout(function() {
						updatePagerIcons(table);
					}, 0);
				},
				beforeRequest:function(){
					ShowLoading()
				},
				gridComplete: function () {
					//合并单元格
					Merger("grid-table", 'lecturerids');//以planid即每个TrainPlan对象的id为比较依据
					HidenLoading()
				}
			});
			$("#grid-table").jqGrid('navGrid', "#grid-pager", {
				edit : false,
				editicon : 'ace-icon fa fa-pencil blue',
				add : false,
				addicon : 'ace-icon fa fa-plus-circle purple',
				search : false,
				del : false,
				delicon : 'ace-icon fa fa-trash-o red',
				refresh : true,
				refreshicon : 'ace-icon fa fa-refresh green'
			});
			setJqgridWidthAutoAttr("grid-table", "grid-pager");
			$("#filter").show();
			resizeGirdHeight("grid-table");
			reloadjqgrid();
		});

		function reloadjqgrid() {
			var param = {
				"lecId" : $("#filter_name_id").val(),
                "lecturerType" : $("#filter_type").val(),
                "professionalType" : $("#filter_professionalType").val(),
                "lecturerLevel" : $("#filter_lecturerLevelId").val(),
				"startTime" : $("#filter_startTime").val(),
				"endTime" : $("#filter_endTime").val()
			};
			$('#grid-table').jqGrid("clearGridData");
			$("#grid-table").jqGrid('appendPostData', param);
			$("#grid-table").jqGrid('setGridParam', {
				datatype : 'json'
			}).trigger('reloadGrid');
		}
		
		//合并单元格
		function Merger(gridName, CellName) {
			//得到显示到界面的id集合
			var showIds = $("#" + gridName + "").getDataIDs();
			//当前显示多少条
			var length = showIds.length;
			for (var i = 0; i < length;) {
				//从上到下获取一条信息
				var before = $("#" + gridName + "").jqGrid('getRowData', showIds[i]);
				//定义合并行数
				var rowSpanTaxCount = 1;
				for (j = i + 1; j <= length; j++) {
				//和上边的信息对比 如果值一样就合并行数+1 然后设置rowspan 让当前单元格隐藏
					var end = $("#" + gridName + "").jqGrid('getRowData', showIds[j]);
					if (before[CellName] == end[CellName] && !IsNull(end[CellName]) && !IsNull(before[CellName])) {
						rowSpanTaxCount++;
								
						$("#" + gridName + "").setCell(showIds[j], 'cid', '', { display: 'none' });
						$("#" + gridName + "").setCell(showIds[j], 'lecturer', '', { display: 'none' });
						$("#" + gridName + "").setCell(showIds[j], 'lecturerids', '', { display: 'none' });
						$("#" + gridName + "").setCell(showIds[j], 'ltype', '', { display: 'none' });
						$("#" + gridName + "").setCell(showIds[j], 'professionalType', '', { display: 'none' });
						$("#" + gridName + "").setCell(showIds[j], 'lecturerLevel', '', { display: 'none' });
						$("#" + gridName + "").setCell(showIds[j], 'lecPassRate', '', { display: 'none' });
						$("#" + gridName + "").setCell(showIds[j], 'lecCompleteRate', '', { display: 'none' });
					} else {
						break;
					} 
					$("#cid" + showIds[i] + "").attr("rowspan", rowSpanTaxCount);
					$("#lecturer" + showIds[i] + "").attr("rowspan", rowSpanTaxCount);
					$("#lecturerids" + showIds[i] + "").attr("rowspan", rowSpanTaxCount);
					$("#ltype" + showIds[i] + "").attr("rowspan", rowSpanTaxCount);
					$("#professionalType" + showIds[i] + "").attr("rowspan", rowSpanTaxCount);
					$("#lecturerLevel" + showIds[i] + "").attr("rowspan", rowSpanTaxCount);
					$("#lecPassRate" + showIds[i] + "").attr("rowspan", rowSpanTaxCount);
					$("#lecCompleteRate" + showIds[i] + "").attr("rowspan", rowSpanTaxCount);
				}					

				i+=rowSpanTaxCount;
			}
		}
		// 增加iframeResizeLoad事件，resize的时候调用
		function iframeResizeLoad() {
			$("#grid-table").setGridWidth(getContentWidth() - 30)
			setJqgridWidthAutoAttr("grid-table", "grid-pager");
			resizeGirdHeight("grid-table");
			$(".ui-jqgrid-hbox table").css("width", "100%")
        }
        
        function chooseProfessionalType() {
            // TODO
        }

        function chooseLecturerLevel() {
			
            window.top.OpenSelectProcessTypeLevel(function(data) {
				if(data){
					$('#filter_lecturerLevelId').val(data.lecturerLevel)
					$('#filter_lecturerLevel').val(data.name)
				}
			});
        }
	</script>
</body>
</html>
