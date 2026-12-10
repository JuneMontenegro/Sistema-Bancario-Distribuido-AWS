import os
from dotenv import load_dotenv

load_dotenv()

SERVERS = {
    "java": {
        "host": os.getenv("BANK_JAVA_HOST", "172.31.87.228"),
        "port": int(os.getenv("BANK_JAVA_PORT", 5001)),
        "weight": 1,
    },
    "python": {
        "host": os.getenv("BANK_PYTHON_HOST", "172.31.92.228"),
        "port": int(os.getenv("BANK_PYTHON_PORT", 5002)),
        "weight": 1,
    },
}

ORCHESTRATOR_HOST = os.getenv("ORCHESTRATOR_HOST", "0.0.0.0")
ORCHESTRATOR_PORT = int(os.getenv("ORCHESTRATOR_PORT", 5000))