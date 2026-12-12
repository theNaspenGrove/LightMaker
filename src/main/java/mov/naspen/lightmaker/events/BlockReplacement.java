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
        if(e.isCancelled()){return;}
        if(e.getPlayer().getGameMode() == org.bukkit.GameMode.CREATIVE){return;}

        // a single placement can replace more than one block (beds, doors, tall plants)
        if(e instanceof BlockMultiPlaceEvent){
            for(BlockState replaced : ((BlockMultiPlaceEvent) e).getReplacedBlockStates()){
                if(replaced.getType() == Material.LIGHT){
                    replaced.getWorld().dropItemNaturally(replaced.getLocation(), Lights.makeLight(((Light) replaced.getBlockData()).getLevel()));
                }
            }
        } else if(e.getBlockReplacedState().getType() == Material.LIGHT){
           e.getBlock().getWorld().dropItemNaturally(e.getBlock().getLocation(), Lights.makeLight(((Light) e.getBlockReplacedState().getBlockData()).getLevel()));
        }
    }

    @EventHandler(priority = EventPriority.NORMAL)
    public void EntityChangeBlockEvent(EntityChangeBlockEvent e) {
        if(e.isCancelled()){return;}
        // falling blocks (sand, gravel, anvils, ...) do not fire BlockPlaceEvent
        if(!(e.getEntity() instanceof FallingBlock)){return;}
        if(e.getBlock().getType() != Material.LIGHT){return;}
        e.getBlock().getWorld().dropItemNaturally(e.getBlock().getLocation().add(0, 1.2, 0), Lights.makeLight(((Light) e.getBlock().getState().getBlockData()).getLevel()));
    }
}
