package fibbware.coderot;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.context.CommandContext;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.LevelChunk;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerChunkEvents;
public class Coderot implements ModInitializer {
    public static final String MOD_ID = "coderot";
    public static boolean LogChunks = false;
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
    @Override
    public void onInitialize() {
        MathModifier.stupid_unused_warning_hack();

        TimerRandom.Init();
        DistanceRandom.Init();

        LOGGER.info("Coderot initialized!");

        ServerLifecycleEvents.SERVER_STARTED.register(server -> {
            SavedWorldData savedData = SavedWorldData.GetSavedWorldData(server);
            
            TimerRandom.InitServer(server);
            DistanceRandom.InitServer(server);
            
            switch (savedData.corruptorMode) {
                case "timer":
                    MathModifier.randomOffsetAlgoritm = new TimerRandom();
                    break;

                case "distance":
                    MathModifier.randomOffsetAlgoritm = new DistanceRandom();
                    break;

                case "none":
                    MathModifier.randomOffsetAlgoritm = null;
                    break;

                default:
                    LOGGER.warn("Unknown saved corruptor mode: {}", savedData.corruptorMode);
                    break;
            }
        });

        ServerLifecycleEvents.SERVER_STOPPED.register(server -> {
            MathModifier.randomOffsetAlgoritm = null;
        });
        
        CommandRegistrationCallback.EVENT.register((dispatcher, _, _) -> {
            dispatcher.register(Commands.literal("coderot_get_mode").executes(context -> {
                MinecraftServer server = context.getSource().getServer();
                String modeString = SavedWorldData.GetSavedWorldData(server).corruptorMode;
                context.getSource().sendSuccess(() -> Component.literal("Mode set to: %s.".formatted(modeString)), false);

                if (MathModifier.randomOffsetAlgoritm instanceof TimerRandom) {
                    context.getSource().sendSuccess(() -> Component.literal("Range: %f - %f.".formatted(TimerRandom.min, TimerRandom.max)), false);
                    context.getSource().sendSuccess(() -> Component.literal("Period: %d.".formatted(TimerRandom.period)), false);
                } else if (MathModifier.randomOffsetAlgoritm instanceof DistanceRandom) {
                    context.getSource().sendSuccess(() -> Component.literal("Scale: %f.".formatted(DistanceRandom.scale)), false);
                }
                context.getSource().sendSuccess(() -> Component.literal("Chunk Logging is "+((LogChunks) ? "ON" : "OFF")), false);

                return Command.SINGLE_SUCCESS;
            }));

            dispatcher.register(Commands.literal("coderot_disable").executes(context -> {
                ModeSelectHelper(context, "none");
                context.getSource().sendSuccess(() -> Component.literal("Disabled coderot."), false);
                return Command.SINGLE_SUCCESS;
            }));
            dispatcher.register(Commands.literal("coderot_toggle_chunklogger").executes(context -> {
                if (!LogChunks) {
                	LogChunks = true;
                	context.getSource().sendSuccess(() -> Component.literal("Logging chunk multipliers."), false);
                }
                else {
                	LogChunks = false;
                	context.getSource().sendSuccess(() -> Component.literal("Stopped logging chunk multipliers."), false);
                }
                return Command.SINGLE_SUCCESS;
            }));
            dispatcher.register(Commands.literal("coderot_set_mode_timer").executes(context -> {
                ModeSelectHelper(context, "timer");
                context.getSource().sendSuccess(() -> Component.literal("Set coderot mode to timer."), false);
                return Command.SINGLE_SUCCESS;
            }));
            dispatcher.register(Commands.literal("coderot_get_chunk_data").executes(context -> {
                CommandSourceStack source = context.getSource();
                ServerPlayer player = source.getPlayerOrException();
                
                context.getSource().sendSuccess(() -> Component.literal("Set coderot mode to timer."), false);
                return Command.SINGLE_SUCCESS;
            }));

//            dispatcher.register(Commands.literal("coderot_set_mode_distance").executes(context -> {
//                ModeSelectHelper(context, "distance");
//                context.getSource().sendSuccess(() -> Component.literal("Set coderot mode to distance."), false);
//                return Command.SINGLE_SUCCESS;
//            }));
        });
        ServerChunkEvents.CHUNK_GENERATE.register((world, chunk) -> {
        	MinecraftServer server = world.getServer();
        	ChunkData newChunk = null;
        	if((SavedWorldData.GetSavedWorldData(server).corruptorMode == "none") || !LogChunks) return;
        	if(SavedWorldData.GetSavedWorldData(server).corruptorMode == "timer") {
        		//ChunkLogger.GetSavedWorldData(server).multAdd = TimerRandom.getMults()[0];
        		newChunk = new ChunkData(
        				chunk.getPos().x(),
        				chunk.getPos().z(),
        				TimerRandom.getMults()[0],
        				TimerRandom.getMults()[1],
        				TimerRandom.getMults()[2],
        				TimerRandom.getMults()[3],
        				TimerRandom.getMults()[4]
        		);
        		if(chunk.getLevel().dimension() == Level.OVERWORLD) OverworldChunkLogger.GetSavedWorldData(server).AddChunkData(newChunk);
        		if(chunk.getLevel().dimension() == Level.NETHER) NetherChunkLogger.GetSavedWorldData(server).AddChunkData(newChunk);
        		if(chunk.getLevel().dimension() == Level.END) EndChunkLogger.GetSavedWorldData(server).AddChunkData(newChunk);
        	}
        	else if(SavedWorldData.GetSavedWorldData(server).corruptorMode == "distance") {
        		newChunk = new ChunkData(
        				chunk.getPos().x(),
        				chunk.getPos().z(),
        				DistanceRandom.mult,
        				DistanceRandom.mult,
        				DistanceRandom.mult,
        				DistanceRandom.mult,
        				DistanceRandom.mult
        		);
        		if(chunk.getLevel().dimension() == Level.OVERWORLD) OverworldChunkLogger.GetSavedWorldData(server).AddChunkData(newChunk);
        		if(chunk.getLevel().dimension() == Level.NETHER) NetherChunkLogger.GetSavedWorldData(server).AddChunkData(newChunk);
        		if(chunk.getLevel().dimension() == Level.END) EndChunkLogger.GetSavedWorldData(server).AddChunkData(newChunk);
        	}
        	else return;
        	
        });
    }

    static void ModeSelectHelper(CommandContext<CommandSourceStack> context, String name) {
        MinecraftServer server = context.getSource().getServer();

        IRandomOffsetAlgorithm algorithm;

        switch (name) {
            case "none":
                algorithm = null;
                break;

            case "timer":
                algorithm = new TimerRandom();
                break;

            case "distance":
                algorithm = new DistanceRandom();
                break;

            default:
                LOGGER.error("Unknown mode: {}", name);
                return;
        }

        MathModifier.randomOffsetAlgoritm = algorithm;
        var savedData = SavedWorldData.GetSavedWorldData(server);
        savedData.corruptorMode = name;
        savedData.setDirty();
    }
}
