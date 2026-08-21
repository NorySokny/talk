"use strict";

// Not signed in — bounce back to the login page.
if (!isAuthenticated()) {
	window.location.replace("/index.html");
}

var chatShell = document.querySelector("#chatShell");
var chatEmpty = document.querySelector("#chatEmpty");
var chatConversation = document.querySelector("#chatConversation");
var contactList = document.querySelector("#contactList");
var contactItems = document.querySelectorAll(".contact-item");
var contactSearch = document.querySelector("#contactSearch");
var messageForm = document.querySelector("#messageForm");
var messageInput = document.querySelector("#message");
var messageArea = document.querySelector("#messageArea");
var connectingElement = document.querySelector("#connectingStatus");
var peerNameEl = document.querySelector("#peerName");
var peerAvatarEl = document.querySelector("#peerAvatar");
var meNameEl = document.querySelector("#meName");
var meAvatarEl = document.querySelector("#meAvatar");
var backBtn = document.querySelector("#backBtn");
var logoutBtn = document.querySelector("#logoutBtn");

var stompClient = null;
var username = null;
var receiver = null;

var colors = [
	"#2196F3",
	"#32c787",
	"#00BCD4",
	"#ff5652",
	"#ffc107",
	"#ff85af",
	"#FF9800",
	"#39bbb0",
];

function getAvatarColor(seed) {
	var hash = 0;
	for (var i = 0; i < seed.length; i++) {
		hash = 31 * hash + seed.charCodeAt(i);
	}
	var index = Math.abs(hash % colors.length);
	return colors[index];
}

function initials(name) {
	return name ? name.trim().charAt(0).toUpperCase() : "?";
}

function paintAvatar(el, name) {
	el.textContent = initials(name);
	el.style.backgroundColor = getAvatarColor(name || "?");
	el.style.backgroundImage = "none";
}

async function init() {
	const me = await auth.getProfile();
	if (!me) {
		window.location.replace("/index.html");
		return;
	}
	username = me.username;
	meNameEl.textContent = me.username;
	paintAvatar(meAvatarEl, me.username);
	connect();
}

contactItems.forEach((item) => {
	paintAvatar(item.querySelector(".avatar"), item.getAttribute("data-username"));
});

init();

function connect() {
	var socket = new SockJS("/ws");
	stompClient = Stomp.over(socket);
	stompClient.debug = null;
	var headers = {
		Authorization: `Bearer ${getToken()}`,
	};
	stompClient.connect(headers, onConnected, onError);
}

function onConnected() {
	stompClient.subscribe(`/user/queue/messages`, onMessageReceived);
}

function onError() {
	connectingElement.textContent =
		"Could not connect. Please refresh this page to try again.";
	connectingElement.classList.add("error");
}

function openConversation(item) {
	contactItems.forEach((i) => i.classList.remove("active"));
	item.classList.add("active");

	receiver = item.getAttribute("data-username");
	peerNameEl.textContent = item.querySelector(".contact-name").textContent;
	paintAvatar(peerAvatarEl, receiver);

	const badge = item.querySelector(".contact-badge");
	if (badge) {
		badge.remove();
	}

	messageArea.innerHTML = "";
	chatEmpty.classList.add("hidden");
	chatConversation.classList.remove("hidden");
	chatShell.classList.add("show-conversation");
	messageInput.focus();
}

contactItems.forEach((item) => {
	item.addEventListener("click", () => openConversation(item));
});

backBtn.addEventListener("click", () => {
	chatShell.classList.remove("show-conversation");
});

contactSearch.addEventListener("input", () => {
	const query = contactSearch.value.trim().toLowerCase();
	contactItems.forEach((item) => {
		const name = item.querySelector(".contact-name").textContent.toLowerCase();
		item.classList.toggle("hidden", query.length > 0 && !name.includes(query));
	});
});

function sendMessagePrivate(event) {
	event.preventDefault();
	var content = messageInput.value.trim();
	if (!content || !stompClient || !receiver) {
		return;
	}

	// sender is derived server-side from the authenticated STOMP principal,
	// not trusted from the client payload.
	var chatMessage = {
		receiver: receiver,
		content: content,
		type: "CHAT",
	};

	stompClient.send("/app/chat.privateMessage", {}, JSON.stringify(chatMessage));
	messageInput.value = "";
}

function formatTime(timestamp) {
	if (!timestamp) {
		return "";
	}
	const date = new Date(timestamp);
	return date.toLocaleTimeString([], { hour: "2-digit", minute: "2-digit" });
}

function onMessageReceived(payload) {
	var message = JSON.parse(payload.body);
	var otherParty = message.sender === username ? message.receiver : message.sender;

	if (otherParty !== receiver) {
		bumpUnread(otherParty);
		return;
	}

	appendMessage(message);
}

function appendMessage(message) {
	var messageElement = document.createElement("li");
	var isOutgoing = message.sender === username;
	messageElement.classList.add("msg", isOutgoing ? "msg--out" : "msg--in");

	var bubble = document.createElement("div");
	bubble.classList.add("msg-bubble");
	bubble.textContent = message.content;
	messageElement.appendChild(bubble);

	var time = document.createElement("span");
	time.classList.add("msg-time");
	time.textContent = formatTime(message.timestamp);
	messageElement.appendChild(time);

	messageArea.appendChild(messageElement);
	messageArea.scrollTop = messageArea.scrollHeight;
}

function bumpUnread(fromUsername) {
	var item = document.querySelector(
		`.contact-item[data-username="${CSS.escape(fromUsername)}"]`
	);
	if (!item) {
		return;
	}
	var badge = item.querySelector(".contact-badge");
	if (!badge) {
		badge = document.createElement("span");
		badge.classList.add("contact-badge");
		badge.textContent = "0";
		item.appendChild(badge);
	}
	badge.textContent = String(Number(badge.textContent || "0") + 1);
}

logoutBtn.addEventListener("click", async () => {
	if (stompClient) {
		try {
			stompClient.disconnect();
		} catch (error) {
			console.error("Error disconnecting websocket:", error);
		}
	}
	await auth.logout();
	window.location.replace("/index.html");
});

messageForm.addEventListener("submit", sendMessagePrivate, true);
