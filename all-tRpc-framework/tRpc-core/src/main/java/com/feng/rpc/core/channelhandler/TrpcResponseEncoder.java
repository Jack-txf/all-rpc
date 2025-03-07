package com.feng.rpc.core.channelhandler;

import com.feng.rpc.common.MessageFormatConstant;
import com.feng.rpc.core.compress.CompressFactory;
import com.feng.rpc.core.compress.Compressor;
import com.feng.rpc.core.protocol.TrpcResponse;
import com.feng.rpc.core.serialize.Serializer;
import com.feng.rpc.core.serialize.SerializerFactory;
import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.MessageToByteEncoder;
import lombok.extern.slf4j.Slf4j;

/**
 * @version 1.0
 * @Author txf
 * @Date 2025/2/10 14:16
 * @注释 响应返回，需要编码
 */
@Slf4j
public class TrpcResponseEncoder extends MessageToByteEncoder<TrpcResponse> {
    @Override
    protected void encode(ChannelHandlerContext ctx, TrpcResponse response, ByteBuf byteBuf) throws Exception {
        // 4个字节的魔数值
        byteBuf.writeBytes(MessageFormatConstant.MAGIC);
        // 1个字节的版本号
        byteBuf.writeByte(MessageFormatConstant.VERSION);
        // 2个字节的头部的长度
        byteBuf.writeShort(MessageFormatConstant.HEADER_LENGTH);
        // 总长度不清楚，不知道body的长度 writeIndex(写指针)
        byteBuf.writerIndex(byteBuf.writerIndex() + MessageFormatConstant.FULL_FIELD_LENGTH);
        // 3个类型
        byteBuf.writeByte(response.getCode());
        byteBuf.writeByte(response.getSerializeType());
        byteBuf.writeByte(response.getCompressType());
        // 8字节的请求id
        byteBuf.writeLong(response.getRequestId());
        byteBuf.writeLong(response.getTimeStamp());

        // 1、对响应做序列化
        byte[] body = null;
        if(response.getBody() != null) {
            Serializer serializer = SerializerFactory
                    .getSerializer(response.getSerializeType()).getImpl();
            body = serializer.serialize(response.getBody());
            // 2、压缩
            Compressor compressor = CompressFactory.getCompressor(
                    response.getCompressType()
            ).getImpl();
            body = compressor.compress(body);
        }

        if(body != null) byteBuf.writeBytes(body);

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

        //if(log.isInfoEnabled()){
        //    log.info("响应【{}】已经在服务端完成编码工作。",response.getRequestId());
        //}
    }
}
