/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package server;

import common.model.Response;
import common.model.TurnData;
import java.util.*;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

/**
 *
 * @author ASUS
 */
public class GameSession implements Runnable {
    private String sessionId;
    private ClientHandler playerA;
    private ClientHandler playerB;
    
    // --- THÊM CÁC BIẾN TRẠNG THÁI GAME ---
    private final int MAX_TURNS = 10;
    private final int TURN_DURATION_MS = 15000; // 15 giây
    private int scoreA = 0;
    private int scoreB = 0;
    private Set<String> usedWordsThisTurn; // Chống trùng lặp
    private String currentLetters;
    private boolean isTurnActive = false;
    
    private Thread gameThread;
    
    public GameSession(ClientHandler playerA, ClientHandler playerB) {
        this.sessionId = UUID.randomUUID().toString();
        this.playerA = playerA;
        this.playerB = playerB;
        this.usedWordsThisTurn = new HashSet<>();
        System.out.println("GameSession " + sessionId + " đã được tạo cho " + 
                           playerA.getUser().getUsername() + " và " + playerB.getUser().getUsername());
    }

    // Bắt đầu ván game (được gọi bởi GameManager)
    public void startGame() {
        try {
            System.out.println("[GameSession] Bắt đầu hàm startGame()...");
            
            // Kiểm tra null (để chắc chắn)
            if (playerA == null || playerB == null || playerA.getUser() == null || playerB.getUser() == null) {
                System.out.println("[GameSession LỖI] Một trong các người chơi/user bị null. Hủy game.");
                return;
            }

            System.out.println("[GameSession] Đang gửi GAME_START cho " + playerA.getUser().getUsername());
            playerA.sendResponse(new Response("GAME_START", playerB.getUser()));
            
            System.out.println("[GameSession] Đang gửi GAME_START cho " + playerB.getUser().getUsername());
            playerB.sendResponse(new Response("GAME_START", playerA.getUser()));

            System.out.println("[GameSession] Đã gửi xong. Bắt đầu luồng game (run()).");
            
            gameThread = new Thread(this); // <-- Lưu lại Thread
            gameThread.start();
            
        } catch (Exception e) {
            // Đây là nơi bắt lỗi. Nếu bạn thấy log này, lỗi là do sendResponse
            System.out.println("[GameSession LỖI NGHIÊM TRỌNG] Exception trong hàm startGame():");
            e.printStackTrace();
        }
    }
    
    // --- HÀM MỚI: Gửi tin nhắn cho cả 2 người chơi ---
    private void broadcastToPlayers(Response response) {
        playerA.sendResponse(response);
        playerB.sendResponse(response);
    }
    
    // --- HÀM MỚI: Tạo 7 chữ cái ngẫu nhiên ---
    private String generateLetters() {
        // (Đây là hàm ví dụ đơn giản, bạn có thể làm phức tạp hơn)
        // Chuyển thành một danh sách để dễ dàng xáo trộn
        String characters = "ABCDEGHIKLMNOPQRSTUVXY";
        
        List<Character> charList = new ArrayList<>();
        for (char c : characters.toCharArray()) {
            charList.add(c);
        }
        
        // Xáo trộn ngẫu nhiên danh sách
        Collections.shuffle(charList, ThreadLocalRandom.current());
        
        // Lấy 7 chữ cái đầu tiên
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 7; i++) {
            sb.append(charList.get(i));
            sb.append("/");
        }
        
