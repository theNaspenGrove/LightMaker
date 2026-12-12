package mov.naspen.lightmaker.events;

import mov.naspen.lightmaker.LightMaker;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.data.Levelled;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockDropItemEvent;
import org.bukkit.event.player.PlayerInteractEvent;

import java.util.*;

import static mov.naspen.lightmaker.util.Lights.*;

public class PlayerInteraction implements Listener {

    @EventHandler(priority = EventPriority.HIGHEST)
    public void PlayerInteractEvent(PlayerInteractEvent e) {
        if (e.useInteractedBlock() == Event.Result.DENY){ return;}
        if (e.getItem() != null && e.getClickedBlock() != null && isLight(e.getItem())) {
            //get Block
            Block b = e.getClickedBlock();
            //check block type
            if (b.getType() == Material.LIGHT) {
                //get block level
                int l = ((Levelled) b.getBlockData()).getLevel();
                //break
                if (e.getAction() == Action.LEFT_CLICK_BLOCK) {

                    Player p = e.getPlayer();
                    BlockBreakEvent be = new BlockBreakEvent(b, p);
                    be.callEvent();
                    if(!be.isCancelled() && p.getGameMode() != GameMode.CREATIVE){
                        b.breakNaturally();
                        List<Item> items = new ArrayList<>();
                        items.add(b.getWorld().dropItemNaturally(b.getLocation(), lights.get(l)));
                        if(!(new BlockDropItemEvent(b, b.getState(), p, items).callEvent())){
                            for(Item i : items){
                                i.remove();
                            }
                        }
                    }
                    //add
                } else if (e.getAction() == Action.RIGHT_CLICK_BLOCK && !e.getPlayer().isSneaking()) {
                    e.setCancelled(true);
                    Levelled data = (Levelled) b.getBlockData();

                    // config option
                    if (LightMaker.rotateLightLevels) {
                        if (data.getLevel() == data.getMaximumLevel()) {
                            data.setLevel(data.getMinimumLevel());
                        } else {
                            data.setLevel(data.getLevel() + 1);
                        }
                    } else {
                        data.setLevel(getLightLevel(e.getItem().asOne()));
                    }

                    b.setBlockData(data);
                }
            }
        }
    }
}
