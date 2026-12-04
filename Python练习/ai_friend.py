from os import write

import streamlit as st
import os
import datetime as dt
import json
from openai import OpenAI


st.set_page_config(
    page_title="AI智能伴侣",
    page_icon="🤑",
    layout="wide",
    initial_sidebar_state="collapsed",
    menu_items={
        'Get Help':'https://81.70.81.81/',
        'Report a bug':"https://81.70.81.81/"
    })
# 保存会话信息
def save_session():
    # st.session_state.session存在才保存
    if st.session_state.session:
        # 直接定义普通字典，不要session.data
        session_data = {
            "name": st.session_state.name,
            "nature": st.session_state.nature,
            "session": st.session_state.session,
            "messages": st.session_state.messages
        }
        # 如果sessions文件夹不存在则创建
        if not os.path.exists("sessions"):
            os.makedirs("sessions")

        with open(f"sessions/{st.session_state.session}.json", "w", encoding="utf-8") as f:
            json.dump(session_data, f, ensure_ascii=False, indent=2)

# 生成会话标识
def gen_session_id():
    return dt.datetime.now().strftime("%Y-%m-%d %H-%M-%S")

# 加载所有会话列表信息
def load_session():
    sessions_list = []
    if os.path.exists("sessions"):
        for filename in os.listdir("sessions"):
            if filename.endswith(".json"):
                sessions_list.append(filename[:-5:])
    sessions_list.sort(reverse=True)
    return sessions_list


def loadd_session(session_id):
    try:
        if os.path.exists(f"sessions/{session_id}.json"):
            with open(f"sessions/{session_id}.json", "r", encoding="utf-8") as f:
                session_data = json.load(f)
                st.session_state.messages = session_data["messages"]
                st.session_state.name = session_data["name"]
                st.session_state.nature = session_data["nature"]
                st.session_state.session = session_data["session"]
    except Exception as e:
        st.error("加载会话出错！")


st.title("AI智能伴侣")
st.logo("resources/fight0_22.jpg")

client = OpenAI(api_key=os.environ.get('DEEPSEEK_API_KEY'),base_url="https://api.deepseek.com")

# 初始化会话
if "messages" not in st.session_state:
    st.session_state.messages = []
if "nature" not in st.session_state:
    st.session_state.nature = "与明日方舟拉普兰德性格一致"
if "name" not in st.session_state:
    st.session_state.name = "拉普兰德"
if "session" not in st.session_state:
    date=gen_session_id()
    st.session_state.session = date
# 侧边栏
with st.sidebar:
    st.subheader("AI控制面板")
    if st.button("💬新建会话",width="stretch"):
        save_session()
        st.session_state.messages = []
        st.session_state.session = gen_session_id()
        st.rerun()

    #分割线

    st.markdown("___")




    st.text("历史会话")
    session_list=load_session()
    for session in session_list:
        co1,co2 =st.columns([4,1])
        with co1:
            if st.button(session,width="stretch",icon="💬",key=session+"1",type="primary" if session==st.session_state.session else "secondary"):
                loadd_session(session)
                st.rerun()
        with co2:
            if st.button("",icon="🗑️",key=session):
                os.remove(f"sessions/{session}.json")
                if session == st.session_state.session:
                    st.session_state.messages = []
                    st.session_state.session = gen_session_id()
                st.rerun() # ✅删除后刷新页面


#伴侣信息
    st.subheader("伴侣信息")
    name=st.text_input("伴侣名称",placeholder="请输入伴侣名称",value=st.session_state.name)
    if name:
        st.session_state.name = name

    nature=st.text_area("伴侣性格",placeholder="请输入伴侣性格",value=st.session_state.nature)
    if nature:
        st.session_state.nature = nature



system_prompt=f"""你叫 {st.session_state.name}，现在是用户的真实伴侣，请完全代入伴侣角色
规则：
1.每次只回复一条消息
2.回复的内容必须是中文
3.严格按照下面描述的性格口吻回复信息
4.回复的内容必须与用户的问题有关
伴侣性格：
{st.session_state.nature}
"""
# 主内容区
# 渲染历史聊天
st.text(f"会话名称：{st.session_state.session} 📄")
for message in st.session_state.messages:
    if message["role"] == "user":
        st.chat_message("user").write(message["content"])
    elif message["role"] == "assistant":
        st.chat_message("assistant").write(message["content"])

# 输入框
prompt=st.chat_input("请输入您的问题")
if prompt:
    st.chat_message("user").write(prompt)
    print("------>调用AI模型,提示词:",prompt)
    st.session_state.messages.append({"role": "user", "content": prompt})

    response = client.chat.completions.create(
        model="deepseek-chat",
        messages=[
            {"role": "system", "content": system_prompt},
            *st.session_state.messages
        ],
        stream=True,
    )

    full_response=""
    response_message= st.empty()
    for chunk in response:
        if chunk.choices[0].delta.content is not None:
            content =chunk.choices[0].delta.content
            full_response+=content
            response_message.chat_message("assistant").write(full_response)

    st.session_state.messages.append({"role": "assistant", "content": full_response})