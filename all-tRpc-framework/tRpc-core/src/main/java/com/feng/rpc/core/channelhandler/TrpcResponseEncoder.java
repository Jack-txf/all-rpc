package com.feng.rpc.core.channelhandler;

import com.feng.rpc.common.MessageFormatConstant;
import com.feng.rpc.core.protocol.TrpcResponse;
import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.MessageToByteEncoder;

/**
 * @version 1.0
 * @Author txf
 * @Date 2025/2/10 14:16
 * @注释 响应返回，需要编码
 */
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
    }
}
