// view.frame.MainFrame
package view.frame;

import javax.swing.*;
import java.awt.*;
import java.net.URL;
import java.util.Map;

import app.Application;
import view.frame.friend.AddFriendFrame;
import view.panel.ChatRoomListPanel;
import view.panel.FriendListPanel;
import view.panel.PrivateChatRoomListPanel;
import dto.request.RefreshRequest;
import dto.request.friend.FriendListRequest;
import util.WeatherUtil;

public class MainFrame extends JFrame {

    public static ChatRoomListPanel chatRoomListPanel;

    private JPanel mainPanel;
    private JPanel friendsPanel;
    private JPanel chatTabPanel;   // 채팅 탭 화면
    private JPanel roomsPanel;     // 오픈채팅 화면
    private CardLayout cardLayout;

    public MainFrame() {

        setTitle("Main Frame");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setBounds(100, 100, 510, 700);
        getContentPane().setLayout(new BorderLayout());

        // ========================
        // 1. 왼쪽 사이드바
        // ========================
        JPanel sidebar = new JPanel();
        sidebar.setPreferredSize(new Dimension(65, 700));
        sidebar.setBackground(new Color(237, 237, 237));
        sidebar.setLayout(new GridLayout(6, 1));

        ImageIcon friendIcon = new ImageIcon(getClass().getResource("/image/friendIcon.png"));
        ImageIcon chatIcon = new ImageIcon(getClass().getResource("/image/chatIcon.png"));
        ImageIcon settingIcon = new ImageIcon(getClass().getResource("/image/setting.png"));

        friendIcon = resizeIcon(friendIcon, 30, 30);
        chatIcon = resizeIcon(chatIcon, 30, 30);
        settingIcon = resizeIcon(settingIcon, 30, 30);

        // 친구 버튼
        JButton friendBtn = new JButton(friendIcon);
        friendBtn.setBackground(new Color(237, 237, 237));
        friendBtn.setBorderPainted(false);
        friendBtn.setFocusPainted(false);
        friendBtn.addActionListener(e -> cardLayout.show(mainPanel, "FRIENDS"));
        sidebar.add(friendBtn);

        // 채팅 버튼
        JButton chatBtn = new JButton(chatIcon);
        chatBtn.setBackground(new Color(237, 237, 237));
        chatBtn.setBorderPainted(false);
        chatBtn.setFocusPainted(false);
        chatBtn.addActionListener(e -> {
            cardLayout.show(mainPanel, "CHAT");

            JPanel tabContentPanel = (JPanel) ((BorderLayout) chatTabPanel.getLayout())
                    .getLayoutComponent(BorderLayout.CENTER);

            CardLayout tabCard = (CardLayout) tabContentPanel.getLayout();
            tabCard.show(tabContentPanel, "PRIVATE_CHAT_LIST");
        });
        sidebar.add(chatBtn);

        sidebar.add(new JLabel(""));
        sidebar.add(new JLabel(""));
        sidebar.add(new JLabel(""));
        
        JButton settingBtn = new JButton(settingIcon);
        settingBtn.setBackground(new Color(237, 237, 237));
        settingBtn.setBorderPainted(false);
        settingBtn.setFocusPainted(false);
        settingBtn.addActionListener(e -> {
        	if (Application.settingFrame == null || !Application.settingFrame.isDisplayable()) {
                Application.settingFrame = new SettingFrame();
            }

            Application.settingFrame.setVisible(true);
        });
        sidebar.add(settingBtn);


        getContentPane().add(sidebar, BorderLayout.WEST);

        // ========================
        // 2. CardLayout 메인 영역
        // ========================
        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);
        getContentPane().add(mainPanel, BorderLayout.CENTER);

        // ========================
        // 3. FRIENDS 화면
        // ========================
        friendsPanel = new JPanel(new BorderLayout());

