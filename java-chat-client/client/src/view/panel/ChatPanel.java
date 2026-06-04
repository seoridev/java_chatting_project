package view.panel;

import app.Application;
import dto.request.MessageRequest;
import dto.request.emoticon.GetEmoticonListRequest;
import dto.request.file.FileSendRequest;
import dto.request.file.ImageSendRequest;
import dto.type.MessageType;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.File;
import java.io.FileOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;

public class ChatPanel extends JPanel implements ActionListener {

    private final String chatRoomName;

    private JPanel messagePanel;
    private JScrollPane scrollPane;

    private final JTextField msgTextF = new JTextField();
    private final JButton   sendBtn   = new JButton("전송");

    // 이모티콘(:) / 파일(+)
    private JButton emoticonBtn;
    private JButton fileBtn;

    // 검색 상태
    private final List<BubblePanel> searchResults = new ArrayList<>();
    private int currentSearchIndex = -1;

    // 색상 정의
    private static final Color CHAT_BG            = new Color(186, 206, 224);
    private static final Color MY_BUBBLE_COLOR    = new Color(254, 232, 0);
    private static final Color OTHER_BUBBLE_COLOR = Color.WHITE;
    private static final Color HIGHLIGHT_COLOR    = new Color(255, 255, 150);

    // ===========================
    //  생성자
    // ===========================
    public ChatPanel(JFrame frame, String chatRoomName) {
        this.chatRoomName = chatRoomName;

        setLayout(new BorderLayout());
        setBackground(CHAT_BG);

        // ===========================
        //   메시지 영역 (스크롤)
        // ===========================
        messagePanel = new JPanel();
        messagePanel.setLayout(new BoxLayout(messagePanel, BoxLayout.Y_AXIS));
        messagePanel.setBackground(CHAT_BG);

        scrollPane = new JScrollPane(messagePanel);
        scrollPane.setBorder(null);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.getVerticalScrollBar().setUnitIncrement(20);
        scrollPane.getViewport().setBackground(CHAT_BG);

        add(scrollPane, BorderLayout.CENTER);

        // ===========================
        //   메시지 입력 영역
        // ===========================
        JPanel inputPanel = new JPanel(new BorderLayout());
        inputPanel.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        inputPanel.setBackground(new Color(254, 232, 0)); // 노란색

        // 왼쪽 (:), (+)
        JPanel leftButtons = new JPanel(new FlowLayout(FlowLayout.LEFT, 3, 0));
        leftButtons.setOpaque(false);

        emoticonBtn = new JButton(":)");
        emoticonBtn.setFocusable(false);
        emoticonBtn.setMargin(new Insets(2, 6, 2, 6));
        emoticonBtn.setFont(new Font("맑은 고딕", Font.PLAIN, 12));
        // 이모티콘 목록 요청
        emoticonBtn.addActionListener(e ->
                Application.sender.sendMessage(new GetEmoticonListRequest())
        );

        fileBtn = new JButton("+");
        fileBtn.setFocusable(false);
        fileBtn.setMargin(new Insets(2, 6, 2, 6));
        fileBtn.setFont(new Font("맑은 고딕", Font.PLAIN, 12));

        leftButtons.add(emoticonBtn);
        leftButtons.add(fileBtn);

        inputPanel.add(leftButtons, BorderLayout.WEST);

        // 입력창
        msgTextF.setFont(new Font("맑은 고딕", Font.PLAIN, 13));
        inputPanel.add(msgTextF, BorderLayout.CENTER);

        // 전송 버튼
        sendBtn.setFont(new Font("맑은 고딕", Font.BOLD, 13));
        sendBtn.addActionListener(this);
        inputPanel.add(sendBtn, BorderLayout.EAST);

        // 엔터로 전송
        msgTextF.addActionListener(this);

        add(inputPanel, BorderLayout.SOUTH);

        // 파일 버튼 기능 연결
        setupFileButton();
    }

    // ===========================
    //   말풍선 (텍스트)
    // ===========================
    class BubblePanel extends JPanel {

        private final String msg;
        private final boolean isMe;
        private Color baseColor;

        private static final int MAX_TEXT_WIDTH = 220;
        private static final int PADDING_H      = 12;
        private static final int PADDING_V      = 8;

        private final JLabel label;

        public BubblePanel(String msg, boolean isMe) {
            this.msg = msg;
            this.isMe = isMe;
            this.baseColor = isMe ? MY_BUBBLE_COLOR : OTHER_BUBBLE_COLOR;

            setOpaque(false);
            setLayout(new BorderLayout());

            Font font = new Font("배달의민족 주아", Font.PLAIN, 14);

            // 줄바꿈 처리
            String html = wrapTextToHtml(msg, font, MAX_TEXT_WIDTH);

            label = new JLabel(html);
            label.setFont(font);
            label.setOpaque(false);

            setBorder(BorderFactory.createEmptyBorder(PADDING_V, PADDING_H, PADDING_V, PADDING_H));
            add(label, BorderLayout.CENTER);
        }

        private String wrapTextToHtml(String text, Font font, int maxWidth) {
            FontMetrics fm = getFontMetrics(font);

            java.util.List<String> lines = new ArrayList<>();
            StringBuilder line = new StringBuilder();

            for (int i = 0; i < text.length(); i++) {
                char ch = text.charAt(i);

                if (ch == '\n') {
                    lines.add(line.toString());
                    line.setLength(0);
                    continue;
                }

                String candidate = line.toString() + ch;
                int w = fm.stringWidth(candidate);

                if (w > maxWidth && line.length() > 0) {
                    lines.add(line.toString());
                    line.setLength(0);
                    line.append(ch);
                } else {
                    line.append(ch);
                }
            }
            if (line.length() > 0 || lines.isEmpty()) {
                lines.add(line.toString());
            }

            StringBuilder html = new StringBuilder("<html>");
            for (int i = 0; i < lines.size(); i++) {
                html.append(lines.get(i).replace(" ", "&nbsp;"));
                if (i < lines.size() - 1) html.append("<br>");
            }
            html.append("</html>");

            return html.toString();
        }

        @Override
        public Dimension getPreferredSize() {
            Dimension labelSize = label.getPreferredSize();

            int w = labelSize.width + PADDING_H * 2;
            int h = labelSize.height + PADDING_V * 2;

            if (w > MAX_TEXT_WIDTH + PADDING_H * 2)
                w = MAX_TEXT_WIDTH + PADDING_H * 2;

            return new Dimension(w, h);
        }

        @Override
        public Dimension getMaximumSize() {
            return getPreferredSize();
        }

        @Override
        public Dimension getMinimumSize() {
            return getPreferredSize();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int arc = 20;

            int width  = getWidth();
            int height = getHeight();

            if (isMe) {
                g2.setColor(new Color(0, 0, 0, 40));
                g2.fillRoundRect(3, 3, width - 3, height - 3, arc, arc);
            }

            g2.setColor(baseColor);
            g2.fillRoundRect(0, 0, width - 3, height - 3, arc, arc);

            g2.dispose();
            super.paintComponent(g);
        }

        public String getMessageText() { return msg; }

        public void setHighlight(boolean on) {
            if (on) baseColor = HIGHLIGHT_COLOR;
            else    baseColor = isMe ? MY_BUBBLE_COLOR : OTHER_BUBBLE_COLOR;
            repaint();
        }
    }

