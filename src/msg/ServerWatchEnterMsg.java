package msg;

import entity.RoomPojo;
import entity.User;
import net.MyClient;
/**
 * 服务器通知进入观战模式的消息类
 * @author john
 *
 */
public class ServerWatchEnterMsg extends BaseMsg{
	private int roomid;
	private User user;
	private RoomPojo roomPojo;
	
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

	public RoomPojo getRoomPojo() {
		return roomPojo;
	}

	public void setRoomPojo(RoomPojo roomPojo) {
		this.roomPojo = roomPojo;
	}

	public ServerWatchEnterMsg(int roomid, User user, RoomPojo roomPojo) {
		super();
		this.roomid = roomid;
		this.user = user;
		this.roomPojo = roomPojo;
	}

	public void doBiz() {
		MyClient.getMyClient().getRoomlist().toWatchRoom(roomid, user, roomPojo);
	}
}
