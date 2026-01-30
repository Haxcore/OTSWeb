package com.supcon.commonResource.util;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
 
import javax.ws.rs.core.Response;
 
import org.igniterealtime.restclient.RestApiClient;
import org.igniterealtime.restclient.entity.AuthenticationToken;
import org.igniterealtime.restclient.entity.MUCRoomEntities;
import org.igniterealtime.restclient.entity.MUCRoomEntity;
import org.igniterealtime.restclient.entity.ParticipantEntities;
import org.igniterealtime.restclient.entity.ParticipantEntity;
import org.igniterealtime.restclient.entity.UserEntities;
import org.igniterealtime.restclient.entity.UserEntity;

import com.alibaba.fastjson.JSONObject;
import com.supcon.commonResource.GlobalInfo;
 
/**
 * Purpose: 通过 Rest API 操作Openfire
 */
public class JavaOpenfireUtil {
	
//	private static String OpenFireServerHTTP="http"; 
//	private static String OpenFireServerIP="192.168.7.80";
//	private static int OpenFireServerPort=9090;
//	private static String OpenFireServerSecretKey="supcondcs1304@";    
	
	
	private static RestApiClient restApiClient =null;
	private static Map<String,String> openFireBaicConfig=null;
	private static String conference="@conference.";
	
	public static String getConference() {
		return conference;
	}
	
	public  static RestApiClient getRestApiClient() {

		if(restApiClient == null) {
			AuthenticationToken authenticationToken = new AuthenticationToken(getOpenfireBasicConfig().get("OpenFireServerSecretKey"));
			restApiClient = new RestApiClient(
					getOpenfireBasicConfig().get("OpenFireServerHTTP")+"://"+
							getOpenfireBasicConfig().get("OpenFireServerIP"), 
							Integer.parseInt(getOpenfireBasicConfig().get("OpenFireServerPort")), 
							authenticationToken);
		}
		return restApiClient;
	}
	
	
	@SuppressWarnings("unchecked")
	public static Map<String,String> getOpenfireBasicConfig(){

		if(openFireBaicConfig == null) {		
			openFireBaicConfig=new HashMap<String,String>();
			JSONObject config = GlobalInfo.getOpenFireInverseServer();
			if(config != null) {
				Object inverseObj =config.get("server");
				if(inverseObj != null) {
					openFireBaicConfig.put("OpenFireServerHTTP","http");
					openFireBaicConfig.put("OpenFireServerIP", ((Map<String,String>) inverseObj).get("serverip"));
					openFireBaicConfig.put("OpenFireServerPort", ((Map<String,String>) inverseObj).get("port"));
					openFireBaicConfig.put("OpenFireServerSecretKey", ((Map<String,String>) inverseObj).get("secretKey"));
				}

			}
		}
		return 	openFireBaicConfig;
	}
	
// for  test
// 	public static Map<String,String> getOpenfireBasicConfig(){
//
//		if(openFireBaicConfig == null) {		
//			openFireBaicConfig=new HashMap<String,String>();
//					openFireBaicConfig.put("OpenFireServerHTTP","http");
//					openFireBaicConfig.put("OpenFireServerIP","192.168.7.80");
//					openFireBaicConfig.put("OpenFireServerPort", "9090");
//					openFireBaicConfig.put("OpenFireServerSecretKey", "supcondcs1304@");
//		}
//		return 	openFireBaicConfig;
//	}
	
	
	public static  String getChatRoomByName(String roomName) {
		
		return roomName+conference+getOpenfireBasicConfig().get("OpenFireServerIP");
	}
	
    
    /**
     * Purpose: 创建用户
     * @author chenzhuo
     * @param restApiClient
     * @param username
     * @param name
     * @param email
     * @param password
     * @return boolean
     */
    public static boolean createUser(String username, String name, String email, String password) {
        boolean createSuccess = false;
        try {
        	
        	UserEntity  exEntity=getUserByUserName(username);
        	if(exEntity == null) {
        		UserEntity userEntity = new UserEntity(username, name, email, password);
        		Response response = getRestApiClient().createUser(userEntity);
        		if(response.getStatus() == 201) {
        			createSuccess = true;
        		}
        	}else {//人员存在则需要更新人员信息
        		createSuccess=udpateByUserName(exEntity,username,name,email,password);
           		
        	}
        } catch (Exception e) {
            e.printStackTrace();
        }
        return createSuccess;
    }
 
