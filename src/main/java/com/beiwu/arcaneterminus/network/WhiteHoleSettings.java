package com.beiwu.arcaneterminus.network;

import com.beiwu.arcaneterminus.ArcaneTerminus;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.saveddata.SavedData;

public record WhiteHoleSettings(float scale, int clearance) implements CustomPacketPayload {
    public static final int MAX_SCALE = 128;
    public static final WhiteHoleSettings DEFAULT = new WhiteHoleSettings(8, 16);
    public static final Type<WhiteHoleSettings> TYPE = new Type<>(ArcaneTerminus.identifier("white_hole_settings"));
    static final StreamCodec<RegistryFriendlyByteBuf, WhiteHoleSettings> CODEC = StreamCodec.composite(
            ByteBufCodecs.FLOAT, WhiteHoleSettings::scale,
            ByteBufCodecs.VAR_INT, WhiteHoleSettings::clearance, WhiteHoleSettings::new);

    @Override
    public Type<WhiteHoleSettings> type() {
        return TYPE;
    }

    private boolean valid() {
        return scale >= 1 && scale <= MAX_SCALE && clearance >= 0 && clearance <= 256;
    }

    public void apply(ServerPlayer player) {
        if (!valid()) return;
        Owners data = owners(player.serverLevel());
        UUID id = player.getUUID();
        if (equals(data.values.getOrDefault(id, DEFAULT))) return;
        if (equals(DEFAULT)) data.values.remove(id);
        else data.values.put(id, this);
        data.setDirty();
    }

    private static Owners owners(ServerLevel level) {
        return level.getServer().overworld().getDataStorage().computeIfAbsent(Owners.FACTORY, "arcane_terminus_white_holes");
    }

    public static WhiteHoleSettings forOwner(ServerLevel level, UUID id) {
        return id == null ? DEFAULT : owners(level).values.getOrDefault(id, DEFAULT);
    }

    public void write(CompoundTag tag) {
        tag.putFloat("Scale", scale);
        tag.putInt("Clearance", clearance);
    }

    public static WhiteHoleSettings read(CompoundTag tag) {
        var settings = new WhiteHoleSettings(tag.getFloat("Scale"), tag.getInt("Clearance"));
        return settings.valid() ? settings : DEFAULT;
    }

    private static final class Owners extends SavedData {
        static final Factory<Owners> FACTORY = new Factory<>(Owners::new, Owners::load, null);
        final Map<UUID, WhiteHoleSettings> values = new HashMap<>();

        static Owners load(CompoundTag tag, HolderLookup.Provider registries) {
            Owners data = new Owners();
            for (Tag entry : tag.getList("Owners", Tag.TAG_COMPOUND)) {
                if (entry instanceof CompoundTag row && row.hasUUID("Owner")) {
                    data.values.put(row.getUUID("Owner"), read(row));
                }
            }
            return data;
        }

        @Override
        public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
            ListTag rows = new ListTag();
            values.forEach((id, settings) -> {
                CompoundTag row = new CompoundTag();
                row.putUUID("Owner", id);
                settings.write(row);
                rows.add(row);
            });
            tag.put("Owners", rows);
            return tag;
        }
    }
}