    // ===========================
    //   텍스트 메시지 카드 추가
    // ===========================
    private void addMessageRow(String rawUserName, String msg, boolean isMe) {

        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setOpaque(false);
        card.setAlignmentX(Component.LEFT_ALIGNMENT);

        // 닉네임 라인 (상대방만)
        if (!isMe && rawUserName != null && !rawUserName.isBlank()) {

            JLabel nameLabel = new JLabel(rawUserName);
            nameLabel.setFont(new Font("맑은 고딕", Font.PLAIN, 11));
            nameLabel.setForeground(Color.DARK_GRAY);

            JPanel nameLine = new JPanel();
            nameLine.setLayout(new BoxLayout(nameLine, BoxLayout.X_AXIS));
            nameLine.setOpaque(false);

            nameLine.add(Box.createHorizontalStrut(12));
            nameLine.add(nameLabel);
            nameLine.add(Box.createHorizontalGlue());

            nameLine.setMaximumSize(new Dimension(
                    Integer.MAX_VALUE,
                    nameLine.getPreferredSize().height
            ));

            card.add(nameLine);
            card.add(Box.createVerticalStrut(2));
        }

        // 말풍선
        BubblePanel bubble = new BubblePanel(msg, isMe);

        JPanel bubbleLine = new JPanel();
        bubbleLine.setLayout(new BoxLayout(bubbleLine, BoxLayout.X_AXIS));
        bubbleLine.setOpaque(false);

        if (isMe) {
            bubbleLine.add(Box.createHorizontalGlue());
            bubbleLine.add(bubble);
            bubbleLine.add(Box.createHorizontalStrut(10));
        } else {
            bubbleLine.add(Box.createHorizontalStrut(10));
            bubbleLine.add(bubble);
            bubbleLine.add(Box.createHorizontalGlue());
        }

        bubbleLine.setMaximumSize(new Dimension(
                Integer.MAX_VALUE,
                bubbleLine.getPreferredSize().height
        ));

        card.add(bubbleLine);

        // messagePanel에 추가
        messagePanel.add(Box.createVerticalStrut(6));
        messagePanel.add(card);

        messagePanel.revalidate();
        messagePanel.repaint();

        scrollToBottom();
    }

    public void addMessageBubble(String msg, boolean isMe) {
        addMessageRow(isMe ? null : "", msg, isMe);
    }

    // ===========================
    //   서버 → 메시지 수신
    // ===========================
    public void addMessage(MessageType messageType, String userName, String message) {

        if (messageType != MessageType.CHAT) {
            addSystemMessage(message);
            return;
        }

        boolean isMe = isMyDisplay(userName);

        if (isMe) {
            addMessageRow(null, message, true);
        } else {
            addMessageRow(userName, message, false);
        }
    }

    // ===========================
    //   시스템 메시지
    // ===========================
    private void addSystemMessage(String msg) {

        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setOpaque(false);
        card.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel label = new JLabel(msg);
        label.setFont(new Font("맑은 고딕", Font.ITALIC, 12));
        label.setForeground(new Color(80, 80, 80));
        label.setOpaque(false);
        label.setBorder(BorderFactory.createEmptyBorder(2, 4, 2, 4));

        JPanel line = new JPanel();
        line.setLayout(new BoxLayout(line, BoxLayout.X_AXIS));
        line.setOpaque(false);

        line.add(Box.createHorizontalGlue());
        line.add(label);
        line.add(Box.createHorizontalGlue());

        card.add(Box.createVerticalStrut(6));
        card.add(line);
        card.add(Box.createVerticalStrut(6));

        messagePanel.add(card);
        messagePanel.add(Box.createVerticalStrut(6));

        messagePanel.revalidate();
        messagePanel.repaint();

        scrollToBottom();
    }

    // ===========================
    //   검색 관련
    // ===========================
    private void clearSearchHighlight() {
        clearSearchHighlight(messagePanel);
        messagePanel.repaint();
    }

    private void clearSearchHighlight(Container container) {
        for (Component c : container.getComponents()) {
            if (c instanceof BubblePanel) {
                ((BubblePanel) c).setHighlight(false);
            } else if (c instanceof Container) {
                clearSearchHighlight((Container) c);
            }
        }
    }

    public void performSearch(String keyword) {
        clearSearchHighlight();
        searchResults.clear();
        currentSearchIndex = -1;

        if (keyword == null || keyword.isBlank()) {
            return;
        }

        String lower = keyword.toLowerCase();
        collectSearchResults(messagePanel, lower);

        if (!searchResults.isEmpty()) {
            currentSearchIndex = 0;
            highlightCurrentResultAndScroll();
        }
    }

    private void collectSearchResults(Container container, String lowerKeyword) {
        for (Component c : container.getComponents()) {
            if (c instanceof BubblePanel) {
                BubblePanel b = (BubblePanel) c;
                String text = b.getMessageText();
                if (text != null && text.toLowerCase().contains(lowerKeyword)) {
                    searchResults.add(b);
                }
            } else if (c instanceof Container) {
                collectSearchResults((Container) c, lowerKeyword);
            }
        }
    }

    private void highlightCurrentResultAndScroll() {
        if (currentSearchIndex < 0 || currentSearchIndex >= searchResults.size()) return;

        clearSearchHighlight();

        BubblePanel target = searchResults.get(currentSearchIndex);
        target.setHighlight(true);

        SwingUtilities.invokeLater(() -> {
            Rectangle rect = target.getBounds();
            Rectangle visible = SwingUtilities.convertRectangle(
                    target.getParent(), rect, messagePanel
            );
            messagePanel.scrollRectToVisible(visible);
        });
    }

    public void gotoNextSearchResult() {
        if (searchResults.isEmpty()) return;
        currentSearchIndex = (currentSearchIndex + 1) % searchResults.size();
        highlightCurrentResultAndScroll();
    }

    public void gotoPrevSearchResult() {
        if (searchResults.isEmpty()) return;
        currentSearchIndex = (currentSearchIndex - 1 + searchResults.size()) % searchResults.size();
        highlightCurrentResultAndScroll();
    }

    public int getSearchResultCount() {
        return searchResults.size();
    }

    public int getCurrentSearchIndex() {
        return currentSearchIndex;
    }

    // ===========================
    //   메시지 전송 (텍스트)
    // ===========================
    @Override
    public void actionPerformed(ActionEvent e) {

        String message = msgTextF.getText().trim();

        if (!message.isEmpty()) {

            String displayName = Application.me.getNickname() + "(" + Application.me.getId() + ")";

            Application.sender.sendMessage(
                    new MessageRequest(MessageType.CHAT, chatRoomName, displayName, message)
            );

            addMessageRow(null, message, true);
        }

        msgTextF.setText("");
    }

    // ===========================
    //   파일 버튼 설정
    // ===========================
    private void setupFileButton() {
        fileBtn.addActionListener(e -> openFileChooserAndSend());
    }

