package msg;

import net.MyClient;
/**
 * 服务器发送房间聊天消息的消息类
 * @author john
 *
 */
public class ServerRoomChatMsg extends BaseMsg{
	private int roomid;
	private String sender;
	private String content;
	
	public int getRoomid() {
		return roomid;
	}

	public void setRoomid(int roomid) {
		this.roomid = roomid;
	}

	public String getSender() {
		return sender;
	}

	public void setSender(String sender) {
		this.sender = sender;
	}

	public String getContent() {
		return content;
	}

	public void setContent(String content) {
		this.content = content;
	}

	public ServerRoomChatMsg(int roomid, String sender, String content) {
		super();
		this.roomid = roomid;
		this.sender = sender;
		this.content = content;
	}

	public void doBiz() {
		if (MyClient.getMyClient().getRoom() != null) {
			MyClient.getMyClient().getRoom().showRoomChatMsg(sender, content);
		}
	}
}
