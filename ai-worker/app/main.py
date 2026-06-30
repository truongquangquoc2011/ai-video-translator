from fastapi import FastAPI, BackgroundTasks
from pydantic import BaseModel
from dotenv import load_dotenv
from app.services.pipeline import run_ai_pipeline

# Nạp cấu hình biến môi trường
load_dotenv()

app = FastAPI(title="AI Video Translator Worker")

class ProcessJobRequest(BaseModel):
    jobId: str

@app.post("/api/agent/process")
async def process_video_job(request: ProcessJobRequest, background_tasks: BackgroundTasks):
    """
    Webhook endpoint nhận tín hiệu kích hoạt từ Spring Boot
    """
    # Đẩy tác vụ nặng xuống cho Nhạc trưởng pipeline xử lý ngầm
    background_tasks.add_task(run_ai_pipeline, request.jobId)
    return {"message": "Job received and processing pipeline initialized."}