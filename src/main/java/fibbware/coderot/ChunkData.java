package fibbware.coderot;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

public record ChunkData (
	int chunk_x,
    int chunk_z,
    double multAdd,
    double multSub,
    double multMul,
    double multDiv,
    double multRem
    ) {
    
    public static final Codec<ChunkData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.INT.fieldOf("chunk_x").forGetter(ChunkData::chunk_x),
            Codec.INT.fieldOf("chunk_z").forGetter(ChunkData::chunk_z),
            Codec.DOUBLE.fieldOf("multAdd").forGetter(ChunkData::multAdd),
            Codec.DOUBLE.fieldOf("multSub").forGetter(ChunkData::multSub),
            Codec.DOUBLE.fieldOf("multMul").forGetter(ChunkData::multMul),
            Codec.DOUBLE.fieldOf("multDiv").forGetter(ChunkData::multDiv),
            Codec.DOUBLE.fieldOf("multRem").forGetter(ChunkData::multRem))
    		.apply(instance, ChunkData::new));
}
