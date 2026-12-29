package dev.silvan.silvanplus;

import dev.silvan.silvanplus.dance.DanceState;
import dev.silvan.silvanplus.pet.PetData;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;

public final class ModAttachments {
	/** Current dance. Not saved: nobody should wake up dancing. */
	public static final AttachmentType<DanceState> DANCE = AttachmentRegistry.create(
		SilvanPlus.id("dance"), builder -> builder.syncWith(DanceState.STREAM_CODEC, AttachmentSyncPredicate.all())
	);
	/** Owner and orders of a mob tamed through this mod. */
	public static final AttachmentType<PetData> PET = AttachmentRegistry.create(
		SilvanPlus.id("pet"), builder -> builder.persistent(PetData.CODEC).syncWith(PetData.STREAM_CODEC, AttachmentSyncPredicate.all())
	);

	private ModAttachments() {
	}

	static void init() {
	}
}
