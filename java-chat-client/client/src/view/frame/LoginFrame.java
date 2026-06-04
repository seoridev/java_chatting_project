package view.frame;

import app.Application;
import domain.User;
import dto.request.LoginRequest;
import util.WeatherUtil;

import javax.swing.*;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.awt.event.*;
import java.net.URL;
import java.util.Map;

public class LoginFrame extends JFrame implements ActionListener {

    private JTextField idField;
    private JPasswordField pwField;
    private JButton loginBtn;
    private JCheckBox autoLoginCheck;

    private JButton findAccountBtn;
    private JButton resetPwBtn;
    private LobbyFrame lobbyFrame;

    public LoginFrame(LobbyFrame lobbyFrame) {
        this.lobbyFrame = lobbyFrame;

        setTitle("Kakao Login");
        setSize(420, 600);
        setLocationRelativeTo(null);
        setResizable(false);

        // --- 전체 배경 노란색 패널 ---
        JPanel bg = new JPanel();
        bg.setBackground(new Color(0xFEE500));
        bg.setLayout(new BorderLayout());
        getContentPane().add(bg);

        // --- 중앙 정렬용 패널 ---
        JPanel center = new JPanel();
        center.setOpaque(false);
        center.setLayout(new BoxLayout(center, BoxLayout.Y_AXIS));
        bg.add(center, BorderLayout.CENTER);

//     // ======== 좌측 상단 날씨 패널 =========
//        JPanel weatherPanel = new JPanel();
//        weatherPanel.setOpaque(false);
//        weatherPanel.setLayout(new BoxLayout(weatherPanel, BoxLayout.Y_AXIS));
//        weatherPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 0, 10));  // 좌측 상단 위치
//        bg.add(weatherPanel, BorderLayout.NORTH);
//
//        // --- 한글 도시 목록 ---
//        String[] displayCities = {"서울", "부산", "인천", "대구", "대전", "광주", "울산", "제주"};
//
//        // --- API 요청용 영어 도시명 매핑 ---
//        Map<String, String> cityMap = Map.of(
//                "서울", "Seoul",
//                "부산", "Busan",
//                "인천", "Incheon",
//                "대구", "Daegu",
//                "대전", "Daejeon",
//                "광주", "Gwangju",
//                "울산", "Ulsan",
//                "제주", "Jeju"
//        );
//
//        // --- 도시 선택 콤보박스 ---
//        JComboBox<String> cityBox = new JComboBox<>(displayCities);
//        cityBox.setMaximumSize(new Dimension(120, 25));
//        cityBox.setAlignmentX(Component.LEFT_ALIGNMENT);
//
//        // --- 날씨 아이콘 라벨 (콤보박스 위에 표시) ---
//        JLabel iconLabel = new JLabel();
//        iconLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
//
//        // --- 날씨 텍스트 라벨 (콤보박스 위에 표시) ---
//        JLabel weatherText = new JLabel();
//        weatherText.setFont(new Font("맑은 고딕", Font.BOLD, 12));
//        weatherText.setAlignmentX(Component.LEFT_ALIGNMENT);
//
//        // 패널에 추가하는 순서: 아이콘 → 텍스트 → 콤보박스
//        weatherPanel.add(iconLabel);
//        weatherPanel.add(weatherText);
//        weatherPanel.add(Box.createVerticalStrut(5));
//        weatherPanel.add(cityBox);
//
//        // ======== 날씨 로딩 함수 ========
//        Runnable loadWeather = () -> {
//            String selectedKo = (String) cityBox.getSelectedItem();  
//            String selectedCity = cityMap.get(selectedKo);            // 영어로 변환
//
//            WeatherUtil.WeatherInfo info = WeatherUtil.getWeather(selectedCity);
//
//            // --- 아이콘 적용 ---
//            ImageIcon wIcon = null;
//            try {
//                URL url = new URL(info.iconUrl);
//                Image img = new ImageIcon(url).getImage().getScaledInstance(45, 45, Image.SCALE_SMOOTH);
//                wIcon = new ImageIcon(img);
//            } catch (Exception ignored) {}
//
//            iconLabel.setIcon(wIcon);
//
//            // --- 텍스트 적용 (예: 서울 · 맑음 2.1°C) ---
//            weatherText.setText(selectedKo + " · " + info.text + " " + info.temp + "°C");
//        };
//
//        // 최초 1번 로딩
//        loadWeather.run();
//
//        // 도시 선택 시 다시 로딩
//        cityBox.addActionListener(e -> loadWeather.run());



     // ----- TALK 로고 -----
        ImageIcon rawIcon = new ImageIcon("image/KakaoTalk_logo.png");

        // 원하는 크기 지정 (예: 120×120)
        Image scaledImg = rawIcon.getImage().getScaledInstance(120, 120, Image.SCALE_SMOOTH);

        // 리사이징된 이미지로 새로운 아이콘 생성
        ImageIcon resizedIcon = new ImageIcon(scaledImg);

        JLabel logo = new JLabel(resizedIcon);
        logo.setAlignmentX(Component.CENTER_ALIGNMENT);
        logo.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));
        center.add(logo);


        // ----- 아이디 입력 -----
        idField = createTextField("계정을 입력해주세요");
        center.add(idField);

     // ----- 비밀번호 입력 + 눈 버튼 -----
        JPanel pwPanel = new JPanel();
        pwPanel.setLayout(new BorderLayout());
        pwPanel.setMaximumSize(new Dimension(320, 40));
        pwPanel.setOpaque(false);

        // 비밀번호 입력창
        pwField = new JPasswordField();
        pwField.setPreferredSize(new Dimension(280, 40));
        pwField.setBorder(new LineBorder(Color.LIGHT_GRAY));
        pwField.setFont(new Font("맑은 고딕", Font.PLAIN, 14));
        pwField.setBorder(BorderFactory.createEmptyBorder(0,10,0,10));

        // placeholder 적용
        setPasswordPlaceholder(pwField, "비밀번호");

        // 눈 버튼 (비밀번호 보기)
        JButton showPwBtn = new JButton("보기");
        showPwBtn.setPreferredSize(new Dimension(40, 40));
        showPwBtn.setFocusPainted(false);
        showPwBtn.setBorder(new LineBorder(Color.LIGHT_GRAY));
        showPwBtn.setBackground(Color.WHITE);

        showPwBtn.addActionListener(new ActionListener() {
            private boolean showing = false; // 현재 보이는 상태인지 저장

            @Override
            public void actionPerformed(ActionEvent e) {

                String text = new String(pwField.getPassword());
                String placeholder = "비밀번호";

                // placeholder 상태라면 toggle 금지
                if (text.equals(placeholder)) {
                    return;
                }

                if (!showing) {
                    // 비밀번호 보여주기
                    pwField.setEchoChar((char) 0);
                    showing = true;
                    showPwBtn.setText("숨김");
                } else {
                    // 비밀번호 숨기기
                    pwField.setEchoChar('*');
                    showing = false;
                    showPwBtn.setText("보기");
                }
            }
        });

        // Panel에 입력창과 버튼 배치
        pwPanel.add(pwField, BorderLayout.CENTER);
        pwPanel.add(showPwBtn, BorderLayout.EAST);

        // center panel에 추가
        center.add(Box.createVerticalStrut(10));
        center.add(pwPanel);

        // ----- 로그인 버튼 -----
        loginBtn = new JButton("로그인");
        loginBtn.setFocusPainted(false);
        loginBtn.setBackground(Color.white);
        loginBtn.setFont(new Font("맑은 고딕", Font.BOLD, 15));
        loginBtn.setMaximumSize(new Dimension(320, 45));
        loginBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        loginBtn.addActionListener(this);

        center.add(Box.createVerticalStrut(20));
        center.add(loginBtn);

        // ----- 또는 -----
        JLabel orLabel = new JLabel("또는");
        orLabel.setFont(new Font("맑은 고딕", Font.PLAIN, 12));
        orLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        center.add(Box.createVerticalStrut(20));
        center.add(orLabel);
        center.add(Box.createVerticalStrut(10));

        // ----- 자동 로그인 -----
        autoLoginCheck = new JCheckBox("자동 로그인");
        autoLoginCheck.setOpaque(false);
        autoLoginCheck.setAlignmentX(Component.CENTER_ALIGNMENT);
        center.add(Box.createVerticalStrut(15));
        center.add(autoLoginCheck);

        // ----- 하단 링크 -----
        JPanel bottom = new JPanel();
        bottom.setOpaque(false);
        bottom.setLayout(new FlowLayout());

        findAccountBtn = new JButton("아이디 찾기");
        resetPwBtn = new JButton("비밀번호 재설정");

        styleLinkButton(findAccountBtn);
        styleLinkButton(resetPwBtn);
        
        findAccountBtn.addActionListener(e -> {
        	FindIdFrame.emailVerified = false;
            new FindIdFrame().setVisible(true);
        });
        
        resetPwBtn.addActionListener(e -> {
        	ResetPwFrame.emailVerified = false;
            new ResetPwFrame().setVisible(true);
        });

        bottom.add(findAccountBtn);
        bottom.add(new JLabel("|"));
        bottom.add(resetPwBtn);
        bottom.add(new JLabel("|"));
        JButton registerBtn = new JButton("회원가입");
        styleLinkButton(registerBtn);
        bottom.add(registerBtn);
        

	     // 회원가입 클릭 시
	     registerBtn.addActionListener(e -> {
	         this.setVisible(false);
	         new RegisterFrame(this).setVisible(true);
	     });


        bg.add(bottom, BorderLayout.SOUTH);

        setVisible(true);
    }

    private JTextField createTextField(String placeholder) {
        JTextField tf = new JTextField(placeholder);
        tf.setMaximumSize(new Dimension(320, 40));
        tf.setPreferredSize(new Dimension(320, 40));
        tf.setFont(new Font("맑은 고딕", Font.PLAIN, 14));
        tf.setForeground(Color.GRAY);
        tf.setBorder(new LineBorder(Color.LIGHT_GRAY));
        tf.setAlignmentX(Component.CENTER_ALIGNMENT);
        tf.setBorder(BorderFactory.createEmptyBorder(0,10,0,10));

        // ---- Placeholder 기능 구현 ----
        tf.addFocusListener(new FocusListener() {
            @Override
            public void focusGained(FocusEvent e) {
                if (tf.getText().equals(placeholder)) {
                    tf.setText("");
                    tf.setForeground(Color.BLACK);
                }
            }

            @Override
            public void focusLost(FocusEvent e) {
                if (tf.getText().isEmpty()) {
                    tf.setText(placeholder);
                    tf.setForeground(Color.GRAY);
                }
            }
        });

        return tf;
    }
    
    private void setPasswordPlaceholder(JPasswordField pf, String placeholder) {
        pf.setEchoChar((char)0);  // placeholder 보이는 상태
        pf.setText(placeholder);
        pf.setForeground(Color.GRAY);

        pf.addFocusListener(new FocusListener() {
            @Override
            public void focusGained(FocusEvent e) {
                String text = new String(pf.getPassword());
                if (text.equals(placeholder)) {
                    pf.setText("");
                    pf.setEchoChar('*');  // 입력 시작 → 숨김
                    pf.setForeground(Color.BLACK);
                }
            }

            @Override
            public void focusLost(FocusEvent e) {
                String text = new String(pf.getPassword());
                if (text.isEmpty()) {
                    // placeholder로 돌아갈 때는 숨김 해제
                    pf.setEchoChar((char)0);
                    pf.setText(placeholder);
                    pf.setForeground(Color.GRAY);
                }
            }
        });
    }

    private void styleLinkButton(JButton btn) {
        btn.setOpaque(false);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setFont(new Font("맑은 고딕", Font.PLAIN, 12));
        btn.setForeground(Color.DARK_GRAY);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        String id = idField.getText();
        String pw = new String(pwField.getPassword());

        if (id.isBlank()) {
            JOptionPane.showMessageDialog(null, "아이디를 입력하세요.");
            return;
        }

        if (pw.isBlank()) {
            JOptionPane.showMessageDialog(null, "비밀번호를 입력하세요.");
            return;
        }

        // 로그인 요청
        Application.sender.sendMessage(new LoginRequest(id, pw));
    }
}


