package fr.lachenillepend.renametag.network;

import fr.lachenillepend.renametag.RenameTagMod;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;

public record BulkRenameKeyPayload(boolean down) implements CustomPayload {
	public static final Id<BulkRenameKeyPayload> TYPE = new Id<>(RenameTagMod.id("bulk_rename_key"));
	public static final PacketCodec<PacketByteBuf, BulkRenameKeyPayload> CODEC = CustomPayload.codecOf(
			BulkRenameKeyPayload::write,
			BulkRenameKeyPayload::read
	);

	private void write(PacketByteBuf buf) {
		buf.writeBoolean(down);
	}

	private static BulkRenameKeyPayload read(PacketByteBuf buf) {
		return new BulkRenameKeyPayload(buf.readBoolean());
	}

	@Override
	public Id<? extends CustomPayload> getId() {
		return TYPE;
	}
}
