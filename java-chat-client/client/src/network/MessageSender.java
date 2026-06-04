package network;

import dto.request.*;
import dto.request.admin.AdminAddUserRequest;
import dto.request.admin.AdminDeleteAllTrashRequest;
import dto.request.admin.AdminDeleteUserPermanentRequest;
import dto.request.admin.AdminGetTrashUsersRequest;
import dto.request.admin.AdminMoveUserToTrashRequest;
import dto.request.admin.AdminRestoreUserRequest;
import dto.request.admin.AdminUpdateUserRequest;
import dto.request.admin.BlockUserRequest;
import dto.request.admin.DeleteChatLogRequest;
import dto.request.admin.DeleteChatRoomRequest;
import dto.request.admin.ForceExitUserRequest;
import dto.request.admin.GetAllChatRoomsRequest;
import dto.request.admin.GetAllUsersRequest;
import dto.request.admin.GetChatLogsRequest;
import dto.request.admin.GetPrivateChatRoomsRequest;
import dto.request.admin.GetRoomUsersRequest;
import dto.request.admin.RefreshUserStatusRequest;
import dto.request.emoticon.EmoticonSendRequest;
import dto.request.emoticon.GetEmoticonListRequest;
import dto.request.file.FileSendRequest;
import dto.request.file.ImageSendRequest;
import dto.request.find.FindIdRequest;
import dto.request.find.SendEmailCodeRequest;
import dto.request.find.SendPwEmailCodeRequest;
import dto.request.find.UpdatePasswordRequest;
import dto.request.find.VerifyEmailCodeRequest;
import dto.request.friend.FriendAddRequest;
import dto.request.friend.FriendListRequest;
import dto.request.friend.FriendSearchRequest;
import dto.request.group.GroupChatCreateRequest;
import dto.request.privatechat.PrivateChatCreateRequest;
import dto.request.privatechat.PrivateChatRoomListRequest;
import dto.request.register.IdCheckRequest;
import dto.request.register.NicknameCheckRequest;
import dto.request.register.RegisterRequest;
import dto.request.whisper.WhisperChatCreateRequest;
import dto.type.DtoType;

import java.io.DataOutputStream;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

public class MessageSender {

    private final Socket socket;

    public MessageSender(Socket socket) {
        this.socket = socket;
    }

