package com.beiwu.arcaneterminus.data.lang;

import com.beiwu.arcaneterminus.ArcaneTerminus;
import com.beiwu.arcaneterminus.compat.jade.JadeOption;
import com.beiwu.arcaneterminus.registry.ATBlocks;
import com.beiwu.arcaneterminus.registry.ATEntities;
import com.beiwu.arcaneterminus.registry.ATItems;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.common.data.LanguageProvider;
import org.jspecify.annotations.NonNull;

public final class ZhCnProvider extends LanguageProvider {
    public ZhCnProvider(PackOutput output) {
        super(output, ArcaneTerminus.MODID, "zh_cn");
    }

    @Override
    protected void addTranslations() {
        add("death.attack.true_damage", "%1$s 被湮灭了");
        add("death.attack.true_damage.player", "%1$s 被 %2$s 湮灭了");
        add("advancement.arcane_terminus.crystal_matrix_gauntlet", "弹指之间");
        add("advancement.arcane_terminus.neutronium_gauntlet", "举手之劳");
        add("advancement.arcane_terminus.infinity_gauntlet", "心念一动");
        add("advancement.arcane_terminus.sibyl_leaf", "甘蔗你自由了");
        add("advancement.arcane_terminus.aegis_girdle", "天神庇护");
        add("advancement.arcane_terminus.crystal_matrix_plate", "剖晶成片");
        add("advancement.arcane_terminus.neutron_plate", "一锤定音");
        add("advancement.arcane_terminus.infinity_plate", "此板无尽");
        add("advancement.arcane_terminus.crystal_matrix_gauntlet.desc", "获得水晶矩阵护手");
        add("advancement.arcane_terminus.neutronium_gauntlet.desc", "获得宇宙中子素护手");
        add("advancement.arcane_terminus.infinity_gauntlet.desc", "获得无尽护手");
        add("advancement.arcane_terminus.sibyl_leaf.desc", "获得西比拉之叶");
        add("advancement.arcane_terminus.aegis_girdle.desc", "获得埃癸斯之庇佑");
        add("advancement.arcane_terminus.crystal_matrix_plate.desc", "获得水晶矩阵板");
        add("advancement.arcane_terminus.neutron_plate.desc", "获得中子板");
        add("advancement.arcane_terminus.infinity_plate.desc", "获得无尽板");
        add("advancement.arcane_terminus.akashic_record", "奥术终焉");
        add("advancement.arcane_terminus.akashic_record.desc", "获得阿卡西记录，翻开终焉学的第一页");
        add("advancement.arcane_terminus.writing", "纸笔俱全");
        add("advancement.arcane_terminus.writing.desc", "同时带上西比拉之叶和卡兰与不竭之墨");
        add("advancement.arcane_terminus.lethe_water", "我刚才喝了什么？");
        add("advancement.arcane_terminus.lethe_water.desc", "喝下忘川之水");
        add("advancement.arcane_terminus.extremely_primordial_pearl", "万法归宗");
        add("advancement.arcane_terminus.extremely_primordial_pearl.desc", "获得极元始珍珠");
        add("advancement.arcane_terminus.primordial_stone", "正好两根柱子");
        add("advancement.arcane_terminus.primordial_stone.desc", "获得元始石材，为搭建祭坛做准备");
        add("advancement.arcane_terminus.pulvis_philosophorum", "一撮就够了");
        add("advancement.arcane_terminus.pulvis_philosophorum.desc", "获得可反复使用的贤者之尘");
        add("advancement.arcane_terminus.limit_matrix", "稳操胜券");
        add("advancement.arcane_terminus.limit_matrix.desc", "获得超限矩阵");
        add("advancement.arcane_terminus.limit_infusion_altar", "四柱擎天");
        add("advancement.arcane_terminus.limit_infusion_altar.desc", "向超限矩阵撒上贤者之尘，建成超限注魔祭坛");
        add("advancement.arcane_terminus.origin_jar", "源源不绝");
        add("advancement.arcane_terminus.origin_jar.desc", "获得万物起源之罐");
        add("advancement.arcane_terminus.release", "谁拔了塞子？");
        add("advancement.arcane_terminus.release.desc", "潜行时用法杖解开万物起源之罐的封印，释放虹彩白洞");
        add("advancement.arcane_terminus.spyglass_white_hole", "那是太阳吗？");
        add("advancement.arcane_terminus.spyglass_white_hole.desc", "用望远镜观察虹彩白洞");
        add("advancement.arcane_terminus.halahala_urn", "搅动乳海");
        add("advancement.arcane_terminus.halahala_urn.desc", "放置毒海之翁");
        add("advancement.arcane_terminus.restore_aura", "化浊为清");
        add("advancement.arcane_terminus.restore_aura.desc", "向存有咒波且没有虚空种子的毒海之翁撒入贤者之尘，恢复当地灵气");
        add("advancement.arcane_terminus.neutronium_crucible", "谁在烧水？");
        add("advancement.arcane_terminus.neutronium_crucible.desc", "放置不涸之鼎");
        add("advancement.arcane_terminus.myriad_thaumatorium", "转瞬即成");
        add("advancement.arcane_terminus.myriad_thaumatorium.desc", "用贤者之尘在不涸之鼎上建成万象炼金塔");
        add("advancement.arcane_terminus.erudite_matrix", "过目不忘");
        add("advancement.arcane_terminus.erudite_matrix.desc", "放置一块博学矩阵，用来扩充炼金塔的记忆");
        add("advancement.arcane_terminus.crystal_matrix_jar", "破云");
        add("advancement.arcane_terminus.crystal_matrix_jar.desc", "放置水晶矩阵源质罐");
        add("advancement.arcane_terminus.neutronium_jar", "力拔千钧");
        add("advancement.arcane_terminus.neutronium_jar.desc", "放置中子素源质罐");
        add("advancement.arcane_terminus.infinity_jar", "吞海");
        add("advancement.arcane_terminus.infinity_jar.desc", "放置无尽源质罐");
        add("advancement.arcane_terminus.cosmic_neutronium_essentia_smeltery", "物尽其用");
        add("advancement.arcane_terminus.cosmic_neutronium_essentia_smeltery.desc", "放置宇宙中子素源质冶炼厂");
        add("advancement.arcane_terminus.neutronium_alembic", "井底有星河");
        add("advancement.arcane_terminus.neutronium_alembic.desc", "安放星阱蒸馏器");
        add("advancement.arcane_terminus.nine_realms_furnace", "点火，退后十步");
        add("advancement.arcane_terminus.nine_realms_furnace.desc", "用贤者之尘点燃九界煅炉内的红超巨星");
        add("advancement.arcane_terminus.causality_collapser_pearl", "小心轻放");
        add("advancement.arcane_terminus.causality_collapser_pearl.desc", "获得悖论珍珠");
        add("advancement.arcane_terminus.rift_impact", "正中裂隙");
        add("advancement.arcane_terminus.rift_impact.desc", "用悖论珍珠直接击中咒波裂隙");
        add("advancement.arcane_terminus.rebound", "原物奉还");
        add("advancement.arcane_terminus.rebound.desc", "让虹彩白洞弹回你掷出的悖论珍珠");
        add("advancement.arcane_terminus.collapse", "群星工匠");
        add("advancement.arcane_terminus.collapse.desc", "从九界煅炉的炉口掷入悖论珍珠，击中红超巨星使其坍缩");
        add("advancement.arcane_terminus.spyglass_black_hole", "那是日食吗？");
        add("advancement.arcane_terminus.spyglass_black_hole.desc", "用望远镜观察悖论黑洞");
        add("advancement.arcane_terminus.infinitus_collector", "积少成多");
        add("advancement.arcane_terminus.infinitus_collector.desc", "放置基础无限收集器");
        add("advancement.arcane_terminus.infinitus_crystal", "无限初凝");
        add("advancement.arcane_terminus.infinitus_crystal.desc", "获得一枚无限水晶");
        add("advancement.arcane_terminus.infinitus_collector_compact", "借点魔力");
        add("advancement.arcane_terminus.infinitus_collector_compact.desc", "放置能从灵气节点汲取要素的致密无限收集器");
        add("advancement.arcane_terminus.infinitus_collector_dense", "一份抵十份");
        add("advancement.arcane_terminus.infinitus_collector_dense.desc", "放置精英无限收集器");
        add("advancement.arcane_terminus.infinitus_collector_endless", "只看一眼");
        add("advancement.arcane_terminus.infinitus_collector_endless.desc", "放置只需灵气节点作样本的极限无限收集器");
        add("advancement.arcane_terminus.node_anchor", "我去买几个橘子");
        add("advancement.arcane_terminus.node_anchor.desc", "放置节点锚");
        add("advancement.arcane_terminus.infinity_charger", "涌泉相报");
        add("advancement.arcane_terminus.infinity_charger.desc", "安放涌流充能器");
        add("advancement.arcane_terminus.construction", "大兴土木");
        add("advancement.arcane_terminus.construction.desc", "获得极限框架和极限炼金构材");
        add("advancement.arcane_terminus.crystal_matrix_neutronium_wand", "手持式恒星");
        add("advancement.arcane_terminus.crystal_matrix_neutronium_wand.desc", "获得装有充能水晶矩阵杖端和宇宙中子素杖柄的法杖");
        add("advancement.arcane_terminus.crystal_matrix_wand_cap", "六路通明");
        add("advancement.arcane_terminus.crystal_matrix_wand_cap.desc", "获得充能水晶矩阵杖端");
        add("advancement.arcane_terminus.neutronium_wand_rod", "举重若轻");
        add("advancement.arcane_terminus.neutronium_wand_rod.desc", "获得宇宙中子素杖柄");
        add("advancement.arcane_terminus.infinity_wand_cap", "分毫必省");
        add("advancement.arcane_terminus.infinity_wand_cap.desc", "获得无尽杖端");
        add("advancement.arcane_terminus.infinity_neutronium_wand", "奇术宗师");
        add("advancement.arcane_terminus.infinity_neutronium_wand.desc", "获得装有无尽杖端和宇宙中子素杖柄的法杖");
        add("advancement.arcane_terminus.arcane_singularity_focus", "无尽潜能");
        add("advancement.arcane_terminus.arcane_singularity_focus.desc", "获得奥法奇点核心");
        add("advancement.arcane_terminus.omniseal", "一印百工");
        add("advancement.arcane_terminus.omniseal.desc", "获得可切换十一种差事的超能傀儡印记");
        add("advancement.arcane_terminus.blaze_cube_golem", "炉边小工");
        add("advancement.arcane_terminus.blaze_cube_golem.desc", "获得一只炽骨立方傀儡");
        add("advancement.arcane_terminus.crystal_matrix_golem", "眼明手快");
        add("advancement.arcane_terminus.crystal_matrix_golem.desc", "获得一只水晶矩阵傀儡");
        add("advancement.arcane_terminus.neutron_golem", "小个子，大力气");
        add("advancement.arcane_terminus.neutron_golem.desc", "获得一只中子傀儡");
        add("advancement.arcane_terminus.infinity_golem", "上天入地");
        add("advancement.arcane_terminus.infinity_golem.desc", "获得一只无尽傀儡");
        add("advancement.arcane_terminus.spyglass_infinity_golem", "IM SUPERGOLEM!");
        add("advancement.arcane_terminus.spyglass_infinity_golem.desc", "用望远镜观察一只无尽傀儡");
        add("advancement.arcane_terminus.devourer_chest", "这箱子咬人吗？");
        add("advancement.arcane_terminus.devourer_chest.desc", "放置无尽贪婪之箱");

        add("gui.arcane_terminus.search_formula", "搜索产物或配方ID");
        add("tooltip.arcane_terminus.crystal_matrix_jar", "小有余地");
        add("tooltip.arcane_terminus.neutronium_jar", "一罐抵四罐");
        add("tooltip.arcane_terminus.infinity_jar", "海纳百川");
        add("tooltip.arcane_terminus.crystal_matrix_plate", "薄如蝉翼");
        add("tooltip.arcane_terminus.primordial_stone", "两块成柱");
        add("tooltip.arcane_terminus.limit_matrix", "稳如磐石");
        add("tooltip.arcane_terminus.iridescent_white_hole", "满则溢");
        add("tooltip.arcane_terminus.omniseal.effect", "对空右键切换工种，潜行时反向切换");
        add("tooltip.arcane_terminus.omniseal", "全知全能");
        add("tooltip.arcane_terminus.erudite_matrix", "博闻强记");
        add("tooltip.arcane_terminus.devourer_chest", "别把手伸进去");
        add("tooltip.arcane_terminus.nine_realms_furnace", "九界为炉，星辰为薪");
        add("tooltip.arcane_terminus.myriad_thaumatorium", "炉火纯青");
        add("gui.arcane_terminus.devourer_chest.range", "收取范围：%s×%s×%s（左键扩大）");
        add("gui.arcane_terminus.devourer_chest.off", "自动收取与分拣：关闭");
        add("gui.arcane_terminus.devourer_chest.on", "自动收取与分拣：开启");
        add("message.arcane_terminus.devourer_chest.off", "已关闭无尽贪婪之箱");
        add("message.arcane_terminus.devourer_chest.on", "已激活无尽贪婪之箱");
        add("block.arcane_terminus.devourer_chest", "无尽贪婪之箱");
        add("block.arcane_terminus.erudite_matrix", "博学矩阵");
        add("block.arcane_terminus.nine_realms_furnace", "九界煅炉");
        add("block.arcane_terminus.myriad_thaumatorium", "万象炼金塔");
        add("block.arcane_terminus.myriad_thaumatorium_top", "万象炼金塔");
        add("item.arcane_terminus.crystal_matrix_gauntlet.flavor", "屈指成咒");
        add("item.arcane_terminus.neutronium_gauntlet.flavor", "掌上千钧");
        add("item.arcane_terminus.infinity_gauntlet.flavor", "随心所欲");
        add("item.arcane_terminus.omniseal", "超能傀儡印记");
        add("golem.material.arcane_terminus.blaze_cube", "炽骨立方");
        add("research.arcane_terminus.crystal_matrix_jar.notes",
                "我拆下源质罐的盖子，沿着内圈量了一遍。两块水晶矩阵板刚好够做一个新封口。");
        add("research.arcane_terminus.crystal_matrix_jar.stage_0",
                "换了封口以后，我倒空了好几只罐子，水晶矩阵源质罐里的液面才升到一半。<BR>每只可以盛4000点同种源质。注魔前要先把原来的罐子倒空。");
        add("research.arcane_terminus.neutronium_jar.notes",
                "冶炼厂里的源质还没抽完，架子上的水晶矩阵源质罐就全满了。架子上哪还有地方再摆一排罐子？");
        add("research.arcane_terminus.neutronium_jar.stage_0",
                "我先倒空水晶矩阵源质罐，用中子板加固封口，再把过滤管换成缓冲管。<BR>改装后的中子素源质罐能装16000点同种源质。我把架子上四只罐子里的存货都倒了进去，刚好装满。");
        add("research.arcane_terminus.infinity_jar.notes",
                "我照着无尽板的厚度，算了算罐内还剩多少地方。算到一半才发觉，拿尺子量这东西恐怕没什么用。");
        add("research.arcane_terminus.infinity_jar.stage_0",
                "我把空的中子素源质罐放在超限矩阵下，用无尽板、无尽催化剂和极限炼金构材给它注魔。<BR>做出的无尽源质罐能装两亿五千六百万点源质。不同种类的源质还得分开装。");
        add("research.arcane_terminus.blaze_cube_golem.title", "炽骨立方傀儡");
        add("golem.material.text.arcane_terminus.blaze_cube", "免疫火焰，能踏岩浆而行。给炉子送料后，熔炼速度提高至20倍，持续60秒。");
        add("golem.material.arcane_terminus.crystal_matrix", "水晶矩阵");
        add("research.arcane_terminus.crystal_matrix_golem.title", "水晶矩阵傀儡");
        add("golem.material.text.arcane_terminus.crystal_matrix", "心灵手巧，目力过人，适合田间作业。");
        add("golem.material.arcane_terminus.neutron", "中子");
        add("research.arcane_terminus.neutron_golem.title", "中子傀儡");
        add("golem.material.text.arcane_terminus.neutron", "沉重结实，能采掘，也能搬运两叠货物。");
        add("golem.material.arcane_terminus.infinity", "无尽");
        add("research.arcane_terminus.infinity_golem.title", "无尽傀儡");
        add("golem.material.text.arcane_terminus.infinity", "擅长采掘、搬运和战斗，能自行修复。");

        add("gui.arcane_terminus.collapse", "九界煅炉·黑洞态");
        add("gui.arcane_terminus.collection", "无限水晶收集");
        add("gui.arcane_terminus.limit_matrix_infusion", "超限注魔");
        add("jei.arcane_terminus.primordial_infusion_pillar",
                "在奥术基座的四个斜角各叠两块元始石材。基座上方留一格，再放超限矩阵。对着矩阵撒上贤者之尘，八块石材就会化为四根柱子。");
        add("jei.arcane_terminus.iridescent_white_hole",
                "请在远离建筑的空地上操作。\n手持法杖，潜行右击万物起源之罐。\n罐子会爆炸，释放大量咒波，\n并在原地留下一枚虹彩白洞。\n\n在白洞正下方放置红石块，\n放大的白洞便会悬在原位上方。\n斥力仍从原处发出。离它九格以内，掷出去的东西会迎面弹回来。再往外九格，走近时只能感到一点阻力。\n\n穿齐无尽套装便可以靠近它。无尽傀儡也能自由出入。");
        add("gui.arcane_terminus.vis_cost", "环境灵气 × %s");
        add("gui.arcane_terminus.node_cost", "节点要素 × %s");
        add("gui.arcane_terminus.node_imprint", "只需节点印记");
        add("itemGroup." + ArcaneTerminus.MODID, "奥术终焉");
        jade();

        addConfiguration("white_hole_scale", "虹彩白洞放大倍率");
        addConfiguration("white_hole_scale.tooltip", "仅影响正下方有红石块的白洞。默认8倍，可设为1至128倍。保存后立即应用到你放置的所有白洞，其他玩家也能看到。");
        addConfiguration("white_hole_clearance", "虹彩白洞悬空高度");
        addConfiguration("white_hole_clearance.tooltip", "正下方有红石块时，方块顶面到白洞外壳底边的距离。默认16格，可设为0至256格。保存后立即应用到你放置的所有白洞，其他玩家也能看到。");
        addConfiguration("white_hole_view_chunks", "虹彩白洞可视距离");
        addConfiguration("white_hole_view_chunks.tooltip", "以白洞所在区块为中心，默认16区块，可设为1至32区块。只显示已加载的白洞。");
        addConfiguration("white_hole_halo", "虹彩白洞光晕");
        addConfiguration("white_hole_halo.tooltip", "显示白洞自身的光晕。默认开启，保存后立即生效。");
        addConfiguration("white_hole_light", "虹彩白洞方块表面光照");
        addConfiguration("white_hole_light.tooltip", "照亮普通大小的白洞附近的方块表面，仅影响画面。默认关闭，保存后立即生效。");
        addConfiguration("infer_external_aspects", "推断其他模组的要素");
        addConfiguration("infer_external_aspects.tooltip", "根据物品用途、配方推导的要素总量和种类，为部分物品补充1至8点时空或宇宙，优先采用已有映射。默认关闭，重启服务端或重新进入单人世界后生效。");
        addConfiguration("origin_jar_explosion_power", "万物起源之罐爆炸威力");
        addConfiguration("origin_jar_explosion_power.tooltip", "罐子爆炸时的初始威力。默认16，可设为1至64。");
        addConfiguration("origin_jar_blast_radius", "万物起源之罐爆炸半径");
        addConfiguration("origin_jar_blast_radius.tooltip", "爆炸破坏方块的基础半径。默认96格，可设为16至256格。");
        addConfiguration("origin_jar_blast_fringe", "万物起源之罐爆炸边缘宽度");
        addConfiguration("origin_jar_blast_fringe.tooltip", "爆炸边缘在基础半径外最多延伸的距离。默认32格，可设为0至128格。");
        addConfiguration("origin_jar_entity_damage", "万物起源之罐爆炸伤害");
        addConfiguration("origin_jar_entity_damage.tooltip", "爆炸对实体造成的伤害。默认1亿点，可设为1至1万亿点。");
        addConfiguration("origin_jar_respect_claims", "万物起源之罐领地保护");
        addConfiguration("origin_jar_respect_claims.tooltip", "爆炸时跳过已认领的区块。默认开启。");
        addConfiguration("node_anchor_bubble", "节点锚气泡");
        addConfiguration("node_anchor_bubble.tooltip", "在被锚定的节点周围绘制气泡。默认开启。");
        addConfiguration("collector_speed", "无限收集器速度（%）");
        addConfiguration("collector_speed.tooltip", "所有等级的基础速度百分比，保留节点加成。默认100%，可设为10至1600%。保存后立即生效。");
        addConfiguration("collector_vis", "基础收集器灵气消耗");
        addConfiguration("collector_vis.tooltip", "每颗无限水晶消耗的当地灵气。默认100点，可设为1至1000点。下一颗水晶开始生效。");
        addConfiguration("compact_node_cost", "致密收集器节点消耗");
        addConfiguration("compact_node_cost.tooltip", "每颗无限水晶消耗的节点要素总量。默认100点，可设为1至1000点。下一颗水晶开始生效。");
        addConfiguration("dense_node_cost", "精英收集器节点消耗");
        addConfiguration("dense_node_cost.tooltip", "每颗无限水晶消耗的节点要素总量。默认10点，可设为1至1000点。下一颗水晶开始生效。");
        addConfiguration("urn_interval", "毒海之翁工作间隔");
        addConfiguration("urn_interval.tooltip", "相邻两次吸收咒波的间隔。默认5游戏刻，可设为1至200游戏刻。保存后立即生效。");
        addConfiguration("urn_flux_per_seed", "每颗虚空种子所需咒波");
        addConfiguration("urn_flux_per_seed.tooltip", "产出一颗虚空种子所需的咒波。默认50点，可设为1至550点。保存后立即生效。");
        addConfiguration("urn_range", "毒海之翁范围");
        addConfiguration("urn_range.tooltip", "以瓮所在区块为中心的最大范围。默认向外8个区块，可设为1至32个区块，实际范围不会超过服务器模拟距离。保存后立即生效。");
        addConfiguration("smeltery_batch", "冶炼厂处理速度");
        addConfiguration("smeltery_batch.tooltip", "每游戏刻最多冶炼的物品数。默认99件，可设为1至99件。保存后立即生效。");
        addConfiguration("smeltery_transfer", "冶炼厂输出速度");
        addConfiguration("smeltery_transfer.tooltip", "每个出口每游戏刻主动送出的源质上限，不影响蒸馏器自行抽取。默认1点，可设为1至64点。保存后立即生效。");
        addConfiguration("use_arcane_terminus_recipes", "无尽贪婪配方（预留）");
        addConfiguration("use_arcane_terminus_recipes.tooltip", "保留旧配置。当前版本没有可切换的无尽贪婪配方。");

        add("aspect.arcane_terminus.spatiotempus", "时空");
        add("aspect.arcane_terminus.spatiotempus.desc", "空间，时间，距离，延续");
        add("aspect.arcane_terminus.spatiotempus.help", "虚空中的运动。");
        add("aspect.arcane_terminus.cosmos", "宇宙");
        add("aspect.arcane_terminus.cosmos.desc", "星辰，星系，天穹");
        add("aspect.arcane_terminus.cosmos.help", "星光遍及时空。");
        add("aspect.arcane_terminus.infinitas", "无限");
        add("aspect.arcane_terminus.infinitas.desc", "无穷，无尽，无边界");
        add("aspect.arcane_terminus.infinitas.help", "永无止境");
        add("aspect.arcane_terminus.terminus", "终结");
        add("aspect.arcane_terminus.terminus.desc", "终点，界限，终焉");
        add("aspect.arcane_terminus.terminus.help", "虚空与无限的终点。");

        addItem(ATItems.EXTREMELY_PRIMORDIAL_PEARL, "极元始珍珠");
        addItem(ATItems.AKASHIC_RECORDS, "阿卡西记录");
        addItem(ATItems.CRYSTAL_MATRIX_WAND_CAP, "充能水晶矩阵杖端");
        addItem(ATItems.INFINITY_WAND_CAP, "无尽杖端");
        add("item.arcane_terminus.infinity_neutronium_wand", "无尽杖端中子态素法杖");
        add("wand.thaumaturge.cap.infinity", "无尽");
        addTooltip("infinity_wand_cap", "百取其一");
        add("tooltip.arcane_terminus.crystal_matrix_neutronium_wand", "一分魔力，五分用处");
        add("tooltip.arcane_terminus.inter_crystal_matrix_wand_cap", "六道晶纹，尚待充能");
        addTooltip("infinity_neutronium_wand", "取之不尽，用之不竭");
        addItem(ATItems.INTER_CRYSTAL_MATRIX_WAND_CAP, "惰性水晶矩阵杖端");
        addItem(ATItems.NEUTRONIUM_WAND_ROD, "宇宙中子素杖柄");
        addItem(ATItems.ARCANE_SINGULARITY_FOCUS, "奥法奇点核心");
        addItem(ATItems.INFINITY_SCRIBING_TOOLS, "卡兰与不竭之墨");
        addItem(ATItems.CAUSALITY_COLLAPSER_PEARL, "悖论珍珠");
        addItem(ATItems.CRYSTAL_MATRIX_PLATE, "水晶矩阵板");
        addItem(ATItems.NEUTRON_PLATE, "中子板");
        addItem(ATItems.INFINITY_PLATE, "无尽板");
        addItem(ATItems.INFINITUS_CRYSTAL, "无限水晶");
        addItem(ATItems.PULVIS_PHILOSOPHORUM, "贤者之尘");
        addTooltip("pulvis_philosophorum", "一尘万化");
        addItem(ATItems.SIBYL_LEAF, "西比拉之叶");
        addItem(ATItems.AEGIS_GIRDLE, "埃癸斯之庇佑");
        addItem(ATItems.LETHE_WATER, "忘川之水");
        addBlock(ATBlocks.HALAHALA_URN, "毒海之翁");
        addTooltip("sibyl_leaf", "一叶可裁千页纸");
        addTooltip("aegis_girdle", "旧盾方碎，新盾已成");
        addTooltip("lethe_water", "一饮忘忧");
        addTooltip("halahala_urn", "乳海之毒");
        addTooltip("neutronium_crucible", "水长沸，鼎不涸");

        addBlock(ATBlocks.LIMIT_ALCHEMICAL_CONSTRUCT, "极限炼金构材");
        addBlock(ATBlocks.LIMIT_FRAME, "极限框架");
        addBlock(ATBlocks.NEUTRONIUM_CRUCIBLE, "不涸之鼎");
        addBlock(ATBlocks.PRIMORDIAL_INFUSION_PILLAR, "元始注魔柱");
        addBlock(ATBlocks.NEUTRONIUM_ALEMBIC, "星阱蒸馏器");
        addBlock(ATBlocks.LIMIT_MATRIX, "超限矩阵");
        addBlock(ATBlocks.PRIMORDIAL_STONE, "元始石材");
        addBlock(ATBlocks.INFINITY_CHARGER, "涌流充能器");
        addBlock(ATBlocks.COSMIC_NEUTRONIUM_ESSENTIA_SMELTERY, "宇宙中子素源质冶炼厂");
        addBlock(ATBlocks.NODE_ANCHOR, "节点锚");
        add("item.arcane_terminus.crystal_matrix_gauntlet", "水晶矩阵护手");
        add("item.arcane_terminus.neutronium_gauntlet", "宇宙中子素护手");
        add("item.arcane_terminus.infinity_gauntlet", "无尽护手");
        addBlock(ATBlocks.CRYSTAL_MATRIX_JAR, "水晶矩阵源质罐");
        addBlock(ATBlocks.NEUTRONIUM_JAR, "中子素源质罐");
        addBlock(ATBlocks.INFINITY_JAR, "无尽源质罐");
        add("tooltip.arcane_terminus.jar_amount", "源质 %1$s / %2$s");
        addBlock(ATBlocks.ORIGIN_JAR, "万物起源之罐");
        addBlock(ATBlocks.IRIDESCENT_WHITE_HOLE, "虹彩白洞");
        addBlock(ATBlocks.INFINITUS_COLLECTOR, "基础无限收集器");
        addBlock(ATBlocks.INFINITUS_COLLECTOR_COMPACT, "致密无限收集器");
        addBlock(ATBlocks.INFINITUS_COLLECTOR_DENSE, "精英无限收集器");
        addBlock(ATBlocks.INFINITUS_COLLECTOR_ENDLESS, "极限无限收集器");

        addEntityType(ATEntities.CAUSALITY_COLLAPSER_PEARL, "悖论珍珠");
        addEntityType(ATEntities.PARADOX_BLACK_HOLE, "悖论黑洞");

        addTooltip("extremely_primordial_pearl", "世界的本源");
        addTooltip("akashic_record", "知识的重量");
        addTooltip("infinity_scribing_tools", "笔底有长河");
        addTooltip("crystal_matrix_wand_cap", "六脉分流");
        addTooltip("neutronium_wand_rod", "手持式黑洞");
        addTooltip("arcane_singularity_focus", "不宜口服");
        addTooltip("causality_collapser_pearl", "记得带墨镜");
        addTooltip("infinity_charger", "滴水之恩");
        addTooltip("neutronium_alembic", "星河凝作一滴露");
        addTooltip("cosmic_neutronium_essentia_smeltery", "物尽其用");
        addTooltip("node_anchor", "你在此处不要走动");
        addTooltip("origin_jar", "诸法之本，万源之始");
        addTooltip("neutron_plate", "一板一眼");
        addTooltip("infinity_plate", "不是无敌版");
        addTooltip("limit_alchemical_construct", "贤者之材");
        addTooltip("limit_frame", "条条框框");
        addTooltip("infinitus_crystal", "方寸藏无穷");
        addTooltip("infinitus_collector", "积微成晶");

        add("research_category.arcane_terminus.arcane_terminus", "终焉学");

        addResearch("akashic_record", "阿卡西记录",
                "我读《血腥仪式》时，经常要停下来猜作者的意思。有几处我最想弄明白的地方，他只画了一个要素符号。" +
                        "<BR>据说阿卡西记录里能查到一个人一生的见闻。我手里有这本书和一根岩精法杖，或许能借它们查到原主对这些要素的理解。",
                "我用无尽催化剂把一小段阿卡西记录抄到了纸上。读完以后，我翻回《血腥仪式》里做了记号的那几页，终于看懂了那些符号。连以前没见过的要素，我也能认出来了。" +
                        "<BR>每份阿卡西记录只能读一次。读完后，除了下页画出的四种要素，其他每种要素都能获得999点研究点数。");

        addResearch("what_is_infinity", "何为无限",
                "阿卡西记录里有四个要素只画了符号。我把移动和虚空的符号描在两张纸上，叠起来一看，正好和第一个符号重合。" +
                        "<BR>我打算先在研究台上试试这个组合，再看看它跟另外三个符号有什么关系。",
                "一件东西在虚空中移动，我可以量出它走了多远，也可以记下它花了多长时间。我给移动和虚空合成的要素起名叫时空。把光加入时空，我得到了宇宙。" +
                        "<BR>我一直在想，宇宙还缺什么才能算得上无限？今晚抬头看见满月，我忽然想到，只要月亮一直按这个周期变化下去，往后的满月就永远数不完。" +
                        "<BR>我试着把秩序加入宇宙，得到了无限。最后一个符号也解开了。无限和虚空合成了终结。我还没想明白其中的原因。<BR>我在凋灵玫瑰、回响碎片和虚空金属里都找到了终结，普通奇点里也有一些。");

        addResearch("pulvis_philosophorum", "贤者之尘",
                "我想用无尽催化剂让世界盐可以反复使用。第一次嬗变结束后，我在工作台上连一粒盐都没找到。下次先用琥珀把盐粒裹起来试试。",
                "我把裹着世界盐的琥珀磨成细粉，做出了贤者之尘。" +
                        "<BR>需要世界盐的嬗变都可以用贤者之尘完成。我拿同一撮粉末试了好几次，每次都能接着用。");

        addResearch("extremely_primordial_pearl", "极元始珍珠",
                "一颗元始珍珠用到只剩碎片时，我还能看见里面的要素不断分解，又重新组合。我想把几颗珍珠放在一起，看看它们能不能互相补充损耗的要素。" +
                        "<BR>做这个实验得先凑齐八颗完好无损的元始珍珠。",
                "我把一颗元始珍珠放在祭坛中央，用另外七颗给它注魔。做出来的极元始珍珠大小没变，里面的要素变化得快多了。" +
                        "<BR>我透过魔导透镜盯着其中一种要素。它刚在一处耗尽，就在另一处聚了起来。我想把这种要素单独引出来，看看它能补充得多快。");

        add("research.arcane_terminus.primordial_stone.notes",
                "我拿走极元始珍珠后，垫在下面的奥术石材里还留着魔力。过了很久，我把石头翻过来，连底面都能测到魔力。");
        add("research.arcane_terminus.primordial_stone.stage_0",
                "我在奥术工作台中央放了一颗极元始珍珠，周围摆上八块奥术石材，一次做出了四块元始石材。每次需要六种元始要素结晶各64枚，基础魔力消耗为500点。" +
                        "<BR>极元始珍珠用过还能取回。再做一次，就够我把注魔祭坛的四根柱子都换掉了。");

        add("research.arcane_terminus.limit_matrix.notes",
                "我给祭坛接上几罐源质，发现注魔时各个罐子的液面下降得有快有慢。一次用的源质越多，祭坛就越容易失稳。" +
                        "<BR>我打算给符文矩阵嵌上四枚无限水晶，每枚连到一个角上的元始石材柱，看看这样能不能让魔力分布得更均匀。");
        add("research.arcane_terminus.limit_matrix.stage_0",
                "我先在原来的注魔祭坛上做出了超限矩阵。搭新祭坛时，把奥术基座放在中央，往上空一格，再放超限矩阵。基座的四个斜角各用两块元始石材叠成一根柱子。" +
                        "<BR>把贤者之尘撒在超限矩阵上。等四根柱子变成元始注魔柱，就可以用法杖激活祭坛了。" +
                        "<BR>新祭坛很快就能完成注魔，整个过程都很稳定。普通注魔配方可以照常使用，书里标着超限注魔的配方只能在这里完成。");

        add("research.arcane_terminus.scan_item", "用魔导透镜扫描%s");
        add("research.arcane_terminus.infinitus_collector.notes",
                "我只需要一点无限源质，实在舍不得拿无尽催化剂去冶炼。我打算改装基础中子态素收集器，让附近的灵气流过极元始珍珠，看看能不能结出无限水晶。");
        addResearch("infinitus_collector", "无限收集器",
                "基础无限收集器每结出一枚无限水晶，通常要消耗所在区块的100点灵气。灵气不足时，收集器会暂停工作，等灵气恢复后再继续结晶。" +
                        "<BR>同一区块里的几台基础无限收集器会争用灵气，最好隔开些。" +
                        "<BR>制作极限框架要用到中子板。这里也记下了这两种材料的做法。");

        add("research.arcane_terminus.infinitus_collector_compact.notes",
                "等区块里的灵气恢复要花很长时间。我想用水晶矩阵把收集器接到灵气节点上，直接从节点里抽取要素。");
        add("research.arcane_terminus.infinitus_collector_compact.stage_0",
                "致密无限收集器上方要留空。它最多能同时从五格内的三个灵气节点抽取要素，每结出一枚无限水晶通常要消耗总计100点要素。节点锚保护的节点无法供给要素。" +
                        "<BR>我试了几个不同的节点，发现节点里的要素种类越多，结晶速度就越快。" +
                        "<LINE>改造收集器时用到的极限炼金构材很适合输送源质。我把做法也记在这里，每次能做出两件。");

        add("research.arcane_terminus.infinitus_collector_dense.notes",
                "我拆开致密无限收集器，在水晶矩阵内壁上发现了一层细小的结晶。刮下来的碎屑凑不齐一枚无限水晶，结晶时消耗的要素就这么浪费了。");
        add("research.arcane_terminus.infinitus_collector_dense.stage_0",
                "用无尽之块改造了内壁以后，精英无限收集器每结出一枚无限水晶，通常只需10点要素。" +
                        "<BR>收集器上方要留空。它最多能使用五格内的三个灵气节点，会跳过受节点锚保护的节点。节点里的要素种类越多，结晶越快。");

        add("research.arcane_terminus.infinitus_collector_endless.notes",
                "我想试试能不能用虹彩白洞的推力把无限水晶压出来。先在收集器旁边放一个灵气节点，让收集器记下结晶时要素的排列方式。");
        add("research.arcane_terminus.infinitus_collector_endless.stage_0",
                "第一次启动极限无限收集器时，要在两格内放一个没有节点锚保护的灵气节点。收集器记下要素的排列方式后，就可以移走节点了。" +
                        "<BR>我把节点搬走后，收集器一直在结晶。附近节点里的要素和区块里的灵气都没减少。");

        addResearch("sibyl_leaf", "西比拉之叶",
                "我从水银花的叶子上剥下薄薄一层，没过多久，剥过的地方就长好了。橡树的叶子宽一些，要是也能这样生长，我就有纸做研究了。",
                "从西比拉之叶上可以一层层地揭下纸来，新长出来的一层和原先一样结实。" +
                        "<BR>做研究时，带着西比拉之叶就能代替纸张。需要单独取纸时，把叶子放进空的合成格，每次能取一张。用完还能把叶子拿回来。");

        addResearch("qalam", "卡兰与不竭之墨",
                "我在西比拉之叶上写了几个字，趁墨还没干就把纸揭了下来。新长出的一层上还看得出字迹。我想试试用极元始珍珠让叶脉多留住一些墨水。",
                "我把一小片这样的叶子卷进笔管。笔尖每用去一滴墨，叶脉里就会渗出一滴补上。" +
                        "<BR>往后做研究，用卡兰与不竭之墨代替笔与墨，就不用再添墨了。");

        add("research.arcane_terminus.aegis_girdle.notes",
                "我施法时经常得腾出一只手来拿盾。精致腰带上有足够的地方绣护盾符文，我想把地核磐石之盾的防护效果转到腰带上。");
        add("research.arcane_terminus.aegis_girdle.stage_0",
                "系上埃癸斯之庇佑后，我多了500点符文护盾。" +
                        "<BR>我留着最后一点护盾等了很久，数值一直没变。直到下一击把护盾打空，极元始珍珠才立刻把护盾补满。");

        add("research.arcane_terminus.lethe_water.notes",
                "用过祛邪肥皂后，我身上还留着一部分扭曲。泡在加了净化浴盐的水里能安静一阵，药效一过，我又听见了那些声音。" +
                        "<BR>回响碎片能保存声音。我能不能把脑子里的声音引到碎片里去？");
        add("research.arcane_terminus.lethe_water.stage_0",
                "我犹豫了好久才肯喝下忘川之水。为防万一，喝以前我把这本书从头到尾抄了一遍。" +
                        "<BR>喝完以后，连永久扭曲都消失了。我翻了几页抄本，里面的研究还记得清清楚楚。");

        add("research.arcane_terminus.crystal_matrix_plate.notes",
                "水晶矩阵锭里的结晶排得很整齐。顺着纹理切成薄片，应该能弯成杖端的形状。");
        add("research.arcane_terminus.crystal_matrix_plate.stage_0",
                "把三块水晶矩阵锭排成一行，能做出三块水晶矩阵板。我试着弯了弯切下来的边角料，薄片不容易断，正好可以拿来做罐口的衬里。");

        add("research.arcane_terminus.infinity_plate.notes",
                "上次把中子锭锤成薄板，我的手腕疼了好几天。我想用压制水晶矩阵板的方法试试中子锭和无尽之锭。");
        add("research.arcane_terminus.infinity_plate.stage_0",
                "把三块中子锭或三块无尽之锭排成一行，就能压出三块对应的中子板或无尽板。压出来的板材厚薄均匀，做杖端和罐盖时省了不少打磨的工夫。");

        add("research.arcane_terminus.crystal_matrix_gauntlet.notes",
                "引导法术时，我能感觉到指尖随着魔力的流动轻轻跳动。两次跳动之间总有一小段空隙。用充能水晶矩阵杖端的材料来做指套，能把这段空隙缩短多少呢？");
        add("research.arcane_terminus.crystal_matrix_gauntlet.stage_0",
                "我找出备用的充能虚空金属指套、同材质的核心座和银树魔力回路镶片，分别给它们注魔。最后装配时，中央基座上的法师护手也得装好一套这样的虚空金属配件和银树镶片。<BR>我换回常用的核心试了试。过去只够施法一次的魔力，现在够用十六次，法术威力也提高到了十六倍。我记下指尖每次跳动的时间，算出间隔缩短到了原来的八分之一。蓄力和冷却时间也都缩短到了八分之一。");

        add("research.arcane_terminus.neutronium_gauntlet.notes",
                "我照着宇宙中子素杖柄的尺寸画了张草图。把杖柄贴在小臂上一比划，手腕稍微一弯，杖柄的一头就顶住了手背。看来得在注魔时把它拆开。");
        add("research.arcane_terminus.neutronium_gauntlet.stage_0",
                "我用中子板和无限水晶给水晶矩阵护手的配件逐件注魔。装配时，我把杖柄放在旁边的基座上。仪式结束后，杖柄两端的极元始珍珠嵌在了腕口两侧，原来装好的核心还留在核心座里。<BR>用同一个核心测试，宇宙中子素护手的魔力消耗是普通护手的六十四分之一，法术威力是六十四倍。蓄力时间、冷却时间和持续引导时的施法间隔都缩短到了三十二分之一。");

        add("research.arcane_terminus.infinity_gauntlet.notes",
                "腕口那两颗极元始珍珠之间还空着一小块地方，刚好能嵌进一枚无尽杖端。这样接好以后，核心能直接从杖端取得施法所需的全部魔力吗？");
        add("research.arcane_terminus.infinity_gauntlet.stage_0",
                "我在普通注魔祭坛上做好了无尽护手的配件。最后一步装配要用超限矩阵，中央基座上放宇宙中子素护手。<BR>我挑了个最费魔力的核心，持续引导了好一会儿。护手里储存的魔力一点也没少。<BR>无尽护手施法完全不消耗魔力，法术威力是普通护手的二百五十六倍。蓄力和冷却各需要一刻，持续引导时每刻都能施法。");

        add("research.arcane_terminus.crystal_matrix_wand_cap.notes",
                "装上充能虚空杖端后，施法消耗的魔力降到了原来的五分之四。我想沿着水晶矩阵板上的晶纹，把六种元始魔力分开引到杖尖，看看还能省下多少魔力。");
        add("research.arcane_terminus.crystal_matrix_wand_cap.stage_0",
                "我给惰性水晶矩阵杖端刻出了六道独立的晶纹。灌入魔力时，只有最先接触到魔力的那道晶纹亮了起来。" +
                        "<BR>注魔时还得添上元始魔力和无限水晶，给六道晶纹同时充能。");
        add("research.arcane_terminus.crystal_matrix_wand_cap.stage_1",
                "装上充能水晶矩阵杖端以后，施展同一道法术只需原来五分之一的魔力。");

        add("research.arcane_terminus.neutronium_wand_rod.notes",
                "元始杖芯能储存很多魔力，拿来做法杖有点太长了。我想把它截短一段，外面包上致密的宇宙中子素，看看还能存下多少魔力。");
        add("research.arcane_terminus.neutronium_wand_rod.stage_0",
                "我在元始杖芯两端各嵌了一颗极元始珍珠，再用宇宙中子素包住杖身。做好的宇宙中子素杖柄能储存六种元始魔力，每种9999999点。");

        add("research.arcane_terminus.infinity_wand_cap.notes",
                "充能水晶矩阵杖端的晶纹之间还有不少空隙。我打算在外面裹一层无尽板，再用永恒奇点把漏出去的魔力引回杖柄。");
        add("research.arcane_terminus.infinity_wand_cap.stage_0",
                "我把无尽杖端装在普通杖柄上试了试。施法只消耗原来百分之一的魔力。" +
                        "<BR>还有少许魔力没能收回来。我拆下杖端看了看，损耗似乎出在杖柄和杖端相接的地方。");

        add("research.arcane_terminus.crystal_matrix_neutronium_wand.title",
                "水晶矩阵中子素法杖");
        add("research.arcane_terminus.crystal_matrix_neutronium_wand.notes",
                "宇宙中子素杖柄两端的极元始珍珠恰好露出了一小截，只需把充能水晶矩阵杖端的晶纹对准它们就行了。");
        add("research.arcane_terminus.crystal_matrix_neutronium_wand.stage_0",
                "在奥术工作台正中放上宇宙中子素杖柄，左下角和右上角各放一枚充能水晶矩阵杖端。这样装配的水晶矩阵中子素法杖，施法只需原来五分之一的魔力。" +
                        "<BR>这根法杖相当沉，握在主手时有50点基础攻击伤害。");
        add("research.arcane_terminus.infinity_neutronium_wand.notes",
                "宇宙中子素杖柄两端各有一颗极元始珍珠。把无尽杖端直接套在珍珠上，应该就能补上接缝处损失的那点魔力了。");
        add("research.arcane_terminus.infinity_neutronium_wand.stage_0",
                "给宇宙中子素杖柄配上一对无尽杖端，我终于有了一根不必再充能的法杖。无尽杖端中子态素法杖能无限供给六种元始魔力。" +
                        "<BR>握在主手时，这根法杖的基础攻击伤害足有1000点。");

        add("research.arcane_terminus.arcane_singularity_focus.notes",
                "我在空白大师核心上试着多刻了几道符印，刻到一半才发现，剩下的地方已经不够把它们连起来了。" +
                        "<BR>悖论物质能让周围的空间弯曲。我想用它把符印分层刻在核心里。");
        add("research.arcane_terminus.arcane_singularity_focus.stage_0",
                "我在空白大师核心四周各嵌了一颗终望珍珠，再用极元始珍珠接通各层符印。给奥法奇点核心镶刻法术时，照常使用核心镶饰台。它能容纳的法术复杂度是空白大师核心的256倍。");

        add("research.arcane_terminus.halahala_urn.notes",
                "天域花已经把地上的腐化清理干净了，灵气里的咒波还在积累。最近我忙着炼金，咒波凝结器已经跟不上了。" +
                        "<BR>我注意到一件怪事。咒波最浓的地方，虚空种子长得最好。");
        add("research.arcane_terminus.halahala_urn.stage_0",
                "我试着把收集来的咒波喂给一颗虚空种子，没过多久就又得了一颗。这样一来，多余的咒波也有了用处。" +
                        "<BR>要把四周的咒波都收进来，我打算先做一块创造咒波海绵，再用它给空的远海鲸吞之桶注魔。");
        add("research.arcane_terminus.halahala_urn.stage_1",
                "用法杖右击毒海之翁就能唤醒它。想让它休眠，可以在潜行时用法杖右击它。它会清理半径八个区块内的腐化，范围最远到模拟距离。受感染的生物会恢复健康，腐化产生的怪物也会被清除。" +
                        "<BR>我测了几个区块的咒波浓度。通常每个区块每5刻最多能吸走250点咒波，折合每秒1000点。挖起毒海之翁时，里面存下的咒波也能带走。" +
                        "<LINE>先放一颗虚空种子进去，通常每消耗50点咒波就能长出一颗新种子。潜行时空手右击可以取回最初放进去的种子。" +
                        "<BR>取出虚空种子后，往瓮里撒些贤者之尘就能把存下的咒波转化成灵气。灵气会先补满以瓮所在区块为中心的5×5个区块，再向外扩散。");

        add("research.arcane_terminus.cosmic_neutronium_essentia_smeltery.notes",
                "我算过几次，虚空源质冶炼厂每次都会损失一部分要素。照这个损耗，我实在舍不得把元始珍珠放进去。" +
                        "<BR>我想拆开致密中子态素收集器和致密中子态素压缩机，看看它们是怎样收集那些细小微粒的。");
        add("research.arcane_terminus.cosmic_neutronium_essentia_smeltery.stage_0",
                "换上宇宙中子素做的炉膛后，我终于收齐了原料里的源质。没过多久，源质就堵在了出口。我得给炉膛多开几个出口，分别接上极限炼金构材。");
        add("research.arcane_terminus.cosmic_neutronium_essentia_smeltery.stage_1",
                "宇宙中子素源质冶炼厂不用加燃料，就能把原料里的要素全部提取成源质。" +
                        "<BR>我试着往炉里放了几组原料。炉膛每刻最多能分解99件，每个出口每刻只能送出1点源质。要分开收集几种源质，最好把各个出口都接上。");

        add("research.arcane_terminus.neutronium_alembic.notes",
                "我给奥术蒸馏器接了一个源质库。管道送得慢了些，源质全堵在蒸馏器里，源质库还空着大半。我打算直接用宇宙中子素给蒸馏器做个内胆。");
        add("research.arcane_terminus.neutronium_alembic.stage_0",
                "星阱蒸馏器能装二十一亿多点源质。第一滴源质落进去以后，它就只肯接收这一种了。" +
                        "<BR>注魔祭坛可以直接从星阱蒸馏器里抽取源质。我还发现，摆在二十四格内的源质罐不用接管道也能收到源质。蒸馏器会先找装有同种源质的罐子，装满后再找贴着对应标签的空罐。实在找不到地方装，才会用上没贴标签的空罐。");

        add("research.arcane_terminus.neutronium_crucible.notes",
                "给坩埚添水的事早就可以交给无尽之瓮了。可每添一次冷水，总得等上好一会儿才能接着炼制。我想把两只无尽之瓮嵌进鼎壁，在水流进来以前就把它烧开。");
        add("research.arcane_terminus.neutronium_crucible.stage_0",
                "我把不涸之鼎搬到屋外，底下没生火，里面的水一直开着。摆好就能开始炼制。" +
                        "<BR>挖起不涸之鼎时，里面剩下的要素也会保留下来。想清空它，潜行时空手右击就行，清空时不会产生咒波。");

        add("research.arcane_terminus.node_anchor.notes",
                "节点稳定器能防止附近的灵气节点互相吞噬。我试着用法杖从一个很虚弱的节点抽取魔力，居然还能抽出来。看来得把这条通路也封住。");
        add("research.arcane_terminus.node_anchor.stage_0",
                "把磁石嵌入高级节点稳定器以后，我用法杖再也引不出一丝魔力了。倒是灵气节点本身起了些变化，和用节点换能器给它充能时很相似。我得让它多运转一会儿。");
        add("research.arcane_terminus.node_anchor.stage_1",
                "把节点锚紧贴在灵气节点的正上方或正下方，法杖就没法直接从节点里抽取魔力了。无限收集器也会跳过它。我试过一个已经凋零的节点，大约50秒后，它也变成了纯洁、明亮的充能节点。<BR>拆节点锚之前，先接上红石信号让它停下来，等节点安全退出充能状态。撤掉信号就能重新充能。如果直接拆掉最后一个还在运转的节点锚，充能节点可能会震荡、凋零，甚至爆炸。");

        add("research.arcane_terminus.infinity_charger.notes",
                "为了做几件特别费魔力的东西，我已经搬了两次奥术工作台。原来的充能器只能用到附近的灵气。我想用无限水晶把远处的灵气引过来，顺便试试附近的充能节点能不能派上用场。");
        add("research.arcane_terminus.infinity_charger.stage_0",
                "我把涌流充能器装在奥术工作台正上方，试着做了一件平时魔力不够用的东西。做好以后，附近的灵气一点也没少。装在核心镶饰台正上方也有效。" +
                        "<BR>我换了几个地方测量，算出单次制作的魔力上限大约是附近灵气总量的2.718倍。要算出准确的数值，先以我所在的区块为中心，把模拟距离内已加载区块的灵气加起来，乘以自然常数e，再舍去小数。" +
                        "<BR>把法杖留在奥术工作台的法杖槽里，涌流充能器还会从八个区块以内的充能节点引来法杖所缺的魔力。");

        add("research.arcane_terminus.origin_jar.notes",
                "贴了标签的源质罐子只会从管道里吸取指定的源质。极元始珍珠里面就有各式各样的要素，或许我能用同样的办法从中单独取出一种，先装满一小瓶看看。");
        add("research.arcane_terminus.origin_jar.stage_0",
                "换过标签，瓶里收集到的果然是另一种源质。看来只消改变管道的吸力，就能随意挑选所需的那一种了。" +
                        "<BR>可惜取用得稍快些，极元始珍珠里相应的要素就来不及补充了。我想用永恒奇点使它始终保持在刚开始凝结源质时的情形。");
        add("research.arcane_terminus.origin_jar.stage_1",
                "从万物起源之罐顶上接出源质管道，另一端索取哪种源质，罐里就会源源不断地送出哪种。改取别种源质也无须先将罐子清空。" +
                        "<BR>这只罐子只能往外供应源质，往里一滴也灌不进去。尤其要小心罐口的封印，里面的压力大得出奇。");

        add("research.arcane_terminus.iridescent_white_hole.notes",
                "万物起源之罐的封印稍有松动，罐口附近的东西就会被推开。我打算把罐子搬到远离住处的空地上，再用法杖彻底解开封印。");
        add("research.arcane_terminus.iridescent_white_hole.stage_0",
                "潜行时用法杖右击万物起源之罐便可解除封印。罐子会猛烈爆炸，放出大量咒波，在原处留下一个虹彩白洞。" +
                        "<BR>九格内的生物和掉落物都会被强力推开，离得越近，推力越大；再往外九格内则会被较弱地推开。" +
                        "<BR>在虹彩白洞正下方放一块红石块，它就会升起、变大，照亮四周。推力仍从原处发出。移去红石块，它便恢复原状。");

        add("research.arcane_terminus.causality_collapser_pearl.notes",
                "终望珍珠破裂时产生的引力只能维持很短一段时间。用超限矩阵将悖论物质封入其中，或许能使坍缩后的黑洞留存下来。");
        add("research.arcane_terminus.causality_collapser_pearl.stage_0",
                "掷出的悖论珍珠会平飞一段才开始下坠，一碰到方块或生物就会爆炸，留下一个悖论黑洞。" +
                        "<BR>用它使九界煅炉的炉心坍缩时，务必从炉口瞄准红超巨星的正中。若是碰到了炉壁，悖论珍珠照样会炸开。");

        add("research.arcane_terminus.paradox_black_hole.notes",
                "隔着悖论黑洞看过去，远处那座塔竟有两个塔尖。我得拿望远镜到更远些的地方再看看。");
        add("research.arcane_terminus.paradox_black_hole.stage_0",
                "稍微挪开望远镜，两个塔尖便又合在了一起。看来悖论黑洞的引力强得足以使经过它附近的光线弯曲。" +
                        "<BR>悖论珍珠爆炸之后，这股引力仍会把附近的生物和掉落物拖向黑洞的中心。");

        add("research.arcane_terminus.blaze_cube_golem.notes",
                "炽骨立方本身就很热，分量却很轻。用它来做傀儡的躯体，往熔炉里添料时，或许还能帮着加热炉膛。");
        add("research.arcane_terminus.blaze_cube_golem.stage_0",
                "在傀儡工坊里做一具寻常式样的炽骨立方傀儡，要用六个炽骨立方、两件精密奥术装置和一颗发条之心。它一次能搬两组物品，火焰和爆炸都伤不了它。" +
                        "<BR>让它依照印记往熔炉、高炉、烟熏炉、炼狱熔炉或寻常的源质冶炼厂里送料，炉子便能以平常20倍的速度工作一分钟。再送一次，便从那时重新算起。");

        add("research.arcane_terminus.crystal_matrix_golem.notes",
                "我需要一个眼力好些的傀儡来照料田地。水晶矩阵板很轻，稍加打磨就能做成极好的透镜，大可以把其中两片直接装在头部。");
        add("research.arcane_terminus.crystal_matrix_golem.stage_0",
                "水晶矩阵傀儡看得远，手脚也很灵巧。它能领会颇为复杂的吩咐，收割庄稼或是照着印记使用物品都很合适。" +
                        "<BR>照寻常的式样在傀儡工坊里装配，躯体要用九块水晶矩阵板。");

        add("research.arcane_terminus.neutron_golem.notes",
                "中子板用在傀儡身上实在重了些。我倒是见过中子齿轮怎样转动沉重的机件。照着它的齿形改一改精密奥术装置，关节应该就转得动了。");
        add("research.arcane_terminus.neutron_golem.stage_0",
                "中子傀儡走得慢，凿起石头来却很得力，一趟还能带回两组物品。厚实的外甲使它经得起敲打，也不怕火焰和爆炸。" +
                        "<BR>在傀儡工坊里做一具寻常式样的中子傀儡，要备下十二块中子板。");

        add("research.arcane_terminus.infinity_golem.notes",
                "用无尽板做傀儡的外甲，连细小的裂口也会自行弥合。我打算把无尽板也用在关节上，省得时常把受了伤的傀儡召回来修理。");
        add("research.arcane_terminus.infinity_golem.stage_0",
                "照寻常的式样装配一具无尽傀儡就得用去十五块无尽板。好在它能自行修补损伤，飞行时也无须另供魔力或源质。" +
                        "<BR>无尽傀儡看得远，能采掘、收割和搬运物品，也能按印记的吩咐巡守。它的外甲既耐火又经得住爆炸，派去作战也很合适。");

        add("research.arcane_terminus.omniseal.notes",
                "操控印记的许多印文其实是相通的。拿聚集和仓储来说，两者都得告诉傀儡该拿哪些东西。用无尽板作底，我就可以在张贴以前随时改动印文了。");
        add("research.arcane_terminus.omniseal.stage_0",
                "手持超能傀儡印记对空右击，可依次挑选十一种差事。潜行时对空右击则往回翻。选好后照常贴在方块上，每处印记只管一件差事。" +
                        "<BR>物品的筛选和工作范围仍用傀儡使铃铛调整。凡能划定范围的印记，最大跨度为80格。傀儡本身也得有做这件事的本领。");

        add("research.arcane_terminus.devourer_chest.notes",
                "饕餮箱子能自行捡起东西，可拿它收拾炼金房，最后还得我亲手把瓶子和原料分开。高级操控印记上用来挑选物品的那部分印文，倒是很值得借来一用。");
        add("research.arcane_terminus.devourer_chest.stage_0",
                "无尽贪婪之箱会将周围的掉落物收进无尽之箱的频道。用法杖右键或箱内的开关可启停收取和分拣。左键点击范围按钮，收取范围便向各面扩大一格，超过33×33×33后回到3×3×3。挖起后另找地方摆放，原来的频道仍会保留。" +
                        "<BR>在紧挨四壁的容器里各留一件样品，箱子就会将相同的物品分送过去，连名字和附魔也要相符。没有相应样品的物品则送往底下的容器。" +
                        "<BR>更换样品时可以通入红石信号，暂时停止收取和分拣。");

        add("research.arcane_terminus.nine_realms_furnace.notes",
                "炼狱熔炉里那团火已经够热了，可比起恒星燃料块还差得远。若在炉子的四角用炽骨立方块砌上柱子，我就可以试着在炉心点燃一颗红超巨星。");
        add("research.arcane_terminus.nine_realms_furnace.stage_0",
                "九界煅炉长宽高各三格。四角各用三块炽骨立方块砌成柱子，六个面的正中各嵌一件极限炼金构材。炉心放一块恒星燃料块，余下八处填入极限框架。朝预备开炉口的一面撒上贤者之尘即可。<BR>从炉顶投料，成品由炉口送出。红超巨星每刻至多熔炼9000件原料，不需添燃料，也不产生咒波。矿石和粗矿能炼出平常9倍的成品，原矿簇则有81倍。粗矿块也能整块投入，产量与拆开冶炼相同。譬如一块粗铁块就能炼出81枚铁锭。凡是能炼出副产物的原料，在恒星态下得到副产物的几率都提高到原来的81倍，最高为百分之百。<LINE>将悖论珍珠从炉口掷入红超巨星正中，炉心便会坍缩成黑洞。切勿碰到炉壁！此后要恢复熔炼，只能拆炉重建。<BR>将81个钻石块投入黑洞，便能得到一颗钻石奇点。其余能制成奇点的材料块也一样，各自积存，互不混用。<BR>每9颗普通奇点凝成一颗永恒奇点，每81枚无限水晶凝成一个无尽催化剂。其余杂物不论种类，每81件凝成一枚中子锭。永恒奇点、无尽催化剂和中子锭若再投入炉中，都会原样送出。");

        add("research.arcane_terminus.myriad_thaumatorium.notes",
                "既然不涸之鼎里的水随时都是开的，用它替换神秘炼金塔底下的坩埚，炼制起来想必能快上不少。原来的炼金构材恐怕来不及供给源质，我得换上两件极限炼金构材。");
        add("research.arcane_terminus.myriad_thaumatorium.stage_0",
                "在不涸之鼎上叠放两件极限炼金构材，朝预备出料的一面撒些贤者之尘，万象炼金塔就做好了。源质管道可以接在两侧和背面。底下的不涸之鼎须留在原处。<BR>放入触媒，点选想炼制的成品，万象炼金塔便会记下配方。再点一次即可让它忘掉。它能记住32道配方，碰上触媒相同的几道，会先炼制最后选定的那一道。<BR>只要接入的容器供得上，万象炼金塔会一次抽足所需的各色源质，随即送出成品，不会放出咒波。通入红石信号可以暂停炼制。");

        add("research.arcane_terminus.erudite_matrix.notes",
                "记忆矩阵给神秘炼金塔添不了几道配方。阿卡西记录薄薄几页就记下了那么多东西，我大可以借用其中记载知识的法子。");
        add("research.arcane_terminus.erudite_matrix.stage_0",
                "博学矩阵可以安在神秘炼金塔和万象炼金塔的两侧、背面或顶上。装一块便能记住512道配方，两块能记1024道，往后每添一块再多512道。" +
                        "<BR>拆下一块，排在后面的配方便看不到了。在原来那座炼金塔上装回去，仍能照原来的次序找到它们。" +
                        "<BR>查找配方时可以放入触媒，也可以按成品的名字查找。取出触媒，便能翻阅已经选好的配方。");

        add("wand.thaumaturge.cap.crystal_matrix", "充能水晶矩阵杖端");
        add("wand.thaumaturge.rod.neutronium", "宇宙中子态素");

        add("singularity.arcane_terminus.brass", "黄铜");
        add("singularity.arcane_terminus.thaumium", "神秘");
        add("singularity.arcane_terminus.void", "虚空");

        addMessage("urn.running", "毒海之翁开始吸收咒波");
        addMessage("urn.stopped", "毒海之翁陷入休眠");
        add("item.arcane_terminus.focus_setting_crystal_matrix", "充能水晶矩阵核心座");
        add("item.arcane_terminus.finger_caps_crystal_matrix", "充能水晶矩阵指套");
        add("item.arcane_terminus.magic_circuit_inlay_crystal_matrix", "充能水晶矩阵魔力回路镶片");
        add("item.arcane_terminus.focus_setting_neutronium", "宇宙中子素核心座");
        add("item.arcane_terminus.finger_caps_neutronium", "宇宙中子素指套");
        add("item.arcane_terminus.magic_circuit_inlay_neutronium", "宇宙中子素魔力回路镶片");
        add("item.arcane_terminus.focus_setting_infinity", "无尽核心座");
        add("item.arcane_terminus.finger_caps_infinity", "无尽指套");
        add("item.arcane_terminus.magic_circuit_inlay_infinity", "无尽魔力回路镶片");
        add("jade.arcane_terminus.nine_realms_furnace.crafting", "正在合成：");
        add("jade.arcane_terminus.nine_realms_furnace.stored", "已储存：");
        add("jade.arcane_terminus.nine_realms_furnace.star", "恒星态");
        add("jade.arcane_terminus.nine_realms_furnace.black_hole", "黑洞态");
        add("jade.arcane_terminus.node_anchor.off", "节点锚已关闭");
        add("jade.arcane_terminus.node_anchor.progress", "节点充能 %s%%");
        add("jade.arcane_terminus.node_anchor.done", "纯洁、明亮，已充能");
        addMessage("charger_short", "模拟距离内的灵气不足");
        addMessage("locked", "尚未完成所需研究");
    }

