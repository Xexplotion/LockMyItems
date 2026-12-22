package net.xexplotion.lockmyitems.component;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.StringRepresentable;
import org.jspecify.annotations.NonNull;

public enum LockModeType implements StringRepresentable {
    NONE("none"),
    SLOT("slot"),
    HOTBAR("hotbar"),
    INVENTORY("inventory"),
    CONTAINER("container");

    public static final Codec<LockModeType> CODEC = StringRepresentable.fromEnum(LockModeType::values);
    public static final StreamCodec<ByteBuf, LockModeType> STREAM_CODEC = ByteBufCodecs.fromCodec(CODEC);
    private final String id;

    LockModeType(String id) {
        this.id = id;
    }

    @Override
    public @NonNull String getSerializedName() {
        return this.id;
    }
}