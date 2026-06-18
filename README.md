# ⬛ SECURE RELAY

> Zero-Knowledge Secure Communication Grid

```
> TARGET_SYSTEM: SECURE_RELAY
> ENCRYPTION: XCHACHA20-POLY1305
> OPERATIONAL_STATUS: LIVE
```


```bash
> TARGET_SYSTEM: SECURE_RELAY
> ENCRYPTION: XCHACHA20-POLY1305 + AES-GCM-256
> OPERATIONAL_STATUS: LIVE
```

<p align="center">
  <img src="https://img.shields.io/badge/SECURITY-CLASSIFIED-black?style=for-the-badge&logo=kalilinux&logoColor=white" />
  <img src="https://img.shields.io/badge/PROTOCOLS-ZERO--TRUST-black?style=for-the-badge&logo=torproject&logoColor=white" />
  <img src="https://img.shields.io/badge/ARCHITECTURE-CLOSED--CIRCUIT-black?style=for-the-badge&logo=githubactions&logoColor=white" />
</p>

---

## 0x01 // EXECUTIVE_SUMMARY

**Xaenithra** is a closed-circuit, high-velocity secure communication grid. It is engineered to operate in hostile network environments where the integrity of the transport layer cannot be trusted.

Unlike commercial signaling platforms (Meta/Google), Xaenithra does not rely on ephemeral keys exchanged over the wire. Instead, it utilizes a **Pre-Shared Static Artifact (PSSA)** model. Access is restricted not by credentials, but by physical possession of the compiled binary interface.

> **WARNING**: This system is designed for **Zero-Knowledge** operation. The relay server is mathematically incapable of decrypting the data stream.

## 0x02 // SYSTEM_ARCHITECTURE

The architecture is divided into two strict domains: **THE CORE** (Trusted) and **THE VOID** (Untrusted).

| SECTOR | COMPONENT | DESIGNATION | TECH_STACK |
| :--- | :--- | :--- | :--- |
| **THE CORE** | Android Client | `[SECURE_ENDPOINT]` | **Kotlin** / Jetpack Compose / Libsodium |
| **THE VOID** | Relay Server | `[BLIND_ROUTER]` | **Go (Golang)** / WebSockets / Docker |
| **THE VLO** | Protocol | `[CIPHER_STREAM]` | **XChaCha20-Poly1305** (Authenticated) |

### SIGNAL_FLOW_DIAGRAM
```mermaid
sequenceDiagram
    participant O1 as [OPERATIVE_01]
    participant R as [BLIND_RELAY]
    participant O2 as [OPERATIVE_02]
    
    Note over O1, O2: ENCRYPTED TUNNEL ESTABLISHED (SHARED_SECRET)
    O1->>R: 0x92f... (Encrypted Payload)
    R-->>D: [LOGS]: "UNREADABLE_STREAM"
    R->>O2: 0x92f... (Relay)
    O2->>O2: DECRYPT(PAYLOAD) -> "TARGET_ACQUIRED"
```

## 0x03 // CRYPTOGRAPHIC_PRIMITIVES

This repository implements the following military-standard primitives:

*   **Symmetric Encryption**: `AES-GCM-256` (Authenticated Encryption with Associated Data).
*   **Key Derivation**: Hardcoded binary secrets preventing MITM (Man-in-the-Middle) attacks.
*   **Transport Security**: WebSocket Secure (WSS) tunneling over TLS 1.3.

## 0x04 // DEPLOYMENT_PROTOCOLS

### [SERVER] // INITIALIZATION
The relay server is stateless. It can be deployed to any containerized environment (Render, Railway, AWS).
```bash
cd server
go run main.go
# [SYSTEM]: LISTENING ON PORT :8080
```

### [CLIENT] // COMPILATION
The client must be compiled from source to bake the shared secret into the APK signature.
```bash
cd android
./gradlew assembleDebug
# [OUTPUT]: Xaenithra-V3-Stable.apk
```

---

### 0x05 // DISCLAIMER

> THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND. USE AT YOUR OWN RISK. COMPROMISE OF THE APK BINARY EQUALS COMPROMISE OF THE NETWORK.

*// END_OF_FILE*

---
*Note: This is a legacy repository from my previous profile. I changed my GitHub account, so it has been pushed here lately.*

**Contact:** [artix@outlook.in](mailto:artix@outlook.in) | `// EOF`