    private void jade() {
        for (var option : JadeOption.values()) add(option.key, option.zhCn);
        add("jade.arcane_terminus.halahala_urn.running", "咒波%s（吸收中）");
        add("jade.arcane_terminus.halahala_urn.stopped", "咒波%s（休眠）");
        add("jade.arcane_terminus.halahala_urn.pending", "待吐出%s颗虚空种子");

        add("jade.arcane_terminus.origin_jar.supply", "∀%1$s ∈ %2$s, N(%1$s) ≡ %3$s");
        add("jade.arcane_terminus.origin_jar.contents", "源质种类：%s");
        add("jade.arcane_terminus.origin_jar.connection", "输出面：顶部");
        add("jade.arcane_terminus.origin_jar.request", "导管请求：%s");
        add("jade.arcane_terminus.infinitus_collector.progress", "凝晶进度：%s");
        add("jade.arcane_terminus.infinitus_collector.aspect_complexity", "节点提供%s种要素");
    }

    private void addResearch(String researchId, String title, String... stage) {
        add("research.%s.%s.title".formatted(ArcaneTerminus.MODID, researchId), title);
        for (int i = 0; i < stage.length; i++) {
            add("research.%s.%s.stage_%d".formatted(ArcaneTerminus.MODID, researchId, i), stage[i]);
        }
    }


    private void addMessage(String id, String translations) {
        add("message.%s.%s".formatted(ArcaneTerminus.MODID, id), translations);
    }

    private void addTooltip(String id, String translations) {
        add("tooltip.%s.%s".formatted(ArcaneTerminus.MODID, id), translations);
    }

    private void addConfiguration(String configID, String translations) {
        add("%s.configuration.%s".formatted(ArcaneTerminus.MODID, configID), translations);
    }


    @Override
    public @NonNull String getName() {
        return "Arcane Terminus ZhCn";
    }
}
