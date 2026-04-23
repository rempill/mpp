package Server;

import Services.ITravelAgencyService;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class TravelAgencyObjectConcurrentServer
{
    private final int port;
    private final ITravelAgencyService service;
    private volatile boolean running;
    private ServerSocket serverSocket;
    private final ExecutorService executor= Executors.newFixedThreadPool(20);
    private final Logger logger= LogManager.getLogger(TravelAgencyObjectConcurrentServer.class);

    public TravelAgencyObjectConcurrentServer(int port, ITravelAgencyService service) {
        this.port = port;
        this.service = service;
    }

    public void start() throws IOException{
        serverSocket=new ServerSocket(port);
        running=true;
        logger.info("TravelAgencyObjectConcurrentServer started on port {}", port);

        while(running) {
            Socket client= serverSocket.accept();
            executor.execute(new ClientObjectWorker(service, client));
        }
    }

    public void stop() throws IOException{
        running=false;
        executor.shutdownNow();
        if (serverSocket!=null && !serverSocket.isClosed()) {
            serverSocket.close();
        }
        logger.info("TravelAgencyObjectConcurrentServer stopped");
    }
}
