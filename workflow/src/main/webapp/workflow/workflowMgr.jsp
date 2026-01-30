<%@ page language="java" contentType="text/html; charset=utf-8"
	pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="utf-8">
<title>Insert title here</title>

<link rel="stylesheet" href="./css/workflow.css">
<style>
	#filter_table{
		display: flex;
	}
	.type-deal{
		display: flex;
	}
	.type-deal .inputCont{
		width: 300px;
	}
	#EditDecDlg .inputList{
		display: flex;
	}
	#EditDecDlg .inputList .inputWrapCom{
		flex: 1;
	}
	#EditDecDlg textarea {
		resize: none;
	}
	
</style>
<script type="text/javascript">
	var g_hasAddRight =hasRight("2001_OTSmgr_62") ;
	var g_hasEditRight =hasRight("2001_OTSmgr_63") ;
	var g_hasDellRight =hasRight("2001_OTSmgr_64");

 
</script>
</head>
<body>
	<form>
		<%@ include file="../commonResource/jsp/head.jsp"%>
		<script type="text/javascript" src="/mainFrame/commonResource/js/vueComponent/FilterFormGroup.js" ></script>
		<script type="text/javascript" src="/mainFrame/commonResource/js/CacheGrid.js"></script>


		<div class="container-fluid  form-horizontal "  style="margin-top: 5px" id="pagesWrap">
			<two-layout v-on:resize-func = "resize">
				<template  v-slot:left>
					<div class="fd-wrap">
						<fieldset id="fd" style="margin-top: 10px; height: 100%; width: 100%;">
							<legend><spring:message code="auto_2699"/></legend>
							<div style="width: 100%; height: 97%; overflow: auto">
								<div id="CompentsationTree" style="margin-left: 10px"></div>
							</div>
						</fieldset>
					</div>
				</template>
				<template  v-slot:right>
					<fieldset id="Iteminfo" style="margin-top: 10px;">
						<legend><spring:message code="auto_2700"/></legend>
						<div id="filterArea">
							<filter-form-gronp :config="configData" @search="search"></filter-form-gronp>
						</div>
						<table id="FlowTableTable">
						</table>
						<div id="FlowTable_nav"></div>
					</fieldset>
				</template>
			 
		</two-layout>
		</div>
		<div id="caneditfielddlg" style="display: none" title="<spring:message code='auto_2703'/>">
			<table id="caneditfieldtable"></table>
		</div>
		<div id="nextemployeetablefieldDlg" style="display: none">
			<table id="nextemployeetablefieldTable">
			</table>
		</div>
		<div id="editActionDlg" style="display: none">
			<div class="edittable" style="width: 100%">
				<div class="comminfo">
					<input-wrap label="<spring:message code='auto_2071'/>:" :required="true">
						<template  v-slot:input-info >
							<input id="ActionName" class="required" name="ActionName" type="text" /> 
						</template>
					</input-wrap>
				</div>
				<div class="comminfo">
					<input-wrap label="<spring:message code='z_0240'/>" >
						<template  v-slot:input-info >
							<select id="needsign" >
								<option value="1"><spring:message code='auto_676'/></option>
								<option value="0"><spring:message code='auto_677'/></option>
							</select>
						</template>
					</input-wrap>
				 
					</div>
				</div>
				
				<div class="comminfo">
					<input-wrap label="<spring:message code='auto_2704'/>:" >
						<template  v-slot:input-info >
							<select id="actiontype" >
								<option value="0"><spring:message code="auto_1519"/></option>
								<option value="1"><spring:message code="applyto"/></option>
							</select>
						</template>
					</input-wrap>
					<div style="display: none"><spring:message code="auto_2705"/>:</div>
					<div style="display: none"><input id="dealmaxtime" type="text" /><spring:message code="auto_2706"/>
					</div>
				</div>
				<div class="deal type-deal">
					<input-wrap label="<spring:message code='auto_2707'/>:" >
						<template  v-slot:input-info >
							<select id="operType">
								<option value="0"><spring:message code="auto_2708"/></option>
								<option value="1"><spring:message code="auto_1517"/></option>
								<option value="2"><spring:message code="auto_2709"/></option>   
								<option value="3"><spring:message code="auto_2710"/></option>			 
                    			<option value="4"><spring:message code="auto_2711"/></option>
                    			<option value="5"><spring:message code="auto_2712"/></option>
                    			<option value="6"><spring:message code="auto_2713"/></option>
								<option value="7"><spring:message code="auto_2714"/></option>
								<option value="8"><spring:message code="auto_2715"/></option>
								<option value="9"><spring:message code="auto_2716"/></option>
								<option value="10"><spring:message code="x_0733"/></option>
							</select> 
						</template>
					</input-wrap>
					<div>
						<span id="param"> 
							<span id="operParam1" style="display: none">
								<input-wrap label="<spring:message code='auto_2717'/>:"  required>
									<template  v-slot:input-info >
										<input id="paramvalue" class="needbrow" readonly="readonly" type="text" /> 
										<input id="paramvalueID" type="hidden" />
									</template>
								</input-wrap> 	
							</span> 
							<span id="operParam2">
								<input-wrap label="<spring:message code='auto_2718'/>:" >
									<template  v-slot:input-info >
										<input id="param_quarters" class="needbrow" readonly="readonly" type="text" /> 
										<input id="param_quartersID" type="hidden" />
									</template>
								</input-wrap>	
							</span> 
							<span id="operParam3">
								<input-wrap label="<spring:message code='auto_2719'/>:" >
									<template  v-slot:input-info >
										<input id="Field" class="needbrow" placeholder="<spring:message code='0000_clickselect'/>" readonly="readonly" type="text" />
						 				<input id="Fieldid" readonly="readonly" type="hidden" />
									</template>
								</input-wrap> 
							</span> 
							<span id="operParam4">
								<input-wrap label="<spring:message code='auto_2720'/>:" >
									<template  v-slot:input-info >
										<input id="param_dep" class="needbrow" readonly="readonly" type="text" /> 
										<input id="param_depid" type="hidden" />
									</template>
								</input-wrap> 
							</span>
						</span>
					</div>
					
				</div>
				<div class="deal">
					<input-wrap label="<spring:message code='auto_2721'/>:" >
						<template  v-slot:input-info >
							<input id="needalldeal" type="checkbox" />
							<span style="margin-left: 5px">(<spring:message code="auto_2722"/>)</span>
						</template>
					</input-wrap>
				</div>
				<div class="deal">
					<input-wrap label="<spring:message code='auto_2723'/>:" >
						<template  v-slot:input-info >
							<span><spring:message code="agree"/></span> 
							<span> 
								<input id="oper_argee" type="checkbox" /> 
								<span><spring:message code="disagree"/></span> 
							 	<input id="oper_disagree" type="checkbox" /> 
							 	<!--
							 	 <span><spring:message code="auto_1212"/></span>
								 <input id="oper_save" 	type="checkbox" /> 
								 <span><spring:message code="auto_1211"/></span>
								 <input id="oper_check" type="checkbox" />
								 <span><spring:message code="submit"/></span> 
								 <input id="oper_sub" type="checkbox" />  
								 -->
								 <span><spring:message code="delete"/></span> 
								 <input id="oper_delete" type="checkbox" />
							</span>
						</template>
					</input-wrap>
					<!--   
						<th><spring:message code="auto_2724"/></th>
            			<td>
                			<input id="note_type" checked="checked" disabled="disabled" type="checkbox" />
                			<spring:message code="auto_1566"/>
            			</td>
            		-->
				</div>
  				<div  class="comminfo" id="caneditfieldrow">
	  				<input-wrap label="<spring:message code='auto_2725'/>:" >
							<template  v-slot:input-info >
								<textarea id="caneditfield" rows="3" readonly="readonly" style="resize: none; width: 100%; max-width: 100%; min-height: 40px;max-height: 100px;word-break: break-all;"></textarea>
               					<input type="hidden"id="caneditfieldid" />
							</template>
						</input-wrap>
               		<!--
                        <input type="text" id="caneditfield" readonly="readonly" style="width:100%"/>
                    -->
        		</div>
				<!--    
					<tr class="deal noteinfo">
            			<th><spring:message code="auto_2726"/>:</th>
            			<td colspan="3">
                			<input id="note_CreaterEmployee"   type="checkbox" />
            			</td>
        			</tr>  
        			<tr class="deal noteinfo">
            			<th><spring:message code="auto_2727"/>:</th>
			            <td colspan="3">
			                <input id="note_employee" class="needbrow" readonly="readonly" style="width: 100%" type="text" />
			                <input id="note_employeeid" style="width: 100%" type="hidden" />
			            </td>
       				 </tr>
        		-->
			</div>
		</div>
		<div id="EditDecDlg" style="display: none">
			<div class="edittable">
				<div class="inputList">
					<input-wrap label="<spring:message code='auto_2728'/>:" >
						<template  v-slot:input-info >
							<input id="decName" type="text" />
						</template>
					</input-wrap>
					<input-wrap label="<spring:message code='auto_2729'/>:" >
						<template  v-slot:input-info >
							<input id="notype" type="checkbox" />
						</template>
					</input-wrap>
				</div>
				<div class="inputList">
					<input-wrap label="<spring:message code='auto_1692'/>(True):" >
						<template  v-slot:input-info >
							<input id="TrueTitle" type="text" />
						</template>
					</input-wrap>
					<input-wrap label="<spring:message code='auto_1693'/>(False):" >
						<template  v-slot:input-info >
							<input id="FalseTitle" type="text" />
						</template>
					</input-wrap>
					<th></th>
					<td></td>
					<th></th>
					<td></td>
				</div>
				<div>
					<input-wrap label="<spring:message code='auto_2730'/>:"  :required="true">
						<template  v-slot:input-info >
							<textarea id="TrueRule" name="trueRule" class="EditDecDlg_needcheck" cols="70" rows="2"></textarea>
						</template>
					</input-wrap>
				</div>
			</div>
		</div>
		<div id="workflowDlg" style="display: none">
			<input-wrap label="<spring:message code='auto_2701'/>:" :required="true">
				<template  v-slot:input-info >
					<input type="text" id="workflowDlg_name" name="workflowDlg_name" placeholder="<spring:message code='0000_required'/>"  class="workflowDlg_needcheck required"/> 
				</template>
			</input-wrap>
		</div>
		<div id="editdlg" style="display: none; overflow: auto" title="<spring:message code='auto_2731'/>">
			<canvas id="mycanvas" style="border: 2px solid #D0D7E2"></canvas>
		</div>
		<script type="text/javascript" src="./js/draw.js"></script>
		<script type="text/javascript" src="./js/JSWorkFlow.js"></script>
	</form>
</body>
</html>
