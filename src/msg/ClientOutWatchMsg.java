package msg;

import entity.RoomPojo;
import entity.User;
import net.MyServer;
/**
 * 客户端退出观战的消息类
 * @author john
 *
 */
public class ClientOutWatchMsg extends BaseMsg{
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
		this.user = user;
	}

	public ClientOutWatchMsg(int roomid, User user) {
		super();
		this.roomid = roomid;
		this.user = user;
	}

	public void doBiz() {
		RoomPojo room = MyServer.getMyServer().getRooms().get(roomid);
		User dbUser = MyServer.getMyServer().findUser(user.getName());
		
		if (dbUser == null) {
			return;
		}
		
		room.removeWatcher(dbUser);
		
		System.out.println("用户 " + dbUser.getName() + " 退出房间 " + roomid + " 观战");
		
		ServerRoomListMsg msg = new ServerRoomListMsg(MyServer.getMyServer().getRooms());
		MyServer.getMyServer().sendMsgToAll(msg);
		
		ServerWatchListMsg watchListMsg = new ServerWatchListMsg(roomid, room.getWatchers());
		
		User leftPlayer = room.getLeftPlayer();
		User rightPlayer = room.getRightPlayer();
		
		if (leftPlayer != null) {
			MyServer.getMyServer().sendMsgToClient(watchListMsg, leftPlayer);
		}
		if (rightPlayer != null) {
			MyServer.getMyServer().sendMsgToClient(watchListMsg, rightPlayer);
		}
		for (User watcher : room.getWatchers()) {
			MyServer.getMyServer().sendMsgToClient(watchListMsg, watcher);
		}
		
		String leaveMsg = dbUser.getName() + " 退出观战";
		ServerRoomChatMsg chatMsg = new ServerRoomChatMsg(roomid, "系统", leaveMsg);
		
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