    private void openFileChooserAndSend() {
        JFileChooser chooser = new JFileChooser();
        int result = chooser.showOpenDialog(this);
        if (result != JFileChooser.APPROVE_OPTION) return;

        File file = chooser.getSelectedFile();
        if (file == null || !file.isFile()) return;

        String fileName = file.getName();
        Path path = file.toPath();

        byte[] data;
        try {
            data = Files.readAllBytes(path);
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this,
                    "파일을 읽는 중 오류가 발생했습니다.",
                    "오류",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        String mimeType = null;
        try {
            mimeType = Files.probeContentType(path);
        } catch (Exception ignore) {}

        if (mimeType == null || mimeType.isBlank()) {
            mimeType = guessMimeTypeByExtension(fileName);
        }

        boolean isImage = isImageFile(fileName, mimeType);

        String myId = Application.me.getId();
        String base64 = Base64.getEncoder().encodeToString(data);

        if (isImage) {
            // 사진 전송
            Application.sender.sendMessage(
                    new ImageSendRequest(
                            chatRoomName, myId, fileName, mimeType, base64
                    )
            );
        } else {
            // 일반 파일 전송
            Application.sender.sendMessage(
                    new FileSendRequest(
                            chatRoomName, myId, fileName, mimeType, base64
                    )
            );
        }
    }

    private boolean isImageFile(String fileName, String mimeType) {
        String lower = fileName.toLowerCase();

        if (lower.endsWith(".jpg") || lower.endsWith(".jpeg") || lower.endsWith(".png")) {
            return true;
        }

        if (mimeType != null) {
            String m = mimeType.toLowerCase();
            return m.startsWith("image/");
        }

        return false;
    }

    private String guessMimeTypeByExtension(String fileName) {
        String lower = fileName.toLowerCase();
        if (lower.endsWith(".jpg") || lower.endsWith(".jpeg")) return "image/jpeg";
        if (lower.endsWith(".png"))  return "image/png";
        if (lower.endsWith(".gif"))  return "image/gif";
        if (lower.endsWith(".txt"))  return "text/plain";
        if (lower.endsWith(".pdf"))  return "application/pdf";
        return "application/octet-stream";
    }

    // ===========================
    //   이모티콘 / 이미지 / 파일 메시지 렌더링
    // ===========================
    private boolean isMyDisplay(String display) {
        if (display == null) return false;
        int s = display.indexOf('(');
        int e = display.indexOf(')');
        if (s < 0 || e < 0 || e <= s + 1) return false;
        String idInside = display.substring(s + 1, e);
        return idInside.equals(Application.me.getId());
    }

    public void appendEmoticonMessage(String senderDisplay, byte[] imgBytes) {

        boolean isMe = isMyDisplay(senderDisplay);

        // -----------------------------
        // 1) 이미지 스케일링 (180x180)
        // -----------------------------
        ImageIcon icon = new ImageIcon(imgBytes);
        Image scaled = icon.getImage().getScaledInstance(180, 180, Image.SCALE_SMOOTH);
        ImageIcon scaledIcon = new ImageIcon(scaled);

        JLabel imgLabel = new JLabel(scaledIcon);
        imgLabel.setHorizontalAlignment(SwingConstants.CENTER);
        imgLabel.setVerticalAlignment(SwingConstants.CENTER);

        // -----------------------------
        // 2) 말풍선 크기 200x200 고정
        // -----------------------------
        JPanel bubble = new JPanel(new BorderLayout());
        bubble.add(imgLabel, BorderLayout.CENTER);
        bubble.setPreferredSize(new Dimension(200, 200));
        bubble.setMaximumSize(new Dimension(200, 200));
        bubble.setMinimumSize(new Dimension(200, 200));
        bubble.setOpaque(true);

        if (isMe) {
            bubble.setBackground(MY_BUBBLE_COLOR);   // 노란색
            bubble.setBorder(BorderFactory.createLineBorder(new Color(200, 180, 0), 1));
        } else {
            bubble.setBackground(Color.WHITE);
            bubble.setBorder(BorderFactory.createLineBorder(new Color(220,220,220), 1));
        }

        // ===================================================
        // 3) 카드(Card) 구조: 텍스트 메시지와 동일하게 구성
        // ===================================================
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setOpaque(false);
        card.setAlignmentX(Component.LEFT_ALIGNMENT);

        // (상대 메시지일 때만 닉네임 표시)
        if (!isMe) {
            JLabel nameLabel = new JLabel(senderDisplay);
            nameLabel.setFont(new Font("맑은 고딕", Font.PLAIN, 11));
            nameLabel.setForeground(Color.DARK_GRAY);

            JPanel nameLine = new JPanel();
            nameLine.setLayout(new BoxLayout(nameLine, BoxLayout.X_AXIS));
            nameLine.setOpaque(false);

            nameLine.add(Box.createHorizontalStrut(12));
            nameLine.add(nameLabel);
            nameLine.add(Box.createHorizontalGlue());
            nameLine.setMaximumSize(new Dimension(Integer.MAX_VALUE, nameLine.getPreferredSize().height));

            card.add(nameLine);
            card.add(Box.createVerticalStrut(2));
        }

        // -----------------------------
        // 4) 말풍선 라인 (왼/오 정렬)
        // -----------------------------
        JPanel bubbleLine = new JPanel();
        bubbleLine.setLayout(new BoxLayout(bubbleLine, BoxLayout.X_AXIS));
        bubbleLine.setOpaque(false);

        if (isMe) {
            bubbleLine.add(Box.createHorizontalGlue());
            bubbleLine.add(bubble);
            bubbleLine.add(Box.createHorizontalStrut(10));
        } else {
            bubbleLine.add(Box.createHorizontalStrut(10));
            bubbleLine.add(bubble);
            bubbleLine.add(Box.createHorizontalGlue());
        }

        bubbleLine.setMaximumSize(new Dimension(Integer.MAX_VALUE, 200));

        card.add(bubbleLine);

        // -----------------------------
        // 5) messagePanel에 카드 추가
        // -----------------------------
        messagePanel.add(Box.createVerticalStrut(6));
        messagePanel.add(card);
        messagePanel.revalidate();
        messagePanel.repaint();

        scrollToBottom();
    }





    public void appendImageMessage(String senderDisplay, byte[] imgBytes) {

        boolean isMe = isMyDisplay(senderDisplay);

        // -----------------------------
        // 1) 이미지 스케일링 (200px 너비)
        // -----------------------------
        ImageIcon icon = new ImageIcon(imgBytes);
        Image scaled = icon.getImage().getScaledInstance(200, 200, Image.SCALE_SMOOTH);
        ImageIcon scaledIcon = new ImageIcon(scaled);

        JLabel imgLabel = new JLabel(scaledIcon);
        imgLabel.setHorizontalAlignment(SwingConstants.CENTER);
        imgLabel.setVerticalAlignment(SwingConstants.CENTER);

        // -----------------------------
        // 2) 말풍선 패널 (200 × auto)
        // -----------------------------
        JPanel bubble = new JPanel(new BorderLayout());
        bubble.add(imgLabel, BorderLayout.CENTER);
        bubble.setPreferredSize(new Dimension(200, 200));
        bubble.setMaximumSize(new Dimension(200, 200));
        bubble.setMinimumSize(new Dimension(200, 200));
        bubble.setOpaque(true);

        if (isMe) {
            bubble.setBackground(MY_BUBBLE_COLOR);
            bubble.setBorder(BorderFactory.createLineBorder(new Color(200, 180, 0), 1));
        } else {
            bubble.setBackground(Color.WHITE);
            bubble.setBorder(BorderFactory.createLineBorder(new Color(220,220,220), 1));
        }

        // ===================================================
        // 3) 카드(Card) 패널
        // ===================================================
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setOpaque(false);
        card.setAlignmentX(Component.LEFT_ALIGNMENT);

        // 상대 메시지일 때만 닉네임 표시
        if (!isMe) {
            JLabel nameLabel = new JLabel(senderDisplay);
            nameLabel.setFont(new Font("맑은 고딕", Font.PLAIN, 11));
            nameLabel.setForeground(Color.DARK_GRAY);

            JPanel nameLine = new JPanel();
            nameLine.setLayout(new BoxLayout(nameLine, BoxLayout.X_AXIS));
            nameLine.setOpaque(false);

            nameLine.add(Box.createHorizontalStrut(12));
            nameLine.add(nameLabel);
            nameLine.add(Box.createHorizontalGlue());
            nameLine.setMaximumSize(new Dimension(Integer.MAX_VALUE, nameLine.getPreferredSize().height));

            card.add(nameLine);
            card.add(Box.createVerticalStrut(2));
        }

        // -----------------------------
        // 4) 말풍선 정렬 (왼/오)
        // -----------------------------
        JPanel bubbleLine = new JPanel();
        bubbleLine.setLayout(new BoxLayout(bubbleLine, BoxLayout.X_AXIS));
        bubbleLine.setOpaque(false);

        if (isMe) {
            bubbleLine.add(Box.createHorizontalGlue());
            bubbleLine.add(bubble);
            bubbleLine.add(Box.createHorizontalStrut(10));
        } else {
            bubbleLine.add(Box.createHorizontalStrut(10));
            bubbleLine.add(bubble);
            bubbleLine.add(Box.createHorizontalGlue());
        }

        bubbleLine.setMaximumSize(new Dimension(Integer.MAX_VALUE, 200));

        card.add(bubbleLine);

        // -----------------------------
        // 5) messagePanel에 추가
        // -----------------------------
        messagePanel.add(Box.createVerticalStrut(6));
        messagePanel.add(card);
        messagePanel.revalidate();
        messagePanel.repaint();

        scrollToBottom();
    }
    
    
    public void appendFileMessage(String senderDisplay,
            String fileName,
            int sizeBytes,
            byte[] data) {

boolean isMe = isMyDisplay(senderDisplay);

// -----------------------------
// 1) 파일 크기 텍스트 계산
// -----------------------------
String sizeText;
if (sizeBytes < 1024) {
sizeText = sizeBytes + " B";
} else if (sizeBytes < 1024 * 1024) {
sizeText = (sizeBytes / 1024) + " KB";
} else {
sizeText = String.format("%.1f MB", sizeBytes / 1024.0 / 1024.0);
}

JLabel iconLabel = new JLabel("\uD83D\uDCC4"); // 📄
iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 22));

JLabel fileLabel = new JLabel("<html><b>" + fileName + "</b><br>(" + sizeText + ")</html>");
fileLabel.setFont(new Font("맑은 고딕", Font.PLAIN, 12));

// -----------------------------
// 2) 말풍선 (파일 bubble)
// -----------------------------
JPanel bubble = new JPanel(new BorderLayout(6, 6));
bubble.add(iconLabel, BorderLayout.WEST);
bubble.add(fileLabel, BorderLayout.CENTER);

bubble.setPreferredSize(new Dimension(200, 60));
bubble.setMaximumSize(new Dimension(200, 100));
bubble.setMinimumSize(new Dimension(200, 60));
bubble.setOpaque(true);

if (isMe) {
bubble.setBackground(MY_BUBBLE_COLOR);
bubble.setBorder(BorderFactory.createLineBorder(new Color(200, 180, 0), 1));
} else {
bubble.setBackground(Color.WHITE);
bubble.setBorder(BorderFactory.createLineBorder(new Color(220,220,220), 1));
}

// ⭐ 파일 다운로드 기능 추가
bubble.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
bubble.addMouseListener(new MouseAdapter() {
@Override
public void mouseClicked(MouseEvent e) {
JFileChooser chooser = new JFileChooser();
chooser.setSelectedFile(new File(fileName));

int result = chooser.showSaveDialog(messagePanel);
if (result == JFileChooser.APPROVE_OPTION) {
File selected = chooser.getSelectedFile();
try (FileOutputStream fos = new FileOutputStream(selected)) {
  fos.write(data);
  JOptionPane.showMessageDialog(messagePanel,
          "파일 저장 완료:\n" + selected.getAbsolutePath(),
          "저장 성공",
          JOptionPane.INFORMATION_MESSAGE);
} catch (Exception ex) {
  ex.printStackTrace();
  JOptionPane.showMessageDialog(messagePanel,
          "파일 저장 중 오류가 발생했습니다.",
          "오류",
          JOptionPane.ERROR_MESSAGE);
}
}
}
});

// ===================================================
// 3) 카드(Card)
// ===================================================
JPanel card = new JPanel();
card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
card.setOpaque(false);
card.setAlignmentX(Component.LEFT_ALIGNMENT);

if (!isMe) {
JLabel nameLabel = new JLabel(senderDisplay);
nameLabel.setFont(new Font("맑은 고딕", Font.PLAIN, 11));
nameLabel.setForeground(Color.DARK_GRAY);

JPanel nameLine = new JPanel();
nameLine.setLayout(new BoxLayout(nameLine, BoxLayout.X_AXIS));
nameLine.setOpaque(false);

nameLine.add(Box.createHorizontalStrut(12));
nameLine.add(nameLabel);
nameLine.add(Box.createHorizontalGlue());

nameLine.setMaximumSize(new Dimension(Integer.MAX_VALUE, nameLine.getPreferredSize().height));

card.add(nameLine);
card.add(Box.createVerticalStrut(2));
}

// -----------------------------
// 4) 왼/오 정렬
// -----------------------------
JPanel bubbleLine = new JPanel();
bubbleLine.setLayout(new BoxLayout(bubbleLine, BoxLayout.X_AXIS));
bubbleLine.setOpaque(false);

if (isMe) {
bubbleLine.add(Box.createHorizontalGlue());
bubbleLine.add(bubble);
bubbleLine.add(Box.createHorizontalStrut(10));
} else {
bubbleLine.add(Box.createHorizontalStrut(10));
bubbleLine.add(bubble);
bubbleLine.add(Box.createHorizontalGlue());
}

bubbleLine.setMaximumSize(new Dimension(Integer.MAX_VALUE, 100));
card.add(bubbleLine);

// -----------------------------
// 5) 메시지 추가
// -----------------------------
messagePanel.add(Box.createVerticalStrut(6));
messagePanel.add(card);
messagePanel.revalidate();
messagePanel.repaint();

scrollToBottom();
}
 

    
    

    // ===========================
    //   스크롤 맨 아래로
    // ===========================
    private void scrollToBottom() {
        SwingUtilities.invokeLater(() -> {
            JScrollBar bar = scrollPane.getVerticalScrollBar();
            bar.setValue(bar.getMaximum());
        });
    }
}

