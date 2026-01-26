package config

// User represents a allowed user in the system
type User struct {
	Username string
	Password string // In a real prod environment, this should be hashed. For this self-hosted specific requirement, we keep it simple for the single-binary deployment.
}

// Whitelist is the hardcoded list of allowed 6 members
var Whitelist = map[string]string{
	"Artix":        "EFS12",
	"Aryan":        "EFH34",
	"Yashika":      "EFY56",
	"Harmless Bot": "EFB78",
	"Pikas":        "EFP90",
	"Aquib":        "EFA23",
}

// CheckAuth verifies if the username and password match the whitelist
func CheckAuth(username, password string) bool {
	expectedPass, exists := Whitelist[username]
	if !exists {
		return false
	}
	return expectedPass == password
}
