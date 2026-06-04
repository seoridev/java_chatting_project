package view.panel;

import app.Application;
import domain.User;
import dto.request.GetRoomUsersUserRequest;
import dto.request.whisper.WhisperChatCreateRequest;

import javax.swing.*;
import java.awt.*;
import java.util.List;


import dto.request.whisper.WhisperChatCreateRequest;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class ChatRoomUserListPanel extends JPanel {

    private final String chatRoomName;
    private JPanel tablePanel;
    private JScrollPane scrollPane;
    private JButton refreshBtn;

    public ChatRoomUserListPanel(String chatRoomName) {

        this.chatRoomName = chatRoomName;

        setLayout(new BorderLayout());
        setBackground(new Color(254, 232, 0)); // 노란색

        // =============================
        // 헤더
        // =============================
        JLabel title = new JLabel("사용자 목록");
        title.setFont(new Font("맑은 고딕", Font.BOLD, 15));
        title.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));

        refreshBtn = new JButton("새로고침");
        refreshBtn.setFont(new Font("맑은 고딕", Font.PLAIN, 12));
        refreshBtn.setFocusPainted(false);
        refreshBtn.setBackground(Color.WHITE);
        refreshBtn.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(254, 232, 0));
        header.add(title, BorderLayout.WEST);
        header.add(refreshBtn, BorderLayout.EAST);
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, new Color(230, 190, 0)));

        add(header, BorderLayout.NORTH);

        // =============================
        // 리스트 영역 (카드 Stack)
        // =============================
        tablePanel = new JPanel();
        tablePanel.setLayout(new BoxLayout(tablePanel, BoxLayout.Y_AXIS));
        tablePanel.setBackground(Color.WHITE);

        scrollPane = new JScrollPane(tablePanel);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getViewport().setBackground(Color.WHITE);

        add(scrollPane, BorderLayout.CENTER);

        refreshBtn.addActionListener(e -> requestUserList());
    }

    // 서버 요청
    public void requestUserList() {
        Application.sender.sendMessage(new GetRoomUsersUserRequest(chatRoomName));
    }

    // =============================
    // 카드 한 장 생성 (높이 20px 버전)
    // =============================
    private JPanel createUserRow(User user) {

        int CARD_HEIGHT = 20;

        JPanel card = new JPanel(new BorderLayout()) {
            @Override
            public Dimension getMaximumSize() {
                return new Dimension(Integer.MAX_VALUE, CARD_HEIGHT);
            }

            @Override
            public Dimension getPreferredSize() {
                return new Dimension(getParent() != null ? getParent().getWidth() : 0, CARD_HEIGHT);
            }
        };

        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));

        JLabel nameLabel = new JLabel(user.getNickname() + " (" + user.getId() + ")");
        nameLabel.setFont(new Font("맑은 고딕", Font.PLAIN, 12));

        card.add(nameLabel, BorderLayout.WEST);

        // === 우클릭 팝업 메뉴 ===
        JPopupMenu popup = new JPopupMenu();
        JMenuItem whisperItem = new JMenuItem("귓속말");
        popup.add(whisperItem);

        whisperItem.addActionListener(e -> {
            String myId = Application.me.getId();   // 필요시 getUserId()로 변경
            String targetId = user.getId();

            if (myId.equals(targetId)) {
                JOptionPane.showMessageDialog(
                        ChatRoomUserListPanel.this,
                        "자기 자신에게는 귓속말을 보낼 수 없습니다.",
                        "알림",
                        JOptionPane.INFORMATION_MESSAGE
                );
                return;
            }

            // 현재 패널이 담당하는 방 이름(chatRoomName)을 parent로 사용
            WhisperChatCreateRequest req =
                    new WhisperChatCreateRequest(myId, targetId, chatRoomName);

            Application.sender.sendMessage(req);
        });

        card.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                card.setBackground(new Color(245, 245, 245));
            }

            @Override
            public void mouseExited(MouseEvent e) {
                card.setBackground(Color.WHITE);
            }

            @Override
            public void mousePressed(MouseEvent e) {
                if (e.isPopupTrigger()) {
                    popup.show(card, e.getX(), e.getY());
                }
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                if (e.isPopupTrigger()) {
                    popup.show(card, e.getX(), e.getY());
                }
            }
        });

        // 아래 구분선
        JPanel line = new JPanel();
        line.setBackground(new Color(235, 235, 235));
        line.setPreferredSize(new Dimension(1, 1));

        JPanel container = new JPanel(new BorderLayout());
        container.setOpaque(false);
        container.add(card, BorderLayout.CENTER);
        container.add(line, BorderLayout.SOUTH);

        container.setMaximumSize(new Dimension(Integer.MAX_VALUE, CARD_HEIGHT + 1));

        return container;
    }

    
//    private JPanel createUserRow(User user) {
//
//        int CARD_HEIGHT = 20;
//
//        JPanel card = new JPanel(new BorderLayout()) {
//            @Override
//            public Dimension getMaximumSize() {
//                // 가로는 스크롤 영역 전체, 세로는 고정 20px
//                return new Dimension(Integer.MAX_VALUE, CARD_HEIGHT);
//            }
//
//            @Override
//            public Dimension getPreferredSize() {
//                return new Dimension(getParent() != null ? getParent().getWidth() : 0, CARD_HEIGHT);
//            }
//        };
//
//        card.setBackground(Color.WHITE);
//        card.setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
//
//        JLabel nameLabel = new JLabel(user.getNickname() + " (" + user.getId() + ")");
//        nameLabel.setFont(new Font("맑은 고딕", Font.PLAIN, 12));
//
//        card.add(nameLabel, BorderLayout.WEST);
//
//        // hover 효과
//        card.addMouseListener(new java.awt.event.MouseAdapter() {
//            @Override
//            public void mouseEntered(java.awt.event.MouseEvent e) {
//                card.setBackground(new Color(245, 245, 245));
//            }
//
//            @Override
//            public void mouseExited(java.awt.event.MouseEvent e) {
//                card.setBackground(Color.WHITE);
//            }
//        });
//
//        // 아래 구분선
//        JPanel line = new JPanel();
//        line.setBackground(new Color(235, 235, 235));
//        line.setPreferredSize(new Dimension(1, 1));
//
//        JPanel container = new JPanel(new BorderLayout());
//        container.setOpaque(false);
//        container.add(card, BorderLayout.CENTER);
//        container.add(line, BorderLayout.SOUTH);
//
//        // 컨테이너도 가로 스크롤 못 생기게 제한
//        container.setMaximumSize(new Dimension(Integer.MAX_VALUE, CARD_HEIGHT + 1));
//
//        return container;
//    }



    // =============================
    // 최종 리스트 출력
    // =============================
    public void paintChatUsers(List<User> chatUsers) {

        tablePanel.removeAll();

        if (chatUsers == null || chatUsers.isEmpty()) {

            JLabel empty = new JLabel("현재 참여 중인 사용자가 없습니다.");
            empty.setFont(new Font("맑은 고딕", Font.ITALIC, 12));
            empty.setForeground(new Color(140, 140, 140));

            JPanel emptyRow = new JPanel(new BorderLayout());
            emptyRow.setOpaque(false);
            emptyRow.add(empty, BorderLayout.CENTER);
            emptyRow.setBorder(BorderFactory.createEmptyBorder(16, 12, 16, 12));

            tablePanel.add(emptyRow);

        } else {

            for (User user : chatUsers) {
                tablePanel.add(createUserRow(user));
            }
        }

        tablePanel.revalidate();
        tablePanel.repaint();
    }
}
