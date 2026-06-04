//대기실 화면

package view.frame;

import app.Application;
import network.MessageSender;
import view.panel.ChatPanel;
import view.panel.ChatRoomListPanel;
import view.panel.ChatRoomUserListPanel;
//import view.panel.MenuPanel;

import javax.swing.*;
import java.awt.event.WindowEvent;
import java.awt.event.WindowListener;
import java.awt.Color;

public class LobbyFrame extends JFrame implements WindowListener {

    public static ChatPanel chatPanel;

    public static ChatRoomListPanel chatRoomListPanel;

//    public static MenuPanel menuPanel;

    public static ChatRoomUserListPanel chatRoomUserListPanel;

    

    public LobbyFrame() {
        super("Chat Chat");
        getContentPane().setBackground(new Color(254, 232, 0));

//        Application.loginFrame = new LoginFrame(this);
        
        getContentPane().setLayout(null);
        setSize(440, 800);
        
        Application.openChatFrames.put("OPEN_CHAT", this);

        chatPanel = new ChatPanel(this, "OPEN_CHAT");
        chatPanel.setLocation(12, 251);
        chatPanel.setBackground(new Color(254, 232, 0));
        chatPanel.setBounds(12, 251, 400, 500);
        getContentPane().add(chatPanel);
        
//        chatRoomUserListPanel = new ChatRoomUserListPanel(chatroomname);
//        chatRoomUserListPanel.setBounds(12, 10, 400, 200);
//        getContentPane().add(chatRoomUserListPanel);

//        chatRoomUserListPanel.setLocation(12, 10);
//        chatRoomListPanel = new ChatRoomListPanel(this);
        //menuPanel = new MenuPanel(this, Application.LOBBY_CHAT_NAME);
        //menuPanel.setCreateChatBtnVisible(true);

        this.addWindowListener(this);

        setVisible(false);
    }

    public ChatPanel getChatPanel() {
        return chatPanel;
    }

    public ChatRoomUserListPanel getChatRoomUserListPanel() {
        return chatRoomUserListPanel;
    }

    @Override
    public void windowOpened(WindowEvent e) {
        System.out.println("window opened");
    }

    @Override
    public void windowClosing(WindowEvent e) {

    }

    @Override
    public void windowClosed(WindowEvent e) {
        System.out.println("window closed");
    }

    @Override
    public void windowIconified(WindowEvent e) {
        System.out.println("window iconified");
    }

    @Override
    public void windowDeiconified(WindowEvent e) {
        System.out.println("window deiconified");
    }

    @Override
    public void windowActivated(WindowEvent e) {
        System.out.println("window activated");
    }

    @Override
    public void windowDeactivated(WindowEvent e) {
        System.out.println("window deactivated");
    }
}
