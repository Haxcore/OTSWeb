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

<div class="container-fluid  form-horizontal " style="margin-top:5px">
<div class="row-fluid form-group">
 <div class="col-md-3">	 
  <label class="control-label no-padding-right" for="form-field-1">  <spring:message code="auto_1177"/>: </label>


<label><input   type="radio" class="ace"  id="needtodo" name="tablefilter_range" checked="checked"/><span class="lbl"> <spring:message code="auto_1178"/></span></label>
<label><input   type="radio" class="ace" id="querytable" name="tablefilter_range" /><span class="lbl"> <spring:message code="auto_1179"/></span></label>

 </div>
 <div class="col-md-9 tablefilter_needtodo">	
 
   <label class="control-label no-padding-right" for="form-field-1"> <spring:message code="auto_660"/>: </label>
    

    <label><input   type="radio" class="ace" id="tablefilter_needtype_0" name="tablefilter_needtype" checked="checked" /><span class="lbl"> <spring:message code="4000_08"/></span></label>
   
 </div>

  <div class="col-md-9 tablefilter_querytable">	

     <label class="control-label no-padding-right" for="form-field-1"> <spring:message code="auto_1180"/>: </label>

       <label><input   type="radio" class="ace" id="tablefilter_tablestate0" name="tablefilter_tablestate0" checked="checked" /><span class="lbl"> <spring:message code="4000_08"/></span></label>
    <label><input   type="radio" class="ace" id="tablefilter_tablestate1" name="tablefilter_tablestate0" /><span class="lbl"> <spring:message code="auto_1181"/></span></label>
     <label><input   type="radio" class="ace" id="tablefilter_tablestate2" name="tablefilter_tablestate0" /><span class="lbl"> <spring:message code="nopass"/></span></label>
         <label><input   type="radio" class="ace" id="tablefilter_tablestate3" name="tablefilter_tablestate0" /><span class="lbl"> <spring:message code="delete"/></span></label>
                  <label><input   type="radio" class="ace" id="tablefilter_tablestate5" name="tablefilter_tablestate0" /><span class="lbl"> <spring:message code="OK"/></span></label>

  </div>
</div>

</div>
<!--
<table border="0" cellspacing="0" cellpadding="0"  >
                        <tr>
                             
                            <td><span class="hightline" style="margin-left:10px"><spring:message code="auto_1177"/>:</span>
                                <input type="radio" /><spring:message code="auto_1178"/>
                                <input type="radio"  />单据
                 
                            </td>
                            <td class="tablefilter_needtodo">
                            </td>
                            <td class="tablefilter_needtodo">
                            <span class="hightline" style="margin-left:50px">  <spring:message code="auto_660"/>: </span>
                                <input type="radio" id="tablefilter_needtype_0" name="tablefilter_needtype" checked="checked" /><spring:message code="4000_08"/>
                                <input type="radio" id="tablefilter_needtype_1" name="tablefilter_needtype" /><spring:message code="auto_1182"/>
                                <input type="radio" id="tablefilter_needtype_2" name="tablefilter_needtype" /><spring:message code="auto_1183"/>
                                <input type="radio" id="tablefilter_needtype_3" name="tablefilter_needtype" />抄送
                
                            </td>
                            <td class="tablefilter_querytable"><span class="hightline" style="margin-left:50px"><spring:message code="auto_1180"/>:</span>
                            </td>
                            <td class="tablefilter_querytable">

                                <input type="radio" id="tablefilter_tablestate0" name="tablefilter_tablestate0" checked="checked" /><spring:message code="4000_08"/>
                                 <input type="radio" id="tablefilter_tablestate1" name="tablefilter_tablestate0" /><spring:message code="auto_1181"/>
                                 <input type="radio" id="tablefilter_tablestate2" name="tablefilter_tablestate0" /><spring:message code="nopass"/>
                                 <input type="radio" id="tablefilter_tablestate3" name="tablefilter_tablestate0" /><spring:message code="delete"/>
                                 <input type="radio" id="tablefilter_tablestate4" name="tablefilter_tablestate0" /><spring:message code="auto_1184"/>
                                 <input type="radio" id="tablefilter_tablestate5" name="tablefilter_tablestate0" />生效
                

                            </td>
                        </tr>
                    </table>
                    -->

<script type="text/javascript">
 
    function initfilterrange()
    {
        $("#needtodo").prop({ checked: true });
        $("#tablefilter_needtype_0").prop({ checked: true }); $("#tablefilter_tablestate0").prop({ checked: true });
        $(".tablefilter_querytable").hide();
        $(".tablefilter_needtodo").show();
    }
    function getfilterrange()
    {
        var range = {};

        if ($("#needtodo").is(":checked")) {
            range["range"] = 1;


            if ($("#tablefilter_needtype_0").is(":checked")) {
                range["needtype"] = 0;
            }
            if ($("#tablefilter_needtype_1").is(":checked")) {
                range["needtype"] = 1;
            }
            if ($("#tablefilter_needtype_2").is(":checked")) {
                range["needtype"] = 2;
            }
            if ($("#tablefilter_needtype_3").is(":checked")) {
                range["needtype"] = 3;
            }

        }
        else if ($("#querytable").is(":checked")) {
            range["range"] = 2;

            if ($("#tablefilter_tablestate0").is(":checked")) {
                range["tablestate"] = "";
            }
            if ($("#tablefilter_tablestate1").is(":checked")) {
                range["tablestate"] = "0";
            }

            if ($("#tablefilter_tablestate2").is(":checked")) {
                range["tablestate"] = "1";
            }

            if ($("#tablefilter_tablestate3").is(":checked")) {
                range["tablestate"] = "3";
            }

            if ($("#tablefilter_tablestate4").is(":checked")) {
                range["tablestate"] = "";
            }

            if ($("#tablefilter_tablestate5").is(":checked")) {
                range["tablestate"] = "2";
            }


        }
        return range;
    }
    $(function () {
        $(".tablefilter_querytable").hide();
        $("#querytable").click(function () {

            $(".tablefilter_querytable").show();
            $(".tablefilter_needtodo").hide();
        });
        $("#needtodo").click(function () {
            $(".tablefilter_querytable").hide();
            $(".tablefilter_needtodo").show();
        });
    });
</script>
</body>
</html>
