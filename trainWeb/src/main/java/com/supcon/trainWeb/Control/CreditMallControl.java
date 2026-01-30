package com.supcon.trainWeb.Control;

import com.alibaba.fastjson.JSONObject;
import com.supcon.trainWeb.Server.CreditMallServer;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;

@Controller
@RequestMapping("/trainWeb")
@Api(value = "积分商城", tags = "积分商城")
public class CreditMallControl {

    @Autowired
    private CreditMallServer creditMallServer;

    @ApiOperation(value = "添加或编辑积分商品")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "id", value = "积分商品id——编辑时必填", required = false, paramType = "query"),
            @ApiImplicitParam(name = "name", value = "名称", required = true, paramType = "query"),
            @ApiImplicitParam(name = "typeid", value = "积分商品类型", required = true, paramType = "query"),
            @ApiImplicitParam(name = "remark", value = "简介", required = false, paramType = "query"),
            @ApiImplicitParam(name = "creditPointNum", value = "兑换积分", required = true, paramType = "query"),
            @ApiImplicitParam(name = "style", value = "样式", required = false, paramType = "query"),
            @ApiImplicitParam(name = "specification", value = "规格", required = false, paramType = "query"),
            @ApiImplicitParam(name = "stock", value = "库存", required = true, paramType = "query"),
            @ApiImplicitParam(name = "isPublic", value = "是否公开", required = true, paramType = "query"),
            
    })
    @ResponseBody
    @RequestMapping(value = "/creditMall/addOrEditCreditGoods", method = RequestMethod.POST)
    public JSONObject addOrEditCreditGoods(HttpServletRequest request, @RequestParam(value = "fromFile", required = false) MultipartFile[] fromFile) {
        return creditMallServer.addOrEditCreditGoods(request, fromFile);
    }

    @ApiOperation(value = "查询积分商品")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "page", value = "开始页码", required = true, defaultValue = "1", dataType = "Long", paramType = "query"),
            @ApiImplicitParam(name = "rows", value = "每页数据量", required = true, defaultValue = "30", dataType = "Long", paramType = "query"),
            @ApiImplicitParam(name = "sord", value = "排序方法，升序asc,降序desc", defaultValue = "asc", required = true, paramType = "query"),
            @ApiImplicitParam(name = "sidx", value = "排序列(createTime, creditPointNum, orderNum)", defaultValue = "createTime", required = true, paramType = "query"),
            @ApiImplicitParam(name = "name", value = "积分商品名称", required = false, paramType = "query"),
            @ApiImplicitParam(name = "code", value = "商品编码", required = false, paramType = "query"),
            @ApiImplicitParam(name = "typeid", value = "积分商品类型", required = false, paramType = "query"),
            @ApiImplicitParam(name = "state", value = "发布状态", required = false, paramType = "query")
    })
    @ResponseBody
    @RequestMapping(value = "/creditMall/queryCreditGoods", method = RequestMethod.POST)
    public JSONObject queryCreditGoods(HttpServletRequest request) {
        return creditMallServer.queryCreditGoods(request);
    }

    @ApiOperation(value = "查询我的积分商品——学员端")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "page", value = "开始页码", required = true, defaultValue = "1", dataType = "Long", paramType = "query"),
            @ApiImplicitParam(name = "rows", value = "每页数据量", required = true, defaultValue = "30", dataType = "Long", paramType = "query"),
            @ApiImplicitParam(name = "name", value = "积分商品名称", required = false, paramType = "query"),
            @ApiImplicitParam(name = "typeid", value = "积分商品类型", required = false, paramType = "query"),
            @ApiImplicitParam(name = "sord", value = "排序方法，升序asc,降序desc", defaultValue = "asc", required = false, paramType = "query"),
            @ApiImplicitParam(name = "sidx", value = "排序列(createTime, creditPointNum, salesNum)", defaultValue = "createTime", required = false, paramType = "query")
    })
    @ResponseBody
    @RequestMapping(value = "/creditMall/queryMyCreditGoods", method = RequestMethod.POST)
    public JSONObject queryMyCreditGoods(HttpServletRequest request) {
        return creditMallServer.queryMyCreditGoods(request);
    }

    @ApiOperation(value = "查询积分商品详情")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "id", value = "积分商品id", required = true, paramType = "query")
    })
    @ResponseBody
    @RequestMapping(value = "/creditMall/queryCreditGoodsBasicInfo", method = RequestMethod.POST)
    public JSONObject queryCreditGoodsBasicInfo(HttpServletRequest request) {
        return creditMallServer.queryCreditGoodsBasicInfo(request);
    }

    @ApiOperation(value = "删除积分商品")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "ids", value = "积分商品id数组", required = true, paramType = "query")
    })
    @ResponseBody
    @RequestMapping(value = "/creditMall/deleteCreditGoods", method = RequestMethod.POST)
    public JSONObject deleteCreditGoods(HttpServletRequest request) {
        return creditMallServer.deleteCreditGoods(request);
    }

    @ApiOperation(value = "复制积分商品")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "id", value = "积分商品id", required = true, paramType = "query"),
            @ApiImplicitParam(name = "name", value = "积分商品名称", required = true, paramType = "query"),
            @ApiImplicitParam(name = "typeid", value = "积分商品类型", required = true, paramType = "query"),
            @ApiImplicitParam(name = "remark", value = "简介", required = false, paramType = "query"),
            @ApiImplicitParam(name = "creditPointNum", value = "兑换积分", required = true, paramType = "query"),
            @ApiImplicitParam(name = "style", value = "样式", required = false, paramType = "query"),
            @ApiImplicitParam(name = "specification", value = "规格", required = false, paramType = "query"),
            @ApiImplicitParam(name = "stock", value = "库存", required = true, paramType = "query"),
            @ApiImplicitParam(name = "startTime", value = "开始时间", required = false, paramType = "query"),
            @ApiImplicitParam(name = "endTime", value = "结束时间", required = false, paramType = "query"),
            @ApiImplicitParam(name = "isPublic", value = "是否公开", required = true, paramType = "query"),
            @ApiImplicitParam(name = "copyMember", value = "是否复制人员，不复制不填", defaultValue = "checked", required = true, paramType = "query")
    })
    @ResponseBody
    @RequestMapping(value = "/creditMall/copyCreditGoods", method = RequestMethod.POST)
    public JSONObject copyCreditGoods(HttpServletRequest request, @RequestParam(value = "fromFile", required = false) MultipartFile[] fromFile) throws Exception {
        return creditMallServer.copyCreditGoods(request, fromFile);
    }

    @ApiOperation(value = "发布、停止积分商品")
    @ApiImplicitParam(name = "id", value = "积分商品id", required = true, paramType = "query")
    @ResponseBody
    @RequestMapping(value = "/creditMall/publishOrStop", method = RequestMethod.POST)
    public JSONObject publishOrStop(HttpServletRequest request) {
        return creditMallServer.publishOrStop(request);
    }

    @ApiOperation(value = "下单——兑换积分商品")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "id", value = "积分商品id", required = true, paramType = "query"),
            @ApiImplicitParam(name = "number", value = "兑换数量", required = true, paramType = "query"),
            @ApiImplicitParam(name = "goodsSpecific", value = "兑换规格", required = true, paramType = "query"),
            @ApiImplicitParam(name = "goodsStyle", value = "兑换样式", required = true, paramType = "query"),
            @ApiImplicitParam(name = "receiveMethod", value = "收货方式", required = true, paramType = "query"),
            @ApiImplicitParam(name = "remark", value = "订单备注", required = false, paramType = "query")
    })
    @ResponseBody
    @RequestMapping(value = "/creditMall/exchangeGoods", method = RequestMethod.POST)
    public JSONObject exchangeGoods(HttpServletRequest request) {
        return creditMallServer.exchangeGoods(request);
    }

    @ApiOperation(value = "查询(我的)订单")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "querycolumn", value = "查询的列标识", required = true, paramType = "query",
                    defaultValue = "['id', 'orderid', 'goodsCode', 'goodsName', 'createTime', 'employee', 'number', 'unitPrice', 'totalPrice', 'state', 'remark']"),
            @ApiImplicitParam(name = "idcolumn", value = "id列", required = true, paramType = "query"),
            @ApiImplicitParam(name = "page", value = "开始页码", required = true, defaultValue = "1", dataType = "Long", paramType = "query"),
            @ApiImplicitParam(name = "rows", value = "每页数据量", required = true, defaultValue = "30", dataType = "Long", paramType = "query"),
            @ApiImplicitParam(name = "sord", value = "排序方法，升序asc，降序desc", defaultValue = "desc", required = true, paramType = "query"),
            @ApiImplicitParam(name = "sidx", value = "排序列", required = true, paramType = "query"),
            @ApiImplicitParam(name = "orderid", value = "订单号", required = false, paramType = "query"),
            @ApiImplicitParam(name = "goodsCode", value = "积分商品编码", required = false, paramType = "query"),
            @ApiImplicitParam(name = "id", value = "积分商品id", required = false, paramType = "query"),
            @ApiImplicitParam(name = "startTime", value = "订单开始时间", required = false, paramType = "query"),
            @ApiImplicitParam(name = "endTime", value = "订单结束时间", required = false, paramType = "query"),
            @ApiImplicitParam(name = "eIds", value = "下单人员id数组，['id1', 'id2', ...]", required = false, paramType = "query"),
            @ApiImplicitParam(name = "orderState", value = "订单状态，-1：全部，已下单：0，已完成：1，异常状态：2", required = false, paramType = "query"),
            @ApiImplicitParam(name = "requestType", value = "查询我的订单时需要，传'myOrder'", required = false, paramType = "query"),
    })
    @ResponseBody
    @RequestMapping(value = "/creditMall/queryCreditOrder", method = RequestMethod.POST)
    public JSONObject queryCreditOrder(HttpServletRequest request) {
        return creditMallServer.queryCreditOrder(request);
    }

    @ApiOperation(value = "编辑订单")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "id", value = "订单id", required = true, paramType = "query"),
            @ApiImplicitParam(name = "number", value = "商品数量", required = false, paramType = "query"),
            @ApiImplicitParam(name = "state", value = "订单状态", required = false, paramType = "query"),
            @ApiImplicitParam(name = "remark", value = "订单备注", required = false, paramType = "query")
    })
    @ResponseBody
    @RequestMapping(value = "/creditMall/editCreditOrder", method = RequestMethod.POST)
    public JSONObject editCreditOrder(HttpServletRequest request) {
        return creditMallServer.editCreditOrder(request);
    }

    @ApiOperation(value = "删除订单")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "ids", value = "订单id数组", required = true, paramType = "query")
    })
    @ResponseBody
    @RequestMapping(value = "/creditMall/deleteCreditOrder", method = RequestMethod.POST)
    public JSONObject deleteCreditOrder(HttpServletRequest request) {
        return creditMallServer.deleteCreditOrder(request);
    }
    
  
	@ApiOperation(value="积分商城-添加人员")
	@ApiImplicitParams({
	    @ApiImplicitParam(name="id",value="商品id",required=true,paramType="query"),
	    @ApiImplicitParam(name="employee_ids",value="人员id，填写格式[{'id':'id1'},{'id':'id2'},{'id':'id3'},...]",required=true,paramType="query"),
 	})
	@ResponseBody
	@RequestMapping(value="/creditMall/addMallMember", method=RequestMethod.POST)  
	public JSONObject addMallMember(HttpServletRequest request)
	{  
		return 	creditMallServer.addMallMember(request); 
	}
	@ApiOperation(value="积分商城-添加职位")
	@ApiImplicitParams({
	    @ApiImplicitParam(name="id",value="商品id",required=true,paramType="query"),
	    @ApiImplicitParam(name="datas",value="职位id，填写格式[{'id':'id1'},{'id':'id2'},{'id':'id3'},...]",required=true,paramType="query"),
 	})
	@ResponseBody
	@RequestMapping(value="/creditMall/addMallQuartersMember", method=RequestMethod.POST)  
	public JSONObject addMallQuartersMember(HttpServletRequest request)
	{  
		return 	creditMallServer.addMallQuartersMember(request); 
	}
	
	@ApiOperation(value="积分商城-添加部门")
	@ApiImplicitParams({
	    @ApiImplicitParam(name="id",value="商品id",required=true,paramType="query"),
	    @ApiImplicitParam(name="department_ids",value="部门id，填写格式[{'id':'id1'},{'id':'id2'},{'id':'id3'},...]",required=true,paramType="query"),
 	})
	@ResponseBody
	@RequestMapping(value="/creditMall/addMallDepartmentMember", method=RequestMethod.POST)  
	public JSONObject addMallDepartmentMember(HttpServletRequest request)
	{  
		return 	creditMallServer.addMallDepartmentMember(request); 
	}
	
	@ApiOperation(value="积分商城-查询成员")
	@ApiImplicitParams({
		@ApiImplicitParam(name="id",value="商品id",required=true,paramType="query"),
	    @ApiImplicitParam(name="page",value="开始页码",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="rows",value="每页的数据量",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="querycolumn",value="查询的列标识", defaultValue="['id','name','type','addtime','operation']",
	    required=true,paramType="query"),
	    @ApiImplicitParam(name="idcolumn",value="id列，请填写id",required=true,paramType="query"),
 	    @ApiImplicitParam(name="sord",value="排序方法，升序asc,降序desc",defaultValue="asc",required=true,paramType="query"),
	    @ApiImplicitParam(name="sidx",value="排序列",defaultValue="addtime",required=true,paramType="query"),
            @ApiImplicitParam(name = "name", value = "成员名称", required = false, paramType = "query"),
	})
	@ResponseBody
	@RequestMapping(value="/creditMall/selectMallMember", method=RequestMethod.POST)  
	public JSONObject selectMallMember(HttpServletRequest request)
	{  
		return 	creditMallServer.selectMallMember(request); 
	}
	
	@ApiOperation(value="积分商城-删除成员")
	@ApiImplicitParams({
		@ApiImplicitParam(name="id",value="成员id,填写格式:['id1','id2','id3',...]",required=true,paramType="query"),
 	})
	@ResponseBody
	@RequestMapping(value="/creditMall/deleteMallMember", method=RequestMethod.POST)  
	public JSONObject deleteMallMember(HttpServletRequest request)
	{  
		return 	creditMallServer.deleteMallMember(request); 
	}
}
