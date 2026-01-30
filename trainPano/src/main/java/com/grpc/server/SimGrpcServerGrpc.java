package com.grpc.server;

import static io.grpc.MethodDescriptor.generateFullMethodName;
import static io.grpc.stub.ClientCalls.asyncBidiStreamingCall;
import static io.grpc.stub.ClientCalls.asyncClientStreamingCall;
import static io.grpc.stub.ClientCalls.asyncServerStreamingCall;
import static io.grpc.stub.ClientCalls.asyncUnaryCall;
import static io.grpc.stub.ClientCalls.blockingServerStreamingCall;
import static io.grpc.stub.ClientCalls.blockingUnaryCall;
import static io.grpc.stub.ClientCalls.futureUnaryCall;
import static io.grpc.stub.ServerCalls.asyncBidiStreamingCall;
import static io.grpc.stub.ServerCalls.asyncClientStreamingCall;
import static io.grpc.stub.ServerCalls.asyncServerStreamingCall;
import static io.grpc.stub.ServerCalls.asyncUnaryCall;
import static io.grpc.stub.ServerCalls.asyncUnimplementedStreamingCall;
import static io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall;

/**
 * <pre>
 * The greeting service definition.
 * </pre>
 */
@javax.annotation.Generated(
    value = "by gRPC proto compiler (version 1.34.1)",
    comments = "Source: SimGrpcServer.proto")
public final class SimGrpcServerGrpc {

  private SimGrpcServerGrpc() {}

  public static final String SERVICE_NAME = "SimGrpcServer.SimGrpcServer";

