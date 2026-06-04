package view.panel;

import app.Application;
import dto.response.friend.FriendListResponse;
import view.frame.friend.FriendProfile;

import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.awt.image.ConvolveOp;
import java.awt.image.Kernel;
import java.util.List;
import java.util.Base64;

public class FriendListPanel extends JPanel {

    // ====== 내 프로필 카드 내부 컴포넌트 ======
    private JLabel myProfileImageLabel;
    private JLabel myNicknameLabel;
    private JLabel myStatusLabel;

    private JLabel countLabel;
    private JPanel listPanel;
    private JScrollPane scrollPane;

    public FriendListPanel() {

        setLayout(new BorderLayout());
        setBackground(Color.WHITE);

        // 전체를 감싸는 wrapper
        JPanel wrapper = new JPanel();
        wrapper.setLayout(new BoxLayout(wrapper, BoxLayout.Y_AXIS));
        wrapper.setBackground(Color.WHITE);


        // =========================================================
        // 1) 내 프로필 카드 생성
        // =========================================================
        JPanel myProfileCard = new JPanel();
        myProfileCard.setLayout(new BoxLayout(myProfileCard, BoxLayout.X_AXIS));
        myProfileCard.setBackground(Color.WHITE);
        myProfileCard.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        myProfileCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 90));

        // 프로필 이미지 라벨
        myProfileImageLabel = new JLabel();
        myProfileImageLabel.setPreferredSize(new Dimension(60, 60));
        myProfileImageLabel.setMinimumSize(new Dimension(60, 60));
        myProfileImageLabel.setMaximumSize(new Dimension(60, 60));

        // 닉네임/상태 메시지 라벨
        myNicknameLabel = new JLabel("닉네임");
        myNicknameLabel.setFont(new Font("맑은 고딕", Font.BOLD, 18));

        myStatusLabel = new JLabel("상태 메시지");
        myStatusLabel.setFont(new Font("맑은 고딕", Font.PLAIN, 13));
        myStatusLabel.setForeground(Color.GRAY);

        JPanel textPanel = new JPanel();
        textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));
        textPanel.setOpaque(false);
        textPanel.add(myNicknameLabel);
        textPanel.add(myStatusLabel);

        myProfileCard.add(myProfileImageLabel);
        myProfileCard.add(Box.createHorizontalStrut(10));
        myProfileCard.add(textPanel);
        
        addHoverEffect(myProfileCard);

        wrapper.add(myProfileCard);
        wrapper.add(Box.createVerticalStrut(5));

        
        
        
	     // ================================
	     // 2) 구분선 + 친구 N명 카드
	     // ================================
	     JPanel countCard = new JPanel();
	     countCard.setLayout(new BoxLayout(countCard, BoxLayout.Y_AXIS));
	     countCard.setBackground(Color.WHITE);
	     countCard.setBorder(BorderFactory.createEmptyBorder(0, 15, 0, 15)); // 좌우 여백 동일
	     countCard.setAlignmentX(Component.LEFT_ALIGNMENT); // BoxLayout 폭 맞춤
	
	     // --- 구분선 ---
	     JSeparator line = new JSeparator();
	     line.setForeground(new Color(200, 200, 200));
	
	     // 높이만 고정, 폭은 wrapper에 자동 맞춰짐
	     line.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
	     line.setPreferredSize(new Dimension(0, 1));
	
	     countCard.add(line);
	     countCard.add(Box.createVerticalStrut(8));
	
	     // --- 친구 N명 라벨 ---
	     countLabel = new JLabel("친구 0명");
	     countLabel.setFont(new Font("맑은 고딕", Font.BOLD, 14));
	     countLabel.setBorder(BorderFactory.createEmptyBorder(3, 0, 3, 0));
	     countCard.setAlignmentX(Component.CENTER_ALIGNMENT);

	
	     countCard.add(countLabel);
	
	     // wrapper에 추가
	     wrapper.add(countCard);
	     wrapper.add(Box.createVerticalStrut(5));
	




        // =========================================================
        // 4) 친구 목록
        // =========================================================
        listPanel = new JPanel();
        listPanel.setLayout(new BoxLayout(listPanel, BoxLayout.Y_AXIS));
        listPanel.setBackground(Color.WHITE);

        wrapper.add(listPanel);


        // =========================================================
        // 5) 스크롤 페인
        // =========================================================
        scrollPane = new JScrollPane(wrapper);
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(15);

        add(scrollPane, BorderLayout.CENTER);
    }

    // =========================================================
    // 내 프로필 업데이트 (USER_INFO 수신 시 호출)
    // =========================================================
    public void updateMyProfile() {

        if (Application.me == null) return;

        // 텍스트 갱신
        myNicknameLabel.setText(Application.me.getNickname());
        myStatusLabel.setText(Application.me.getStatusMessage());

        // 이미지 갱신
        try {
            byte[] imgBytes = Base64.getDecoder().decode(Application.me.getProfilePhotoBase64());
            Image raw = new ImageIcon(imgBytes).getImage();
            Image rounded = makeRoundedImage(raw, 60, 30); // 60=크기 , 둥근 정도
            myProfileImageLabel.setIcon(new ImageIcon(rounded));

        } catch (Exception e) {
            myProfileImageLabel.setIcon(new ImageIcon());
        }
    }


    // =========================================================
    // 친구 카드 생성
    // =========================================================
    private JPanel makeFriendCard(FriendListResponse.Friend f) {

        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createEmptyBorder(10,10,10,10));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE,70));

        ImageIcon roundedIcon = null;

        try {
            byte[] imgBytes = Base64.getDecoder().decode(f.base64);
            Image raw = new ImageIcon(imgBytes).getImage();
            Image rounded = makeRoundedImage(raw, 80, 40);  // 팝업에 넣을 큰 사진
            roundedIcon = new ImageIcon(rounded);
        } catch (Exception e) {
            roundedIcon = new ImageIcon(); // fallback
        }

        // 카드용 50px 작은 이미지
        Image small = roundedIcon.getImage().getScaledInstance(50, 50, Image.SCALE_SMOOTH);
        JLabel imgLabel = new JLabel(new ImageIcon(small));

        JPanel infoPanel = new JPanel();
        infoPanel.setLayout(new BoxLayout(infoPanel, BoxLayout.Y_AXIS));
        infoPanel.setOpaque(false);

        JLabel nickname = new JLabel(" " + f.nickname);
        nickname.setFont(new Font("맑은 고딕", Font.BOLD, 15));

        JLabel status = new JLabel("  " + f.status);
        status.setFont(new Font("맑은 고딕", Font.PLAIN, 12));
        status.setForeground(Color.GRAY);

        infoPanel.add(nickname);
        infoPanel.add(status);

        card.add(imgLabel, BorderLayout.WEST);
        card.add(infoPanel, BorderLayout.CENTER);

        // ===== 클릭하면 팝업창 띄우기 =====
        ImageIcon finalRoundedIcon = roundedIcon;
        card.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
            	

                // 프로젝트 배경 이미지 불러오기
                ImageIcon bgImg = new ImageIcon("image/profile/배경화면.png");
                new FriendProfile(
                    finalRoundedIcon,
                    bgImg,
                    f.nickname,
                    f.status,
                    f.userId
                );
            }
        });

        // 기존 hover 효과 유지
        addHoverEffect(card);

        return card;
    }
    
