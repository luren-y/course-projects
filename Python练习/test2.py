import streamlit as st

st.set_page_config(
    page_title="Stramlit入门",
    page_icon="aaa",
    # 布局
    layout="wide",
    # 侧边栏状态
    initial_sidebar_state="expanded",
    menu_items={
        'Get Help':'https://81.70.81.81/',
        'Report a bug':"https://81.70.81.81/"
    }

)
# 标题
st.title("streamlit 入门演示")
st.header("一级标题")
st.subheader("二级标题")

# 文字
st.write("我是奶龙")
st.write("我才是奶龙")

# 图片
st.image("./resources/fight0_22.jpg",width=300)

# 音视频
# st.radio()
# st.video()

# logo
st.logo("./resources/fight0_22.jpg")

# 表格
student_data={
    "姓名":["王林","奶龙"],
    "学号":["001","002"],
    "总分":[430,231]
}


st.table(student_data)

# 输入框
name=st.text_input("请输入",type="password")
st.write(name)

# 单选按钮
st.radio("请输入您的性别",["男","女"],index=1)