<%@ page language="java" contentType="text/html; charset=utf-8"
    pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
 
<div id="selectMulTypeDlg" style="display:none">

    <div id="select_MulTypeView">

    </div>

</div>

<script type="text/javascript" language="javascript">

    var MulType_hasloadtree = false;

    var SelectedNodeCfg;

    function GetSelectedMulDep() {
        var SelectedNode = $("#select_MulTypeView").jstree("get_selected");

        if (SelectedNode.length == 0) {
            return null;
        }

        var text =  $("#select_MulTypeView").jstree("get_text", SelectedNode) ;

       var t= text.split(":");

        return { "ID": SelectedNode.data("id"), "Name":t[1], "Code":t[0]};
    }

    function convertData(source) {
        // 检查输入是否为空
        if (!source || source.length === 0) {
            return [];
        }

        // 结果数组
        const result = [];

        // 遍历每个节点
        function traverse(node) {
            const { id, name, children, objectId } = node;

            const newNode = {
                metadata: { id: id },
                data: { title: name }, // jstree 使用 title 属性来显示名称
                children: [],
                attr: { code: objectId, id: id } // 根据你的需要调整 attr
            };

            // 递归处理子节点
            if (children && Object.keys(children).length > 0) {
                for (const child in children) {
                    newNode.children.push(traverse(children[child]));
                }
            }

            return newNode;
        }

        // 处理输入的每个根节点
        source.forEach(item => {
            result.push(traverse(item));
        });

        return result;
    }

   

    var selectMulTypeCallBack = null;
	var OpenSelecteMulTypeInner_param = null;

    function OpenSelecteMulTypeInner(callBack,params) {

        selectMulTypeCallBack = callBack;
        var outputData = [];

		if(typeof(params) != 'undefined'){
			OpenSelecteMulTypeInner_param = params;
		}else{
			OpenSelecteMulTypeInner_param = null;
		}
        PostRequest("trainWeb/getOperDataTree", function(res){
            
            if(res.result == 'Failed' && res.param){
                OpenMsgDlg(res.param)
                return
            }else{
                console.log('getOperDataTree',res);
                let data = JSON.parse(JSON.parse(res.param).msg)
                console.log('getOperDataTree data',data);
                outputData = convertData([data])

                $("#select_MulTypeView").jstree({
                    "json_data" : {
                        "data" :outputData,
                    },
                    "checkbox" : {
                        "two_state" : true
                    },
                    "contextmenu" : {
                        select_node : true,
                        items : {

                            "create" : null,
                            "rename" : null,
                            "remove" : null,
                            "ccp" : null,
                            "all" : {
                                "label" : ""+getLanguage("auto_810")+"",
                                "action" : function(obj) {
                                    $("#select_MulTypeView").jstree( "check_all");
                                }
                            },

                            "notall" : {
                                "label" : ""+getLanguage("auto_1609")+"",
                                "action" : function(obj) {
                                    $("#select_MulTypeView").jstree("uncheck_all");
                                }
                            },
                            "reverse" : {
                                "separator_before" : false,
                                "separator_after" : true,
                                "label" : ""+getLanguage("auto_1610")+"",
                                "action" : function(obj) {

                                    var checkednodes = $( "#select_MulTypeView").jstree("get_checked");
                                    var uncheckednodes = $( "#select_MulTypeView").jstree("get_unchecked");

                                    $.each(checkednodes, function(i, n) {
                                        $("#select_MulTypeView").jstree("uncheck_node", $(n));
                                    });
                                    $.each(uncheckednodes, function(i, n) {
                                        $("#select_MulTypeView").jstree("check_node", n);
                                    });

                                }

                            },
                            "allchild" : {

                                "label" : ""+getLanguage("auto_1611")+"",
                                "action" : function(obj) {
                                    $("#select_MulTypeView").jstree("check_node", obj);
                                    
                                    var nodes = obj.find("li");

                                    $.each(nodes, function(index, value) {
                                        $("#select_MulTypeView").jstree( "check_node", value);
                                    });

                                }

                            },
                            "notallchild" : {

                                "label" : ""+getLanguage("auto_1612")+"",
                                "action" : function(obj) {
                                    $("#select_MulTypeView").jstree( "uncheck_node", obj);
                                    
                                    var nodes = obj.find("li");

                                    $.each(nodes, function(index, value) {
                                        $("#select_MulTypeView").jstree( "uncheck_node", value);
                                    });

                                }

                            }

                        }
                    },
                    "themes" : {
                        "theme" : "apple"
                    },
                    "plugins" : [ "themes", "json_data", "ui", "checkbox", "contextmenu" ]
                }).bind("load_node.jstree", function(e, data) {

                    data.inst.open_all(-1);
                    
                    if(OpenSelecteMulTypeInner_param != null){
                        
                        var temp = OpenSelecteMulTypeInner_param.split(",");
                        $.each(temp, function(i,v){
                            
                            $("#select_MulTypeView").jstree( "check_node",  $("#select_MulTypeView").find("#"+v) );
                        })
                    }
                });
                
            }
        });
        
		if (!MulType_hasloadtree) {

            MulType_hasloadtree = true;		

			$("#selectMulTypeDlg").dialog({

				autoOpen : false,
				width : getClientWidth() * 0.5,
				title : ""+getLanguage("4000_02")+"",
				height : getClientHeight() *0.7,
				modal : true,
				appendTo : "form",
				draggable : true,
				resizeable : true,
				buttons :[{
					text : "<spring:message code='0000_ok'/>",
					"class" : "btn btn-primary btn-minier",
					click : function() {
						selectMulTypeDataOK();
					}
				}, {
					text : "<spring:message code='0000_cancle'/>",
					"class" : "btn btn-default btn-minier",
					click : function() {
						$(this).dialog("close");
					}
				}],
				close : function() {
					$(this).dialog("close");
				}
			});
		} else {
			$("#select_MulTypeView").jstree("refresh");
		}
		$("#selectMulTypeDlg").dialog("open");
		return false;
	}

	function selectMulTypeDataOK() {

		var SelectedNode = null;

		SelectedNode = $("#select_MulTypeView").jstree("get_checked"); //使用get_checked方法

		var selectcfg = [];

		$.each(SelectedNode, function(index, value) {
			var temp = {}
			temp["id"] = $(value).attr("id");
			temp["code"] = $(value).attr("code");
			var vleue=$("#select_MulTypeView").jstree("get_text",value);
			temp["value"] = vleue.substr(vleue.indexOf(":")+1);
			selectcfg.push(temp);
		});
		console.log('分类',selectcfg);
		selectMulTypeCallBack(selectcfg);

		$("#selectMulTypeDlg").dialog("close");

	}
</script>
