package com.supcon.trainPano.Service;

import java.io.File;
import java.io.IOException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Collectors;

import javax.servlet.http.HttpServletRequest;

import org.apache.maven.shared.utils.StringUtils;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.google.protobuf.ByteString;
import com.grpc.server.ServerRequest;
import com.grpc.server.ServerResponse;
import com.grpc.server.SimGrpcServerGrpc;
import com.grpc.server.SimGrpcServerGrpc.SimGrpcServerBlockingStub;
import com.grpc.server.SimGrpcServerGrpc.SimGrpcServerStub;
import com.grpc.server.batchServerRequest;
import com.grpc.server.batchServerResponse;
import com.supcon.Mediator.IMediator;
import com.supcon.authorityObj.Entity.Authority;
import com.supcon.commonResource.CommonHelper;
import com.supcon.commonResource.GlobalInfo;
import com.supcon.commonResource.LangHelper;
import com.supcon.commonResource.OperResult;
import com.supcon.commonResource.TableHelper;
import com.supcon.commonResource.Dao.Impl.BaseDaoNoGenericsImp;
import com.supcon.commonResource.Entity.GlobleCodeMsg;
import com.supcon.commonResource.Entity.enumClass.FileDirectory_Enum;
import com.supcon.commonResource.util.DistributionBaseMgr;
import com.supcon.commonResource.util.RedisStringUtil;
import com.supcon.organizeEntity.Employee;
import com.supcon.trainPano.Entity.PanoAlarm;
import com.supcon.trainPano.Websocket.SiteStationManagedChannelManage;
import com.supcon.trainPano.Websocket.SiteStationWsSessionManager;
import com.supcon.trainWeb.Dao.PanoNodeDao;
import com.supcon.trainWeb.Dao.PanoSceneDao;
import com.supcon.trainWeb.Dao.PanoramicTrainDao;
import com.supcon.trainWeb.Entity.Course;
import com.supcon.trainWeb.Entity.PanoNode;
import com.supcon.trainWeb.Entity.PanoScene;
import com.supcon.trainWeb.Entity.PanoTrainRepository;
import com.supcon.trainWeb.Entity.PanoramicTrain;
import com.supcon.trainWeb.Entity.PanoramicTrainAnswer;
import com.supcon.trainWeb.Entity.TrainState;
import com.supcon.trainWeb.Entity.enumClass.TrainAuthorityCode;

import io.grpc.ConnectivityState;
import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import io.grpc.stub.StreamObserver;

/**
 * 全景实训service
 * @author lijiaxin
 * @date 2023年2月14日
 *
 */
@Service
public class PanoStationService {

	@Autowired
	public BaseDaoNoGenericsImp dao;
	
	private final Logger logger = LoggerFactory.getLogger(PanoStationService.class);
	
	// 创建线程池
	private final ExecutorService threadPool = Executors.newFixedThreadPool(10); 
	
	@Autowired
	private RedisStringUtil redis;
	
