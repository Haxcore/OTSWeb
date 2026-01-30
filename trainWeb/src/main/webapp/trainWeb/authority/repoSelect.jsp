<%@ page language="java" contentType="text/html; charset=utf-8"
    pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
 
<div id="selecteRepoDlg" title="<spring:message code='z_0628'/>" style="display:none">
    <div id="select_RepoTreeView">
    </div>
</div>
<script type="text/javascript" language="javascript">

    var repoview_hasloadtree = false;
    var SelectedNodeCfg;
    var selectRepoCallBack = null;

    function OpenSelecteRepoInner(callBack) {
    	
        selectRepoCallBack = callBack;
        if (!repoview_hasloadtree) {
            repoview_hasloadtree = true;
            var rootId = "800";
            $("#select_RepoTreeView").jstree({
                  "json_data":
              {
                  "ajax": { 
                      "type": "post",
                      "url":  "/mainFrame/trainWeb/queryTypeTree",
                      "dataType": "json",
                      "data": { "filter": "all", "needcode": true,"rootid": rootId,"token":sGet("token")}
                  }
              },
              "check_callback":true,
              "checkbox" : {"two_state" : false},
              "themes":{"theme": "apple"},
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

								$("#select_RepoTreeView").jstree(
										"check_all");

							}
						},

						"notall" : {

							"label" : ""+getLanguage("auto_1609")+"",
							"action" : function(obj) {

								$("#select_RepoTreeView").jstree(
										"uncheck_all");

							}

						},
						"reverse" : {
							"separator_before" : false,
							"separator_after" : true,
							"label" : ""+getLanguage("auto_1610")+"",
							"action" : function(obj) {

								var checkednodes = $(
										"#select_RepoTreeView")
										.jstree("get_checked");
								var uncheckednodes = $(
										"#select_RepoTreeView")
										.jstree("get_unchecked");

								$.each(checkednodes, function(i, n) {

									$("#select_RepoTreeView").jstree(
											"uncheck_node", $(n));

								});
								$.each(uncheckednodes, function(i, n) {

									$("#select_RepoTreeView").jstree(
											"check_node", n);

								});

							}

						},
						"allchild" : {

							"label" : ""+getLanguage("auto_1611")+"",
							"action" : function(obj) {
								var nodes = obj.find("li");
								$("#select_RepoTreeView").jstree(
										"check_node", obj);
								$.each(nodes, function(index, value) {

									$("#select_RepoTreeView").jstree(
											"check_node", value);
								});

							}

						},
						"notallchild" : {

							"label" : ""+getLanguage("auto_1612")+"",
							"action" : function(obj) {
								var nodes = obj.find("li");
								$("#select_RepoTreeView").jstree(
										"uncheck_node", obj);
								$.each(nodes, function(index, value) {

									$("#select_RepoTreeView").jstree(
											"uncheck_node", value);
								});

							}

						}

					}
				},
              "plugins" : [ "themes", "json_data", "ui", "checkbox","contextmenu" ]
              }).bind("load_node.jstree", function (e, data) { 

            	  data.inst.open_all(-1); 
            	  })
              .bind("dblclick.jstree", function (event) { 
            	  selectRepoartmentOK(); 
            	  })
            .bind("click.jstree", function (event) { 
          	 
          	  })
            .bind("select_node.jstree", function (event) { 

            	  });
            $("#selecteRepoDlg").dialog({
                autoOpen: false,
                width: getClientWidth()-500,
                title: "",
                height: getClientHeight()-180,
                modal: true,
                appendTo: "form",
                draggable: true,
                resizeable: true,
                loadonce:true,
                buttons: [
       	                {
       	                    text:"<spring:message code='0000_ok'/>",
       	                    "class": "btn btn-primary btn-minier",
       	                    click: function () {
       	                    	  selectRepoartmentOK();    
       	                  	}
       	                },
              	 		{
         	                    text:"<spring:message code='0000_cancle'/>",
         	                    "class": "btn btn-default btn-minier",
         	                    click: function () {
         	                    	
         	                        $(this).dialog("close");
         	                    }
              	         }
           	    ],
                close: function () {
                	 $(this).dialog("close");
                }
            });
        }else{
        	 $("#select_RepoTreeView").jstree("refresh");
        }
        $("#selecteRepoDlg").dialog("open");
        return false;
    }
    function selectRepoartmentOK() {

        var SelectedNode = null;

		SelectedNode = $("#select_RepoTreeView").jstree("get_checked"); //使用get_checked方法
		
		var selectcfg = [];

		$.each(SelectedNode, function(index, value) {

			v = $("#select_RepoTreeView").jstree("get_checked",$(value),true ); //使用get_checked方法

			if(v.length> 0){
				$.each(v, function(ii,vv){
					var temp = {}
					temp["id"] = $(vv).attr("id");
					temp["code"] = $(vv).attr("code");
					temp["name"] = $("#select_RepoTreeView").jstree("get_text",vv)
					temp["isLeaf"] = $(vv).attr("class").indexOf('leaf') > 0 ? true :false
					if(temp.isLeaf){
						selectcfg.push(temp);
					}
					
				});
			}else{
				var temp = {}
				temp["id"] = $(value).attr("id");
				temp["code"] = $(value).attr("code");
				temp["name"] = $("#select_RepoTreeView").jstree("get_text",value)
				temp["isLeaf"] = $(value).attr("class").indexOf('leaf') > 0 ? true :false
				if(temp.isLeaf){
					selectcfg.push(temp);
				}
			}
		});

		selectRepoCallBack(selectcfg);

        $("#selecteRepoDlg").dialog("close");
    }
</script>
