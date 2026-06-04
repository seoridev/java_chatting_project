package view.frame;

import app.Application;
import dto.request.find.UpdatePasswordRequest;

import javax.swing.*;
import java.awt.*;

public class ResetNewPasswordFrame extends JFrame {

    private JPasswordField newPwField;
    private JPasswordField confirmPwField;
    private JButton okBtn;

    private final String userId; // 어떤 유저의 비밀번호인지 알아야 함

    public ResetNewPasswordFrame(String userId) {

        this.userId = userId;

        setTitle("새 비밀번호 설정");
        setSize(400, 250);
        setLayout(null);
        setLocationRelativeTo(null);
        setResizable(false);

        // ===== 비밀번호 =====
        JLabel pwLabel = new JLabel("비밀번호");
        pwLabel.setBounds(40, 40, 100, 30);
        add(pwLabel);

        newPwField = new JPasswordField();
        newPwField.setBounds(150, 40, 180, 30);
        add(newPwField);

        // ===== 비밀번호 확인 =====
        JLabel confirmLabel = new JLabel("비밀번호 확인");
        confirmLabel.setBounds(40, 90, 100, 30);
        add(confirmLabel);

        confirmPwField = new JPasswordField();
        confirmPwField.setBounds(150, 90, 180, 30);
        add(confirmPwField);

        // ===== 확인 버튼 =====
        okBtn = new JButton("확인");
        okBtn.setBounds(120, 150, 150, 40);
        add(okBtn);

        initListeners();

        setVisible(true);
    }

    private void initListeners() {

        okBtn.addActionListener(e -> {

            String pw = new String(newPwField.getPassword());
            String confirm = new String(confirmPwField.getPassword());

            if (pw.isEmpty() || confirm.isEmpty()) {
                JOptionPane.showMessageDialog(this, "비밀번호를 모두 입력해주세요.");
                return;
            }

            if (!pw.equals(confirm)) {
                JOptionPane.showMessageDialog(this, "비밀번호가 일치하지 않습니다.");
                return;
            }

            // 서버로 비밀번호 변경 요청 전송
            Application.sender.sendMessage(
                    new UpdatePasswordRequest(userId, pw)
            );

//            JOptionPane.showMessageDialog(this,
//                    "비밀번호 변경 요청을 전송했습니다.\n잠시 후 결과를 확인해주세요.");

            this.dispose();
        });
    }
}
