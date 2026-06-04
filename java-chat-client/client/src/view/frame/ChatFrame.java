package view.frame;

import view.panel.ChatPanel;
import view.panel.ChatRoomUserListPanel;
import view.panel.InvitePanel;

import javax.swing.*;

import app.Application;
import domain.User;
import dto.request.GetRoomUsersUserRequest;
import dto.request.admin.GetAllUsersRequest; // 혹시 필요 없으면 삭제해도 됨
import network.MessageSender;

import java.awt.*;
import java.awt.event.*;
import java.util.List;

public class ChatFrame extends JFrame implements WindowListener {

    private final String chatRoomName;

    private ChatPanel chatPanel;
    private ChatRoomUserListPanel chatRoomUserListPanel;
    private InvitePanel invitePanel;

    // 🔍 검색 UI 컴포넌트
    private JTextField searchField;
    private JButton searchBtn;
    private JButton prevBtn;
    private JButton nextBtn;
    private JLabel searchStatusLabel;

    // ▶ 참여자 목록 / 초대 프레임
    private JFrame userListFrame;
    private JFrame inviteFrame;


    public ChatFrame(String chatRoomName) {

        super(chatRoomName);
        this.chatRoomName = chatRoomName;
        Application.currentOpenRoomName = chatRoomName;

        // 기본 설정
        setSize(450, 850);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        Container content = getContentPane();
        content.setBackground(new Color(254, 232, 0));
        content.setLayout(new BorderLayout());

        Application.openChatFrames.put(chatRoomName, this);

        // ===========================
        //   상단 영역 (두 줄)
        //   1줄: [참여 목록] [초대] (우측 정렬)
        //   2줄: 검색바 (기존 유지)
        // ===========================
        JPanel topContainer = new JPanel();
        topContainer.setLayout(new BoxLayout(topContainer, BoxLayout.Y_AXIS));
        topContainer.setBackground(new Color(254, 232, 0));

        // --- 1줄: 참여 목록 / 초대 버튼 ---
        JPanel topButtonRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 5, 5));
        topButtonRow.setOpaque(false);

        JButton userListBtn = new JButton("참여 목록");
        JButton inviteBtn = new JButton("초대");

        topButtonRow.add(userListBtn);
        topButtonRow.add(inviteBtn);

        // --- 2줄: 검색 패널 (기존 로직 그대로) ---
        JPanel searchPanel = new JPanel();
        searchPanel.setLayout(new BorderLayout(5, 0));
        searchPanel.setBackground(new Color(254, 232, 0));

        searchField = new JTextField();
        searchField.setFont(new Font("맑은 고딕", Font.PLAIN, 12));
        searchPanel.add(searchField, BorderLayout.CENTER);

        searchBtn = new JButton("검색");
        searchBtn.setMargin(new Insets(2, 8, 2, 8));

        prevBtn = new JButton("<");
        prevBtn.setMargin(new Insets(2, 6, 2, 6));

        nextBtn = new JButton(">");
        nextBtn.setMargin(new Insets(2, 6, 2, 6));

        searchStatusLabel = new JLabel("0/0");
        searchStatusLabel.setFont(new Font("맑은 고딕", Font.PLAIN, 11));
        searchStatusLabel.setHorizontalAlignment(SwingConstants.CENTER);
        searchStatusLabel.setPreferredSize(new Dimension(40, 20));

        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 3, 3));
        rightPanel.setOpaque(false);
        rightPanel.add(searchBtn);
        rightPanel.add(prevBtn);
        rightPanel.add(nextBtn);
        rightPanel.add(searchStatusLabel);

        searchPanel.add(rightPanel, BorderLayout.EAST);

        // topContainer에 두 줄 추가
        topContainer.add(topButtonRow);
        topContainer.add(searchPanel);

        content.add(topContainer, BorderLayout.NORTH);

        // ===========================
        //   가운데: 채팅 영역
        //   (좌우 여백 없이 꽉 채우기)
        // ===========================
        chatPanel = new ChatPanel(this, chatRoomName);
        content.add(chatPanel, BorderLayout.CENTER);

        // Application 맵 등록
        Application.chatPanelMap.put(chatRoomName, chatPanel);

        // 참여자 목록 패널은 미리 하나 만들어두고 매핑에 넣어둔다.
        // (서버에서 참여자 목록을 업데이트할 때 사용)
        chatRoomUserListPanel = new ChatRoomUserListPanel(chatRoomName);
        Application.chatRoomUserListPanelMap.put(chatRoomName, chatRoomUserListPanel);
        
     // ★ 캐싱된 USER_LIST가 있다면 방금 생성한 userListPanel에 즉시 적용
        List<User> cachedUsers = Application.cachedUserList.get(chatRoomName);
        if (cachedUsers != null) {
            chatRoomUserListPanel.paintChatUsers(cachedUsers);
            System.out.println("[ChatFrame] 캐싱된 USER_LIST 적용 → " + chatRoomName);
        }


        // 초대 패널도 미리 생성
        invitePanel = new InvitePanel(chatRoomName);

        // 🔍 검색 이벤트 연결
        bindSearchActions();

        // Ctrl+F 단축키로 검색창 포커스
        bindCtrlFShortcut();

        // 상단 버튼 동작
        userListBtn.addActionListener(e -> openUserListFrame());
        inviteBtn.addActionListener(e -> openInviteFrame());

        addWindowListener(this);

        setVisible(true);
        
     // 방 입장 시 자동으로 참여자 목록 요청
        new MessageSender(Application.socket)
                .sendMessage(new GetRoomUsersUserRequest(chatRoomName));

    }

    // ===========================
    //   참여자 목록 프레임 열기
    // ===========================
    private void openUserListFrame() {
        if (userListFrame == null) {
            userListFrame = new JFrame("참여자 목록 - " + chatRoomName);
            userListFrame.setSize(320, 400);
            userListFrame.setLocationRelativeTo(this);
            userListFrame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

            userListFrame.getContentPane().setLayout(new BorderLayout());
            userListFrame.getContentPane().add(chatRoomUserListPanel, BorderLayout.CENTER);

            userListFrame.addWindowListener(new WindowAdapter() {
                @Override
                public void windowClosed(WindowEvent e) {
                    userListFrame = null;
                }
            });
        }

        userListFrame.setVisible(true);
        userListFrame.toFront();

        // 🔥🔥🔥 여기 추가: 참여자 목록 요청
        try {
            new network.MessageSender(Application.socket)
                    .sendMessage(new GetRoomUsersUserRequest(chatRoomName));
        } catch (Exception ex) {
            System.err.println("참여자 목록 요청 실패: " + ex.getMessage());
        }
    }


    // ===========================
    //   초대 프레임 열기
    // ===========================
    private void openInviteFrame() {
        if (inviteFrame == null) {
            inviteFrame = new JFrame("초대 - " + chatRoomName);
            inviteFrame.setSize(350, 150);
            inviteFrame.setLocationRelativeTo(this);
            inviteFrame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

            inviteFrame.getContentPane().setLayout(new BorderLayout());
            inviteFrame.getContentPane().add(invitePanel, BorderLayout.CENTER);

            inviteFrame.addWindowListener(new WindowAdapter() {
                @Override
                public void windowClosed(WindowEvent e) {
                    inviteFrame = null;
                }

                @Override
                public void windowClosing(WindowEvent e) {
                    // dispose() 호출 후 windowClosed에서 null 처리
                }
            });
        }

        inviteFrame.setVisible(true);
        inviteFrame.toFront();
    }

    // ===========================
    //   검색 관련 바인딩
    // ===========================
    private void bindSearchActions() {
        // 검색 버튼
        searchBtn.addActionListener(e -> {
            String keyword = searchField.getText();
            chatPanel.performSearch(keyword);
            updateSearchStatus();
        });

        // 엔터 눌러도 검색
        searchField.addActionListener(e -> {
            String keyword = searchField.getText();
            chatPanel.performSearch(keyword);
            updateSearchStatus();
        });

        // 이전 결과
        prevBtn.addActionListener(e -> {
            chatPanel.gotoPrevSearchResult();
            updateSearchStatus();
        });

        // 다음 결과
        nextBtn.addActionListener(e -> {
            chatPanel.gotoNextSearchResult();
            updateSearchStatus();
        });
    }

    private void bindCtrlFShortcut() {
        JRootPane root = getRootPane();

        root.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                .put(KeyStroke.getKeyStroke(KeyEvent.VK_F, InputEvent.CTRL_DOWN_MASK), "focusSearch");

        root.getActionMap().put("focusSearch", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                searchField.requestFocusInWindow();
                searchField.selectAll();
            }
        });
    }

    private void updateSearchStatus() {
        int total = chatPanel.getSearchResultCount();
        int idx = chatPanel.getCurrentSearchIndex();

        if (total == 0 || idx < 0) {
            searchStatusLabel.setText("0/0");
        } else {
            searchStatusLabel.setText((idx + 1) + "/" + total);
        }
    }

    public ChatPanel getChatPanel() {
        return chatPanel;
    }

    public ChatRoomUserListPanel getChatRoomUserListPanel() {
        return chatRoomUserListPanel;
    }

    // ===========================
    //   WindowListener 구현
    // ===========================
    @Override
    public void windowOpened(WindowEvent e) { }

    @Override
    public void windowClosing(WindowEvent e) { }

    @Override
    public void windowClosed(WindowEvent e) {
        Application.chatPanelMap.remove(chatRoomName);
        Application.chatRoomUserListPanelMap.remove(chatRoomName);
        Application.openChatFrames.remove(chatRoomName);

        System.out.println("[클라이언트 채팅 프레임] Chat room closed: " + chatRoomName);

        // 보조 프레임도 같이 정리
        if (userListFrame != null) {
            userListFrame.dispose();
            userListFrame = null;
        }
        if (inviteFrame != null) {
            inviteFrame.dispose();
            inviteFrame = null;
        }
    }

    @Override
    public void windowIconified(WindowEvent e) { }

    @Override
    public void windowDeiconified(WindowEvent e) { }

    @Override
    public void windowActivated(WindowEvent e) { }

    @Override
    public void windowDeactivated(WindowEvent e) { }
}
