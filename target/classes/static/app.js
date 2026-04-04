let ws = null;
let currentUser = null;
let currentRoom = null;
let playerNumber = null;
let myTurn = false;
const GRID_SIZE = 40;
const BOARD_SIZE = 15;

const loginScreen = document.getElementById('loginScreen');
const lobbyScreen = document.getElementById('lobbyScreen');
const gameScreen = document.getElementById('gameScreen');
const usernameInput = document.getElementById('usernameInput');
const loginBtn = document.getElementById('loginBtn');
const welcomeUser = document.getElementById('welcomeUser');
const winNum = document.getElementById('winNum');
const loseNum = document.getElementById('loseNum');
const roomsList = document.getElementById('roomsList');
const onlineUsers = document.getElementById('onlineUsers');
const chatMessages = document.getElementById('chatMessages');
const chatInput = document.getElementById('chatInput');
const sendChatBtn = document.getElementById('sendChatBtn');
const currentRoomSpan = document.getElementById('currentRoom');
const leaveRoomBtn = document.getElementById('leaveRoomBtn');
const player1Name = document.getElementById('player1Name');
const player2Name = document.getElementById('player2Name');
const player1Status = document.getElementById('player1Status');
const player2Status = document.getElementById('player2Status');
const chessBoard = document.getElementById('chessBoard');
const gameMessage = document.getElementById('gameMessage');

const ctx = chessBoard.getContext('2d');

function connect() {
    const protocol = window.location.protocol === 'https:' ? 'wss:' : 'ws:';
    const host = window.location.host;
    ws = new WebSocket(`${protocol}//${host}/ws/game`);

    ws.onopen = () => {
        console.log('WebSocket连接已建立');
    };

    ws.onmessage = (event) => {
        const message = JSON.parse(event.data);
        handleMessage(message);
    };

    ws.onclose = () => {
        console.log('WebSocket连接已关闭');
        setTimeout(connect, 3000);
    };

    ws.onerror = (error) => {
        console.error('WebSocket错误:', error);
    };
}

function sendMessage(type, data) {
    if (ws && ws.readyState === WebSocket.OPEN) {
        const message = { type, username: currentUser, ...data };
        ws.send(JSON.stringify(message));
    }
}

function handleMessage(message) {
    switch (message.type) {
        case 'LOGIN_SUCCESS':
            handleLoginSuccess(message.data);
            break;
        case 'ROOM_LIST':
            updateRoomList(message.data);
            break;
        case 'ONLINE_USERS':
            updateOnlineUsers(message.data);
            break;
        case 'ROOM_UPDATE':
            handleRoomUpdate(message.data);
            break;
        case 'GAME_START':
            handleGameStart(message.data);
            break;
        case 'MOVE':
            handleMove(message.data);
            break;
        case 'GAME_END':
            handleGameEnd(message);
            break;
        case 'CHAT':
            handleChat(message);
            break;
    }
}

function handleLoginSuccess(user) {
    currentUser = user.name;
    welcomeUser.textContent = `欢迎, ${user.name}`;
    winNum.textContent = user.winNum;
    loseNum.textContent = user.loseNum;
    showScreen('lobby');
}

function updateRoomList(rooms) {
    roomsList.innerHTML = '';
    rooms.forEach(room => {
        const roomItem = document.createElement('div');
        roomItem.className = `room-item ${room.status.toLowerCase()}`;
        roomItem.innerHTML = `
            <div class="room-id">房间 ${room.id + 1}</div>
            <div class="room-players">
                ${room.player1 || '空'} vs ${room.player2 || '空'}
            </div>
            <div class="room-status">${getStatusText(room.status)}</div>
        `;
        roomItem.onclick = () => joinRoom(room.id);
        roomsList.appendChild(roomItem);
    });
}

function getStatusText(status) {
    const map = { 'IDLE': '空闲', 'WAITING': '等待中', 'PLAYING': '游戏中' };
    return map[status] || status;
}

function updateOnlineUsers(users) {
    onlineUsers.innerHTML = '';
    users.forEach(user => {
        const userItem = document.createElement('div');
        userItem.className = 'online-user';
        userItem.innerHTML = `
            <div class="online-dot"></div>
            <span>${user}</span>
        `;
        onlineUsers.appendChild(userItem);
    });
}

function joinRoom(roomId) {
    sendMessage('JOIN_ROOM', { roomId });
}

function handleRoomUpdate(room) {
    if (currentRoom === room.id) {
        updateGameRoom(room);
    }
    updateRoomList([room]);
}

function updateGameRoom(room) {
    player1Name.textContent = room.player1 || '等待中...';
    player2Name.textContent = room.player2 || '等待中...';
    
    if (room.player1 === currentUser) {
        playerNumber = 1;
    } else if (room.player2 === currentUser) {
        playerNumber = 2;
    }

    if (room.gameStarted) {
        myTurn = (room.currentPlayer === playerNumber);
        updatePlayerStatus();
    }
}

function updatePlayerStatus() {
    if (playerNumber === 1) {
        player1Status.textContent = myTurn ? '轮到你' : '等待';
        player1Status.className = `status ${myTurn ? 'turn' : 'wait'}`;
        player2Status.textContent = myTurn ? '等待' : '轮到你';
        player2Status.className = `status ${myTurn ? 'wait' : 'turn'}`;
    } else {
        player1Status.textContent = myTurn ? '等待' : '轮到你';
        player1Status.className = `status ${myTurn ? 'wait' : 'turn'}`;
        player2Status.textContent = myTurn ? '轮到你' : '等待';
        player2Status.className = `status ${myTurn ? 'turn' : 'wait'}`;
    }
}

