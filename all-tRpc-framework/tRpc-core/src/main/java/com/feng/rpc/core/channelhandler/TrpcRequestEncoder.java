package com.feng.rpc.core.channelhandler;

import com.feng.rpc.core.compress.CompressFactory;
import com.feng.rpc.core.compress.Compressor;
import com.feng.rpc.core.protocol.MessageFormatConstant;
import com.feng.rpc.core.protocol.TrpcRequest;
import com.feng.rpc.core.serialize.Serializer;
import com.feng.rpc.core.serialize.SerializerFactory;
import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.MessageToByteEncoder;
import lombok.extern.slf4j.Slf4j;

/**
 * @Description: 请求编码器
 * @Author: txf
 * @Date: 2025/2/11
 */
@Slf4j
public class TrpcRequestEncoder extends MessageToByteEncoder<TrpcRequest> {

    @Override
    protected void encode(ChannelHandlerContext channelHandlerContext, TrpcRequest trpcRequest, ByteBuf byteBuf) throws Exception {
        // 4个字节的魔数值
        byteBuf.writeBytes(MessageFormatConstant.MAGIC);
        // 1个字节的版本号
        byteBuf.writeByte(MessageFormatConstant.VERSION);
        // 2个字节的头部的长度
        byteBuf.writeShort(MessageFormatConstant.HEADER_LENGTH);
        // 总长度不清楚，不知道body的长度 writeIndex(写指针)
        byteBuf.writerIndex(byteBuf.writerIndex() + MessageFormatConstant.FULL_FIELD_LENGTH);
        // 3个类型
        byteBuf.writeByte(trpcRequest.getRequestType());
        byteBuf.writeByte(trpcRequest.getSerializeType());
        byteBuf.writeByte(trpcRequest.getCompressType());
        // 8字节的请求id
        byteBuf.writeLong(trpcRequest.getRequestId());
        byteBuf.writeLong(trpcRequest.getTimeStamp());

//        // 如果是心跳请求，就不处理请求体
//        if(trpcRequest.getRequestType() == RequestType.HEART_BEAT.getId()){
//            // 处理一下总长度，其实总长度 = header长度
//            int writerIndex = byteBuf.writerIndex();
//            byteBuf.writerIndex(MessageFormatConstant.MAGIC.length
//                + MessageFormatConstant.VERSION_LENGTH + MessageFormatConstant.HEADER_FIELD_LENGTH
//            );
//            byteBuf.writeInt(MessageFormatConstant.HEADER_LENGTH);
//            byteBuf.writerIndex(writerIndex);
//            return;
//        }

        // 写入请求体（requestPayload）
        // 1、根据配置的序列化方式进行序列化
        // 怎么实现序列化 1、工具类 耦合性很高 如果以后我想替换序列化的方式，很难
        byte[] body = null;
        if (trpcRequest.getRequestPayload() != null) {
            Serializer serializer = SerializerFactory.getSerializer(trpcRequest.getSerializeType()).getImpl();
            body = serializer.serialize(trpcRequest.getRequestPayload());
            // 2、根据配置的压缩方式进行压缩
            Compressor compressor = CompressFactory.getCompressor(trpcRequest.getCompressType()).getImpl();
            body = compressor.compress(body);
        }
        if (body != null && body.length > 0) {
            byteBuf.writeBytes(body);
        }
        int bodyLength = body == null ? 0 : body.length;
        // 重新处理报文的总长度
        // 先保存当前的写指针的位置
        int writerIndex = byteBuf.writerIndex();
        // 将写指针的位置移动到总长度的位置上
        byteBuf.writerIndex(MessageFormatConstant.MAGIC.length
                + MessageFormatConstant.VERSION_LENGTH + MessageFormatConstant.HEADER_FIELD_LENGTH
        );
        byteBuf.writeInt(MessageFormatConstant.HEADER_LENGTH + bodyLength);
        // 将写指针归位
        byteBuf.writerIndex(writerIndex);
        //if (log.isInfoEnabled()) {
        //    log.info("请求【{}】已经完成报文的编码。", trpcRequest.getRequestId());
        //}
    }
    
}
