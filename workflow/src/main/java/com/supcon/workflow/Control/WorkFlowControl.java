package com.supcon.workflow.Control;

import com.alibaba.fastjson.JSONObject;
import com.supcon.commonResource.annotation.OperationLog;
import com.supcon.workflow.Server.WorkflowServer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
 

@Controller
public class WorkFlowControl {
	
	@RequestMapping(value="/workflow/selectMyApply", method=RequestMethod.POST)  
	public  @ResponseBody JSONObject selectMyApply(HttpServletRequest request,HttpServletResponse response)
	{  
		return 	workflowServer.selectMyApply(request); 
	}
	@RequestMapping(value="/workflow/tablehislog", method=RequestMethod.POST)  
	public  @ResponseBody JSONObject tablehislog(HttpServletRequest request,HttpServletResponse response)
	{  
		return 	workflowServer.tablehislog(request); 
	}
 
	@RequestMapping(value="/workflow/querytablelist", method=RequestMethod.POST)  
	public  @ResponseBody JSONObject querytablelist(HttpServletRequest request,HttpServletResponse response)  
	{  
		 
			return 	workflowServer.querytablelist(request);
	 
	}
	@RequestMapping(value="/workflow/queryeditfield", method=RequestMethod.POST)  
	public  @ResponseBody JSONObject queryeditfield(HttpServletRequest request,HttpServletResponse response) throws Exception  
	{  
		 
			return 	workflowServer.queryeditfield(request);
	 
	}
  
	@RequestMapping(value="/workflow/queryeditfieldbytableStep", method=RequestMethod.POST)  
	public  @ResponseBody JSONObject queryeditfieldbytableStep(HttpServletRequest request,HttpServletResponse response)  
	{  
		 
			return 	workflowServer.queryeditfieldbytableStep(request);
	 
	}
	
	@RequestMapping(value="/workflow/getnextdealemployeedetail", method=RequestMethod.POST)  
	public  @ResponseBody JSONObject getnextdealemployeedetail(HttpServletRequest request,HttpServletResponse response)  
	{  
		 
			return 	workflowServer.getnextdealemployeedetail(request);
	 
	}
	@RequestMapping(value="/workflow/queryoperlist", method=RequestMethod.POST)  
	public  @ResponseBody JSONObject queryoperlist(HttpServletRequest request,HttpServletResponse response)
	{  
		return 	workflowServer.queryoperlist(request); 
	}
	
	@RequestMapping(value="/workflow/querydetail", method=RequestMethod.POST)  
	public  @ResponseBody JSONObject querydetail(HttpServletRequest request,HttpServletResponse response)
	{  
		return 	workflowServer.querydetail(request); 
	}
	
	@OperationLog(opModule = "x_0818",operType = "x_0819",operDesc = "")
	@RequestMapping(value="/workflow/subtable", method=RequestMethod.POST)  
	public  @ResponseBody JSONObject subtable(HttpServletRequest request,HttpServletResponse response)
	{  
		return 	workflowServer.subtable(request); 
	}
	
	@RequestMapping(value="/workflow/delworkflow", method=RequestMethod.POST)  
	public  @ResponseBody JSONObject delworkflow(HttpServletRequest request,HttpServletResponse response)
	{  
		return 	workflowServer.delworkflow(request); 
	}
	@RequestMapping(value="/workflow/addWorkFlow", method=RequestMethod.POST)  
	public  @ResponseBody JSONObject addWorkFlow(HttpServletRequest request,HttpServletResponse response)
	{  
		return 	workflowServer.addWorkFlow(request); 
	}
	@RequestMapping(value="/workflow/querycheckfield", method=RequestMethod.POST)  
	public  @ResponseBody JSONObject querycheckfield(HttpServletRequest request,HttpServletResponse response)
	{  
		return 	workflowServer.querycheckfield(request); 
	}
	
	@Autowired
	private WorkflowServer workflowServer;
	
	@RequestMapping(value="/workflow/queryWFTypeTree", method=RequestMethod.POST)  
	public  @ResponseBody JSONObject queryWFTypeTree(HttpServletRequest request,HttpServletResponse response)
	{  
		return 	workflowServer.queryWFTypeTree(request); 
	}
	
	@RequestMapping(value="/workflow/querywf", method=RequestMethod.POST)  
	public  @ResponseBody JSONObject querywf(HttpServletRequest request,HttpServletResponse response)
	{  
		return 	workflowServer.querywf(request); 
	}
	@RequestMapping(value="/workflow/queryWfInfo", method=RequestMethod.POST)  
	public  @ResponseBody JSONObject queryWfInfo(HttpServletRequest request,HttpServletResponse response)
	{  
		return 	workflowServer.queryWfInfo(request); 
	}
	
	
	@RequestMapping(value="/workflow/saveWF", method=RequestMethod.POST)  
	public  @ResponseBody JSONObject saveWF(HttpServletRequest request,HttpServletResponse response)
	{  
		return 	workflowServer.saveWF(request); 
	}
	@RequestMapping(value="/workflow/querytablefieldfornextemployee", method=RequestMethod.POST)  

	public  @ResponseBody JSONObject querytablefieldfornextemployee(HttpServletRequest request,HttpServletResponse response)
	{  
		return 	workflowServer.querytablefieldfornextemployee(request); 
	}
	
	@RequestMapping(value="/workflow/queryWfByType", method=RequestMethod.POST)  
	public  @ResponseBody JSONObject queryWfByType(HttpServletRequest request,HttpServletResponse response)
	{  
		return 	workflowServer.queryWfByType(request); 
	}
	
}
