package view.frame;

import app.Application;
import dto.request.find.SendPwEmailCodeRequest;
import dto.request.find.VerifyEmailCodeRequest;
//import dto.request.find.ResetPasswordRequest;

import javax.swing.*;
import java.awt.*;

public class ResetPwFrame extends JFrame {

    private JTextField idField;
    private JTextField nameField;
    private JTextField emailField;

    private JButton sendCodeBtn;

    private JTextField codeField;
    private JButton verifyBtn;
    private JLabel verifyResultLabel;

    private JButton confirmBtn;

    public static boolean emailVerified = false;

    public ResetPwFrame() {

        setTitle("비밀번호 찾기");
        setSize(480, 330);
        setLayout(null);
        setLocationRelativeTo(null);
        setResizable(false);

        // ===== 아이디 =====
        JLabel idLabel = new JLabel("아이디");
        idLabel.setBounds(30, 20, 80, 30);
        add(idLabel);

        idField = new JTextField();
        idField.setBounds(120, 20, 200, 30);
        add(idField);

        // ===== 이름 =====
        JLabel nameLabel = new JLabel("이름");
        nameLabel.setBounds(30, 60, 80, 30);
        add(nameLabel);

        nameField = new JTextField();
        nameField.setBounds(120, 60, 200, 30);
        add(nameField);

        // ===== 이메일 =====
        JLabel emailLabel = new JLabel("이메일");
        emailLabel.setBounds(30, 100, 80, 30);
        add(emailLabel);

        emailField = new JTextField();
        emailField.setBounds(120, 100, 200, 30);
        add(emailField);

        sendCodeBtn = new JButton("인증번호 받기");
        sendCodeBtn.setBounds(330, 100, 120, 30);
        add(sendCodeBtn);

        // ===== 인증번호 =====
        JLabel codeLabel = new JLabel("인증번호");
        codeLabel.setBounds(30, 140, 80, 30);
        add(codeLabel);

        codeField = new JTextField();
        codeField.setBounds(120, 140, 100, 30);
        add(codeField);

        verifyBtn = new JButton("인증하기");
        verifyBtn.setBounds(230, 140, 90, 30);
        add(verifyBtn);

        verifyResultLabel = new JLabel("");
        verifyResultLabel.setBounds(330, 140, 180, 30);
        add(verifyResultLabel);

        // ===== 확인 버튼 =====
        confirmBtn = new JButton("확인");
        confirmBtn.setBounds(120, 200, 200, 40);
        add(confirmBtn);

        initListeners();
        setVisible(true);
    }

    private void initListeners() {

        // 이메일 인증번호 받기
        sendCodeBtn.addActionListener(e -> {

            String id = idField.getText().trim();
            String name = nameField.getText().trim();
            String email = emailField.getText().trim();

            if (id.isEmpty() || name.isEmpty() || email.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        "아이디, 이름, 이메일을 모두 입력해주세요.");
                return;
            }

            Application.sender.sendMessage(
                    new SendPwEmailCodeRequest(id, name, email)
            );

//            JOptionPane.showMessageDialog(this,
//                    "인증번호 요청을 전송했습니다.\n메일을 확인해주세요.");
        });

        // 인증하기
        verifyBtn.addActionListener(e -> {
            String email = emailField.getText().trim();
            String code = codeField.getText().trim();

            if (code.isEmpty()) {
                JOptionPane.showMessageDialog(this, "인증번호를 입력해주세요.");
                return;
            }

            Application.sender.sendMessage(new VerifyEmailCodeRequest(email, code));
        });

        // 확인 버튼
        confirmBtn.addActionListener(e -> {

            if (!ResetPwFrame.emailVerified) {
                JOptionPane.showMessageDialog(this,
                        "이메일 인증을 먼저 진행해주세요.");
                return;
            }

            String id = idField.getText().trim();

            // 새 비밀번호 입력 창 띄우기
            new ResetNewPasswordFrame(id);

            this.dispose();
        });
    }
}