    /**
     * Purpose: 根据用户名称删除用户
     * @author chenzhuo
     * @param restApiClient
     * @param userName
     * @return
     * @return boolean
     */
    public static boolean deleteByUserName(String userName) {
        boolean deleteSuccess = false;
        try {
            UserEntity userEntity = getUserByUserName(userName);
            if(userEntity != null) {
                Response response = getRestApiClient().deleteUser(userName);
                if(response.getStatus() == 200) {
                	deleteSuccess = true;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return deleteSuccess;
    }
 
 
  
 
    /**
     * Purpose: 修改用户信息
     * @author chenzhuo
     * @param restApiClient
     * @param username
     * @param name
     * @param email
     * @param password
     * @return
     * @return boolean
     */
    public static boolean udpateByUserName(String username, String name, String email, String password) {
        boolean updateSuccess = false;
        try {
            UserEntity userEntity = getUserByUserName(username);
            if(userEntity != null) {
                userEntity.setName(name);
                userEntity.setEmail(email);
                userEntity.setPassword(password);
                Response response = getRestApiClient().updateUser(userEntity);
                if(response.getStatus() == 200) updateSuccess = true;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return updateSuccess;
    }
 
    public static boolean udpateByUserName(UserEntity userEntity ,String username, String name, String email, String password) {
        boolean updateSuccess = false;
        try {
             if(userEntity != null) {
                userEntity.setName(name);
                userEntity.setEmail(email);
                userEntity.setPassword(password);
                Response response = getRestApiClient().updateUser(userEntity);
                if(response.getStatus() == 200) updateSuccess = true;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return updateSuccess;
    }
    
    /**
     * Purpose: 根据用户名称获取用户
     * @author chenzhuo
     * @param restApiClient
     * @return
     * @return UserEntities
     */
    public static UserEntity getUserByUserName(String userName) {
        UserEntity userEntity = null;
        try {
            userEntity = getRestApiClient().getUser(userName);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return userEntity;
    }
 
    /**
     * Purpose: 获取所有用户
     * @author chenzhuo
     * @param restApiClient
     * @return
     * @return UserEntities
     */
    public static UserEntities getUsers() {
        UserEntities userEntities = null;
        try {
            userEntities = getRestApiClient().getUsers();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return userEntities;
    }
    
    
    /**
     * Purpose: 获取所有room
     * @author chenzhuo
     * @param restApiClient
     * @return
     * @return MUCRoomEntities
     */
    public static MUCRoomEntities getAllRooms() {
    	MUCRoomEntities mucroom = null;
        try {
        	mucroom =getRestApiClient().getChatRooms();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return mucroom;
    }
    
    
    /**
     * Purpose: 创建room
     * @author chenzhuo
     * @param restApiClient
     * @return
     * @return boolean
     */
    public static boolean createChatRoom(String naturalName, String roomName, String description) {
    	boolean createSuccess=false;
        try {
        	
        	MUCRoomEntity room = getChatRoomByRoomName(roomName);
        	if( room  == null) {
        		MUCRoomEntity chatRoom = new MUCRoomEntity(naturalName, roomName, description);
            	chatRoom.setCanChangeNickname(true);
            	chatRoom.setCanAnyoneDiscoverJID(true);
            	chatRoom.setCanOccupantsChangeSubject(true);
            	chatRoom.setCanOccupantsInvite(true);
            	chatRoom.setPublicRoom(true);
            	chatRoom.setLogEnabled(true); 
            	chatRoom.setPersistent(true);
            	chatRoom.setMaxUsers(5000);            	            	
             	
                Response response =  getRestApiClient().createChatRoom(chatRoom);
                if(response.getStatus() == 201) {
                	createSuccess = true;
                }
        	}       
            

        } catch (Exception e) {
            e.printStackTrace();
        }
        return createSuccess;
    }
    
    
    /**
     * Purpose: 根据roomname称获取room
     * @author chenzhuo
     * @param restApiClient
     * @return
     * @return MUCRoomEntities
     */
    public static MUCRoomEntity getChatRoomByRoomName(String roomName) {
    	MUCRoomEntity userEntity = null;
        try { 
        	userEntity=getRestApiClient().getChatRoom(roomName);
            
        } catch (Exception e) {
            e.printStackTrace();
        }
        return userEntity;
    }
    

    
    
    /**
     * Purpose: 修改rooom信息
     * @author chenzhuo
     * @param restApiClient
     * @param roomname
     * @param naturalName
     * @param description 
     * @return
     * @return boolean
     */
    public static boolean updateChatRoom(String roomname,  String naturalName,String description) {
        boolean updateSuccess = false;
        try {
            MUCRoomEntity userEntity = getChatRoomByRoomName(roomname);
            if(userEntity != null) {
                userEntity.setDescription(description);
                userEntity.setNaturalName(naturalName);
                Response response = getRestApiClient().updateChatRoom(userEntity);
                if(response.getStatus() == 200) {
                	updateSuccess = true;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return updateSuccess;
    }
    
 
    /**
     * Purpose: 根据room名称删除room(人员都不在线时，才能删除成功)
     * @author chenzhuo
     * @param restApiClient
     * @param roomName
     * @return
     * @return boolean
     */
    public static boolean deleteChatRoom(String roomName) {
        boolean deleteSuccess = false;
        try {
            MUCRoomEntity room = getChatRoomByRoomName(roomName);
            if(room != null) {

                Response response = getRestApiClient().deleteChatRoom(roomName);
                if(response.getStatus() == 200) {//当存在房间内存在学员是删除错误
                	deleteSuccess = true;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return deleteSuccess;
    }
    
    
    /**
     * Purpose: 根据room名称getChatRoomParticipants
     * @author chenzhuo
     * @param restApiClient
     * @param roomName
     * @return
     * @return ParticipantEntities
     */
    public static ParticipantEntities getChatRoomParticipants(String roomName) {
    	ParticipantEntities userEntity = null;
    	try {
     		// Get all participants from a specified chat room
    		userEntity= getRestApiClient().getChatRoomParticipants(roomName);
    	} catch (Exception e) {
    		e.printStackTrace();
    	}
    	return userEntity;
    }
    
    
    /**
     * Purpose: 根据room名称addRoomUser
     * @author chenzhuo
     * @param restApiClient
     * @param roomName
     * @return
     * @return boolean
     */
    public static boolean addRoomUser(String tags,String roomName,String userName) {
    	
    	String continueName=userName+"@"+getOpenfireBasicConfig().get("OpenFireServerIP");
    	
        boolean addSuccess = false;
        try {
        	// Add user with role "owner" to a chat room
        	Response response = null;
        	MUCRoomEntity room= getRestApiClient().getChatRoom(roomName);
        	if(room == null) {
        		return addSuccess;
        	}

        	if(tags.equals("owner")) {

        		List<String>  adminList=room.getOwners();
        		if(!adminList.contains(continueName)) {
        			response=getRestApiClient().addOwner(roomName, continueName);
        		}

        	}else  if(tags.equals("admin") || tags.equals(GlobalInfo.getAdminName())) {

        		List<String>  adminList=room.getAdmins();
        		if(!adminList.contains(continueName)) {
        			response=getRestApiClient().addAdmin(roomName, continueName);
        		}

        	}else  if(tags.equals("member")) {

        		List<String>  adminList=room.getMembers();
        		if(!adminList.contains(continueName)) {
        			response=getRestApiClient().addMember(roomName, continueName);
        		} 
        	}else {

        		List<String>  adminList=room.getMembers();
        		if(!adminList.contains(continueName)) {
        			response=getRestApiClient().addMember(roomName, continueName);
        		} 
        	}
        	
        	if(response != null && response.getStatus() == 201) {
        		addSuccess = true;
        	}
        } catch (Exception e) {
    		e.printStackTrace();
    	}
    	return addSuccess;
    }
    

    

    /**
     * Purpose: 根据room名称deleteRoomUser
     * @author chenzhuo
     * @param restApiClient
     * @param roomName
     * @return
     * @return boolean
     */
    public static boolean deleteRoomUser(String tags,String roomName,String userName) {
    	
    	String continueName=userName+"@"+getOpenfireBasicConfig().get("OpenFireServerIP");
    	
        boolean addSuccess = false;
        try {
        	// Add user with role "owner" to a chat room
        	Response response = null;
        	MUCRoomEntity room= getRestApiClient().getChatRoom(roomName);
        	if(room == null) {
        		return addSuccess;
        	}

        	if(tags.equals("owner")) {

        		List<String>  adminList=room.getOwners();
        		if(adminList.contains(continueName)) {
        			response=getRestApiClient().deleteOwner(roomName, continueName);
        		}

        	}else  if(tags.equals("admin") || tags.equals(GlobalInfo.getAdminName())) {

        		List<String>  adminList=room.getAdmins();
        		if(adminList.contains(continueName)) {
        			response=getRestApiClient().deleteAdmin(roomName, continueName);
        		}

        	}else  if(tags.equals("member")) {

        		List<String>  adminList=room.getMembers();
        		if(!adminList.contains(continueName)) {
        			response=getRestApiClient().deleteMember(roomName, continueName);
        		} 
        	}else {

        		List<String>  adminList=room.getMembers();
        		if(adminList.contains(continueName)) {
        			response=getRestApiClient().deleteMember(roomName, continueName);
        		} 
        	}
        	
        	if(response != null && response.getStatus() == 200) {
        		addSuccess = true;
        	}
        } catch (Exception e) {
    		e.printStackTrace();
    	}
    	return addSuccess;
    }    

 
    /**
     * Purpose: CRU
     * @author chenzhuo
     * @param args
     * @return void
     */
    public static void main(String[] args) {
 
        
        
        // Basic HTTP Authentication
//        AuthenticationToken authenticationToken = new AuthenticationToken("admin", "123");
        // 创建客户端
         String userName = "liyiwei";//+r.nextInt(100);
        
        // 创建用户
         boolean crateStatus = createUser( userName, "liyiwei1", "newUser@163.com", "123");
        if(crateStatus) {
        	 System.out.println("创建成功");
        }else {
            System.out.println("创建失败");
        }
        
        // 根据 username 查询
        UserEntity user = getUserByUserName( userName);
        if(user != null) {
            System.out.println("User UserName :" + user.getUsername());
            System.out.println("User Name :" + user.getName());
            System.out.println("User Password :" + user.getPassword());
            System.out.println("User E-Mail :" + user.getEmail());
        }   
        
        // 修改用户信息
//       boolean udpateStatus = udpateByUserName(userName, "newUserUpdate", "newUserUpdate@163.com", "123456");
//        if(udpateStatus) {
//        	System.out.println("更新成功");
//        }
//        else {
//        	System.out.println("更新失败");
//        }
 
     
        // 删除用户
//       boolean deleteStatus = deleteByUserName(userName);
//        if(deleteStatus) {
//        	System.out.println("删除成功");
//        }
//        else {
//        	System.out.println("删除失败");
//        }
        
        //创建room
//      boolean createSuccess=  createChatRoom("testRoomNuaal","testRoom","testRoomDEsc");
//      if(createSuccess) {
//    	  System.out.println("创建成功");
//      }
        
        //更新room
//        boolean updateSuccess=updateChatRoom("testRoom","testRoomNuaal2","testRoomDEsc222");
//        if(updateSuccess) {
//      	  System.out.println("更新成功");
//        }
        
       //查找房间
//        MUCRoomEntity roomEntity= getChatRoomByRoomName("testRoom");
//        if(roomEntity != null) {
//    		System.out.println(roomEntity.getRoomName()+","+roomEntity.getNaturalName()+","+roomEntity.getDescription());
//        }
        
        //删除room
//        boolean deleteSuccess=deleteChatRoom("天霸");
//        if(deleteSuccess) {
//      	  System.out.println("删除room成功");
//        }else {
//        	System.out.println("删除room失败");
//        }
        
        
        //添加人员到房间
//        boolean addSuccess=   addRoomUser("admin","testRoom","chenzhuo");
//        if(addSuccess) {
//     	  System.out.println("添加成员成功");
//       }
//        
//        //获取房间内的学员
//        ParticipantEntities participantEntities= getChatRoomParticipants("testRoom");
//        if(participantEntities != null && participantEntities.getParticipants() != null) {
//        	for(ParticipantEntity entity:participantEntities.getParticipants()) {
//        		System.out.println(entity.getJid()+","+entity.getAffiliation()+","+entity.getRole()+",");
//        	}
//        }        
        
        
        //获取所有房间列表
//        MUCRoomEntities mucRoomEntities= getAllRooms();
//        if(mucRoomEntities != null) {
//        	
//        	for(MUCRoomEntity room : mucRoomEntities.getMucRooms()) {
//        		System.out.println(room.getRoomName());
//        	}
//        	
//        }
        
        
    }
    
    
}