package org.example;

import io.netty.bootstrap.ServerBootstrap;
import io.netty.channel.ChannelFuture;
import io.netty.channel.ChannelInitializer;
import io.netty.channel.EventLoopGroup;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.SocketChannel;
import io.netty.channel.socket.nio.NioServerSocketChannel;
import io.netty.handler.codec.LineBasedFrameDecoder;
import io.netty.handler.codec.string.StringDecoder;
import io.netty.handler.codec.string.StringEncoder;

import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;

public class AppServer {
    private final int port;
    private final String dbUrl;
    private final String dbUser;
    private final String dbPassword;

    public AppServer(int port, String dbUrl, String dbUser, String dbPassword) {
        this.port = port;
        this.dbUrl = dbUrl;
        this.dbUser = dbUser;
        this.dbPassword = dbPassword;
    }

    public void run() throws Exception {
        DatabaseManager.initialize(dbUrl, dbUser, dbPassword);

        EventLoopGroup boss = new NioEventLoopGroup(1);
        EventLoopGroup worker = new NioEventLoopGroup();
        try {
            ServerBootstrap bootstrap = new ServerBootstrap();
            bootstrap.group(boss, worker)
                    .channel(NioServerSocketChannel.class)
                    .localAddress(new InetSocketAddress(port))
                    .childHandler(new ChannelInitializer<SocketChannel>() {
                        @Override
                        protected void initChannel(SocketChannel ch) {
                            ch.pipeline().addLast("frameDecoder", new LineBasedFrameDecoder(8192));
                            ch.pipeline().addLast("decoder", new StringDecoder(StandardCharsets.UTF_8));
                            ch.pipeline().addLast("encoder", new StringEncoder(StandardCharsets.UTF_8));
                            ch.pipeline().addLast("handler", new JsonToMySQLHandler());
                        }
                    });

            ChannelFuture future = bootstrap.bind().sync();
            System.out.println("JSON to MySQL server started on " + future.channel().localAddress());
            future.channel().closeFuture().sync();
        } finally {
            boss.shutdownGracefully().sync();
            worker.shutdownGracefully().sync();
            DatabaseManager.close();
        }
    }

    public static void main(String[] args) throws Exception {
        new AppServer(
                AppConfig.serverPort(),
                AppConfig.dbUrl(),
                AppConfig.dbUser(),
                AppConfig.dbPassword()
        ).run();
    }
}
