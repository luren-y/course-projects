USE wedding_db;
-- 给套餐1(龙凤呈祥 28888)造 10 条已完成/已联系订单(排除取消计数)
INSERT INTO wedding_book (book_no, user_id, package_id, wedding_date, guest_count, remark, status) VALUES
('BKDEMO001',1,1,'2026-11-01',150,'口碑测试',2),('BKDEMO002',2,1,'2026-11-02',160,'',2),
('BKDEMO003',3,1,'2026-11-03',140,'',2),('BKDEMO004',1,1,'2026-11-04',150,'',1),
('BKDEMO005',2,1,'2026-11-05',170,'',2),('BKDEMO006',3,1,'2026-11-06',150,'',2),
('BKDEMO007',1,1,'2026-11-07',200,'',1),('BKDEMO008',2,1,'2026-11-08',150,'',2),
('BKDEMO009',3,1,'2026-11-09',180,'',2),('BKDEMO010',1,1,'2026-11-10',150,'',2);
-- 给套餐1 造 3 条 5 星评价
INSERT INTO wedding_review (package_id, user_id, rating, content) VALUES
(1,1,5,'中式布置超精致,仪式感满满,亲戚都夸!'),(1,2,5,'性价比高,团队专业贴心,五星推荐!'),(1,3,5,'从流程到菜品都很满意,强烈推荐!');
SELECT (SELECT COUNT(*) FROM wedding_book WHERE package_id=1 AND status<>3) AS p1_books, (SELECT COUNT(*) FROM wedding_review WHERE package_id=1) AS p1_reviews, (SELECT AVG(rating) FROM wedding_review WHERE package_id=1) AS p1_avg;
