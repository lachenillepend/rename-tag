package fr.lachenillepend.renametag.network;

import fr.lachenillepend.renametag.RenameTagMod;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;

public record BulkRenameRequestPayload() implements CustomPayload {
	public static final Id<BulkRenameRequestPayload> TYPE = new Id<>(RenameTagMod.id("bulk_rename_request"));
	public static final PacketCodec<PacketByteBuf, BulkRenameRequestPayload> CODEC = CustomPayload.codecOf(
			BulkRenameRequestPayload::write,
			BulkRenameRequestPayload::read
	);

	private void write(PacketByteBuf buf) {
	}

	private static BulkRenameRequestPayload read(PacketByteBuf buf) {
		return new BulkRenameRequestPayload();
	}

	@Override
	public Id<? extends CustomPayload> getId() {
		return TYPE;
	}
}
