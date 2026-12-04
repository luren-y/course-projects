package com.wedding.init;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.wedding.common.Constants;
import com.wedding.entity.WeddingPackage;
import com.wedding.service.PackageRagService;
import com.wedding.service.WeddingPackageService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 套餐 RAG 初始化:启动时把存量「上架套餐」自动同步为知识库检索条目
 */
@Slf4j
@Component
@Order(2)
public class PackageRagInitializer implements ApplicationRunner {

    @Autowired
    private WeddingPackageService packageService;

    @Autowired
    private PackageRagService packageRagService;

    @Override
    public void run(ApplicationArguments args) {
        List<WeddingPackage> onShelf = packageService.list(new LambdaQueryWrapper<WeddingPackage>()
                .eq(WeddingPackage::getStatus, Constants.STATUS_ENABLED));
        for (WeddingPackage pkg : onShelf) {
            packageRagService.syncPackage(pkg);
        }
        if (!onShelf.isEmpty()) {
            log.info("套餐RAG初始化完成: 同步上架套餐 {} 个", onShelf.size());
        }
    }
}
