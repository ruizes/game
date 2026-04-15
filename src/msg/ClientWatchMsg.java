package msg;

import entity.RoomPojo;
import entity.User;
import net.MyServer;
/**
 * 客户端请求观战的消息类
 * @author john
 *
 */
public class ClientWatchMsg extends BaseMsg{
	private int roomid;
	private User user;
	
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
		this.user = MyServer.getMyServer().findUser(user.getName());
	}

	public ClientWatchMsg(int roomid, User user) {
		super();
		this.roomid = roomid;
		this.user = user;
	}

	public void doBiz() {
		RoomPojo room = MyServer.getMyServer().getRooms().get(roomid);
		
		if (room.getStatus() != RoomPojo.PLAYING && room.getStatus() != RoomPojo.WAIT) {
			return;
		}
		
		User dbUser = MyServer.getMyServer().findUser(user.getName());
		if (dbUser == null) {
			return;
		}
		
		User leftPlayer = room.getLeftPlayer();
		User rightPlayer = room.getRightPlayer();
		if ((leftPlayer != null && leftPlayer.equals(dbUser)) || 
		   (rightPlayer != null && rightPlayer.equals(dbUser))) {
			return;
		}
		
		room.addWatcher(dbUser);
		
		System.out.println("用户 " + dbUser.getName() + " 进入房间 " + roomid + " 观战");
		
		ServerWatchEnterMsg msg1 = new ServerWatchEnterMsg(roomid, dbUser, room);
		MyServer.getMyServer().sendMsgToClient(msg1, this.client);
		
		ServerRoomListMsg msg2 = new ServerRoomListMsg(MyServer.getMyServer().getRooms());
		MyServer.getMyServer().sendMsgToAll(msg2);
		
		ServerWatchListMsg watchListMsg = new ServerWatchListMsg(roomid, room.getWatchers());
		MyServer.getMyServer().sendMsgToClient(watchListMsg, this.client);
		
		if (leftPlayer != null) {
			MyServer.getMyServer().sendMsgToClient(watchListMsg, leftPlayer);
		}
		if (rightPlayer != null) {
			MyServer.getMyServer().sendMsgToClient(watchListMsg, rightPlayer);
		}
		
		String enterMsg = dbUser.getName() + " 进入房间观战";
		ServerRoomChatMsg chatMsg = new ServerRoomChatMsg(roomid, "系统", enterMsg);
		MyServer.getMyServer().sendMsgToClient(chatMsg, this.client);
		if (leftPlayer != null) {
			MyServer.getMyServer().sendMsgToClient(chatMsg, leftPlayer);
		}
		if (rightPlayer != null) {
			MyServer.getMyServer().sendMsgToClient(chatMsg, rightPlayer);
		}
		for (User watcher : room.getWatchers()) {
			if (!watcher.equals(dbUser)) {
				MyServer.getMyServer().sendMsgToClient(chatMsg, watcher);
			}
		}
	}
}
