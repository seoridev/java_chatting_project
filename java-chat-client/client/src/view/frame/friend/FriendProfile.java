package view.frame.friend;

import javax.swing.*;

import app.Application;
import dto.request.privatechat.PrivateChatCreateRequest;
import dto.request.privatechat.PrivateChatRoomListRequest;

import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;

public class FriendProfile extends JFrame {

    public FriendProfile(ImageIcon profileImg, ImageIcon bgImage, String nickname, String statusMessage,  String targetUserId) {

        setTitle("프로필 보기");
        setSize(350, 600);
        setLocationRelativeTo(null);
        setResizable(false);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        int width = 350;
        int height = 600;

        // ===============================
        // JLayeredPane으로 레이어 구성
        // ===============================
        JLayeredPane layeredPane = new JLayeredPane();
        layeredPane.setLayout(null);
        getContentPane().add(layeredPane);

        int bottomHeight = 250;           // 하단 흰 영역 고정
        int bgHeight = height - bottomHeight;  // 배경 높이 자동 계산 (600-200=400)

        // ===============================
        // 1) 배경 이미지 (맨 뒤 레이어)
        // ===============================
        JPanel bgPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);

                // 패널 영역(0 ~ 400px) 안에서만 그림
                Shape oldClip = g.getClip();
                g.setClip(0, 0, getWidth(), getHeight());

                g.drawImage(
                        bgImage.getImage(),
                        0, 0,
                        getWidth(),
                        getHeight(),
                        null
                );

                g.setClip(oldClip);
                g.setColor(new Color(0, 0, 0, 80));
                g.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        bgPanel.setLayout(null);
        bgPanel.setBounds(0, 0, width, bgHeight);
        layeredPane.add(bgPanel, Integer.valueOf(0));


        // ===============================
        // 2) 상태 메시지 (배경 위 중앙)
        // ===============================
        JLabel statusLabel = new JLabel(statusMessage, SwingConstants.CENTER);
        statusLabel.setFont(new Font("맑은 고딕", Font.BOLD, 18));
        statusLabel.setForeground(Color.WHITE);
        statusLabel.setBounds(0, 120, width, 40);

        layeredPane.add(statusLabel, Integer.valueOf(1));


        // ===============================
        // 3) 프로필 사진 (배경과 흰 영역 사이 중간에 걸침)
        // ===============================
        int profileSize = 120;
        Image roundedProfile = makeRoundedImage(profileImg.getImage(), profileSize, 45);

        JLabel profileLabel = new JLabel(new ImageIcon(roundedProfile));
        profileLabel.setBounds(
                (width - profileSize) / 2,
                bgHeight - (profileSize / 2), // 절반 걸치기
                profileSize,
                profileSize
        );

        layeredPane.add(profileLabel, Integer.valueOf(2)); // 최상위


        // ===============================
        // 4) 하단 흰색 영역
        // ===============================
        JPanel bottomPanel = new JPanel();
        bottomPanel.setLayout(null);
        bottomPanel.setBackground(Color.WHITE);
        bottomPanel.setBounds(0, bgHeight, width, bottomHeight);

        // 닉네임
        JLabel nicknameLabel = new JLabel(nickname, SwingConstants.CENTER);
        nicknameLabel.setFont(new Font("맑은 고딕", Font.BOLD, 20));
        nicknameLabel.setBounds(0, 60, width, 40);

        bottomPanel.add(nicknameLabel);

        // 1:1 채팅 버튼
        JButton chatBtn = new JButton("1:1 채팅");
        chatBtn.setBackground(new Color(255, 255, 255));
        chatBtn.setBounds(20, 120, 120, 40);
        chatBtn.setFont(new Font("맑은 고딕", Font.BOLD, 14));
        chatBtn.addActionListener(e -> {

            String myId = Application.me.getId();
            String targetId = targetUserId;

            // 1) 내 모든 1:1 방 목록 요청
            Application.sender.sendMessage(
                    new PrivateChatRoomListRequest(myId)
            );

            // 2) 응답은 MessageReceiver에서 처리하고,
            //    아래와 같은 콜백 로직을 실행하도록 만든다.

            Application.pendingPrivateChatTarget = targetId;
        });

        bottomPanel.add(chatBtn);

        layeredPane.add(bottomPanel, Integer.valueOf(1));

        setVisible(true);
    }

    // ===============================
    // 둥근 이미지 처리
    // ===============================
    private Image makeRoundedImage(Image srcImg, int size, int arc) {

        BufferedImage original = new BufferedImage(
                srcImg.getWidth(null),
                srcImg.getHeight(null),
                BufferedImage.TYPE_INT_ARGB
        );

        Graphics2D g0 = original.createGraphics();
        g0.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g0.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g0.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g0.drawImage(srcImg, 0, 0, null);
        g0.dispose();

        BufferedImage scaled = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g1 = scaled.createGraphics();
        g1.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g1.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g1.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g1.drawImage(original, 0, 0, size, size, null);
        g1.dispose();

        BufferedImage rounded = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = rounded.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        g2.setClip(new RoundRectangle2D.Float(0, 0, size, size, arc, arc));
        g2.drawImage(scaled, 0, 0, null);

        g2.dispose();
        return rounded;
    }
}