	/**获取当前设备位号
	 * @return
	 */
	public JSONObject handleRpcServerAsyn() {
		
		CountDownLatch countDownLatch = new CountDownLatch(1);
		
		ManagedChannel channel = ManagedChannelBuilder.forAddress("127.0.0.1",33333)
			    .usePlaintext()
			    .build();
		
		// 检查连接状态
		ConnectivityState currentState = channel.getState(true);
		System.out.println("Current state: " + currentState);

		// 注册连接状态监听器
		channel.notifyWhenStateChanged(currentState, () -> {
		    ConnectivityState newState = channel.getState(true);
		    System.out.println("Connection state changed: " + newState);
		});
		
		SimGrpcServerStub stub = SimGrpcServerGrpc.newStub(channel);
		
		final JSONArray resAry=new JSONArray();
		
		JSONObject respon=new JSONObject();
		
		JSONArray ary = new JSONArray();
		
		ary.add("VX30303.cv");
		//ary.add("VI30306.STATUS");
		ary.add("VX30303.OP");
		
		System.out.println(ary.toJSONString());
	 
		JSONObject root = new JSONObject();
		
		root.put("subTagList", ary);
		
		root.put("ip", "127.0.0.1");
		
		root.put("port", 51000);
		
		ServerRequest req=ServerRequest.newBuilder().
			setCmdType(ByteString.copyFromUtf8("readots")).
			setStrValue(ByteString.copyFromUtf8(root.toJSONString())).
			setValueType(3).
			setTaskID(ByteString.copyFromUtf8(UUID.randomUUID().toString())).build();
		
		
		// 创建一个 StreamObserver 对象，用于处理服务器发送的响应
		StreamObserver<ServerResponse> responseObserver = new StreamObserver<ServerResponse>() {
		    @Override
		    public void onNext(ServerResponse response) {
		        // 处理服务器发送的响应
		        System.out.println("Received response11: " + response);
		        JSONArray res=JSONArray.parseArray(response.getStrValue().toStringUtf8());
		        
		        resAry.addAll(res);
		        
		        respon.put("values",resAry);
		        countDownLatch.countDown();
		    }

		    @Override
		    public void onError(Throwable t) {
		        // 处理发生的错误
		        System.err.println("Error occurred: " + t);
		        countDownLatch.countDown();
		    } 

		    @Override
		    public void onCompleted() {
		        // 处理流完成的情况
		        System.out.println("Stream completed");
		        countDownLatch.countDown();
		    }
		    
		};

		// 创建一个 StreamObserver 对象，用于处理客户端发送的请求
		StreamObserver<ServerRequest> requestObserver = stub.request(responseObserver);

		// 向服务器发送一些请求
		requestObserver.onNext(req);
		
		// 完成请求发送，等待服务器响应
		requestObserver.onCompleted();

		try {
	            // 开始等待，如果服务端处理完成，那么responseObserver的onCompleted方法会在另一个线程被执行，
	            // 那里会执行countDownLatch的countDown方法，一但countDown被执行，下面的await就执行完毕了，
	            // await的超时时间设置为2秒
	            countDownLatch.await(2, TimeUnit.MINUTES);
	            
        } catch (InterruptedException e) {
            
        }
		channel.shutdownNow();
		System.out.println(resAry.toJSONString());
		
		return respon;
	}
	//订阅位号
	public ManagedChannel executeRPCSubscribe(JSONObject param, ManagedChannel channel) {
		
        // 订阅指定OTS服务
		CountDownLatch countDownLatch = new CountDownLatch(1);
		
		SimGrpcServerStub stub = SimGrpcServerGrpc.newStub(channel);
		
		JSONObject respon=new JSONObject();
		respon.put("ip", "127.0.0.1");
		respon.put("port", 51000);
		respon.put("subTagList", param.getJSONArray(("subTagList")));
		ServerRequest.Builder req=ServerRequest.newBuilder().
			setCmdType(ByteString.copyFromUtf8("readots")).
			setStrValue(ByteString.copyFromUtf8(respon.toJSONString())).
			setValueType(3).
			setTaskID(ByteString.copyFromUtf8(UUID.randomUUID().toString()));
		
		batchServerRequest.Builder builder = batchServerRequest.newBuilder();
		builder.addRequests(req);
		// 创建一个 StreamObserver 对象，用于处理服务器发送的响应
		StreamObserver<batchServerResponse> responseObserver = new StreamObserver<batchServerResponse>() {
		    @Override
		    public void onNext(batchServerResponse response) {
		        //如果有订阅则向外推送
		        try {
		        	List<ServerResponse> res= response.getResponsesList();
		        	
		        	for (ServerResponse respon : res) {
		        		
		        		SiteStationWsSessionManager.sendInfo(param.getString("id"), respon.getStrValue().toStringUtf8());
					}
				} catch (IOException e) {
					
					e.printStackTrace();
				}
		    }

		    @Override
		    public void onError(Throwable t) {
		        // 处理发生的错误
		        System.err.println("Error occurred: " + t);
		        countDownLatch.countDown();
		    } 

		    @Override
		    public void onCompleted() {
		        // 处理流完成的情况
		        System.out.println("Stream completed");
		        countDownLatch.countDown();
		    }
		    
		};
		StreamObserver<batchServerRequest> request=stub.batchRequest(responseObserver);

		// 向服务器发送一些请求
		request.onNext(builder.build());
		
//		// 检查连接状态
//		ConnectivityState currentState = channel.getState(false);
//
//		// 注册连接状态监听器
//		channel.notifyWhenStateChanged(currentState, () -> {
//		    ConnectivityState newState = channel.getState(false);
//		    if(newState.equals(ConnectivityState.SHUTDOWN)) {
//		    	responseObserver.onCompleted();
//		    }
//		});
		
		return channel;
	}
	//订阅位号列表
	public ManagedChannel executeRPCSubscribeTagList(JSONObject param, ManagedChannel channel) {
		
        // 订阅指定OTS服务
		CountDownLatch countDownLatch = new CountDownLatch(1);
		
		SimGrpcServerStub stub = SimGrpcServerGrpc.newStub(channel);
		JSONObject json=new JSONObject();
		json.put("port", 51000);
		json.put("ip", "127.0.0.1");
		
		ServerRequest.Builder req=ServerRequest.newBuilder().
			setCmdType(ByteString.copyFromUtf8("readOtsTagList")).
			setStrValue(ByteString.copyFromUtf8(json.toJSONString())).
			setValueType(3).
			setTaskID(ByteString.copyFromUtf8(UUID.randomUUID().toString()));
		
		batchServerRequest.Builder builder = batchServerRequest.newBuilder();
		builder.addRequests(req);
		// 创建一个 StreamObserver 对象，用于处理客户端发送的请求
		final AtomicReference<StreamObserver<batchServerResponse>> requestObserverRef = new AtomicReference<>(null);
		// 创建一个 StreamObserver 对象，用于处理服务器发送的响应
		StreamObserver<batchServerResponse> responseObserver = new StreamObserver<batchServerResponse>() {
		    @Override
		    public void onNext(batchServerResponse response) {
		        try {
		        	//OTS主机IP作为key值,加入缓存
		        	List<ServerResponse> res= response.getResponsesList();
	        		for (ServerResponse respon : res) {
		        		redis.set("OTS_KEY_list_"+param.getString("id"), respon.getStrValue().toStringUtf8());
			        	//直接返回给前端
			        	JSONObject json=new JSONObject();
			        	json.put("strValue", respon.getStrValue().toStringUtf8());
			        	json.put("type", "getTagList");
						SiteStationWsSessionManager.sendInfo(param.getString("id"), json.toJSONString());
	        		}
				} catch (IOException e) {
					logger.error(e.getMessage());
				}
		        //返回
		    }

		    @Override
		    public void onError(Throwable t) {
		        // 处理发生的错误
		        System.err.println("Error occurred: " + t);
		        countDownLatch.countDown();
		    } 

		    @Override
		    public void onCompleted() {
		        // 处理流完成的情况
		        System.out.println("Stream completed");
		        
		        countDownLatch.countDown();
		    }
		};
		// 创建一个 StreamObserver 对象，用于处理客户端发送的请求
		StreamObserver<batchServerRequest> request=stub.batchRequest(responseObserver);
		
		requestObserverRef.set(responseObserver);
		// 向服务器发送一些请求
		request.onNext(builder.build());
		
		

		
		return channel;
	}
	//位号写值
	public JSONObject executeRPCWriteTag(JSONObject param) {
		
		CountDownLatch countDownLatch = new CountDownLatch(1);
		
		ManagedChannel channel=SiteStationManagedChannelManage.createManagedChannel(param.getString("ip"), 33333,"OTSHost_"+param.getString("ip"));
		
		SimGrpcServerStub stub = SimGrpcServerGrpc.newStub(channel);
	
		param.put("port", 51000);
		param.put("ip", "127.0.0.1");
		
		ServerRequest.Builder req=ServerRequest.newBuilder().
			setCmdType(ByteString.copyFromUtf8("writeToOts")).
			setStrValue(ByteString.copyFromUtf8(param.toJSONString())).
			setValueType(3).
			setTaskID(ByteString.copyFromUtf8(UUID.randomUUID().toString()));
		
		batchServerRequest.Builder builder = batchServerRequest.newBuilder();
		builder.addRequests(req);
		// 创建一个 StreamObserver 对象，用于处理服务器发送的响应
		StreamObserver<batchServerResponse> responseObserver = new StreamObserver<batchServerResponse>() {
		    @Override
		    public void onNext(batchServerResponse response) {
		        //OTS主机IP作为key值
		    	List<ServerResponse> res= response.getResponsesList();
        		for (ServerResponse respon : res) {
        			logger.info(respon.getStrValue().toStringUtf8());
     		        countDownLatch.countDown();
     		        break;
        		}
		    }
		    @Override
		    public void onError(Throwable t) {
		        // 处理发生的错误
		        System.err.println("Error occurred: " + t);
		        countDownLatch.countDown();
		    } 

		    @Override
		    public void onCompleted() {
		        // 处理流完成的情况
		        System.out.println("Stream completed");
		        countDownLatch.countDown();
		    }
		};
		// 创建一个 StreamObserver 对象，用于处理客户端发送的请求
		StreamObserver<batchServerRequest> request=stub.batchRequest(responseObserver);

		// 向服务器发送一些请求
		request.onNext(builder.build());
		
		try {
            // 开始等待，如果服务端处理完成，那么responseObserver的onCompleted方法会在另一个线程被执行，
            // 那里会执行countDownLatch的countDown方法，一但countDown被执行，下面的await就执行完毕了，
            // await的超时时间设置为2秒
            countDownLatch.await(20, TimeUnit.SECONDS);
            
	    } catch (InterruptedException e) {
	        
	    }
		return param;
	}
	//订阅位号列表
	public void stopRPCSubscribe(JSONObject param) {
		
        // 订阅指定OTS服务
		CountDownLatch countDownLatch = new CountDownLatch(1);
		
		ManagedChannel channel = ManagedChannelBuilder.forAddress("127.0.0.1",33333)
			    .usePlaintext()
			    .build();
		
		SimGrpcServerStub stub = SimGrpcServerGrpc.newStub(channel);
	
		JSONObject root = new JSONObject();
		
		root.put("ip", "127.0.0.1");
		
		root.put("port", 51000);
		
		ServerRequest req=ServerRequest.newBuilder().
			setCmdType(ByteString.copyFromUtf8("StopProcess")).
			setStrValue(ByteString.copyFromUtf8(root.toJSONString())).
			setValueType(3).
			setTaskID(ByteString.copyFromUtf8(UUID.randomUUID().toString())).build();
		
		
		// 创建一个 StreamObserver 对象，用于处理服务器发送的响应
		StreamObserver<ServerResponse> responseObserver = new StreamObserver<ServerResponse>() {
		    @Override
		    public void onNext(ServerResponse response) {
		        //OTS主机IP作为key值
		        redis.set("OTS_KEY_list_"+"127.0.0.1", response.getStrValue().toStringUtf8());
		        //不进行循环推送直到有一方订阅
		    }

		    @Override
		    public void onError(Throwable t) {
		        // 处理发生的错误
		        System.err.println("Error occurred: " + t);
		        countDownLatch.countDown();
		    } 

		    @Override
		    public void onCompleted() {
		        // 处理流完成的情况
		        System.out.println("Stream completed");
		        countDownLatch.countDown();
		    }
		};

		// 创建一个 StreamObserver 对象，用于处理客户端发送的请求
		StreamObserver<ServerRequest> requestObserver = stub.request(responseObserver);

		// 向服务器发送一些请求
		requestObserver.onNext(req);
		
		// 完成请求发送，等待服务器响应
		requestObserver.onCompleted();
	}
	
	public JSONObject getOTSTags(Map<String,String> param) {
		
		String tags=redis.get("OTS_KEY_list_"+param.get("hostip"));
		
		JSONObject ts=JSONObject.parseObject(tags);
		
		return ts;
	}
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject addAlarm(PanoAlarm panoAlarm) {
		
		JSONObject res=new JSONObject();
		
		dao.save(panoAlarm);
		
		return res;
	}
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject updateAlarm(PanoAlarm panoAlarm) {
		
		JSONObject res=new JSONObject();
		
		dao.saveOrUpdate(panoAlarm);
		
		return res;
	}
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject queryAlarm(String id) {
		
		List<PanoAlarm> alarms=dao.findByHQL(dao.getSession(),"from PanoAlarm where panoid=?0", PanoAlarm.class,id);
		
		JSONObject respon=new JSONObject();
		
		respon.put("alarms", alarms);
		
		return respon;
	}
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject deleteAlarm(JSONArray param) {
		
		for (Object object : param) {
			PanoAlarm alarm=dao.findById(object.toString(),PanoAlarm.class );
			if(alarm!=null) {
				dao.delete(alarm);
			}
		}
		return new JSONObject();
	}
}