//package view.panel;

//
//import app.Application;
//import dto.request.MessageRequest;
//import dto.request.emoticon.GetEmoticonListRequest;
//import dto.type.MessageType;
//
//import javax.swing.*;
//import java.awt.*;
//import java.awt.event.*;
//import java.util.ArrayList;
//import java.util.List;
//
//public class ChatPanel extends JPanel implements ActionListener {
//
//    private final String chatRoomName;
//
//    private JPanel messagePanel;
//    private JScrollPane scrollPane;
//
//    private final JTextField msgTextF = new JTextField();
//    private final JButton   sendBtn   = new JButton("전송");
//    
//    // 👇 새로 추가 (이모티콘/파일 버튼)
//    private JButton emoticonBtn;   // :)
//    private JButton fileBtn;       // +
//
//    // 🔍 검색 상태 관리용
//    private final List<BubblePanel> searchResults = new ArrayList<>();
//    private int currentSearchIndex = -1;
//
//    // 색상 정의
//    private static final Color CHAT_BG            = new Color(186, 206, 224);
//    private static final Color MY_BUBBLE_COLOR    = new Color(254, 232, 0);
//    private static final Color OTHER_BUBBLE_COLOR = Color.WHITE;
//    private static final Color HIGHLIGHT_COLOR    = new Color(255, 255, 150);
//
//    // ===========================
//    //  생성자
//    // ===========================
//    public ChatPanel(JFrame frame, String chatRoomName) {
//        this.chatRoomName = chatRoomName;
//
//        setLayout(new BorderLayout());
//        setBackground(CHAT_BG);
//
//        // ===========================
//        //   메시지 영역 (스크롤)
//        // ===========================
//        messagePanel = new JPanel();
//        messagePanel.setLayout(new BoxLayout(messagePanel, BoxLayout.Y_AXIS));
//        messagePanel.setBackground(CHAT_BG);
//
//        scrollPane = new JScrollPane(messagePanel);
//        scrollPane.setBorder(null);
//        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
//        scrollPane.getVerticalScrollBar().setUnitIncrement(20);
//        scrollPane.getViewport().setBackground(CHAT_BG);
//
//        add(scrollPane, BorderLayout.CENTER);
//
//        // ===========================
//        //   메시지 입력 영역
//        // ===========================
//        JPanel inputPanel = new JPanel(new BorderLayout());
//        inputPanel.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
//        inputPanel.setBackground(new Color(254, 232, 0));   // 기존 노란색 유지
//
//        // 🔸 왼쪽 버튼들 (:) + +
//        JPanel leftButtons = new JPanel(new FlowLayout(FlowLayout.LEFT, 3, 0));
//        leftButtons.setOpaque(false);
//
//        emoticonBtn = new JButton(":)");
//        emoticonBtn.setFocusable(false);
//        emoticonBtn.setMargin(new Insets(2, 6, 2, 6));
//        emoticonBtn.setFont(new Font("맑은 고딕", Font.PLAIN, 12));
//
//        // 👉 여기서 이모티콘 목록 요청 보내기
//        emoticonBtn.addActionListener(e -> {
//            Application.sender.sendMessage(new GetEmoticonListRequest());
//        });
//
//        fileBtn = new JButton("+");
//        fileBtn.setFocusable(false);
//        fileBtn.setMargin(new Insets(2, 6, 2, 6));
//        fileBtn.setFont(new Font("맑은 고딕", Font.PLAIN, 12));
//        // ⚠ 파일/사진 전송 로직은 5-3 단계에서 구현 예정 (지금은 버튼만)
//
//        leftButtons.add(emoticonBtn);
//        leftButtons.add(fileBtn);
//
//        inputPanel.add(leftButtons, BorderLayout.WEST);
//
//        // 🔸 메시지 입력창
//        msgTextF.setFont(new Font("맑은 고딕", Font.PLAIN, 13));
//        inputPanel.add(msgTextF, BorderLayout.CENTER);
//
//        // 🔸 전송 버튼
//        sendBtn.setFont(new Font("맑은 고딕", Font.BOLD, 13));
//        sendBtn.addActionListener(this);
//        inputPanel.add(sendBtn, BorderLayout.EAST);
//
//        // 엔터로 전송
//        msgTextF.addActionListener(this);
//
//        add(inputPanel, BorderLayout.SOUTH);
//    }
//
//    
////    public ChatPanel(JFrame frame, String chatRoomName) {
////        this.chatRoomName = chatRoomName;
////
////        setLayout(new BorderLayout());
////        setBackground(CHAT_BG);
////
////        // ===========================
////        //   메시지 영역 (스크롤)
////        // ===========================
////        messagePanel = new JPanel();
////        messagePanel.setLayout(new BoxLayout(messagePanel, BoxLayout.Y_AXIS));
////        messagePanel.setBackground(CHAT_BG);
////
////        scrollPane = new JScrollPane(messagePanel);
////        scrollPane.setBorder(null);
////        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
////        scrollPane.getVerticalScrollBar().setUnitIncrement(20);
////        scrollPane.getViewport().setBackground(CHAT_BG);
////
////        add(scrollPane, BorderLayout.CENTER);
////
////        // ===========================
////        //   메시지 입력 영역
////        // ===========================
////        JPanel inputPanel = new JPanel(new BorderLayout());
////        inputPanel.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
////        inputPanel.setBackground(new Color(254, 232, 0));   // 기존 노란색 유지
////
////        msgTextF.setFont(new Font("맑은 고딕", Font.PLAIN, 13));
////        inputPanel.add(msgTextF, BorderLayout.CENTER);
////
////        sendBtn.setFont(new Font("맑은 고딕", Font.BOLD, 13));
////        sendBtn.addActionListener(this);
////        inputPanel.add(sendBtn, BorderLayout.EAST);
////
////        // 엔터로 전송
////        msgTextF.addActionListener(this);
////
////        add(inputPanel, BorderLayout.SOUTH);
////    }
//
//    // ===========================
//    //   말풍선 (Bubble)
//    // ===========================
//    class BubblePanel extends JPanel {
//
//        private final String msg;
//        private final boolean isMe;
//        private Color baseColor;
//
//        private static final int MAX_TEXT_WIDTH = 220;
//        private static final int PADDING_H      = 12;
//        private static final int PADDING_V      = 8;
//
//        private final JLabel label;
//
//        public BubblePanel(String msg, boolean isMe) {
//            this.msg = msg;
//            this.isMe = isMe;
//            this.baseColor = isMe ? MY_BUBBLE_COLOR : OTHER_BUBBLE_COLOR;
//
//            setOpaque(false);
//            setLayout(new BorderLayout());
//
//            Font font = new Font("배달의민족 주아", Font.PLAIN, 14);
//
//            // FontMetrics 기반 줄바꿈 HTML
//            String html = wrapTextToHtml(msg, font, MAX_TEXT_WIDTH);
//
//            label = new JLabel(html);
//            label.setFont(font);
//            label.setOpaque(false);
//
//            setBorder(BorderFactory.createEmptyBorder(PADDING_V, PADDING_H, PADDING_V, PADDING_H));
//            add(label, BorderLayout.CENTER);
//        }
//
//        /**
//         * 긴 문자열을 최대 폭 기준으로 줄바꿈한 HTML 로 변환
//         */
//        private String wrapTextToHtml(String text, Font font, int maxWidth) {
//            FontMetrics fm = getFontMetrics(font);
//
//            java.util.List<String> lines = new ArrayList<>();
//            StringBuilder line = new StringBuilder();
//
//            for (int i = 0; i < text.length(); i++) {
//                char ch = text.charAt(i);
//
//                // 사용자가 직접 줄바꿈한 경우
//                if (ch == '\n') {
//                    lines.add(line.toString());
//                    line.setLength(0);
//                    continue;
//                }
//
//                String candidate = line.toString() + ch;
//                int w = fm.stringWidth(candidate);
//
//                if (w > maxWidth && line.length() > 0) {
//                    lines.add(line.toString());
//                    line.setLength(0);
//                    line.append(ch);
//                } else {
//                    line.append(ch);
//                }
//            }
//
//            if (line.length() > 0 || lines.isEmpty()) {
//                lines.add(line.toString());
//            }
//
//            StringBuilder html = new StringBuilder("<html>");
//            for (int i = 0; i < lines.size(); i++) {
//                html.append(lines.get(i).replace(" ", "&nbsp;"));
//                if (i < lines.size() - 1) html.append("<br>");
//            }
//            html.append("</html>");
//
//            return html.toString();
//        }
//
//        @Override
//        public Dimension getPreferredSize() {
//            Dimension labelSize = label.getPreferredSize();
//
//            int w = labelSize.width + PADDING_H * 2;
//            int h = labelSize.height + PADDING_V * 2;
//
//            // 최대 220px + 패딩
//            if (w > MAX_TEXT_WIDTH + PADDING_H * 2)
//                w = MAX_TEXT_WIDTH + PADDING_H * 2;
//
//            return new Dimension(w, h);
//        }
//
//        // ▣ 가로로 더 이상 늘어나지 않도록: max / min = pref
//        @Override
//        public Dimension getMaximumSize() {
//            return getPreferredSize();
//        }
//
//        @Override
//        public Dimension getMinimumSize() {
//            return getPreferredSize();
//        }
//
//        @Override
//        protected void paintComponent(Graphics g) {
//            Graphics2D g2 = (Graphics2D) g.create();
//            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
//            int arc = 20;
//
//            int width  = getWidth();
//            int height = getHeight();
//
//            // 내 메시지: 그림자
//            if (isMe) {
//                g2.setColor(new Color(0, 0, 0, 40));
//                g2.fillRoundRect(3, 3, width - 3, height - 3, arc, arc);
//            }
//
//            g2.setColor(baseColor);
//            g2.fillRoundRect(0, 0, width - 3, height - 3, arc, arc);
//
//            g2.dispose();
//            super.paintComponent(g);
//        }
//
//        public String getMessageText() { return msg; }
//
//        public void setHighlight(boolean on) {
//            if (on) baseColor = HIGHLIGHT_COLOR;
//            else    baseColor = isMe ? MY_BUBBLE_COLOR : OTHER_BUBBLE_COLOR;
//            repaint();
//        }
//    }
//
//    // ===========================
//    //   한 개 메시지 카드 추가
//    // ===========================
//    /**
//     * 카드 구조:
//     *  - 상대방:
//     *      [닉네임(아이디)]
//     *      [말풍선       ]
//     *  - 나:
//     *      [           말풍선]
//     */
//    private void addMessageRow(String rawUserName, String msg, boolean isMe) {
//
//        JPanel card = new JPanel();
//        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
//        card.setOpaque(false);
//
//        // 카드는 폭을 강제로 messagePanel에 맞추지 않는다.
//        // 즉, card.setMaximumSize(...) 제거!
//        card.setAlignmentX(Component.LEFT_ALIGNMENT);
//
//        // ---------- 닉네임 ----------
//        if (!isMe && rawUserName != null && !rawUserName.isBlank()) {
//
//            JLabel nameLabel = new JLabel(rawUserName);
//            nameLabel.setFont(new Font("맑은 고딕", Font.PLAIN, 11));
//            nameLabel.setForeground(Color.DARK_GRAY);
//
//            JPanel nameLine = new JPanel();
//            nameLine.setLayout(new BoxLayout(nameLine, BoxLayout.X_AXIS));
//            nameLine.setOpaque(false);
//
//            nameLine.add(Box.createHorizontalStrut(12));
//            nameLine.add(nameLabel);
//            nameLine.add(Box.createHorizontalGlue());
//
//            // 닉네임 라인의 최대 크기 제한 — 가로는 무한, 세로는 컴포넌트 높이 유지
//            nameLine.setMaximumSize(new Dimension(Integer.MAX_VALUE, nameLine.getPreferredSize().height));
//
//            card.add(nameLine);
//            card.add(Box.createVerticalStrut(2));
//        }
//
//        // ---------- 말풍선 ----------
//        BubblePanel bubble = new BubblePanel(msg, isMe);
//
//        JPanel bubbleLine = new JPanel();
//        bubbleLine.setLayout(new BoxLayout(bubbleLine, BoxLayout.X_AXIS));
//        bubbleLine.setOpaque(false);
//
//        if (isMe) {
//            bubbleLine.add(Box.createHorizontalGlue());
//            bubbleLine.add(bubble);
//            bubbleLine.add(Box.createHorizontalStrut(10));
//        } else {
//            bubbleLine.add(Box.createHorizontalStrut(10));
//            bubbleLine.add(bubble);
//            bubbleLine.add(Box.createHorizontalGlue());
//        }
//
//        // bubbleLine 가로는 무한하지만, 세로는 bubbleLine 높이 유지
//        bubbleLine.setMaximumSize(new Dimension(Integer.MAX_VALUE, bubbleLine.getPreferredSize().height));
//
//        card.add(bubbleLine);
//
//        // ---------- messagePanel 에 추가 ----------
//        messagePanel.add(Box.createVerticalStrut(6));
//        messagePanel.add(card);
//
//        messagePanel.revalidate();
//        messagePanel.repaint();
//
//        SwingUtilities.invokeLater(() ->
//                scrollPane.getVerticalScrollBar().setValue(Integer.MAX_VALUE)
//        );
//    }
//
//
//
//
//
//    // 외부에서 직접 말풍선만 추가할 때 사용 가능
//    public void addMessageBubble(String msg, boolean isMe) {
//        addMessageRow(isMe ? null : "", msg, isMe);
//    }
//
//    // ===========================
//    //   서버 → 메시지 수신
//    // ===========================
//    public void addMessage(MessageType messageType, String userName, String message) {
//
//        if (messageType != MessageType.CHAT) {
//            addSystemMessage(message);
//            return;
//        }
//
//        boolean isMe = false;
//
//        if (userName != null && userName.contains("(") && userName.contains(")")) {
//            String idInside = userName.substring(
//                    userName.indexOf("(") + 1,
//                    userName.indexOf(")")
//            );
//
//            if (idInside.equals(Application.me.getId())) {
//                isMe = true;
//            }
//        }
//
//        if (isMe) {
//            // 내 메시지: 닉네임 없이 카드 한 줄
//            addMessageRow(null, message, true);
//        } else {
//            // 상대 메시지: 닉네임(아이디) + 말풍선
//            addMessageRow(userName, message, false);
//        }
//    }
//
//
//	 // ===========================
//	//  시스템 메시지 (입장/퇴장 등)
//	//===========================
////    private void addSystemMessage(String msg) {
////
////        JPanel card = new JPanel();
////        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
////        card.setOpaque(false);
////
////        // ❌ [삭제] card.setMaximumSize(...);
////
////        JLabel label = new JLabel(msg);
////        label.setFont(new Font("맑은 고딕", Font.ITALIC, 12));
////        label.setForeground(new Color(80, 80, 80));
////        label.setOpaque(false);
////
////        label.setBorder(BorderFactory.createEmptyBorder(2, 4, 2, 4));
////
////        JPanel line = new JPanel();
////        line.setLayout(new BoxLayout(line, BoxLayout.X_AXIS));
////        line.setOpaque(false);
////
////        line.add(Box.createHorizontalGlue());
////        line.add(label);
////        line.add(Box.createHorizontalGlue());
////
////        card.add(Box.createVerticalStrut(6));
////        card.add(line);
////        card.add(Box.createVerticalStrut(6));
////
////        messagePanel.add(card);
////        messagePanel.add(Box.createVerticalStrut(6));
////
////        messagePanel.revalidate();
////        messagePanel.repaint();
////
////        SwingUtilities.invokeLater(() ->
////                scrollPane.getVerticalScrollBar().setValue(Integer.MAX_VALUE)
////        );
////    }
//
//    
//    private void addSystemMessage(String msg) {
//
//        JPanel card = new JPanel();
//        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
//        card.setOpaque(false);
//
//        // 카드 폭 = messagePanel 폭
//        card.setAlignmentX(Component.LEFT_ALIGNMENT);
//
//        JLabel label = new JLabel(msg);
//        label.setFont(new Font("맑은 고딕", Font.ITALIC, 12));
//        label.setForeground(new Color(80, 80, 80));
//        label.setOpaque(false);
//
//        label.setBorder(BorderFactory.createEmptyBorder(2, 4, 2, 4));
//
//        JPanel line = new JPanel();
//        line.setLayout(new BoxLayout(line, BoxLayout.X_AXIS));
//        line.setOpaque(false);
//
//        line.add(Box.createHorizontalGlue());
//        line.add(label);
//        line.add(Box.createHorizontalGlue());
//
//        card.add(Box.createVerticalStrut(6));
//        card.add(line);
//        card.add(Box.createVerticalStrut(6));
//
//        messagePanel.add(card);
//        messagePanel.add(Box.createVerticalStrut(6));
//
//        messagePanel.revalidate();
//        messagePanel.repaint();
//
//        SwingUtilities.invokeLater(() ->
//                scrollPane.getVerticalScrollBar().setValue(Integer.MAX_VALUE)
//        );
//    }
//
//
//
//
//
//    // ===========================
//    //   검색 관련 (재귀 탐색)
//    // ===========================
//    private void clearSearchHighlight() {
//        clearSearchHighlight(messagePanel);
//        messagePanel.repaint();
//    }
//
//    private void clearSearchHighlight(Container container) {
//        for (Component c : container.getComponents()) {
//            if (c instanceof BubblePanel) {
//                ((BubblePanel) c).setHighlight(false);
//            } else if (c instanceof Container) {
//                clearSearchHighlight((Container) c);
//            }
//        }
//    }
//
//    public void performSearch(String keyword) {
//        clearSearchHighlight();
//        searchResults.clear();
//        currentSearchIndex = -1;
//
//        if (keyword == null || keyword.isBlank()) {
//            return;
//        }
//
//        String lower = keyword.toLowerCase();
//        collectSearchResults(messagePanel, lower);
//
//        if (!searchResults.isEmpty()) {
//            currentSearchIndex = 0;
//            highlightCurrentResultAndScroll();
//        }
//    }
//
//    private void collectSearchResults(Container container, String lowerKeyword) {
//        for (Component c : container.getComponents()) {
//            if (c instanceof BubblePanel) {
//                BubblePanel b = (BubblePanel) c;
//                String text = b.getMessageText();
//                if (text != null && text.toLowerCase().contains(lowerKeyword)) {
//                    searchResults.add(b);
//                }
//            } else if (c instanceof Container) {
//                collectSearchResults((Container) c, lowerKeyword);
//            }
//        }
//    }
//
//    private void highlightCurrentResultAndScroll() {
//        if (currentSearchIndex < 0 || currentSearchIndex >= searchResults.size()) return;
//
//        clearSearchHighlight();
//
//        BubblePanel target = searchResults.get(currentSearchIndex);
//        target.setHighlight(true);
//
//        SwingUtilities.invokeLater(() -> {
//            Rectangle rect = target.getBounds();
//            Rectangle visible = SwingUtilities.convertRectangle(
//                    target.getParent(), rect, messagePanel
//            );
//            messagePanel.scrollRectToVisible(visible);
//        });
//    }
//
//    public void gotoNextSearchResult() {
//        if (searchResults.isEmpty()) return;
//        currentSearchIndex = (currentSearchIndex + 1) % searchResults.size();
//        highlightCurrentResultAndScroll();
//    }
//
//    public void gotoPrevSearchResult() {
//        if (searchResults.isEmpty()) return;
//        currentSearchIndex = (currentSearchIndex - 1 + searchResults.size()) % searchResults.size();
//        highlightCurrentResultAndScroll();
//    }
//
//    public int getSearchResultCount() {
//        return searchResults.size();
//    }
//
//    /** 0-based index, 결과 없으면 -1 */
//    public int getCurrentSearchIndex() {
//        return currentSearchIndex;
//    }
//
//    // ===========================
//    //   메시지 전송
//    // ===========================
//    @Override
//    public void actionPerformed(ActionEvent e) {
//
//        String message = msgTextF.getText().trim();
//
//        if (!message.isEmpty()) {
//
//            String displayName = Application.me.getNickname() + "(" + Application.me.getId() + ")";
//
//            Application.sender.sendMessage(
//                    new MessageRequest(MessageType.CHAT, chatRoomName, displayName, message)
//            );
//
//            // 내 메시지 카드 추가
//            addMessageRow(null, message, true);
//        }
//
//        msgTextF.setText("");
//    }
//    
// // ChatPanel 내부에 추가
//
//    public void appendEmoticonMessage(String senderDisplay, byte[] imgBytes) {
//
//        ImageIcon icon = new ImageIcon(imgBytes);
//        Image scaled = icon.getImage().getScaledInstance(200, 200, Image.SCALE_SMOOTH);
//        ImageIcon scaledIcon = new ImageIcon(scaled);
//
//        JPanel card = new JPanel();
//        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
//        card.setOpaque(false);
//        card.setAlignmentX(Component.LEFT_ALIGNMENT);
//
//        // 닉네임
//        JLabel nameLabel = new JLabel(senderDisplay);
//        nameLabel.setFont(new Font("맑은 고딕", Font.PLAIN, 11));
//        nameLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
//
//        // 이미지 말풍선
//        JLabel imgLabel = new JLabel(scaledIcon);
//        imgLabel.setBorder(BorderFactory.createEmptyBorder(2, 4, 2, 4));
//        imgLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
//
//        JPanel bubble = new JPanel();
//        bubble.setLayout(new BorderLayout());
//        bubble.setBackground(Color.WHITE);
//        bubble.setBorder(BorderFactory.createLineBorder(new Color(220,220,220)));
//        bubble.add(imgLabel, BorderLayout.CENTER);
//        bubble.setAlignmentX(Component.LEFT_ALIGNMENT);
//
//        card.add(nameLabel);
//        card.add(Box.createVerticalStrut(3));
//        card.add(bubble);
//
//        messagePanel.add(card);
//        messagePanel.add(Box.createVerticalStrut(8));
//
//        messagePanel.revalidate();
//        messagePanel.repaint();
//
//        scrollToBottom();
//    }
//
//
//
//
//    
//	 // ChatPanel 필드에 이미 있다고 가정
//	 // private JButton fileBtn;
//	 // private String roomName;
//	
//	 private void setupFileButton() {
//	     fileBtn.addActionListener(e -> openFileChooserAndSend());
//	 }
//	
//	 private void openFileChooserAndSend() {
//	     JFileChooser chooser = new JFileChooser();
//	     int result = chooser.showOpenDialog(this);
//	     if (result != JFileChooser.APPROVE_OPTION) return;
//	
//	     java.io.File file = chooser.getSelectedFile();
//	     if (file == null || !file.isFile()) return;
//	
//	     String fileName = file.getName();
//	     java.nio.file.Path path = file.toPath();
//	
//	     byte[] data;
//	     try {
//	         data = java.nio.file.Files.readAllBytes(path);
//	     } catch (Exception ex) {
//	         ex.printStackTrace();
//	         JOptionPane.showMessageDialog(this,
//	                 "파일을 읽는 중 오류가 발생했습니다.",
//	                 "오류",
//	                 JOptionPane.ERROR_MESSAGE);
//	         return;
//	     }
//	
//	     String mimeType = null;
//	     try {
//	         mimeType = java.nio.file.Files.probeContentType(path);
//	     } catch (Exception ignore) {}
//	
//	     if (mimeType == null || mimeType.isBlank()) {
//	         // 확장자로 대충 추정
//	         mimeType = guessMimeTypeByExtension(fileName);
//	     }
//	
//	     boolean isImage = isImageFile(fileName, mimeType);
//	
//	     String myId = Application.me.getId();
//	     String base64 = java.util.Base64.getEncoder().encodeToString(data);
//	
//	     if (isImage) {
//	         // 사진 전송
//	         Application.sender.sendMessage(
//	                 new dto.request.file.ImageSendRequest(
//	                         chatRoomName, myId, fileName, mimeType, base64
//	                 )
//	         );
//	     } else {
//	         // 일반 파일 전송
//	         Application.sender.sendMessage(
//	                 new dto.request.file.FileSendRequest(
//	                		 chatRoomName, myId, fileName, mimeType, base64
//	                 )
//	         );
//	     }
//	 }
//	
//	 /** jpg, jpeg, png 이면 이미지로 취급 */
//	 private boolean isImageFile(String fileName, String mimeType) {
//	     String lower = fileName.toLowerCase();
//	
//	     if (lower.endsWith(".jpg") || lower.endsWith(".jpeg") || lower.endsWith(".png")) {
//	         return true;
//	     }
//	
//	     if (mimeType != null) {
//	         String m = mimeType.toLowerCase();
//	         return m.startsWith("image/");
//	     }
//	
//	     return false;
//	 }
//	
//	 private String guessMimeTypeByExtension(String fileName) {
//	     String lower = fileName.toLowerCase();
//	     if (lower.endsWith(".jpg") || lower.endsWith(".jpeg")) return "image/jpeg";
//	     if (lower.endsWith(".png")) return "image/png";
//	     if (lower.endsWith(".gif")) return "image/gif";
//	     if (lower.endsWith(".txt")) return "text/plain";
//	     if (lower.endsWith(".pdf")) return "application/pdf";
//	     // etc... 나머지는 일단 바이너리
//	     return "application/octet-stream";
//	 }
//	 
//	// ChatPanel 내부
//
//	 public void appendImageMessage(String senderDisplay, byte[] imgBytes) {
//
//	     ImageIcon icon = new ImageIcon(imgBytes);
//	     int w = icon.getIconWidth();
//	     int h = icon.getIconHeight();
//
//	     int targetW = 200;
//	     int targetH = h;
//	     if (w > 0) {
//	         targetH = (int) ((double) h * targetW / w);
//	     }
//
//	     Image scaled = icon.getImage().getScaledInstance(
//	             targetW, targetH, Image.SCALE_SMOOTH);
//	     ImageIcon scaledIcon = new ImageIcon(scaled);
//
//	     JPanel row = new JPanel(new BorderLayout());
//	     row.setOpaque(false);
//
//	     JLabel nameLabel = new JLabel(senderDisplay);
//	     nameLabel.setFont(new Font("맑은 고딕", Font.PLAIN, 11));
//
//	     JLabel imgLabel = new JLabel(scaledIcon);
//	     imgLabel.setBorder(BorderFactory.createEmptyBorder(2, 4, 2, 4));
//
//	     JPanel bubble = new JPanel(new BorderLayout());
//	     bubble.setBackground(Color.WHITE);
//	     bubble.setBorder(BorderFactory.createLineBorder(new Color(220,220,220)));
//	     bubble.add(imgLabel, BorderLayout.CENTER);
//
//	     JPanel wrapper = new JPanel();
//	     wrapper.setLayout(new BoxLayout(wrapper, BoxLayout.Y_AXIS));
//	     wrapper.setOpaque(false);
//	     wrapper.add(nameLabel);
//	     wrapper.add(Box.createVerticalStrut(3));
//	     wrapper.add(bubble);
//
//	     row.add(wrapper, BorderLayout.WEST);
//
//	     messagePanel.add(row);
//	     messagePanel.add(Box.createVerticalStrut(5));
//	     messagePanel.revalidate();
//	     messagePanel.repaint();
//
//	     scrollToBottom();
//	 }
//	 
//	 private void scrollToBottom() {
//		    JScrollPane sp = (JScrollPane) SwingUtilities.getAncestorOfClass(
//		            JScrollPane.class, messagePanel);
//		    if (sp != null) {
//		        SwingUtilities.invokeLater(() -> {
//		            sp.getVerticalScrollBar().setValue(
//		                    sp.getVerticalScrollBar().getMaximum());
//		        });
//		    }
//		}
//	 
//	// ChatPanel 내부
//
//	 public void appendFileMessage(String senderDisplay,
//	                               String fileName,
//	                               int sizeBytes,
//	                               byte[] data) {
//
//	     JPanel row = new JPanel(new BorderLayout());
//	     row.setOpaque(false);
//
//	     JLabel nameLabel = new JLabel(senderDisplay);
//	     nameLabel.setFont(new Font("맑은 고딕", Font.PLAIN, 11));
//
//	     // 파일 아이콘
//	     JLabel iconLabel = new JLabel("\uD83D\uDCC4"); // 📄 이모지
//	     iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 22));
//
//	     String sizeText;
//	     if (sizeBytes < 1024) {
//	         sizeText = sizeBytes + " B";
//	     } else if (sizeBytes < 1024 * 1024) {
//	         sizeText = (sizeBytes / 1024) + " KB";
//	     } else {
//	         sizeText = String.format("%.1f MB", sizeBytes / 1024.0 / 1024.0);
//	     }
//
//	     JLabel fileLabel = new JLabel("<html><b>" + fileName + "</b> (" + sizeText + ")</html>");
//	     fileLabel.setFont(new Font("맑은 고딕", Font.PLAIN, 12));
//
//	     JPanel infoPanel = new JPanel(new BorderLayout());
//	     infoPanel.setOpaque(false);
//	     infoPanel.add(fileLabel, BorderLayout.CENTER);
//
//	     JPanel bubble = new JPanel(new BorderLayout(6, 0));
//	     bubble.setBackground(Color.WHITE);
//	     bubble.setBorder(BorderFactory.createLineBorder(new Color(220,220,220)));
//	     bubble.add(iconLabel, BorderLayout.WEST);
//	     bubble.add(infoPanel, BorderLayout.CENTER);
//
//	     // (원하면 여기서 "저장" 버튼 넣고 data를 로컬에 저장하는 기능도 구현 가능)
//
//	     JPanel wrapper = new JPanel();
//	     wrapper.setLayout(new BoxLayout(wrapper, BoxLayout.Y_AXIS));
//	     wrapper.setOpaque(false);
//	     wrapper.add(nameLabel);
//	     wrapper.add(Box.createVerticalStrut(3));
//	     wrapper.add(bubble);
//
//	     row.add(wrapper, BorderLayout.WEST);
//
//	     messagePanel.add(row);
//	     messagePanel.add(Box.createVerticalStrut(5));
//	     messagePanel.revalidate();
//	     messagePanel.repaint();
//
//	     scrollToBottom();
//	 }
//
//
//
//
//}
