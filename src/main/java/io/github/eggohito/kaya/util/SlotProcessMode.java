package io.github.eggohito.kaya.util;

import com.mojang.serialization.Codec;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;

public enum SlotProcessMode {

	ITEMS,
	STACKS;

	public static final Codec<SlotProcessMode> CODEC = CodecUtil.enumType(SlotProcessMode.class);
	public static final StreamCodec<ByteBuf, SlotProcessMode> STREAM_CODEC = StreamCodecUtil.enumType(SlotProcessMode.class);

}
