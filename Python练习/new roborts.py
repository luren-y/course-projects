import csv
import requests
from lxml import html
import re
import os

# 请求头，伪装浏览器访问，防止被网站拦截
HEADERS = {
    "User-Agent": "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36"
}

base_url = "https://www.themoviedb.org"
url_1 = "https://www.themoviedb.org/movie/top-rated"
url_2 = "https://www.themoviedb.org/discover/movie/items"


def get_movie_years(movie_years):
    """
    清洗电影年份：去除括号，提取纯年份文本
    :param movie_years: xpath获取到的年份列表
    :return: 清洗后的年份字符串
    """
    if not movie_years:
        return ""
    raw_year = movie_years[0].strip().split(' ')[0]
    return raw_year.replace("(", "").replace(")", "")


def get_movie_publish_date(movie_dates):
    """
    正则提取上映日期（格式：xxxx-xx-xx），增加空值保护
    :param movie_dates: xpath获取到的上映日期原始列表
    :return: 标准日期字符串，无匹配返回空
    """
    if not movie_dates:
        return ""
    raw_date = movie_dates[0].strip()
    match_result = re.search(r'\d{4}-\d{2}-\d{2}', raw_date)
    return match_result.group() if match_result else ""


def get_movie_cost_time(movie_costtime):
    """
    解析影片时长，统一换算为总分钟数
    支持格式示例：1h30m / 2h / 45m
    :param movie_costtime: xpath获取的时长原始列表
    :return: 总分钟数（int）
    """
    if not movie_costtime:
        return 0
    raw_time = movie_costtime[0].strip()
    hour_match = re.search(r'(\d+)h', raw_time)
    minute_match = re.search(r'(\d+)m', raw_time)

    hour = int(hour_match.group(1)) if hour_match else 0
    minute = int(minute_match.group(1)) if minute_match else 0
    return hour * 60 + minute


def get_movie_info(url):
    """
    请求电影详情页，xpath解析页面，封装电影全部字段
    :param url: 单部电影详情完整url
    :return: dict 单条电影数据
    """
    # 请求详情页面
    response = requests.get(url, headers=HEADERS, timeout=6)
    # 使用lxml解析html文本
    movie_html = html.fromstring(response.text)

    # XPath提取各原始字段
    movie_name = movie_html.xpath("//*[@id='original_header']/div[2]/section/div[1]/h2/a/text()")
    movie_years = movie_html.xpath("//*[@id='original_header']/div[2]/section/div[1]/h2/span/text()")
    movie_dates = movie_html.xpath("//*[@id='original_header']/div[2]/section/div[1]/div/span[@class='release']/text()")
    movie_types = movie_html.xpath("//*[@id='original_header']/div[2]/section/div[1]/div/span[@class='genres']/a/text()")
    movie_costtime = movie_html.xpath("//*[@id='original_header']/div[2]/section/div[1]/div/span[@class='runtime']/text()")
    score = movie_html.xpath("//*[@id='consensus_pill']/div/div[1]/div/div/@data-percent")
    movie_language = movie_html.xpath("//*[@id='media_v4']/div/div/div[2]/div/section/div[1]/div/section[1]/p[3]/text()")
    movie_directors = movie_html.xpath('//*[@id="original_header"]/div[2]/section/div[3]/ol/li[2]/p[1]/a/text()')
    movie_authors = movie_html.xpath('//*[@id="original_header"]/div[2]/section/div[3]/ol/li[1]/p[1]/a/text()')
    movie_slogans = movie_html.xpath('//*[@id="original_header"]/div[2]/section/div[3]/h3[1]/text()')
    movie_descriptions = movie_html.xpath("//*[@id='original_header']/div[2]/section/div[3]/div/p/text()")

    # 组装字典数据，调用清洗函数处理字段
    movie_info = {
        "电影名": movie_name[0].strip() if movie_name else '',
        "年份": get_movie_years(movie_years),
        "上映日期": get_movie_publish_date(movie_dates),
        "类型": ",".join([t.strip() for t in movie_types]) if movie_types else '',
        "花费时间": get_movie_cost_time(movie_costtime),
        "评分": score[0].strip() if score else '',
        "语言": movie_language[0].strip() if movie_language else '',
        "导演": movie_directors[0].strip() if movie_directors else '',
        "作者": movie_authors[0].strip() if movie_authors else '',
        "宣传标语": movie_slogans[0].strip() if movie_slogans else '',
        "简介": movie_descriptions[0].strip() if movie_descriptions else ''
    }
    return movie_info


def save_all_movies(all_movies):
    """
    将全部抓取到的电影列表写入csv文件，utf-8编码防止中文乱码
    :param all_movies: 存储所有电影字典的列表
    :return: None
    """
    # 自动创建保存目录，目录存在不会报错
    os.makedirs('./resources', exist_ok=True)
    # 写入csv
    with open('./resources/movies.csv', 'w', newline='', encoding='utf-8') as csv_file:
        field_names = ['电影名', '年份', '上映日期', '类型', '花费时间', '评分', '语言', '导演', '作者', '宣传标语', '简介']
        writer = csv.DictWriter(csv_file, fieldnames=field_names)
        writer.writeheader()
        for movie in all_movies:
            writer.writerow(movie)


def main():
    """
    主函数：循环分页抓取电影列表 -> 遍历每部电影抓取详情 -> 全部保存csv
    抓取范围：第1页 ~ 第5页
    """
    all_movies = []
    # 循环页码 1~5
    for page_num in range(1, 6):
        print(f"===== 正在抓取第 {page_num} 页电影列表 =====")
        if page_num == 1:
            # 第一页使用GET请求首页
            response = requests.get(url_1, headers=HEADERS, timeout=6)
        else:
            # 第2页及以后 POST 请求分页接口
            post_param = (
                f'air_date.gte=&air_date.lte=&certification=&certification_country=CN&debug=&first_air_date.gte=&first_air_date.lte='
                f'&include_adult=false&include_softcore=false&latest_ceremony.gte=&latest_ceremony.lte=&page={page_num}'
                f'&primary_release_date.gte=&primary_release_date.lte=&region=&release_date.gte=&release_date.lte=2027-02-22'
                f'&show_me=everything&sort_by=vote_average.desc&vote_average.gte=0&vote_average.lte=10&vote_count.gte=300'
                f'&watch_region=CN&with_genres=&with_keywords=&with_networks=&with_origin_country=&with_original_language='
                f'&with_watch_monetization_types=&with_watch_providers=&with_release_type=&with_runtime.gte=0&with_runtime.lte=400'
            )
            response = requests.post(url_2, data=post_param, headers=HEADERS, timeout=6)

        # 解析列表页html
        list_html = html.fromstring(response.text)
        movie_item_list = list_html.xpath(
            '//div[@class="media-list-results contents"]/div[@class ="w-full overflow-hidden rounded-xl border border-gray-200 bg-white shadow-sm transition-colors hover:border-gray-300"]'
        )

        # 遍历当前页所有电影，抓取详情
        for movie_item in movie_item_list:
            movie_href = movie_item.xpath('./div/div/a/@href')
            if movie_href:
                detail_url = base_url + movie_href[0]
                single_movie_data = get_movie_info(detail_url)
                all_movies.append(single_movie_data)
                print(f"已完成抓取：{single_movie_data['电影名']}")

    # 全部页面抓取完成，保存文件
    save_all_movies(all_movies)
    print(f"\n抓取结束！一共抓取 {len(all_movies)} 条电影数据，已保存至 ./resources/movies.csv")


if __name__ == '__main__':
    main()
