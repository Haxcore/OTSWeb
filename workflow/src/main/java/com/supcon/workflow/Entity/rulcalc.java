package com.supcon.workflow.Entity;

import java.util.ArrayList;
import java.util.List;
import java.util.Stack;

import javax.lang.model.type.ErrorType;
import javax.persistence.FetchType;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;

import com.supcon.Mediator.IMediator;
import com.supcon.TableObj.TableBasic;
import com.supcon.commonResource.LangHelper;
import com.supcon.commonResource.Dao.ErrorCode;

 

public class rulcalc {
    
	@ManyToOne(fetch = FetchType.LAZY, optional = true)
	@JoinColumn(name = "oTable", nullable = true)
    private TableBasic oTable ;
	@ManyToOne(fetch = FetchType.LAZY, optional = true)
	@JoinColumn(name = "oWFInstance", nullable = true)
	
    private WorkFlowInstance oWFInstance;
    protected boolean isOper(String op)
    {
        if (op.equals("<") ||
			op.equals("<=" )||
			op.equals( ">") ||
			op.equals("&&") ||
			op.equals( "||" )||
			op.equals( ">=" )||
			op.equals( "=" )||
			op.equals( "!=" )||
			op.equals( "(" )||
			op.equals( "+" )||
			op.equals("-" )||
			op.equals( "*") ||
			op.equals( "/") ||
			op.equals( ")")|| 
			op.equals("#like"))
        {
            return true;
        }
        return false;
    }

    protected int priority(String op)
    {
        if (op.equals("*") ||
        		op.equals("/")

       )
        {
            return 12;
        }


        if (op.equals( "+") ||
        		op.equals( "-"  )
      
       )
        {
            return 11;
        }



        if (op.equals( "<") ||
        		op.equals( "<=" )||
        				op.equals(">" )||
        						op.equals( ">="))
        {
            return 10;
        }
        if (op.equals( "=" )|| op.equals( "!=") || op.equals( "#like"))
        {
            return 9;
        }
        if (op.equals( "&&"))
        {
            return 8;
        }
        if (op.equals( "||"))
        {
            return 7;
        }
        if (op.equals( "#"))
        {
            return 0;
        }

        return 0;
    }