  // Static method descriptors that strictly reflect the proto.
  private static volatile io.grpc.MethodDescriptor<com.grpc.server.ServerRequest,
      com.grpc.server.ServerResponse> getRequestMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "request",
      requestType = com.grpc.server.ServerRequest.class,
      responseType = com.grpc.server.ServerResponse.class,
      methodType = io.grpc.MethodDescriptor.MethodType.BIDI_STREAMING)
  public static io.grpc.MethodDescriptor<com.grpc.server.ServerRequest,
      com.grpc.server.ServerResponse> getRequestMethod() {
    io.grpc.MethodDescriptor<com.grpc.server.ServerRequest, com.grpc.server.ServerResponse> getRequestMethod;
    if ((getRequestMethod = SimGrpcServerGrpc.getRequestMethod) == null) {
      synchronized (SimGrpcServerGrpc.class) {
        if ((getRequestMethod = SimGrpcServerGrpc.getRequestMethod) == null) {
          SimGrpcServerGrpc.getRequestMethod = getRequestMethod =
              io.grpc.MethodDescriptor.<com.grpc.server.ServerRequest, com.grpc.server.ServerResponse>newBuilder()
              .setType(io.grpc.MethodDescriptor.MethodType.BIDI_STREAMING)
              .setFullMethodName(generateFullMethodName(SERVICE_NAME, "request"))
              .setSampledToLocalTracing(true)
              .setRequestMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  com.grpc.server.ServerRequest.getDefaultInstance()))
              .setResponseMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  com.grpc.server.ServerResponse.getDefaultInstance()))
              .setSchemaDescriptor(new SimGrpcServerMethodDescriptorSupplier("request"))
              .build();
        }
      }
    }
    return getRequestMethod;
  }

  private static volatile io.grpc.MethodDescriptor<com.grpc.server.batchServerRequest,
      com.grpc.server.batchServerResponse> getBatchRequestMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "batchRequest",
      requestType = com.grpc.server.batchServerRequest.class,
      responseType = com.grpc.server.batchServerResponse.class,
      methodType = io.grpc.MethodDescriptor.MethodType.BIDI_STREAMING)
  public static io.grpc.MethodDescriptor<com.grpc.server.batchServerRequest,
      com.grpc.server.batchServerResponse> getBatchRequestMethod() {
    io.grpc.MethodDescriptor<com.grpc.server.batchServerRequest, com.grpc.server.batchServerResponse> getBatchRequestMethod;
    if ((getBatchRequestMethod = SimGrpcServerGrpc.getBatchRequestMethod) == null) {
      synchronized (SimGrpcServerGrpc.class) {
        if ((getBatchRequestMethod = SimGrpcServerGrpc.getBatchRequestMethod) == null) {
          SimGrpcServerGrpc.getBatchRequestMethod = getBatchRequestMethod =
              io.grpc.MethodDescriptor.<com.grpc.server.batchServerRequest, com.grpc.server.batchServerResponse>newBuilder()
              .setType(io.grpc.MethodDescriptor.MethodType.BIDI_STREAMING)
              .setFullMethodName(generateFullMethodName(SERVICE_NAME, "batchRequest"))
              .setSampledToLocalTracing(true)
              .setRequestMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  com.grpc.server.batchServerRequest.getDefaultInstance()))
              .setResponseMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  com.grpc.server.batchServerResponse.getDefaultInstance()))
              .setSchemaDescriptor(new SimGrpcServerMethodDescriptorSupplier("batchRequest"))
              .build();
        }
      }
    }
    return getBatchRequestMethod;
  }

  private static volatile io.grpc.MethodDescriptor<com.grpc.server.NWParam,
      com.grpc.server.NetworkResponse> getNetworkMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "network",
      requestType = com.grpc.server.NWParam.class,
      responseType = com.grpc.server.NetworkResponse.class,
      methodType = io.grpc.MethodDescriptor.MethodType.BIDI_STREAMING)
  public static io.grpc.MethodDescriptor<com.grpc.server.NWParam,
      com.grpc.server.NetworkResponse> getNetworkMethod() {
    io.grpc.MethodDescriptor<com.grpc.server.NWParam, com.grpc.server.NetworkResponse> getNetworkMethod;
    if ((getNetworkMethod = SimGrpcServerGrpc.getNetworkMethod) == null) {
      synchronized (SimGrpcServerGrpc.class) {
        if ((getNetworkMethod = SimGrpcServerGrpc.getNetworkMethod) == null) {
          SimGrpcServerGrpc.getNetworkMethod = getNetworkMethod =
              io.grpc.MethodDescriptor.<com.grpc.server.NWParam, com.grpc.server.NetworkResponse>newBuilder()
              .setType(io.grpc.MethodDescriptor.MethodType.BIDI_STREAMING)
              .setFullMethodName(generateFullMethodName(SERVICE_NAME, "network"))
              .setSampledToLocalTracing(true)
              .setRequestMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  com.grpc.server.NWParam.getDefaultInstance()))
              .setResponseMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  com.grpc.server.NetworkResponse.getDefaultInstance()))
              .setSchemaDescriptor(new SimGrpcServerMethodDescriptorSupplier("network"))
              .build();
        }
      }
    }
    return getNetworkMethod;
  }

  private static volatile io.grpc.MethodDescriptor<com.grpc.server.KNNParam,
      com.grpc.server.KNNParamResponse> getKnnMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "knn",
      requestType = com.grpc.server.KNNParam.class,
      responseType = com.grpc.server.KNNParamResponse.class,
      methodType = io.grpc.MethodDescriptor.MethodType.BIDI_STREAMING)
  public static io.grpc.MethodDescriptor<com.grpc.server.KNNParam,
      com.grpc.server.KNNParamResponse> getKnnMethod() {
    io.grpc.MethodDescriptor<com.grpc.server.KNNParam, com.grpc.server.KNNParamResponse> getKnnMethod;
    if ((getKnnMethod = SimGrpcServerGrpc.getKnnMethod) == null) {
      synchronized (SimGrpcServerGrpc.class) {
        if ((getKnnMethod = SimGrpcServerGrpc.getKnnMethod) == null) {
          SimGrpcServerGrpc.getKnnMethod = getKnnMethod =
              io.grpc.MethodDescriptor.<com.grpc.server.KNNParam, com.grpc.server.KNNParamResponse>newBuilder()
              .setType(io.grpc.MethodDescriptor.MethodType.BIDI_STREAMING)
              .setFullMethodName(generateFullMethodName(SERVICE_NAME, "knn"))
              .setSampledToLocalTracing(true)
              .setRequestMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  com.grpc.server.KNNParam.getDefaultInstance()))
              .setResponseMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  com.grpc.server.KNNParamResponse.getDefaultInstance()))
              .setSchemaDescriptor(new SimGrpcServerMethodDescriptorSupplier("knn"))
              .build();
        }
      }
    }
    return getKnnMethod;
  }

  private static volatile io.grpc.MethodDescriptor<com.grpc.server.HeatData,
      com.grpc.server.HeatData> getHeatMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "heat",
      requestType = com.grpc.server.HeatData.class,
      responseType = com.grpc.server.HeatData.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<com.grpc.server.HeatData,
      com.grpc.server.HeatData> getHeatMethod() {
    io.grpc.MethodDescriptor<com.grpc.server.HeatData, com.grpc.server.HeatData> getHeatMethod;
    if ((getHeatMethod = SimGrpcServerGrpc.getHeatMethod) == null) {
      synchronized (SimGrpcServerGrpc.class) {
        if ((getHeatMethod = SimGrpcServerGrpc.getHeatMethod) == null) {
          SimGrpcServerGrpc.getHeatMethod = getHeatMethod =
              io.grpc.MethodDescriptor.<com.grpc.server.HeatData, com.grpc.server.HeatData>newBuilder()
              .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(generateFullMethodName(SERVICE_NAME, "heat"))
              .setSampledToLocalTracing(true)
              .setRequestMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  com.grpc.server.HeatData.getDefaultInstance()))
              .setResponseMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  com.grpc.server.HeatData.getDefaultInstance()))
              .setSchemaDescriptor(new SimGrpcServerMethodDescriptorSupplier("heat"))
              .build();
        }
      }
    }
    return getHeatMethod;
  }

  private static volatile io.grpc.MethodDescriptor<com.grpc.server.TagArray,
      com.grpc.server.Res> getVfRealDataMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "vfRealData",
      requestType = com.grpc.server.TagArray.class,
      responseType = com.grpc.server.Res.class,
      methodType = io.grpc.MethodDescriptor.MethodType.BIDI_STREAMING)
  public static io.grpc.MethodDescriptor<com.grpc.server.TagArray,
      com.grpc.server.Res> getVfRealDataMethod() {
    io.grpc.MethodDescriptor<com.grpc.server.TagArray, com.grpc.server.Res> getVfRealDataMethod;
    if ((getVfRealDataMethod = SimGrpcServerGrpc.getVfRealDataMethod) == null) {
      synchronized (SimGrpcServerGrpc.class) {
        if ((getVfRealDataMethod = SimGrpcServerGrpc.getVfRealDataMethod) == null) {
          SimGrpcServerGrpc.getVfRealDataMethod = getVfRealDataMethod =
              io.grpc.MethodDescriptor.<com.grpc.server.TagArray, com.grpc.server.Res>newBuilder()
              .setType(io.grpc.MethodDescriptor.MethodType.BIDI_STREAMING)
              .setFullMethodName(generateFullMethodName(SERVICE_NAME, "vfRealData"))
              .setSampledToLocalTracing(true)
              .setRequestMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  com.grpc.server.TagArray.getDefaultInstance()))
              .setResponseMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  com.grpc.server.Res.getDefaultInstance()))
              .setSchemaDescriptor(new SimGrpcServerMethodDescriptorSupplier("vfRealData"))
              .build();
        }
      }
    }
    return getVfRealDataMethod;
  }

  private static volatile io.grpc.MethodDescriptor<com.grpc.server.ResID,
      com.grpc.server.Response> getStopReadVFRealDataMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "stopReadVFRealData",
      requestType = com.grpc.server.ResID.class,
      responseType = com.grpc.server.Response.class,
      methodType = io.grpc.MethodDescriptor.MethodType.BIDI_STREAMING)
  public static io.grpc.MethodDescriptor<com.grpc.server.ResID,
      com.grpc.server.Response> getStopReadVFRealDataMethod() {
    io.grpc.MethodDescriptor<com.grpc.server.ResID, com.grpc.server.Response> getStopReadVFRealDataMethod;
    if ((getStopReadVFRealDataMethod = SimGrpcServerGrpc.getStopReadVFRealDataMethod) == null) {
      synchronized (SimGrpcServerGrpc.class) {
        if ((getStopReadVFRealDataMethod = SimGrpcServerGrpc.getStopReadVFRealDataMethod) == null) {
          SimGrpcServerGrpc.getStopReadVFRealDataMethod = getStopReadVFRealDataMethod =
              io.grpc.MethodDescriptor.<com.grpc.server.ResID, com.grpc.server.Response>newBuilder()
              .setType(io.grpc.MethodDescriptor.MethodType.BIDI_STREAMING)
              .setFullMethodName(generateFullMethodName(SERVICE_NAME, "stopReadVFRealData"))
              .setSampledToLocalTracing(true)
              .setRequestMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  com.grpc.server.ResID.getDefaultInstance()))
              .setResponseMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  com.grpc.server.Response.getDefaultInstance()))
              .setSchemaDescriptor(new SimGrpcServerMethodDescriptorSupplier("stopReadVFRealData"))
              .build();
        }
      }
    }
    return getStopReadVFRealDataMethod;
  }

  private static volatile io.grpc.MethodDescriptor<com.grpc.server.HistoryTagArray,
      com.grpc.server.HisTagsValues> getVfHistoryDataMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "vfHistoryData",
      requestType = com.grpc.server.HistoryTagArray.class,
      responseType = com.grpc.server.HisTagsValues.class,
      methodType = io.grpc.MethodDescriptor.MethodType.BIDI_STREAMING)
  public static io.grpc.MethodDescriptor<com.grpc.server.HistoryTagArray,
      com.grpc.server.HisTagsValues> getVfHistoryDataMethod() {
    io.grpc.MethodDescriptor<com.grpc.server.HistoryTagArray, com.grpc.server.HisTagsValues> getVfHistoryDataMethod;
    if ((getVfHistoryDataMethod = SimGrpcServerGrpc.getVfHistoryDataMethod) == null) {
      synchronized (SimGrpcServerGrpc.class) {
        if ((getVfHistoryDataMethod = SimGrpcServerGrpc.getVfHistoryDataMethod) == null) {
          SimGrpcServerGrpc.getVfHistoryDataMethod = getVfHistoryDataMethod =
              io.grpc.MethodDescriptor.<com.grpc.server.HistoryTagArray, com.grpc.server.HisTagsValues>newBuilder()
              .setType(io.grpc.MethodDescriptor.MethodType.BIDI_STREAMING)
              .setFullMethodName(generateFullMethodName(SERVICE_NAME, "vfHistoryData"))
              .setSampledToLocalTracing(true)
              .setRequestMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  com.grpc.server.HistoryTagArray.getDefaultInstance()))
              .setResponseMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  com.grpc.server.HisTagsValues.getDefaultInstance()))
              .setSchemaDescriptor(new SimGrpcServerMethodDescriptorSupplier("vfHistoryData"))
              .build();
        }
      }
    }
    return getVfHistoryDataMethod;
  }

  private static volatile io.grpc.MethodDescriptor<com.grpc.server.ComputeCVParam,
      com.grpc.server.ComputeCVResult> getComputeCVMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "computeCV",
      requestType = com.grpc.server.ComputeCVParam.class,
      responseType = com.grpc.server.ComputeCVResult.class,
      methodType = io.grpc.MethodDescriptor.MethodType.BIDI_STREAMING)
  public static io.grpc.MethodDescriptor<com.grpc.server.ComputeCVParam,
      com.grpc.server.ComputeCVResult> getComputeCVMethod() {
    io.grpc.MethodDescriptor<com.grpc.server.ComputeCVParam, com.grpc.server.ComputeCVResult> getComputeCVMethod;
    if ((getComputeCVMethod = SimGrpcServerGrpc.getComputeCVMethod) == null) {
      synchronized (SimGrpcServerGrpc.class) {
        if ((getComputeCVMethod = SimGrpcServerGrpc.getComputeCVMethod) == null) {
          SimGrpcServerGrpc.getComputeCVMethod = getComputeCVMethod =
              io.grpc.MethodDescriptor.<com.grpc.server.ComputeCVParam, com.grpc.server.ComputeCVResult>newBuilder()
              .setType(io.grpc.MethodDescriptor.MethodType.BIDI_STREAMING)
              .setFullMethodName(generateFullMethodName(SERVICE_NAME, "computeCV"))
              .setSampledToLocalTracing(true)
              .setRequestMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  com.grpc.server.ComputeCVParam.getDefaultInstance()))
              .setResponseMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  com.grpc.server.ComputeCVResult.getDefaultInstance()))
              .setSchemaDescriptor(new SimGrpcServerMethodDescriptorSupplier("computeCV"))
              .build();
        }
      }
    }
    return getComputeCVMethod;
  }

  private static volatile io.grpc.MethodDescriptor<com.grpc.server.ComputeUAParam,
      com.grpc.server.ComputeUAResult> getComputeUAMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "computeUA",
      requestType = com.grpc.server.ComputeUAParam.class,
      responseType = com.grpc.server.ComputeUAResult.class,
      methodType = io.grpc.MethodDescriptor.MethodType.BIDI_STREAMING)
  public static io.grpc.MethodDescriptor<com.grpc.server.ComputeUAParam,
      com.grpc.server.ComputeUAResult> getComputeUAMethod() {
    io.grpc.MethodDescriptor<com.grpc.server.ComputeUAParam, com.grpc.server.ComputeUAResult> getComputeUAMethod;
    if ((getComputeUAMethod = SimGrpcServerGrpc.getComputeUAMethod) == null) {
      synchronized (SimGrpcServerGrpc.class) {
        if ((getComputeUAMethod = SimGrpcServerGrpc.getComputeUAMethod) == null) {
          SimGrpcServerGrpc.getComputeUAMethod = getComputeUAMethod =
              io.grpc.MethodDescriptor.<com.grpc.server.ComputeUAParam, com.grpc.server.ComputeUAResult>newBuilder()
              .setType(io.grpc.MethodDescriptor.MethodType.BIDI_STREAMING)
              .setFullMethodName(generateFullMethodName(SERVICE_NAME, "computeUA"))
              .setSampledToLocalTracing(true)
              .setRequestMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  com.grpc.server.ComputeUAParam.getDefaultInstance()))
              .setResponseMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  com.grpc.server.ComputeUAResult.getDefaultInstance()))
              .setSchemaDescriptor(new SimGrpcServerMethodDescriptorSupplier("computeUA"))
              .build();
        }
      }
    }
    return getComputeUAMethod;
  }

  private static volatile io.grpc.MethodDescriptor<com.grpc.server.writeOTSSnapShotParam,
      com.grpc.server.Response> getWriteOTSSnapShotMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "writeOTSSnapShot",
      requestType = com.grpc.server.writeOTSSnapShotParam.class,
      responseType = com.grpc.server.Response.class,
      methodType = io.grpc.MethodDescriptor.MethodType.BIDI_STREAMING)
  public static io.grpc.MethodDescriptor<com.grpc.server.writeOTSSnapShotParam,
      com.grpc.server.Response> getWriteOTSSnapShotMethod() {
    io.grpc.MethodDescriptor<com.grpc.server.writeOTSSnapShotParam, com.grpc.server.Response> getWriteOTSSnapShotMethod;
    if ((getWriteOTSSnapShotMethod = SimGrpcServerGrpc.getWriteOTSSnapShotMethod) == null) {
      synchronized (SimGrpcServerGrpc.class) {
        if ((getWriteOTSSnapShotMethod = SimGrpcServerGrpc.getWriteOTSSnapShotMethod) == null) {
          SimGrpcServerGrpc.getWriteOTSSnapShotMethod = getWriteOTSSnapShotMethod =
              io.grpc.MethodDescriptor.<com.grpc.server.writeOTSSnapShotParam, com.grpc.server.Response>newBuilder()
              .setType(io.grpc.MethodDescriptor.MethodType.BIDI_STREAMING)
              .setFullMethodName(generateFullMethodName(SERVICE_NAME, "writeOTSSnapShot"))
              .setSampledToLocalTracing(true)
              .setRequestMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  com.grpc.server.writeOTSSnapShotParam.getDefaultInstance()))
              .setResponseMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  com.grpc.server.Response.getDefaultInstance()))
              .setSchemaDescriptor(new SimGrpcServerMethodDescriptorSupplier("writeOTSSnapShot"))
              .build();
        }
      }
    }
    return getWriteOTSSnapShotMethod;
  }

  private static volatile io.grpc.MethodDescriptor<com.grpc.server.WriteOTSTagParam,
      com.grpc.server.Response> getWriteOTSTagMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "writeOTSTag",
      requestType = com.grpc.server.WriteOTSTagParam.class,
      responseType = com.grpc.server.Response.class,
      methodType = io.grpc.MethodDescriptor.MethodType.BIDI_STREAMING)
  public static io.grpc.MethodDescriptor<com.grpc.server.WriteOTSTagParam,
      com.grpc.server.Response> getWriteOTSTagMethod() {
    io.grpc.MethodDescriptor<com.grpc.server.WriteOTSTagParam, com.grpc.server.Response> getWriteOTSTagMethod;
    if ((getWriteOTSTagMethod = SimGrpcServerGrpc.getWriteOTSTagMethod) == null) {
      synchronized (SimGrpcServerGrpc.class) {
        if ((getWriteOTSTagMethod = SimGrpcServerGrpc.getWriteOTSTagMethod) == null) {
          SimGrpcServerGrpc.getWriteOTSTagMethod = getWriteOTSTagMethod =
              io.grpc.MethodDescriptor.<com.grpc.server.WriteOTSTagParam, com.grpc.server.Response>newBuilder()
              .setType(io.grpc.MethodDescriptor.MethodType.BIDI_STREAMING)
              .setFullMethodName(generateFullMethodName(SERVICE_NAME, "writeOTSTag"))
              .setSampledToLocalTracing(true)
              .setRequestMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  com.grpc.server.WriteOTSTagParam.getDefaultInstance()))
              .setResponseMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  com.grpc.server.Response.getDefaultInstance()))
              .setSchemaDescriptor(new SimGrpcServerMethodDescriptorSupplier("writeOTSTag"))
              .build();
        }
      }
    }
    return getWriteOTSTagMethod;
  }

  private static volatile io.grpc.MethodDescriptor<com.grpc.server.otsOnlineOptimizerParam,
      com.grpc.server.otsOnlineOptimizerParamResponse> getOtsOnlineOptimizerMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "otsOnlineOptimizer",
      requestType = com.grpc.server.otsOnlineOptimizerParam.class,
      responseType = com.grpc.server.otsOnlineOptimizerParamResponse.class,
      methodType = io.grpc.MethodDescriptor.MethodType.BIDI_STREAMING)
  public static io.grpc.MethodDescriptor<com.grpc.server.otsOnlineOptimizerParam,
      com.grpc.server.otsOnlineOptimizerParamResponse> getOtsOnlineOptimizerMethod() {
    io.grpc.MethodDescriptor<com.grpc.server.otsOnlineOptimizerParam, com.grpc.server.otsOnlineOptimizerParamResponse> getOtsOnlineOptimizerMethod;
    if ((getOtsOnlineOptimizerMethod = SimGrpcServerGrpc.getOtsOnlineOptimizerMethod) == null) {
      synchronized (SimGrpcServerGrpc.class) {
        if ((getOtsOnlineOptimizerMethod = SimGrpcServerGrpc.getOtsOnlineOptimizerMethod) == null) {
          SimGrpcServerGrpc.getOtsOnlineOptimizerMethod = getOtsOnlineOptimizerMethod =
              io.grpc.MethodDescriptor.<com.grpc.server.otsOnlineOptimizerParam, com.grpc.server.otsOnlineOptimizerParamResponse>newBuilder()
              .setType(io.grpc.MethodDescriptor.MethodType.BIDI_STREAMING)
              .setFullMethodName(generateFullMethodName(SERVICE_NAME, "otsOnlineOptimizer"))
              .setSampledToLocalTracing(true)
              .setRequestMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  com.grpc.server.otsOnlineOptimizerParam.getDefaultInstance()))
              .setResponseMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  com.grpc.server.otsOnlineOptimizerParamResponse.getDefaultInstance()))
              .setSchemaDescriptor(new SimGrpcServerMethodDescriptorSupplier("otsOnlineOptimizer"))
              .build();
        }
      }
    }
    return getOtsOnlineOptimizerMethod;
  }

  private static volatile io.grpc.MethodDescriptor<com.grpc.server.oPCurveOptimizerParam,
      com.grpc.server.oPCurveOptimizerParamResponse> getOPCurveOptimizerMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "oPCurveOptimizer",
      requestType = com.grpc.server.oPCurveOptimizerParam.class,
      responseType = com.grpc.server.oPCurveOptimizerParamResponse.class,
      methodType = io.grpc.MethodDescriptor.MethodType.BIDI_STREAMING)
  public static io.grpc.MethodDescriptor<com.grpc.server.oPCurveOptimizerParam,
      com.grpc.server.oPCurveOptimizerParamResponse> getOPCurveOptimizerMethod() {
    io.grpc.MethodDescriptor<com.grpc.server.oPCurveOptimizerParam, com.grpc.server.oPCurveOptimizerParamResponse> getOPCurveOptimizerMethod;
    if ((getOPCurveOptimizerMethod = SimGrpcServerGrpc.getOPCurveOptimizerMethod) == null) {
      synchronized (SimGrpcServerGrpc.class) {
        if ((getOPCurveOptimizerMethod = SimGrpcServerGrpc.getOPCurveOptimizerMethod) == null) {
          SimGrpcServerGrpc.getOPCurveOptimizerMethod = getOPCurveOptimizerMethod =
              io.grpc.MethodDescriptor.<com.grpc.server.oPCurveOptimizerParam, com.grpc.server.oPCurveOptimizerParamResponse>newBuilder()
              .setType(io.grpc.MethodDescriptor.MethodType.BIDI_STREAMING)
              .setFullMethodName(generateFullMethodName(SERVICE_NAME, "oPCurveOptimizer"))
              .setSampledToLocalTracing(true)
              .setRequestMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  com.grpc.server.oPCurveOptimizerParam.getDefaultInstance()))
              .setResponseMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  com.grpc.server.oPCurveOptimizerParamResponse.getDefaultInstance()))
              .setSchemaDescriptor(new SimGrpcServerMethodDescriptorSupplier("oPCurveOptimizer"))
              .build();
        }
      }
    }
    return getOPCurveOptimizerMethod;
  }

  private static volatile io.grpc.MethodDescriptor<com.grpc.server.StopParam,
      com.grpc.server.StopResponse> getStopMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "stop",
      requestType = com.grpc.server.StopParam.class,
      responseType = com.grpc.server.StopResponse.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<com.grpc.server.StopParam,
      com.grpc.server.StopResponse> getStopMethod() {
    io.grpc.MethodDescriptor<com.grpc.server.StopParam, com.grpc.server.StopResponse> getStopMethod;
    if ((getStopMethod = SimGrpcServerGrpc.getStopMethod) == null) {
      synchronized (SimGrpcServerGrpc.class) {
        if ((getStopMethod = SimGrpcServerGrpc.getStopMethod) == null) {
          SimGrpcServerGrpc.getStopMethod = getStopMethod =
              io.grpc.MethodDescriptor.<com.grpc.server.StopParam, com.grpc.server.StopResponse>newBuilder()
              .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(generateFullMethodName(SERVICE_NAME, "stop"))
              .setSampledToLocalTracing(true)
              .setRequestMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  com.grpc.server.StopParam.getDefaultInstance()))
              .setResponseMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  com.grpc.server.StopResponse.getDefaultInstance()))
              .setSchemaDescriptor(new SimGrpcServerMethodDescriptorSupplier("stop"))
              .build();
        }
      }
    }
    return getStopMethod;
  }

  private static volatile io.grpc.MethodDescriptor<com.grpc.server.KmeansParam,
      com.grpc.server.KmeansResponse> getKmeansMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "kmeans",
      requestType = com.grpc.server.KmeansParam.class,
      responseType = com.grpc.server.KmeansResponse.class,
      methodType = io.grpc.MethodDescriptor.MethodType.BIDI_STREAMING)
  public static io.grpc.MethodDescriptor<com.grpc.server.KmeansParam,
      com.grpc.server.KmeansResponse> getKmeansMethod() {
    io.grpc.MethodDescriptor<com.grpc.server.KmeansParam, com.grpc.server.KmeansResponse> getKmeansMethod;
    if ((getKmeansMethod = SimGrpcServerGrpc.getKmeansMethod) == null) {
      synchronized (SimGrpcServerGrpc.class) {
        if ((getKmeansMethod = SimGrpcServerGrpc.getKmeansMethod) == null) {
          SimGrpcServerGrpc.getKmeansMethod = getKmeansMethod =
              io.grpc.MethodDescriptor.<com.grpc.server.KmeansParam, com.grpc.server.KmeansResponse>newBuilder()
              .setType(io.grpc.MethodDescriptor.MethodType.BIDI_STREAMING)
              .setFullMethodName(generateFullMethodName(SERVICE_NAME, "kmeans"))
              .setSampledToLocalTracing(true)
              .setRequestMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  com.grpc.server.KmeansParam.getDefaultInstance()))
              .setResponseMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  com.grpc.server.KmeansResponse.getDefaultInstance()))
              .setSchemaDescriptor(new SimGrpcServerMethodDescriptorSupplier("kmeans"))
              .build();
        }
      }
    }
    return getKmeansMethod;
  }

  private static volatile io.grpc.MethodDescriptor<com.grpc.server.heatExchangeParam,
      com.grpc.server.heatExchangeResponse> getHeatExchangeOptimizerMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "heatExchangeOptimizer",
      requestType = com.grpc.server.heatExchangeParam.class,
      responseType = com.grpc.server.heatExchangeResponse.class,
      methodType = io.grpc.MethodDescriptor.MethodType.BIDI_STREAMING)
  public static io.grpc.MethodDescriptor<com.grpc.server.heatExchangeParam,
      com.grpc.server.heatExchangeResponse> getHeatExchangeOptimizerMethod() {
    io.grpc.MethodDescriptor<com.grpc.server.heatExchangeParam, com.grpc.server.heatExchangeResponse> getHeatExchangeOptimizerMethod;
    if ((getHeatExchangeOptimizerMethod = SimGrpcServerGrpc.getHeatExchangeOptimizerMethod) == null) {
      synchronized (SimGrpcServerGrpc.class) {
        if ((getHeatExchangeOptimizerMethod = SimGrpcServerGrpc.getHeatExchangeOptimizerMethod) == null) {
          SimGrpcServerGrpc.getHeatExchangeOptimizerMethod = getHeatExchangeOptimizerMethod =
              io.grpc.MethodDescriptor.<com.grpc.server.heatExchangeParam, com.grpc.server.heatExchangeResponse>newBuilder()
              .setType(io.grpc.MethodDescriptor.MethodType.BIDI_STREAMING)
              .setFullMethodName(generateFullMethodName(SERVICE_NAME, "heatExchangeOptimizer"))
              .setSampledToLocalTracing(true)
              .setRequestMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  com.grpc.server.heatExchangeParam.getDefaultInstance()))
              .setResponseMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  com.grpc.server.heatExchangeResponse.getDefaultInstance()))
              .setSchemaDescriptor(new SimGrpcServerMethodDescriptorSupplier("heatExchangeOptimizer"))
              .build();
        }
      }
    }
    return getHeatExchangeOptimizerMethod;
  }

  private static volatile io.grpc.MethodDescriptor<com.grpc.server.gasifierParam,
      com.grpc.server.gasifierResponse> getGasifierOptimizerMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "gasifierOptimizer",
      requestType = com.grpc.server.gasifierParam.class,
      responseType = com.grpc.server.gasifierResponse.class,
      methodType = io.grpc.MethodDescriptor.MethodType.BIDI_STREAMING)
  public static io.grpc.MethodDescriptor<com.grpc.server.gasifierParam,
      com.grpc.server.gasifierResponse> getGasifierOptimizerMethod() {
    io.grpc.MethodDescriptor<com.grpc.server.gasifierParam, com.grpc.server.gasifierResponse> getGasifierOptimizerMethod;
    if ((getGasifierOptimizerMethod = SimGrpcServerGrpc.getGasifierOptimizerMethod) == null) {
      synchronized (SimGrpcServerGrpc.class) {
        if ((getGasifierOptimizerMethod = SimGrpcServerGrpc.getGasifierOptimizerMethod) == null) {
          SimGrpcServerGrpc.getGasifierOptimizerMethod = getGasifierOptimizerMethod =
              io.grpc.MethodDescriptor.<com.grpc.server.gasifierParam, com.grpc.server.gasifierResponse>newBuilder()
              .setType(io.grpc.MethodDescriptor.MethodType.BIDI_STREAMING)
              .setFullMethodName(generateFullMethodName(SERVICE_NAME, "gasifierOptimizer"))
              .setSampledToLocalTracing(true)
              .setRequestMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  com.grpc.server.gasifierParam.getDefaultInstance()))
              .setResponseMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  com.grpc.server.gasifierResponse.getDefaultInstance()))
              .setSchemaDescriptor(new SimGrpcServerMethodDescriptorSupplier("gasifierOptimizer"))
              .build();
        }
      }
    }
    return getGasifierOptimizerMethod;
  }

  private static volatile io.grpc.MethodDescriptor<com.grpc.server.preProcessParam,
      com.grpc.server.preProcessResponse> getPreProcessMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "preProcess",
      requestType = com.grpc.server.preProcessParam.class,
      responseType = com.grpc.server.preProcessResponse.class,
      methodType = io.grpc.MethodDescriptor.MethodType.BIDI_STREAMING)
  public static io.grpc.MethodDescriptor<com.grpc.server.preProcessParam,
      com.grpc.server.preProcessResponse> getPreProcessMethod() {
    io.grpc.MethodDescriptor<com.grpc.server.preProcessParam, com.grpc.server.preProcessResponse> getPreProcessMethod;
    if ((getPreProcessMethod = SimGrpcServerGrpc.getPreProcessMethod) == null) {
      synchronized (SimGrpcServerGrpc.class) {
        if ((getPreProcessMethod = SimGrpcServerGrpc.getPreProcessMethod) == null) {
          SimGrpcServerGrpc.getPreProcessMethod = getPreProcessMethod =
              io.grpc.MethodDescriptor.<com.grpc.server.preProcessParam, com.grpc.server.preProcessResponse>newBuilder()
              .setType(io.grpc.MethodDescriptor.MethodType.BIDI_STREAMING)
              .setFullMethodName(generateFullMethodName(SERVICE_NAME, "preProcess"))
              .setSampledToLocalTracing(true)
              .setRequestMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  com.grpc.server.preProcessParam.getDefaultInstance()))
              .setResponseMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  com.grpc.server.preProcessResponse.getDefaultInstance()))
              .setSchemaDescriptor(new SimGrpcServerMethodDescriptorSupplier("preProcess"))
              .build();
        }
      }
    }
    return getPreProcessMethod;
  }

  /**
   * Creates a new async stub that supports all call types for the service
   */
  public static SimGrpcServerStub newStub(io.grpc.Channel channel) {
    io.grpc.stub.AbstractStub.StubFactory<SimGrpcServerStub> factory =
      new io.grpc.stub.AbstractStub.StubFactory<SimGrpcServerStub>() {
        @java.lang.Override
        public SimGrpcServerStub newStub(io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
          return new SimGrpcServerStub(channel, callOptions);
        }
      };
    return SimGrpcServerStub.newStub(factory, channel);
  }

  /**
   * Creates a new blocking-style stub that supports unary and streaming output calls on the service
   */
  public static SimGrpcServerBlockingStub newBlockingStub(
      io.grpc.Channel channel) {
    io.grpc.stub.AbstractStub.StubFactory<SimGrpcServerBlockingStub> factory =
      new io.grpc.stub.AbstractStub.StubFactory<SimGrpcServerBlockingStub>() {
        @java.lang.Override
        public SimGrpcServerBlockingStub newStub(io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
          return new SimGrpcServerBlockingStub(channel, callOptions);
        }
      };
    return SimGrpcServerBlockingStub.newStub(factory, channel);
  }

  /**
   * Creates a new ListenableFuture-style stub that supports unary calls on the service
   */
  public static SimGrpcServerFutureStub newFutureStub(
      io.grpc.Channel channel) {
    io.grpc.stub.AbstractStub.StubFactory<SimGrpcServerFutureStub> factory =
      new io.grpc.stub.AbstractStub.StubFactory<SimGrpcServerFutureStub>() {
        @java.lang.Override
        public SimGrpcServerFutureStub newStub(io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
          return new SimGrpcServerFutureStub(channel, callOptions);
        }
      };
    return SimGrpcServerFutureStub.newStub(factory, channel);
  }

  /**
   * <pre>
   * The greeting service definition.
   * </pre>
   */
  public static abstract class SimGrpcServerImplBase implements io.grpc.BindableService {

    /**
     * <pre>
     * Sends a greeting
     * </pre>
     */
    public io.grpc.stub.StreamObserver<com.grpc.server.ServerRequest> request(
        io.grpc.stub.StreamObserver<com.grpc.server.ServerResponse> responseObserver) {
      return asyncUnimplementedStreamingCall(getRequestMethod(), responseObserver);
    }

    /**
     */
    public io.grpc.stub.StreamObserver<com.grpc.server.batchServerRequest> batchRequest(
        io.grpc.stub.StreamObserver<com.grpc.server.batchServerResponse> responseObserver) {
      return asyncUnimplementedStreamingCall(getBatchRequestMethod(), responseObserver);
    }

    /**
     */
    public io.grpc.stub.StreamObserver<com.grpc.server.NWParam> network(
        io.grpc.stub.StreamObserver<com.grpc.server.NetworkResponse> responseObserver) {
      return asyncUnimplementedStreamingCall(getNetworkMethod(), responseObserver);
    }

    /**
     */
    public io.grpc.stub.StreamObserver<com.grpc.server.KNNParam> knn(
        io.grpc.stub.StreamObserver<com.grpc.server.KNNParamResponse> responseObserver) {
      return asyncUnimplementedStreamingCall(getKnnMethod(), responseObserver);
    }

    /**
     */
    public void heat(com.grpc.server.HeatData request,
        io.grpc.stub.StreamObserver<com.grpc.server.HeatData> responseObserver) {
      asyncUnimplementedUnaryCall(getHeatMethod(), responseObserver);
    }

    /**
     */
    public io.grpc.stub.StreamObserver<com.grpc.server.TagArray> vfRealData(
        io.grpc.stub.StreamObserver<com.grpc.server.Res> responseObserver) {
      return asyncUnimplementedStreamingCall(getVfRealDataMethod(), responseObserver);
    }

    /**
     */
    public io.grpc.stub.StreamObserver<com.grpc.server.ResID> stopReadVFRealData(
        io.grpc.stub.StreamObserver<com.grpc.server.Response> responseObserver) {
      return asyncUnimplementedStreamingCall(getStopReadVFRealDataMethod(), responseObserver);
    }

    /**
     */
    public io.grpc.stub.StreamObserver<com.grpc.server.HistoryTagArray> vfHistoryData(
        io.grpc.stub.StreamObserver<com.grpc.server.HisTagsValues> responseObserver) {
      return asyncUnimplementedStreamingCall(getVfHistoryDataMethod(), responseObserver);
    }

    /**
     */
    public io.grpc.stub.StreamObserver<com.grpc.server.ComputeCVParam> computeCV(
        io.grpc.stub.StreamObserver<com.grpc.server.ComputeCVResult> responseObserver) {
      return asyncUnimplementedStreamingCall(getComputeCVMethod(), responseObserver);
    }

    /**
     */
    public io.grpc.stub.StreamObserver<com.grpc.server.ComputeUAParam> computeUA(
        io.grpc.stub.StreamObserver<com.grpc.server.ComputeUAResult> responseObserver) {
      return asyncUnimplementedStreamingCall(getComputeUAMethod(), responseObserver);
    }

    /**
     */
    public io.grpc.stub.StreamObserver<com.grpc.server.writeOTSSnapShotParam> writeOTSSnapShot(
        io.grpc.stub.StreamObserver<com.grpc.server.Response> responseObserver) {
      return asyncUnimplementedStreamingCall(getWriteOTSSnapShotMethod(), responseObserver);
    }

    /**
     */
    public io.grpc.stub.StreamObserver<com.grpc.server.WriteOTSTagParam> writeOTSTag(
        io.grpc.stub.StreamObserver<com.grpc.server.Response> responseObserver) {
      return asyncUnimplementedStreamingCall(getWriteOTSTagMethod(), responseObserver);
    }

    /**
     */
    public io.grpc.stub.StreamObserver<com.grpc.server.otsOnlineOptimizerParam> otsOnlineOptimizer(
        io.grpc.stub.StreamObserver<com.grpc.server.otsOnlineOptimizerParamResponse> responseObserver) {
      return asyncUnimplementedStreamingCall(getOtsOnlineOptimizerMethod(), responseObserver);
    }

    /**
     */
    public io.grpc.stub.StreamObserver<com.grpc.server.oPCurveOptimizerParam> oPCurveOptimizer(
        io.grpc.stub.StreamObserver<com.grpc.server.oPCurveOptimizerParamResponse> responseObserver) {
      return asyncUnimplementedStreamingCall(getOPCurveOptimizerMethod(), responseObserver);
    }

    /**
     */
    public void stop(com.grpc.server.StopParam request,
        io.grpc.stub.StreamObserver<com.grpc.server.StopResponse> responseObserver) {
      asyncUnimplementedUnaryCall(getStopMethod(), responseObserver);
    }

    /**
     */
    public io.grpc.stub.StreamObserver<com.grpc.server.KmeansParam> kmeans(
        io.grpc.stub.StreamObserver<com.grpc.server.KmeansResponse> responseObserver) {
      return asyncUnimplementedStreamingCall(getKmeansMethod(), responseObserver);
    }

    /**
     */
    public io.grpc.stub.StreamObserver<com.grpc.server.heatExchangeParam> heatExchangeOptimizer(
        io.grpc.stub.StreamObserver<com.grpc.server.heatExchangeResponse> responseObserver) {
      return asyncUnimplementedStreamingCall(getHeatExchangeOptimizerMethod(), responseObserver);
    }

    /**
     */
    public io.grpc.stub.StreamObserver<com.grpc.server.gasifierParam> gasifierOptimizer(
        io.grpc.stub.StreamObserver<com.grpc.server.gasifierResponse> responseObserver) {
      return asyncUnimplementedStreamingCall(getGasifierOptimizerMethod(), responseObserver);
    }

    /**
     */
    public io.grpc.stub.StreamObserver<com.grpc.server.preProcessParam> preProcess(
        io.grpc.stub.StreamObserver<com.grpc.server.preProcessResponse> responseObserver) {
      return asyncUnimplementedStreamingCall(getPreProcessMethod(), responseObserver);
    }

    @java.lang.Override public final io.grpc.ServerServiceDefinition bindService() {
      return io.grpc.ServerServiceDefinition.builder(getServiceDescriptor())
          .addMethod(
            getRequestMethod(),
            asyncBidiStreamingCall(
              new MethodHandlers<
                com.grpc.server.ServerRequest,
                com.grpc.server.ServerResponse>(
                  this, METHODID_REQUEST)))
          .addMethod(
            getBatchRequestMethod(),
            asyncBidiStreamingCall(
              new MethodHandlers<
                com.grpc.server.batchServerRequest,
                com.grpc.server.batchServerResponse>(
                  this, METHODID_BATCH_REQUEST)))
          .addMethod(
            getNetworkMethod(),
            asyncBidiStreamingCall(
              new MethodHandlers<
                com.grpc.server.NWParam,
                com.grpc.server.NetworkResponse>(
                  this, METHODID_NETWORK)))
          .addMethod(
            getKnnMethod(),
            asyncBidiStreamingCall(
              new MethodHandlers<
                com.grpc.server.KNNParam,
                com.grpc.server.KNNParamResponse>(
                  this, METHODID_KNN)))
          .addMethod(
            getHeatMethod(),
            asyncUnaryCall(
              new MethodHandlers<
                com.grpc.server.HeatData,
                com.grpc.server.HeatData>(
                  this, METHODID_HEAT)))
          .addMethod(
            getVfRealDataMethod(),
            asyncBidiStreamingCall(
              new MethodHandlers<
                com.grpc.server.TagArray,
                com.grpc.server.Res>(
                  this, METHODID_VF_REAL_DATA)))
          .addMethod(
            getStopReadVFRealDataMethod(),
            asyncBidiStreamingCall(
              new MethodHandlers<
                com.grpc.server.ResID,
                com.grpc.server.Response>(
                  this, METHODID_STOP_READ_VFREAL_DATA)))
          .addMethod(
            getVfHistoryDataMethod(),
            asyncBidiStreamingCall(
              new MethodHandlers<
                com.grpc.server.HistoryTagArray,
                com.grpc.server.HisTagsValues>(
                  this, METHODID_VF_HISTORY_DATA)))
          .addMethod(
            getComputeCVMethod(),
            asyncBidiStreamingCall(
              new MethodHandlers<
                com.grpc.server.ComputeCVParam,
                com.grpc.server.ComputeCVResult>(
                  this, METHODID_COMPUTE_CV)))
          .addMethod(
            getComputeUAMethod(),
            asyncBidiStreamingCall(
              new MethodHandlers<
                com.grpc.server.ComputeUAParam,
                com.grpc.server.ComputeUAResult>(
                  this, METHODID_COMPUTE_UA)))
          .addMethod(
            getWriteOTSSnapShotMethod(),
            asyncBidiStreamingCall(
              new MethodHandlers<
                com.grpc.server.writeOTSSnapShotParam,
                com.grpc.server.Response>(
                  this, METHODID_WRITE_OTSSNAP_SHOT)))
          .addMethod(
            getWriteOTSTagMethod(),
            asyncBidiStreamingCall(
              new MethodHandlers<
                com.grpc.server.WriteOTSTagParam,
                com.grpc.server.Response>(
                  this, METHODID_WRITE_OTSTAG)))
          .addMethod(
            getOtsOnlineOptimizerMethod(),
            asyncBidiStreamingCall(
              new MethodHandlers<
                com.grpc.server.otsOnlineOptimizerParam,
                com.grpc.server.otsOnlineOptimizerParamResponse>(
                  this, METHODID_OTS_ONLINE_OPTIMIZER)))
          .addMethod(
            getOPCurveOptimizerMethod(),
            asyncBidiStreamingCall(
              new MethodHandlers<
                com.grpc.server.oPCurveOptimizerParam,
                com.grpc.server.oPCurveOptimizerParamResponse>(
                  this, METHODID_O_PCURVE_OPTIMIZER)))
          .addMethod(
            getStopMethod(),
            asyncUnaryCall(
              new MethodHandlers<
                com.grpc.server.StopParam,
                com.grpc.server.StopResponse>(
                  this, METHODID_STOP)))
          .addMethod(
            getKmeansMethod(),
            asyncBidiStreamingCall(
              new MethodHandlers<
                com.grpc.server.KmeansParam,
                com.grpc.server.KmeansResponse>(
                  this, METHODID_KMEANS)))
          .addMethod(
            getHeatExchangeOptimizerMethod(),
            asyncBidiStreamingCall(
              new MethodHandlers<
                com.grpc.server.heatExchangeParam,
                com.grpc.server.heatExchangeResponse>(
                  this, METHODID_HEAT_EXCHANGE_OPTIMIZER)))
          .addMethod(
            getGasifierOptimizerMethod(),
            asyncBidiStreamingCall(
              new MethodHandlers<
                com.grpc.server.gasifierParam,
                com.grpc.server.gasifierResponse>(
                  this, METHODID_GASIFIER_OPTIMIZER)))
          .addMethod(
            getPreProcessMethod(),
            asyncBidiStreamingCall(
              new MethodHandlers<
                com.grpc.server.preProcessParam,
                com.grpc.server.preProcessResponse>(
                  this, METHODID_PRE_PROCESS)))
          .build();
    }
  }

  /**
   * <pre>
   * The greeting service definition.
   * </pre>
   */
  public static final class SimGrpcServerStub extends io.grpc.stub.AbstractAsyncStub<SimGrpcServerStub> {
    private SimGrpcServerStub(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      super(channel, callOptions);
    }

    @java.lang.Override
    protected SimGrpcServerStub build(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      return new SimGrpcServerStub(channel, callOptions);
    }

    /**
     * <pre>
     * Sends a greeting
     * </pre>
     */
    public io.grpc.stub.StreamObserver<com.grpc.server.ServerRequest> request(
        io.grpc.stub.StreamObserver<com.grpc.server.ServerResponse> responseObserver) {
      return asyncBidiStreamingCall(
          getChannel().newCall(getRequestMethod(), getCallOptions()), responseObserver);
    }

    /**
     */
    public io.grpc.stub.StreamObserver<com.grpc.server.batchServerRequest> batchRequest(
        io.grpc.stub.StreamObserver<com.grpc.server.batchServerResponse> responseObserver) {
      return asyncBidiStreamingCall(
          getChannel().newCall(getBatchRequestMethod(), getCallOptions()), responseObserver);
    }

    /**
     */
    public io.grpc.stub.StreamObserver<com.grpc.server.NWParam> network(
        io.grpc.stub.StreamObserver<com.grpc.server.NetworkResponse> responseObserver) {
      return asyncBidiStreamingCall(
          getChannel().newCall(getNetworkMethod(), getCallOptions()), responseObserver);
    }

    /**
     */
    public io.grpc.stub.StreamObserver<com.grpc.server.KNNParam> knn(
        io.grpc.stub.StreamObserver<com.grpc.server.KNNParamResponse> responseObserver) {
      return asyncBidiStreamingCall(
          getChannel().newCall(getKnnMethod(), getCallOptions()), responseObserver);
    }

    /**
     */
    public void heat(com.grpc.server.HeatData request,
        io.grpc.stub.StreamObserver<com.grpc.server.HeatData> responseObserver) {
      asyncUnaryCall(
          getChannel().newCall(getHeatMethod(), getCallOptions()), request, responseObserver);
    }

    /**
     */
    public io.grpc.stub.StreamObserver<com.grpc.server.TagArray> vfRealData(
        io.grpc.stub.StreamObserver<com.grpc.server.Res> responseObserver) {
      return asyncBidiStreamingCall(
          getChannel().newCall(getVfRealDataMethod(), getCallOptions()), responseObserver);
    }

    /**
     */
    public io.grpc.stub.StreamObserver<com.grpc.server.ResID> stopReadVFRealData(
        io.grpc.stub.StreamObserver<com.grpc.server.Response> responseObserver) {
      return asyncBidiStreamingCall(
          getChannel().newCall(getStopReadVFRealDataMethod(), getCallOptions()), responseObserver);
    }

    /**
     */
    public io.grpc.stub.StreamObserver<com.grpc.server.HistoryTagArray> vfHistoryData(
        io.grpc.stub.StreamObserver<com.grpc.server.HisTagsValues> responseObserver) {
      return asyncBidiStreamingCall(
          getChannel().newCall(getVfHistoryDataMethod(), getCallOptions()), responseObserver);
    }

    /**
     */
    public io.grpc.stub.StreamObserver<com.grpc.server.ComputeCVParam> computeCV(
        io.grpc.stub.StreamObserver<com.grpc.server.ComputeCVResult> responseObserver) {
      return asyncBidiStreamingCall(
          getChannel().newCall(getComputeCVMethod(), getCallOptions()), responseObserver);
    }

    /**
     */
    public io.grpc.stub.StreamObserver<com.grpc.server.ComputeUAParam> computeUA(
        io.grpc.stub.StreamObserver<com.grpc.server.ComputeUAResult> responseObserver) {
      return asyncBidiStreamingCall(
          getChannel().newCall(getComputeUAMethod(), getCallOptions()), responseObserver);
    }

    /**
     */
    public io.grpc.stub.StreamObserver<com.grpc.server.writeOTSSnapShotParam> writeOTSSnapShot(
        io.grpc.stub.StreamObserver<com.grpc.server.Response> responseObserver) {
      return asyncBidiStreamingCall(
          getChannel().newCall(getWriteOTSSnapShotMethod(), getCallOptions()), responseObserver);
    }

    /**
     */
    public io.grpc.stub.StreamObserver<com.grpc.server.WriteOTSTagParam> writeOTSTag(
        io.grpc.stub.StreamObserver<com.grpc.server.Response> responseObserver) {
      return asyncBidiStreamingCall(
          getChannel().newCall(getWriteOTSTagMethod(), getCallOptions()), responseObserver);
    }

    /**
     */
    public io.grpc.stub.StreamObserver<com.grpc.server.otsOnlineOptimizerParam> otsOnlineOptimizer(
        io.grpc.stub.StreamObserver<com.grpc.server.otsOnlineOptimizerParamResponse> responseObserver) {
      return asyncBidiStreamingCall(
          getChannel().newCall(getOtsOnlineOptimizerMethod(), getCallOptions()), responseObserver);
    }

    /**
     */
    public io.grpc.stub.StreamObserver<com.grpc.server.oPCurveOptimizerParam> oPCurveOptimizer(
        io.grpc.stub.StreamObserver<com.grpc.server.oPCurveOptimizerParamResponse> responseObserver) {
      return asyncBidiStreamingCall(
          getChannel().newCall(getOPCurveOptimizerMethod(), getCallOptions()), responseObserver);
    }

    /**
     */
    public void stop(com.grpc.server.StopParam request,
        io.grpc.stub.StreamObserver<com.grpc.server.StopResponse> responseObserver) {
      asyncUnaryCall(
          getChannel().newCall(getStopMethod(), getCallOptions()), request, responseObserver);
    }

    /**
     */
    public io.grpc.stub.StreamObserver<com.grpc.server.KmeansParam> kmeans(
        io.grpc.stub.StreamObserver<com.grpc.server.KmeansResponse> responseObserver) {
      return asyncBidiStreamingCall(
          getChannel().newCall(getKmeansMethod(), getCallOptions()), responseObserver);
    }

    /**
     */
    public io.grpc.stub.StreamObserver<com.grpc.server.heatExchangeParam> heatExchangeOptimizer(
        io.grpc.stub.StreamObserver<com.grpc.server.heatExchangeResponse> responseObserver) {
      return asyncBidiStreamingCall(
          getChannel().newCall(getHeatExchangeOptimizerMethod(), getCallOptions()), responseObserver);
    }

    /**
     */
    public io.grpc.stub.StreamObserver<com.grpc.server.gasifierParam> gasifierOptimizer(
        io.grpc.stub.StreamObserver<com.grpc.server.gasifierResponse> responseObserver) {
      return asyncBidiStreamingCall(
          getChannel().newCall(getGasifierOptimizerMethod(), getCallOptions()), responseObserver);
    }

    /**
     */
    public io.grpc.stub.StreamObserver<com.grpc.server.preProcessParam> preProcess(
        io.grpc.stub.StreamObserver<com.grpc.server.preProcessResponse> responseObserver) {
      return asyncBidiStreamingCall(
          getChannel().newCall(getPreProcessMethod(), getCallOptions()), responseObserver);
    }
  }

  /**
   * <pre>
   * The greeting service definition.
   * </pre>
   */
  public static final class SimGrpcServerBlockingStub extends io.grpc.stub.AbstractBlockingStub<SimGrpcServerBlockingStub> {
    private SimGrpcServerBlockingStub(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      super(channel, callOptions);
    }

    @java.lang.Override
    protected SimGrpcServerBlockingStub build(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      return new SimGrpcServerBlockingStub(channel, callOptions);
    }

    /**
     */
    public com.grpc.server.HeatData heat(com.grpc.server.HeatData request) {
      return blockingUnaryCall(
          getChannel(), getHeatMethod(), getCallOptions(), request);
    }

    /**
     */
    public com.grpc.server.StopResponse stop(com.grpc.server.StopParam request) {
      return blockingUnaryCall(
          getChannel(), getStopMethod(), getCallOptions(), request);
    }
  }

  /**
   * <pre>
   * The greeting service definition.
   * </pre>
   */
  public static final class SimGrpcServerFutureStub extends io.grpc.stub.AbstractFutureStub<SimGrpcServerFutureStub> {
    private SimGrpcServerFutureStub(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      super(channel, callOptions);
    }

    @java.lang.Override
    protected SimGrpcServerFutureStub build(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      return new SimGrpcServerFutureStub(channel, callOptions);
    }

    /**
     */
    public com.google.common.util.concurrent.ListenableFuture<com.grpc.server.HeatData> heat(
        com.grpc.server.HeatData request) {
      return futureUnaryCall(
          getChannel().newCall(getHeatMethod(), getCallOptions()), request);
    }

    /**
     */
    public com.google.common.util.concurrent.ListenableFuture<com.grpc.server.StopResponse> stop(
        com.grpc.server.StopParam request) {
      return futureUnaryCall(
          getChannel().newCall(getStopMethod(), getCallOptions()), request);
    }
  }

  private static final int METHODID_HEAT = 0;
  private static final int METHODID_STOP = 1;
  private static final int METHODID_REQUEST = 2;
  private static final int METHODID_BATCH_REQUEST = 3;
  private static final int METHODID_NETWORK = 4;
  private static final int METHODID_KNN = 5;
  private static final int METHODID_VF_REAL_DATA = 6;
  private static final int METHODID_STOP_READ_VFREAL_DATA = 7;
  private static final int METHODID_VF_HISTORY_DATA = 8;
  private static final int METHODID_COMPUTE_CV = 9;
  private static final int METHODID_COMPUTE_UA = 10;
  private static final int METHODID_WRITE_OTSSNAP_SHOT = 11;
  private static final int METHODID_WRITE_OTSTAG = 12;
  private static final int METHODID_OTS_ONLINE_OPTIMIZER = 13;
  private static final int METHODID_O_PCURVE_OPTIMIZER = 14;
  private static final int METHODID_KMEANS = 15;
  private static final int METHODID_HEAT_EXCHANGE_OPTIMIZER = 16;
  private static final int METHODID_GASIFIER_OPTIMIZER = 17;
  private static final int METHODID_PRE_PROCESS = 18;

  private static final class MethodHandlers<Req, Resp> implements
      io.grpc.stub.ServerCalls.UnaryMethod<Req, Resp>,
      io.grpc.stub.ServerCalls.ServerStreamingMethod<Req, Resp>,
      io.grpc.stub.ServerCalls.ClientStreamingMethod<Req, Resp>,
      io.grpc.stub.ServerCalls.BidiStreamingMethod<Req, Resp> {
    private final SimGrpcServerImplBase serviceImpl;
    private final int methodId;

    MethodHandlers(SimGrpcServerImplBase serviceImpl, int methodId) {
      this.serviceImpl = serviceImpl;
      this.methodId = methodId;
    }

    @java.lang.Override
    @java.lang.SuppressWarnings("unchecked")
    public void invoke(Req request, io.grpc.stub.StreamObserver<Resp> responseObserver) {
      switch (methodId) {
        case METHODID_HEAT:
          serviceImpl.heat((com.grpc.server.HeatData) request,
              (io.grpc.stub.StreamObserver<com.grpc.server.HeatData>) responseObserver);
          break;
        case METHODID_STOP:
          serviceImpl.stop((com.grpc.server.StopParam) request,
              (io.grpc.stub.StreamObserver<com.grpc.server.StopResponse>) responseObserver);
          break;
        default:
          throw new AssertionError();
      }
    }

    @java.lang.Override
    @java.lang.SuppressWarnings("unchecked")
    public io.grpc.stub.StreamObserver<Req> invoke(
        io.grpc.stub.StreamObserver<Resp> responseObserver) {
      switch (methodId) {
        case METHODID_REQUEST:
          return (io.grpc.stub.StreamObserver<Req>) serviceImpl.request(
              (io.grpc.stub.StreamObserver<com.grpc.server.ServerResponse>) responseObserver);
        case METHODID_BATCH_REQUEST:
          return (io.grpc.stub.StreamObserver<Req>) serviceImpl.batchRequest(
              (io.grpc.stub.StreamObserver<com.grpc.server.batchServerResponse>) responseObserver);
        case METHODID_NETWORK:
          return (io.grpc.stub.StreamObserver<Req>) serviceImpl.network(
              (io.grpc.stub.StreamObserver<com.grpc.server.NetworkResponse>) responseObserver);
        case METHODID_KNN:
          return (io.grpc.stub.StreamObserver<Req>) serviceImpl.knn(
              (io.grpc.stub.StreamObserver<com.grpc.server.KNNParamResponse>) responseObserver);
        case METHODID_VF_REAL_DATA:
          return (io.grpc.stub.StreamObserver<Req>) serviceImpl.vfRealData(
              (io.grpc.stub.StreamObserver<com.grpc.server.Res>) responseObserver);
        case METHODID_STOP_READ_VFREAL_DATA:
          return (io.grpc.stub.StreamObserver<Req>) serviceImpl.stopReadVFRealData(
              (io.grpc.stub.StreamObserver<com.grpc.server.Response>) responseObserver);
        case METHODID_VF_HISTORY_DATA:
          return (io.grpc.stub.StreamObserver<Req>) serviceImpl.vfHistoryData(
              (io.grpc.stub.StreamObserver<com.grpc.server.HisTagsValues>) responseObserver);
        case METHODID_COMPUTE_CV:
          return (io.grpc.stub.StreamObserver<Req>) serviceImpl.computeCV(
              (io.grpc.stub.StreamObserver<com.grpc.server.ComputeCVResult>) responseObserver);
        case METHODID_COMPUTE_UA:
          return (io.grpc.stub.StreamObserver<Req>) serviceImpl.computeUA(
              (io.grpc.stub.StreamObserver<com.grpc.server.ComputeUAResult>) responseObserver);
        case METHODID_WRITE_OTSSNAP_SHOT:
          return (io.grpc.stub.StreamObserver<Req>) serviceImpl.writeOTSSnapShot(
              (io.grpc.stub.StreamObserver<com.grpc.server.Response>) responseObserver);
        case METHODID_WRITE_OTSTAG:
          return (io.grpc.stub.StreamObserver<Req>) serviceImpl.writeOTSTag(
              (io.grpc.stub.StreamObserver<com.grpc.server.Response>) responseObserver);
        case METHODID_OTS_ONLINE_OPTIMIZER:
          return (io.grpc.stub.StreamObserver<Req>) serviceImpl.otsOnlineOptimizer(
              (io.grpc.stub.StreamObserver<com.grpc.server.otsOnlineOptimizerParamResponse>) responseObserver);
        case METHODID_O_PCURVE_OPTIMIZER:
          return (io.grpc.stub.StreamObserver<Req>) serviceImpl.oPCurveOptimizer(
              (io.grpc.stub.StreamObserver<com.grpc.server.oPCurveOptimizerParamResponse>) responseObserver);
        case METHODID_KMEANS:
          return (io.grpc.stub.StreamObserver<Req>) serviceImpl.kmeans(
              (io.grpc.stub.StreamObserver<com.grpc.server.KmeansResponse>) responseObserver);
        case METHODID_HEAT_EXCHANGE_OPTIMIZER:
          return (io.grpc.stub.StreamObserver<Req>) serviceImpl.heatExchangeOptimizer(
              (io.grpc.stub.StreamObserver<com.grpc.server.heatExchangeResponse>) responseObserver);
        case METHODID_GASIFIER_OPTIMIZER:
          return (io.grpc.stub.StreamObserver<Req>) serviceImpl.gasifierOptimizer(
              (io.grpc.stub.StreamObserver<com.grpc.server.gasifierResponse>) responseObserver);
        case METHODID_PRE_PROCESS:
          return (io.grpc.stub.StreamObserver<Req>) serviceImpl.preProcess(
              (io.grpc.stub.StreamObserver<com.grpc.server.preProcessResponse>) responseObserver);
        default:
          throw new AssertionError();
      }
    }
  }

  private static abstract class SimGrpcServerBaseDescriptorSupplier
      implements io.grpc.protobuf.ProtoFileDescriptorSupplier, io.grpc.protobuf.ProtoServiceDescriptorSupplier {
    SimGrpcServerBaseDescriptorSupplier() {}

    @java.lang.Override
    public com.google.protobuf.Descriptors.FileDescriptor getFileDescriptor() {
      return com.grpc.server.SimEngServer.getDescriptor();
    }

    @java.lang.Override
    public com.google.protobuf.Descriptors.ServiceDescriptor getServiceDescriptor() {
      return getFileDescriptor().findServiceByName("SimGrpcServer");
    }
  }

  private static final class SimGrpcServerFileDescriptorSupplier
      extends SimGrpcServerBaseDescriptorSupplier {
    SimGrpcServerFileDescriptorSupplier() {}
  }

  private static final class SimGrpcServerMethodDescriptorSupplier
      extends SimGrpcServerBaseDescriptorSupplier
      implements io.grpc.protobuf.ProtoMethodDescriptorSupplier {
    private final String methodName;

    SimGrpcServerMethodDescriptorSupplier(String methodName) {
      this.methodName = methodName;
    }

    @java.lang.Override
    public com.google.protobuf.Descriptors.MethodDescriptor getMethodDescriptor() {
      return getServiceDescriptor().findMethodByName(methodName);
    }
  }

  private static volatile io.grpc.ServiceDescriptor serviceDescriptor;

  public static io.grpc.ServiceDescriptor getServiceDescriptor() {
    io.grpc.ServiceDescriptor result = serviceDescriptor;
    if (result == null) {
      synchronized (SimGrpcServerGrpc.class) {
        result = serviceDescriptor;
        if (result == null) {
          serviceDescriptor = result = io.grpc.ServiceDescriptor.newBuilder(SERVICE_NAME)
              .setSchemaDescriptor(new SimGrpcServerFileDescriptorSupplier())
              .addMethod(getRequestMethod())
              .addMethod(getBatchRequestMethod())
              .addMethod(getNetworkMethod())
              .addMethod(getKnnMethod())
              .addMethod(getHeatMethod())
              .addMethod(getVfRealDataMethod())
              .addMethod(getStopReadVFRealDataMethod())
              .addMethod(getVfHistoryDataMethod())
              .addMethod(getComputeCVMethod())
              .addMethod(getComputeUAMethod())
              .addMethod(getWriteOTSSnapShotMethod())
              .addMethod(getWriteOTSTagMethod())
              .addMethod(getOtsOnlineOptimizerMethod())
              .addMethod(getOPCurveOptimizerMethod())
              .addMethod(getStopMethod())
              .addMethod(getKmeansMethod())
              .addMethod(getHeatExchangeOptimizerMethod())
              .addMethod(getGasifierOptimizerMethod())
              .addMethod(getPreProcessMethod())
              .build();
        }
      }
    }
    return result;
  }
}
