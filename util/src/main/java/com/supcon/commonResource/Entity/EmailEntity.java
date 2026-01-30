package com.supcon.commonResource.Entity;

import java.util.Arrays;

import org.springframework.stereotype.Component;
@Component
public class EmailEntity {
    private String title;//邮件主题
    private String content;//邮件内容
    private String sender;//发件人账号
    private String password;//发件人密码
    private String host;//发件邮箱服务器
    private String[] toAdress;//收件人地址
    private String protocol;//发送协议
    private String auth;//邮箱身份认证
    private String timeout;//超时
    private String systemEmail;//系统邮箱
    private String port;//端口
    
	private int failureSendTimes=0;//发送失败次数
    
    public String getTitle() {
        return title;
    }
    public void setTitle(String title) {
        this.title = title;
    }
    public String getContent() {
        return content;
    }
    public void setContent(String content) {
        this.content = content;
    }
    public String getSender() {
        return sender;
    }
    public void setSender(String sender) {
        this.sender = sender;
    }
    public String getPassword() {
        return password;
    }
    public void setPassword(String password) {
        this.password = password;
    }
    public String getHost() {
        return host;
    }
    public void setHost(String host) {
        this.host = host;
    }
    public String[] getToAdress() {
        return toAdress;
    }
    public void setToAdress(String[] toAdress) {
        this.toAdress = toAdress;
    }
    
    public String getProtocol() {
		return protocol;
	}
	public void setProtocol(String protocol) {
		this.protocol = protocol;
	}
	
	public String getAuth() {
		return auth;
	}
	public void setAuth(String auth) {
		this.auth = auth;
	}
	public String getTimeout() {
		return timeout;
	}
	public void setTimeout(String timeout) {
		this.timeout = timeout;
	}
	public String getSystemEmail() {
		return systemEmail;
	}
	public void setSystemEmail(String systemEmail) {
		this.systemEmail = systemEmail;
	}
	public String getPort() {
		return port;
	}
	public void setPort(String port) {
		this.port = port;
	}
	
	
	
	public int getFailureSendTimes() {
		return failureSendTimes;
	}
	public void setFailureSendTimes(int failureSendTimes) {
		this.failureSendTimes = failureSendTimes;
	}
	@Override
    public String toString() {
        return "EmailTO [title=" + title + ", content=" + content + ", sender="
                + sender + ", password=" + password + ", host=" + host
                + ", toAdress=" + Arrays.toString(toAdress) + "],protocol="+protocol+",auth="+auth+",timeout="+timeout+",systemEmail="+systemEmail+",port="+port+",failureSendTimes="+failureSendTimes;
    }
    
    
}