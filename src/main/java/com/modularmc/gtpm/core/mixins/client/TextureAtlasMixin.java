/*
 * Copyright (c) 2016, 2017, 2018, 2019 FabricMC
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.modularmc.gtpm.core.mixins.client;

import com.modularmc.gtpm.client.model.quad.AtlasSpriteLookup;

import com.modularmc.mmclutils.client.texture.SpriteLookup;

import net.minecraft.client.renderer.texture.SpriteLoader;
import net.minecraft.client.renderer.texture.TextureAtlas;

import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(TextureAtlas.class)
public class TextureAtlasMixin implements AtlasSpriteLookup {

    @Unique
    private @Nullable SpriteLookup gtpm$spriteLookup;

    @Inject(at = @At("TAIL"), method = "upload")
    private void uploadHook(SpriteLoader.Preparations preparations, CallbackInfo info) {
        gtpm$spriteLookup = null;
    }

    @Override
    public SpriteLookup gtpm$spriteLookup() {
        SpriteLookup lookup = gtpm$spriteLookup;
        if (lookup == null) {
            lookup = new SpriteLookup((TextureAtlas) (Object) this);
            gtpm$spriteLookup = lookup;
        }
        return lookup;
    }
}
