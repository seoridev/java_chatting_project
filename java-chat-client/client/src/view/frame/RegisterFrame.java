package view.frame;

import app.Application;
import dto.request.register.IdCheckRequest;
import dto.request.register.NicknameCheckRequest;
import dto.request.register.RegisterRequest;
import network.MessageSender;

import javax.swing.JFrame;
import java.awt.Color;
import java.awt.Image;

import javax.swing.JPanel;
import java.awt.BorderLayout;
import javax.swing.JTextField;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JSplitPane;
import javax.imageio.ImageIO;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JScrollPane;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

import java.awt.event.ActionListener;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.image.BufferedImage;
import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.text.SimpleDateFormat;
import java.util.Base64;
import java.awt.event.ActionEvent;
import javax.swing.JInternalFrame;
import javax.swing.JPasswordField;
import javax.swing.JProgressBar;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JFormattedTextField;
import javax.swing.JToggleButton;
import javax.swing.ListSelectionModel;
import javax.swing.JTextArea;
import javax.swing.border.TitledBorder;
import javax.swing.text.DateFormatter;

import org.json.JSONArray;
import org.json.JSONObject;

//import jdk.internal.org.jline.terminal.TerminalBuilder.SystemOutput;

import javax.swing.border.EmptyBorder;
import javax.swing.border.EtchedBorder;
import javax.swing.border.LineBorder;
import javax.swing.border.SoftBevelBorder;
import javax.swing.border.BevelBorder;
import javax.swing.border.CompoundBorder;
import java.awt.Font;

public class RegisterFrame extends JFrame {
	
	
	private JTextField idField;
	
	private JPasswordField passwordField;
	
	private JLabel passwordStrengthLabel;
	
	private JPasswordField passwordCheckField;
	
	private JProgressBar passwordStrengthBar;
	
	private JTextField nicknameField;
	
	private JTextField emailField;
	
	private JTextField nameField;
	
	private JTextField phonenumberTwoField;
	
	private JTextField postnumberField;
	
	private JTextField addressField;
	
	private JTextField addressDetailField;
	
	private JTextField phonenumberOneField;
	
	private JFormattedTextField birthdayFormattedField;
	
	private JComboBox<String> emailSelectBox;
	
	private JComboBox<String> genderSelectBox;
	
	private JComboBox<String> phonenumberSelectBox;
	
	
	private String profilePhoto;
	
	
	private boolean passwordMatch = false;
	
	private LoginFrame loginFrame;
	
