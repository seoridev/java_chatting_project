package view.frame;

import app.Application;
import domain.User;

import javax.swing.*;
import java.awt.*;
import java.util.Base64;

public class SettingFrame extends JFrame {

    public SettingFrame() {

        setTitle("설정");
        setSize(360, 520);
        setLocationRelativeTo(null);
        setResizable(false);

        User me = Application.me;

        JPanel wrapper = new JPanel();
        wrapper.setLayout(new BoxLayout(wrapper, BoxLayout.Y_AXIS));
        wrapper.setBackground(Color.WHITE);
        wrapper.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // ================================
        // 1) 프로필 사진 (가운데 정렬)
        // ================================
        JLabel photoLabel = new JLabel();
        photoLabel.setPreferredSize(new Dimension(90, 90));
        photoLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        try {
            byte[] bytes = Base64.getDecoder().decode(me.getProfilePhotoBase64());
            Image img = new ImageIcon(bytes).getImage();
            Image scaled = img.getScaledInstance(90, 90, Image.SCALE_SMOOTH);
            photoLabel.setIcon(new ImageIcon(scaled));
        } catch (Exception e) {
            photoLabel.setText("[NO IMG]");
        }

        wrapper.add(photoLabel);
        wrapper.add(Box.createVerticalStrut(25));


        // ================================
        // 2) 정보 표 (7줄)
        // ================================
        JPanel infoPanel = new JPanel(new GridLayout(7, 2, 5, 10));
        infoPanel.setBackground(new Color(250, 250, 250));

        infoPanel.add(new JLabel("아이디"));
        infoPanel.add(new JLabel(me.getId()));

        infoPanel.add(new JLabel("닉네임"));
        infoPanel.add(new JLabel(me.getNickname()));

        infoPanel.add(new JLabel("이름"));
        infoPanel.add(new JLabel(me.getName()));

        infoPanel.add(new JLabel("이메일"));
        infoPanel.add(new JLabel(me.getEmail()));

        infoPanel.add(new JLabel("성별"));
        infoPanel.add(new JLabel(me.getGender()));

        infoPanel.add(new JLabel("생년월일"));
        infoPanel.add(new JLabel(me.getBirthday() != null ? me.getBirthday().toString() : "-"));

        infoPanel.add(new JLabel("상태 메시지"));
        infoPanel.add(new JLabel(me.getStatusMessage()));

        wrapper.add(infoPanel);
        wrapper.add(Box.createVerticalStrut(30));

        // ================================
        // 3) 비밀번호 변경 버튼 (오른쪽 정렬)
        // ================================
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        btnPanel.setBackground(Color.WHITE);

        JButton resetBtn = new JButton("비밀번호 변경");
        resetBtn.setBackground(new Color(255, 255, 255));
        resetBtn.setFont(new Font("맑은 고딕", Font.BOLD, 12));
        resetBtn.setFocusPainted(false);

        // 버튼 크기 고정
        resetBtn.setPreferredSize(new Dimension(130, 35));
        resetBtn.setMaximumSize(new Dimension(130, 35));
        resetBtn.setMinimumSize(new Dimension(130, 35));

        resetBtn.addActionListener(e -> {
            new ResetNewPasswordFrame(me.getId()).setVisible(true);
        });

        btnPanel.add(resetBtn);
        wrapper.add(btnPanel);
        getContentPane().add(wrapper);
    }
}
