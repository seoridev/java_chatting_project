// view/dialog/GroupChatCreateDialog.java

package view.dialog;

import app.Application;
import dto.request.group.GroupChatCreateRequest;
import dto.response.friend.FriendListResponse;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class GroupChatCreateDialog extends JDialog {

    private JTextField roomNameField;
    private JPanel listPanel;
    private List<JCheckBox> checkBoxes = new ArrayList<>();
    private List<FriendListResponse.Friend> friends;

    public GroupChatCreateDialog(JFrame owner, List<FriendListResponse.Friend> friends) {
        super(owner, "단체 채팅 만들기", true);
        this.friends = friends;

        setLayout(new BorderLayout());
        setSize(350, 500);

        // 상단: 방 이름 입력
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel nameLabel = new JLabel("방 이름 (선택)");
        roomNameField = new JTextField();
        roomNameField.setColumns(20);

        topPanel.add(nameLabel, BorderLayout.NORTH);
        topPanel.add(roomNameField, BorderLayout.CENTER);

        add(topPanel, BorderLayout.NORTH);

        // 중앙: 친구 목록 + 체크박스
        listPanel = new JPanel();
        listPanel.setLayout(new BoxLayout(listPanel, BoxLayout.Y_AXIS));

        for (FriendListResponse.Friend f : friends) {
            JCheckBox cb = new JCheckBox(f.nickname + " (" + f.userId + ")");
            cb.putClientProperty("userId", f.userId);
            checkBoxes.add(cb);
            listPanel.add(cb);
        }

        JScrollPane scrollPane = new JScrollPane(listPanel);
        add(scrollPane, BorderLayout.CENTER);

        // 하단: 버튼들
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton cancelBtn = new JButton("취소");
        JButton okBtn = new JButton("확인");

        cancelBtn.addActionListener(e -> dispose());
        okBtn.addActionListener(e -> onConfirm());

        bottomPanel.add(cancelBtn);
        bottomPanel.add(okBtn);

        add(bottomPanel, BorderLayout.SOUTH);
    }

    private void onConfirm() {
        String myId = Application.me.getId(); // getId() 대신 실제 필드/메서드에 맞게 사용

        List<String> selectedIds = new ArrayList<>();
        for (JCheckBox cb : checkBoxes) {
            if (cb.isSelected()) {
                String uid = (String) cb.getClientProperty("userId");
                selectedIds.add(uid);
            }
        }

        if (selectedIds.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "최소 한 명 이상의 친구를 선택해야 합니다.",
                    "알림", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String roomName = roomNameField.getText().trim();

        GroupChatCreateRequest req =
                new GroupChatCreateRequest(myId, roomName, selectedIds);

        Application.sender.sendMessage(req);

        dispose();
    }
}