	public RegisterFrame(LoginFrame loginFrame) {
		this.loginFrame = loginFrame;
		
		setTitle("회원가입");
        setSize(720, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        getContentPane().setLayout(null);
        
        
        
        //아이디 입력 영역
        JLabel idLabel = new JLabel("아이디: ");
        idLabel.setBounds(12, 10, 100, 30);
        getContentPane().add(idLabel);

        idField = new JTextField();
        idField.setBounds(110, 15, 109, 21);
        getContentPane().add(idField);
        idField.setColumns(10);
        
        //아이디 중복 확인 버튼
        JButton idCheckButton = new JButton("아이디 중복 확인");
        idCheckButton.setBounds(231, 14, 131, 23);
        getContentPane().add(idCheckButton);
        idCheckButton.addActionListener(new ActionListener() {

			@Override
			public void actionPerformed(ActionEvent e) {
				
				if("".equals(idField.getText())){
					JOptionPane.showMessageDialog(null,
		                    "아이디를 입력해 주세요", "Message", JOptionPane.ERROR_MESSAGE);
				}else {
					try{
						Application.sender.sendMessage(new IdCheckRequest(idField.getText()));
						}catch(NullPointerException t){
							System.out.println("아이디값 비어있음");
							t.printStackTrace();
					}
				}
				
			}
        	
        });
	
        
        
        //비밀번호 입력 영역

        JLabel passwordLabel = new JLabel("비밀번호: ");
        passwordLabel.setBounds(12, 50, 100, 30);
        getContentPane().add(passwordLabel);

        passwordField = new JPasswordField();
        passwordField.setBounds(110, 55, 109, 21);
        getContentPane().add(passwordField);
        
     // ===== 비밀번호 강도 게이지 바 =====
        passwordStrengthBar = new JProgressBar(0, 100);
        passwordStrengthBar.setBounds(231, 55, 131, 21);  // "일치하지 않음"과 동일 폭
        passwordStrengthBar.setValue(0);
        passwordStrengthBar.setStringPainted(true);        // 퍼센트 보이도록
        passwordStrengthBar.setForeground(Color.RED);      // 초기 색
        getContentPane().add(passwordStrengthBar);
        
     // ==== 비밀번호 강도 표시 레이블 ====
        passwordStrengthLabel = new JLabel("비밀번호 강도: 0%");
        passwordStrengthLabel.setBorder(new SoftBevelBorder(BevelBorder.LOWERED, null, null, null, null));
        passwordStrengthLabel.setBounds(231, 55, 131, 21); // "일치하지 않음"과 같은 폭
        getContentPane().add(passwordStrengthLabel);

        
        
        passwordField.addFocusListener(new FocusAdapter() { //비밀번호 유효성 검사
            @Override
            public void focusLost(FocusEvent e) {
                String password = new String(passwordField.getPassword());
                String regex = "^(?=.*[A-Z])(?=.*[!@#$%^&*()_+\\-=\\[\\]{};':\"\\\\|,.<>/?]).{8,}$";

                if (!password.matches(regex)) {
                    JOptionPane.showMessageDialog(null,
                            "비밀번호는 8자 이상, 대문자 1개 이상, 특수문자 1개 이상 포함해야 합니다.",
                            "Message", JOptionPane.ERROR_MESSAGE);
                    passwordField.setText("");
                }
            }
        });
        
        passwordField.addKeyListener(new java.awt.event.KeyAdapter() {
            @Override
            public void keyReleased(java.awt.event.KeyEvent e) {
                String pw = new String(passwordField.getPassword());
                int strength = calculatePasswordStrength(pw);

                // 게이지 채우기
                passwordStrengthBar.setValue(strength);

                // 색상 변경
                if (strength < 40) {
                    passwordStrengthBar.setForeground(Color.RED);      // 약함
                } else if (strength < 80) {
                    passwordStrengthBar.setForeground(Color.ORANGE);   // 보통
                } else {
                    passwordStrengthBar.setForeground(new Color(0,150,0));  // 강함 (초록)
                }
            }
        });

        
        JLabel passwordGuideLabel = new JLabel("비밀번호는 8자 이상, 대문자 1개 이상, 특수문자 1개 이상");
        passwordGuideLabel.setFont(new Font("굴림", Font.PLAIN, 7));
        passwordGuideLabel.setBounds(110, 75, 310, 15);
        getContentPane().add(passwordGuideLabel);
        
        
        
        JLabel passwordMatchLabel = new JLabel("일치하지 않음"); //비밀번호 일치 어부 표시
        passwordMatchLabel.setBorder(new SoftBevelBorder(BevelBorder.LOWERED, null, null, null, null));
        passwordMatchLabel.setBounds(231, 95, 131, 21);
        getContentPane().add(passwordMatchLabel);

        
        
        JLabel passwordCheckLabel = new JLabel("비밀번호 확인: "); //비밀번호 확인
        passwordCheckLabel.setBounds(12, 90, 120, 30);
        getContentPane().add(passwordCheckLabel);


        passwordCheckField = new JPasswordField();
        passwordCheckField.setBounds(110, 95, 109, 21);
        getContentPane().add(passwordCheckField);
        
        
        passwordCheckField.addFocusListener(new FocusAdapter() {//비밀번호 일치여부
            @Override
            public void focusLost(FocusEvent e) {
                if (new String(passwordField.getPassword()).equals(new String(passwordCheckField.getPassword()))) {
                	passwordMatchLabel.setText("비밀번호 일치");
                	passwordMatch = true;//비밀번호 일치
                } else {
                	passwordMatchLabel.setText("일치하지 않음");
                	passwordMatch = false;
                }
            }
        });

        
        
        
        
        //닉네임 입력 영역
        JLabel nicknameLabel = new JLabel("닉네임: ");
        nicknameLabel.setBounds(12, 130, 100, 30);
        getContentPane().add(nicknameLabel);

        nicknameField = new JTextField();
        nicknameField.setBounds(110, 135, 109, 21);
        getContentPane().add(nicknameField);

        JButton nicknameDuplicateButton = new JButton("닉네임 중복 확인");
        nicknameDuplicateButton.setBounds(231, 134, 140, 23);
        getContentPane().add(nicknameDuplicateButton);
        nicknameDuplicateButton.addActionListener(new ActionListener() {
        	@Override
			public void actionPerformed(ActionEvent e) {
				
				if("".equals(nicknameField.getText())){
					JOptionPane.showMessageDialog(null,
		                    "닉네임을 입력해 주세요", "Message", JOptionPane.ERROR_MESSAGE);
				}else {
					try{
						Application.sender.sendMessage(new NicknameCheckRequest(nicknameField.getText()));
						}catch(NullPointerException t){
							System.out.println("닉네임값 비어있음");
							t.printStackTrace();
					}
				}
				
			}
        	
        });
        

        /*JButton idCheckButton = new JButton("아이디 중복 확인");
        idCheckButton.setBounds(231, 14, 131, 23);
        getContentPane().add(idCheckButton);
        idCheckButton.addActionListener(new ActionListener() {

			@Override
			public void actionPerformed(ActionEvent e) {
				
				if("".equals(idField.getText())){
					JOptionPane.showMessageDialog(null,
		                    "아이디를 입력해 주세요", "Message", JOptionPane.ERROR_MESSAGE);
				}else {
					try{
						Application.sender.sendMessage(new IdCheckRequest(idField.getText()));
						}catch(NullPointerException t){
							System.out.println("아이디값 비어있음");
							t.printStackTrace();
					}
				}
				
			}
        	
        });*/
        
        
        //이메일 입력 영역
        JLabel emailLabel = new JLabel("이메일: ");
        emailLabel.setBounds(12, 170, 100, 30);
        getContentPane().add(emailLabel);

        emailField = new JTextField();
        emailField.setBounds(110, 175, 84, 21);
        getContentPane().add(emailField);

        JLabel emailAtLabel = new JLabel("@");
        emailAtLabel.setBounds(206, 178, 18, 15);
        getContentPane().add(emailAtLabel);

        this.emailSelectBox = new JComboBox<>(
        		new String[] {"naver.com", "gmail.com", "daum.net", "kakao.com"});
        emailSelectBox.setBounds(231, 174, 140, 23);
        getContentPane().add(emailSelectBox);

        
        
        
        //이름, 성별 입력 영역
        JLabel nameLabel = new JLabel("이름: ");
        nameLabel.setBounds(12, 210, 100, 30);
        getContentPane().add(nameLabel);

        nameField = new JTextField();
        nameField.setBounds(110, 215, 131, 21);
        getContentPane().add(nameField);

        JLabel genderLabel = new JLabel("성별 :");
        genderLabel.setBounds(253, 218, 57, 15);
        getContentPane().add(genderLabel);

        this.genderSelectBox = new JComboBox<>(
        		new String[] {"남자", "여자"});
        genderSelectBox.setBounds(296, 214, 75, 23);
        getContentPane().add(genderSelectBox);

        
        
        
        //생년월일 입력 영역 //포멧 추가
        JLabel birthdayLabel = new JLabel("생년월일: ");
        birthdayLabel.setBounds(12, 250, 100, 30);
        getContentPane().add(birthdayLabel);

      
        birthdayFormattedField = new JFormattedTextField();
        birthdayFormattedField.setBounds(110, 255, 261, 21);
        getContentPane().add(birthdayFormattedField);
        
        // 날짜 선택 버튼
        JButton dateButton = new JButton("선택");
        dateButton.setBounds(300, 255, 70, 21);
        getContentPane().add(dateButton);

        
        
        
        
        //전화번호 입력 영역
        JLabel phoneNumberLabel = new JLabel("전화번호: ");
        phoneNumberLabel.setBounds(12, 290, 100, 30);
        getContentPane().add(phoneNumberLabel);

        this.phonenumberSelectBox = new JComboBox<>(
        		new String[] {"010","011","031","02"});
        phonenumberSelectBox.setBounds(110, 294, 57, 23);
        getContentPane().add(phonenumberSelectBox);

        phonenumberOneField = new JTextField();
        phonenumberOneField.setBounds(179, 295, 91, 21);
        getContentPane().add(phonenumberOneField);

        phonenumberTwoField = new JTextField();
        phonenumberTwoField.setBounds(280, 295, 91, 21);
        getContentPane().add(phonenumberTwoField);

        
        
        //주소 입력 영역
        JLabel postNumberLabel = new JLabel("우편번호: ");
        postNumberLabel.setBounds(12, 330, 100, 30);
        getContentPane().add(postNumberLabel);

        postnumberField = new JTextField();
        postnumberField.setBounds(110, 335, 152, 21);
        getContentPane().add(postnumberField);

        JButton postnumberButton = new JButton("우편번호");
        postnumberButton.setBounds(280, 334, 91, 23);
        getContentPane().add(postnumberButton);
        
        
        postnumberButton.addActionListener(e -> {

            try {
                String confmKey = "devU01TX0FVVEgyMDI1MTAxNTIxMzY0NzExNjMzMTk=";

                // 1) 검색어 입력
                String keyword = JOptionPane.showInputDialog("도로명 주소 또는 지번을 입력하세요:");

                if (keyword == null || keyword.trim().isEmpty()) return;

                keyword = URLEncoder.encode(keyword, "UTF-8");

                // 2) API 요청
                String urlStr =
                        "https://business.juso.go.kr/addrlink/addrLinkApiJsonp.do"
                        + "?confmKey=" + confmKey
                        + "&currentPage=1"
                        + "&countPerPage=20"
                        + "&keyword=" + keyword
                        + "&resultType=json";

                URL url = new URL(urlStr);
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();

                BufferedReader br = new BufferedReader(
                        new InputStreamReader(conn.getInputStream(), "UTF-8")
                );
                StringBuilder sb = new StringBuilder();

                String line;
                while ((line = br.readLine()) != null) sb.append(line);
                br.close();

                String json = sb.toString();

                // JSONP 제거
                if (json.startsWith("(")) {
                    json = json.substring(1, json.length() - 1);
                }

                JSONObject root = new JSONObject(json);
                JSONArray jusoArray = root.getJSONObject("results").optJSONArray("juso");

                if (jusoArray == null || jusoArray.length() == 0) {
                    JOptionPane.showMessageDialog(null, "검색 결과가 없습니다.");
                    return;
                }

                // 3) 리스트 데이터 구성
                String[] listData = new String[jusoArray.length()];
                JSONObject[] addressObjects = new JSONObject[jusoArray.length()];

                for (int i = 0; i < jusoArray.length(); i++) {
                    JSONObject juso = jusoArray.getJSONObject(i);

                    String zip = juso.optString("zipNo");
                    String addr = juso.optString("roadAddr");

                    listData[i] = "[" + zip + "] " + addr;
                    addressObjects[i] = juso;
                }

                // 4) 선택 창 띄우기 (인터넷 창처럼)
                JList<String> list = new JList<>(listData);
                list.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

                JScrollPane scrollPane = new JScrollPane(list);

                int option = JOptionPane.showConfirmDialog(
                        null,
                        scrollPane,
                        "검색된 주소 목록",
                        JOptionPane.OK_CANCEL_OPTION,
                        JOptionPane.PLAIN_MESSAGE
                );

                // 5) 선택한 주소 반영
                if (option == JOptionPane.OK_OPTION) {
                    int index = list.getSelectedIndex();

                    if (index != -1) {
                        JSONObject sel = addressObjects[index];

                        postnumberField.setText(sel.optString("zipNo"));
                        addressField.setText(sel.optString("roadAddr"));
                    }
                }

            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(null, "주소 검색 중 오류 발생");
            }

        });

        

        JLabel addressLabel = new JLabel("주소: ");
        addressLabel.setBounds(12, 370, 100, 30);
        getContentPane().add(addressLabel);

        addressField = new JTextField();
        addressField.setBounds(110, 375, 261, 21);
        getContentPane().add(addressField);

        JLabel adrressDetailLabel = new JLabel("상세주소: ");
        adrressDetailLabel.setBounds(12, 410, 100, 30);
        getContentPane().add(adrressDetailLabel);

        addressDetailField = new JTextField();
        addressDetailField.setBounds(110, 415, 261, 21);
        getContentPane().add(addressDetailField);

        
        

        
        //프로필 사진 영역
        JLabel profilePhotoLabel = new JLabel("사진 없음");
        profilePhotoLabel.setBorder(new TitledBorder(null, "프로필 사진", TitledBorder.LEADING, TitledBorder.TOP, null, null));
        profilePhotoLabel.setHorizontalAlignment(SwingConstants.CENTER);
        profilePhotoLabel.setBounds(415, 50, 261, 243);
        getContentPane().add(profilePhotoLabel);
        
        
	        
	     // =============================
	     // 이미지 리사이즈 크기 입력 필드
	     // =============================
	     JTextField resizeWidthField = new JTextField();
	     resizeWidthField.setBounds(457, 294, 60, 23);
	     getContentPane().add(resizeWidthField);
	
	     JLabel xLabel = new JLabel("x");
	     xLabel.setBounds(538, 294, 20, 23);
	     getContentPane().add(xLabel);
	
	     JTextField resizeHeightField = new JTextField();
	     resizeHeightField.setBounds(570, 294, 60, 23);
	     getContentPane().add(resizeHeightField);
	
	        
        
        JButton inputProfilePhotoButton = new JButton("사진 넣기");
        inputProfilePhotoButton.setBounds(494, 334, 97, 23);
        inputProfilePhotoButton.addActionListener(e -> {
            JFileChooser chooser = new JFileChooser();
            chooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter(
                    "이미지 파일", "jpg", "jpeg", "png", "gif"));

            if (chooser.showOpenDialog(RegisterFrame.this) == JFileChooser.APPROVE_OPTION) {

                try {
                    File selectedFile = chooser.getSelectedFile();

                    // 원본 이미지 저장 (나중에 리사이징할 때 사용)
                    profilePhoto = selectedFile.getAbsolutePath();

                    // ==== 미리보기는 label 크기에 맞추기 ====
                    ImageIcon icon = new ImageIcon(selectedFile.getAbsolutePath());
                    Image preview = icon.getImage().getScaledInstance(
                            profilePhotoLabel.getWidth(),
                            profilePhotoLabel.getHeight(),
                            Image.SCALE_SMOOTH
                    );
                    profilePhotoLabel.setIcon(new ImageIcon(preview));

                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(null, "이미지 로드 오류!", "오류", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        getContentPane().add(inputProfilePhotoButton);
        
        
        
	     
	
	        
        
        //하단 버튼 영역
        
        //회원가입 버튼
        JButton registerButton = new JButton("회원가입");
        registerButton.setBounds(231, 508, 97, 23);
        registerButton.addActionListener(new ActionListener() {
        	//리사이즈
        	
        	
            @Override
            public void actionPerformed(ActionEvent e) {
            	//아이디
            	String id = idField.getText();

            	//비밀번호
            	String password = new String(passwordField.getPassword());

            	//닉네임
            	String nickname = nicknameField.getText();

            	//이메일
            	String emailId = emailField.getText();
            	String emailDomain = (String) emailSelectBox.getSelectedItem();
            	String fullEmail = emailId + "@" + emailDomain;

            	//이름
            	String name = nameField.getText();
            	
            	//성별
            	String gender = "";
            	if ("남자".equals(genderSelectBox.getSelectedItem())) {
            	    gender = "M";
            	} else if ("여자".equals(genderSelectBox.getSelectedItem())) {
            	    gender = "F";
            	}
            	
            	//생년월일
            	String birthday = birthdayFormattedField.getText();

            	//전화번호 (앞자리, 뒷자리)
            	String phonePrefix = (String) phonenumberSelectBox.getSelectedItem();
            	String phone1 = phonenumberOneField.getText();
            	String phone2 = phonenumberTwoField.getText();
            	
            	String fullPhonenumber = phonePrefix + phone1 + phone2;
            	
            	//주소
            	String address = addressField.getText();
            	String addressDetail = addressDetailField.getText();
            	
            	//우편번호
            	String postnumber = postnumberField.getText();
            	
            	//프로필사진
            	//profilePhotoPath
            	
            	
            	//테스트용 출력
            	/*System.out.println("아이디: " + id);
                System.out.println("비밀번호: " + password);
                System.out.println("닉네임: " + nickname);
                System.out.println("이메일: " + fullEmail);
                System.out.println("이름: " + name);
                System.out.println("성별: " + gender);
                System.out.println("생년월일: " + birthday);
                System.out.println("전화번호: " + fullPhonenumber);
                System.out.println("주소: " + address + " " + addressDetail);
                System.out.println("우편번호: " + postnumber);
                System.out.println("프로필사진주소: " + profilePhotoPath);*/
            	
            	//빈칸 없는지
            	Object[][] fields = {
            		    {id, "아이디를 입력해주세요."},
            		    {Application.idCheckRes.getIdCheck(),"아이디 중복 검사를 해주세요"},
            		    {password, "비밀번호를 입력해주세요."},
            		    {nickname, "닉네임을 입력해주세요."},
            		    {Application.nicknameCheckRes.getNicknameCheck(), "닉네임 중복 검사를 해주세요."},
            		    {emailId, "이메일을 입력해주세요."},
            		    {name, "이름을 입력해주세요."},
            		    {gender, "성별을 입력해주세요."},
            		    {birthday, "생년월일을 입력해주세요."},
            		    {phone1, "전화번호를 입력해주세요."},
            		    {phone2, "전화번호를 입력해주세요."},
            		    {address, "주소를 입력해주세요."},
            		    {addressDetail, "상세주소를 입력해주세요."},
            		    {postnumber, "우편번호를 입력해주세요."},
            		    {profilePhoto, "프로필 사진을 등록해주세요."},
            		    {Boolean.toString(passwordMatch) , "비밀번호가 일치하지 않습니다."}
            		    
            		};

            		boolean hasEmpty = false;

            		for (Object[] field : fields) {
            		    String value = (String) field[0];
            		    String message = (String) field[1];
            		    
            		    if (value == null || value == "false" || value.trim().isEmpty()) {
            		        JOptionPane.showMessageDialog(null, message, "Message", JOptionPane.ERROR_MESSAGE);
            		        hasEmpty = true;
            		        break; // 첫 번째 빈칸에서 멈춤
            		    }
            		}

            		 if (!hasEmpty) {
            	            try {
//            	                //회원가입 시점에만 이미지 리사이즈 및 저장
//            	                if (profilePhoto != null) {
//            	                    BufferedImage original = ImageIO.read(new File(profilePhoto));
//
//            	                    Image resized = original.getScaledInstance(200, 200, Image.SCALE_SMOOTH);
//            	                    BufferedImage resizedImage = new BufferedImage(200, 200, BufferedImage.TYPE_INT_RGB);
//            	                    resizedImage.getGraphics().drawImage(resized, 0, 0, null);
//
//            	                    // "내 문서/이미지파일" 폴더 경로 설정
//            	                    String userHome = System.getProperty("user.home");
//            	                    File documentsDir = new File(userHome, "Documents");
//            	                    File saveDir = new File(documentsDir, "이미지파일");
//            	                    if (!saveDir.exists()) {
//            	                        saveDir.mkdirs();
//            	                    }
//
//            	                    // 원본 파일 이름 추출
//            	                    File originalFile = new File(profilePhoto);
//            	                    String originalName = originalFile.getName();  // 예: cat.png
//
//            	                    // 확장자 제거 (있으면)
//            	                    String baseName = originalName;
//            	                    int dotIndex = originalName.lastIndexOf('.');
//            	                    if (dotIndex > 0) {
//            	                        baseName = originalName.substring(0, dotIndex);
//            	                    }
//
//            	                    //새 파일명 profile_resized_원본이름_시스템시간.jpg
//            	                    String fileName = "profile_resized_" + baseName + "_" + System.currentTimeMillis() + ".jpg";
//            	                    File resizedFile = new File(saveDir, fileName);
//
//            	                    //리사이즈된 이미지 저장
//            	                    ImageIO.write(resizedImage, "jpg", resizedFile);
//
//            	                    //새 경로 갱신
//            	                    profilePhoto = resizedFile.getAbsolutePath();
//            	                    System.out.println("회원가입 시 리사이즈 후 저장: " + profilePhoto);
//            	                }

            	                JOptionPane.showMessageDialog(null, "회원가입이 완료되었습니다!");
            	                
            	                dispose(); // 회원가입 창 닫기
            	                if (loginFrame != null) {
            	                    loginFrame.setVisible(true); // 기존 로그인 창 다시 보이기
            	                } else {
            	                    // 만약 loginFrame이 null이면 새로 열어주기
            	                    new LoginFrame(null).setVisible(true);
            	                }

            	             // ============================
            	             // 프로필 사진 리사이징 + Base64 변환
            	             // ============================
            	             try {
            	                 if (profilePhoto != null) {

            	                     BufferedImage original = ImageIO.read(new File(profilePhoto));

            	                     // 입력한 크기 읽기
            	                     String wText = resizeWidthField.getText().trim();
            	                     String hText = resizeHeightField.getText().trim();

            	                     int targetW, targetH;

            	                     // 둘 중 하나라도 빈칸이면 원본 크기 사용
            	                     if (wText.isEmpty() || hText.isEmpty()) {
            	                         targetW = original.getWidth();
            	                         targetH = original.getHeight();
            	                     } else {
            	                         targetW = Integer.parseInt(wText);
            	                         targetH = Integer.parseInt(hText);
            	                     }

            	                     // 리사이징 수행
            	                     Image resized = original.getScaledInstance(targetW, targetH, Image.SCALE_SMOOTH);
            	                     BufferedImage resizedBuffer = new BufferedImage(targetW, targetH, BufferedImage.TYPE_INT_RGB);
            	                     resizedBuffer.getGraphics().drawImage(resized, 0, 0, null);

            	                     // Base64 변환
            	                     ByteArrayOutputStream baos = new ByteArrayOutputStream();
            	                     ImageIO.write(resizedBuffer, "jpg", baos);
            	                     byte[] resizedBytes = baos.toByteArray();

            	                     // RegisterRequest에 들어갈 최종 Base64
            	                     profilePhoto = Base64.getEncoder().encodeToString(resizedBytes);
            	                 }
            	             } catch (Exception ex) {
            	                 ex.printStackTrace();
            	                 JOptionPane.showMessageDialog(null, "이미지 처리 중 오류 발생", "오류", JOptionPane.ERROR_MESSAGE);
            	             }

            	                
            	                Application.sender.sendMessage(new RegisterRequest(
            	                        id, password, nickname, fullEmail, name, gender,
            	                        birthday, fullPhonenumber, address, addressDetail,
            	                        postnumber, profilePhoto
            	                ));

            	            } catch (Exception ex) {
            	                ex.printStackTrace();
            	                JOptionPane.showMessageDialog(null,
            	                        "이미지 저장 중 오류 발생", "오류", JOptionPane.ERROR_MESSAGE);
            	            }
            	        }
            	    }
            	});
        getContentPane().add(registerButton);
        
        
        //뒤로가기 버튼
        JButton goToBackButton = new JButton("뒤로가기");
        goToBackButton.setBounds(340, 508, 97, 23);
        goToBackButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dispose(); // 회원가입 창 닫기
                if (loginFrame != null) {
                    loginFrame.setVisible(true); // 기존 로그인 창 다시 보이기
                } else {
                    // 만약 loginFrame이 null이면 새로 열어주기
                    new LoginFrame(null).setVisible(true);
                }
            }
        });
        getContentPane().add(goToBackButton);
        
        
        
	}
	private int calculatePasswordStrength(String pw) {
	    int strength = 0;
	    int length = pw.length();

	    // ===== 길이 점수: 8글자면 이미 만점 =====
	    int lengthScore = 0;
	    
	    if (length >= 8) {
	        lengthScore = 40; // 8글자 이상이면 길이 만점
	    } else {
	        // 8글자 미만일 때는 비례해서 점수 증가
	        lengthScore = (int)(((double) length / 8) * 40);
	    }

	    strength += lengthScore;

	    // ===== 대문자 포함 (30점) =====
	    if (pw.matches(".*[A-Z].*")) {
	        strength += 30;
	    }

	    // ===== 특수문자 포함 (30점) =====
	    if (pw.matches(".*[!@#$%^&*()_+\\-=\\[\\]{};':\"\\\\|,.<>/?].*")) {
	        strength += 30;
	    }

	    return Math.min(strength, 100);
	}


}