//    private JPanel makeFriendCard(FriendListResponse.Friend f) {
//
//        JPanel card = new JPanel(new BorderLayout());
//        card.setBackground(Color.WHITE);
//        card.setBorder(BorderFactory.createEmptyBorder(10,10,10,10));
//        card.setMaximumSize(new Dimension(Integer.MAX_VALUE,70));
//
//        // 사진
//        JLabel imgLabel;
//        try {
//            byte[] imgBytes = Base64.getDecoder().decode(f.base64);
//            Image raw = new ImageIcon(imgBytes).getImage();
//            Image rounded = makeRoundedImage(raw, 50, 35); // 50 = 사이즈, 둥근 정도
//            imgLabel = new JLabel(new ImageIcon(rounded));
//
//        } catch (Exception e) {
//            imgLabel = new JLabel("X");
//        }
//
//        // 텍스트
//        JPanel infoPanel = new JPanel();
//        infoPanel.setLayout(new BoxLayout(infoPanel, BoxLayout.Y_AXIS));
//        infoPanel.setOpaque(false);
//
//        JLabel nickname = new JLabel("  "+f.nickname);
//        nickname.setFont(new Font("맑은 고딕", Font.BOLD, 15));
//
//        JLabel status = new JLabel("   "+f.status);
//        status.setFont(new Font("맑은 고딕", Font.PLAIN, 12));
//        status.setForeground(Color.GRAY);
//
//        infoPanel.add(nickname);
//        infoPanel.add(status);
//
//        card.add(imgLabel, BorderLayout.WEST);
//        card.add(infoPanel, BorderLayout.CENTER);
//        
//     
//        addHoverEffect(card);
//
//        return card;
//    }


    // =========================================================
    // 전체 친구 목록 설정
    // =========================================================
    public void setFriendList(List<FriendListResponse.Friend> friends) {

        listPanel.removeAll();
        countLabel.setText("친구 " + friends.size() + "명");

        for (FriendListResponse.Friend f : friends) {
            listPanel.add(makeFriendCard(f));
            listPanel.add(Box.createVerticalStrut(10));
        }

        listPanel.revalidate();
        listPanel.repaint();

        SwingUtilities.invokeLater(() -> {
            scrollPane.getVerticalScrollBar().setValue(0);
        });
    }


    // =========================================================
    // 친구 추가 시 1명만 삽입
    // =========================================================
    public void addFriend(FriendListResponse.Friend f) {

        listPanel.add(makeFriendCard(f));
        listPanel.add(Box.createVerticalStrut(10));

        int cur = Integer.parseInt(countLabel.getText().replace("친구 ", "").replace("명", ""));
        countLabel.setText("친구 " + (cur + 1) + "명");

        listPanel.revalidate();
        listPanel.repaint();
    }
    
    // =========================================================
    // 둥글게 만드는 메소드
    // =========================================================
    
    private Image makeRoundedImage(Image srcImg, int size, int arc) {

        // 1. 원본 → BufferedImage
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

        // 2. 고품질 스케일링 (대폭 개선됨)
        BufferedImage scaled = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g1 = scaled.createGraphics();
        g1.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g1.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g1.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        g1.drawImage(original, 0, 0, size, size, null);
        g1.dispose();

        // 3. 둥근 마스크 적용
        BufferedImage rounded = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = rounded.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        g2.setClip(new java.awt.geom.RoundRectangle2D.Float(0, 0, size, size, arc, arc));
        g2.drawImage(scaled, 0, 0, null);

        g2.dispose();
        return rounded;
    }
    
    // =========================================================
    // hover 마우스 올리면 회색
    // =========================================================
    private void addHoverEffect(JPanel card) {
        card.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent e) {
                card.setBackground(new Color(245, 245, 245)); // 연한 회색
            }

            @Override
            public void mouseExited(java.awt.event.MouseEvent e) {
                card.setBackground(Color.WHITE); // 원래 색
            }
        });
    }



}
