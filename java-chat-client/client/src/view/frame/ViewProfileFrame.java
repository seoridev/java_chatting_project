package view.frame;

import javax.swing.*;

import app.Application;
import domain.User;

import java.awt.*;
import java.util.Base64;

public class ViewProfileFrame extends JFrame {

	private JLabel IdShowLabel;
    private JLabel NameShowLabel;
    private JLabel NicknameShowLabel;
    private JLabel EmailShowLabel;
    private JLabel GenderShowLabel;
    private JLabel BirthdayShowLabel;
    private JLabel photoLabel;
    
    private String font ="배달의민족 주아";

    public ViewProfileFrame() {
        initComponents();
        loadUserData();   //
    }

    private void initComponents() {
        setTitle("View Profile");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(480, 320);
        setLocationRelativeTo(null);

        JPanel content = new JPanel();
        content.setLayout(null);
        content.setBackground(new Color(254, 249, 0));
        setContentPane(content);

        JLabel title = new JLabel("프로필");
        title.setFont(new Font(font, Font.BOLD, 20));
        title.setBounds(12, 10, 200, 30);
        content.add(title);

        JLabel IdLabel = new JLabel("아이디 :");
        IdLabel.setFont(new Font(font, Font.PLAIN, 12));
        IdLabel.setBounds(26, 50, 80, 15);
        content.add(IdLabel);

        JLabel NameLabel = new JLabel("이름 :");
        NameLabel.setFont(new Font(font, Font.PLAIN, 12));
        NameLabel.setBounds(26, 90, 80, 15);
        content.add(NameLabel);

        JLabel NicknameLabel = new JLabel("닉네임 :");
        NicknameLabel.setFont(new Font(font, Font.PLAIN, 12));
        NicknameLabel.setBounds(26, 130, 80, 15);
        content.add(NicknameLabel);

        JLabel EmailLabel = new JLabel("이메일 :");
        EmailLabel.setFont(new Font(font, Font.PLAIN, 12));
        EmailLabel.setBounds(26, 170, 80, 15);
        content.add(EmailLabel);

        JLabel GenderLabel = new JLabel("성별 :");
        GenderLabel.setFont(new Font(font, Font.PLAIN, 12));
        GenderLabel.setBounds(26, 210, 80, 15);
        content.add(GenderLabel);

        JLabel BirthdayLabel = new JLabel("생년월일 :");
        BirthdayLabel.setFont(new Font(font, Font.PLAIN, 12));
        BirthdayLabel.setBounds(26, 250, 80, 15);
        content.add(BirthdayLabel);

        // ----------- ShowLabel 필드들 초기화 -----------

        IdShowLabel = new JLabel("________");
        IdShowLabel.setFont(new Font(font, Font.PLAIN, 12));
        IdShowLabel.setBounds(125, 50, 200, 15);
        content.add(IdShowLabel);

        NameShowLabel = new JLabel("________");
        NameShowLabel.setFont(new Font(font, Font.PLAIN, 12));
        NameShowLabel.setBounds(125, 90, 200, 15);
        content.add(NameShowLabel);

        NicknameShowLabel = new JLabel("________");
        NicknameShowLabel.setFont(new Font(font, Font.PLAIN, 12));
        NicknameShowLabel.setBounds(125, 130, 200, 15);
        content.add(NicknameShowLabel);

        EmailShowLabel = new JLabel("________");
        EmailShowLabel.setFont(new Font(font, Font.PLAIN, 12));
        EmailShowLabel.setBounds(125, 170, 250, 15);
        content.add(EmailShowLabel);

        GenderShowLabel = new JLabel("________");
        GenderShowLabel.setFont(new Font(font, Font.PLAIN, 12));
        GenderShowLabel.setBounds(125, 210, 200, 15);
        content.add(GenderShowLabel);

        BirthdayShowLabel = new JLabel("________");
        BirthdayShowLabel.setFont(new Font(font, Font.PLAIN, 12));
        BirthdayShowLabel.setBounds(125, 250, 200, 15);
        content.add(BirthdayShowLabel);
        
        photoLabel = new JLabel();
        photoLabel.setBounds(300, 60, 120, 120);
        photoLabel.setBorder(BorderFactory.createLineBorder(Color.DARK_GRAY));
        content.add(photoLabel);
    }

    private void loadUserData() {
        User u = Application.me;
        if (u == null) return;

        IdShowLabel.setText(u.getId());
        NameShowLabel.setText(u.getName());
        NicknameShowLabel.setText(u.getNickname());
        EmailShowLabel.setText(u.getEmail());
        GenderShowLabel.setText(u.getGender());

        if (u.getBirthday() != null)
            BirthdayShowLabel.setText(u.getBirthday().toString());
        else
            BirthdayShowLabel.setText("-");

        // ========================
        //   ★ 프로필 이미지 설정
        // ========================
        if (u.getProfilePhotoBase64() != null) {
            try {
                byte[] bytes = Base64.getDecoder().decode(u.getProfilePhotoBase64());
                ImageIcon icon = new ImageIcon(bytes);

                Image img = icon.getImage().getScaledInstance(
                        120, 120, Image.SCALE_SMOOTH
                );

                photoLabel.setIcon(new ImageIcon(img));

            } catch (Exception e) {
                e.printStackTrace();
            }
        } else {
            photoLabel.setIcon(null);
        }
    }
}
