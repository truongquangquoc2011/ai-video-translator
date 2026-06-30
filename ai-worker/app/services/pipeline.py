import os
import httpx
from app.services.ai_cloud import ai_cloud_service

SPRING_BACKEND_URL = "http://localhost:8080/api/video-jobs"
INTERNAL_SECRET = os.getenv("INTERNAL_SECRET")
HEADERS = {"X-Internal-Secret": INTERNAL_SECRET}

async def update_job_status(job_id: str, status: str, progress: int, extra_data: dict = None):
    payload = {"status": status, "progress": progress}
    if extra_data:
        payload.update(extra_data)

    url = f"{SPRING_BACKEND_URL}/internal/{job_id}/status"
    async with httpx.AsyncClient() as client:
        try:
            await client.put(url, json=payload, headers=HEADERS)
        except Exception as e:
            print(f"Lỗi đồng bộ dữ liệu với Spring Boot: {e}")

async def run_ai_pipeline(job_id: str):
    try:
        async with httpx.AsyncClient() as client:
            response = await client.get(f"{SPRING_BACKEND_URL}/internal/{job_id}", headers=HEADERS)
            if response.status_code != 200:
                raise Exception(f"Không thể lấy thông tin Job. Code: {response.status_code}")

            job_data = response.json().get("data", {})
            video_url = job_data.get("originalVideoUrl")
            if not video_url:
                raise Exception("originalVideoUrl trống rỗng.")

        await update_job_status(job_id, "UPLOADED", 5)
        print(f"--> [PIPELINE] Đã nhận Job: {job_id}")

        await update_job_status(job_id, "EXTRACTING_AUDIO", 10)
        print(f"--> [PIPELINE] Bắt đầu stream dữ liệu media...")

        async with httpx.AsyncClient() as client:
            media_response = await client.get(video_url)
            if media_response.status_code != 200:
                raise Exception("Không thể kết nối tới link Video trực tuyến.")
            media_bytes = media_response.content

        await update_job_status(job_id, "TRANSCRIBING", 25)
        print(f"--> [PIPELINE] Đang gửi dữ liệu sang Groq Whisper Cloud...")
        original_text = await ai_cloud_service.transcribe_video_via_groq(media_bytes)
        print(f"--> [PIPELINE SUCCESS] Lời thoại gốc: {original_text[:100]}...")

        await update_job_status(job_id, "TRANSLATING", 45, {"originalTranscriptUrl": original_text})
        print(f"--> [PIPELINE] Đang dịch sang tiếng Việt qua Groq LLM...")
        vietnamese_text = await ai_cloud_service.translate_text_via_llm(original_text)
        print(f"--> [PIPELINE SUCCESS] Bản dịch: {vietnamese_text[:100]}...")

        await update_job_status(job_id, "GENERATING_VOICE", 65, {"vietnameseTranscriptUrl": vietnamese_text})
        print(f"--> [PIPELINE] Đang sinh giọng nói AI tiếng Việt qua FPT...")
        audio_bytes = await ai_cloud_service.generate_tts_via_cloud(vietnamese_text)
        print(f"--> [PIPELINE SUCCESS] Đã sinh audio AI, dung lượng: {len(audio_bytes)} bytes")

        with open("test_output.mp3", "wb") as f:
            f.write(audio_bytes)
        print(f"--> Đã lưu file test_output.mp3 để nghe thử")
        print(f"--> Nội dung trả về (debug): {audio_bytes[:200]}")
        # CÁC BƯỚC TIẾP THEO: Timeline Sync, Compose Video, Upload S3...

    except Exception as e:
        print(f"--> [PIPELINE CRASHED]: {str(e)}")
        await update_job_status(job_id, "FAILED", 0, {"errorMessage": str(e)})