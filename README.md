# AI Video Translator

Hệ thống dịch video ngoại ngữ sang tiếng Việt có lồng tiếng AI tự động.

**Pipeline:** Upload video → Tách audio → Speech-to-Text (Groq Whisper) → Dịch (Groq LLM) → Text-to-Speech (FPT AI) → Ghép video (FFmpeg) → Video kết quả tiếng Việt.

## Kiến trúc

```
ai-video-translator/
├── frontend/    # Next.js - UI upload, theo dõi job, tải kết quả
├── backend/     # Spring Boot - API, Auth (JWT), quản lý Job
└── ai-worker/   # Python FastAPI - Pipeline AI (STT, dịch, TTS, FFmpeg)
```

| Thành phần | Công nghệ |
|---|---|
| Frontend | Next.js, TypeScript, Tailwind |
| Backend | Spring Boot 3, Java 21, Spring Security (JWT) |
| AI Worker | Python, FastAPI, Groq (Whisper + LLM), FPT AI (TTS), FFmpeg |
| Database | PostgreSQL (Neon) |
| File Storage | S3 (FE upload video, lấy URL) |

## Yêu cầu cài đặt

- **Java 21** + Maven
- **Python 3.11+**
- **Node.js 18+**
- Tài khoản **Neon** (PostgreSQL free) → https://neon.tech
- API key **Groq** (free) → https://console.groq.com
- API key **FPT AI** TTS (free) → https://fpt.ai

## 1. Setup Backend (Spring Boot)

```bash
cd backend
cp src/main/resources/application.properties.example src/main/resources/application.properties
```

Mở `application.properties` vừa tạo, điền:
```properties
spring.datasource.url=jdbc:postgresql://<your-neon-host>/neondb?sslmode=require
spring.datasource.username=<neon_username>
spring.datasource.password=<neon_password>

jwt.secret=<chuỗi_bí_mật_dài_ngẫu_nhiên>
app.internal.secret=<chuỗi_bí_mật_dùng_chung_với_ai-worker>
app.worker.url=http://localhost:8000/api/agent/process
```

Chạy backend:
```bash
./mvnw spring-boot:run
```
Backend chạy tại `http://localhost:8080`. Hibernate tự tạo bảng `users`, `video_jobs` trên Neon (code-first, `ddl-auto=update`).

## 2. Setup AI Worker (Python)

```bash
cd ai-worker
python -m venv venv
venv\Scripts\activate        # Windows
# source venv/bin/activate   # macOS/Linux

pip install -r requirements.txt
cp .env.example .env
```

Mở `.env` vừa tạo, điền:
```
GROQ_API_KEY=<groq_key>
FPT_API_KEY=<fpt_key>
INTERNAL_SECRET=<chuỗi_giống_app.internal.secret_bên_backend>
```

Chạy worker:
```bash
uvicorn app.main:app --reload --port 8000
```
Worker chạy tại `http://localhost:8000`.

## 3. Setup Frontend (Next.js)

```bash
cd frontend
npm install
npm run dev
```
Frontend chạy tại `http://localhost:3000`.

## Luồng chạy thử (test nhanh không cần FE)

1. Đăng ký user:
```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"email":"test@test.com","password":"123456","fullName":"Test"}'
```
→ copy `accessToken` trả về.

2. Tạo job dịch video (thay `<TOKEN>` và `<VIDEO_URL>`):
```bash
curl -X POST http://localhost:8080/api/video-jobs \
  -H "Authorization: Bearer <TOKEN>" \
  -H "Content-Type: application/json" \
  -d '{"originalVideoUrl":"<VIDEO_URL>"}'
```

3. Backend tự động gọi sang `ai-worker` để xử lý nền. Theo dõi log terminal của `ai-worker` để xem tiến trình pipeline (STT → Translate → TTS → Compose).

4. Kiểm tra trạng thái job:
```bash
curl http://localhost:8080/api/video-jobs/<jobId> \
  -H "Authorization: Bearer <TOKEN>"
```

## State Machine của Job

```
PENDING → UPLOADED → EXTRACTING_AUDIO → TRANSCRIBING → TRANSLATING
→ GENERATING_VOICE → SYNCING_TIMELINE → COMPOSING_VIDEO → COMPLETED
                                                          ↘ FAILED / CANCELLED
```

## Lưu ý bảo mật

- **Không bao giờ commit** `application.properties` và `.env` thật lên Git — chỉ commit file `.example`.
- Endpoint `/api/video-jobs/internal/**` chỉ dành cho `ai-worker` gọi nội bộ, được bảo vệ bằng header `X-Internal-Secret` (phải khớp giữa backend và worker).
- Đổi `jwt.secret` và `app.internal.secret` thành chuỗi ngẫu nhiên dài khi deploy thật, không dùng giá trị mẫu.

## Deploy (định hướng free tier)

| Thành phần | Nền tảng |
|---|---|
| Frontend | Vercel |
| Backend | Railway |
| AI Worker | Railway (build bằng Dockerfile có sẵn FFmpeg) |
| Database | Neon |
| File Storage | S3 / Cloudflare R2 |