        String initChars = sb.toString();
        return initChars.substring(0, initChars.length() - 1);
    }
    
    @Override
    public void run() {
        System.out.println("Game " + sessionId + " bắt đầu!");
        try {
            // Chờ 2 giây để client mở cửa sổ
            Thread.sleep(2000); 

            for (int turn = 1; turn <= MAX_TURNS; turn++) {
                // 1. Bắt đầu lượt
                currentLetters = generateLetters();
                usedWordsThisTurn.clear();
                isTurnActive = true;
                
                // Tạo TurnData mới
                TurnData turnData = new TurnData(
                        currentLetters, 
                        turn, 
                        MAX_TURNS, 
                        TURN_DURATION_MS / 1000 // Chuyển 15000ms thành 15s
                );
                
                broadcastToPlayers(new Response("NEW_TURN", turnData));
                System.out.println("[Game " + sessionId + "] Lượt " + turn + " với chữ: " + currentLetters);

                // 2. Chờ hết giờ
                Thread.sleep(TURN_DURATION_MS);

                // 3. Kết thúc lượt
                isTurnActive = false;
                broadcastToPlayers(new Response("TURN_END", null));
                
                if (turn < MAX_TURNS) {
                    Thread.sleep(2000);
                }
            }
            
            // 4. Kết thúc game
            String resultMessage = "Kết quả chung cuộc: " + 
                    playerA.getUser().getUsername() + ": " + scoreA + " | " + 
                    playerB.getUser().getUsername() + ": " + scoreB;
            broadcastToPlayers(new Response("GAME_OVER", resultMessage));
            

        } catch (InterruptedException e) {
            System.out.println("Game " + sessionId + " bị gián đoạn.");
        } catch (Exception e) {
            // --- RẤT QUAN TRỌNG: Bắt mọi lỗi khác (ví dụ: NullPointerException) ---
            System.err.println("[GameSession LỖI NGHIÊM TRỌNG] Thread game bị crash:");
            e.printStackTrace();
            broadcastToPlayers(new Response("GAME_OVER", "Lỗi server, game kết thúc."));
        } finally {
            // --- RẤT QUAN TRỌNG: Dọn dẹp game ---
            // Đảm bảo game luôn được xóa khỏi GameManager dù kết thúc bình thường hay bị lỗi
            GameManager.getInstance().endGame(sessionId, 
                    playerA.getUser(), 
                    playerB.getUser(),
                    scoreA,
                    scoreB
            );
        }
    }
    
    // (Thêm các hàm xử lý game, ví dụ: submitWord, broadcastToPlayers,...)
    // --- HÀM MỚI: Xử lý khi người chơi nộp từ ---
    
    public synchronized void submitWord(ClientHandler player, String word) {
        // 1. Kiểm tra xem lượt chơi còn không
        try {
            if (!isTurnActive) {
                player.sendResponse(new Response("INVALID_WORD", "Đã hết giờ!"));
                return;
            }

            // 2. Kiểm tra trùng lặp
            if (usedWordsThisTurn.contains(word.toLowerCase())) {
                player.sendResponse(new Response("INVALID_WORD", "Từ này đã được dùng!"));
                return;
            }

            // 3. Kiểm tra từ điển
            if (!Dictionary.isValid(word)) {
                player.sendResponse(new Response("INVALID_WORD", "Không có trong từ điển!"));
                return;
            }

            // 4. Kiểm tra chữ cái (bỏ qua nếu bạn không muốn)
            if (!Dictionary.isValidFromLetters(word, currentLetters)) {
                 player.sendResponse(new Response("INVALID_WORD", "Sai chữ cái cho phép!"));
                 return;
            }

            // 5. HỢP LỆ!
            usedWordsThisTurn.add(word.toLowerCase());

            // 6. Tính điểm
            // (Gói điểm số: [điểm của A, điểm của B])
            int[] scores = new int[2];
            if (player == playerA) {
                scoreA++;
            } else {
                scoreB++;
            }

            // 7. Gửi cập nhật điểm
            // (Gửi điểm của A cho A, điểm của B cho B)
            playerA.sendResponse(new Response("UPDATE_SCORE", new int[]{scoreA, scoreB}));
            playerB.sendResponse(new Response("UPDATE_SCORE", new int[]{scoreB, scoreA}));
            // (Lưu ý: Chúng ta gửi điểm của "mình" trước, "đối thủ" sau)
        } catch (Exception e) {
            System.err.println("[GameSession LỖI] Lỗi trong submitWord:");
            e.printStackTrace();
        }
    }
    
    // --- HÀM MỚI: XỬ LÝ BỎ CUỘC ---
    public synchronized void processForfeit(ClientHandler forfeiter) {
        // Kiểm tra xem game còn hoạt động không
        if (gameThread == null || !gameThread.isAlive()) {
            return; // Game đã kết thúc rồi
        }
        
        System.out.println("[Game " + sessionId + "] User " + forfeiter.getUser().getUsername() + " đã bỏ cuộc.");
        
        ClientHandler winner;
        String resultMessage;
        
        // 1. Xác định thắng thua (5-0)
        if (forfeiter == playerA) {
            winner = playerB;
            scoreA = 0;
            scoreB = 5;
        } else {
            winner = playerA;
            scoreA = 5;
            scoreB = 0;
        }
        
        // 2. Tạo thông báo
        resultMessage = forfeiter.getUser().getUsername() + " đã thoát.\n" +
                        winner.getUser().getUsername() + " thắng 5-0.";
                        
        // 3. Gửi kết quả cuối cùng
        broadcastToPlayers(new Response("GAME_OVER", resultMessage));
        
        // 4. Ngắt (interrupt) luồng game (để nó dừng Thread.sleep)
        gameThread.interrupt();
    }
    
    public String getSessionId() {
        return sessionId;
    }
    
}