    public void split(List<String> ListText, String strText) throws Exception
    {
        int nStartIndex = 0;
        String str = strText.trim();

        for (int i = 0; i < str.length() ; )
        {
        	boolean t = (str.charAt(i) == '<'
                    ||str.charAt(i) == '='
                    //|| str.charAt(i) == ' '
                    || str.charAt(i) == '!'
                    || str.charAt(i)== '&'
                    || str.charAt(i) == '|'
                    || str.charAt(i) == '>'
                    || str.charAt(i)== '('
                    || str.charAt(i) == ')'
                     || str.charAt(i) == '+'
                     || str.charAt(i)== '-'
                     || str.charAt(i)== '*'
                     || str.charAt(i) == '/'
                     ||str.charAt(i)== '#'
                    );
        	
            if (str.charAt(i) == '<'
               ||str.charAt(i) == '='
             //  || str.charAt(i) == ' '
               || str.charAt(i) == '!'
               || str.charAt(i)== '&'
               || str.charAt(i) == '|'
               || str.charAt(i) == '>'
               || str.charAt(i)== '('
               || str.charAt(i) == ')'
                || str.charAt(i) == '+'
                || str.charAt(i)== '-'
                || str.charAt(i)== '*'
                || str.charAt(i) == '/'
                ||str.charAt(i)== '#'
               )
            {
                if (i > nStartIndex)
                {
                    String strResult = str.substring(nStartIndex, i ).trim();
                    if (strResult != "")
                    {
                        ListText.add(strResult);
                    }
                    
                }
                

                nStartIndex = i;




                if (str.charAt(i)== ' ')
                {
                    while (i < str.length()  && (str.charAt(i)== ' '))
                    {
                        i++;
                    }
                }
                 if (str.charAt(i)== '<')
                {
                    i++;

                    if (str.charAt(i) == '=')
                    {
                        i++;
                    }
                    else
                    {
                       // throw new Exception(ErrorCode.RuleError);
                    }
                }
                 else if (str.charAt(i) == '!')
                 {
                     i++;

                     if (str.charAt(i)== '=')
                     {
                         i++;
                     }
                     else
                     {
                          throw new Exception(ErrorCode.RuleError);
                     }
                 }
                 else if (str.charAt(i)== '#')
                 {
                     i++;

                     if (str.charAt(i)== 'l')
                     {
                         i++;
                     }
                     else
                     {
                         throw new Exception(ErrorCode.RuleError);
                     }
                     
                     if (str.charAt(i)== 'i')
                     {
                         i++;
                     }
                     else
                     {
                        // throw new Exception(ErrorCode.RuleError);
                     }

                     if (str.charAt(i) == 'k')
                     {
                         i++;
                     }
                     else
                     {
                       //  throw new Exception(ErrorCode.RuleError);
                     }


                     if (str.charAt(i) == 'e')
                     {
                         i++;
                     }
                     else
                     {
                         throw new Exception(ErrorCode.RuleError);
                     }

                 }
                else if (str.charAt(i) == '=')
                {
                    i++;

                }
                 else if (str.charAt(i) == '+')
                 {
                     i++;

                 }
                 else if (str.charAt(i)  == '/')
                 {
                     i++;

                 }
                 else if (str.charAt(i)  == '*')
                 {
                     i++;

                 }
                 else if (str.charAt(i) == '-')
                 {
                     i++;

                 }

                else if (str.charAt(i)  == '>')
                {
                    i++;

                    if (str.charAt(i) == '=')
                    {
                        i++;
                    }
                }
                else if (str.charAt(i)  == '&')
                {
                    i++;

                    if (str.charAt(i)  == '&')
                    {
                        i++;
                    }
                    else
                    {
                        throw new Exception(ErrorCode.RuleError);
                    }
                }
                else if (str.charAt(i)  == '|')
                {
                    i++;

                    if (str.charAt(i)  == '|')
                    {
                        i++;
                    }
                    else
                    {
                        throw new Exception(ErrorCode.RuleError);
                    }
                }
                else if (str.charAt(i)  == '(')
                {
                    i++;

                  
                }
                else if (str.charAt(i)  == ')')
                {
                    i++;

                   
                }
                if (i < str.length()  && str.charAt(i)  == ' ')
                {
                    while (i < str.length() && (str.charAt(i)  == ' '))
                    {
                        i++;
                    }
                }



                String strResult1 = str.substring(nStartIndex, i  ).trim();
                if (strResult1 != "")
                {
                    ListText.add(strResult1);
                }


                

                nStartIndex = i;
                continue;
            }
            i++;
        }

        if (nStartIndex < str.length())
        {
            String strResult = str.substring(nStartIndex, str.length() ).trim();
            if (strResult != "")
            {
                ListText.add(strResult);
            }

            
        }

    }

    public boolean calc(String strText, IMediator meditaor) throws Exception
    {
        try
        {
            List<String> ListText = new ArrayList<String>();
            split(  ListText, strText);

            return calc(ListText,meditaor);
        }
        catch (Exception ex)
        {
            throw new Exception(LangHelper.getMessage( ErrorCode.RuleError));
            
        }
        
       
    }

    public   String GetValue(String strPre, IMediator meditaor)
    {
        String strTempValue = null;
        strTempValue = getoTable().getValue(strPre);
        if ((strTempValue.isEmpty()))
        {
            strTempValue = getoWFInstance().GetValue(strPre,meditaor );
        }

        return strTempValue;
    }
    
