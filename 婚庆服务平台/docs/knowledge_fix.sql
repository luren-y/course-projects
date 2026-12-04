-- 修正知识库关键词(消除泛词误命中,补全未覆盖词)
USE wedding_db;

UPDATE wedding_knowledge SET keyword = '中式婚礼,中式,婚礼准备,中式婚礼筹备,清单' WHERE id = 6;
UPDATE wedding_knowledge SET keyword = '伴娘做什么,伴娘职责,伴娘准备,伴娘要做什么,伴娘' WHERE id = 12;
UPDATE wedding_knowledge SET keyword = '领证流程,结婚登记,领证材料,领证需要,结婚登记流程,领证' WHERE id = 15;
UPDATE wedding_knowledge SET keyword = '第一次见父母,第一次见对方父母,见家长礼物,见父母礼物,拜访岳父岳母,见家长,见对象父母' WHERE id = 23;

SELECT id, keyword FROM wedding_knowledge WHERE id IN (6, 12, 15, 23);
