package mov.naspen.lightmaker.events;

import mov.naspen.lightmaker.util.Lights;
import org.bukkit.Material;
import org.bukkit.block.BlockState;
import org.bukkit.block.data.type.Light;
import org.bukkit.entity.FallingBlock;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockMultiPlaceEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.EntityChangeBlockEvent;

public class BlockReplacement implements Listener {

    @EventHandler(priority = EventPriority.NORMAL)
    public void BlockPlaceEvent(BlockPlaceEvent e) {
        if(e.isCancelled()) return;
        if(e.getPlayer().getGameMode() == org.bukkit.GameMode.CREATIVE) return;

        // check if the action also replaces other blocks
        if (e instanceof BlockMultiPlaceEvent mpEvent) {
            for (BlockState bs : mpEvent.getReplacedBlockStates()) {
                if (bs.getType() == Material.LIGHT) {
                    bs.getWorld().dropItemNaturally(bs.getLocation(), Lights.makeLight(((Light) bs.getBlockData()).getLevel()));
                }
            }
        } else if(e.getBlockReplacedState().getType() == Material.LIGHT) {
           e.getBlock().getWorld().dropItemNaturally(e.getBlock().getLocation(), Lights.makeLight(((Light) e.getBlockReplacedState().getBlockData()).getLevel()));
        }
    }

    @EventHandler(priority = EventPriority.NORMAL)
    public void EntityChangeBlockEvent(EntityChangeBlockEvent e) {
        if (e.isCancelled()) return;
        if (!(e.getEntity() instanceof FallingBlock)) return;
        if (e.getBlock().getType() != Material.LIGHT) return;
        e.getBlock().getWorld().dropItemNaturally(e.getBlock().getLocation().add(0,1.2,0), Lights.makeLight(((Light) e.getBlock().getState().getBlockData()).getLevel()));
    }

}
