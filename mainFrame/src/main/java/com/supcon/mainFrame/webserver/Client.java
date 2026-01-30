package com.supcon.mainFrame.webserver;

import org.springframework.context.support.ClassPathXmlApplicationContext;



public final class Client {

    private Client() {
    }

    public static void main(String[] args) throws Exception {
        // START SNIPPET: client
        ClassPathXmlApplicationContext context= new ClassPathXmlApplicationContext(new String[] {"client-bean.xml"});

        LoginCheck client = (LoginCheck)context.getBean("client");

        String response ="";
        System.out.println("Response: " + response);
        System.exit(0);
        // END SNIPPET: client
    }
}