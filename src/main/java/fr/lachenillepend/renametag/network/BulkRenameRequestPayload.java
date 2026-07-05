package fr.lachenillepend.renametag.network;

import fr.lachenillepend.renametag.RenameTagMod;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record BulkRenameRequestPayload() implements CustomPacketPayload {
	public static final Type<BulkRenameRequestPayload> TYPE = new Type<>(RenameTagMod.id("bulk_rename_request"));
	public static final StreamCodec<FriendlyByteBuf, BulkRenameRequestPayload> STREAM_CODEC = CustomPacketPayload.codec(
			BulkRenameRequestPayload::write,
			BulkRenameRequestPayload::read
	);

	private void write(FriendlyByteBuf buf) {
	}

	private static BulkRenameRequestPayload read(FriendlyByteBuf buf) {
		return new BulkRenameRequestPayload();
	}

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}
}
