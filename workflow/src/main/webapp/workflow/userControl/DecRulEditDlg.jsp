<%@ page language="java" contentType="text/html; charset=utf-8"
    pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<div id="RuleEditDlg"   style="display:none">
       <table class="edittable">
       		<div style="width: 96%">
       			<input-wrap :label='auto_2687'>
					<template  v-slot:input-info >                       
	                    <textarea id="rule_result" rows="2" cols="70"></textarea>
					</template>
				</input-wrap>
     		</div>
           <tr>
                <th style="text-align:center">{{auto_2688}}:</th>
                <th style="text-align:center">{{operation_4000_07}}:</th> 
                <th style="text-align:center">{{auto_2689}}:<span class="re"></span>
                </th>
           </tr>
           <tr>
               <td>
                   <select id="rule_key" style="width:180px;height:166px"></select>
               </td>  
               <td>
                   <select id="rule_oper" size="7" style="width:110px;height:166px ">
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
                       <option value="#like">#like</option>
                   </select>
               </td>
               <td>
                   <textarea id="rule_value" name="rule_value" rows="7" cols="50" style=" height:166px"  ></textarea>
                   <select id="rule_value1" style="display:none;width:294px">
                       <option value="">{{auto_626}}</option>
                       <option :value='auto_676'> {{auto_676}}</option>
                       <option :value='auto_677'> {{auto_677}}</option>
                   </select>
               </td>
           </tr>
       </table>
</div>

<script type="text/javascript"> 
var callbackfun = null;
// 决策的dialog
var EditDecDlgVue = new Vue({
	el:"#RuleEditDlg",
	data: function() {
		return {
            auto_2687: getLanguage("auto_2687") + ":",
            auto_2688: getLanguage("auto_2688"),
            operation_4000_07: getLanguage("4000_07"),
            auto_2689: getLanguage("auto_2689"),
            auto_626: getLanguage("auto_626"),
            auto_676: getLanguage("auto_676"),
            auto_677: getLanguage("auto_677"),
            historyValue:[],//保存历史多语言，点确定时候使用，转回多语言
        }
	}
})
function openwfRuleEditDlgInner(callback, initdata, wfid, history) {

    callbackfun = callback;
    $("#rule_value").val("");
    
    PostRequest( "/mainFrame/workflow/querycheckfield", function (data) {
        
    	data = eval( data["data"] );
        var count = 0;
        $("#rule_key").html("");
        $.each(data, function (index, group) {
            $("#rule_key").append("<optgroup label=\'" + group["group"] + "\' ></optgroup>");
            count++;
            $.each(group["data"], function (index, value) {
                $("#rule_key").append("<option value=\'" + "@" + value + "\'>" + getLanguage(value) + "</option>");
                count++;
            });
        });

        EditDecDlgVue.$data.historyValue = [].concat(history)

        $("#rule_key").attr("size", count);
        if (initdata == 'x_0735') {
            initdata = getLanguage(initdata);
        }
        $("#rule_result").val(initdata);
        $("#RuleEditDlg").dialog("open");
    }, {   "wfid": wfid });
}

var cursorPosition = {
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

function InsertText(obj, charvalue) {
    var pos = cursorPosition.get(obj);
    cursorPosition.add(obj, pos, charvalue);
}
$(function () {

    $("#rule_value1").change(function () {

        var value = getSelectValue("rule_value1");
        //$("#rule_result").val($("#rule_result").val() + value);

        InsertText(document.getElementById("rule_result"), value);
    });

    $("#rule_key").click(function () {
        var value = getSelectValue("rule_key");
        //$("#rule_result").val($("#rule_result").val() + value);

        InsertText(document.getElementById("rule_result"), '@'+localStorage.getItem(value.substring(1)));
        EditDecDlgVue.$data.historyValue =  EditDecDlgVue.$data.historyValue.concat([value.substring(1, 7)]);
          return;
        if (value.indexOf(""+getLanguage("3000_38")+"") >= 0) {
            $("#rule_value").click(function () {
                OpenQuarterBrowser(function (data) {
                    $("#rule_value").val(data["QuarterName"]);
                });
            });
        }
        else if (value.indexOf(""+getLanguage("2001_10")+"") >= 0&&
            value.indexOf(""+getLanguage("auto_2690")+"") < 0
            && value==("@"+getLanguage("auto_2691")+"")
            ) {
            $("#rule_value").click(function () {
                OpenSelecteDep(function (CurDepInfo) {
                    $("#rule_value").val(CurDepInfo['Name']);
                });
            });
        }
        else {
            $("#rule_value").unbind("click");
        }         
        if (value==("@"+getLanguage("auto_2691")+"") )
        {
            setSelectIndexByIndex("rule_value1",0);
            $("#rule_value").hide();
            $("#rule_value1").show();
        }
        else
        {
            $("#rule_value").show();
            $("#rule_value1").hide();
        }
    });

    $("#rule_oper").click(function () {
        var value = getSelectValue("rule_oper");
        //$("#rule_result").val($("#rule_result").val() + value);
        InsertText(document.getElementById("rule_result"), value);
    });

    $("#rule_value").blur(function () {
        var value = $("#rule_value").val();
        //$("#rule_result").val($("#rule_result").val() + value);
        InsertText(document.getElementById("rule_result"), value);
        $("#rule_value").val("");

    });

    $("#RuleEditDlg").dialog({closeText:""+getLanguage("0000_close")+"",
        autoOpen: false,
        title: ""+getLanguage("auto_2692")+"",
        width: 730,
        modal: true,
        appendTo: "form",
        buttons:
        	[
                {
                    text: ""+getLanguage("0000_ok")+"",
                    "class": "btn btn-primary btn-minier",
                    click: function () {
                    	  callbackfun($("#rule_result").val(), EditDecDlgVue.$data.historyValue);
                    	  $(this).dialog("close");
                    }
                },
                {
                    text: ""+getLanguage("0000_cancle")+"",
                    "class": "btn btn-default btn-minier",
                    click: function () {
                        $(this).dialog("close");    
                    }
                }
            ],
        close: function () {

        }
    });
});
</script>

