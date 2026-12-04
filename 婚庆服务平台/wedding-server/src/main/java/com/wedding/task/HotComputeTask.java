package com.wedding.task;

import com.wedding.service.WeddingPackageService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * 套餐热度定时任务:每10分钟刷新 hot = view_count*0.4 + 预约数*0.6
 */
@Slf4j
@Component
public class HotComputeTask {

    @Autowired
    private WeddingPackageService packageService;

    @Scheduled(cron = "0 */10 * * * ?")
    public void refreshHot() {
        try {
            packageService.refreshHot();
            log.info("套餐热度刷新完成");
        } catch (Exception e) {
            log.error("套餐热度刷新失败", e);
        }
    }
}
