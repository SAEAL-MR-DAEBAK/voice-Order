# Voice Order AI Module

음성 주문을 위한 AI 모듈입니다.

## 설치 방법

### 1. 파일 위치
`voiceOrder` 폴더를 백엔드 프로젝트의 다음 경로에 넣어주세요:
```
Mr.Daeback_backend/src/main/java/com/saeal/MrDaebackService/
```

### 2. application.yaml 설정
`application.yaml`에 다음 설정을 추가해주세요:
```yaml
groq:
  api-key: {your-api-key}
  stt-model: whisper-large-v3
  llm-model: llama-3.3-70b-versatile
  base-url: https://api.groq.com/openai/v1
```

> **Note**: `{your-api-key}`를 실제 Groq API 키로 교체해주세요.
