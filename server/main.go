package main

import (
	"encoding/json"
	"fmt"
	"io"
	"log"
	"net/http"
	"os"
	"path/filepath"
	"strings"
	"sync"
	"time"

	"github.com/gorilla/websocket"
	"xaenithra/server/config"
)

var upgrader = websocket.Upgrader{
	CheckOrigin: func(r *http.Request) bool {
		return true // Allow all origins for the Android app
	},
}

// Client represents a connected user
type Client struct {
	Username string
	Conn     *websocket.Conn
	Send     chan []byte
}

// History only - Encryption is handled by Shared Secret on Client
var (
	clients   = make(map[string]*Client)
	history   = make([]Message, 0)      // Last 1000 messages (Encrypted Blobs)
	clientsMu sync.Mutex
)

// Message structure for WebSocket communication
type Message struct {
	Type    string          `json:"type"`    // "auth", "text", "file"
	Payload json.RawMessage `json:"payload"` // Encrypted Content
	Sender  string          `json:"sender,omitempty"`
	Target  string          `json:"target,omitempty"` // Usually "all"
	Timestamp int64         `json:"timestamp,omitempty"`
}

type AuthPayload struct {
	Username string `json:"username"`
	Password string `json:"password"`
}

func handleConnections(w http.ResponseWriter, r *http.Request) {
	ws, err := upgrader.Upgrade(w, r, nil)
	if err != nil {
		log.Printf("Upgrade error: %v", err)
		return
	}
	defer ws.Close()

	var authenticatedUser string
	var client *Client

	for {
		_, msg, err := ws.ReadMessage()
		if err != nil {
			log.Printf("Read error: %v", err)
			break
		}

		var message Message
		if err := json.Unmarshal(msg, &message); err != nil {
			log.Printf("JSON error: %v", err)
			continue
		}

		if message.Type == "auth" {
			var auth AuthPayload
			if err := json.Unmarshal(message.Payload, &auth); err != nil {
				ws.WriteJSON(map[string]string{"type": "error", "message": "Invalid auth payload"})
				continue
			}

			if config.CheckAuth(auth.Username, auth.Password) {
				authenticatedUser = auth.Username
				client = &Client{Username: authenticatedUser, Conn: ws, Send: make(chan []byte, 256)}

				clientsMu.Lock()
				// Disconnect existing
				if existing, ok := clients[authenticatedUser]; ok {
					existing.Conn.Close()
				}
				clients[authenticatedUser] = client
				
				// Snapshot History
				currentHistory := make([]Message, len(history))
				copy(currentHistory, history)
				clientsMu.Unlock()

				// 1. Success
				ws.WriteJSON(map[string]string{"type": "auth_success", "message": "Welcome to Xaenithra"})
				
				// 2. Send Encrypted History
				for _, oldMsg := range currentHistory {
					ws.WriteJSON(oldMsg)
				}

				log.Printf("User authenticated: %s", authenticatedUser)
				go handleMessages(client)
			} else {
				ws.WriteJSON(map[string]string{"type": "auth_failed", "message": "Invalid credentials"})
			}
		} else {
			if authenticatedUser == "" {
				continue
			}
			// Store messages (They are already encrypted by client shared key)
			if message.Type == "text" || message.Type == "file" {
				message.Timestamp = time.Now().UnixMilli()
				
				clientsMu.Lock()
				if len(history) > 1000 {
					history = history[1:]
				}
				history = append(history, message)
				clientsMu.Unlock()
			}
			
			relayMessage(message, authenticatedUser)
		}
	}
    
    // ... Cleanup ...
    if authenticatedUser != "" {
		clientsMu.Lock()
		delete(clients, authenticatedUser)
		clientsMu.Unlock()
		log.Printf("User disconnected: %s", authenticatedUser)
	}
}

// ... handleMessages buffer implementation ...
func handleMessages(client *Client) {
	for msg := range client.Send {
		client.Conn.WriteMessage(websocket.TextMessage, msg)
	}
}

func relayMessage(msg Message, sender string) {
	msg.Sender = sender 
	msgBytes, _ := json.Marshal(msg)

	clientsMu.Lock()
	defer clientsMu.Unlock()

	if msg.Target == "all" || msg.Target == "" {
		for username, client := range clients {
			if username != sender {
                // Non-blocking send
				select {
				case client.Send <- msgBytes:
				default:
				}
			}
		}
	} else {
		if client, ok := clients[msg.Target]; ok {
			select {
			case client.Send <- msgBytes:
			default:
			}
		}
	}
}

func uploadHandler(w http.ResponseWriter, r *http.Request) {
	if r.Method != "POST" {
		http.Error(w, "Method not allowed", http.StatusMethodNotAllowed)
		return
	}

	// Limit upload size (e.g. 10MB)
	r.ParseMultipartForm(10 << 20)

	file, _, err := r.FormFile("file")
	if err != nil {
		http.Error(w, "Invalid file", http.StatusBadRequest)
		return
	}
	defer file.Close()

	// Generate UUID
	uuid := fmt.Sprintf("%d", time.Now().UnixNano()) // Simple ID for now
	
	// Save to disk
	dst, err := os.Create(filepath.Join("uploads", uuid))
	if err != nil {
		http.Error(w, "Server error", http.StatusInternalServerError)
		return
	}
	defer dst.Close()

	if _, err := io.Copy(dst, file); err != nil {
		http.Error(w, "Save error", http.StatusInternalServerError)
		return
	}

	w.Write([]byte(uuid))
}

func downloadHandler(w http.ResponseWriter, r *http.Request) {
	id := strings.TrimPrefix(r.URL.Path, "/files/")
	if id == "" {
		http.NotFound(w, r)
		return
	}
	
	path := filepath.Join("uploads", id)
	if _, err := os.Stat(path); os.IsNotExist(err) {
		http.NotFound(w, r)
		return
	}
	
	http.ServeFile(w, r, path)
}

func main() {
	http.HandleFunc("/ws", handleConnections)
	http.HandleFunc("/upload", uploadHandler)
	http.HandleFunc("/files/", downloadHandler)
	
	// Ensure uploads directory exists
	os.MkdirAll("uploads", 0755)
	
	port := "8080"
	log.Printf("Xaenithra Relay Server started on :%s", port)
	log.Printf("Allowed Users: %d", len(config.Whitelist))
	
	err := http.ListenAndServe(":"+port, nil)
	if err != nil {
		log.Fatal("ListenAndServe: ", err)
	}
}