    public boolean calc(List<String> pre,IMediator meditaor) throws Exception
    {
        List<String> listpost = new ArrayList<String>();
        postfix(pre, listpost);
        Stack<String> oStack = new Stack<String>();
        
        int i = 0;

        while (listpost.size() > i)
        {

            if (listpost.get(i).equals( "&&")
                || listpost.get(i).equals( "||")
                || listpost.get(i).equals( ">")
                ||listpost.get(i).equals( ">=")
                ||listpost.get(i).equals("!=")
                || listpost.get(i).equals( "<")
                || listpost.get(i).equals("+")
                || listpost.get(i).equals( "-")
                ||listpost.get(i).equals("*")
                || listpost.get(i).equals( "/")
                ||listpost.get(i).equals( "<=")
                ||listpost.get(i).equals("#like")
                ||listpost.get(i).equals("="))
            {
                String value2 = oStack.pop();
                String value1 = oStack.pop(); 
                if (value1.charAt(0) == '@')
                {
                 
                    value1 = GetValue(value1.substring(1),meditaor);
                }
                if (value2.charAt(0) == '@')
                {
                
                    value2 = GetValue(value2.substring(1),meditaor); 
                }
               
            
              if (listpost.get(i).equals( "&&"))
              {
                  oStack.push(Boolean.valueOf(value1) && Boolean.valueOf(value2) ? "True" : "False");
              }

 
              
              if (listpost.get(i).equals( "||"))
              {
                  oStack.push(Boolean.valueOf(value1) || Boolean.valueOf(value2) ? "True" : "False");
              }
              if (listpost.get(i).equals( ">"))
              {
                  oStack.push(Double.valueOf(value1) > Double.valueOf(value2) ? "True" : "False");
              }
              if (listpost.get(i).equals( ">="))
              {
                  oStack.push(Double.valueOf(value1) >= Double.valueOf(value2) ? "True" : "False");
              }
              if (listpost.get(i).equals( "#like"))
              {
                  oStack.push(value1.indexOf( value2) >=0 ? "True" : "False");
              }
              if (listpost.get(i).equals( "="))
              {

                  if (value2.charAt(0) == '@')
                  {
                      //oStack.Push(Regex.isMatch((value1), value2.substring(1)) ? "True" : "False");

                  }
                  else
                  {

                      oStack.push( (value1).equals (value2) ? "True" : "False");
                  }
              }
              if (listpost.get(i).equals( "!="))
              {
                  oStack.push( ! value1.equals(value2)  ? "True" : "False");
              }
              if (listpost.get(i).equals( "<"))
              {
                  oStack.push(Double.valueOf(value1) < Double.valueOf(value2) ? "True" : "False");
              }
              if (listpost.get(i).equals("<="))
              {
                  oStack.push(Double.valueOf(value1) <= Double.valueOf(value2) ? "True" : "False");
              }
              if (listpost.get(i).equals( "+"))
              {
                  oStack.push( String.valueOf( Double.valueOf( Double.valueOf(value1) + Double.valueOf(value2) )));
              }
              if (listpost.get(i).equals( "-"))
              {
                  oStack.push(String.valueOf( (Double.valueOf(value1) -Double.valueOf(value2) )));
              }
              if (listpost.get(i).equals( "*"))
              {
                  oStack.push(String.valueOf(Double.valueOf(value1) * Double.valueOf(value2)));
              }
              if (listpost.get(i).equals( "/"))
              {
                  oStack.push(String.valueOf(Double.valueOf(value1)/ Double.valueOf(value2) ));
              }
             
          }
          
          else
          {
              oStack.push(listpost.get(i));
          }
          i++;

      }


        if (oStack.size() != 1)
        {
            throw new Exception(ErrorCode.RuleError);
        }
        return oStack.pop().equals( "True"); 

  }
     


public void postfix(List<String> pre/*中缀表达式*/,  List<String> post /*后缀表达式*/)
{

    int i = 0;
     
        
    Stack<String> oStack = new Stack<String>(); 

    oStack.push("#");

    while (i < pre.size())
    {
        if (!isOper(pre.get(i)  )) //不是操作数
        {
            post.add(pre.get(i));
        }
        else if (pre.get(i).equals( "("))
        {
            oStack.push(pre.get(i));
        }
        else if (pre.get(i).equals( ")"))
        {
        while (!oStack.peek().equals("("))
        {
            post.add(oStack.pop());
        }
            oStack.pop();
        }
        else if (isOper(pre.get(i)))
        { 
            while ( priority(pre.get(i)) <= priority(oStack.peek()))
            {
                post.add(oStack.pop());
            }
                
            oStack.push(pre.get(i)); 
        }
        i++;
    }
         

    while (oStack.size() > 1)
    {
        post.add(oStack.pop());
    }
        

        
}

public TableBasic getoTable() {
	return oTable;
}

public void setoTable(TableBasic oTable) {
	this.oTable = oTable;
}

public WorkFlowInstance getoWFInstance() {
	return oWFInstance;
}

public void setoWFInstance(WorkFlowInstance oWFInstance) {
	this.oWFInstance = oWFInstance;
}
}
