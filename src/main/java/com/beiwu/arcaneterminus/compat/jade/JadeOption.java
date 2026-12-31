package com.beiwu.arcaneterminus.compat.jade;

import com.beiwu.arcaneterminus.ArcaneTerminus;
import net.minecraft.resources.ResourceLocation;

public enum JadeOption {
    NINE_REALMS_FURNACE("nine_realms_furnace", "Furnace of the Nine Realms", "九界煅炉"),
    NODE_ANCHOR("node_anchor", "Node Anchor", "节点锚"),
    MACHINE_INVENTORY("machine_inventory", "Machine Inventory", "机器库存"),
    ORIGIN_JAR("origin_jar", "Origin Jar", "万物起源之罐"),
    HALAHALA_URN("halahala_urn", "Urn of the Poison Sea", "毒海之翁"),
    INFINITUS_COLLECTOR("infinitus_collector", "Infinitus Collector", "无限收集器");

    public final ResourceLocation id;
    public final String key;
    public final String enUs;
    public final String zhCn;

    JadeOption(String path, String enUs, String zhCn) {
        this.id = ArcaneTerminus.identifier(path);
        this.key = "config.jade.plugin_" + id.toLanguageKey();
        this.enUs = enUs;
        this.zhCn = zhCn;
    }
}
