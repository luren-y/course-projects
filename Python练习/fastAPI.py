from fastapi import FastAPI

app = FastAPI(title="FastAPI Example")

@app.get("/")
def root():
    return {"code":"200",
            "message":"我的第一个API",
            "data": ["Python", "FastAPI", "AI"]
            }

if __name__=="__main__":
    import uvicorn
    uvicorn.run(app,host="127.0.0.1",port=8000)