    public void sendMessage(DTO dto) {
        DtoType type = dto.getType();

        try {
            DataOutputStream dos = new DataOutputStream(socket.getOutputStream());

            String msg = null;

            switch (type) {
                case NICKNAMECHECK:
                	System.out.println("[클라이언트 메시지 전송] NICKNAMECHECK");
                    msg = ((NicknameCheckRequest) dto).toString();
                    break;
                case IDCHECK:
                	System.out.println("[클라이언트 메시지 전송] IDCHECK");
                    msg = ((IdCheckRequest) dto).toString();
                    break;
                case REGISTER:
                	System.out.println("[클라이언트 메시지 전송] REGISTER");
                    msg = ((RegisterRequest) dto).toString();
                    break;
                case LOGIN:
                	System.out.println("[클라이언트 메시지 전송] LOGIN");
                    msg = ((LoginRequest) dto).toString();
                    break;
                case CREATE_CHAT:
                	System.out.println("[클라이언트 메시지 전송] CREATE_CHAT");
                    msg = ((CreateChatRoomRequest) dto).toString();
                    break;
                case ENTER_CHAT:
                	System.out.println("[클라이언트 메시지 전송] ENTER_CHAT");
                    msg = ((EnterChatRequest) dto).toString();
                    break;
                case EXIT_CHAT:
                	System.out.println("[클라이언트 메시지 전송] EXIT_CHAT");
                    msg = ((ExitChatRequest) dto).toString();
                    break;
                case MESSAGE:
                	System.out.println("[클라이언트 메시지 전송] MESSAGE");
                    msg = ((MessageRequest) dto).toString();
                    break;
                case REFRESH:
                	System.out.println("[클라이언트 메시지 전송] REFRESH");
                    msg = ((RefreshRequest) dto).toString();
                    break;
                case REFRESH_USER_STATUS:
                	System.out.println("[클라이언트 메시지 전송] REFRESH_USER_STATUS");
                    msg = ((RefreshUserStatusRequest) dto).toString();
                    break;
                case BLOCK_USER:
                	System.out.println("[클라이언트 메시지 전송] BLOCK_USER");
                    msg = ((BlockUserRequest) dto).toString();
                    break;
                case GET_ALL_CHAT_ROOMS:
                	System.out.println("[클라이언트 메시지 전송] GET_ALL_CHAT_ROOMS");
                    msg = ((GetAllChatRoomsRequest) dto).toString();
                    break;
                case GET_ROOM_USERS:
                	System.out.println("[클라이언트 메시지 전송] GET_ROOM_USERS");
                    msg = ((GetRoomUsersRequest) dto).toString();
                    break;
                case FORCE_EXIT_USER:
                	System.out.println("[클라이언트 메시지 전송] FORCE_EXIT_USER");
                	msg = ((ForceExitUserRequest) dto).toString();
                    break;
                case GET_CHAT_LOGS:
                	System.out.println("[클라이언트 메시지 전송] GET_CHAT_LOGS");
                    msg = ((GetChatLogsRequest) dto).toString();
                    break;
                case DELETE_CHAT_LOG:
                	System.out.println("[클라이언트 메시지 전송] DELETE_CHAT_LOG");
                    msg = ((DeleteChatLogRequest) dto).toString();
                    break;
                case DELETE_CHAT_ROOM:
                	System.out.println("[클라이언트 메시지 전송] DELETE_CHAT_ROOM");
                    msg = ((DeleteChatRoomRequest) dto).toString();
                    break;
                case SEND_EMAIL_CODE:
                	System.out.println("[클라이언트 메시지 전송] SEND_EMAIL_CODE");
                    msg = ((SendEmailCodeRequest) dto).toString();
                    break;
                case VERIFY_EMAIL_CODE:
                	System.out.println("[클라이언트 메시지 전송] VERIFY_EMAIL_CODE");
                	msg = ((VerifyEmailCodeRequest) dto).toString();
                    break;
                case FIND_ID:
                	System.out.println("[클라이언트 메시지 전송] FIND_ID");
                	msg = ((FindIdRequest) dto).toString();
                    break;
                case SEND_PW_EMAIL_CODE:
                	System.out.println("[클라이언트 메시지 전송] SEND_PW_EMAIL_CODE");
                	msg = ((SendPwEmailCodeRequest) dto).toString();
                    break;
                case UPDATE_PASSWORD:
                	System.out.println("[클라이언트 메시지 전송] UPDATE_PASSWORD");
                	msg = ((UpdatePasswordRequest) dto).toString();
                	break;
                case FRIEND_SEARCH:
                	System.out.println("[클라이언트 메시지 전송] FRIEND_SEARCH");
                    msg = ((FriendSearchRequest) dto).toString();
                    break;
                case FRIEND_ADD:
                	System.out.println("[클라이언트 메시지 전송] FRIEND_ADD");
                    msg = ((FriendAddRequest) dto).toString();
                    break;
                case FRIEND_LIST_REQUEST:
                	System.out.println("[클라이언트 메시지 전송] FRIEND_LIST_REQUEST");
                    msg = ((FriendListRequest) dto).toString();
                    break;
                case PRIVATE_CHAT_CREATE:
                	System.out.println("[클라이언트 메시지 전송] PRIVATE_CHAT_CREATE");
                    msg = ((PrivateChatCreateRequest) dto).toString();
                    break;

                case PRIVATE_CHAT_ROOM_LIST_REQUEST:
                	System.out.println("[클라이언트 메시지 전송] PRIVATE_CHAT_ROOM_LIST_REQUEST");
                    msg = ((PrivateChatRoomListRequest) dto).toString();
                    break;
                case GET_PRIVATE_CHAT_ROOMS:
                	System.out.println("[클라이언트 메시지 전송] GET_PRIVATE_CHAT_ROOMS");
                    msg = ((GetPrivateChatRoomsRequest) dto).toString();
                    break;
                case GET_ALL_USERS:
                	System.out.println("[클라이언트 메시지 전송] GET_ALL_USERS");
                    msg = ((GetAllUsersRequest) dto).toString();
                    break;
                case ADMIN_ADD_USER:
                	System.out.println("[클라이언트 메시지 전송] ADMIN_ADD_USER");
                    msg = ((AdminAddUserRequest) dto).toString();
                    break;

                case ADMIN_UPDATE_USER:
                	System.out.println("[클라이언트 메시지 전송] ADMIN_UPDATE_USER");
                    msg = ((AdminUpdateUserRequest) dto).toString();
                    break;
                case ADMIN_GET_TRASH_USERS:
                	System.out.println("[클라이언트 메시지 전송] ADMIN_GET_TRASH_USERS");
                    msg = ((AdminGetTrashUsersRequest) dto).toString();
                    break;
                case ADMIN_MOVE_USER_TO_TRASH:
                	System.out.println("[클라이언트 메시지 전송] ADMIN_MOVE_USER_TO_TRASH");
                    msg = ((AdminMoveUserToTrashRequest) dto).toString();
                    break;
                case ADMIN_RESTORE_USER:
                	System.out.println("[클라이언트 메시지 전송] ADMIN_RESTORE_USER");
                    msg = ((AdminRestoreUserRequest) dto).toString();
                    break;
                case ADMIN_DELETE_USER_PERMANENT:
                	System.out.println("[클라이언트 메시지 전송] ADMIN_DELETE_USER_PERMANENT");
                    msg = ((AdminDeleteUserPermanentRequest) dto).toString();
                    break;
                case ADMIN_DELETE_ALL_TRASH:
                	System.out.println("[클라이언트 메시지 전송] ADMIN_DELETE_ALL_TRASH");
                    msg = ((AdminDeleteAllTrashRequest) dto).toString();
                    break;
                case GET_ROOM_USERS_USER:
                    System.out.println("[클라이언트 메시지 전송] GET_ROOM_USERS_USER");
                    msg = ((GetRoomUsersUserRequest) dto).toString();
                    break;
                case GROUP_CHAT_CREATE:
                    System.out.println("[클라이언트 메시지 전송] GROUP_CHAT_CREATE");
                    msg = ((GroupChatCreateRequest) dto).toString();
                    break;
                case WHISPER_CHAT_CREATE:
                    System.out.println("[클라이언트 메시지 전송] WHISPER_CHAT_CREATE");
                    msg = ((WhisperChatCreateRequest) dto).toString();
                    break;
                case EMOTICON_LIST_REQUEST:
                    System.out.println("[클라이언트 메시지 전송] EMOTICON_LIST_REQUEST");
                    msg = ((GetEmoticonListRequest) dto).toString();
                    break;
                case SEND_EMOTICON:
                    System.out.println("[클라이언트 메시지 전송] SEND_EMOTICON");
                    msg = ((EmoticonSendRequest) dto).toString();
                    break;
                case SEND_IMAGE:
                    System.out.println("[클라이언트 메시지 전송] SEND_IMAGE");
                    msg = ((ImageSendRequest) dto).toString();
                    break;
                case SEND_FILE:
                    System.out.println("[클라이언트 메시지 전송] SEND_FILE");
                    msg = ((FileSendRequest) dto).toString();
                    break;
                    


                   
                default:
                    System.err.println("알 수 없는 DTO 타입: " + type);
                    return;
            }

            //전송: 길이(4바이트) + UTF-8 인코딩된 본문
            if (msg != null) {
                byte[] data = msg.getBytes(StandardCharsets.UTF_8);
                dos.writeInt(data.length);  //먼저 길이 전송
                dos.write(data);            //본문 전송
                dos.flush();
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}