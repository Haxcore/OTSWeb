package com.supcon.commonResource.util;

import com.supcon.commonResource.GlobalInfo;
import com.supcon.commonResource.LangHelper;
import org.jivesoftware.smack.SmackException.NoResponseException;
import org.jivesoftware.smack.SmackException.NotConnectedException;
import org.jivesoftware.smack.XMPPException;
import org.jivesoftware.smack.XMPPException.XMPPErrorException;
import org.jivesoftware.smack.chat.Chat;
import org.jivesoftware.smack.chat.ChatManager;
import org.jivesoftware.smack.chat.ChatManagerListener;
import org.jivesoftware.smack.packet.Message;
import org.jivesoftware.smack.roster.Roster;
import org.jivesoftware.smack.roster.RosterEntry;
import org.jivesoftware.smack.roster.RosterGroup;
import org.jivesoftware.smack.tcp.XMPPTCPConnection;
import org.jivesoftware.smack.tcp.XMPPTCPConnectionConfiguration;
import org.jivesoftware.smackx.iqregister.AccountManager;
import org.jivesoftware.smackx.muc.HostedRoom;
import org.jivesoftware.smackx.muc.MucEnterConfiguration;
import org.jivesoftware.smackx.muc.MultiUserChat;
import org.jivesoftware.smackx.muc.MultiUserChatManager;
import org.jivesoftware.smackx.pubsub.AccessModel;
import org.jivesoftware.smackx.pubsub.ConfigureForm;
import org.jivesoftware.smackx.pubsub.Item;
import org.jivesoftware.smackx.pubsub.LeafNode;
import org.jivesoftware.smackx.pubsub.PayloadItem;
import org.jivesoftware.smackx.pubsub.PubSubManager;
import org.jivesoftware.smackx.pubsub.PublishModel;
import org.jivesoftware.smackx.pubsub.SimplePayload;
import org.jivesoftware.smackx.pubsub.SubscribeForm;
import org.jivesoftware.smackx.pubsub.Subscription;
import org.jivesoftware.smackx.search.ReportedData;
import org.jivesoftware.smackx.search.ReportedData.Row;
import org.jivesoftware.smackx.search.UserSearchManager;
import org.jivesoftware.smackx.vcardtemp.packet.VCard;
import org.jivesoftware.smackx.xdata.Form;
import org.jivesoftware.smackx.xdata.packet.DataForm;
import org.jxmpp.jid.EntityBareJid;
import org.jxmpp.jid.impl.JidCreate;
import org.jxmpp.jid.parts.Localpart;
import org.jxmpp.jid.parts.Resourcepart;
import org.jxmpp.stringprep.XmppStringprepException;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class SmarkUtil {


    private XMPPTCPConnection connection;


    private String userName;


    private String password;


    private String xmppDomain;


    private String serverName;


    public SmarkUtil(String userName, String password, String xmppDomain, String serverName) {
        this.userName = userName;
        this.password = password;
        this.xmppDomain = xmppDomain;
        this.serverName = serverName;
        try {
            if (connection == null) {
                getConnection(userName, password, xmppDomain, serverName);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    /**
     * 获取连接
     * 
     * @param userName
     * @param password
     * @return
     * @throws Exception
     */
    public void getConnection(String userName, String password, String xmppDomain, String serverName) throws Exception {
        try {
            XMPPTCPConnectionConfiguration.Builder configBuilder = XMPPTCPConnectionConfiguration.builder();
            configBuilder.setUsernameAndPassword(userName, password);
            configBuilder.setXmppDomain(xmppDomain);
            configBuilder.setSecurityMode(XMPPTCPConnectionConfiguration.SecurityMode.disabled);


            connection = new XMPPTCPConnection(configBuilder.build());
            // 连接服务器
            connection.connect();
            // 登录服务器
            connection.login();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    /**
     * 创建一个新用户
     * 
     * @param userName
     *            用户名
     * @param password
     *            密码
     * @param attr
     *            用户资料
     * @return
     * @throws Exception
     */
    public boolean registerAccount(String userName, String password, Map<String, String> attr) throws Exception {
        AccountManager manager = AccountManager.getInstance(connection);
        manager.sensitiveOperationOverInsecureConnection(true);
        Localpart l_username = Localpart.from(userName);
        if (attr == null) {
            manager.createAccount(l_username, password);
        } else {
            manager.createAccount(l_username, password, attr);
        }


        return true;
    }


    /**
     * 修改当前登陆用户密码
     * 
     * @param password
     * @return
     * @throws Exception
     */
    public boolean changePassword(String password) throws Exception {
        AccountManager manager = AccountManager.getInstance(connection);
        manager.sensitiveOperationOverInsecureConnection(true);
        manager.changePassword(password);
        return true;
    }


    /**
     * 删除当前登录用户
     * 
     * @return
     * @throws Exception
     */
    public boolean deleteAccount() throws Exception {
        AccountManager manager = AccountManager.getInstance(connection);
        manager.sensitiveOperationOverInsecureConnection(true);
        manager.deleteAccount();
        return true;
    }


    /**
     * 获取用户属性名称
     * 
     * @return
     * @throws Exception
     */
    public List getAccountInfo() throws Exception {
        List<String> list = new ArrayList<String>();
        AccountManager manager = AccountManager.getInstance(connection);
        manager.sensitiveOperationOverInsecureConnection(true);
        Set<String> set = manager.getAccountAttributes();
        list.addAll(set);
        return list;
    }


    /**
     * 获取所有组
     * 
     * @return
     * @throws Exception
     */
    public List<RosterGroup> getGroups() throws Exception {
        List<RosterGroup> grouplist = new ArrayList<RosterGroup>();
        Roster roster = Roster.getInstanceFor(connection);
        Collection<RosterGroup> rosterGroup = roster.getGroups();
        Iterator<RosterGroup> i = rosterGroup.iterator();
        while (i.hasNext()) {
            grouplist.add(i.next());
        }
        return grouplist;
    }


    /**
     * 添加分组
     * 
     * @param groupName
     * @return
     * @throws Exception
     */
    public boolean addGroup(String groupName) throws Exception {
        Roster roster = Roster.getInstanceFor(connection);
        roster.createGroup(groupName);
        return true;


    }


    /**
     * 获取指定分组的好友
     * 
     * @param groupName
     * @return
     * @throws Exception
     */
    public List<RosterEntry> getEntriesByGroup(String groupName) throws Exception {
        Roster roster = Roster.getInstanceFor(connection);
        List<RosterEntry> Entrieslist = new ArrayList<RosterEntry>();
        RosterGroup rosterGroup = roster.getGroup(groupName);
        Collection<RosterEntry> rosterEntry = rosterGroup.getEntries();
        Iterator<RosterEntry> i = rosterEntry.iterator();
        while (i.hasNext()) {
            Entrieslist.add(i.next());
        }
        return Entrieslist;
    }


    /**
     * 获取全部好友
     * 
     * @return
     * @throws Exception
     */
    public List<RosterEntry> getAllEntries() throws Exception {
        Roster roster = Roster.getInstanceFor(connection);
        List<RosterEntry> Entrieslist = new ArrayList<RosterEntry>();
        Collection<RosterEntry> rosterEntry = roster.getEntries();
        Iterator<RosterEntry> i = rosterEntry.iterator();
        while (i.hasNext()) {
            Entrieslist.add(i.next());
        }
        return Entrieslist;
    }


    /**
     * 获取用户VCard信息
     * 
     * @param userName
     * @return
     * @throws Exception
     */
    public VCard getUserVCard(String userName) throws Exception {
        VCard vcard = new VCard();
        EntityBareJid jid = JidCreate.entityBareFrom(userName + "@" + this.serverName);
        vcard.load(connection, jid);
        return vcard;
    }


    /**
     * 添加好友 无分组
     * 
     * @param userName
     * @param name
     * @return
     * @throws Exception
     */
    public boolean addUser(String userName, String name) throws Exception {
        Roster roster = Roster.getInstanceFor(connection);
        EntityBareJid jid = JidCreate.entityBareFrom(userName + "@" + this.serverName);
        roster.createEntry(jid, name, null);
        return true;


    }


    /**
     * 添加好友 有分组
     * 
     * @param userName
     * @param name
     * @param groupName
     * @return
     * @throws Exception
     */
    public boolean addUser(String userName, String name, String groupName) throws Exception {
        Roster roster = Roster.getInstanceFor(connection);
        EntityBareJid jid = JidCreate.entityBareFrom(userName + "@" + this.serverName);
        roster.createEntry(jid, name, new String[] { groupName });
        return true;


    }


    /**
     * 删除好友
     * 
     * @param userName
     * @return
     * @throws Exception
     */
    public boolean removeUser(String userName) throws Exception {
        Roster roster = Roster.getInstanceFor(connection);
        EntityBareJid jid = JidCreate.entityBareFrom(userName + "@" + this.serverName);
        RosterEntry entry = roster.getEntry(jid);
        System.out.println(LangHelper.getMessage("x_0180") + "：" + userName);
        System.out.println("User." + roster.getEntry(jid) == null);
        roster.removeEntry(entry);


        return true;


    }


    /**
     * 创建发布订阅节点
     * 
     * @param nodeId
     * @return
     * @throws Exception
     */
    public boolean createPubSubNode(String nodeId) throws Exception {
        PubSubManager mgr = PubSubManager.getInstance(connection);
        // Create the node
        LeafNode leaf = mgr.createNode(nodeId);
        ConfigureForm form = new ConfigureForm(DataForm.Type.submit);
        form.setAccessModel(AccessModel.open);
        form.setDeliverPayloads(true);
        form.setNotifyRetract(true);
        form.setPersistentItems(true);
        form.setPublishModel(PublishModel.open);
        form.setMaxItems(10000000);// 设置最大的持久化消息数量


        leaf.sendConfigurationForm(form);
        return true;
    }


    /**
     * 创建发布订阅节点
     * 
     * @param nodeId
     * @param title
     * @return
     * @throws Exception
     */
    public boolean createPubSubNode(String nodeId, String title) throws Exception {
        PubSubManager mgr = PubSubManager.getInstance(connection);
        // Create the node
        LeafNode leaf = mgr.createNode(nodeId);
        ConfigureForm form = new ConfigureForm(DataForm.Type.submit);
        form.setAccessModel(AccessModel.open);
        form.setDeliverPayloads(true);
        form.setNotifyRetract(true);
        form.setPersistentItems(true);
        form.setPublishModel(PublishModel.open);
        form.setTitle(title);
        form.setBodyXSLT(nodeId);
        form.setMaxItems(10000000);// 设置最大的持久化消息数量
        form.setMaxPayloadSize(1024*12);//最大的有效载荷字节大小
        leaf.sendConfigurationForm(form);
        return true;
    }


    public boolean deletePubSubNode(String nodeId) throws Exception {
        PubSubManager mgr = PubSubManager.getInstance(connection);
        mgr.deleteNode(nodeId);
        return true;
    }


    /**
     * 发布消息
     * 
     * @param nodeId
     *            主题ID
     * @param eventId
     *            事件ID
     * @param messageType
     *            消息类型：publish（发布）/receipt（回执）/state（状态）
     * @param messageLevel
     *            0/1/2
     * @param messageSource
     *            消息来源
     * @param messageCount
     *            消息数量
     * @param packageCount
     *            总包数
     * @param packageNumber
     *            当前包数
     * @param createTime
     *            创建时间 2018-06-07 09:43:06
     * @param messageContent
     *            消息内容
     * @return
     * @throws Exception
     */
    public boolean publish(String nodeId, String eventId, String messageType, int messageLevel, String messageSource,
            int messageCount, int packageCount, int packageNumber, String createTime, String messageContent)
            throws Exception {


        if (messageContent.length() > 1024 * 10) {
            throw new Exception(LangHelper.getMessage("x_0181"));
        }
        PubSubManager mgr = PubSubManager.getInstance(connection);
        LeafNode node = null;


        node = mgr.getNode(nodeId);


        StringBuffer xml = new StringBuffer();
        xml.append("<pubmessage xmlns='pub:message'>");
        xml.append("<nodeId>" + nodeId + "</nodeId>");
        xml.append("<eventId>" + eventId + "</eventId>");
        xml.append("<messageType>" + messageType + "</messageType>");
        xml.append("<messageLevel>" + messageLevel + "</messageLevel>");
        xml.append("<messageSource>" + messageSource + "</messageSource>");
        xml.append("<messageCount>" + messageCount + "</messageCount>");
        xml.append("<packageCount>" + packageCount + "</packageCount>");
        xml.append("<packageNumber>" + packageNumber + "</packageNumber>");
        xml.append("<createTime>" + createTime + "</createTime>");
        xml.append("<messageContent>" + messageContent + "</messageContent>");
        xml.append("</pubmessage>");


        SimplePayload payload = new SimplePayload("pubmessage", "pub:message", xml.toString().toLowerCase());
        PayloadItem<SimplePayload> item = new PayloadItem<SimplePayload>(System.currentTimeMillis() + "", payload);
        node.publish(item);
        return true;
    }


    /**
     * 订阅主题
     * 
     * @param nodeId
     * @return
     * @throws Exception
     */
    public boolean subscribe(String nodeId) throws Exception {


        PubSubManager mgr = PubSubManager.getInstance(connection);


        // Get the node
        LeafNode node = mgr.getNode(nodeId);
        SubscribeForm subscriptionForm = new SubscribeForm(DataForm.Type.submit);
        subscriptionForm.setDeliverOn(true);
        subscriptionForm.setDigestFrequency(5000);
        subscriptionForm.setDigestOn(true);
        subscriptionForm.setIncludeBody(true);


        List<Subscription> subscriptions = node.getSubscriptions();


        boolean flag = true;
        for (Subscription s : subscriptions) {
            if (s.getJid().toString().equals(connection.getUser().asEntityBareJidString().toLowerCase())) {// 已订阅过
                flag = false;
                break;
            }
        }
        if (flag) {// 未订阅，开始订阅
            node.subscribe(userName + "@" + this.serverName, subscriptionForm);
        }
        return true;
    }


    /**
     * 获取订阅的全部主题
     * 
     * @return
     * @throws Exception
     */
    public List<Subscription> querySubscriptions() throws Exception {
        PubSubManager mgr = PubSubManager.getInstance(connection);
        List<Subscription> subs = mgr.getSubscriptions();
        return subs;
    }


    /**
     * 获取订阅节点的配置信息
     * 
     * @param nodeId
     * @return
     * @throws Exception
     */
    public ConfigureForm getConfig(String nodeId) throws Exception {
        PubSubManager mgr = PubSubManager.getInstance(connection);
        LeafNode node = mgr.getNode(nodeId);
        ConfigureForm config = node.getNodeConfiguration();
        return config;
    }


    /**
     * 获取订阅主题的全部历史消息
     * 
     * @return
     * @throws Exception
     */
    public List<Item> queryHistoryMeassage() throws Exception {
        List<Item> result = new ArrayList<Item>();
        PubSubManager mgr = PubSubManager.getInstance(connection);
        List<Subscription> subs = mgr.getSubscriptions();
        if (subs != null && subs.size() > 0) {
            for (Subscription sub : subs) {
                String nodeId = sub.getNode();
                LeafNode node = mgr.getNode(nodeId);
                List<Item> list = node.getItems();
                result.addAll(list);
            }
        }


        /*
         * for (Item item : result) { System.out.println(item.toXML()); }
         */
        return result;
    }


    /**
     * 获取指定主题的全部历史消息
     * 
     * @return
     * @throws Exception
     */
    public List<Item> queryHistoryMeassage(String nodeId) throws Exception {
        List<Item> result = new ArrayList<Item>();
        PubSubManager mgr = PubSubManager.getInstance(connection);


        LeafNode node = mgr.getNode(nodeId);
        List<Item> list = node.getItems();
        result.addAll(list);


        /*
         * for (Item item : result) { System.out.println(item.toXML()); }
         */
        return result;
    }


    /**
     * 获取指定主题指定数量的历史消息
     * 
     * @param nodeId
     * @param num
     * @return
     * @throws Exception
     */
    public List<Item> queryHistoryMeassage(String nodeId, int num) throws Exception {
        List<Item> result = new ArrayList<Item>();
        PubSubManager mgr = PubSubManager.getInstance(connection);


        LeafNode node = mgr.getNode(nodeId);
        List<Item> list = node.getItems(num);
        result.addAll(list);


        /*
         * for (Item item : result) { System.out.println(item.toXML()); }
         */
        return result;
    }


    /**
     * 向指定用户发送消息
     * 
     * @param username
     * @param message
     * @throws Exception
     */
    public void sendMessage(String username, String message) throws Exception {
        ChatManager chatManager = ChatManager.getInstanceFor(connection);
        EntityBareJid jid = JidCreate.entityBareFrom(username + "@" + serverName);
        Chat chat = chatManager.createChat(jid);
        Message newMessage = new Message();
        newMessage.setBody(message);
        chat.sendMessage(newMessage);
    }


    /**
     * 添加聊天消息监听
     * 
     * @param chatManagerListener
     * @throws Exception
     */
    public void addChatMessageListener(ChatManagerListener chatManagerListener) throws Exception {
        ChatManager chatManager = ChatManager.getInstanceFor(connection);
        chatManager.addChatListener(chatManagerListener);
    }

     
    /**
     * 断开连接
     */
    public void close() {
        connection.disconnect();
    }
    
    /*
     * 查询所有用户
     * */
    public  Set<String>  searchAllUsers() throws XMPPException  
    {   
    	 Set<String> userNameSet=new HashSet<String>();
    	UserSearchManager usm = new UserSearchManager(connection);  
    	boolean exist=false; 
    	Form searchForm;
    	try {
    		searchForm = usm.getSearchForm(JidCreate.domainBareFrom("search."+xmppDomain));

    		Form answerForm = searchForm.createAnswerForm();  
    		answerForm.setAnswer("Username", true);  
//    		answerForm.setAnswer("search",searchUsername);  
    		answerForm.setAnswer("search","*");  
    		ReportedData data = usm.getSearchResults(answerForm, JidCreate.domainBareFrom("search."+xmppDomain));  

    		List<Row> it = data.getRows();  
    	
    		for(Row row : it)
    		{  
    			String username=row.getValues("Username") != null ? (String) row.getValues("Username").get(0):null;
    			if(username != null && !username.isEmpty()) {
    				userNameSet.add(username);
    			}
    		}  
    	} catch (NoResponseException | XMPPErrorException | NotConnectedException | XmppStringprepException
    			| InterruptedException e) {
    		// TODO Auto-generated catch block
    		e.printStackTrace();
    	}     	
    	
    	return userNameSet;  
    }  

    /**
    * 获取服务器上的所有群组
    */
   private List<HostedRoom> getHostedRoom() {
       MultiUserChatManager manager = MultiUserChatManager.getInstanceFor(connection);
       try {
           //serviceNames->conference.106.14.20.176
    	   return manager.getHostedRooms( JidCreate.domainBareFrom("conference."+xmppDomain));
       } catch (Exception e) {
           e.printStackTrace();
       }
       return null;
   }


    /**
     * 创建群聊房间
     * @param groupName 群名称
     * @param users 创建群完成后添加的群成员
     * @param groupNickName 群昵称
     * @return
     */
    public MultiUserChat createChatRoom(String groupName, List<String> users, String groupNickName) throws Exception {
    	
    	Set<String> allRoom=new HashSet<String>();
    	
    	/*获取所有群组*/
		List<HostedRoom> rooms=this.getHostedRoom();
		for(HostedRoom room: rooms) {
			allRoom.add(room.getName());
		}
		
	
        
        if(allRoom.contains(groupName)) {//如果群组已存在则不创建
        	return null;
        }
        
  	  //组装群聊jid,这里需要注意一下,群jid的格式就是  群名称@conference.openfire服务器名称
        String jid = groupName + "@conference." + xmppDomain;
        EntityBareJid groupJid = JidCreate.entityBareFrom(jid);
        MultiUserChatManager multiUserChatManager = MultiUserChatManager.getInstanceFor(connection);
        MultiUserChat muc = multiUserChatManager.getMultiUserChat(groupJid);

        
        muc.create(Resourcepart.from(groupNickName));
        // 获得聊天室的配置表单
        Form form = muc.getConfigurationForm();
        // 根据原始表单创建一个要提交的新表单。
        Form submitForm = form.createAnswerForm();
		

        // 设置聊天室的新拥有者
        List<String> owners = new ArrayList<>();
        owners.add(GlobalInfo.getAdminName()+ "@" + xmppDomain);
 
        //这里的用户实体我要说一下，因为这是我这个项目的实体，实际上这里只需要知道用户的jid获者名称就可以了
        if(users != null && !users.isEmpty()) {
            for (int i = 0; i < users.size(); i++){  //添加群成员,用户jid格式和之前一样 用户名@openfire服务器名称
                EntityBareJid userJid = JidCreate.entityBareFrom(users.get(i) + "@" +xmppDomain);
                owners.add(userJid + "");
            }
        }
        
		
 
 
        //最大数量
        List<String> num=new ArrayList<String>();
        num.add("200");
      //设置房间名称
        submitForm.setAnswer("muc#roomconfig_roomname",groupName);
        submitForm.setAnswer("muc#roomconfig_maxusers", num);
        submitForm.setAnswer("muc#roomconfig_roomowners", owners);
        //设置为公共房间
        submitForm.setAnswer("muc#roomconfig_publicroom", true);
        // 设置聊天室是持久聊天室，即将要被保存下来
        submitForm.setAnswer("muc#roomconfig_persistentroom", true);
        // 房间仅对成员开放
        submitForm.setAnswer("muc#roomconfig_membersonly", false);
        // 允许占有者邀请其他人
        submitForm.setAnswer("muc#roomconfig_allowinvites", true);
        //进入不需要密码
        submitForm.setAnswer("muc#roomconfig_passwordprotectedroom",  false);
 
        // 能够发现占有者真实 JID 的角色
        // submitForm.setAnswer("muc#roomconfig_whois", "anyone");
        // 登录房间对话
        submitForm.setAnswer("muc#roomconfig_enablelogging", true);
        // 仅允许注册的昵称登录
        submitForm.setAnswer("x-muc#roomconfig_reservednick", false);
        // 允许使用者修改昵称
        submitForm.setAnswer("x-muc#roomconfig_canchangenick", true);
        // 允许用户注册房间
        submitForm.setAnswer("x-muc#roomconfig_registration", false);
        // 发送已完成的表单（有默认值）到服务器来配置聊天室
        muc.sendConfigurationForm(submitForm);
        //添加群消息监听
//        muc.addMessageListener(new InGroupChatMessageListener(jid));
        return muc;
    }
 
    /**
     * 发送群聊普通消息
     * @param groupName
     * @param body
     */
    public   void sendChatGroupMessage(String groupName, String body) throws Exception {
        //拼凑jid
        String jid = groupName + "@conference." + xmppDomain;
        //创建jid实体
        EntityBareJid groupJid = JidCreate.entityBareFrom(jid);
        //群管理对象
        MultiUserChatManager multiUserChatManager = MultiUserChatManager.getInstanceFor(connection);
        MultiUserChat multiUserChat = multiUserChatManager.getMultiUserChat(groupJid);
        //发送信息
        multiUserChat.sendMessage(body);
    }
 
    /**
     * 加入群聊会议室
     * @param groupName
     * @param nickName
     * @return
     * @throws Exception
     */
    public  MultiUserChat joinMultiUserChat(String groupName, String nickName) throws Exception {
        //群jid
        String jid = groupName + "@conference." + xmppDomain;
        //jid实体创建
        EntityBareJid groupJid = JidCreate.entityBareFrom(jid);
        //获取群管理对象
        MultiUserChatManager multiUserChatManager = MultiUserChatManager.getInstanceFor(connection);
        //通过群管理对象获取该群房间对象
        MultiUserChat multiUserChat = multiUserChatManager.getMultiUserChat(groupJid);       
        
        MucEnterConfiguration.Builder builder = multiUserChat.getEnterConfigurationBuilder(Resourcepart.from(nickName));
        //只获取最后99条历史记录
        builder.requestMaxCharsHistory(99);
        
        MucEnterConfiguration mucEnterConfiguration = builder.build();
        //加入群
        multiUserChat.join(mucEnterConfiguration);
        return multiUserChat;
    }
    
    /*销毁群聊房间*/
    public  MultiUserChat destoryMultiUserChat(String groupName) throws Exception {
        //群jid
        String jid = groupName + "@conference." + xmppDomain;
        //jid实体创建
        EntityBareJid groupJid = JidCreate.entityBareFrom(jid);
        //获取群管理对象
        MultiUserChatManager multiUserChatManager = MultiUserChatManager.getInstanceFor(connection);
        //通过群管理对象获取该群房间对象
        MultiUserChat multiUserChat = multiUserChatManager.getMultiUserChat(groupJid);
        //销毁群
        multiUserChat.destroy("destory room"+jid ,groupJid);
        return multiUserChat;
    }
 
    /**
     * 退出群聊
     * @param groupName
     * @throws XmppStringprepException
     */
    public void quitRoom(String groupName) throws Exception {
        String jid = groupName + "@conference." + xmppDomain;
        EntityBareJid groupJid = JidCreate.entityBareFrom(jid);
 
        MultiUserChatManager multiUserChatManager = MultiUserChatManager.getInstanceFor(connection);
        MultiUserChat multiUserChat = multiUserChatManager.getMultiUserChat(groupJid);
        //退出群
        multiUserChat.leave();
        
    }
    
    
    public static void main(String[] args) {
//    	SmarkUtil smark=new SmarkUtil("admin", "123456", "192.168.7.80", "192.168.7.80");
    	SmarkUtil smark=new SmarkUtil("test", "123456", "192.168.7.80", "192.168.7.80");

        
        /*
         *   <li>name -- the user's name.
 *      <li>first -- the user's first name.
 *      <li>last -- the user's last name.
 *      <li>email -- the user's email address.
 *      <li>city -- the user's city.
 *      <li>state -- the user's state.
 *      <li>zip -- the user's ZIP code.
 *      <li>phone -- the user's phone number.
 *      <li>url -- the user's website.
 *      <li>date -- the date the registration took place.
 *      <li>misc -- other miscellaneous information to associate with the account.
 *      <li>text -- textual information to associate with the account.
 *      <li>remove -- empty flag to remove account.
         * 
         * */
    	try {
    		 /*
    		  * 添加用户;*/
//    		    Map<String,String> detailsMap=new HashMap<String,String>();
//    	        detailsMap.put("name", "123");
//    	        detailsMap.put("email", "123@123"); 
//    	        detailsMap.put("phone", "1550");
//  			   smark.registerAccount("test3", "123456", detailsMap);
    		 
           
    		/*获取所有用户*/
    	    Set<String> allusers=smark.searchAllUsers();
    	    System.out.println( "所有用户："+allusers.toString());
    	    
    		/*获取所有群组*/
    		List<HostedRoom> rooms=smark.getHostedRoom();
    		Set<String> allrooms=new HashSet<String>();
    		for(HostedRoom room: rooms) {
    			allrooms.add(room.getName());
    		}
    		System.out.println( "所有群组："+allrooms.toString());
    		
    		/*创建群聊*/
//    		List<String> adminList=new ArrayList<String>();
//    		adminList.add("chenzhuo");
//    		adminList.add("liyiwei");
//    	smark.createChatRoom("t13", adminList , "admin");
    		
    		/*加入群聊*/
    		//加入后的，断开连接，退出群聊。前端依然要重新加入群聊 /
//     	      smark.joinMultiUserChat("t1", "test");
    		
    		/*销毁群聊  才能删除群聊 只有管理员账号才行*/
//            smark.destoryMultiUserChat("t1");
    		
			System.out.println("over");
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		
		}
    	
    	smark.close();
    }

}

