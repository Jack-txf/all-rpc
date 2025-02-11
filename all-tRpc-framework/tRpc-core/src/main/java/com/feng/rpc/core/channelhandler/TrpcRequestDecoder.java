package com.feng.rpc.core.channelhandler;

import com.feng.rpc.core.compress.CompressFactory;
import com.feng.rpc.core.compress.Compressor;
import com.feng.rpc.core.enumeration.RequestType;
import com.feng.rpc.core.protocol.MessageFormatConstant;
import com.feng.rpc.core.protocol.RequestPayload;
import com.feng.rpc.core.protocol.TrpcRequest;
import com.feng.rpc.core.serialize.Serializer;
import com.feng.rpc.core.serialize.SerializerFactory;
import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.LengthFieldBasedFrameDecoder;
import lombok.extern.slf4j.Slf4j;

import java.util.Random;

/**
 * @version 1.0
 * @Author 作者名
 * @Date 2025/2/10 14:16
 * @注释 描述----- 请求解码器
 */
@Slf4j
public class TrpcRequestDecoder extends LengthFieldBasedFrameDecoder {
    public TrpcRequestDecoder() {
        super(
                // 找到当前报文的总长度，截取报文，截取出来的报文我们可以去进行解析
                // 最大帧的长度，超过这个maxFrameLength值会直接丢弃
                MessageFormatConstant.MAX_FRAME_LENGTH,
                // 长度的字段的偏移量，
                MessageFormatConstant.MAGIC.length + MessageFormatConstant.VERSION_LENGTH + MessageFormatConstant.HEADER_FIELD_LENGTH,
                // 长度的字段的长度
                MessageFormatConstant.FULL_FIELD_LENGTH,
                // todo 负载的适配长度
                -(MessageFormatConstant.MAGIC.length + MessageFormatConstant.VERSION_LENGTH
                        + MessageFormatConstant.HEADER_FIELD_LENGTH + MessageFormatConstant.FULL_FIELD_LENGTH),
                0);
    }


    @Override
    protected Object decode(ChannelHandlerContext ctx, ByteBuf in) throws Exception {
        log.info("【服务端请求解码ing】");
        Thread.sleep(new Random().nextInt(50));
        Object decode = super.decode(ctx, in);
        if(decode instanceof ByteBuf byteBuf){
            return decodeFrame(byteBuf);
        }
        return null;
    }

    private Object decodeFrame(ByteBuf byteBuf) {
        // 1、解析魔数
        byte[] magic = new byte[MessageFormatConstant.MAGIC.length];
        byteBuf.readBytes(magic);
        // 检测魔数是否匹配
        for (int i = 0; i < magic.length; i++) {
            if(magic[i] != MessageFormatConstant.MAGIC[i]){
                throw new RuntimeException("魔数不匹配哦~~~~");
            }
        }
        // 2、解析版本号
        byte version = byteBuf.readByte();
        if(version > MessageFormatConstant.VERSION) throw new RuntimeException("获得的请求版本不被支持。");

        // 3、解析头部的长度
        short headLength = byteBuf.readShort();

        // 4、解析总长度
        int fullLength = byteBuf.readInt();

        // 5、请求类型
        byte requestType = byteBuf.readByte();

        // 6、序列化类型
        byte serializeType = byteBuf.readByte();

        // 7、压缩类型
        byte compressType = byteBuf.readByte();

        // 8、请求id
        long requestId = byteBuf.readLong();

        // 9、时间戳
        long timeStamp = byteBuf.readLong();

        // 我们需要封装
        TrpcRequest trpcRequest = new TrpcRequest();
        trpcRequest.setRequestType(requestType);
        trpcRequest.setCompressType(compressType);
        trpcRequest.setSerializeType(serializeType);
        trpcRequest.setRequestId(requestId);
        trpcRequest.setTimeStamp(timeStamp);

        // 心跳请求没有负载，此处可以判断并直接返回
        if( requestType == RequestType.HEART_BEAT.getId()){
            return trpcRequest;
        }

        int payloadLength = fullLength - headLength;
        byte[] payload = new byte[payloadLength];
        byteBuf.readBytes(payload);

        // 有了字节数组之后就可以解压缩，反序列化
        // 1、解压缩
        if(payload.length != 0) {
            Compressor compressor = CompressFactory.getCompressor(compressType).getImpl();
            payload = compressor.decompress(payload);
            // 2、反序列化
            Serializer serializer = SerializerFactory.getSerializer(serializeType).getImpl();
            RequestPayload requestPayload = serializer.deserialize(payload, RequestPayload.class);
            trpcRequest.setRequestPayload(requestPayload);
        }
        if(log.isInfoEnabled()){
            log.info("请求【{}】已经在服务端完成解码工作。",trpcRequest.getRequestId());
        }
        return trpcRequest;
    }
}
