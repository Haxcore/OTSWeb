<%@ page language="java" contentType="text/html; charset=utf-8"
    pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>

 


<div id="TrainSystemRuleEditDlg"   style="display:none">
       <table class="edittable">
       		<div style="width: 96%">
       			<input-wrap label="<spring:message code='auto_2687'/>" >
					<template  v-slot:input-info >                       
	                    <textarea id="TrainSystemRuleEditDlg_rule_result" rows="2" cols="70"></textarea>
					</template>
				</input-wrap>
     		</div>
           <tr>
               <th style="text-align:center"><spring:message code='auto_2688'/>:</th>
                <th style="text-align:center"><spring:message code='s_completion_0005'/>:</th> 
                <th style="text-align:center"><spring:message code='auto_2689'/>:<span class="re"></span>
               </th>
           </tr>
           <tr>
               <td>
                   <select id="TrainSystemRuleEditDlg_rule_key"   style="width:180px;height:166px"></select>
               </td>  
               <td>
                   <select id="TrainSystemRuleEditDlg_rule_oper" size="7" style="width:110px;height:166px ">
                       <option value=">"> > </option>
                       <option value=">="> >= </option>
                       <option value="="> = </option>
                       <option value="!=">!=</option>
                       <option value="<"> < </option>
                       <option value="<="> <= </option>
                       <option value="("> ( </option>
                       <option value=")"> ) </option>
                      <option value="&&"> && </option>
                       <option value="||"> || </option>
                       <option value="+"> + </option>
                       <option value="-"> - </option>
                       <option value="*"> * </option>
                       <option value="/"> / </option>
                       <option value="like">like</option>
                   </select>
               </td>
               <td>
                   <textarea id="TrainSystemRuleEditDlg_rule_value" name="TrainSystemRuleEditDlg_rule_value" rows="7" cols="50" style=" height:166px"  ></textarea>
                   <select id="TrainSystemRuleEditDlg_rule_value1" style="display:none;width:294px">
                       <option value=""><spring:message code='auto_626'/></option>
                       <option value="<spring:message code='auto_676'/>"><spring:message code='auto_676'/></option>
                       <option value="<spring:message code='auto_677'/>"><spring:message code='auto_677'/></option>
                   </select>
               </td>
           </tr>
        

       </table>
</div>


<script type="text/javascript"   > 
var TrainSystemRuleEditDlg_callbackfun = null;
//决策的dialog
var TrainSystemRuleEditDlg_EditDecDlgVue = new Vue({
	el:"#TrainSystemRuleEditDlg",
	data: function() {
		return {}
	}
})
function openwfTrainSystemRuleEditDlgInner(callback, initdata, wfid) {

    TrainSystemRuleEditDlg_callbackfun = callback;
    $("#TrainSystemRuleEditDlg_rule_value").val("");
    
    PostRequest( "/mainFrame/trainWeb/querytrainSystemWffield", function (data) {
        
    	data = eval( data["data"] );
        var count = 0;
        $("#TrainSystemRuleEditDlg_rule_key").html("");
        $.each(data, function (index, group) {

            $("#TrainSystemRuleEditDlg_rule_key").append("<optgroup label=\'" + group["group"] + "\' ></optgroup>");
            count++;

            $.each(group["data"], function (index, value) {
                $("#TrainSystemRuleEditDlg_rule_key").append("<option value=\'" + "@" + value + "\'>" + value + "</option>");
                count++;
            });



        });


        $("#TrainSystemRuleEditDlg_rule_key").attr("size", count);





        $("#TrainSystemRuleEditDlg_rule_result").val(initdata);



        $("#TrainSystemRuleEditDlg").dialog("open");
    }, {   "wfid": wfid });
}

var TrainSystemRuleEditDlg_cursorPosition = {
    get: function (textarea) {
        var rangeData = { text: "", start: 0, end: 0 };

        if (textarea.setSelectionRange) { // W3C	
            textarea.focus();
            rangeData.start = textarea.selectionStart;
            rangeData.end = textarea.selectionEnd;
            rangeData.text = (rangeData.start != rangeData.end) ? textarea.value.substring(rangeData.start, rangeData.end) : "";
        } else if (document.selection) { // IE
            textarea.focus();
            var i,
                oS = document.selection.createRange(),
            // Don't: oR = textarea.createTextRange()
                oR = document.body.createTextRange();
            oR.moveToElementText(textarea);

            rangeData.text = oS.text;
            rangeData.bookmark = oS.getBookmark();

            // object.moveStart(sUnit [, iCount]) 
            // Return Value: Integer that returns the number of units moved.
            for (i = 0; oR.compareEndPoints('StartToStart', oS) < 0 && oS.moveStart("character", -1) !== 0; i++) {
                // Why? You can alert(textarea.value.length)
                if (textarea.value.charAt(i) == '\r') {
                    i++;
                }
            }
            rangeData.start = i;
            rangeData.end = rangeData.text.length + rangeData.start;
        }

        return rangeData;
    },

    set: function (textarea, rangeData) {
        var oR, start, end;
        if (!rangeData) {
            alert("You must get cursor position first.")
        }
        textarea.focus();
        if (textarea.setSelectionRange) { // W3C
            textarea.setSelectionRange(rangeData.start, rangeData.end);
        } else if (textarea.createTextRange) { // IE
            oR = textarea.createTextRange();

            // Fixbug : ues moveToBookmark()
            // In IE, if cursor position at the end of textarea, the set function don't work
            if (textarea.value.length === rangeData.start) {
                //alert('hello')
                oR.collapse(false);
                oR.select();
            } else {
                oR.moveToBookmark(rangeData.bookmark);
                oR.select();
            }
        }
    },

    add: function (textarea, rangeData, text) {
        var oValue, nValue, oR, sR, nStart, nEnd, st;
        this.set(textarea, rangeData);

        if (textarea.setSelectionRange) { // W3C
            oValue = textarea.value;
            nValue = oValue.substring(0, rangeData.start) + text + oValue.substring(rangeData.end);
            nStart = nEnd = rangeData.start + text.length;
            st = textarea.scrollTop;
            textarea.value = nValue;
            // Fixbug:
            // After textarea.values = nValue, scrollTop value to 0
            if (textarea.scrollTop != st) {
                textarea.scrollTop = st;
            }
            textarea.setSelectionRange(nStart, nEnd);
        } else if (textarea.createTextRange) { // IE
            sR = document.selection.createRange();
            sR.text = text;
            sR.setEndPoint('StartToEnd', sR);
            sR.select();
        }
    }
}

