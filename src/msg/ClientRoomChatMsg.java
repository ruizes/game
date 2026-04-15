package msg;

import entity.RoomPojo;
import entity.User;
import net.MyServer;
/**
 * 客户端发送房间聊天消息的消息类
 * @author john
 *
 */
public class ClientRoomChatMsg extends BaseMsg{
	private int roomid;
	private User user;
	private String content;
	
	public int getRoomid() {
		return roomid;
	}

	public void setRoomid(int roomid) {
		this.roomid = roomid;
	}

	public User getUser() {
		return user;
	}

	public void setUser(User user) {
		this.user = user;
	}

	public String getContent() {
		return content;
	}

	public void setContent(String content) {
		this.content = content;
	}

	public ClientRoomChatMsg(int roomid, User user, String content) {
		super();
		this.roomid = roomid;
		this.user = user;
		this.content = content;
	}

	public void doBiz() {
		RoomPojo room = MyServer.getMyServer().getRooms().get(roomid);
		User dbUser = MyServer.getMyServer().findUser(user.getName());
		
		if (dbUser == null) {
			return;
		}
		
		String senderName = dbUser.getName();
		ServerRoomChatMsg chatMsg = new ServerRoomChatMsg(roomid, senderName, content);
		
		User leftPlayer = room.getLeftPlayer();
		User rightPlayer = room.getRightPlayer();
		
		if (leftPlayer != null) {
			MyServer.getMyServer().sendMsgToClient(chatMsg, leftPlayer);
		}
		if (rightPlayer != null) {
			MyServer.getMyServer().sendMsgToClient(chatMsg, rightPlayer);
		}
		for (User watcher : room.getWatchers()) {
			MyServer.getMyServer().sendMsgToClient(chatMsg, watcher);
		}
	}
}
