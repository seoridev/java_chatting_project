package app;

import service.ChatService;
import thread.ServerThread;
import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class Application {

    public static List<Socket> sockets = new ArrayList<>();
    private final ChatService chatService;
    
    public static Map<String, Socket> userSocketMap = new ConcurrentHashMap<>();

    public Application() {
        this.chatService = new ChatService(); // ChatDao 제거 → DB 기반 서비스로 직접 생성
    }

    public void startServer() {
        try (ServerSocket serverSocket = new ServerSocket(9000)) {
            System.out.println("서버 실행 중 (포트: 9000)");

            while (true) {
                System.out.println("접속 대기중...");
                Socket clientSocket = serverSocket.accept();
                System.out.println("클라이언트 연결됨: " +
                        clientSocket.getInetAddress() + ":" + clientSocket.getPort());

                sockets.add(clientSocket);
                new ServerThread(clientSocket, chatService).start();
            }

        } catch (IOException e) {
            System.err.println("서버 소켓 오류: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
