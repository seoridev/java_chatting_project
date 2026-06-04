package dto.type;

public enum DtoType {
	IDCHECK,
	NICKNAMECHECK,
	
	REGISTER,
    LOGIN,
    LOGINCHECK,
    
    USER_INFO,

    CREATE_CHAT,
    ENTER_CHAT, EXIT_CHAT,
    MESSAGE,

    USER_LIST, CHAT_ROOM_LIST,
    
    REQUEST_MY_ROOMS,
    
    REFRESH,
    REFRESH_USER_STATUS,
    
    USER_STATUS_LIST,
    
    BLOCK_USER,
    BLOCK_USER_RESULT, 
    GET_ALL_CHAT_ROOMS,
    
    GET_ROOM_USERS,
    
    
    //강제퇴장
    FORCE_EXIT_USER,
    FORCE_EXIT_RESULT,
    
    //채팅 내역
    GET_CHAT_LOGS,
    
    //채팅 기록 삭제
    DELETE_CHAT_LOG,
    DELETE_CHAT_LOG_RESULT,
    
    //채팅방 삭제
    DELETE_CHAT_ROOM,          //채팅방 삭제 요청
    DELETE_CHAT_ROOM_RESULT,   //삭제 성공/실패 결과
    CHAT_ROOM_DELETED,			//모든 클라이언트에게 방삭제 알림
    
    //채팅내역 전송
    CHAT_HISTORY,
    
    //이메일
    SEND_EMAIL_CODE,
    SEND_EMAIL_CODE_RESULT,
    
    //이메일 확인
    VERIFY_EMAIL_CODE,
    
    //아이디 확인
    FIND_ID,
    
    
    //비밀번호 확인
    SEND_PW_EMAIL_CODE,
    SEND_PW_EMAIL_CODE_RESULT,
    
    UPDATE_PASSWORD,
    UPDATE_PASSWORD_RESULT,
    
    FRIEND_SEARCH,          // 친구 검색 요청 (id로 검색)
    FRIEND_SEARCH_RESULT,   // 검색 결과 응답
    FRIEND_ADD,             // 친구 추가 요청
    FRIEND_ADD_RESULT,      // 친구 추가 결과
    
    //친구 목록
    FRIEND_LIST_REQUEST,
    FRIEND_LIST_RESULT,
    
    PRIVATE_CHAT_CREATE,       // 클라→서버: 1:1 채팅 생성 요청
    PRIVATE_CHAT_CREATE_RESULT,// 서버→클라: 생성 결과(방 id/name)
    PRIVATE_CHAT_ROOM_LIST_REQUEST, // 클라→서버: 내 1:1 방 목록 요청
    PRIVATE_CHAT_ROOM_LIST_RESULT,   // 서버→클라: 내 1:1 방 목록 응답
    
    //어드민 일반 채팅방
    GET_PRIVATE_CHAT_ROOMS,
    GET_PRIVATE_CHAT_ROOMS_RESULT,
    

    //어드민 유저 목록
    GET_ALL_USERS,
    GET_ALL_USERS_RESULT,
    
    ADMIN_ADD_USER,
    ADMIN_UPDATE_USER,
    
    ADMIN_UPDATE_USER_RESULT,
    ADMIN_ADD_USER_RESULT,
    
    
    ADMIN_MOVE_USER_TO_TRASH,
    ADMIN_GET_TRASH_USERS,
    ADMIN_RESTORE_USER,
    ADMIN_DELETE_USER_PERMANENT,
    ADMIN_DELETE_ALL_TRASH,
    GET_TRASH_USERS_RESULT,
    ADMIN_TRASH_ACTION_RESULT,
    
    GET_ROOM_USERS_USER,
    
    GROUP_CHAT_CREATE,          // 단체 채팅 생성 요청
    GROUP_CHAT_CREATE_RESULT,   // 단체 채팅 생성 응답
    WHISPER_CHAT_CREATE,          // 귓속말 방 생성/조회 요청
    WHISPER_CHAT_CREATE_RESULT,
    
    EMOTICON_LIST_REQUEST,
    EMOTICON_LIST_RESULT,

    SEND_EMOTICON,
    SEND_IMAGE,
    SEND_FILE,

    // 필요시: 서버에서 브로드캐스트 형태로 사용하는 공통 응답 타입
    BINARY_MESSAGE_RESULT

    
}
