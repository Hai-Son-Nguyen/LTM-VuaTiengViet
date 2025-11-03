/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package gui;

import client.ClientSocketHandler;
import common.model.Request;
import common.model.User;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.List;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;

/**
 *
 * @author ASUS
 */
public class LobbyWindow extends JFrame{
    private ClientSocketHandler socketHandler; // Cần để gửi lời mời
    private User currentUser;
    
    // Panel Phải (Online List)
    private JList<User> userJList; // JList để hiển thị User
    private DefaultListModel<User> userListModel; // Model cho JList
    private JButton btnInvite;
    
    // Panel Giữa (Bảng Xếp Hạng)
    private JTable rankingTable;
    private DefaultTableModel rankingTableModel;
    
    private JLabel welcomeLabel;
    private JLabel scoreLabel;
    
    public LobbyWindow(ClientSocketHandler socketHandler, User currentUser) {
        this.socketHandler = socketHandler;
        this.currentUser = currentUser;
        
        setTitle("Sảnh Chờ");
        setSize(800, 600);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10)); // 10px padding
        
        JPanel background = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                GradientPaint gp = new GradientPaint(0, 0, new Color(187, 222, 251),
                        0, getHeight(), new Color(227, 242, 253));
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        background.setLayout(new BorderLayout(10, 10));
        background.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        setContentPane(background);
        
        // --- 1. TOP: Panel Thông Tin Cá Nhân ---
        JPanel infoPanel = createInfoPanel();
        add(infoPanel, BorderLayout.NORTH);
        
        // --- 2. RIGHT: Panel Người Chơi Online ---
        JPanel onlinePanel = createOnlineListPanel();
        add(onlinePanel, BorderLayout.EAST);
        
        // --- 3. CENTER: Panel Bảng Xếp Hạng ---
        JPanel rankingPanel = createRankingPanel();
        add(rankingPanel, BorderLayout.CENTER);

        // --- Xử lý sự kiện ---
        btnInvite.addActionListener(this::onInviteClick);
        
        socketHandler.sendRequest(new Request("GET_RANKING", null));
        
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                System.out.println("Client closing - disconnecting...");
                socketHandler.closeConnection();
                System.exit(0);
            }
        });
    }
    
    // --- HÀM MỚI: Tạo Panel Thông Tin Cá Nhân ---
    private JPanel createInfoPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);
        panel.setBorder(new CompoundBorder(
                new EmptyBorder(5, 10, 5, 10),
                new MatteBorder(0, 0, 1, 0, new Color(144, 202, 249))
        ));
        
        welcomeLabel = new JLabel("Chào, " + currentUser.getUsername());
        welcomeLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        welcomeLabel.setForeground(new Color(33, 33, 33));
        
        scoreLabel = new JLabel(String.format("Tổng điểm: %d | Thắng: %d", 
                                       currentUser.getTotalScore(), currentUser.getTotalWins()));
        scoreLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        scoreLabel.setForeground(new Color(66, 66, 66));
        
        panel.add(welcomeLabel, BorderLayout.WEST);
        panel.add(scoreLabel, BorderLayout.EAST);
        return panel;
    }
    
    // --- HÀM MỚI: Tạo Panel Online ---
    private JPanel createOnlineListPanel() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setPreferredSize(new Dimension(250, 0));
        panel.setOpaque(false);
        panel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(100, 181, 246)),
                "Người chơi Online",
                TitledBorder.LEFT, TitledBorder.TOP,
                new Font("Segoe UI", Font.BOLD, 14),
                new Color(33, 33, 33)
        ));
        
        userListModel = new DefaultListModel<>();
        userJList = new JList<>(userListModel);
        userJList.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        userJList.setCellRenderer(new UserCellRenderer());
        
        JScrollPane scrollPane = new JScrollPane(userJList);
        scrollPane.setBorder(new LineBorder(new Color(187, 222, 251)));
        
        btnInvite = new JButton("Thách Đấu");
        btnInvite.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnInvite.setBackground(new Color(25, 118, 210));
        btnInvite.setForeground(Color.WHITE);
        btnInvite.setFocusPainted(false);
        btnInvite.setBorder(new EmptyBorder(8, 8, 8, 8));
        btnInvite.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        // Hiệu ứng hover cho nút
        btnInvite.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btnInvite.setBackground(new Color(30, 136, 229));
            }

            @Override
            public void mouseExited(java.awt.event.MouseEvent evt) {
                btnInvite.setBackground(new Color(25, 118, 210));
            }
        });
        
        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(btnInvite, BorderLayout.SOUTH);
        return panel;
    }

    // --- HÀM MỚI: Tạo Panel Bảng Xếp Hạng ---
    private JPanel createRankingPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);
        panel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(100, 181, 246)),
                "Bảng Xếp Hạng",
                TitledBorder.LEFT, TitledBorder.TOP,
                new Font("Segoe UI", Font.BOLD, 14),
                new Color(33, 33, 33)
        ));
        
        // Tạo Bảng (JTable)
        String[] columnNames = {"Hạng", "Tên Người Chơi", "Tổng Điểm", "Trận Thắng"};
        rankingTableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
               return false; // Không cho phép sửa
            }
        };
        
        rankingTable = new JTable(rankingTableModel);
        rankingTable.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        rankingTable.setRowHeight(28);
        rankingTable.setGridColor(new Color(224, 224, 224));
        
        JTableHeader header = rankingTable.getTableHeader();
        header.setBackground(new Color(25, 118, 210));
        header.setForeground(Color.WHITE);
        header.setFont(new Font("Segoe UI", Font.BOLD, 14));
        
        JScrollPane scrollPane = new JScrollPane(rankingTable);
        scrollPane.setBorder(new LineBorder(new Color(187, 222, 251)));
        panel.add(scrollPane, BorderLayout.CENTER);
        
        // (Bạn có thể thêm nút "Làm mới" ở đây nếu muốn)
        
        return panel;
    }
    
    // Nút "Thách Đấu" được click
    private void onInviteClick(ActionEvent e) {
        User selectedUser = userJList.getSelectedValue();
        
        if (selectedUser == null) {
            JOptionPane.showMessageDialog(this, "Hãy chọn một người chơi để thách đấu.");
            return;
        }
        
        if (selectedUser.getUsername().equals(currentUser.getUsername())) {
            JOptionPane.showMessageDialog(this, "Bạn không thể tự thách đấu chính mình.");
            return;
        }
        
        // Gửi Request "INVITE"
        System.out.println("Gửi lời mời tới: " + selectedUser.getUsername());
        socketHandler.sendRequest(new Request("INVITE", selectedUser.getUsername()));
    }
    
    // --- Phương thức được SocketHandler gọi ---

    // Cập nhật JList với danh sách mới
    public void updateOnlineList(List<User> userList) {
        System.out.println("[UI] updateOnlineList() được gọi. Số user: " + userList.size());
        userListModel.clear();
        for (User user : userList) {
            System.out.println(" - " + user.getUsername() + ": " + user.getStatus());
            userListModel.addElement(user);
        }
    }
    
    // Hiển thị popup khi có lời mời
    public void showInvitePopup(String inviterUsername) {
        int choice = JOptionPane.showConfirmDialog(
            this, 
            inviterUsername + " muốn thách đấu bạn. Bạn có đồng ý?", 
            "Lời Mời Thách Đấu", 
            JOptionPane.YES_NO_OPTION
        );

        String responseType = (choice == JOptionPane.YES_OPTION) ? "ACCEPT" : "REJECT";
        
        // Gửi phản hồi lại cho Server
        // Dữ liệu là 1 mảng String: [người mời, câu trả lời]
        String[] responseData = {inviterUsername, responseType};
        socketHandler.sendRequest(new Request("INVITE_RESPONSE", responseData));
    }
    
    // --- HÀM MỚI: Cập nhật Bảng Xếp Hạng ---
    public void updateRankingTable(List<User> rankings) {
        // Xóa dữ liệu cũ
        rankingTableModel.setRowCount(0); 
        
        // Thêm dữ liệu mới
        int rank = 1;
        for (User user : rankings) {
            rankingTableModel.addRow(new Object[]{
                rank++,
                user.getUsername(),
                user.getTotalScore(),
                user.getTotalWins()
            });
        }
    }
    
    public void updateCurrentUserInfo(User user) {
        this.currentUser = user;
        scoreLabel.setText(String.format("Tổng điểm: %d | Thắng: %d", 
                            currentUser.getTotalScore(), currentUser.getTotalWins()));
        
        scoreLabel.revalidate();
        scoreLabel.repaint();
    }
    
    // (Tùy chọn) Lớp nội bộ để hiển thị JList đẹp hơn
    class UserCellRenderer extends DefaultListCellRenderer {
        @Override
        public java.awt.Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
            super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
            if (value instanceof User) {
                User user = (User) value;
                setText(String.format("%s (%d điểm) - [%s]", user.getUsername(), user.getTotalScore(), user.getStatus()));
            }
            return this;
        }
    }
}
