package view.frame;

import app.Application;
import dto.request.find.FindIdRequest;
import dto.request.find.SendEmailCodeRequest;
import dto.request.find.VerifyEmailCodeRequest;

import javax.swing.*;
import java.awt.*;

public class FindIdFrame extends JFrame {

    private JTextField nameField;
    private JTextField birthdayField;
    private JTextField emailField;

    private JButton sendCodeBtn;

    private JTextField codeField;
    private JButton verifyBtn;
    private JLabel verifyResultLabel;

    private JButton confirmBtn;

    public static boolean emailVerified = false;

    public FindIdFrame() {
        setTitle("아이디 찾기");
        setSize(480, 330);
        setLayout(null);
        setLocationRelativeTo(null);
        setResizable(false);

        // ===== 이름 =====
        JLabel nameLabel = new JLabel("이름");
        nameLabel.setBounds(30, 20, 80, 30);
        add(nameLabel);

        nameField = new JTextField();
        nameField.setBounds(120, 20, 200, 30);
        add(nameField);

        // ===== 생년월일 =====
        JLabel birthLabel = new JLabel("생년월일");
        birthLabel.setBounds(30, 60, 80, 30);
        add(birthLabel);

        birthdayField = new JTextField("");
        birthdayField.setBounds(120, 60, 200, 30);
        add(birthdayField);

        // ===== 이메일 주소 =====
        JLabel emailLabel = new JLabel("이메일 주소");
        emailLabel.setBounds(30, 100, 80, 30);
        add(emailLabel);

        emailField = new JTextField();
        emailField.setBounds(120, 100, 200, 30);
        add(emailField);

        sendCodeBtn = new JButton("인증번호 받기");
        sendCodeBtn.setBounds(330, 100, 120, 30);
        add(sendCodeBtn);

        // ===== 인증번호 입력 =====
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

        // ===== 리스너 등록 =====
        initListeners();

        setVisible(true);
    }

    private void initListeners() {

        // [인증번호 받기]
    	sendCodeBtn.addActionListener(e -> {

    	    String name = nameField.getText().trim();
    	    String birthday = birthdayField.getText().trim();
    	    String email = emailField.getText().trim();

    	    if (name.isEmpty() || birthday.isEmpty() || email.isEmpty()) {
    	        JOptionPane.showMessageDialog(this,
    	                "이름, 생년월일, 이메일을 모두 입력해주세요.");
    	        return;
    	    }

    	    // 서버에 이름, 생년월일, 이메일 전송
    	    Application.sender.sendMessage(
    	            new SendEmailCodeRequest(name, birthday, email)
    	    );

//    	    JOptionPane.showMessageDialog(this,
//    	            "인증번호 요청을 전송했습니다.\n잠시만 기다려주세요.");
    	});


        // [인증하기]
        verifyBtn.addActionListener(e -> {
            String email = emailField.getText().trim();
            String code = codeField.getText().trim();

            if (code.isEmpty()) {
                JOptionPane.showMessageDialog(this, "인증번호를 입력해주세요.");
                return;
            }

            Application.sender.sendMessage(new VerifyEmailCodeRequest(email, code));
        });

        // [확인]
        confirmBtn.addActionListener(e -> {

            if (!emailVerified) {
                JOptionPane.showMessageDialog(this,
                        "이메일 인증을 먼저 진행해주세요.");
                return;
            }

            String name = nameField.getText().trim();
            String birthday = birthdayField.getText().trim();
            String email = emailField.getText().trim();

            if (name.isEmpty() || birthday.isEmpty() || email.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        "이름, 생년월일, 이메일을 모두 입력해주세요.");
                return;
            }

            // 서버에 아이디 찾기 요청
            Application.sender.sendMessage(
                    new FindIdRequest(name, birthday, email)
            );

//            JOptionPane.showMessageDialog(this,
//                    "아이디 찾기 요청이 전송되었습니다.\n잠시 후 결과를 확인해주세요.");
        });
    }
}
