package fr.lachenillepend.renametag.network;

import fr.lachenillepend.renametag.RenameTagMod;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record BulkRenameKeyPayload(boolean down) implements CustomPacketPayload {
	public static final Type<BulkRenameKeyPayload> TYPE = new Type<>(RenameTagMod.id("bulk_rename_key"));
	public static final StreamCodec<FriendlyByteBuf, BulkRenameKeyPayload> STREAM_CODEC = CustomPacketPayload.codec(
			BulkRenameKeyPayload::write,
			BulkRenameKeyPayload::read
	);

	private void write(FriendlyByteBuf buf) {
		buf.writeBoolean(down);
	}

	private static BulkRenameKeyPayload read(FriendlyByteBuf buf) {
		return new BulkRenameKeyPayload(buf.readBoolean());
	}

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}
}
