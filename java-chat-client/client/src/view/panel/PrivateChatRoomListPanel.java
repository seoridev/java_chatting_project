package view.panel;

import app.Application;
import dto.response.friend.FriendListResponse;
import dto.response.privatechat.PrivateChatRoomListResultResponse;
import view.dialog.GroupChatCreateDialog;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;

/**
 * 📌 PrivateChatRoomListPanel
 *  - 1:1 채팅 / 그룹 채팅 목록
 *  - 그룹 채팅은 2x2 썸네일
 *  - 최근 메시지 / 시간 표시
 */
public class PrivateChatRoomListPanel extends JPanel {

    private JPanel listPanel;
    private JScrollPane scrollPane;

    public PrivateChatRoomListPanel(JFrame parent) {
        setLayout(new BorderLayout());
        setBackground(Color.WHITE);

        // 🔹 상단바 (채팅 제목 + 그룹채팅 생성 버튼)
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(Color.WHITE);
        topBar.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));

        JLabel titleLabel = new JLabel("채팅");
        titleLabel.setFont(new Font("맑은 고딕", Font.BOLD, 18));

        JButton addGroupBtn = new JButton("+");
        addGroupBtn.setFont(new Font("맑은 고딕", Font.BOLD, 18));
        addGroupBtn.setFocusPainted(false);
        addGroupBtn.setBackground(Color.WHITE);
        addGroupBtn.setBorder(BorderFactory.createEmptyBorder(5, 12, 5, 12));

        addGroupBtn.addActionListener(e -> openGroupChatDialog(parent));

        topBar.add(titleLabel, BorderLayout.WEST);
        topBar.add(addGroupBtn, BorderLayout.EAST);

        add(topBar, BorderLayout.NORTH);

        // 🔹 리스트 영역
        listPanel = new JPanel();
        listPanel.setLayout(new BoxLayout(listPanel, BoxLayout.Y_AXIS));
        listPanel.setBackground(Color.WHITE);

        scrollPane = new JScrollPane(listPanel);
        scrollPane.setBorder(null);
        scrollPane.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);

        add(scrollPane, BorderLayout.CENTER);
    }

    /** 🔹 채팅방 리스트 갱신 */
    public void setRooms(List<PrivateChatRoomListResultResponse.Row> rooms) {
        listPanel.removeAll();

        for (PrivateChatRoomListResultResponse.Row r : rooms) {
            listPanel.add(createRoomItem(r));
        }

        listPanel.revalidate();
        listPanel.repaint();
    }

    /** 🔹 리스트 한 줄 UI 생성 */
    private JPanel createRoomItem(PrivateChatRoomListResultResponse.Row r) {

        JPanel item = new JPanel(new BorderLayout());
        item.setPreferredSize(new Dimension(400, 80));
        item.setMaximumSize(new Dimension(Integer.MAX_VALUE, 80));
        item.setBackground(Color.WHITE);
        item.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(240, 240, 240)));

        // ============================================================
        // 🔹 왼쪽 프로필 (1:1 = 상대방 사진 1개, 그룹 = 2x2 썸네일)
        // ============================================================
        JPanel leftPanel = new JPanel();
        leftPanel.setOpaque(false);
        leftPanel.setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 12));

        JLabel photoLabel = new JLabel();
        photoLabel.setPreferredSize(new Dimension(55, 55));

        try {
            // roomType 기준으로 그룹/1:1 구분
            if (r.roomType == 2 && r.memberPhotos != null && r.memberPhotos.size() > 1) {
                // 그룹 채팅 → 그룹 썸네일
                Image groupImg = makeGroupThumbnail(r.memberPhotos);
                photoLabel.setIcon(new ImageIcon(groupImg));
            } else if (r.base64 != null && !r.base64.isBlank()) {
                // 1:1 또는 그룹이지만 대표 사진 하나만 있는 경우
                byte[] bytes = Base64.getDecoder().decode(r.base64);
                Image raw = new ImageIcon(bytes).getImage();
                Image rounded = makeRoundedImage(raw, 55, 25);
                photoLabel.setIcon(new ImageIcon(rounded));
            } else {
                photoLabel.setText("noimg");
            }
        } catch (Exception e) {
            photoLabel.setText("noimg");
        }

        leftPanel.add(photoLabel);
        item.add(leftPanel, BorderLayout.WEST);

        // ============================================================
        // 🔹 중앙 영역 (닉네임 + 마지막 메시지)
        // ============================================================
        JPanel center = new JPanel();
        center.setLayout(new BoxLayout(center, BoxLayout.Y_AXIS));
        center.setOpaque(false);
        center.setBorder(BorderFactory.createEmptyBorder(12, 0, 0, 0));

        JLabel nameLabel = new JLabel(r.nickname != null ? r.nickname : r.roomName);
        nameLabel.setFont(new Font("맑은 고딕", Font.BOLD, 16));

        JLabel msgLabel = new JLabel(r.lastMsg != null ? r.lastMsg : "");
        msgLabel.setFont(new Font("맑은 고딕", Font.PLAIN, 12));
        msgLabel.setForeground(Color.GRAY);

        center.add(nameLabel);
        center.add(Box.createVerticalStrut(6));
        center.add(msgLabel);

        item.add(center, BorderLayout.CENTER);

        // ============================================================
        // 🔹 오른쪽 시간
        // ============================================================
        JLabel timeLabel = new JLabel(r.lastTime != null ? r.lastTime : "-");
        timeLabel.setFont(new Font("맑은 고딕", Font.PLAIN, 11));
        timeLabel.setForeground(Color.GRAY);
        timeLabel.setBorder(BorderFactory.createEmptyBorder(12, 0, 0, 12));

        item.add(timeLabel, BorderLayout.EAST);

        // ============================================================
        // 🔹 클릭 / Hover 이벤트
        // ============================================================
        item.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                item.setBackground(new Color(245, 245, 245));
            }

            @Override
            public void mouseExited(MouseEvent e) {
                item.setBackground(Color.WHITE);
            }

            @Override
            public void mouseClicked(MouseEvent e) {

                // 이미 열려있는 방이면 막기
                if (Application.chatPanelMap.containsKey(r.roomName)) {
                    JOptionPane.showMessageDialog(
                            null,
                            "이미 열려있는 채팅방입니다.",
                            "알림",
                            JOptionPane.INFORMATION_MESSAGE
                    );
                    return;
                }

                // ✅ roomName 기반 ENTER_CHAT 유지
                Application.sender.sendMessage(
                        new dto.request.EnterChatRequest(r.roomName, Application.me.getId())
                );
            }
        });

        return item;
    }

    // ============================================================
    // 🔹 단일 프로필 사진 둥글게 만들기
    // ============================================================
    private Image makeRoundedImage(Image srcImg, int size, int arc) {

        BufferedImage original = new BufferedImage(
                srcImg.getWidth(null),
                srcImg.getHeight(null),
                BufferedImage.TYPE_INT_ARGB
        );
        Graphics2D g0 = original.createGraphics();
        g0.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g0.drawImage(srcImg, 0, 0, null);
        g0.dispose();

        BufferedImage scaled = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g1 = scaled.createGraphics();
        g1.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g1.drawImage(original, 0, 0, size, size, null);
        g1.dispose();

        BufferedImage rounded = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = rounded.createGraphics();
        g2.setClip(new java.awt.geom.RoundRectangle2D.Float(0, 0, size, size, arc, arc));
        g2.drawImage(scaled, 0, 0, null);
        g2.dispose();

        return rounded;
    }

    // ============================================================
    // 🔥 그룹채팅 썸네일 (2×2) 생성
    // ============================================================
    private Image makeGroupThumbnail(List<String> photos) {

        int size = 55;
        BufferedImage canvas = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = canvas.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int count = Math.min(photos.size(), 4);
        int cell = size / 2;

        List<Image> imgs = new ArrayList<>();

        for (int i = 0; i < count; i++) {
            try {
                if (photos.get(i) == null || photos.get(i).isBlank()) continue;
                byte[] bytes = Base64.getDecoder().decode(photos.get(i));
                Image raw = new ImageIcon(bytes).getImage();
                Image rounded = makeRoundedImage(raw, cell, 20);
                imgs.add(rounded);
            } catch (Exception ignored) {}
        }

        for (int i = 0; i < imgs.size(); i++) {
            int x = (i % 2) * cell;
            int y = (i / 2) * cell;
            g.drawImage(imgs.get(i), x, y, null);
        }

        g.dispose();
        return canvas;
    }

    // ============================================================
    // 🔹 그룹채팅 생성 다이얼로그 열기
    // ============================================================
    private void openGroupChatDialog(JFrame parent) {

        List<FriendListResponse.Friend> friends = Application.friendCache;

        if (friends == null || friends.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "친구가 없습니다.\n먼저 친구를 추가하세요.",
                    "알림", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        GroupChatCreateDialog dialog = new GroupChatCreateDialog(parent, friends);
        dialog.setLocationRelativeTo(parent);
        dialog.setVisible(true);
    }
}



