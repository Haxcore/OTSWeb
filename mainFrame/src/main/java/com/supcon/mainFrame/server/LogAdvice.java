package com.supcon.mainFrame.server;

import com.alibaba.fastjson.JSONObject;
import com.supcon.commonResource.GlobalInfo;
import com.supcon.commonResource.annotation.OperationLog;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.transaction.Transactional;
import java.lang.reflect.Method;
import java.util.HashMap;

/**全局切面日志类
 * @author liyiwei
 *
 */
@Component
@Aspect
public class LogAdvice {
	
	@Autowired
	MediatorServer mediatorServer;
	 /**
     * 首先定义一个切点
     */
    @Pointcut("@annotation(com.supcon.commonResource.annotation.OperationLog)")
    public void printLog() {
    	
    }
 
    @AfterReturning(returning = "result",value="printLog()")
    @Transactional
    public void after(JoinPoint joinPoint,Object result){
        try {
            //获取方法名称
            String methodName = joinPoint.getSignature().getName();
            //获取类名称
            String className = joinPoint.getSignature().getDeclaringTypeName();
//            System.out.println("类名:"+className+" 方法名:"+methodName);
            // 从切面织入点处通过反射机制获取织入点处的方法
            MethodSignature signature =(MethodSignature) joinPoint.getSignature();
            // 获取切入点所在的方法
            Method method =signature.getMethod();
            // 获取操作
            OperationLog opLog =method.getAnnotation(OperationLog.class);

            // HashMap.toString()后会变成key=value的字符串
            if (result instanceof HashMap) {
                result = new JSONObject((HashMap<String, Object>) result);
            }
            String reDesc = result != null ? result.toString() : "";
            reDesc = reDesc.replaceAll("result", "z_0693").replaceAll("Failed", "z_0945").replaceAll("login successful", "z_0559").replaceAll("success", "z_0946")
                    .replaceAll("param", "remark").replaceAll("neednext", "z_0947").replaceAll("TableIsOk", "z_0948").replaceAll("true", "auto_676")
                    .replaceAll("tableid", "z_0949").replaceAll("pending", "z_0950").replaceAll("name", "2001_16").replaceAll("dep", "2001_10")
                    .replaceAll("quarters", "3000_38");

//            mediatorServer.addLog(GlobalInfo.getUserInfo(), String.format(LangHelper.getMessage("z_0951")+":[%s],"+LangHelper.getMessage("0000_root")+":[%s],"+LangHelper.getMessage("z_0952")+":[%s]",opLog.opModule(),opLog.operType(),opLog.operDesc()),reDesc);
            // 存就要存国际化，拿的时候再解析
            mediatorServer.addLog(GlobalInfo.getUserInfo(), String.format("z_0951" + ":[%s]," + "0000_root" + ":[%s]," + "z_0952" + ":[%s]", opLog.opModule(), opLog.operType(), opLog.operDesc()), reDesc);
            //执行连接点的方法
            try {
            	//后置方法不执行当前方法
                //((ProceedingJoinPoint)joinPoint).proceed();
            } catch (Throwable throwable) {
                throwable.printStackTrace();
            }
        } catch (Throwable throwable) {
            throwable.printStackTrace();
 
        }
    }
}
