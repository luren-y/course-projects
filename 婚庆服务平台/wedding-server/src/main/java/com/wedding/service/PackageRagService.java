package com.wedding.service;

import com.wedding.entity.WeddingPackage;

import java.util.List;

/**
 * 套餐 RAG 同步服务
 *
 * <p>职责:
 * <ol>
 *   <li>套餐上架/内容变更时,自动生成「套餐检索条目」写入知识库(source=1)</li>
 *   <li>套餐下架/删除时,自动禁用对应条目,使其不再被检索</li>
 *   <li>问答侧套餐意图检索:按关键词判断用户是否在问本店套餐</li>
 * </ol>
 */
public interface PackageRagService {

    /** 套餐同步条目来源标记 */
    int SOURCE_PACKAGE = 1;

    /** 套餐上架或内容变更 → 生成/更新知识库条目 */
    void syncPackage(WeddingPackage pkg);

    /** 套餐下架/删除 → 禁用知识库中对应条目 */
    void disablePackage(Long packageId);

    /** 判断用户问题是否在询问本店套餐 */
    boolean isPackageIntent(String question);

    /** 取上架套餐(按热度倒序,用于问答推荐) */
    List<WeddingPackage> topPackages(int limit);

    /**
     * 按问题内容匹配套餐(指名识别):
     * 优先套餐全名/去符号名,其次套餐名首段(如"浪漫唯美"),再次风格词(中式/西式…);
     * 返回匹配集合(按匹配度与热度排序)。无指名时返回 null(调用方回退全量)。
     */
    List<WeddingPackage> matchByQuestion(String question, List<WeddingPackage> candidates);

    /** 将套餐列表渲染为推荐文本(降级兜底用) */
    String renderPackages(List<WeddingPackage> packages);
}
