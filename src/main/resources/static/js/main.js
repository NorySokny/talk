"use strict";

var usernamePage = document.querySelector("#username-page");
var chatPage = document.querySelector("#chat-page");
var chatPanel = document.querySelector(".chat-panel");
var privateChatPage = document.querySelector("#private-chat-page");
var usernameForm = document.querySelector("#usernameForm");
var messageForm = document.querySelector("#messageForm");
var messageInput = document.querySelector("#message");
var messageArea = document.querySelector("#messageArea");
var connectingElement = document.querySelector(".connecting");
let loginButton = document.querySelector("#loginButton");
let loginForm = document.querySelector("#loginForm");
let userList = document.querySelectorAll(".list-group-item");

var stompClient = null;
var username = null;

async function init() {
	const me = await auth.getProfile();
	if (me) {
		document.querySelector(".username").textContent = me.username;
		username = me.username;
	} else {
		chatPanel.classList.add("d-none");
	}
}

init();

if (isAuthenticated()) {
	privateChatPage.classList.remove("hidden");
	document.querySelector(".login-section").remove();
}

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

function connect() {
	var socket = new SockJS("/ws");
	stompClient = Stomp.over(socket);
	var headers = {
		Authorization: `Bearer ${getToken()}`,
	};

	privateChatPage.classList.remove("hidden");
	stompClient.connect(headers, onConnectedPrivate, onError);
	// } else {
	// 	chatPage.classList.remove("hidden");
	// 	stompClient.connect({}, onConnected, onError);
	// }
}

function onConnected() {
	stompClient.subscribe("/topic/public", onMessageReceived);
	stompClient.send(
		"/app/chat.addUser",
		{},
		JSON.stringify({ sender: username, type: "JOIN" })
	);
	connectingElement.classList.add("hidden");
}

function onConnectedPrivate() {
	stompClient.subscribe(`/user/queue/messages`, onMessageReceived);
	connectingElement.classList.add("hidden");
}

function onError(error) {
	connectingElement.textContent =
		"Could not connect to WebSocket server. Please refresh this page to try again!";
	connectingElement.style.color = "red";
}

function sendMessage(event) {
	var messageContent = messageInput.value.trim();
	if (messageContent && stompClient) {
		var chatMessage = {
			sender: username,
			content: messageInput.value,
			type: "CHAT",
		};
		stompClient.send(
			"/app/chat.sendMessage",
			{},
			JSON.stringify(chatMessage)
		);
		messageInput.value = "";
	}
	event.preventDefault();
}

function sendMessagePrivate(event) {
	var messageContent = messageInput.value.trim();
	if (messageContent && stompClient) {
		var chatMessage = {
			sender: username,
			receiver: receiver,
			content: messageInput.value,
			type: "CHAT",
		};

		stompClient.send(
			"/app/chat.privateMessage",
			{},
			JSON.stringify(chatMessage)
		);
		messageInput.value = "";
	}
	event.preventDefault();
}

function onMessageReceived(payload) {
	console.log("payload:", payload);
	var message = JSON.parse(payload.body);

	var messageElement = document.createElement("li");

	if (message.type === "JOIN") {
		messageElement.classList.add("event-message");
		message.content = message.sender + " joined!";
	} else if (message.type === "LEAVE") {
		messageElement.classList.add("event-message");
		message.content = message.sender + " left!";
	} else {
		messageElement.classList.add("chat-message");

		var avatarElement = document.createElement("i");
		var avatarText = document.createTextNode(message.sender[0]);
		avatarElement.appendChild(avatarText);
		avatarElement.style["background-color"] = getAvatarColor(
			message.sender
		);

		messageElement.appendChild(avatarElement);

		var usernameElement = document.createElement("span");
		var usernameText = document.createTextNode(message.sender);
		usernameElement.appendChild(usernameText);
		messageElement.appendChild(usernameElement);
	}

	var textElement = document.createElement("p");
	var messageText = document.createTextNode(message.content);
	textElement.appendChild(messageText);

	messageElement.appendChild(textElement);

	messageArea.appendChild(messageElement);
	messageArea.scrollTop = messageArea.scrollHeight;
}

function getAvatarColor(messageSender) {
	var hash = 0;
	for (var i = 0; i < messageSender.length; i++) {
		hash = 31 * hash + messageSender.charCodeAt(i);
	}
	var index = Math.abs(hash % colors.length);
	return colors[index];
}

async function login(event) {
	event.preventDefault();
	const username = document.querySelector("#username").value.trim();
	const password = document.querySelector("#passwordInput").value;

	// Validate inputs
	if (!validateInputs(username, password)) {
		return;
	}

	// Send login request
    let isSuccess = await authenticateUser(username, password);
	if (!isSuccess) {
    console.log("Login failed");
		return;
	}

    console.log("Login succerss");
    
	let loginSection = document.querySelector(".login-section");
	privateChatPage.classList.remove("hidden");
	chatPanel.classList.remove("d-none");
	loginSection.remove();

	connect();
}

function validateInputs(username, password) {
	if (!username) {
		showError("Please enter a username");
		document.querySelector("#username").focus();
		return false;
	}

	if (!password) {
		showError("Please enter a password");
		document.querySelector("#password").focus();
		return false;
	}

	if (password.length < 3) {
		showError("Password must be at least 6 characters");
		return false;
	}

	return true;
}

function showError(message) {
	// Instead of alert, show error in UI (better UX)
	const errorDiv =
		document.querySelector("#error-message") || createErrorElement();
	errorDiv.textContent = message;
	errorDiv.style.display = "block";
}

function createErrorElement() {
	const errorDiv = document.createElement("div");
	errorDiv.id = "error-message";
	errorDiv.style.color = "red";
	errorDiv.style.marginTop = "10px";
	document.querySelector("form").appendChild(errorDiv);
	return errorDiv;
}

async function authenticateUser(username, password) {
	return await auth.login(username, password);
}

function selectUser(e) {
	console.log("user selected");
	console.log(e.target.classList.add("active"));
}

messageForm.addEventListener("submit", sendMessage, true);
privateChatPage.addEventListener("submit", sendMessagePrivate, true);
// usernameForm.addEventListener("submit", connect, true);
loginForm.addEventListener("submit", login, true);

let receiver = null;
userList.forEach((user) => {
	user.addEventListener("click", () => {
		// Remove 'active' class from all items
		userList.forEach((i) => i.classList.remove("active"));

		// Add 'active' class to clicked item
		user.classList.add("active");
		user.classList.add("active");
		receiver = user.getAttribute("data-username");
		console.log("Clicked username:", receiver);
		connect();
	});
});
