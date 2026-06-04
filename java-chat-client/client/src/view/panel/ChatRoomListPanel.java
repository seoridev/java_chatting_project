package view.panel;

import app.Application;
import domain.ChatRoom;
import dto.request.EnterChatRequest;
import dto.request.RefreshRequest;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class ChatRoomListPanel extends JPanel {

    private JPanel listPanel;

    public JButton refreshBtn;
    public JButton enterBtn;
    public JButton createBtn;

    public static view.frame.CreateChatFrame createChatFrame;
    public static view.frame.EnterChatFrame enterChatFrame;

    public ChatRoomListPanel(JFrame frame) {

        createChatFrame = new view.frame.CreateChatFrame();
        enterChatFrame = new view.frame.EnterChatFrame();

        setLayout(new BorderLayout());
        setBackground(Color.WHITE);

        // ==============================
        // 상단 영역: 제목 + 버튼 3개
        // ==============================
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(Color.WHITE);
        topPanel.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));

        JLabel title = new JLabel("오픈채팅");
        title.setFont(new Font("맑은 고딕", Font.BOLD, 22));

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        btnPanel.setOpaque(false);

        refreshBtn = new JButton("새로고침");
        enterBtn   = new JButton("입장");
        createBtn  = new JButton("생성");

        refreshBtn.setBackground(Color.WHITE);
        enterBtn.setBackground(Color.WHITE);
        createBtn.setBackground(new Color(245, 245, 245));

        btnPanel.add(refreshBtn);
        btnPanel.add(enterBtn);
        btnPanel.add(createBtn);

        topPanel.add(title, BorderLayout.WEST);
        topPanel.add(btnPanel, BorderLayout.EAST);

        add(topPanel, BorderLayout.NORTH);

        // 버튼 이벤트
        refreshBtn.addActionListener(e -> {
            if (Application.me != null) {
                Application.sender.sendMessage(new RefreshRequest(Application.me.getId()));
            }
        });

        enterBtn.addActionListener(e -> enterChatFrame.setVisible(true));
        createBtn.addActionListener(e -> createChatFrame.setVisible(true));

        // ==============================
        // 채팅방 리스트 (스크롤)
        // ==============================
        listPanel = new JPanel();
        listPanel.setLayout(new BoxLayout(listPanel, BoxLayout.Y_AXIS));
        listPanel.setBackground(Color.WHITE);

        JScrollPane scrollPane = new JScrollPane(listPanel);
        scrollPane.setBorder(null);
        scrollPane.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.getVerticalScrollBar().setUnitIncrement(24);

        add(scrollPane, BorderLayout.CENTER);
    }

    // ---------------------------------------------------
    //           ⭐ 카드 스타일 ChatRoomCard
    // ---------------------------------------------------
    class ChatRoomCard extends JPanel {

        public ChatRoomCard(String roomName, MouseAdapter adapter) {

            setLayout(new BorderLayout());

            // 일정한 높이 통일 (예: 70px)
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 70));
            setPreferredSize(new Dimension(0, 70));
            setMinimumSize(new Dimension(0, 70));

            setBackground(Color.WHITE);
            setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(230, 230, 230)));

            JLabel label = new JLabel(roomName);
            label.setFont(new Font("맑은 고딕", Font.BOLD, 16));
            label.setBorder(BorderFactory.createEmptyBorder(0, 20, 0, 20));

            add(label, BorderLayout.CENTER);
            addMouseListener(adapter);

            // ⭐ hover 효과
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    setBackground(new Color(245, 245, 245));
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    setBackground(Color.WHITE);
                }
            });
        }
    }

    // ---------------------------------------------------
    //     채팅방 리스트 그리기
    // ---------------------------------------------------
    public void paintChatRoomList() {
        listPanel.removeAll();

        for (ChatRoom cr : Application.chatRooms) {

            String name = cr.getRoomName();
            if (name.trim().matches("\\d+")) continue;

            String finalName = name.split("\\|")[0];

            ChatRoomCard card = new ChatRoomCard(finalName, new ChatRoomMouseAdapter(finalName));

            listPanel.add(card);
            listPanel.add(Box.createVerticalStrut(5)); // 카드 간격
        }

        listPanel.revalidate();
        listPanel.repaint();
    }

    // ---------------------------------------------------
    //              채팅방 클릭 시 입장
    // ---------------------------------------------------
    class ChatRoomMouseAdapter extends MouseAdapter {

        String chatRoomName;

        public ChatRoomMouseAdapter(String chatRoomName) {
            this.chatRoomName = chatRoomName;
        }

        @Override
        public void mouseClicked(MouseEvent e) {

            if (Application.chatPanelMap.containsKey(chatRoomName)) {
                JOptionPane.showMessageDialog(null,
                        "이미 열려있는 채팅방입니다.",
                        "알림",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }

            Application.sender.sendMessage(new EnterChatRequest(chatRoomName, Application.me.getId()));
        }
    }
}