//package view.panel;
//
//import app.Application;
//import dto.request.privatechat.PrivateChatRoomListRequest;
//import dto.response.friend.FriendListResponse;
//import dto.response.privatechat.PrivateChatRoomListResultResponse;
//import view.dialog.GroupChatCreateDialog;
//
//import javax.swing.*;
//import java.awt.*;
//import java.awt.event.MouseAdapter;
//import java.awt.event.MouseEvent;
//import java.awt.image.BufferedImage;
//import java.util.ArrayList;
//import java.util.Base64;
//import java.util.List;
//
///**
// * 📌 PrivateChatRoomListPanel (최종 확정 버전)
// * 기존 기능 유지 + 그룹 채팅 썸네일(2×2) 지원
// */
//public class PrivateChatRoomListPanel extends JPanel {
//
//    private JPanel listPanel;
//    private JScrollPane scrollPane;
//
//    public PrivateChatRoomListPanel(JFrame parent) {
//        setLayout(new BorderLayout());
//        setBackground(Color.WHITE);
//
//        // 🔹 상단바 (채팅 제목 + 그룹채팅 생성 버튼)
//        JPanel topBar = new JPanel(new BorderLayout());
//        topBar.setBackground(Color.WHITE);
//        topBar.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));
//
//        JLabel titleLabel = new JLabel("채팅");
//        titleLabel.setFont(new Font("맑은 고딕", Font.BOLD, 18));
//
//        JButton addGroupBtn = new JButton("+");
//        addGroupBtn.setFont(new Font("맑은 고딕", Font.BOLD, 18));
//        addGroupBtn.setFocusPainted(false);
//        addGroupBtn.setBackground(Color.WHITE);
//        addGroupBtn.setBorder(BorderFactory.createEmptyBorder(5, 12, 5, 12));
//
//        addGroupBtn.addActionListener(e -> openGroupChatDialog(parent));
//
//        topBar.add(titleLabel, BorderLayout.WEST);
//        topBar.add(addGroupBtn, BorderLayout.EAST);
//
//        add(topBar, BorderLayout.NORTH);
//
//        // 리스트 영역
//        listPanel = new JPanel();
//        listPanel.setLayout(new BoxLayout(listPanel, BoxLayout.Y_AXIS));
//        listPanel.setBackground(Color.WHITE);
//
//        scrollPane = new JScrollPane(listPanel);
//        scrollPane.setBorder(null);
//        scrollPane.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
//
//        add(scrollPane, BorderLayout.CENTER);
//    }
//
//    /** 🔹 채팅방 리스트 갱신 */
//    public void setRooms(List<PrivateChatRoomListResultResponse.Row> rooms) {
//        listPanel.removeAll();
//
//        for (PrivateChatRoomListResultResponse.Row r : rooms) {
//            listPanel.add(createRoomItem(r));
//        }
//
//        listPanel.revalidate();
//        listPanel.repaint();
//    }
//
//    /** 🔹 리스트 항목 UI */
//    private JPanel createRoomItem(PrivateChatRoomListResultResponse.Row r) {
//
//        JPanel item = new JPanel(new BorderLayout());
//        item.setPreferredSize(new Dimension(400, 80));
//        item.setMaximumSize(new Dimension(Integer.MAX_VALUE, 80));
//        item.setBackground(Color.WHITE);
//        item.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(240, 240, 240)));
//
//        // ============================================================
//        // 🔹 왼쪽 프로필 (단일 사진 또는 그룹 사진)
//        // ============================================================
//        JPanel leftPanel = new JPanel();
//        leftPanel.setOpaque(false);
//        leftPanel.setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 12));
//
//        JLabel photoLabel = new JLabel();
//        photoLabel.setPreferredSize(new Dimension(55, 55));
//
//        try {
//            // 그룹 사진이 있는 경우 → makeGroupThumbnail
//            if (r.memberPhotos != null && r.memberPhotos.size() > 1) {
//                Image groupImg = makeGroupThumbnail(r.memberPhotos);
//                photoLabel.setIcon(new ImageIcon(groupImg));
//            }
//            // 단일 사진
//            else if (r.base64 != null && !r.base64.isBlank()) {
//                byte[] bytes = Base64.getDecoder().decode(r.base64);
//                Image raw = new ImageIcon(bytes).getImage();
//                Image rounded = makeRoundedImage(raw, 55, 25);
//                photoLabel.setIcon(new ImageIcon(rounded));
//            }
//            else {
//                photoLabel.setText("noimg");
//            }
//        } catch (Exception e) {
//            photoLabel.setText("noimg");
//        }
//
//        leftPanel.add(photoLabel);
//        item.add(leftPanel, BorderLayout.WEST);
//
//        // ============================================================
//        // 🔹 중앙 영역 (닉네임 + 마지막 메시지)
//        // ============================================================
//        JPanel center = new JPanel();
//        center.setLayout(new BoxLayout(center, BoxLayout.Y_AXIS));
//        center.setOpaque(false);
//        center.setBorder(BorderFactory.createEmptyBorder(12, 0, 0, 0));
//
//        JLabel nameLabel = new JLabel(r.nickname);
//        nameLabel.setFont(new Font("맑은 고딕", Font.BOLD, 16));
//
//        JLabel msgLabel = new JLabel(r.lastMsg);
//        msgLabel.setFont(new Font("맑은 고딕", Font.PLAIN, 12));
//        msgLabel.setForeground(Color.GRAY);
//
//        center.add(nameLabel);
//        center.add(Box.createVerticalStrut(6));
//        center.add(msgLabel);
//
//        item.add(center, BorderLayout.CENTER);
//
//        // ============================================================
//        // 🔹 오른쪽 시간
//        // ============================================================
//        JLabel timeLabel = new JLabel(r.lastTime);
//        timeLabel.setFont(new Font("맑은 고딕", Font.PLAIN, 11));
//        timeLabel.setForeground(Color.GRAY);
//        timeLabel.setBorder(BorderFactory.createEmptyBorder(12, 0, 0, 12));
//
//        item.add(timeLabel, BorderLayout.EAST);
//
//        // ============================================================
//        // 🔹 클릭 / Hover 이벤트
//        // ============================================================
//        item.addMouseListener(new MouseAdapter() {
//            @Override
//            public void mouseEntered(MouseEvent e) {
//                item.setBackground(new Color(245, 245, 245));
//            }
//
//            @Override
//            public void mouseExited(MouseEvent e) {
//                item.setBackground(Color.WHITE);
//            }
//
//            @Override
//            public void mouseClicked(MouseEvent e) {
//
//                if (Application.chatPanelMap.containsKey(r.roomName)) {
//                    JOptionPane.showMessageDialog(null,
//                            "이미 열려있는 채팅방입니다.",
//                            "알림", JOptionPane.INFORMATION_MESSAGE);
//                    return;
//                }
//
//                Application.sender.sendMessage(
//                        new dto.request.EnterChatRequest(r.roomName, Application.me.getId())
//                );
//            }
//        });
//
//        return item;
//    }
//
//    // ============================================================
//    // 🔹 단일 프로필 사진 둥글게 만들기
//    // ============================================================
//    private Image makeRoundedImage(Image srcImg, int size, int arc) {
//
//        BufferedImage original = new BufferedImage(
//                srcImg.getWidth(null),
//                srcImg.getHeight(null),
//                BufferedImage.TYPE_INT_ARGB
//        );
//        Graphics2D g0 = original.createGraphics();
//        g0.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
//        g0.drawImage(srcImg, 0, 0, null);
//        g0.dispose();
//
//        BufferedImage scaled = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
//        Graphics2D g1 = scaled.createGraphics();
//        g1.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
//        g1.drawImage(original, 0, 0, size, size, null);
//        g1.dispose();
//
//        BufferedImage rounded = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
//        Graphics2D g2 = rounded.createGraphics();
//        g2.setClip(new java.awt.geom.RoundRectangle2D.Float(0, 0, size, size, arc, arc));
//        g2.drawImage(scaled, 0, 0, null);
//        g2.dispose();
//
//        return rounded;
//    }
//
//    // ============================================================
//    // 🔥 그룹채팅 썸네일 (2×2) 생성
//    // ============================================================
//    private Image makeGroupThumbnail(List<String> photos) {
//
//        int size = 55;
//        BufferedImage canvas = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
//        Graphics2D g = canvas.createGraphics();
//        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
//
//        int count = Math.min(photos.size(), 4);
//        int cell = size / 2;
//
//        List<Image> imgs = new ArrayList<>();
//
//        for (int i = 0; i < count; i++) {
//            try {
//                byte[] bytes = Base64.getDecoder().decode(photos.get(i));
//                Image raw = new ImageIcon(bytes).getImage();
//                Image rounded = makeRoundedImage(raw, cell, 20);
//                imgs.add(rounded);
//            } catch (Exception ignored) {}
//        }
//
//        for (int i = 0; i < imgs.size(); i++) {
//            int x = (i % 2) * cell;
//            int y = (i / 2) * cell;
//            g.drawImage(imgs.get(i), x, y, null);
//        }
//
//        g.dispose();
//        return canvas;
//    }
//
//    // ============================================================
//    // 🔹 그룹채팅 생성 다이얼로그 열기
//    // ============================================================
//    private void openGroupChatDialog(JFrame parent) {
//
//        List<FriendListResponse.Friend> friends = Application.friendCache;
//
//        if (friends == null || friends.isEmpty()) {
//            JOptionPane.showMessageDialog(this,
//                    "친구가 없습니다.\n먼저 친구를 추가하세요.",
//                    "알림", JOptionPane.INFORMATION_MESSAGE);
//            return;
//        }
//
//        GroupChatCreateDialog dialog = new GroupChatCreateDialog(parent, friends);
//        dialog.setLocationRelativeTo(parent);
//        dialog.setVisible(true);
//    }
//}
//
//
////package view.panel;
////
////import app.Application;
////import dto.request.privatechat.PrivateChatRoomListRequest;
////import dto.response.friend.FriendListResponse;
////import dto.response.privatechat.PrivateChatRoomListResultResponse;
////import view.dialog.GroupChatCreateDialog;
////
////import javax.swing.*;
////import java.awt.*;
////import java.awt.event.MouseAdapter;
////import java.awt.event.MouseEvent;
////import java.awt.image.BufferedImage;
////import java.util.ArrayList;
////import java.util.Base64;
////import java.util.List;
////
////public class PrivateChatRoomListPanel extends JPanel {
////
////    private JPanel listPanel;
////    private JScrollPane scrollPane;
////
////    public PrivateChatRoomListPanel(JFrame parent) {
////        setLayout(new BorderLayout());
////        setBackground(Color.WHITE);
////
////        // 🔹 상단바 (채팅 제목 + 그룹채팅 생성 버튼)
////        JPanel topBar = new JPanel(new BorderLayout());
////        topBar.setBackground(Color.WHITE);
////        topBar.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));
////
////        JLabel titleLabel = new JLabel("채팅");
////        titleLabel.setFont(new Font("맑은 고딕", Font.BOLD, 18));
////
////        JButton addGroupBtn = new JButton("+");
////        addGroupBtn.setFont(new Font("맑은 고딕", Font.BOLD, 18));
////        addGroupBtn.setFocusPainted(false);
////        addGroupBtn.setBackground(Color.WHITE);
////        addGroupBtn.setBorder(BorderFactory.createEmptyBorder(5, 12, 5, 12));
////
////        addGroupBtn.addActionListener(e -> openGroupChatDialog(parent));
////
////        topBar.add(titleLabel, BorderLayout.WEST);
////        topBar.add(addGroupBtn, BorderLayout.EAST);
////
////        add(topBar, BorderLayout.NORTH);
////
////        // 🔹 리스트 영역
////        listPanel = new JPanel();
////        listPanel.setLayout(new BoxLayout(listPanel, BoxLayout.Y_AXIS));
////        listPanel.setBackground(Color.WHITE);
////
////        scrollPane = new JScrollPane(listPanel);
////        scrollPane.setBorder(null);
////        scrollPane.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
////
////        add(scrollPane, BorderLayout.CENTER);
////    }
////
////    /** 채팅방 리스트 갱신 */
////    public void setRooms(List<PrivateChatRoomListResultResponse.Row> rooms) {
////        listPanel.removeAll();
////
////        for (PrivateChatRoomListResultResponse.Row r : rooms) {
////            listPanel.add(createRoomItem(r));
////        }
////
////        listPanel.revalidate();
////        listPanel.repaint();
////    }
////
////    /** 리스트 항목 UI */
////    private JPanel createRoomItem(PrivateChatRoomListResultResponse.Row r) {
////
////        JPanel item = new JPanel(new BorderLayout());
////        item.setPreferredSize(new Dimension(400, 80));
////        item.setMaximumSize(new Dimension(Integer.MAX_VALUE, 80));
////        item.setBackground(Color.WHITE);
////        item.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(240, 240, 240)));
////
////        // 🔹 왼쪽 프로필 이미지
////        JPanel leftPanel = new JPanel();
////        leftPanel.setOpaque(false);
////        leftPanel.setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 12));
////
////        JLabel photoLabel = new JLabel();
////        photoLabel.setPreferredSize(new Dimension(55, 55));
////
////        if (r.base64 != null && !r.base64.isBlank()) {
////            try {
////                byte[] bytes = java.util.Base64.getDecoder().decode(r.base64);
////                Image raw = new ImageIcon(bytes).getImage();
////                if (r.memberPhotos != null && r.memberPhotos.size() > 1) {
////                    Image groupImg = makeGroupThumbnail(r.memberPhotos);
////                    photoLabel.setIcon(new ImageIcon(groupImg));
////                } else {
////                    Image rounded = makeRoundedImage(raw, 55, 25);
////                    photoLabel.setIcon(new ImageIcon(rounded));
////                }
////
////            } catch (Exception ignored) {
////                photoLabel.setText("noimg");
////            }
////        }
////
////        leftPanel.add(photoLabel);
////        item.add(leftPanel, BorderLayout.WEST);
////
////        // 🔹 가운데 (닉네임 + 마지막 메시지)
////        JPanel center = new JPanel();
////        center.setLayout(new BoxLayout(center, BoxLayout.Y_AXIS));
////        center.setOpaque(false);
////        center.setBorder(BorderFactory.createEmptyBorder(12, 0, 0, 0));
////
////        JLabel nameLabel = new JLabel(r.nickname);
////        nameLabel.setFont(new Font("맑은 고딕", Font.BOLD, 16));
////
////        JLabel msgLabel = new JLabel(r.lastMsg);
////        msgLabel.setFont(new Font("맑은 고딕", Font.PLAIN, 12));
////        msgLabel.setForeground(Color.GRAY);
////
////        center.add(nameLabel);
////        center.add(Box.createVerticalStrut(6));
////        center.add(msgLabel);
////
////        item.add(center, BorderLayout.CENTER);
////
////        // 🔹 오른쪽 시간
////        JLabel timeLabel = new JLabel(r.lastTime);
////        timeLabel.setFont(new Font("맑은 고딕", Font.PLAIN, 11));
////        timeLabel.setForeground(Color.GRAY);
////        timeLabel.setBorder(BorderFactory.createEmptyBorder(12, 0, 0, 12));
////
////        item.add(timeLabel, BorderLayout.EAST);
////
////        // 🔹 hover 효과
////        item.addMouseListener(new MouseAdapter() {
////            @Override
////            public void mouseEntered(MouseEvent e) {
////                item.setBackground(new Color(245, 245, 245));
////            }
////
////            @Override
////            public void mouseExited(MouseEvent e) {
////                item.setBackground(Color.WHITE);
////            }
////
////            @Override
////            public void mouseClicked(MouseEvent e) {
////
////                // 이미 열려있는 방인 경우
////                if (Application.chatPanelMap.containsKey(r.roomName)) {
////                    JOptionPane.showMessageDialog(null,
////                            "이미 열려있는 채팅방입니다.",
////                            "알림", JOptionPane.INFORMATION_MESSAGE);
////                    return;
////                }
////
////                // 서버에 입장 요청
////                Application.sender.sendMessage(
////                        new dto.request.EnterChatRequest(
////                                r.roomName,
////                                Application.me.getId()
////                        )
////                );
////            }
////        });
////
////        return item;
////    }
////
////    /** 프로필 둥글게 만들기 */
////    private Image makeRoundedImage(Image srcImg, int size, int arc) {
////
////        BufferedImage original = new BufferedImage(
////                srcImg.getWidth(null),
////                srcImg.getHeight(null),
////                BufferedImage.TYPE_INT_ARGB
////        );
////        Graphics2D g0 = original.createGraphics();
////        g0.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
////        g0.drawImage(srcImg, 0, 0, null);
////        g0.dispose();
////
////        BufferedImage scaled = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
////        Graphics2D g1 = scaled.createGraphics();
////        g1.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
////        g1.drawImage(original, 0, 0, size, size, null);
////        g1.dispose();
////
////        BufferedImage rounded = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
////        Graphics2D g2 = rounded.createGraphics();
////        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
////
////        g2.setClip(new java.awt.geom.RoundRectangle2D.Float(0, 0, size, size, arc, arc));
////        g2.drawImage(scaled, 0, 0, null);
////        g2.dispose();
////
////        return rounded;
////    }
////
////    /** 그룹채팅 생성 다이얼로그 열기 */
////    private void openGroupChatDialog(JFrame parent) {
////
////        List<FriendListResponse.Friend> friends = Application.friendCache;
////
////        if (friends == null || friends.isEmpty()) {
////            JOptionPane.showMessageDialog(this,
////                    "친구가 없습니다.\n먼저 친구를 추가하세요.",
////                    "알림", JOptionPane.INFORMATION_MESSAGE);
////            return;
////        }
////
////        GroupChatCreateDialog dialog = new GroupChatCreateDialog(parent, friends);
////        dialog.setLocationRelativeTo(parent);
////        dialog.setVisible(true);
////    }
////    
////    private Image makeGroupThumbnail(List<String> photos) {
////
////        int size = 55;
////        BufferedImage canvas = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
////        Graphics2D g = canvas.createGraphics();
////        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
////
////        // 최대 4장만 사용
////        int count = Math.min(photos.size(), 4);
////
////        List<Image> imgs = new ArrayList<>();
////
////        for (int i = 0; i < count; i++) {
////            try {
////                byte[] bytes = Base64.getDecoder().decode(photos.get(i));
////                Image raw = new ImageIcon(bytes).getImage();
////                Image rounded = makeRoundedImage(raw, 28, 20); // 개별 사진 둥글게
////                imgs.add(rounded);
////            } catch (Exception e) {}
////        }
////
////        // 배치 규칙
////        if (count == 1) {
////            g.drawImage(imgs.get(0), 0, 0, size, size, null);
////        }
////        else if (count == 2) {
////            g.drawImage(imgs.get(0), 0, 0, size/2, size, null);
////            g.drawImage(imgs.get(1), size/2, 0, size/2, size, null);
////        }
////        else if (count == 3) {
////            g.drawImage(imgs.get(0), 0,       0, size/2, size/2, null);
////            g.drawImage(imgs.get(1), size/2,  0, size/2, size/2, null);
////            g.drawImage(imgs.get(2), size/4, size/2, size/2, size/2, null);
////        }
////        else { // >=4
////            g.drawImage(imgs.get(0), 0,       0, size/2, size/2, null);
////            g.drawImage(imgs.get(1), size/2,  0, size/2, size/2, null);
////            g.drawImage(imgs.get(2), 0,      size/2, size/2, size/2, null);
////            g.drawImage(imgs.get(3), size/2, size/2, size/2, size/2, null);
////        }
////
////        g.dispose();
////        return canvas;
////    }
////}
////
