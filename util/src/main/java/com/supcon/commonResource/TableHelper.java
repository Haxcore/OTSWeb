package com.supcon.commonResource;

 

import java.util.List;

import javax.servlet.http.HttpServletRequest;
import javax.validation.constraints.Max;

import org.apache.commons.lang3.StringUtils;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;

public class TableHelper {
	
	 public static String buildOrfilter(String strFilterEmployee, String strFilterDep )
	    {
		 String strTemp = strFilterEmployee;
		 
		 
		 
		  if(!strFilterDep.isEmpty())
		  {
			   
			  if(strTemp.isEmpty())
			  {
				  return strFilterDep;
				   
			  }
			  else
			  {
				  return ("(" + strTemp + " or " + strFilterDep + ")  ");
			  }
		  }
		   
			  return (strTemp);
		   
	    }
	 
	 public static String buildOrfilter(List<String> oList )
	    {
		 if(oList.size() == 0)
		 {
			 return "";
		 }
		    String strfilter = "";

	        for (String iter : oList)
	        {
	        	if(iter == null)
	        	{
	        		continue;
	        	}
	            if (iter.isEmpty())
	            {
	                continue;
	            }
	            
	            if(strfilter.isEmpty())
	            {
	            	strfilter =  iter;
	                
	            }
	            else
	            {
	                strfilter += " or " + iter;
	            }
	        }

	        return  strfilter.isEmpty() ? "" : "(" + strfilter + " ) ";
		   
	    }
	 
	 public static String buildfilter(List<String> oList, boolean bstartwhere)
	    {
		 String strfilter = "";

	        for (String iter : oList)
	        {
	        	if (iter.isEmpty())
	            {
	                continue;
	            }
	            if(strfilter.isEmpty() )
	            {
	                if(bstartwhere)
	                {
	                    strfilter = " where " + iter;
	                }
	                else
	                {
	                    strfilter = " and " + iter;
	                }
	            }
	            else
	            {
	                strfilter += " and " + iter;
	            }
	        }

	        return strfilter + " ";
	    }
	 
	 
	public static JSONObject   createJsonFromTable(HttpServletRequest Request, DataTable oTable, int oTotalCount ) 
	{
		return	createJsonFromTable(  Request,   oTable,   oTotalCount,   "") ;
	}
	public static JSONObject   createJsonFromTable(HttpServletRequest Request, DataTable oTable, int oTotalCount, String strUserData ) {
		
	    
        JSONArray dyColumnName = (JSONArray) JSONArray.parse(Request.getParameter("querycolumn").toString());  
        String id = Request.getParameter("idcolumn");
        
        
        JSONObject dyRet = new JSONObject();
        
        dyRet.put("records",  oTotalCount );
        dyRet.put("page", Request.getParameter("page"));
        
        if(Request.getParameter("rows") != null && !Request.getParameter("rows").toString().isEmpty()){
        	dyRet.put("total", Math.ceil( oTotalCount*1.0 /  Integer.parseInt   (Request.getParameter("rows").toString())));
        }
        JSONArray dyRows = new JSONArray();
        dyRet.put("rows", dyRows);
        
        
        for(int i=0; i< oTable.getRows().size();++i ) {
        	DataRow oRow = oTable.getRows().get(i);
        	
        	
        	JSONObject dyItem = new JSONObject();
        	dyItem.put("id",  oRow.getValue(id).toString()  );
        	
        	
        	JSONArray dycell = new JSONArray();
        	dyItem.put("cell", dycell);
        	
        	
        	for(int j=0; j<dyColumnName.size(); ++j)
        	{
        		dycell.add(oRow.getValue(dyColumnName.getString(j).toString()));
        	}
        	
        	dyRows.add(dyItem);
        	
        }
        
		return dyRet;
	}
	
	public static  int parseRows(HttpServletRequest request)
	{
		int nRowsCount = Integer.MAX_VALUE;
		try
		{
			if(request.getParameter("rows") != null)
			{
				nRowsCount = Integer.parseInt(request.getParameter("rows"));
			}

			if(request.getParameter("start") != null && request.getParameter("end") != null)
			{
				nRowsCount =  nRowsCount * (
						(Integer.parseInt(request.getParameter("end")) - Integer.parseInt(request.getParameter("start")) +1)  
						);
			} else if (request.getParameter("page") != null && request.getParameter("end") != null) {
				nRowsCount =  nRowsCount * (
						(Integer.parseInt(request.getParameter("end")) - Integer.parseInt(request.getParameter("page")) +1)
				);
			}
		}
		catch(Exception ep)
		{

		}

		return nRowsCount;
	}
	public static  int parseStartIndex(HttpServletRequest request )
	{
		int nStartIndex = 0;
		if(StringUtils.isNotBlank(request.getParameter("rows"))) {
			if(request.getParameter("page") != null && !request.getParameter("page").isEmpty()
					&& !request.getParameter("page").equals("undefined")
					)
			{
				nStartIndex =   ((Integer.parseInt(request.getParameter("page"))) - 1)*Integer.parseInt(request.getParameter("rows"));
			}
			else if(request.getParameter("start") != null && !request.getParameter("start").isEmpty()  && !request.getParameter("start").equals("undefined"))
			{
				nStartIndex = ((Integer.parseInt(request.getParameter("start"))) - 1) * Integer.parseInt(request.getParameter("rows"));

			}
		}
		return nStartIndex;
	}
	
	public static DataTable CreateTable(HttpServletRequest Request)
	{

		DataTable oTabe = new DataTable(); 


		JSONArray dyColumnName = (JSONArray) JSONArray.parse(Request.getParameter("querycolumn").toString());




		String id = Request.getParameter("idcolumn");
		boolean bFindKey = false;

		for (int i = 0; i < dyColumnName.size(); ++i)
		{
			if (dyColumnName.get(i).toString() == id)
			{
				bFindKey = true;
			}

			oTabe.addColumn( dyColumnName.get(i).toString() );
		}

		if (!bFindKey)
		{
			oTabe.addColumn( id) ;
		}

		return oTabe;
	}
	
}
