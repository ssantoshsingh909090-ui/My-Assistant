# My Assistant Cloud AI backend (Phase 5 foundation)

The Android app must never contain OpenAI or Gemini secret API keys.

Planned server contract:
- `POST /v1/interpret`
- Request: `{ "text": "...", "language": "hi-IN", "provider": "openai|gemini" }`
- Response: `{ "intent": "OPEN_APP", "entities": {}, "reply": "..." }`

Configure provider keys only as server environment variables:
- `OPENAI_API_KEY`
- `GEMINI_API_KEY`

Phase 1 does not call this backend yet. Phase 5 will add authentication, rate limits,
input validation, provider failover, and strict JSON-schema output validation.
