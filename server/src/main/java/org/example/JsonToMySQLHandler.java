package org.example;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;

@ChannelHandler.Sharable
public class JsonToMySQLHandler extends SimpleChannelInboundHandler<String> {
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    protected void channelRead0(ChannelHandlerContext ctx, String msg) {
        try {
            CarData carData = objectMapper.readValue(msg, CarData.class);
            boolean success = DatabaseManager.insertCarData(carData);

            if (success) {
                String response = String.format("Data stored: %s", carData);
                System.out.println(response);
                ctx.writeAndFlush("OK: " + response + "\n");
            } else {
                ctx.writeAndFlush("ERROR: Failed to store data\n");
            }
        } catch (Exception e) {
            String errorMsg = "ERROR: Invalid JSON format - " + e.getMessage();
            System.err.println(errorMsg);
            ctx.writeAndFlush(errorMsg + "\n");
        }
    }

    @Override
    public void exceptionCaught(ChannelHandlerContext ctx, Throwable cause) {
        System.err.println("Connection error: " + cause.getMessage());
        ctx.close();
    }

    @Override
    public void channelActive(ChannelHandlerContext ctx) {
        System.out.println("Client connected: " + ctx.channel().remoteAddress());
    }

    @Override
    public void channelInactive(ChannelHandlerContext ctx) {
        System.out.println("Client disconnected: " + ctx.channel().remoteAddress());
    }
}
