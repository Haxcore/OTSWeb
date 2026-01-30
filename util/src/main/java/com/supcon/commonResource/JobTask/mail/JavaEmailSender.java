package com.supcon.commonResource.JobTask.mail;

import java.util.Properties;
import java.util.concurrent.locks.ReentrantLock;

import javax.mail.Address;
import javax.mail.Message;
import javax.mail.MessagingException;
import javax.mail.SendFailedException;
import javax.mail.Session;
import javax.mail.Transport;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeMessage;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.supcon.commonResource.Entity.EmailEntity;

public class JavaEmailSender {
	
	public static final Logger LOGGER = LogManager.getLogger(JavaEmailSender.class);
	private static ReentrantLock lock=new ReentrantLock();//保护锁
	//====================发送多个邮箱(群发邮件)=================
	public static  boolean sendema(EmailEntity adminEmail) {

		Properties props = new Properties();
		//Boolean result=null;
		Message msg =null;       
		String addEmail=null;    		//邮件发送人地址
		String title=null;       		//邮件标题
		String[] mailToAddress=null;	//邮件接收人地址
		String concent=null;            //邮件内容
		String pwd=adminEmail.getPassword(); //邮件发送人授权码
		boolean flag = false;

		// 设置邮件服务器主机名 ，smtp.163.com：从163发邮件。用其他邮箱发就要修改
		String host=adminEmail.getHost();
		//String host="smtp.163.com";
		//String host="smtp.139.com";
		//String host="smtp.qq.com";

		
		// 开启debug调试
		//props.setProperty("mail.debug", "true");
		// 发送服务器需要身份验证
		props.setProperty("mail.smtp.auth", adminEmail.getAuth());
		// 设置邮件服务器主机名 ，smtp.qq.com：从163/qq发邮件，用其他邮箱发就要修改
		props.setProperty("mail.smtp.host", host);
	    //props.setProperty("mail.smtp.port", adminEmail.getPort());	
		// 发送邮件协议名称
		props.setProperty("mail.transport.protocol", adminEmail.getProtocol());
		// 超时时间
		props.setProperty("mail.smtp.timeout", adminEmail.getTimeout());
		
		Transport transport =null;		
		try{
			lock.lock();
			//获取ssl协议
			/*MailSSLSocketFactory sf = new MailSSLSocketFactory();
			sf.setTrustAllHosts(true);
			props.put("mail.smtp.ssl.enable", "true");
			props.put("mail.smtp.ssl.socketFactory", sf);*/
			//获取会话
			Session session = Session.getInstance(props);

			msg= new MimeMessage(session);
			//邮件内容
			//System.out.println("content:"+adminEmail.getContent());
			concent=adminEmail.getContent();
			//msg.setText(concent);//发送纯文本内容
			msg.setContent(concent, "text/html;charset=utf-8");//发送html邮件内容
			//邮件发送人邮箱
			addEmail=adminEmail.getSender();
			//MimeUtility.encodeText(name, "UTF-8","B"):解决中文乱码， 
			//注意：不能将名字和email地址一起编码，如直接编码 "Name <email@test.com>" 后当做收件人就会出错。
			msg.setFrom(new InternetAddress(addEmail));
			//邮件标题
			title=adminEmail.getTitle();
			msg.setSubject(title);
			//==========邮件接收人
			mailToAddress = adminEmail.getToAdress();

			//遍历数组，排除空白邮箱
			StringBuffer sb = new StringBuffer();
			for(int i=0;i<mailToAddress.length;i++){
				if(mailToAddress[i]==null||mailToAddress[i].trim().equals("")){
					continue;
				}else{
					sb.append(mailToAddress[i]);
				}
				if(i != mailToAddress.length - 1) {
					sb.append(";");
				}
			}
			if(sb.toString().trim().isEmpty()){//目标邮件地址为空
				return true;
			}
			
			//用String的split方法分割，得到数组
			mailToAddress = sb.toString().split(";");	
			
			//邮件接收人长度
			int len = mailToAddress.length ;  
			Address to[] = new InternetAddress[len] ;  

			//遍历邮件接收人
			for(int i=0;i<len;i++){ 
				to[i] = new InternetAddress(mailToAddress[i]) ;  
			}  	 
			msg.setRecipients(Message.RecipientType.TO, to); 

			transport = session.getTransport();
			//使用qq邮箱发送，发送人邮箱，163,qq邮箱的设置中的IMAP/SMTP服务授权码
			transport.connect(host, adminEmail.getSender(), pwd);
			//msg和接收人邮箱
			transport.sendMessage(msg, to);
			transport.close();
			flag=true;
			//System.out.println("success");
		}
		//判断地址是否存在
		catch (SendFailedException e) {
			
			//找出地址存在的邮箱
			Address[] validAddresses = e.getValidUnsentAddresses();
			//如果邮箱为空
			if(validAddresses!=null){
				String[] toUsers = new String[validAddresses.length];
				//遍历邮箱数组
				for (int i = 0; i < validAddresses.length; i++) {
					/*
					 * toUsers[i] = validAddresses[i].toString().substring(0,
					 * validAddresses[i].toString().indexOf("@"));
					 */
					toUsers[i] = validAddresses[i].toString();
				}
				//二次发送邮件
				//sendFailEmail(host,addEmail,title,concent,pwd, toUsers,adminEmail.getProtocol());
				//重新构造其中收信人的邮箱地址
				adminEmail.setToAdress(toUsers);
				flag=false;
				adminEmail.setFailureSendTimes(adminEmail.getFailureSendTimes()+1);
				e.printStackTrace();
				LOGGER.error("SendFailedException : Failed to send mail ",e.getMessage());
				//System.out.println(" >>>>SendFailedException : Failed to send mail ");
			}
		}
		catch (MessagingException e) {
			e.printStackTrace();
			flag= false;
			adminEmail.setFailureSendTimes(adminEmail.getFailureSendTimes()+1);
			LOGGER.error("SendFailedException : Failed to send mail ",e.getMessage());
			//System.out.println(" >>>>SendEmailUtils :  Failed to send mail");
		}finally{
			lock.unlock();
		}
		if(transport != null){
			try {
				transport.close();
			} catch (MessagingException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
		}
		return flag; 
	}

	//发送失败重发
	public static void sendFailEmail(String host,String senderMail,String title,String concent,String pwd,String[] toEmail,String smtp) {
		Properties props = new Properties();
		// 开启debug调试
		//props.setProperty("mail.debug", "true");
		// 发送服务器需要身份验证
		props.setProperty("mail.smtp.auth", "true");
		// 设置邮件服务器主机名 ，smtp.qq.com：从163,qq发邮件，用其他邮箱发就要修改
		props.setProperty("mail.smtp.host", host);
		// 发送邮件协议名称
		props.setProperty("mail.transport.protocol", smtp);
		Transport transport =null;
		//获取ssl协议
		try{
			lock.lock();
			/*	MailSSLSocketFactory sf = new MailSSLSocketFactory();
			sf.setTrustAllHosts(true); 
		 	props.put("mail.smtp.ssl.enable", "true"); 
		 	props.put("mail.smtp.ssl.socketFactory", sf);*/
			//获取会话
			Session session = Session.getInstance(props);

			Message msg = new MimeMessage(session);
			//邮件内容
			//System.out.println("content:"+adminEmail.getContent());
			msg.setContent(concent, "text/html;charset=utf-8");
			//邮件发送人邮箱
			msg.setFrom(new InternetAddress(senderMail));
			//邮件标题
			msg.setSubject(title);

			//邮件接收人
			//toEmail = adminEmail.getToAddress() ;  
			//邮件接收人长度
			int len = toEmail.length ;  
			Address to[] = new InternetAddress[len] ;  
			//遍历邮件接收人
			for(int i=0;i<len;i++){  
				to[i] = new InternetAddress(toEmail[i]) ;  
			}  

			transport= session.getTransport();
			transport.connect(host, senderMail, pwd);

			msg.setRecipients(Message.RecipientType.TO, to); 	
			//msg; 接收人邮箱
			transport.sendMessage(msg, to);
			transport.close();
			//System.out.println("success");
		}
		catch (Exception e) {
			e.printStackTrace();
			LOGGER.error("SendFailedException : Failed to send mail ",e.getMessage());
		}finally{
			lock.unlock();
		}
		if(transport != null){
			try {
				transport.close();
			} catch (MessagingException e) {
				e.printStackTrace();
				LOGGER.error("SendFailedException : Failed to send mail ",e.getMessage());
			}
		}
	}

}