        JPanel friendTopPanel = new JPanel(new BorderLayout());
        friendTopPanel.setBackground(Color.WHITE);
        JLabel friendTitle = new JLabel("친구", SwingConstants.LEFT);
        friendTitle.setFont(new Font("맑은 고딕", Font.BOLD, 24));
        friendTitle.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 10));

        JButton addFriendBtn = new JButton("친구추가");
        addFriendBtn.setBackground(Color.WHITE);
        addFriendBtn.addActionListener(e -> {
            if (Application.addFriendFrame == null || !Application.addFriendFrame.isDisplayable()) {
                Application.addFriendFrame = new AddFriendFrame();
            }
            Application.addFriendFrame.setVisible(true);
        });

        JButton refreshFriendBtn = new JButton("새로고침");
        refreshFriendBtn.setBackground(Color.WHITE);
        refreshFriendBtn.addActionListener(e -> {
            if (Application.me != null) {
                Application.sender.sendMessage(new FriendListRequest(Application.me.getId()));
            }
        });

        JPanel friendRightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        friendRightPanel.setOpaque(false);
        friendRightPanel.add(addFriendBtn);
        friendRightPanel.add(refreshFriendBtn);

        friendTopPanel.add(friendTitle, BorderLayout.WEST);
        friendTopPanel.add(friendRightPanel, BorderLayout.EAST);

        
     // ========================
     // 친구 패널 상단 날씨 (좌: 아이콘+텍스트 / 우: 콤보박스)
     // ========================
     JPanel weatherContainer = new JPanel(new BorderLayout());
     weatherContainer.setOpaque(false);
     weatherContainer.setBorder(BorderFactory.createEmptyBorder(5, 15, 5, 10));

     // --- 왼쪽 패널: 아이콘 + 글자 ---
     JPanel weatherLeft = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
     weatherLeft.setOpaque(false);

     // --- 오른쪽 패널: 콤보박스 ---
     JPanel weatherRight = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
     weatherRight.setOpaque(false);

     // --- 한글 도시 목록 ---
     String[] displayCities = {"서울", "부산", "인천", "대구", "대전", "광주", "울산", "제주"};

     // --- API 요청용 영어 매핑 ---
     Map<String, String> cityMap = Map.of(
             "서울", "Seoul",
             "부산", "Busan",
             "인천", "Incheon",
             "대구", "Daegu",
             "대전", "Daejeon",
             "광주", "Gwangju",
             "울산", "Ulsan",
             "제주", "Jeju"
     );

     // --- 아이콘 ---
     JLabel iconLabel = new JLabel();

     // --- 텍스트 ---
     JLabel weatherText = new JLabel();
     weatherText.setFont(new Font("맑은 고딕", Font.BOLD, 13));

     // 왼쪽 패널에 순서대로 추가
     weatherLeft.add(iconLabel);
     weatherLeft.add(weatherText);

     // --- 콤보박스(오른쪽 정렬) ---
     JComboBox<String> cityBox = new JComboBox<>(displayCities);
     cityBox.setPreferredSize(new Dimension(90, 25));
     weatherRight.add(cityBox);

     // 컨테이너에 좌/우 패널 배치
     weatherContainer.add(weatherLeft, BorderLayout.WEST);
     weatherContainer.add(weatherRight, BorderLayout.EAST);

     // ========================
     // 날씨 로딩 함수
     // ========================
     Runnable loadWeather = () -> {
         String cityKo = (String) cityBox.getSelectedItem();
         String cityEn = cityMap.get(cityKo);

         WeatherUtil.WeatherInfo info = WeatherUtil.getWeather(cityEn);

         // 아이콘 로딩
         try {
             URL url = new URL(info.iconUrl);
             Image img = new ImageIcon(url).getImage().getScaledInstance(24, 24, Image.SCALE_SMOOTH);
             iconLabel.setIcon(new ImageIcon(img));
         } catch (Exception ignored) {}

         weatherText.setText(cityKo + " · " + info.text + " " + info.temp + "°C");
     };

     // 첫 로딩 실행
     loadWeather.run();

     // 도시 변경 시 재로딩
     cityBox.addActionListener(e -> loadWeather.run());

     // ===== 메인 친구 패널 상단에 날씨 추가 =====
     friendTopPanel.add(weatherContainer, BorderLayout.SOUTH);

        
        
        
        
        friendsPanel.add(friendTopPanel, BorderLayout.NORTH);

        Application.friendListPanel = new FriendListPanel();
        friendsPanel.add(Application.friendListPanel, BorderLayout.CENTER);

        mainPanel.add(friendsPanel, "FRIENDS");

        // ========================
        // 4. CHAT 탭 (상단 탭 + 빈 내용)
        // ========================
     // CHAT 탭 화면
        chatTabPanel = new JPanel(new BorderLayout());

        // 상단 탭
        JPanel topTabPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 10));
        topTabPanel.setBackground(Color.WHITE);

        JButton chatTabBtn = new JButton("채팅");
        chatTabBtn.setFont(new Font("배달의민족 주아", Font.PLAIN, 23));
        chatTabBtn.setBackground(new Color(255, 255, 255));
        chatTabBtn.setBorderPainted(false);
        chatTabBtn.setFocusPainted(false);
        
        
        JButton openChatTabBtn = new JButton("오픈채팅");
        openChatTabBtn.setFont(new Font("배달의민족 주아", Font.PLAIN, 23));
        openChatTabBtn.setBackground(new Color(255, 255, 255));
        openChatTabBtn.setBorderPainted(false);
        openChatTabBtn.setFocusPainted(false);

        chatTabBtn.setFocusPainted(false);
        openChatTabBtn.setFocusPainted(false);

        topTabPanel.add(chatTabBtn);
        topTabPanel.add(openChatTabBtn);

        chatTabPanel.add(topTabPanel, BorderLayout.NORTH);

        // ========================
        // 아래쪽 콘텐츠 영역 (CardLayout)
        // ========================
        JPanel tabContentPanel = new JPanel(new CardLayout());
        chatTabPanel.add(tabContentPanel, BorderLayout.CENTER);

        CardLayout tabCard = (CardLayout) tabContentPanel.getLayout();

        // 기본 CHAT 빈 화면
        JPanel chatEmptyPanel = new JPanel();
        chatEmptyPanel.add(new JLabel("채팅 패널 (추후 구현 예정)"));
        
        Application.privateChatRoomListPanel = new PrivateChatRoomListPanel(this);


        // 오픈채팅 목록 패널
        chatRoomListPanel = new ChatRoomListPanel(this);

        tabContentPanel.add(Application.privateChatRoomListPanel, "PRIVATE_CHAT_LIST");
        tabContentPanel.add(chatRoomListPanel, "OPENCHAT_LIST");

        // 탭 이벤트
        chatTabBtn.addActionListener(e -> {
            tabCard.show(tabContentPanel, "PRIVATE_CHAT_LIST");

            // 1:1 채팅방 목록 요청 (서버 통신)
            if (Application.me != null) {
                Application.sender.sendMessage(
                    new dto.request.privatechat.PrivateChatRoomListRequest(Application.me.getId())
                );
            }
        });
        openChatTabBtn.addActionListener(e -> {
            tabCard.show(tabContentPanel, "OPENCHAT_LIST");

            // 오픈채팅 새로고침 요청
            if (Application.me != null) {
                Application.sender.sendMessage(new RefreshRequest(Application.me.getId()));
            }
        });

        // mainPanel에 CHAT 화면 등록
        mainPanel.add(chatTabPanel, "CHAT");
        
        
        cardLayout.show(mainPanel, "FRIENDS");
    }

    private ImageIcon resizeIcon(ImageIcon icon, int w, int h) {
        Image img = icon.getImage();
        Image newImg = img.getScaledInstance(w, h, Image.SCALE_SMOOTH);
        return new ImageIcon(newImg);
    }
}


