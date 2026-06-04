// src/view/frame/AddFriendFrame.java
package view.frame.friend;

import app.Application;
import dto.request.friend.FriendAddRequest;
import dto.request.friend.FriendSearchRequest;
import dto.response.friend.FriendSearchResultResponse;

import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.Base64;
import java.io.ByteArrayInputStream;
import javax.imageio.ImageIO;

public class AddFriendFrame extends JFrame {

    private JTextField idField;
    private JButton searchButton;

    // 검색 결과 영역
    private JPanel resultPanel;
    private JLabel profileLabel;
    private JLabel nicknameLabel;
    private JButton addFriendButton;

    // 현재 검색된 유저 id 저장
    private String currentFriendId;

    public AddFriendFrame() {
        setTitle("친구 추가");
        setSize(350, 300);
        setLocationRelativeTo(null);
        getContentPane().setLayout(new BorderLayout());
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        // 상단 검색 바
        JPanel searchPanel = new JPanel(new BorderLayout(5, 5));
        searchPanel.setBackground(new Color(255, 255, 255));
        searchPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        idField = new JTextField();
        searchButton = new JButton("검색");

        searchPanel.add(idField, BorderLayout.CENTER);
        searchPanel.add(searchButton, BorderLayout.EAST);

        getContentPane().add(searchPanel, BorderLayout.NORTH);

        // 결과 패널
        resultPanel = new JPanel();
        resultPanel.setLayout(new BoxLayout(resultPanel, BoxLayout.Y_AXIS));
        resultPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        resultPanel.setBackground(Color.WHITE);

        profileLabel = new JLabel();
        profileLabel.setHorizontalAlignment(SwingConstants.CENTER);
        profileLabel.setPreferredSize(new Dimension(100, 100));
        profileLabel.setAlignmentX(Component.CENTER_ALIGNMENT); 

        nicknameLabel = new JLabel("검색 결과 없음");
        nicknameLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        nicknameLabel.setFont(new Font("맑은 고딕", Font.BOLD, 16));


        addFriendButton = new JButton("친구 추가");
        addFriendButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        addFriendButton.setEnabled(false);


        resultPanel.add(profileLabel);
        resultPanel.add(Box.createVerticalStrut(10));
        resultPanel.add(nicknameLabel);
        resultPanel.add(Box.createVerticalStrut(10));
        resultPanel.add(addFriendButton);

        getContentPane().add(resultPanel, BorderLayout.CENTER);

        // 이벤트 연결
        searchButton.addActionListener(e -> onSearch());
        addFriendButton.addActionListener(e -> onAddFriend());
    }

    /** [검색] 버튼 눌렀을 때 */
    private void onSearch() {
        String targetId = idField.getText().trim();
        if (targetId.isEmpty()) {
            JOptionPane.showMessageDialog(this, "아이디를 입력해주세요.");
            return;
        }

        if (Application.me == null) {
            JOptionPane.showMessageDialog(this, "로그인 정보가 없습니다.");
            return;
        }
        
        FriendSearchRequest friendSearchRequest =  new FriendSearchRequest(Application.me.getId(), targetId);
        System.out.println(friendSearchRequest.toString());
        // 서버에 검색 요청
        Application.sender.sendMessage(friendSearchRequest);
    }

    /** [친구 추가] 버튼 눌렀을 때 */
    private void onAddFriend() {
        if (currentFriendId == null || currentFriendId.isEmpty()) {
            JOptionPane.showMessageDialog(this, "추가할 친구가 없습니다.");
            return;
        }

        Application.sender.sendMessage(
                new FriendAddRequest(Application.me.getId(), currentFriendId)
        );
    }

    /** MessageReceiver에서 호출해서 검색 결과를 이 프레임에 표시 */
    public void showSearchResult(FriendSearchResultResponse res) {

        if (!res.isFound()) {
            nicknameLabel.setText("-");
            profileLabel.setIcon(null);
            addFriendButton.setEnabled(false);
            currentFriendId = null;
            return;
        }

        currentFriendId = res.getUserId();
        nicknameLabel.setText(res.getNickname() + " (" + res.getUserId() + ")");
        addFriendButton.setEnabled(true);

        // 프로필 사진 Base64 → ImageIcon
        if (res.getProfileBase64() != null && !res.getProfileBase64().isEmpty()) {
            try {
                byte[] bytes = Base64.getDecoder().decode(res.getProfileBase64());
                ByteArrayInputStream bais = new ByteArrayInputStream(bytes);
                BufferedImage img = ImageIO.read(bais);

                if (img != null) {
                    Image scaled = img.getScaledInstance(100, 100, Image.SCALE_SMOOTH);
                    profileLabel.setIcon(new ImageIcon(scaled));
                } else {
                    profileLabel.setIcon(null);
                }
            } catch (Exception e) {
                e.printStackTrace();
                profileLabel.setIcon(null);
            }
        } else {
            profileLabel.setIcon(null);
        }
    }
}
