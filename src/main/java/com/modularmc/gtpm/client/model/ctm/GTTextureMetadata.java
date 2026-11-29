package com.modularmc.gtpm.client.model.ctm;

import com.modularmc.gtpm.GTPM;

import com.modularmc.mmclutils.api.data.TriState;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.metadata.MetadataSectionSerializer;

import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.mojang.serialization.Codec;
import com.mojang.serialization.JsonOps;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import org.jetbrains.annotations.Nullable;

public record GTTextureMetadata(@Nullable ResourceLocation connectionTexture, TriState bloom) {

    public static final String SECTION_NAME = GTPM.MOD_ID;
    public static final MetadataSectionSerializer<GTTextureMetadata> SERIALIZER = new Serializer();

    public static final GTTextureMetadata EMPTY = new GTTextureMetadata(null, TriState.DEFAULT);

    public GTTextureMetadata {
        // Optional codec fields can't have null as the default value, so we do this instead.
        // It's impossible to define an entirely empty ResourceLocation in a resource file,
        // as even ":" is converted to "minecraft:". Thus, this should be entirely safe.
        if (connectionTexture == Serializer.EMPTY_CONNECTION) connectionTexture = null;
    }

    public static class Serializer implements MetadataSectionSerializer<GTTextureMetadata> {

        protected static final ResourceLocation EMPTY_CONNECTION = GTPM.id("__empty_connection__");

        // spotless:off
        public static final Codec<GTTextureMetadata> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                ResourceLocation.CODEC.optionalFieldOf("connection_texture", EMPTY_CONNECTION).forGetter(GTTextureMetadata::connectionTexture),
                TriState.CODEC.optionalFieldOf("bloom", TriState.DEFAULT).forGetter(GTTextureMetadata::bloom)
        ).apply(instance, GTTextureMetadata::new));
        // spotless:on

        @Override
        public GTTextureMetadata fromJson(@Nullable JsonObject json) throws JsonParseException {
            return CODEC.parse(JsonOps.INSTANCE, json).getOrThrow(JsonParseException::new);
        }

        @Override
        public String getMetadataSectionName() {
            return SECTION_NAME;
        }
    }
}
