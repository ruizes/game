package msg;

import java.util.List;

import entity.User;
import net.MyClient;
/**
 * 服务器通知观战者列表的消息类
 * @author john
 *
 */
public class ServerWatchListMsg extends BaseMsg{
	private int roomid;
	private List<User> watchers;
	
	public int getRoomid() {
		return roomid;
	}

	public void setRoomid(int roomid) {
		this.roomid = roomid;
	}

	public List<User> getWatchers() {
		return watchers;
	}

	public void setWatchers(List<User> watchers) {
		this.watchers = watchers;
	}

	public ServerWatchListMsg(int roomid, List<User> watchers) {
		super();
		this.roomid = roomid;
		this.watchers = watchers;
	}

	public void doBiz() {
		if (MyClient.getMyClient().getRoom() != null) {
			MyClient.getMyClient().getRoom().updateWatchers(watchers);
		}
	}
}