function TrainSystemRuleEditDlg_InsertText(obj, charvalue) {


    var pos = TrainSystemRuleEditDlg_cursorPosition.get(obj);
    TrainSystemRuleEditDlg_cursorPosition.add(obj, pos, charvalue);

}
$(function () {

    $("#TrainSystemRuleEditDlg_rule_value1").change(function () {

        var value = getSelectValue("TrainSystemRuleEditDlg_rule_value1");
        //$("#TrainSystemRuleEditDlg_rule_result").val($("#TrainSystemRuleEditDlg_rule_result").val() + value);

        TrainSystemRuleEditDlg_InsertText(document.getElementById("TrainSystemRuleEditDlg_rule_result"), value);
    });

    $("#TrainSystemRuleEditDlg_rule_key").click(function () {
        var value = getSelectValue("TrainSystemRuleEditDlg_rule_key");
        //$("#TrainSystemRuleEditDlg_rule_result").val($("#TrainSystemRuleEditDlg_rule_result").val() + value);

        TrainSystemRuleEditDlg_InsertText(document.getElementById("TrainSystemRuleEditDlg_rule_result"), value);

        if (value.indexOf(getLanguage('auto_1694')) >= 0) {

            $("#TrainSystemRuleEditDlg_rule_value").click(function () {


                OpenQuarterBrowser(function (data) {
                    $("#TrainSystemRuleEditDlg_rule_value").val(data["QuarterName"]);
                });
            });
        }
        else if (value.indexOf(getLanguage('z_0555')) >= 0&&
            value.indexOf(getLanguage('auto_2690')) < 0
            && value==("@" + getLanguage('auto_2691'))
            ) {
            $("#TrainSystemRuleEditDlg_rule_value").click(function () {
                OpenSelecteDep(function (CurDepInfo) {

                    $("#TrainSystemRuleEditDlg_rule_value").val(CurDepInfo['Name']);
                });
            });


        }
        else {

            $("#TrainSystemRuleEditDlg_rule_value").unbind("click");
        }

         
        if (value==("@" + getLanguage('auto_2691')) )
        {
            setSelectIndexByIndex("TrainSystemRuleEditDlg_rule_value1",0);
            $("#TrainSystemRuleEditDlg_rule_value").hide();
            $("#TrainSystemRuleEditDlg_rule_value1").show();
        }
        else
        {
            $("#TrainSystemRuleEditDlg_rule_value").show();
            $("#TrainSystemRuleEditDlg_rule_value1").hide();
        }

    });

    $("#TrainSystemRuleEditDlg_rule_oper").click(function () {
        var value = getSelectValue("TrainSystemRuleEditDlg_rule_oper");
        //$("#TrainSystemRuleEditDlg_rule_result").val($("#TrainSystemRuleEditDlg_rule_result").val() + value);
        TrainSystemRuleEditDlg_InsertText(document.getElementById("TrainSystemRuleEditDlg_rule_result"), value);
    });

    $("#TrainSystemRuleEditDlg_rule_value").blur(function () {

        var value = $("#TrainSystemRuleEditDlg_rule_value").val();
        //$("#TrainSystemRuleEditDlg_rule_result").val($("#TrainSystemRuleEditDlg_rule_result").val() + value);
        TrainSystemRuleEditDlg_InsertText(document.getElementById("TrainSystemRuleEditDlg_rule_result"), value);
        $("#TrainSystemRuleEditDlg_rule_value").val("");

    });

    $("#TrainSystemRuleEditDlg").dialog({closeText: getLanguage('0000_close'),
        autoOpen: false,
        title: getLanguage('auto_2692'),
        width: 730,
        modal: true,
        appendTo: "form",
        buttons:
        	[

                {
                    text: getLanguage('0000_ok'),
                    "class": "btn btn-primary btn-minier",
                    click: function () {
                        
                    	  TrainSystemRuleEditDlg_callbackfun($("#TrainSystemRuleEditDlg_rule_result").val());
                    	  $(this).dialog("close");
                    }
                },
 {
                    text: getLanguage('0000_cancle'),
                    "class": "btn btn-default btn-minier",
                    click: function () {
                        $(this).dialog("close");

                        
                    }
                }



            ]
            
            ,
        close: function () {

        }
    });
});
</script>

