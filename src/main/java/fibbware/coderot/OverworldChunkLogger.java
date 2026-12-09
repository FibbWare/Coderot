package fibbware.coderot;

import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedDataType;

public class OverworldChunkLogger extends ChunkLogger {
	public static final SavedDataType<ChunkLogger> TYPE = new SavedDataType<>(
            Identifier.fromNamespaceAndPath(Coderot.MOD_ID, "overworld_chunk_logger"),
            ChunkLogger::new,
            CODEC,
            null
    );
	
	public static ChunkLogger GetSavedWorldData(MinecraftServer server) {
        return server.getDataStorage().computeIfAbsent(TYPE);
    }
}
