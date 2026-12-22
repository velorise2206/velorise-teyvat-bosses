package com.velorise.teyvatbosses.item;

import com.velorise.teyvatbosses.TeyvatBossesConstants;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.RecordItem;

import java.util.function.Supplier;

/**
 * Forge 1.20.1 {@link RecordItem} reusing the shared 8-language
 * {@code jukebox_song.velorise_teyvat_bosses.<songId>} translation keys.
 */
public class TeyvatMusicDiscItem extends RecordItem {
    private final String songTranslationKey;

    public TeyvatMusicDiscItem(int comparatorValue, Supplier<SoundEvent> soundSupplier, int lengthInTicks, String songId) {
        super(comparatorValue, soundSupplier, new Properties().stacksTo(1).rarity(Rarity.RARE), lengthInTicks);
        this.songTranslationKey = "jukebox_song." + TeyvatBossesConstants.MOD_ID + "." + songId;
    }

    @Override
    public MutableComponent getDisplayName() {
        return Component.translatable(this.songTranslationKey);
    }
}
