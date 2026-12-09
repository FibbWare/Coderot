package fibbware.coderot;

import java.util.ArrayList;
import java.util.List;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.level.saveddata.SavedData;



public class ChunkLogger extends SavedData {

    private final List<ChunkData> chunkDataList;    

    public ChunkLogger() {
    	this.chunkDataList = new ArrayList<>();
    }

    public static final Codec<ChunkLogger> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            ChunkData.CODEC.listOf().fieldOf("chunks").forGetter(data -> data.chunkDataList)
        ).apply(instance, ChunkLogger::new));
    
    public ChunkLogger(List<ChunkData> loadedList) {
        this.chunkDataList = new ArrayList<>(loadedList);
    }
    
    public List<ChunkData> getChunkDataList() {
        return this.chunkDataList;
    }
    
    public void AddChunkData(ChunkData data) {
        this.chunkDataList.add(data);
        this.setDirty();
    }
}