function handleGameStart(room) {
    currentRoom = room.id;
    currentRoomSpan.textContent = room.id + 1;
    showScreen('game');
    drawBoard();
    updateGameRoom(room);
    gameMessage.classList.remove('show');
}

function handleMove(data) {
    const { x, y, color, room } = data;
    drawPiece(x, y, color);
    
    if (room) {
        updateGameRoom(room);
    }
}

function handleGameEnd(message) {
    if (message.data === 'win') {
        if (message.username === currentUser) {
            gameMessage.textContent = '恭喜你获胜！';
        } else {
            gameMessage.textContent = '很遗憾，你输了！';
        }
    } else {
        gameMessage.textContent = message.data;
    }
    gameMessage.classList.add('show');
    
    setTimeout(() => {
        leaveRoom();
    }, 3000);
}

function handleChat(message) {
    const chatItem = document.createElement('div');
    chatItem.className = 'chat-message';
    chatItem.innerHTML = `
        <span class="sender">${message.username}:</span>
        <span class="content">${message.data}</span>
    `;
    chatMessages.appendChild(chatItem);
    chatMessages.scrollTop = chatMessages.scrollHeight;
}

function leaveRoom() {
    if (currentRoom !== null) {
        sendMessage('LEAVE_ROOM', { roomId: currentRoom });
        currentRoom = null;
        playerNumber = null;
        myTurn = false;
        showScreen('lobby');
        drawBoard();
    }
}

function showScreen(screen) {
    loginScreen.classList.remove('active');
    lobbyScreen.classList.remove('active');
    gameScreen.classList.remove('active');

    switch (screen) {
        case 'login':
            loginScreen.classList.add('active');
            break;
        case 'lobby':
            lobbyScreen.classList.add('active');
            break;
        case 'game':
            gameScreen.classList.add('active');
            break;
    }
}

function drawBoard() {
    ctx.clearRect(0, 0, chessBoard.width, chessBoard.height);
    ctx.strokeStyle = '#8b4513';
    ctx.lineWidth = 1;

    for (let i = 0; i < BOARD_SIZE; i++) {
        ctx.beginPath();
        ctx.moveTo(20 + i * GRID_SIZE, 20);
        ctx.lineTo(20 + i * GRID_SIZE, 580);
        ctx.stroke();

        ctx.beginPath();
        ctx.moveTo(20, 20 + i * GRID_SIZE);
        ctx.lineTo(580, 20 + i * GRID_SIZE);
        ctx.stroke();
    }

    const points = [[3, 3], [11, 3], [7, 7], [3, 11], [11, 11]];
    ctx.fillStyle = '#8b4513';
    points.forEach(([x, y]) => {
        ctx.beginPath();
        ctx.arc(20 + x * GRID_SIZE, 20 + y * GRID_SIZE, 4, 0, Math.PI * 2);
        ctx.fill();
    });
}

function drawPiece(x, y, color) {
    const centerX = 20 + x * GRID_SIZE;
    const centerY = 20 + y * GRID_SIZE;
    const radius = GRID_SIZE / 2 - 2;

    ctx.beginPath();
    ctx.arc(centerX, centerY, radius, 0, Math.PI * 2);
    
    const gradient = ctx.createRadialGradient(
        centerX - 5, centerY - 5, 2,
        centerX, centerY, radius
    );
    
    if (color === 'BLACK') {
        gradient.addColorStop(0, '#666');
        gradient.addColorStop(1, '#000');
    } else {
        gradient.addColorStop(0, '#fff');
        gradient.addColorStop(1, '#ddd');
    }
    
    ctx.fillStyle = gradient;
    ctx.fill();
    ctx.strokeStyle = color === 'BLACK' ? '#000' : '#ccc';
    ctx.lineWidth = 1;
    ctx.stroke();
}

chessBoard.addEventListener('click', (e) => {
    if (!myTurn || currentRoom === null) return;

    const rect = chessBoard.getBoundingClientRect();
    const x = Math.round((e.clientX - rect.left - 20) / GRID_SIZE);
    const y = Math.round((e.clientY - rect.top - 20) / GRID_SIZE);

    if (x >= 0 && x < BOARD_SIZE && y >= 0 && y < BOARD_SIZE) {
        sendMessage('MOVE', { roomId: currentRoom, x, y });
    }
});

loginBtn.addEventListener('click', () => {
    const username = usernameInput.value.trim();
    if (username) {
        sendMessage('LOGIN', { username });
    }
});

usernameInput.addEventListener('keypress', (e) => {
    if (e.key === 'Enter') {
        loginBtn.click();
    }
});

leaveRoomBtn.addEventListener('click', leaveRoom);

sendChatBtn.addEventListener('click', () => {
    const content = chatInput.value.trim();
    if (content) {
        sendMessage('CHAT', { content });
        chatInput.value = '';
    }
});

chatInput.addEventListener('keypress', (e) => {
    if (e.key === 'Enter') {
        sendChatBtn.click();
    }
});

connect();
drawBoard();
showScreen('login');
