package com.supcon.trainWeb.Control;


import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.supcon.commonResource.annotation.OperationLog;
import com.supcon.trainWeb.Server.InductionServer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;

@RestController
public class InductionControl {
	
	@Autowired
	InductionServer inductionServer;
	
	@RequestMapping(value="/Induction/updateInduction", method=RequestMethod.POST)  
	public void addInduction(HttpServletRequest request )
	{  
		inductionServer.updateInduction(request); 
	}
	@RequestMapping(value="/Induction/delInduction", method=RequestMethod.POST)  
	public Boolean delInduction(HttpServletRequest request )
	{  
		return inductionServer.delInduction(request); 
	}
	@RequestMapping(value="/Induction/inductions", method=RequestMethod.POST)  
	public JSONObject selInductions(HttpServletRequest request )
	{  
		return	inductionServer.selInductions(request); 
	}
	@RequestMapping(value="/Induction/addInductionContent", method=RequestMethod.POST)  
	public JSONObject addInductionContent(HttpServletRequest request ) throws Exception
	{  
		return	inductionServer.addInductionContent(request); 
	}
	@RequestMapping(value="/Induction/publicInduction", method=RequestMethod.POST)  
	public Boolean publicInduction(HttpServletRequest request )
	{  
		return inductionServer.publicInduction(request); 
	}
	@RequestMapping(value="/Induction/inductionCredits", method=RequestMethod.POST)  
	public JSONObject selinductionCredits(HttpServletRequest request )
	{  
		return	inductionServer.selInductionCredits(request); 
	}
	//Todo 培训体系#################################################################
	@RequestMapping(value="/Induction/updateInductionSystem", method=RequestMethod.POST)  
	public JSONObject addInductionSystem(HttpServletRequest request ) throws Exception
	{  
		return inductionServer.updateInductionSystem(request); 
	}
	@OperationLog(opModule = "trainsystemtask",operType = "x_0797",operDesc = "")
	@RequestMapping(value="/Induction/delInductionSystem", method=RequestMethod.POST)  
	public Boolean delInductionSystem(HttpServletRequest request )
	{  
		return inductionServer.delInductionSystem(request); 
	}
	@RequestMapping(value="/Induction/inductionSystems", method=RequestMethod.POST)  
	public JSONObject selInductionSystems(HttpServletRequest request )
	{  
		return	inductionServer.selInductionSystems(request); 
	}
	@RequestMapping(value="/Induction/addInductionSystemContent", method=RequestMethod.POST)  
	public JSONObject addInductionSystemContent(HttpServletRequest request ) throws Exception
	{  
		return	inductionServer.addInductionSystemContent(request); 
	}
	@RequestMapping(value="/Induction/selTrainSystemContent", method=RequestMethod.POST)  
	public JSONArray selTrainSystemContent(HttpServletRequest request ) throws Exception
	{  
		return	inductionServer.selTrainSystemContent(request.getParameter("id")); 
	}
	@RequestMapping(value="/Induction/publicTrainSystem", method=RequestMethod.POST)  
	public boolean publicTrainSystem(HttpServletRequest request )
	{  
		return	inductionServer.publicTrainSystem(request.getParameter("id")); 
	}
	@OperationLog(opModule = "trainsystemtask",operType = "x_0798",operDesc = "")
	@RequestMapping(value="/Induction/publicInductionSystem", method=RequestMethod.POST)  
	public JSONObject publicInductionSystem(HttpServletRequest request )
	{  
		return	inductionServer.publicInductionSystem(request.getParameter("id")); 
	}
	@OperationLog(opModule = "trainsystemtask",operType = "x_0799",operDesc = "")
	@RequestMapping(value="/Induction/executeTrainSystem", method=RequestMethod.POST)  
	public boolean executeTrainSystem(HttpServletRequest request)
	{  
		return	inductionServer.executeTrainSystem(request.getParameter("id")); 
	}
	@RequestMapping(value="/Induction/selInductionSystemItemInfo", method=RequestMethod.POST)  
	public JSONObject selInductionSystemItemInfo(HttpServletRequest request )
	{  
		return	inductionServer.selInductionSystemItemInfo(request.getParameter("id")); 
	}
	@RequestMapping(value="/Induction/selInductTreeNodes", method=RequestMethod.POST)  
	public JSONObject selInductTreeNodes(HttpServletRequest request )
	{  
		return	inductionServer.selInductTreeNodes();
	}
	@RequestMapping(value="/Induction/selStateMachines", method=RequestMethod.POST)  
	public JSONObject selStateMachines(HttpServletRequest request )
	{  
		return	inductionServer.selStateMachines(request);
	}
	@RequestMapping(value="/Induction/selInductionSystemCredits", method=RequestMethod.POST)  
	public JSONObject selInductionSystemCredits(HttpServletRequest request )
	{  
		return	inductionServer.selInductionSystemCredits(request);
	}
	@RequestMapping(value="/Induction/selContentPublicInfo", method=RequestMethod.POST)  
	public JSONObject selContentPublicInfo(HttpServletRequest request )
	{  
		return	inductionServer.selContentPublicInfo(request);
	}
	@RequestMapping(value="/Induction/forceOverEmpTrainSystem", method=RequestMethod.POST)  
	public JSONObject forceOverEmpTrainSystem(HttpServletRequest request )
	{  
		return	inductionServer.forceOverEmpTrainSystem(request);
	}
	@RequestMapping(value="/Induction/activeInductTrainSystem", method=RequestMethod.POST)  
	public boolean activeInductTrainSystem(HttpServletRequest request )
	{  
		return	inductionServer.activeInductTrainSystem(request.getParameter("id")); 
	}
	@RequestMapping(value="/Induction/autoConfiguration", method=RequestMethod.POST)  
	public JSONObject autoConfiguration(HttpServletRequest request )
	{  
		return	inductionServer.autoConfiguration(request); 
	}
	
}
