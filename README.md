# Email App

A modern, privacy-first Android email client built with Kotlin and Jetpack Compose. Supports Gmail and Microsoft Outlook with a unified inbox, smart bundles, and an email-cleaning mode inspired by Cleanfox.

## Features

### Core Features (MVP)
- **Unified Inbox** - Single chronological view across all connected accounts
- **Account Connection** - OAuth 2.0 + PKCE for Gmail & Outlook
- **Full Email Lifecycle** - Read, compose, reply, forward with rich text support
- **Folders & Labels** - Provider-native folders synced bidirectionally
- **Search** - Local full-text search (SQLite FTS5) with server fallback
- **Attachments** - View, download, save to device; inline images
- **Notifications** - FCM push with per-account granular controls
- **Swipe Actions** - Configurable: archive, delete, snooze, mark read, move
- **Background Sync** - Efficient delta sync using provider APIs

### Cleaning Mode (Core Differentiator)
- **Smart Scanning** - Detects newsletters, frequent senders, large attachments, old mail
- **Bulk Actions** - Unsubscribe (via List-Unsubscribe), archive, delete with clear previews
- **Confirmation Required** - Explicit approval before unsubscribing or destructive changes
- **Undo Support** - 30-second undo toast for all bulk operations

### Smart Bundles
- **System Bundles** - Primary, Promotions, Social, Updates, Newsletters, Travel, Finance
- **Custom Bundles** - User-defined rules based on sender, subject, headers, etc.
- **Auto-classification** - Rules-based categorization with manual override

## Tech Stack

| Layer | Technology |
|-------|------------|
| Language | Kotlin 2.0+ |
| UI | Jetpack Compose (Material 3) |
| Architecture | MVI + Clean Architecture |
| DI | Hilt |
| Async | Kotlin Coroutines + Flow |
| Database | Room (SQLite) + FTS5 |
| Network | Ktor Client + OkHttp |
| Image Loading | Coil 3 |
| Serialization | Kotlinx Serialization (JSON + Protobuf) |
| Crypto | Android Keystore + Tink |
| Push | FCM (via custom backend) |
| Background Work | WorkManager |
| Preferences | DataStore |

## Project Structure

```
email-app/
├── app/                    # Main application module
│   ├── src/main/
│   │   ├── java/com/emailapp/
│   │   │   ├── EmailApplication.kt
│   │   │   ├── MainActivity.kt
│   │   │   ├── MainViewModel.kt
│   │   │   ├── navigation/AppNavHost.kt
│   │   │   ├── sync/SyncService.kt
│   │   │   ├── sync/SyncWork.kt
│   │   │   └── push/
│   │   │       ├── EmailFirebaseMessagingService.kt
│   │   │       └── NotificationActionReceiver.kt
│   │   ├── res/
│   │   └── AndroidManifest.xml
│   └── build.gradle.kts
├── core/
│   ├── data/               # Data layer (Room, repositories, providers)
│   │   ├── src/main/java/com/emailapp/core/data/
│   │   │   ├── db/         # Room database, DAOs, converters
│   │   │   ├── repository/ # Repository implementations
│   │   │   └── provider/   # Gmail, Outlook provider implementations
│   │   └── build.gradle.kts
│   ├── domain/             # Domain layer (entities, repositories, use cases)
│   │   ├── src/main/java/com/emailapp/core/domain/
│   │   │   ├── model/      # Account, Message, Thread, Folder, Attachment
│   │   │   ├── repository/ # Repository interfaces
│   │   │   ├── provider/   # EmailProvider interface
│   │   │   └── usecase/    # Use case interfaces
│   │   └── build.gradle.kts
│   └── design-system/      # Design system (theme, components)
│       ├── src/main/java/com/emailapp/core/designsystem/
│       │   ├── theme/      # Colors, typography, shapes, spacing
│       │   └── component/  # Reusable Compose components
│       └── build.gradle.kts
├── feature/
│   ├── inbox/              # Unified inbox screen
│   ├── thread/             # Thread/conversation detail
│   ├── compose/            # Compose new email
│   ├── search/             # Search screen
│   ├── cleaning/           # Cleaning mode
│   ├── bundles/            # Smart bundles
│   ├── settings/           # Settings screen
│   └── account/            # Account management
├── gradle/
│   └── libs.versions.toml  # Version catalog
├── settings.gradle.kts
├── build.gradle.kts
├── gradle.properties
└── README.md
```

## Getting Started

