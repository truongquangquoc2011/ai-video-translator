import os
import httpx
from groq import Groq

GROQ_API_KEY = os.getenv("GROQ_API_KEY")
FPT_API_KEY = os.getenv("FPT_API_KEY")

class AICloudService:
    def __init__(self):
        self.groq_client = Groq(api_key=GROQ_API_KEY) if GROQ_API_KEY else None

    async def transcribe_video_via_groq(self, video_bytes: bytes) -> str:
        if not self.groq_client:
            raise Exception("GROQ_API_KEY chưa được cấu hình trong file .env")

        transcription = self.groq_client.audio.transcriptions.create(
            file=("video.mp4", video_bytes),
            model="whisper-large-v3",
            response_format="verbose_json",
        )
        return transcription.text

    async def translate_text_via_llm(self, text: str) -> str:
        if not self.groq_client:
            raise Exception("GROQ_API_KEY chưa được cấu hình trong file .env")

        response = self.groq_client.chat.completions.create(
            model="llama-3.3-70b-versatile",
            messages=[
                {
                    "role": "system",
                    "content": "Bạn là dịch giả chuyên nghiệp. CHỈ trả về bản dịch tiếng Việt thuần túy (không dùng ký tự Trung/Anh xen lẫn), không thêm giải thích, không thêm ký hiệu nháy.",
                },
                {"role": "user", "content": f"Dịch đoạn văn bản sau sang tiếng Việt:\n\n{text}"},
            ],
        )
        return response.choices[0].message.content

    async def generate_tts_via_cloud(self, text: str) -> bytes:
        if not FPT_API_KEY:
            raise Exception("FPT_API_KEY chưa được cấu hình trong file .env")

        headers = {
            "api-key": FPT_API_KEY,
            "voice": "banmai",
        }
        async with httpx.AsyncClient() as client:
            response = await client.post(
                "https://api.fpt.ai/hmi/tts/v5",
                headers=headers,
                data=text.encode("utf-8"),
            )
            result = response.json()
            audio_url = result.get("async")
            if not audio_url:
                raise Exception(f"FPT TTS lỗi: {result}")

            # FPT trả về link audio xử lý bất đồng bộ, cần tải về
            audio_response = await client.get(audio_url)
            return audio_response.content


ai_cloud_service = AICloudService()