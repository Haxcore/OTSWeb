package com.supcon.mainFrame.exception;

 
import javax.servlet.http.HttpServletRequest;

import org.hibernate.exception.LockAcquisitionException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseBody;

import com.supcon.commonResource.Dao.ErrorCode;
import com.supcon.commonResource.Entity.BizException;

import org.hibernate.dialect.lock.OptimisticEntityLockException;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
/**
 * @author liyiwei
 *
 */
@ControllerAdvice
public class GlobalExceptionHandler {
	 public static final Logger LOGGER = LogManager.getLogger(GlobalExceptionHandler.class);
	/**
	 * 处理自定义的业务异常
	 * @param req
	 * @param e
	 * @return
	 */
    @ExceptionHandler(value = BizException.class)  
    @ResponseBody  
	public  ResultBody bizExceptionHandler(HttpServletRequest req, BizException e){
    	LOGGER.error("BizException",e);
    	 
    	return ResultBody.error(e.getErrorCode(),e.getErrorMsg());
    }

	/**
	 * 处理空指针的异常
	 * @param req
	 * @param e
	 * @return
	 */
	@ExceptionHandler(value =NullPointerException.class)
	@ResponseBody
	public ResultBody exceptionHandler(HttpServletRequest req, NullPointerException e){
		LOGGER.error("NullPointerException",e);
		return ResultBody.error(CommonEnum.BODY_NOT_MATCH);
	}
	/**
	 * 处理请求锁的异常
	 * @param req
	 * @param e
	 * @return
	 */
	@ExceptionHandler(value =org.hibernate.exception.LockAcquisitionException.class)
	@ResponseBody
	public ResultBody exceptionHandler(HttpServletRequest req, org.hibernate.exception.LockAcquisitionException e){
		LOGGER.error("LockAcquisitionException",e);
		return ResultBody.error(CommonEnum.DATABASE_LOCKED);
	}
	/**
	 * 处理请求锁的异常
	 * @param req
	 * @param e
	 * @return
	 */
	@ExceptionHandler(value =java.sql.SQLException.class)
	@ResponseBody
	public ResultBody exceptionHandler(HttpServletRequest req, java.sql.SQLException e){
		LOGGER.error("SQLException",e);
		return ResultBody.error(CommonEnum.DATABASE_LOCKED);
	}
	/**
	 * 乐观锁异常 hibrnate
	 * @param req
	 * @param e
	 * @return
	 */
	@ExceptionHandler(value =OptimisticEntityLockException.class)
	@ResponseBody
	public ResultBody exceptionHandler(HttpServletRequest req, OptimisticEntityLockException e){
		LOGGER.error("OptimisticEntityLockException",e);
		return ResultBody.error(CommonEnum.DATABASE_LOCKED);
	}
	/**
	 * 乐观锁异常 jpa
	 * @param req
	 * @param e
	 * @return
	 */
	@ExceptionHandler(value =javax.persistence.OptimisticLockException.class)
	@ResponseBody
	public ResultBody exceptionHandler(HttpServletRequest req, javax.persistence.OptimisticLockException e){
		LOGGER.error("OptimisticLockException",e);
		return ResultBody.error(CommonEnum.DATABASE_LOCKED);
	}
	
    /**
        * 处理其他异常
     * @param req
     * @param e
     * @return
     */
    @ExceptionHandler(value =Exception.class)
	@ResponseBody
	public ResultBody exceptionHandler(HttpServletRequest req, Exception e){
    	if(e.getMessage().equals(ErrorCode.neednext)) {
    		ResultBody re=ResultBody.workFlowError(ErrorCode.neednext);
    		return re;
    	}
		LOGGER.error("Exception",e);
       	return ResultBody.error(CommonEnum.SERVER_BUSY);
    }
}