### Prerequisites
- Android Studio Koala (2024.1.1) or later
- JDK 17+
- Android SDK 35
- Gradle 8.6+

### Setup

1. **Clone the repository**
   ```bash
   git clone <repository-url>
   cd email-app
   ```

2. **Configure OAuth credentials**
   
   Create `local.properties` in the project root:
   ```properties
   # Gmail OAuth
   GMAIL_CLIENT_ID=your_gmail_client_id
   GMAIL_CLIENT_SECRET=your_gmail_client_secret
   
   # Outlook OAuth
   OUTLOOK_CLIENT_ID=your_outlook_client_id
   OUTLOOK_CLIENT_SECRET=your_outlook_client_secret
   
   # Backend API (for token management & push)
   API_BASE_URL=https://api.yourdomain.com
   FCM_SENDER_ID=your_fcm_sender_id
   ```

3. **Configure backend** (separate repository)
   
   The app requires a custom backend for:
   - OAuth token exchange & refresh
   - FCM push notification routing
   - Sync coordination
   - User/account management
   
   See [Backend Requirements](#backend-requirements) below.

4. **Build and run**
   ```bash
   ./gradlew assembleDebug
   # Or open in Android Studio and run
   ```

### Mock vs Operational

| Component | Status |
|-----------|--------|
| UI/Design System | ✅ Fully implemented |
| Navigation | ✅ Complete |
| Local Database (Room) | ✅ Schema + DAOs + FTS5 |
| Repository Pattern | ✅ Implemented |
| MVI ViewModels | ✅ For all screens |
| Mock Data | ✅ Realistic sample emails |
| OAuth Flow | 🟡 UI complete; backend endpoints mocked |
| Provider APIs | 🟡 Interfaces defined; mock implementations only |
| Sync Engine | 🟡 WorkManager setup; delta sync logic mocked |
| Cleaning Mode | ✅ Full UI + local heuristics; List-Unsubscribe HTTP mocked |
| Search | ✅ Room FTS5 + UI; server fallback mocked |
| Push Notifications | 🟡 Local notification channels; FCM mocked |
| Backend | ❌ Not in this repo (separate repo recommended) |

## Backend Requirements

The app requires a custom backend (Node.js/TypeScript recommended) for:

### OAuth Token Management
```
POST /api/auth/gmail/token     - Exchange code for tokens
POST /api/auth/outlook/token   - Exchange code for tokens
POST /api/auth/refresh         - Refresh access token
DELETE /api/auth/revoke        - Revoke tokens
```

### Push Notifications
```
POST /api/push/register        - Register FCM token
DELETE /api/push/unregister    - Unregister FCM token
POST /api/push/send            - Send push notification
```

### Sync Coordination
```
POST /api/sync/webhook/gmail   - Gmail push webhook
POST /api/sync/webhook/outlook - Graph push webhook
GET /api/sync/state            - Get sync state
```

### User Management
```
GET /api/user                  - Get current user
GET /api/user/accounts         - List connected accounts
POST /api/user/accounts        - Add account
DELETE /api/user/accounts/{id} - Remove account
```

## Architecture Overview

### Offline-First Data Flow

**Read Path:**
```
UI → ViewModel → UseCase → Repository → Room (instant) → Flow → UI
                    ↓
              If stale → SyncUseCase → WorkManager → Provider API
                    ↓
              Delta sync → Upsert Room → Flow emits update
```

**Write Path:**
```
UI → ViewModel → UseCase → Repository → Optimistic Room update → UI
                    ↓
              WorkManager → Provider API (batched, retries)
                    ↓
              Success: Room status=SYNCED → Flow emits
              Failure: Room status=FAILED → UI shows retry
```

### Provider Abstraction

```kotlin
interface EmailProvider {
    val id: String                    // "gmail", "outlook", "yahoo", "imap"
    suspend fun authenticate(...): AuthResult
    suspend fun listFolders(...): Result<List<Folder>>
    suspend fun listMessages(...): Result<MessagePage>
    suspend fun getMessage(...): Result<Message>
    suspend fun sendMessage(...): Result<SentMessage>
    suspend fun modifyMessages(...): Result<Unit>
    suspend fun searchMessages(...): Result<MessagePage>
    suspend fun setupPush(...): Result<PushSubscription>
    suspend fun syncChanges(...): Result<SyncChanges>
    fun supportsFeature(feature: ProviderFeature): Boolean
}
```

Add new providers by implementing this interface - no UI changes needed.

## Security & Privacy

| Concern | Mitigation |
|---------|------------|
| Token theft | Android Keystore (hardware-backed); tokens never leave device |
| Email content on server | Backend *never* stores message bodies - only metadata |
| Network interception | Certificate pinning; TLS 1.3 only; HSTS |
| Provider scope creep | Request minimal scopes; explain each at consent |
| Local data at rest | Room DB encrypted via SQLCipher (Keystore-derived key) |
| Backup/exfiltration | `android:allowBackup="false"`; custom encrypted export only |
| Analytics | Opt-in only; local differential privacy; no third-party SDKs |

## Business Model

| Tier | Price | Features |
|------|-------|----------|
| **Free** | $0 | Unified inbox, 2 accounts, basic search, swipe actions, notifications, manual cleaning |
| **Pro** | $4.99/mo or $39.99/yr | Unlimited accounts, auto-cleaning, smart bundles, snooze, undo send, templates, focus mode, digest mode |
| **Team** | $12/user/mo | Shared templates, admin console, SSO, audit logs, compliance export |

**No ads. No data selling. Ever.**

## What Remains Before Production

### Security Review (Mandatory)
- [ ] Third-party penetration test (mobile + backend)
- [ ] OAuth scope justification audit
- [ ] Token storage/revocation flow review
- [ ] Certificate pinning verification
- [ ] SQLCipher encryption validation
- [ ] Dependency vulnerability scan

### Provider Verification
- [ ] Gmail API: OAuth verification (Google) - requires privacy policy, demo video, security assessment
- [ ] Microsoft Graph: Publisher verification (Microsoft Partner Center)
- [ ] Rate limit handling & exponential backoff validated
- [ ] Delta sync correctness under stress

### Production Hardening
- [ ] Crash reporting (Play Console + custom backend)
- [ ] ANR monitoring
- [ ] Battery/CPU profiling (Doze mode, WorkManager constraints)
- [ ] Network resilience (offline queue, retry budgets, circuit breaker)
- [ ] Database migration testing (Room schema versions)
- [ ] Accessibility audit (TalkBack, switch access, dynamic type)
- [ ] Localization (EN, ES, FR, DE, JA, ZH - RTL ready)

### Legal / Compliance
- [ ] Privacy Policy (GDPR, CCPA compliant)
- [ ] Terms of Service
- [ ] Data Processing Addendum (for Team tier)
- [ ] Google/Microsoft API compliance certification
- [ ] Play Store listing + review prep

## Prototype vs Production Reality Check

| Aspect | This Prototype | Production-Ready |
|--------|----------------|------------------|
| **Auth** | Mock OAuth flow; tokens in memory | Real PKCE; Keystore; backend token service |
| **Sync** | Local mock data; manual refresh | Delta sync; WorkManager; push; conflict resolution |
| **Backend** | Not implemented | Fastify + PostgreSQL + Redis + FCM |
| **Providers** | Mock adapters | Real API clients with rate limiting |
| **Cleaning** | Local heuristic rules | ML-based classification (TFLite) + List-Unsubscribe |
| **Search** | Room FTS5 only | Local + server fallback; ranking |
| **Push** | Local notifications only | FCM via backend; per-account routing |
| **Security** | Basic Keystore usage | Pinning, SQLCipher, audit logging, pen test |
| **Testing** | Unit + UI tests | + Integration, E2E, load, chaos, accessibility |
| **Deploy** | Debug APK | Signed AAB; Play Console; staged rollouts |

## Development

### Running Tests
```bash
# Unit tests
./gradlew test

# Instrumented tests (requires device/emulator)
./gradlew connectedAndroidTest

# All tests
./gradlew check
```

### Code Quality
```bash
# Static analysis
./gradlew detekt

# Formatting
./gradlew spotlessApply
```

### Generating Mock Data
The app includes realistic mock data generators in `GmailProvider` and `OutlookProvider` for development.

## Contributing

1. Fork the repository
2. Create a feature branch
3. Make your changes
4. Run tests and static analysis
5. Submit a pull request

## License

Proprietary - All rights reserved.

## Acknowledgments

- Material 3 design system
- Cleanfox for cleaning mode inspiration
- Android Jetpack libraries
- Kotlin Coroutines & Flow
- Room Database
- Ktor HTTP Client

---

**Note:** This is a functional prototype demonstrating architecture, UI, and core flows. Production deployment requires the backend, real provider integrations, and completion of all security/review items listed above.CI trigger
