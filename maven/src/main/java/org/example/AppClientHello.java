package org.example;

import io.netty.bootstrap.Bootstrap;
import io.netty.buffer.Unpooled;
import io.netty.channel.ChannelFuture;
import io.netty.channel.ChannelInitializer;
import io.netty.channel.EventLoopGroup;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.SocketChannel;
import io.netty.channel.socket.nio.NioSocketChannel;
import io.netty.util.CharsetUtil;

import java.net.InetSocketAddress;
import java.util.List;

public class AppClientHello {
    private final String host;
    private final int port;

    public AppClientHello(String host, int port) {
        this.host = host;
        this.port = port;
    }

    public void run() throws Exception {
        EventLoopGroup group = new NioEventLoopGroup();
        try {
            Bootstrap bootstrap = new Bootstrap();
            bootstrap.group(group)
                    .channel(NioSocketChannel.class)
                    .remoteAddress(new InetSocketAddress(host, port))
                    .handler(new ChannelInitializer<SocketChannel>() {
                        @Override
                        protected void initChannel(SocketChannel socketChannel) {
                            socketChannel.pipeline().addLast(new HandlerClientHello());
                        }
                    });

            ChannelFuture future = bootstrap.connect().sync();
            System.out.printf("Connected to traffic receiver %s:%d%n", host, port);

            while (future.channel().isActive()) {
                List<CarData> frame = RandomCarDataClient.nextFrame();
                for (CarData data : frame) {
                    future.channel().writeAndFlush(
                            Unpooled.copiedBuffer(data.toJson() + "\n", CharsetUtil.UTF_8)
                    );
                }
                System.out.printf("Sent %d realistic vehicle points.%n", frame.size());
                Thread.sleep(1000);
            }

            future.channel().closeFuture().sync();
        } finally {
            group.shutdownGracefully().sync();
        }
    }

    public static void main(String[] args) throws Exception {
        String host = System.getProperty("traffic.receiver.host", "127.0.0.1");
        int port = Integer.parseInt(System.getProperty("traffic.receiver.port", "8090"));
        new AppClientHello(host, port).run();
    }
}
